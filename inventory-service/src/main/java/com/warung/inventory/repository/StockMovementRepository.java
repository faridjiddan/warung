package com.warung.inventory.repository;

import java.util.UUID;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.warung.inventory.entity.StockMovement;

public interface StockMovementRepository extends JpaRepository<StockMovement, UUID> {
    
    boolean existsByReferenceNo(String referenceNo);

    List<StockMovement> findByProductIdOrderByCreatedAtDesc(UUID productId);
}
