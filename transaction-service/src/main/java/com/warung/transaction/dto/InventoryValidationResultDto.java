package com.warung.transaction.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record InventoryValidationResultDto(
        UUID productId,
        UUID productUnitId,
        String productName,
        String unitName,
        int qty,
        int conversionQty,
        BigDecimal unitPrice,
        BigDecimal subtotal
) {}