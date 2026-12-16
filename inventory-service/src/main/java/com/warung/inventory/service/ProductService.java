package com.warung.inventory.service;

import java.util.List;
import java.util.UUID;

import com.warung.inventory.dto.BatchValidationItemDto;
import com.warung.inventory.dto.BatchValidationResultDto;
import com.warung.inventory.dto.CreateProductDto;
import com.warung.inventory.dto.CreateProductUnitDto;
import com.warung.inventory.dto.ProductResponseDto;
import com.warung.inventory.dto.RestockDto;
import com.warung.inventory.dto.StockMovementResponseDto;
import com.warung.inventory.dto.UpdateUnitPriceDto;
import com.warung.inventory.repository.ProductRepository.RestockRecommendation;

public interface ProductService {

    ProductResponseDto createProduct(CreateProductDto productDto);

    ProductResponseDto addProductUnit(CreateProductUnitDto productUnitDto);

    ProductResponseDto restockProduct(RestockDto restockDto);

    ProductResponseDto updateUnitPrice(UpdateUnitPriceDto updateUnitPriceDto);

    List<BatchValidationResultDto> validateBatch(List<BatchValidationItemDto> validationItemDtos);

    List<RestockRecommendation> getRestockRecommendations();

    List<ProductResponseDto> getAllProducts();

    List<StockMovementResponseDto> getProductStockHistory(UUID productId);
}