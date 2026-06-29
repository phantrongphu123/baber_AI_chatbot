package com.barber.ai.mcp.client; // You can refactor to client later if you want

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.TokenStream;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.spring.AiService;

@AiService
public interface BarberAiAssistant {
    
    @SystemMessage(fromResource = "/prompts/receptionist.txt")
    TokenStream chat(@MemoryId String clientId, @UserMessage String userMessage);
}
