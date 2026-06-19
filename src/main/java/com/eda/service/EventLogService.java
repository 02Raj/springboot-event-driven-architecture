package com.eda.service;

import com.eda.entity.EventLog;
import com.eda.event.DomainEvent;
import com.eda.repository.Repositories;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * EventLog service — har event ko DB mein record karta hai
 * Sabhi consumers ise use karte hain logging ke liye
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EventLogService {

    private final com.eda.repository.EventLogRepository eventLogRepository;

    public void logSuccess(DomainEvent event, String consumer, String payload) {
        EventLog logEntry = EventLog.builder()
                .eventId(event.getEventId())
                .eventType(event.getEventType())
                .consumer(consumer)
                .status("SUCCESS")
                .payload(payload)
                .build();
        eventLogRepository.save(logEntry);
        log.info("✅ [{}] processed by {} | eventId={}",
                event.getEventType(), consumer, event.getEventId());
    }

    public void logFailure(DomainEvent event, String consumer, String error) {
        EventLog logEntry = EventLog.builder()
                .eventId(event.getEventId())
                .eventType(event.getEventType())
                .consumer(consumer)
                .status("FAILED")
                .errorMessage(error)
                .build();
        eventLogRepository.save(logEntry);
        log.error("❌ [{}] FAILED at {} | eventId={} | error={}",
                event.getEventType(), consumer, event.getEventId(), error);
    }

    public List<EventLog> getAllLogs() {
        return eventLogRepository.findAllByOrderByProcessedAtDesc();
    }
}
