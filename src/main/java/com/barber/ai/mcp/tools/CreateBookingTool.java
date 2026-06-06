package com.barber.ai.mcp.tools;

import com.barber.ai.service.BookingService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class CreateBookingTool implements McpTool {
    private final BookingService bookingService;
    private final ObjectMapper objectMapper;

    @Override
    public String getName() {
        return "create_booking";
    }

    @Override
    public String getDescription() {
        return "Tạo một lịch hẹn mới cho khách hàng.";
    }

    @Override
    public String getParametersJsonSchema() {
        return """
        {
          "type": "object",
          "properties": {
            "customerName": {"type": "string"},
            "phone": {"type": "string"},
            "barberId": {"type": "integer"},
            "serviceIds": {
              "type": "array",
              "items": {"type": "integer"}
            },
            "date": {"type": "string", "description": "YYYY-MM-DD"},
            "startTime": {"type": "string", "description": "HH:mm"}
          },
          "required": ["customerName", "phone", "barberId", "serviceIds", "date", "startTime"]
        }
        """;
    }

    @Override
    public String execute(String argumentsJson) {
        try {
            JsonNode args = objectMapper.readTree(argumentsJson);
            String customerName = args.get("customerName").asText();
            String phone = args.get("phone").asText();
            Long barberId = args.get("barberId").asLong();
            List<Long> serviceIds = objectMapper.convertValue(args.get("serviceIds"), new TypeReference<List<Long>>() {});
            LocalDate date = LocalDate.parse(args.get("date").asText());
            LocalTime startTime = LocalTime.parse(args.get("startTime").asText());

            var response = bookingService.createBooking(customerName, phone, barberId, serviceIds, date, startTime);
            return objectMapper.writeValueAsString(response);
        } catch (Exception e) {
            return "{\"error\": \"Lỗi khi tạo booking: " + e.getMessage() + "\"}";
        }
    }
}
