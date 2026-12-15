package com.warung.transaction.mapper;

import java.util.List;

import org.springframework.stereotype.Component;

import com.warung.transaction.dto.TransactionResponseDto;
import com.warung.transaction.entity.Transaction;
import com.warung.transaction.entity.TransactionItem;

@Component
public class TransactionMapper {

    public TransactionResponseDto toResponseDto(Transaction transaction) {
        List<TransactionResponseDto.ItemResponse> itemResponses = transaction.getItems().stream()
                .map(this::toItemResponse)
                .toList();

        return new TransactionResponseDto(
                transaction.getId(),
                transaction.getInvoiceNo(),
                transaction.getPaymentMethod(),
                transaction.getTotalAmount(),
                transaction.getPaidAmount(),
                transaction.getChangeAmount(),
                transaction.getCashierName(),
                transaction.getCreatedAt(),
                itemResponses
        );
    }

    private TransactionResponseDto.ItemResponse toItemResponse(TransactionItem item) {
        return new TransactionResponseDto.ItemResponse(
                item.getId(),
                item.getProductId(),
                item.getProductUnitId(),
                item.getProductName(),
                item.getUnitName(),
                item.getQty(),
                item.getConversionQty(),
                item.getUnitPrice(),
                item.getSubtotal()
        );
    }
}