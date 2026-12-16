package com.warung.transaction.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.warung.transaction.client.InventoryClient;
import com.warung.transaction.dto.CreateTransactionDto;
import com.warung.transaction.dto.InventoryValidationRequestDto;
import com.warung.transaction.dto.InventoryValidationResultDto;
import com.warung.transaction.dto.TransactionResponseDto;
import com.warung.transaction.entity.Transaction;
import com.warung.transaction.entity.TransactionItem;
import com.warung.transaction.event.TransactionCompletedEvent;
import com.warung.transaction.kafka.TransactionEventProducer;
import com.warung.transaction.mapper.TransactionMapper;
import com.warung.transaction.repository.TransactionRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private static final DateTimeFormatter INVOICE_DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final TransactionRepository transactionRepository;
    private final InventoryClient inventoryClient;
    private final TransactionEventProducer eventProducer;
    private final TransactionMapper transactionMapper;

    @Override
    @Transactional
    public TransactionResponseDto createTransaction(CreateTransactionDto dto, String cashierName) {

        // Validate stock
        List<InventoryValidationRequestDto> validationRequests = dto.getItems().stream()
                .map(item -> new InventoryValidationRequestDto(
                        item.getProductId(),
                        item.getProductUnitId(),
                        item.getQty()))
                .toList();

        List<InventoryValidationResultDto> validatedItems = inventoryClient.validateBatch(validationRequests);

        // Calculate total amount
        BigDecimal totalAmount = validatedItems.stream()
                .map(InventoryValidationResultDto::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (dto.getPaidAmount().compareTo(totalAmount) < 0) {
            throw new IllegalArgumentException(
                    "Nominal pembayaran (" + dto.getPaidAmount()
                    + ") kurang dari total belanja (" + totalAmount + ")");
        }

        BigDecimal changeAmount = dto.getPaidAmount().subtract(totalAmount);

        // Save transaction
        Transaction transaction = new Transaction();
        transaction.setInvoiceNo(generateInvoiceNo());
        transaction.setPaymentMethod(dto.getPaymentMethod());
        transaction.setTotalAmount(totalAmount);
        transaction.setPaidAmount(dto.getPaidAmount());
        transaction.setChangeAmount(changeAmount);
        transaction.setCashierName(cashierName);

        for (InventoryValidationResultDto validated : validatedItems) {
            TransactionItem item = new TransactionItem();
            item.setProductId(validated.productId());
            item.setProductUnitId(validated.productUnitId());
            item.setProductName(validated.productName());
            item.setUnitName(validated.unitName());
            item.setQty(validated.qty());
            item.setConversionQty(validated.conversionQty());
            item.setUnitPrice(validated.unitPrice());
            item.setSubtotal(validated.subtotal());
            transaction.addItem(item);
        }

        Transaction savedTransaction = transactionRepository.saveAndFlush(transaction);

        // Produce event when transaction success
        List<TransactionCompletedEvent.SoldItemEvent> soldItems = savedTransaction.getItems().stream()
                .map(item -> new TransactionCompletedEvent.SoldItemEvent(
                        item.getProductId(),
                        item.getQty() * item.getConversionQty()))
                .toList();

        TransactionCompletedEvent event = new TransactionCompletedEvent(
                savedTransaction.getInvoiceNo(), soldItems);

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                eventProducer.publishTransactionCompleted(event);
            }
        });

        return transactionMapper.toResponseDto(savedTransaction);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponseDto> getAllTransactions() {
        return transactionRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(transactionMapper::toResponseDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public TransactionResponseDto getTransactionByInvoiceNo(String invoiceNo) {
        Transaction transaction = transactionRepository.findByInvoiceNo(invoiceNo)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Transaksi dengan invoice " + invoiceNo + " tidak ditemukan"));
        return transactionMapper.toResponseDto(transaction);
    }

    private String generateInvoiceNo() {
        String timestamp = LocalDateTime.now().format(INVOICE_DATE_FORMAT);
        String suffix = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        return "INV-" + timestamp + "-" + suffix;
    }
}