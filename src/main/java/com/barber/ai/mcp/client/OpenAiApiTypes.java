package com.barber.ai.mcp.client;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;
import java.util.Map;

public class OpenAiApiTypes {

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record ChatMessage(String role, Object content, String name, String tool_call_id, List<ToolCall> tool_calls) {}

    public record TextContent(String type, String text) {
        public TextContent(String text) {
            this("text", text);
        }
    }

    public record ImageContent(String type, ImageUrl image_url) {
        public ImageContent(String base64Url) {
            this("image_url", new ImageUrl(base64Url));
        }
    }

    public record ImageUrl(String url) {}

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record ToolCall(String id, String type, FunctionCall function) {}

    public record FunctionCall(String name, String arguments) {}

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record ChatRequest(String model, List<ChatMessage> messages, List<Tool> tools, Double temperature) {}

    public record Tool(String type, FunctionDef function) {}

    public record FunctionDef(String name, String description, Map<String, Object> parameters) {}
}
