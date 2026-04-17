package com.ecommerce.mapper;

import com.ecommerce.dto.*;
import com.ecommerce.entity.*;
import com.ecommerce.enums.OrderStatus;

import java.util.List;
import java.util.stream.Collectors;

public class OrderMapper {

    public static OrderResponse toResponse(Order order) {

        if (order == null) return null;

        // 🔥 SHOW DELIVERY PARTNER ONLY WHEN OUT_FOR_DELIVERY
        String name = order.getStatus() == OrderStatus.OUT_FOR_DELIVERY
                ? order.getDeliveryPartnerName()
                : null;

        String phone = order.getStatus() == OrderStatus.OUT_FOR_DELIVERY
                ? order.getDeliveryPartnerPhone()
                : null;

        List<OrderItemResponse> items = order.getItems().stream()
                .map(item -> new OrderItemResponse(
                        item.getProduct().getName(),
                        item.getQuantity(),
                        item.getPrice()
                )).collect(Collectors.toList());

        return new OrderResponse(
                order.getId(),
                order.getTotalPrice(),
                order.getStatus(),
                order.getPaymentStatus(),
                order.getCreatedAt(),
                name,
                phone,
                items
        );
    }
}