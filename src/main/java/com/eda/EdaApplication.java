package com.eda;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * ============================================================
 * 🚀 EVENT-DRIVEN ARCHITECTURE DEMO
 * ============================================================
 *
 * Is project mein yeh sikhoge:
 *
 * CONCEPT 1 → What are events
 * CONCEPT 2 → Spring ApplicationEvent
 * CONCEPT 3 → EventPublisher (Producer)
 * CONCEPT 4 → @EventListener (Consumer)
 * CONCEPT 5 → @Async events (non-blocking)
 * CONCEPT 6 → @TransactionalEventListener
 * CONCEPT 7 → Event Payload design
 * CONCEPT 8 → Multiple consumers on a single event
 * CONCEPT 9 → Event sourcing pattern
 * CONCEPT 10 → Real scenario: Order placed → Email + Inventory + Analytics
 *
 * ============================================================
 *
 * @EnableAsync → Events are processed asynchronously
 * Without this, everything is synchronous (same thread)
 */
@SpringBootApplication
@EnableAsync        // ← REQUIRED for async event processing
public class EdaApplication {

    public static void main(String[] args) {
        SpringApplication.run(EdaApplication.class, args);
        System.out.println("""
                ╔══════════════════════════════════════════════════════╗
                ║   EVENT-DRIVEN ARCHITECTURE DEMO - READY! 🚀        ║
                ╠══════════════════════════════════════════════════════╣
                ║  API Endpoints:                                       ║
                ║   POST /api/orders          → Place an order          ║
                ║   GET  /api/orders          → View all orders         ║
                ║   GET  /api/orders/{id}     → Order by ID            ║
                ║   POST /api/users/register  → Register a user         ║
                ║   POST /api/products        → Create a product        ║
                ║   GET  /api/events/log      → View event history      ║
                ║                                                       ║
                ║  H2 Console: http://localhost:8080/h2-console        ║
                ╚══════════════════════════════════════════════════════╝
                """);
    }
}
