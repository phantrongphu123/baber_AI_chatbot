package com.barber.ai.controller;

import com.barber.ai.mcp.client.LmStudioClientService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final LmStudioClientService lmStudioClientService;

    @PostMapping
    public Map<String, String> chat(@RequestBody Map<String, String> request) {
        String clientId = request.get("clientId");
        String userMessage = request.get("message");
        String imageUrl = request.get("imageUrl");
        
        if (clientId == null || clientId.trim().isEmpty()) {
            return Map.of("response", "Vui lòng cung cấp clientId.");
        }
        
        if ((userMessage == null || userMessage.trim().isEmpty()) && (imageUrl == null || imageUrl.trim().isEmpty())) {
            return Map.of("response", "Vui lòng nhập nội dung tin nhắn hoặc tải ảnh lên.");
        }
        
        String aiResponse = lmStudioClientService.chat(clientId, userMessage, imageUrl);
        return Map.of("response", aiResponse);
    }
}
