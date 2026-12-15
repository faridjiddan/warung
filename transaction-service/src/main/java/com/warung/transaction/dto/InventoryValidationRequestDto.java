package com.warung.transaction.dto;

import java.util.UUID;

public record InventoryValidationRequestDto(
        UUID productId,
        UUID productUnitId,
        int qty
) {}