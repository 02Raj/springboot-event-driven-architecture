package com.eda.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * ============================================================
 * 🎯 BASE DOMAIN EVENT
 * ============================================================
 *
 * Think of this class as a "wrapper"
 * that describes "what happened" in the system.
 *
 * Real world analogy:
 *   Place an order on Amazon -> "OrderPlaced" event is fired
 *   In the system, this event:
 *     → Notifies the Warehouse (check inventory)
 *     → Notifies the Email Service (send confirmation)
 *     → Notifies the Analytics service (track sales)
 *
 * INTERVIEW POINT 💡:
 * Q: "Why do we extend Spring's ApplicationEvent?"
 * A: Spring's ApplicationEventPublisher can only publish ApplicationEvent
 *    or its subclasses.
 *    In Java 17, plain Objects can also be published,
 *    but extending ApplicationEvent is best practice —
 *    source, timestamp, etc., are automatically available.
 *
 * ============================================================
 */
@Getter
public abstract class DomainEvent extends ApplicationEvent {

    // Unique ID for each event — for tracing
    private final String eventId;

    // When this event occurred
    private final LocalDateTime occurredAt;

    // Type of event — for easy filtering
    private final String eventType;

    protected DomainEvent(Object source, String eventType) {
        super(source);
        this.eventId = UUID.randomUUID().toString();
        this.occurredAt = LocalDateTime.now();
        this.eventType = eventType;
    }
}
