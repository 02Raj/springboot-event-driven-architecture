package com.eda.consumer;

import com.eda.event.OrderPlacedEvent;
import com.eda.service.EventLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * ============================================================
 * 🚚 SHIPPING CONSUMER (PRACTICE TASK)
 * ============================================================
 * Handles automatic delivery creation when an order is placed.
 * Runs asynchronously and only after transaction commit.
 * ============================================================
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ShippingConsumer {

    private final EventLogService eventLogService;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onOrderPlaced(OrderPlacedEvent event) {

        log.info("🚚 [SHIPPING] Creating shipment for order={}, address={}",
                event.getOrderId(), event.getDeliveryAddress());

        try {
            // Shipping creation logic
            createShipment(event.getOrderId());

            eventLogService.logSuccess(
                    event,
                    "ShippingConsumer.onOrderPlaced",
                    "Shipment created for order: " + event.getOrderId()
            );

        } catch (Exception e) {
            log.error("❌ [SHIPPING] Failed to create shipment for order={}", event.getOrderId(), e);
            eventLogService.logFailure(
                    event,
                    "ShippingConsumer.onOrderPlaced",
                    e.getMessage()
            );
        }
    }

    private void createShipment(Long orderId) {
        log.info("🚚 Shipment created for order={}", orderId);
    }
}