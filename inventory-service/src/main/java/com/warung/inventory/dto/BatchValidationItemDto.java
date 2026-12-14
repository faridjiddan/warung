package com.warung.inventory.dto;

import java.util.UUID;

import lombok.Data;

@Data
public class BatchValidationItemDto {
    
    private UUID productId;
    private UUID productUnitId;
    private int qty;
}
