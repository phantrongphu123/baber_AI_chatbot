package com.barber.ai.controller;

import com.barber.ai.mcp.client.BarberAiAssistant;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final BarberAiAssistant aiAssistant;

    @PostMapping(produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter chat(@RequestBody Map<String, String> request) {
        String clientId = request.get("clientId");
        String userMessage = request.get("message");
        // imageUrl is not fully supported out of the box in simple AiService without UserMessage wrapping, but for now we focus on text
        // String imageUrl = request.get("imageUrl"); 
        
        SseEmitter emitter = new SseEmitter(120000L); // 2 phút timeout

        if (clientId == null || clientId.trim().isEmpty()) {
            try {
                emitter.send(SseEmitter.event().data("Vui lòng cung cấp clientId."));
                emitter.complete();
            } catch (IOException e) {}
            return emitter;
        }
        
        if (userMessage == null || userMessage.trim().isEmpty()) {
            try {
                emitter.send(SseEmitter.event().data("Vui lòng nhập nội dung tin nhắn."));
                emitter.complete();
            } catch (IOException e) {}
            return emitter;
        }
        
        aiAssistant.chat(clientId, userMessage)
                .onNext(token -> {
                    try {
                        emitter.send(SseEmitter.event().data(token));
                    } catch (IOException e) {
                        emitter.completeWithError(e);
                    }
                })
                .onComplete(response -> emitter.complete())
                .onError(error -> {
                    try {
                        emitter.send(SseEmitter.event().data("Lỗi hệ thống: " + error.getMessage()));
                        emitter.completeWithError(error);
                    } catch (IOException e) {}
                })
                .start();

        return emitter;
    }
}
