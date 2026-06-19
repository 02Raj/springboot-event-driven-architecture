package com.eda.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * ============================================================
 * EVENT LOG - Every event is recorded here
 * ============================================================
 *
 * INTERVIEW POINT 💡 - Event Sourcing Pattern:
 * Store every event -> the system maintains a complete history.
 * Audit trail, debugging, replay are all possible.
 * ============================================================
 */
@Entity
@Table(name = "event_log")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EventLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String eventId;      // UUID from DomainEvent

    @Column(nullable = false)
    private String eventType;    // ORDER_PLACED, USER_REGISTERED etc.

    @Column(nullable = false)
    private String consumer;     // Who processed it (EmailService, InventoryService)

    @Column(nullable = false)
    private String status;       // SUCCESS / FAILED

    @Column(columnDefinition = "TEXT")
    private String payload;      // Event data (JSON string)

    @Column(columnDefinition = "TEXT")
    private String errorMessage; // Failure reason if failed

    @CreationTimestamp
    private LocalDateTime processedAt;
}
