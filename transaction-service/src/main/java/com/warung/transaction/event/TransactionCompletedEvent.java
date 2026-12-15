package com.warung.transaction.event;

import java.util.List;
import java.util.UUID;

public record TransactionCompletedEvent(
        String invoiceNo,
        List<SoldItemEvent> items
) {
    public record SoldItemEvent(
            UUID productId,
            int deductBaseQty
    ) {}
}