package com.warung.transaction.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.warung.transaction.dto.ApiResponse;
import com.warung.transaction.dto.CreateTransactionDto;
import com.warung.transaction.dto.TransactionResponseDto;
import com.warung.transaction.service.TransactionService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping
    public ResponseEntity<ApiResponse<TransactionResponseDto>> createTransaction(
            @Valid @RequestBody CreateTransactionDto dto,
            Principal principal) {
        TransactionResponseDto result = transactionService.createTransaction(dto, principal.getName());
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Transaksi berhasil diproses", result));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<TransactionResponseDto>>> getAllTransactions() {
        return ResponseEntity.ok(
                ApiResponse.success("Daftar transaksi berhasil diambil",
                        transactionService.getAllTransactions()));
    }

    @GetMapping("/{invoiceNo}")
    public ResponseEntity<ApiResponse<TransactionResponseDto>> getTransactionByInvoiceNo(
            @PathVariable String invoiceNo) {
        return ResponseEntity.ok(
                ApiResponse.success("Detail transaksi berhasil diambil",
                        transactionService.getTransactionByInvoiceNo(invoiceNo)));
    }
}