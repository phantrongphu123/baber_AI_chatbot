package com.barber.ai.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "conversation_log")
@Getter
@Setter
public class ConversationLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "client_id", nullable = false)
    private String clientId;

    @Column(name = "role", nullable = false)
    private String role; // "system", "user", "assistant", "tool"

    @Column(name = "content", columnDefinition = "TEXT")
    private String content;

    @Column(name = "tool_name")
    private String toolName;

    @Column(name = "tool_call_id")
    private String toolCallId;
    
    @Column(name = "tool_calls_json", columnDefinition = "TEXT")
    private String toolCallsJson;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}
