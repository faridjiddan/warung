package com.warung.inventory.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.warung.inventory.component.ProductMapper;
import com.warung.inventory.dto.BatchValidationItemDto;
import com.warung.inventory.dto.BatchValidationResultDto;
import com.warung.inventory.dto.CreateProductDto;
import com.warung.inventory.dto.CreateProductUnitDto;
import com.warung.inventory.dto.ProductResponseDto;
import com.warung.inventory.dto.RestockDto;
import com.warung.inventory.dto.StockMovementResponseDto;
import com.warung.inventory.dto.UpdateUnitPriceDto;
import com.warung.inventory.entity.Product;
import com.warung.inventory.entity.ProductUnit;
import com.warung.inventory.entity.StockMovement;
import com.warung.inventory.entity.StockMovement.MovementType;
import com.warung.inventory.repository.ProductRepository;
import com.warung.inventory.repository.ProductRepository.RestockRecommendation;
import com.warung.inventory.repository.ProductUnitRepository;
import com.warung.inventory.repository.StockMovementRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class ProductServiceImpl implements ProductService {


    private final ProductRepository productRepository;
    private final ProductUnitRepository productUnitRepository;
    private final StockMovementRepository stockMovementRepository;
    private final ProductMapper productMapper;

    @Override
    @Transactional
    public ProductResponseDto createProduct(CreateProductDto productDto) {
        String normalizedSku = productDto.getSkuCode().trim().toUpperCase();

        if (productRepository.existsBySkuCodeIgnoreCase(normalizedSku)) {
            throw new IllegalArgumentException("SKU sudah terdaftar: " + normalizedSku);
        }

        if (productDto.getUnits() == null || productDto.getUnits().isEmpty()) {
            throw new IllegalArgumentException("Produk minimal harus memiliki 1 satuan jual");
        }

        boolean hasBaseUnit = productDto.getUnits().stream()
                .anyMatch(u -> u.getConversionQty() == 1);
        if (!hasBaseUnit) {
            throw new IllegalArgumentException("Harus ada minimal 1 satuan dengan conversionQty = 1");
        }

        int initialStock = productDto.getStockQty();

        // Save product parent
        Product product = new Product();
        product.setName(productDto.getName().trim());
        product.setSkuCode(normalizedSku);
        product.setBaseUnit(productDto.getBaseUnit().trim());
        product.setStockQty(initialStock);
        product.setMinStock(productDto.getMinStock());
        product.setActive(true);

        Product savedProduct = productRepository.save(product);

        // Save multi-unit (ex: pcs = 1, sachet = 10)
        List<ProductUnit> units = productDto.getUnits().stream()
                .map(unitDto -> {
                    ProductUnit unit = new ProductUnit();
                    unit.setProduct(savedProduct);
                    unit.setUnitName(unitDto.getUnitName().trim());
                    unit.setConversionQty(unitDto.getConversionQty());
                    unit.setSellPrice(unitDto.getSellPrice());
                    return unit;
                })
                .toList();

        List<ProductUnit> savedUnits = productUnitRepository.saveAll(units);

        // Record initial stock movement
        if (initialStock > 0) {
            StockMovement initialMovement = new StockMovement();
            initialMovement.setProduct(savedProduct);
            initialMovement.setReferenceNo("INIT-" + normalizedSku);
            initialMovement.setType(MovementType.IN_RESTOCK);
            initialMovement.setQtyChange(initialStock);
            stockMovementRepository.save(initialMovement);
        }

        return productMapper.toProductResponse(savedProduct, savedUnits);
    }

    @Transactional
    @Override
    public ProductResponseDto addProductUnit(CreateProductUnitDto productUnitDto) {

        // Validate CreateProductUnitDto
        if (productUnitDto.getProductId() == null) {
            throw new IllegalArgumentException("ID produk wajib diisi");
        }

        if (productUnitDto.getConversionQty() < 2) {
            throw new IllegalArgumentException("Jumlah konversi satuan tambahan minimal 2");
        }

        // Get product
        Product product = productRepository.findById(productUnitDto.getProductId())
            .orElseThrow(() -> new IllegalArgumentException("Produk dengan ID " + productUnitDto.getProductId() + " tidak ditemukan"));

        // Check product unit exists
        String normalizedUnit = productUnitDto.getUnitName().trim();
        if (productUnitRepository.existsByProductIdAndUnitNameIgnoreCase(productUnitDto.getProductId(), normalizedUnit)) {
            throw new IllegalArgumentException("Satuan '" + normalizedUnit + "' sudah terdaftar pada produk ini");
        }

        // Save new product unit
        ProductUnit newUnit = new ProductUnit();
        newUnit.setProduct(product);
        newUnit.setUnitName(normalizedUnit);
        newUnit.setConversionQty(productUnitDto.getConversionQty());
        newUnit.setSellPrice(productUnitDto.getSellPrice()); 
        productUnitRepository.save(newUnit);

        List<ProductUnit> productUnits = productUnitRepository.findByProductId(product.getId());
        return productMapper.toProductResponse(product, productUnits);
    }

    @Transactional
    @Override
    public ProductResponseDto restockProduct(RestockDto restockDto) {
        ProductUnit productUnit = productUnitRepository
                .findByIdAndProductId(restockDto.getProductUnitId(), restockDto.getProductId())
                .orElseThrow(() -> new EntityNotFoundException("Produk atau satuan tidak ditemukan"));

        Product product = productUnit.getProduct();
        if (!product.isActive()) {
            throw new IllegalStateException("Produk sudah dinonaktifkan: " + product.getName());
        }

        // Convert to base unit
        int addedBaseQty = restockDto.getQty() * productUnit.getConversionQty();
        product.setStockQty(product.getStockQty() + addedBaseQty);
        Product updatedProduct = productRepository.save(product);

        // Record incoming stock
        StockMovement movement = new StockMovement();
        movement.setProduct(updatedProduct);
        movement.setReferenceNo(restockDto.getReferenceNo());
        movement.setType(MovementType.IN_RESTOCK);
        movement.setQtyChange(addedBaseQty);
        stockMovementRepository.save(movement);

        List<ProductUnit> units = productUnitRepository.findByProductId(updatedProduct.getId());
        return productMapper.toProductResponse(updatedProduct, units);
    }

    @Transactional
    @Override
    public ProductResponseDto updateUnitPrice(UpdateUnitPriceDto updateUnitPriceDto) {
        ProductUnit unit = productUnitRepository.findByIdAndProductId(updateUnitPriceDto.getProductUnitId(), updateUnitPriceDto.getProductId())
            .orElseThrow(() -> new IllegalArgumentException(
                "Satuan dengan ID " + updateUnitPriceDto.getProductUnitId() + " tidak ditemukan pada produk tersebut"));

        unit.setSellPrice(updateUnitPriceDto.getSellPrice());
        unit.setUpdatedAt(LocalDateTime.now());
        productUnitRepository.save(unit);

        Product product = unit.getProduct();
        List<ProductUnit> productUnits = productUnitRepository.findByProductId(product.getId());
        return productMapper.toProductResponse(product, productUnits);
    }

    @Transactional(readOnly = true)
    @Override
    public List<BatchValidationResultDto> validateBatch(List<BatchValidationItemDto> validationItemDtos) {
        // Save total required baseUnit per product (avoid one product inputted twice)
        Map<UUID, Integer> totalRequiredByProduct = new HashMap<>();

        // Cache product to avoid requery when stock checking
        Map<UUID, Product> productCache = new HashMap<>();
        List<BatchValidationResultDto> results = new ArrayList<>();

        for (BatchValidationItemDto item : validationItemDtos) {
            ProductUnit unit = productUnitRepository
                    .findByIdAndProductId(item.getProductUnitId(), item.getProductId())
                    .orElseThrow(() -> new EntityNotFoundException("Produk atau satuan tidak valid"));

            Product product = unit.getProduct();
            if (!product.isActive()) {
                throw new IllegalStateException("Produk sudah tidak aktif: " + product.getName());
            }

            int requiredBaseQty = item.getQty() * unit.getConversionQty();
            totalRequiredByProduct.merge(product.getId(), requiredBaseQty, Integer::sum);
            productCache.putIfAbsent(product.getId(), product);

            BigDecimal subtotal = unit.getSellPrice().multiply(BigDecimal.valueOf(item.getQty()));

            results.add(new BatchValidationResultDto(
                    product.getId(),
                    unit.getId(),
                    product.getName(),
                    unit.getUnitName(),
                    item.getQty(),
                    unit.getConversionQty(),
                    unit.getSellPrice(),
                    subtotal
            ));
        }

        // Validate total required each product does not exceed available stock
        for (Map.Entry<UUID, Integer> entry : totalRequiredByProduct.entrySet()) {
            Product product = productCache.get(entry.getKey());
            int totalRequired = entry.getValue();

            if (product.getStockQty() < totalRequired) {
                throw new IllegalStateException(
                        "Stok " + product.getName() + " tidak mencukupi (tersedia: "
                        + product.getStockQty() + " " + product.getBaseUnit()
                        + ", diminta: " + totalRequired + " " + product.getBaseUnit() + ")"
                );
            }
        }

        return results;
    }

    @Transactional(readOnly = true)
    @Override
    public List<RestockRecommendation> getRestockRecommendations() {
        return productRepository.findRestockRecommendations();
    }

    @Transactional(readOnly = true)
    @Override
    public List<ProductResponseDto> getAllProducts() {
        return productRepository.findAll().stream()
                .map(product -> productMapper.toProductResponse(
                        product,
                        productUnitRepository.findByProductId(product.getId())
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    @Override
    public List<StockMovementResponseDto> getProductStockHistory(UUID productId) {
        if (!productRepository.existsById(productId)) {
            throw new EntityNotFoundException("Produk tidak ditemukan dengan ID: " + productId);
        }

        return stockMovementRepository.findByProductIdOrderByCreatedAtDesc(productId).stream()
                .map(productMapper::toMovementResponse)
                .toList();
    }
}