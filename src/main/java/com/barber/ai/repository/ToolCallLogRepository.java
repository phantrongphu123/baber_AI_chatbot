package com.barber.ai.repository;

import com.barber.ai.entity.ToolCallLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ToolCallLogRepository extends JpaRepository<ToolCallLog, Long> {
}
