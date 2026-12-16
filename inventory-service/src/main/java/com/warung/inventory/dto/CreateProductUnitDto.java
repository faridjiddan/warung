package com.warung.inventory.dto;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateProductUnitDto {

    private UUID productId;
    
    @NotBlank(message = "Nama satuan wajib diisi")
    private String unitName;

    @Min(value = 1, message = "Jumlah konversi minimal 1")
    private int conversionQty;

    @NotNull(message = "Harga jual wajib diisi")
    @DecimalMin(value = "0.0", inclusive = false, message = "Harga jual harus lebih dari 0")
    private BigDecimal sellPrice;
}
