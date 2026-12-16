package com.warung.inventory.dto;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateUnitPriceDto {

    @NotNull(message = "ID product wajib diisi")
    private UUID productId;

    @NotNull(message = "ID product unit wajib diisi")
    private UUID productUnitId;

    @NotNull(message = "Harga jual baru wajib diisi")
    @DecimalMin(value = "0.0", inclusive = false, message = "Harga jual harus lebih dari 0")
    private BigDecimal sellPrice;
}