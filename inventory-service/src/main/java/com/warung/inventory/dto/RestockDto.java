package com.warung.inventory.dto;

import java.util.UUID;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RestockDto {

    @NotNull(message = "ID product wajib diisi")
    private UUID productId;

    @NotNull(message = "ID product unit wajib diisi")
    private UUID productUnitId;

    @Min(value = 1, message = "Jumlah barang minimal satu")
    private int qty;

    @NotBlank(message = "Nomor nota wajib diisi")
    private String referenceNo;

}