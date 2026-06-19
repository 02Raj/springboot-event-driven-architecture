package com.eda.repository;

import com.eda.entity.EventLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EventLogRepository extends JpaRepository<EventLog, Long> {
    List<EventLog> findAllByOrderByProcessedAtDesc();
    List<EventLog> findByEventType(String eventType);
}
