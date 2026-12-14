package com.warung.inventory.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import com.warung.inventory.entity.StockMovement.MovementType;

public record StockMovementResponseDto(
        UUID id,
        String referenceNo,
        MovementType type,
        int qtyChange,
        LocalDateTime createdAt
) {}