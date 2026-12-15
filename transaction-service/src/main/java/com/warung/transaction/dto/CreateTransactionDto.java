package com.warung.transaction.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import com.warung.transaction.entity.Transaction.PaymentMethod;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateTransactionDto {

    @NotNull(message = "Metode pembayaran wajib diisi")
    private PaymentMethod paymentMethod;

    @NotNull(message = "Nominal bayar wajib diisi")
    @DecimalMin(value = "0.01", message = "Nominal bayar harus lebih dari 0")
    private BigDecimal paidAmount;

    @Valid
    @NotEmpty(message = "Daftar item belanja tidak boleh kosong")
    private List<ItemRequest> items;

    @Data
    public static class ItemRequest {

        @NotNull(message = "Product ID wajib diisi")
        private UUID productId;

        @NotNull(message = "Product Unit ID wajib diisi")
        private UUID productUnitId;

        @Min(value = 1, message = "Jumlah beli minimal 1")
        private int qty;
    }
}
