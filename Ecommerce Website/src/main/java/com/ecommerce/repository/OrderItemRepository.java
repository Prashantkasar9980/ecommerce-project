package com.ecommerce.repository;

import com.ecommerce.entity.OrderItem;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    @Query("SELECT oi.product.id, SUM(oi.quantity) FROM OrderItem oi " +
            "WHERE oi.product.id IN :productIds GROUP BY oi.product.id")
    Map<Long, Long> countSoldByProductIds(List<Long> productIds);

    @Query("SELECT SUM(oi.price * oi.quantity) FROM OrderItem oi " +
            "WHERE oi.product.seller.id = :sellerId")
    BigDecimal sumRevenueBySeller(Long sellerId);
}