package com.barber.ai.config;

import com.barber.ai.entity.ConversationLog;
import com.barber.ai.repository.ConversationLogRepository;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.ChatMessageDeserializer;
import dev.langchain4j.data.message.ChatMessageSerializer;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class PersistentChatMemoryStore implements ChatMemoryStore {

    private final ConversationLogRepository conversationLogRepository;

    @Override
    public List<ChatMessage> getMessages(Object memoryId) {
        String clientId = (String) memoryId;
        List<ConversationLog> logs = conversationLogRepository.findByClientIdOrderByCreatedAtAsc(clientId);
        List<ChatMessage> messages = new ArrayList<>();
        
        for (ConversationLog log : logs) {
            try {
                // Chúng ta sẽ lưu toàn bộ ChatMessage dưới dạng JSON vào cột toolCallsJson để dễ quản lý
                // Hoặc serialize/deserialize chuẩn của LangChain4j
                if (log.getToolCallsJson() != null && log.getToolCallsJson().startsWith("{")) {
                    ChatMessage message = ChatMessageDeserializer.messageFromJson(log.getToolCallsJson());
                    messages.add(message);
                }
            } catch (Exception e) {
                // Bỏ qua lỗi parse
            }
        }
        return messages;
    }

    @Override
    public void updateMessages(Object memoryId, List<ChatMessage> messages) {
        String clientId = (String) memoryId;
        
        // Xóa log cũ
        conversationLogRepository.deleteByClientId(clientId);
        
        // Lưu log mới
        for (ChatMessage message : messages) {
            ConversationLog log = new ConversationLog();
            log.setClientId(clientId);
            log.setRole(message.type().name());
            log.setContent(message.text()); // Lưu text để debug dễ nhìn
            log.setToolCallsJson(ChatMessageSerializer.messageToJson(message)); // Lưu JSON chuẩn của LangChain4j
            conversationLogRepository.save(log);
        }
    }
    
    @Override
    public void deleteMessages(Object memoryId) {
        String clientId = (String) memoryId;
        conversationLogRepository.deleteByClientId(clientId);
    }
}
