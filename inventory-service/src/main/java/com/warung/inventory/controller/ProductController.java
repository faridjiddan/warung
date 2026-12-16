package com.warung.inventory.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.warung.inventory.dto.ApiResponse;
import com.warung.inventory.dto.BatchValidationItemDto;
import com.warung.inventory.dto.BatchValidationResultDto;
import com.warung.inventory.dto.CreateProductDto;
import com.warung.inventory.dto.CreateProductUnitDto;
import com.warung.inventory.dto.ProductResponseDto;
import com.warung.inventory.dto.RestockDto;
import com.warung.inventory.dto.StockMovementResponseDto;
import com.warung.inventory.dto.UpdateUnitPriceDto;
import com.warung.inventory.repository.ProductRepository.RestockRecommendation;
import com.warung.inventory.service.ProductService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;

@Validated
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping
    public ResponseEntity<ApiResponse<ProductResponseDto>> createProduct(
            @Valid @RequestBody CreateProductDto request) {
        ProductResponseDto created = productService.createProduct(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Produk berhasil ditambahkan", created));
    }

    @PostMapping("/units")
    public ResponseEntity<ApiResponse<ProductResponseDto>> addProductUnit(
            @Valid @RequestBody CreateProductUnitDto productUnitDto) {
        ProductResponseDto response = productService.addProductUnit(productUnitDto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Satuan produk berhasil ditambahkan", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ProductResponseDto>>> getAllProducts() {
        List<ProductResponseDto> products = productService.getAllProducts();
        return ResponseEntity.ok(ApiResponse.success("Daftar produk berhasil diambil", products));
    }

    @PostMapping("/restock")
    public ResponseEntity<ApiResponse<ProductResponseDto>> restockProduct(
            @Valid @RequestBody RestockDto request) {
        ProductResponseDto updated = productService.restockProduct(request);
        return ResponseEntity.ok(ApiResponse.success("Stok produk berhasil ditambahkan", updated));
    }

    @PatchMapping("/units/price")
    public ResponseEntity<ApiResponse<ProductResponseDto>> updateUnitPrice(
            @Valid @RequestBody UpdateUnitPriceDto dto) {
        ProductResponseDto result = productService.updateUnitPrice(dto);
        return ResponseEntity.ok(ApiResponse.success("Harga satuan berhasil diperbarui", result));
    }

    @PostMapping("/validate-batch")
    public ResponseEntity<ApiResponse<List<BatchValidationResultDto>>> validateBatch(
            @NotEmpty(message = "Daftar belanja tidak boleh kosong")
            @RequestBody List<@Valid BatchValidationItemDto> items) {
        List<BatchValidationResultDto> validatedItems = productService.validateBatch(items);
        return ResponseEntity.ok(ApiResponse.success("Validasi stok berhasil", validatedItems));
    }

    @GetMapping("/restock-recommendations")
    public ResponseEntity<ApiResponse<List<RestockRecommendation>>> getRestockRecommendations() {
        List<RestockRecommendation> recommendations = productService.getRestockRecommendations();
        return ResponseEntity.ok(ApiResponse.success("Rekomendasi kulakan berhasil diambil", recommendations));
    }

    @GetMapping("/{id}/movements")
    public ResponseEntity<ApiResponse<List<StockMovementResponseDto>>> getProductStockHistory(
            @PathVariable UUID id) {
        List<StockMovementResponseDto> movements = productService.getProductStockHistory(id);
        return ResponseEntity.ok(ApiResponse.success("Riwayat mutasi stok berhasil diambil", movements));
    }
}