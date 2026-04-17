package com.ecommerce.dto;

import com.ecommerce.enums.OrderStatus;
import com.ecommerce.enums.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderResponse {

    private Long id;
    private BigDecimal totalPrice;
    private OrderStatus status;
    private PaymentStatus paymentStatus;
    private LocalDateTime createdAt;

    private String deliveryPartnerName;
    private String deliveryPartnerPhone;

    private List<OrderItemResponse> items;
}