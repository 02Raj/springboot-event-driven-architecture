package com.eda.consumer;

import com.eda.event.*;
import com.eda.service.EventLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * ============================================================
 * 📦 INVENTORY CONSUMER
 * ============================================================
 * Another consumer that listens to OrderPlacedEvent.
 * The producer has absolutely no idea that this is also listening!
 * THIS IS LOOSE COUPLING!
 * ============================================================
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class InventoryConsumer {

    private final EventLogService eventLogService;

    /**
     * Update inventory after order is placed
     * (Actual stock is already reduced by OrderService,
     *  this notifies the warehouse management system)
     */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onOrderPlaced(OrderPlacedEvent event) {
        log.info("📦 [INVENTORY] Updating warehouse for order={}, product={}, qty={}",
                event.getOrderId(), event.getProductName(), event.getQuantity());

        try {
            // Real code: Warehouse API call or Kafka message
            simulateWarehouseUpdate(event.getProductName(), event.getQuantity(), "RESERVED");

            eventLogService.logSuccess(
                event,
                "InventoryConsumer.onOrderPlaced",
                "Warehouse updated: " + event.getProductName() + " -" + event.getQuantity()
            );
        } catch (Exception e) {
            eventLogService.logFailure(event, "InventoryConsumer.onOrderPlaced", e.getMessage());
        }
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onOrderCancelled(OrderCancelledEvent event) {
        log.info("📦 [INVENTORY] Restoring stock for cancelled order={}", event.getOrderId());

        try {
            simulateWarehouseUpdate("product", 0, "RELEASED");

            eventLogService.logSuccess(event, "InventoryConsumer.onOrderCancelled",
                    "Stock restored for order: " + event.getOrderId());
        } catch (Exception e) {
            eventLogService.logFailure(event, "InventoryConsumer.onOrderCancelled", e.getMessage());
        }
    }

    @Async
    @EventListener
    public void onLowStockAlert(LowStockAlertEvent event) {
        log.warn("📦 [INVENTORY] Low stock! Auto-creating purchase order for: {}",
                event.getProductName());

        try {
            // Real code: ERP system mein purchase order banao
            log.info("📦 [INVENTORY] Purchase order created for {} units of {}",
                    50, event.getProductName());

            eventLogService.logSuccess(event, "InventoryConsumer.onLowStockAlert",
                    "PO created for: " + event.getProductName());
        } catch (Exception e) {
            eventLogService.logFailure(event, "InventoryConsumer.onLowStockAlert", e.getMessage());
        }
    }

    private void simulateWarehouseUpdate(String product, int qty, String action) {
        try { Thread.sleep(150); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
        log.info("🏭 [WAREHOUSE] {} {} units of '{}'", action, qty, product);
    }
}


/**
 * ============================================================
 * 📊 ANALYTICS CONSUMER
 * ============================================================
 * Sales data track karta hai — completely independent!
 * ============================================================
 */
@Component
@RequiredArgsConstructor
@Slf4j
class AnalyticsConsumer {

    private final EventLogService eventLogService;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onOrderPlaced(OrderPlacedEvent event) {
        log.info("📊 [ANALYTICS] Recording sale: ₹{} for {}",
                event.getTotalAmount(), event.getProductName());

        try {
            // Real code: Insert in BigQuery, Elasticsearch, or analytics DB
            log.info("📊 [ANALYTICS] Dashboard updated — Daily revenue +₹{}", event.getTotalAmount());

            eventLogService.logSuccess(
                event,
                "AnalyticsConsumer.onOrderPlaced",
                "Sale recorded: ₹" + event.getTotalAmount()
            );
        } catch (Exception e) {
            eventLogService.logFailure(event, "AnalyticsConsumer.onOrderPlaced", e.getMessage());
        }
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onOrderCancelled(OrderCancelledEvent event) {
        log.info("📊 [ANALYTICS] Recording cancellation for order={}", event.getOrderId());

        try {
            log.info("📊 [ANALYTICS] Cancellation rate updated");

            eventLogService.logSuccess(event, "AnalyticsConsumer.onOrderCancelled",
                    "Cancellation recorded: order=" + event.getOrderId());
        } catch (Exception e) {
            eventLogService.logFailure(event, "AnalyticsConsumer.onOrderCancelled", e.getMessage());
        }
    }

    @Async
    @EventListener
    public void onUserRegistered(UserRegisteredEvent event) {
        log.info("📊 [ANALYTICS] New user registered: {}", event.getEmail());

        try {
            log.info("📊 [ANALYTICS] User growth metric updated");

            eventLogService.logSuccess(event, "AnalyticsConsumer.onUserRegistered",
                    "New user tracked: " + event.getEmail());
        } catch (Exception e) {
            eventLogService.logFailure(event, "AnalyticsConsumer.onUserRegistered", e.getMessage());
        }
    }
}


/**
 * ============================================================
 * 🎁 REWARD POINTS CONSUMER
 * ============================================================
 * Reward user with points on order and registration
 * ============================================================
 */
@Component
@RequiredArgsConstructor
@Slf4j
class RewardPointsConsumer {

    private final EventLogService eventLogService;
    private final com.eda.repository.AppUserRepository userRepository;

    private static final int POINTS_PER_100_RS = 10;
    private static final int WELCOME_POINTS = 100;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onOrderPlaced(OrderPlacedEvent event) {
        log.info("🎁 [REWARDS] Calculating points for user={}", event.getUserId());

        try {
            int points = event.getTotalAmount()
                    .divide(java.math.BigDecimal.valueOf(100))
                    .multiply(java.math.BigDecimal.valueOf(POINTS_PER_100_RS))
                    .intValue();

            userRepository.findById(event.getUserId()).ifPresent(user -> {
                user.setRewardPoints(user.getRewardPoints() + points);
                userRepository.save(user);
                log.info("🎁 [REWARDS] User {} earned {} points! Total: {}",
                        user.getName(), points, user.getRewardPoints());
            });

            eventLogService.logSuccess(event, "RewardPointsConsumer.onOrderPlaced",
                    "Points awarded: " + points);
        } catch (Exception e) {
            eventLogService.logFailure(event, "RewardPointsConsumer.onOrderPlaced", e.getMessage());
        }
    }

    @Async
    @EventListener
    public void onUserRegistered(UserRegisteredEvent event) {
        log.info("🎁 [REWARDS] Adding welcome points for user={}", event.getUserId());

        try {
            userRepository.findById(event.getUserId()).ifPresent(user -> {
                user.setRewardPoints(WELCOME_POINTS);
                userRepository.save(user);
                log.info("🎁 [REWARDS] {} welcome points added for {}", WELCOME_POINTS, user.getName());
            });

            eventLogService.logSuccess(event, "RewardPointsConsumer.onUserRegistered",
                    "Welcome points added: " + WELCOME_POINTS);
        } catch (Exception e) {
            eventLogService.logFailure(event, "RewardPointsConsumer.onUserRegistered", e.getMessage());
        }
    }
}
