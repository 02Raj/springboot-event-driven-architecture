package com.eda.event;

import lombok.Getter;
import java.math.BigDecimal;

@Getter
public class OrderCancelledEvent extends DomainEvent {

    private final Long orderId;
    private final Long userId;
    private final String userEmail;
    private final String reason;
    private final BigDecimal refundAmount;

    public OrderCancelledEvent(Object source,
                               Long orderId,
                               Long userId,
                               String userEmail,
                               String reason,
                               BigDecimal refundAmount) {
        super(source, "ORDER_CANCELLED");
        this.orderId = orderId;
        this.userId = userId;
        this.userEmail = userEmail;
        this.reason = reason;
        this.refundAmount = refundAmount;
    }
}
