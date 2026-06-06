package com.barber.ai.mcp.tools;

import com.barber.ai.service.BookingService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CancelBookingTool implements McpTool {
    private final BookingService bookingService;
    private final ObjectMapper objectMapper;

    @Override
    public String getName() {
        return "cancel_booking";
    }

    @Override
    public String getDescription() {
        return "Hủy lịch hẹn của khách. Yêu cầu mã đặt lịch (bookingCode) và số điện thoại người đặt (để bảo mật).";
    }

    @Override
    public String getParametersJsonSchema() {
        return """
        {
          "type": "object",
          "properties": {
            "phone": {"type": "string"},
            "bookingCode": {"type": "string"}
          },
          "required": ["phone", "bookingCode"]
        }
        """;
    }

    @Override
    public String execute(String argumentsJson) {
        try {
            JsonNode args = objectMapper.readTree(argumentsJson);
            String phone = args.get("phone").asText();
            String bookingCode = args.get("bookingCode").asText();

            var response = bookingService.cancelBooking(phone, bookingCode);
            return objectMapper.writeValueAsString(response);
        } catch (Exception e) {
            return "{\"error\": \"Lỗi khi hủy lịch: " + e.getMessage() + "\"}";
        }
    }
}
