package com.warung.inventory.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.warung.inventory.entity.ProductUnit;

public interface ProductUnitRepository extends JpaRepository<ProductUnit, UUID> {

    Optional<ProductUnit> findByIdAndProductId(UUID id, UUID productId);

    List<ProductUnit> findByProductId(UUID productId);

    boolean existsByProductIdAndUnitNameIgnoreCase(UUID productId, String unitName);

}