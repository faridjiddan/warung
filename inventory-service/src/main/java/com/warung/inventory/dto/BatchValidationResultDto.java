package com.warung.inventory.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record BatchValidationResultDto(
        UUID productId,
        UUID productUnitId,
        String productName,
        String unitName,
        int qty,
        int conversionQty,
        BigDecimal unitPrice,
        BigDecimal subtotal
) {
}