package com.barber.ai.mcp.client;

import com.barber.ai.config.LmStudioProperties;
import com.barber.ai.entity.ConversationLog;
import com.barber.ai.mcp.tools.ToolExecutorService;
import com.barber.ai.mcp.tools.ToolRegistry;
import com.barber.ai.repository.ConversationLogRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class LmStudioClientService {

    private final ToolRegistry toolRegistry;
    private final ToolExecutorService toolExecutorService;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;
    private final LmStudioProperties properties;
    private final ConversationLogRepository conversationLogRepository;

    @Value("classpath:prompts/receptionist.txt")
    private Resource receptionistPromptRes;

    @Value("classpath:prompts/summarizer.txt")
    private Resource summarizerPromptRes;

    private String receptionistPrompt;
    private String summarizerPrompt;

    public LmStudioClientService(ToolRegistry toolRegistry, 
                                 ToolExecutorService toolExecutorService, 
                                 ObjectMapper objectMapper,
                                 LmStudioProperties properties,
                                 ConversationLogRepository conversationLogRepository) {
        this.toolRegistry = toolRegistry;
        this.toolExecutorService = toolExecutorService;
        this.objectMapper = objectMapper;
        this.properties = properties;
        this.conversationLogRepository = conversationLogRepository;
        this.restClient = RestClient.builder().baseUrl(properties.getApiUrl()).build();
    }

    @PostConstruct
    public void init() {
        try {
            receptionistPrompt = new String(receptionistPromptRes.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            summarizerPrompt = new String(summarizerPromptRes.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("Could not load prompts", e);
            receptionistPrompt = "Bạn là trợ lý AI lễ tân của Barber Shop.";
            summarizerPrompt = "Hãy tóm tắt đoạn hội thoại sau.";
        }
    }

    public String chat(String clientId, String userMessage, String imageUrl) {
        List<OpenAiApiTypes.ChatMessage> conversationHistory = loadHistoryFromDb(clientId);

        // Nén ngữ cảnh bằng cách yêu cầu LLM tóm tắt
        if (conversationHistory.size() > 11) {
            String summary = summarizeHistory(conversationHistory);
            
            // Xóa lịch sử cũ trong DB
            conversationLogRepository.deleteByClientId(clientId);
            
            // Lưu bản tóm tắt vào DB
            saveLogToDb(clientId, "system", summary, null, null, null);
            
            // Tải lại history (lúc này chỉ có receptionist prompt và summary)
            conversationHistory = loadHistoryFromDb(clientId);
        }

        Object contentPayload;
        String textContentForDb;
        if (imageUrl != null && !imageUrl.trim().isEmpty()) {
            String textPrompt = (userMessage != null && !userMessage.trim().isEmpty()) 
                    ? userMessage 
                    : "Hãy phân tích hình dáng khuôn mặt và loại tóc trong bức ảnh này, sau đó gợi ý kiểu tóc cho tôi.";
            
            contentPayload = List.of(
                    new OpenAiApiTypes.TextContent(textPrompt),
                    new OpenAiApiTypes.ImageContent(imageUrl)
            );
            textContentForDb = "[Image Uploaded] " + textPrompt;
        } else {
            contentPayload = userMessage;
            textContentForDb = userMessage;
        }

        // Add user message to history
        conversationHistory.add(new OpenAiApiTypes.ChatMessage("user", contentPayload, null, null, null));
        // Save to DB
        saveLogToDb(clientId, "user", textContentForDb, null, null, null);

        return executeAiLoop(clientId, conversationHistory, 0);
    }

    private List<OpenAiApiTypes.ChatMessage> loadHistoryFromDb(String clientId) {
        List<ConversationLog> logs = conversationLogRepository.findByClientIdOrderByCreatedAtAsc(clientId);
        List<OpenAiApiTypes.ChatMessage> history = new ArrayList<>();
        // Luôn luôn chèn system prompt vào đầu
        history.add(new OpenAiApiTypes.ChatMessage("system", receptionistPrompt, null, null, null));
        
        for (ConversationLog log : logs) {
            List<OpenAiApiTypes.ToolCall> toolCalls = null;
            if (log.getToolCallsJson() != null) {
                try {
                    toolCalls = objectMapper.readValue(log.getToolCallsJson(), new TypeReference<>() {});
                } catch (Exception e) {
                    // ignore
                }
            }
            history.add(new OpenAiApiTypes.ChatMessage(
                    log.getRole(),
                    log.getContent(),
                    log.getToolName(),
                    log.getToolCallId(),
                    toolCalls
            ));
        }
        return history;
    }

    private void saveLogToDb(String clientId, String role, String content, String toolName, String toolCallId, List<OpenAiApiTypes.ToolCall> toolCalls) {
        ConversationLog logEntry = new ConversationLog();
        logEntry.setClientId(clientId);
        logEntry.setRole(role);
        logEntry.setContent(content);
        logEntry.setToolName(toolName);
        logEntry.setToolCallId(toolCallId);
        if (toolCalls != null && !toolCalls.isEmpty()) {
            try {
                logEntry.setToolCallsJson(objectMapper.writeValueAsString(toolCalls));
            } catch (Exception e) {
                log.error("Failed to serialize toolCalls", e);
            }
        }
        conversationLogRepository.save(logEntry);
    }

    private String summarizeHistory(List<OpenAiApiTypes.ChatMessage> history) {
        try {
            List<OpenAiApiTypes.ChatMessage> summaryHistory = new ArrayList<>();
            summaryHistory.add(new OpenAiApiTypes.ChatMessage("system", summarizerPrompt, null, null, null));
            
            StringBuilder fullChat = new StringBuilder();
            for (int i = 1; i < history.size(); i++) { // skip initial system prompt
                OpenAiApiTypes.ChatMessage msg = history.get(i);
                if (msg.content() != null && msg.content() instanceof String) {
                    fullChat.append(msg.role()).append(": ").append(msg.content()).append("\n");
                }
            }
            
            summaryHistory.add(new OpenAiApiTypes.ChatMessage("user", fullChat.toString(), null, null, null));
            
            OpenAiApiTypes.ChatRequest request = new OpenAiApiTypes.ChatRequest(properties.getModelName(), summaryHistory, null, 0.1);
            String responseJson = restClient.post()
                    .uri("/chat/completions")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(objectMapper.writeValueAsString(request))
                    .retrieve()
                    .body(String.class);

            JsonNode responseNode = objectMapper.readTree(responseJson);
            return responseNode.path("choices").get(0).path("message").path("content").asText("Tóm tắt hội thoại.");
        } catch (Exception e) {
            log.error("Lỗi khi gọi model để summary", e);
            return "Đã xảy ra lỗi khi tóm tắt hội thoại cũ.";
        }
    }

    private String executeAiLoop(String clientId, List<OpenAiApiTypes.ChatMessage> conversationHistory, int iteration) {
        if (iteration >= properties.getMaxIterations()) {
            return "Hệ thống đang xử lý tác vụ phức tạp, vui lòng thử lại sau.";
        }

        List<OpenAiApiTypes.Tool> tools = toolRegistry.getAllTools().stream().map(t -> {
            try {
                Map<String, Object> params = objectMapper.readValue(t.getParametersJsonSchema(), new TypeReference<>() {});
                return new OpenAiApiTypes.Tool("function", new OpenAiApiTypes.FunctionDef(t.getName(), t.getDescription(), params));
            } catch (Exception e) {
                return null;
            }
        }).toList();

        OpenAiApiTypes.ChatRequest request = new OpenAiApiTypes.ChatRequest(properties.getModelName(), conversationHistory, tools, 0.1);

        try {
            log.info("Gửi request sang LM Studio...");
            String responseJson = restClient.post()
                    .uri("/chat/completions")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(objectMapper.writeValueAsString(request))
                    .retrieve()
                    .body(String.class);

            JsonNode responseNode = objectMapper.readTree(responseJson);
            
            // Lấy thông tin token usage
            JsonNode usageNode = responseNode.path("usage");
            if (!usageNode.isMissingNode()) {
                log.info("[TOKEN] Prompt: {}, Completion: {}, Total: {}",
                        usageNode.path("prompt_tokens").asInt(0),
                        usageNode.path("completion_tokens").asInt(0),
                        usageNode.path("total_tokens").asInt(0));
            }
            
            JsonNode messageNode = responseNode.path("choices").get(0).path("message");

            String content = messageNode.path("content").asText(null);
            if (content != null && content.equals("null")) content = null;

            JsonNode toolCallsNode = messageNode.path("tool_calls");
            List<OpenAiApiTypes.ToolCall> toolCalls = null;
            
            if (!toolCallsNode.isMissingNode() && toolCallsNode.isArray()) {
                toolCalls = objectMapper.convertValue(toolCallsNode, new TypeReference<>() {});
            }

            conversationHistory.add(new OpenAiApiTypes.ChatMessage("assistant", content, null, null, toolCalls));
            saveLogToDb(clientId, "assistant", content, null, null, toolCalls);

            if (toolCalls != null && !toolCalls.isEmpty()) {
                log.info("AI gọi Tool: {}", toolCalls.get(0).function().name());
                
                for (OpenAiApiTypes.ToolCall tc : toolCalls) {
                    String toolName = tc.function().name();
                    String args = tc.function().arguments();
                    
                    String toolResult = toolExecutorService.executeTool(toolName, args);
                    
                    conversationHistory.add(new OpenAiApiTypes.ChatMessage("tool", toolResult, toolName, tc.id(), null));
                    saveLogToDb(clientId, "tool", toolResult, toolName, tc.id(), null);
                }
                
                return executeAiLoop(clientId, conversationHistory, iteration + 1);
            }

            return content != null ? content : "Tôi không chắc phải trả lời thế nào.";

        } catch (Exception e) {
            log.error("LM Studio API Error", e);
            return "Lỗi kết nối tới mô hình AI nội bộ. Vui lòng kiểm tra LM Studio: " + e.getMessage();
        }
    }
}
