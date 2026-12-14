package com.warung.inventory.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class CreateProductDto {

    @NotBlank(message = "Kode SKU wajib diisi")
    private String skuCode;

    @NotBlank(message = "Nama produk wajib diisi")
    private String name;

    @NotBlank(message = "Satuan dasar wajib diisi")
    private String baseUnit;

    @Min(value = 0, message = "Stok awal tidak boleh negatif")
    private int stockQty;

    @Min(value = 0, message = "Stok minimum tidak boleh negatif")
    private int minStock;

    @Valid
    @NotEmpty(message = "Produk minimal harus memiliki 1 satuan jual")
    private List<CreateProductUnitDto> units;

}