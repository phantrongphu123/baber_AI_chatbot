package com.barber.ai.mcp.tools;

import com.barber.ai.service.HaircutService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GetServicesTool implements McpTool {
    private final HaircutService haircutService;
    private final ObjectMapper objectMapper;

    @Override
    public String getName() {
        return "get_services";
    }

    @Override
    public String getDescription() {
        return "Lấy danh sách các dịch vụ cắt tóc hiện có kèm giá tiền và thời lượng.";
    }

    @Override
    public String getParametersJsonSchema() {
        return "{\"type\": \"object\", \"properties\": {}}";
    }

    @Override
    public String execute(String argumentsJson) {
        try {
            return objectMapper.writeValueAsString(haircutService.getAllActiveServices());
        } catch (Exception e) {
            return "{\"error\": \"Lỗi khi lấy dịch vụ: " + e.getMessage() + "\"}";
        }
    }
}
