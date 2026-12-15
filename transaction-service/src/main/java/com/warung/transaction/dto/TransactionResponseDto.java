package com.warung.transaction.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.warung.transaction.entity.Transaction.PaymentMethod;

public record TransactionResponseDto(
        UUID id,
        String invoiceNo,
        PaymentMethod paymentMethod,
        BigDecimal totalAmount,
        BigDecimal paidAmount,
        BigDecimal changeAmount,
        String cashierName,
        LocalDateTime createdAt,
        List<ItemResponse> items
) {
    public record ItemResponse(
            UUID id,
            UUID productId,
            UUID productUnitId,
            String productName,
            String unitName,
            int qty,
            int conversionQty,
            BigDecimal unitPrice,
            BigDecimal subtotal
    ) {}
}