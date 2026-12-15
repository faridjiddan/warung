package com.warung.transaction.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.warung.transaction.entity.Transaction;

public interface TransactionRepository extends JpaRepository<Transaction, UUID> {

    @EntityGraph(attributePaths = "items")
    Optional<Transaction> findByInvoiceNo(String invoiceNo);

    @EntityGraph(attributePaths = "items")
    List<Transaction> findAllByOrderByCreatedAtDesc();
}