package com.eda.event;

import lombok.Getter;

import java.math.BigDecimal;

/**
 * ============================================================
 * 📦 ALL DOMAIN EVENTS - IMPORTANT TO READ!
 * ============================================================
 *
 * Naming convention (IMPORTANT for interviews):
 *   → Use past tense: OrderPLACED, UserREGISTERED
 *   → Because event = "something that has already happened"
 *   → Future/present tense is incorrect: OrderPLACING ❌
 *
 * ============================================================
 */

// Events have been moved to separate public classes in this package.

public final class DomainEventFactory {

    private DomainEventFactory() {}

    public static OrderPlacedEvent orderPlaced(Object source,
                                               Long orderId, Long userId,
                                               String email, String product,
                                               Integer qty, BigDecimal total,
                                               String address) {
        return new OrderPlacedEvent(source, orderId, userId, email, product, qty, total, address);
    }

    public static OrderCancelledEvent orderCancelled(Object source,
                                                     Long orderId, Long userId,
                                                     String email, String reason,
                                                     BigDecimal refund) {
        return new OrderCancelledEvent(source, orderId, userId, email, reason, refund);
    }

    public static UserRegisteredEvent userRegistered(Object source,
                                                     Long userId, String name,
                                                     String email, String phone) {
        return new UserRegisteredEvent(source, userId, name, email, phone);
    }

    public static LowStockAlertEvent lowStockAlert(Object source,
                                                   Long productId, String name,
                                                   Integer stock, Integer threshold) {
        return new LowStockAlertEvent(source, productId, name, stock, threshold);
    }

    public static PaymentProcessedEvent paymentProcessed(Object source,
                                                         Long orderId, String txId,
                                                         BigDecimal amount, boolean ok,
                                                         String reason) {
        return new PaymentProcessedEvent(source, orderId, txId, amount, ok, reason);
    }
}
