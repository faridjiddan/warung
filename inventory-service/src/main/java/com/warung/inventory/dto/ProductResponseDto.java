package com.warung.inventory.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;


public record ProductResponseDto(
        UUID id,
        String skuCode,
        String name,
        String baseUnit,
        int stockQty,
        int minStock,
        boolean active,
        List<UnitItem> units,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public record UnitItem(
            UUID id,
            String unitName,
            int conversionQty,
            BigDecimal sellPrice,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {}
}