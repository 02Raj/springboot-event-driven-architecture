package com.eda.consumer;

import com.eda.event.DomainEventFactory.*;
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
 * 📧 EMAIL NOTIFICATION CONSUMER
 * ============================================================
 *
 * This class is ONLY responsible for sending emails.
 * Order placed? → Confirmation email
 * Order cancelled? → Cancellation email
 * User registered? → Welcome email
 *
 * IMPORTANT CONCEPTS:
 *
 * 1. @EventListener
 *    → Synchronous (will execute in the same thread)
 *    → Runs within the transaction itself
 *    → If an exception occurs, the main transaction rolls back
 *
 * 2. @Async + @EventListener
 *    → Executes in a separate thread (non-blocking)
 *    → Main method will not wait
 *    → @EnableAsync is required in the main class
 *
 * 3. @TransactionalEventListener
 *    → ⭐ USE THIS IN PRODUCTION!
 *    → Fires AFTER the transaction COMMITS
 *    → If the transaction rolls back, the event will not fire
 *    → Prevents the "email sent but order not saved" problem
 *
 * INTERVIEW POINT 💡:
 * Q: "Why do we use @TransactionalEventListener?"
 * A: Suppose the order is saved in the DB and the email is sent,
 *    but later the transaction is rolled back.
 *    The customer gets an email saying "Order placed!" but the order doesn't exist!
 *    @TransactionalEventListener(phase = AFTER_COMMIT) ensures
 *    that the email is sent only when the transaction successfully commits.
 * ============================================================
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class EmailNotificationConsumer {

    private final EventLogService eventLogService;

    // ============================================================
    // ORDER PLACED → Confirmation Email
    // @TransactionalEventListener + @Async = BEST COMBINATION
    // ============================================================

    @Async                          // ← Will run in a separate thread
    @TransactionalEventListener(    // ← Will fire only AFTER COMMIT
        phase = TransactionPhase.AFTER_COMMIT
    )
    public void onOrderPlaced(OrderPlacedEvent event) {
        log.info("📧 [EMAIL] Sending order confirmation to: {}", event.getUserEmail());

        try {
            // In real code, JavaMailSender is used here
            // Currently simulating
            simulateEmailSend(
                event.getUserEmail(),
                "Order Confirmation - #" + event.getOrderId(),
                String.format(
                    "Dear Customer,\n" +
                    "Your order for %d x %s has been placed!\n" +
                    "Total: ₹%s\n" +
                    "Delivery to: %s",
                    event.getQuantity(),
                    event.getProductName(),
                    event.getTotalAmount(),
                    event.getDeliveryAddress()
                )
            );

            eventLogService.logSuccess(
                event,
                "EmailNotificationConsumer.onOrderPlaced",
                "Email sent to: " + event.getUserEmail()
            );

        } catch (Exception e) {
            eventLogService.logFailure(event, "EmailNotificationConsumer.onOrderPlaced", e.getMessage());
            // NOTE: Do not throw an exception here!
            // The main transaction has already committed.
            // Exceptions won't rollback anything, they'll just add noise.
            // Use a Dead Letter Queue or a retry mechanism.
        }
    }

    // ============================================================
    // ORDER CANCELLED → Cancellation + Refund Email
    // ============================================================

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onOrderCancelled(OrderCancelledEvent event) {
        log.info("📧 [EMAIL] Sending cancellation email to: {}", event.getUserEmail());

        try {
            simulateEmailSend(
                event.getUserEmail(),
                "Order Cancellation - #" + event.getOrderId(),
                String.format(
                    "Your order #%d has been cancelled.\n" +
                    "Reason: %s\n" +
                    "Refund of ₹%s will be processed in 3-5 business days.",
                    event.getOrderId(),
                    event.getReason(),
                    event.getRefundAmount()
                )
            );

            eventLogService.logSuccess(event, "EmailNotificationConsumer.onOrderCancelled",
                    "Cancellation email sent to: " + event.getUserEmail());

        } catch (Exception e) {
            eventLogService.logFailure(event, "EmailNotificationConsumer.onOrderCancelled", e.getMessage());
        }
    }

    // ============================================================
    // USER REGISTERED → Welcome Email
    // Simple @EventListener — new user registered
    // Can also run after transaction commit
    // ============================================================

    @Async
    @EventListener
    public void onUserRegistered(UserRegisteredEvent event) {
        log.info("📧 [EMAIL] Sending welcome email to: {}", event.getEmail());

        try {
            simulateEmailSend(
                event.getEmail(),
                "Welcome to our platform, " + event.getUserName() + "!",
                String.format(
                    "Hello %s,\n" +
                    "Welcome aboard! Your account has been created.\n" +
                    "You've received 100 welcome reward points!\n" +
                    "Start shopping at: yourapp.com",
                    event.getUserName()
                )
            );

            eventLogService.logSuccess(event, "EmailNotificationConsumer.onUserRegistered",
                    "Welcome email sent to: " + event.getEmail());

        } catch (Exception e) {
            eventLogService.logFailure(event, "EmailNotificationConsumer.onUserRegistered", e.getMessage());
        }
    }

    // ============================================================
    // LOW STOCK ALERT → Admin Email
    // ============================================================

    @Async
    @EventListener
    public void onLowStockAlert(LowStockAlertEvent event) {
        log.warn("📧 [EMAIL] Sending low stock alert for: {}", event.getProductName());

        try {
            simulateEmailSend(
                "admin@yourapp.com",
                "⚠️ LOW STOCK ALERT: " + event.getProductName(),
                String.format(
                    "Stock Alert!\n" +
                    "Product: %s (ID: %d)\n" +
                    "Current Stock: %d\n" +
                    "Threshold: %d\n" +
                    "Please reorder immediately!",
                    event.getProductName(),
                    event.getProductId(),
                    event.getCurrentStock(),
                    event.getThreshold()
                )
            );

            eventLogService.logSuccess(event, "EmailNotificationConsumer.onLowStockAlert",
                    "Admin alert sent for product: " + event.getProductName());

        } catch (Exception e) {
            eventLogService.logFailure(event, "EmailNotificationConsumer.onLowStockAlert", e.getMessage());
        }
    }

    // ============================================================
    // Simulated email send (use JavaMailSender in real app)
    // ============================================================
    private void simulateEmailSend(String to, String subject, String body) {
        // Simulate network delay
        try { Thread.sleep(100); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }

        log.info("""
                ╔══════════════════════════════════
                ║ 📨 EMAIL SENT (simulated)
                ║ TO:      {}
                ║ SUBJECT: {}
                ╚══════════════════════════════════""", to, subject);
    }
}
