package com.barber.ai.mcp.tools;

import com.barber.ai.service.HairstyleService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RecommendHairstylesTool implements McpTool {
    private final HairstyleService hairstyleService;
    private final ObjectMapper objectMapper;

    @Override
    public String getName() {
        return "recommend_hairstyles";
    }

    @Override
    public String getDescription() {
        return "Gợi ý kiểu tóc phù hợp dựa trên đặc trưng nhận diện được từ ảnh (khuôn mặt, loại tóc, độ dài). Hãy gọi tool này NGAY LẬP TỨC sau khi bạn phân tích xong ảnh của khách.";
    }

    @Override
    public String getParametersJsonSchema() {
        return """
        {
          "type": "object",
          "properties": {
            "faceShape": {"type": "string", "description": "Hình dáng khuôn mặt (vd: ROUND, SQUARE, OVAL, LONG)"},
            "hairType": {"type": "string", "description": "Loại tóc (vd: STRAIGHT, WAVY, CURLY, THIN, THICK)"},
            "hairLength": {"type": "string", "description": "Độ dài tóc hiện tại (vd: SHORT, MEDIUM, LONG)"}
          },
          "required": ["faceShape", "hairType", "hairLength"]
        }
        """;
    }

    @Override
    public String execute(String argumentsJson) {
        try {
            JsonNode args = objectMapper.readTree(argumentsJson);
            String faceShape = args.path("faceShape").asText("");
            String hairType = args.path("hairType").asText("");
            String hairLength = args.path("hairLength").asText("");

            var recommendations = hairstyleService.recommend(faceShape, hairType, hairLength);
            return objectMapper.writeValueAsString(recommendations);
        } catch (Exception e) {
            return "{\"error\": \"Lỗi khi tìm kiểu tóc: " + e.getMessage() + "\"}";
        }
    }
}
