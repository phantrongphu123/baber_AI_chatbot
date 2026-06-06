package com.barber.ai.mcp.tools;

import com.barber.ai.service.BookingService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class CheckAvailabilityTool implements McpTool {
    private final BookingService bookingService;
    private final ObjectMapper objectMapper;

    @Override
    public String getName() {
        return "check_availability";
    }

    @Override
    public String getDescription() {
        return "Kiểm tra lịch trống của một thợ cắt tóc cụ thể trong một ngày. Đầu vào cần có ID thợ, ngày cần đặt (YYYY-MM-DD), và tổng thời gian phục vụ (phút).";
    }

    @Override
    public String getParametersJsonSchema() {
        return """
        {
          "type": "object",
          "properties": {
            "barberId": {"type": "integer"},
            "date": {"type": "string", "description": "Ngày muốn đặt lịch (YYYY-MM-DD)"},
            "duration": {"type": "integer", "description": "Tổng thời gian của các dịch vụ (phút)"}
          },
          "required": ["barberId", "date", "duration"]
        }
        """;
    }

    @Override
    public String execute(String argumentsJson) {
        try {
            JsonNode args = objectMapper.readTree(argumentsJson);
            Long barberId = args.get("barberId").asLong();
            LocalDate date = LocalDate.parse(args.get("date").asText());
            int duration = args.get("duration").asInt();

            var availableSlots = bookingService.checkAvailability(barberId, date, duration);
            return objectMapper.writeValueAsString(availableSlots);
        } catch (Exception e) {
            return "{\"error\": \"Tham số không hợp lệ hoặc lỗi xử lý: " + e.getMessage() + "\"}";
        }
    }
}
