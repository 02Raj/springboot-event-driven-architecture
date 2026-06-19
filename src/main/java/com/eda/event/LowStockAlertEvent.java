package com.eda.event;

import lombok.Getter;

@Getter
public class LowStockAlertEvent extends DomainEvent {

    private final Long productId;
    private final String productName;
    private final Integer currentStock;
    private final Integer threshold;

    public LowStockAlertEvent(Object source,
                              Long productId,
                              String productName,
                              Integer currentStock,
                              Integer threshold) {
        super(source, "LOW_STOCK_ALERT");
        this.productId = productId;
        this.productName = productName;
        this.currentStock = currentStock;
        this.threshold = threshold;
    }
}
