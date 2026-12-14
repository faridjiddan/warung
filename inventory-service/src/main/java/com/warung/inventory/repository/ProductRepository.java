package com.warung.inventory.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.warung.inventory.entity.Product;

public interface  ProductRepository extends JpaRepository<Product, UUID> {

    boolean existsBySkuCodeIgnoreCase(String skuCode);

    Optional<Product> findBySkuCodeIgnoreCase(String skuCode);

    @Query(value = """
            SELECT
                p.id AS "productId",
                p.sku_code AS "skuCode",
                p.name AS "productName",
                p.base_unit AS "baseUnit",
                p.stock_qty AS "currentStock",
                COALESCE(SUM(ABS(st.qty_change)), 0) AS "soldLast7Days",
                GREATEST(
                    0,
                    GREATEST(p.min_stock, CAST(CEIL(COALESCE(SUM(ABS(st.qty_change)), 0) * 1.2) AS INTEGER)) - p.stock_qty
                ) AS "recommendedOrderQty"
            FROM products p
            LEFT JOIN stock_movements st
                ON p.id = st.product_id
                AND st.type = 'OUT_SALE'
                AND st.created_at >= NOW() - INTERVAL '7 days'
            WHERE p.is_active = true
            GROUP BY p.id, p.sku_code, p.name, p.base_unit, p.stock_qty
            HAVING p.stock_qty < GREATEST(10, CAST(CEIL(COALESCE(SUM(ABS(st.qty_change)), 0) * 1.2) AS INTEGER))
            ORDER BY "recommendedOrderQty" DESC
            """, nativeQuery = true)
    List<RestockRecommendation> findRestockRecommendations();

    interface RestockRecommendation {
        UUID getProductId();
        String getSkuCode();
        String getProductName();
        String getBaseUnit();
        Integer getCurrentStock();
        Integer getSoldLast7Days();
        Integer getRecommendedOrderQty();
    }
}
