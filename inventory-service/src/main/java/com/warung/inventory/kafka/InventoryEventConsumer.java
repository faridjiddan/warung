package com.warung.inventory.kafka;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.warung.inventory.entity.Product;
import com.warung.inventory.entity.StockMovement;
import com.warung.inventory.entity.StockMovement.MovementType;
import com.warung.inventory.event.TransactionCompletedEvent;
import com.warung.inventory.repository.ProductRepository;
import com.warung.inventory.repository.StockMovementRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class InventoryEventConsumer {

    private final ProductRepository productRepository;
    private final StockMovementRepository stockMovementRepository;

    @Transactional
    @KafkaListener(topics = "transaction-completed", groupId = "inventory-group")
    public void handleTransactionCompleted(TransactionCompletedEvent event) {
        // Idempotency check to avoid double deduct stock
        if (stockMovementRepository.existsByReferenceNo(event.invoiceNo())) {
            log.warn("Event duplikat diabaikan untuk invoice: {}", event.invoiceNo());
            return;
        }

        // Reduce stock and record stock movement
        for (TransactionCompletedEvent.SoldItemEvent item : event.items()) {
            Product product = productRepository.findById(item.productId())
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Produk tidak ditemukan saat memproses invoice " + event.invoiceNo()));

            int remainingStock = product.getStockQty() - item.deductBaseQty();
            if (remainingStock < 0) {
                throw new IllegalStateException(
                        "Stok negatif terdeteksi pada produk " + product.getName()
                        + " untuk invoice " + event.invoiceNo());
            }

            product.setStockQty(remainingStock);
            productRepository.save(product);

            StockMovement movement = new StockMovement();
            movement.setProduct(product);
            movement.setReferenceNo(event.invoiceNo());
            movement.setType(MovementType.OUT_SALE);
            movement.setQtyChange(-item.deductBaseQty()); // negatif menandakan stok keluar
            stockMovementRepository.save(movement);
        }

        log.info("Stok berhasil dipotong untuk invoice: {}", event.invoiceNo());
    }
}