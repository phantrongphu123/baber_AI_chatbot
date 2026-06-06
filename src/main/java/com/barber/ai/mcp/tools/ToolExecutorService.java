package com.barber.ai.mcp.tools;

import com.barber.ai.entity.ToolCallLog;
import com.barber.ai.repository.ToolCallLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ToolExecutorService {
    private final ToolRegistry toolRegistry;
    private final ToolCallLogRepository toolCallLogRepository;

    @Transactional
    public String executeTool(String toolName, String argumentsJson) {
        McpTool tool = toolRegistry.getTool(toolName);
        if (tool == null) {
            String errorMsg = "{\"error\": \"Tool không tồn tại: " + toolName + "\"}";
            logToolCall(toolName, argumentsJson, errorMsg, "ERROR", "Tool does not exist");
            return errorMsg;
        }

        String result;
        String status = "SUCCESS";
        String errorMsg = null;
        try {
            result = tool.execute(argumentsJson);
            if (result.contains("\"error\":")) {
                status = "ERROR";
                errorMsg = "Business/Validation Error";
            }
        } catch (Exception e) {
            result = "{\"error\": \"Execution failed: " + e.getMessage() + "\"}";
            status = "ERROR";
            errorMsg = e.getMessage();
        }

        logToolCall(toolName, argumentsJson, result, status, errorMsg);
        return result;
    }

    private void logToolCall(String toolName, String req, String res, String status, String error) {
        ToolCallLog log = new ToolCallLog();
        log.setToolName(toolName);
        log.setRequestPayload(req);
        log.setResponsePayload(res);
        log.setStatus(status);
        log.setErrorMessage(error);
        toolCallLogRepository.save(log);
    }
}
