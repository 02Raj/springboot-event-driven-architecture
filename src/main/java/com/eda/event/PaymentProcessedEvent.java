package com.eda.event;

import lombok.Getter;
import java.math.BigDecimal;

@Getter
public class PaymentProcessedEvent extends DomainEvent {

    private final Long orderId;
    private final String transactionId;
    private final BigDecimal amount;
    private final boolean success;
    private final String failureReason;

    public PaymentProcessedEvent(Object source,
                                 Long orderId,
                                 String transactionId,
                                 BigDecimal amount,
                                 boolean success,
                                 String failureReason) {
        super(source, "PAYMENT_PROCESSED");
        this.orderId = orderId;
        this.transactionId = transactionId;
        this.amount = amount;
        this.success = success;
        this.failureReason = failureReason;
    }
}
