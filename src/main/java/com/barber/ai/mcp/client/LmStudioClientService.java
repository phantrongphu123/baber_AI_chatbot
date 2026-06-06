package com.barber.ai.mcp.client;

import com.barber.ai.mcp.tools.ToolExecutorService;
import com.barber.ai.mcp.tools.ToolRegistry;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.Duration;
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

    private static final String MODEL_NAME = "qwen2.5-1.5b-instruct"; 
    private static final int MAX_ITERATIONS = 3; 
    
    private final List<OpenAiApiTypes.ChatMessage> conversationHistory = new ArrayList<>();

    public LmStudioClientService(ToolRegistry toolRegistry, 
                                 ToolExecutorService toolExecutorService, 
                                 ObjectMapper objectMapper,
                                 @org.springframework.beans.factory.annotation.Value("${lmstudio.api.url:http://localhost:1234/v1}") String apiUrl) {
        this.toolRegistry = toolRegistry;
        this.toolExecutorService = toolExecutorService;
        this.objectMapper = objectMapper;
        this.restClient = RestClient.builder().baseUrl(apiUrl).build();
    }

    @PostConstruct
    public void init() {
        conversationHistory.add(new OpenAiApiTypes.ChatMessage(
                "system", 
                "Bạn là trợ lý AI lễ tân của Barber Shop. Nhiệm vụ: Tư vấn dịch vụ, xem lịch thợ rảnh, đặt lịch, hủy lịch. " +
                "Luôn xưng hô lịch sự. Nếu khách hỏi thông tin, hãy gọi Tool tương ứng. " +
                "Nếu đặt lịch, PHẢI có ngày, giờ, tên khách, SĐT, thợ, dịch vụ. Bắt buộc kiểm tra lịch trống trước khi đặt. " +
                "Chỉ sử dụng những dữ liệu được cung cấp qua công cụ, không tự bịa đặt.", 
                null, null, null));
    }

    public String chat(String userMessage, String imageUrl) {
        // Nén ngữ cảnh: Giữ lại system prompt và 10 tin nhắn gần nhất
        if (conversationHistory.size() > 11) {
            var systemPrompt = conversationHistory.get(0);
            var recentMessages = conversationHistory.subList(conversationHistory.size() - 10, conversationHistory.size());
            List<OpenAiApiTypes.ChatMessage> compressed = new ArrayList<>();
            compressed.add(systemPrompt);
            compressed.addAll(recentMessages);
            conversationHistory.clear();
            conversationHistory.addAll(compressed);
        }

        Object contentPayload;
        if (imageUrl != null && !imageUrl.trim().isEmpty()) {
            String textPrompt = (userMessage != null && !userMessage.trim().isEmpty()) 
                    ? userMessage 
                    : "Hãy phân tích hình dáng khuôn mặt và loại tóc trong bức ảnh này, sau đó gọi hàm recommend_hairstyles để gợi ý kiểu tóc cho tôi.";
            
            contentPayload = List.of(
                    new OpenAiApiTypes.TextContent(textPrompt),
                    new OpenAiApiTypes.ImageContent(imageUrl)
            );
        } else {
            contentPayload = userMessage;
        }

        conversationHistory.add(new OpenAiApiTypes.ChatMessage("user", contentPayload, null, null, null));

        return executeAiLoop(0);
    }

    private String executeAiLoop(int iteration) {
        if (iteration >= MAX_ITERATIONS) {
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

        OpenAiApiTypes.ChatRequest request = new OpenAiApiTypes.ChatRequest(MODEL_NAME, conversationHistory, tools, 0.1);

        try {
            log.info("Gửi request sang LM Studio...");
            String responseJson = restClient.post()
                    .uri("/chat/completions")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(objectMapper.writeValueAsString(request))
                    .retrieve()
                    .body(String.class);

            JsonNode responseNode = objectMapper.readTree(responseJson);
            JsonNode messageNode = responseNode.path("choices").get(0).path("message");

            String content = messageNode.path("content").asText(null);
            if (content != null && content.equals("null")) content = null;

            JsonNode toolCallsNode = messageNode.path("tool_calls");
            List<OpenAiApiTypes.ToolCall> toolCalls = null;
            
            if (!toolCallsNode.isMissingNode() && toolCallsNode.isArray()) {
                toolCalls = objectMapper.convertValue(toolCallsNode, new TypeReference<>() {});
            }

            conversationHistory.add(new OpenAiApiTypes.ChatMessage("assistant", content, null, null, toolCalls));

            if (toolCalls != null && !toolCalls.isEmpty()) {
                log.info("AI gọi Tool: {}", toolCalls.get(0).function().name());
                
                for (OpenAiApiTypes.ToolCall tc : toolCalls) {
                    String toolName = tc.function().name();
                    String args = tc.function().arguments();
                    
                    String toolResult = toolExecutorService.executeTool(toolName, args);
                    
                    conversationHistory.add(new OpenAiApiTypes.ChatMessage("tool", toolResult, toolName, tc.id(), null));
                }
                
                return executeAiLoop(iteration + 1);
            }

            return content != null ? content : "Tôi không chắc phải trả lời thế nào.";

        } catch (Exception e) {
            log.error("LM Studio API Error", e);
            return "Lỗi kết nối tới mô hình AI nội bộ. Vui lòng kiểm tra LM Studio: " + e.getMessage();
        }
    }
}
