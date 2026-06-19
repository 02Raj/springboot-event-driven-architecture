package com.eda.event;

import lombok.Getter;
import java.math.BigDecimal;

@Getter
public class OrderPlacedEvent extends DomainEvent {

    private final Long orderId;
    private final Long userId;
    private final String userEmail;
    private final String productName;
    private final Integer quantity;
    private final BigDecimal totalAmount;
    private final String deliveryAddress;

    public OrderPlacedEvent(Object source,
                            Long orderId,
                            Long userId,
                            String userEmail,
                            String productName,
                            Integer quantity,
                            BigDecimal totalAmount,
                            String deliveryAddress) {
        super(source, "ORDER_PLACED");
        this.orderId = orderId;
        this.userId = userId;
        this.userEmail = userEmail;
        this.productName = productName;
        this.quantity = quantity;
        this.totalAmount = totalAmount;
        this.deliveryAddress = deliveryAddress;
    }
}
