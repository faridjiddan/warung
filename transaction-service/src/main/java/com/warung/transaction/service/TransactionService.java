package com.warung.transaction.service;

import java.util.List;

import com.warung.transaction.dto.CreateTransactionDto;
import com.warung.transaction.dto.TransactionResponseDto;

public interface TransactionService {

    TransactionResponseDto createTransaction(CreateTransactionDto dto, String cashierName);

    List<TransactionResponseDto> getAllTransactions();

    TransactionResponseDto getTransactionByInvoiceNo(String invoiceNo);
}