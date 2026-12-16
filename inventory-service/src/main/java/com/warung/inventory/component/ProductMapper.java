package com.warung.inventory.component;

import java.util.List;

import org.springframework.stereotype.Component;

import com.warung.inventory.dto.ProductResponseDto;
import com.warung.inventory.dto.StockMovementResponseDto;
import com.warung.inventory.entity.Product;
import com.warung.inventory.entity.ProductUnit;
import com.warung.inventory.entity.StockMovement;

@Component
public class ProductMapper {

    public ProductResponseDto toProductResponse(Product product, List<ProductUnit> units) {
        List<ProductResponseDto.UnitItem> unitItems = units.stream()
                .map(u -> new ProductResponseDto.UnitItem(
                        u.getId(),
                        u.getUnitName(),
                        u.getConversionQty(),
                        u.getSellPrice(),
                        u.getCreatedAt(),
                        u.getUpdatedAt()
                ))
                .toList();

        return new ProductResponseDto(
                product.getId(),
                product.getSkuCode(),
                product.getName(),
                product.getBaseUnit(),
                product.getStockQty(),
                product.getMinStock(),
                product.isActive(),
                unitItems,
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }

    public StockMovementResponseDto toMovementResponse(StockMovement movement) {
        return new StockMovementResponseDto(
                movement.getId(),
                movement.getReferenceNo(),
                movement.getType(),
                movement.getQtyChange(),
                movement.getCreatedAt()
        );
    }
}