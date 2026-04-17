package com.ecommerce.repository;

import com.ecommerce.entity.Product;
import com.ecommerce.enums.ProductStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    Page<Product> findByStatus(ProductStatus status, Pageable pageable);

    Page<Product> findByNameContainingIgnoreCaseAndStatus(
            String name,
            ProductStatus status,
            Pageable pageable
    );

    // 3️⃣ Smart search with optional min/max price
    @Query("""
        SELECT p FROM Product p
        WHERE p.status = 'APPROVED'
        AND (:name IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%')))
        AND (:minPrice IS NULL OR p.price >= :minPrice)
        AND (:maxPrice IS NULL OR p.price <= :maxPrice)
    """)
    List<Product> smartSearch(String name, Double minPrice, Double maxPrice);

    // 4️⃣ Top selling
    @Query("""
        SELECT p.name FROM OrderItem oi 
        JOIN oi.product p 
        GROUP BY p.name 
        ORDER BY COUNT(oi.id) DESC
    """)
    List<String> getTopSellingProducts();

    // 5️⃣ Low stock
    @Query("SELECT p.name FROM Product p WHERE p.stock < 5")
    List<String> getLowStockProducts();

    // 6️⃣ By seller
    List<Product> findBySellerId(Long sellerId);

    // 7️⃣ By status (all)
    List<Product> findByStatus(ProductStatus status);
}