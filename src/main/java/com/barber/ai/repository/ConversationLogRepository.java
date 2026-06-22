package com.barber.ai.repository;

import com.barber.ai.entity.ConversationLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Repository
public interface ConversationLogRepository extends JpaRepository<ConversationLog, Long> {
    List<ConversationLog> findByClientIdOrderByCreatedAtAsc(String clientId);
    
    @Transactional
    void deleteByClientId(String clientId);
}
