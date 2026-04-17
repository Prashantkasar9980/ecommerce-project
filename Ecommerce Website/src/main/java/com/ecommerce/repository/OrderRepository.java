package com.ecommerce.repository;

import com.ecommerce.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByUserId(Long userId);

    List<Order> findByAssignedStaffId(Long staffId);

    Optional<Order> findByRazorpayOrderId(String razorpayOrderId);

    @Query("SELECT SUM(o.totalPrice) FROM Order o WHERE o.paymentStatus = 'SUCCESS'")
    BigDecimal getTotalRevenue();

    @Query("SELECT COUNT(o) FROM Order o")
    Long getTotalOrders();
}