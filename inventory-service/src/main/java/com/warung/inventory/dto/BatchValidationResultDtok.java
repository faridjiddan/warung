package com.warung.inventory.dto;

import java.util.UUID;

import lombok.Data;

@Data
public class BatchValidationResultDtok {

    private UUID productId;
    private UUID productUnitId;
    private String productName;
    private String unitName;
    private int qty; 
    private int conversionQty;
    private int unitPrice;
    private int subtotal;
}
