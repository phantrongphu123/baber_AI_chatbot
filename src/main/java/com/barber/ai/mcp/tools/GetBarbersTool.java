package com.barber.ai.mcp.tools;

import com.barber.ai.service.BarberService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GetBarbersTool implements McpTool {
    private final BarberService barberService;
    private final ObjectMapper objectMapper;

    @Override
    public String getName() {
        return "get_barbers";
    }

    @Override
    public String getDescription() {
        return "Lấy danh sách thợ cắt tóc đang làm việc tại Barber Shop.";
    }

    @Override
    public String getParametersJsonSchema() {
        return "{\"type\": \"object\", \"properties\": {}}";
    }

    @Override
    public String execute(String argumentsJson) {
        try {
            return objectMapper.writeValueAsString(barberService.getAllActiveBarbers());
        } catch (Exception e) {
            return "{\"error\": \"Lỗi: " + e.getMessage() + "\"}";
        }
    }
}
