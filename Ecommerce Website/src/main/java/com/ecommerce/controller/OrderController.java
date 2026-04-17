package com.ecommerce.controller;

import com.ecommerce.dto.*;
import com.ecommerce.enums.PaymentMethod;
import com.ecommerce.mapper.OrderMapper;
import com.ecommerce.service.OrderService;
import com.ecommerce.entity.Order;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    // USER PLACE ORDER
    @PostMapping("/place")
    public ResponseEntity<ApiResponse<OrderResponse>> placeOrder(
            @RequestParam Long userId,
            @RequestParam PaymentMethod paymentMethod) {

        Order order = orderService.placeOrder(userId, paymentMethod);

        return ResponseEntity.ok(
                ApiResponse.success("Order placed",
                        OrderMapper.toResponse(order))
        );
    }

    // USER VIEW ORDERS
    @GetMapping
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getOrders(
            @RequestParam Long userId) {

        List<OrderResponse> response = orderService.getUserOrders(userId)
                .stream()
                .map(OrderMapper::toResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(
                ApiResponse.success("Orders fetched", response)
        );
    }

    // ADMIN / SYSTEM FLOW
    @PostMapping("/{id}/process")
    public ResponseEntity<ApiResponse<OrderResponse>> process(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Processed",
                OrderMapper.toResponse(orderService.processOrder(id))));
    }

    @PostMapping("/{id}/assign")
    public ResponseEntity<ApiResponse<OrderResponse>> assign(
            @PathVariable Long id,
            @RequestParam Long staffId) {

        return ResponseEntity.ok(ApiResponse.success("Assigned",
                OrderMapper.toResponse(orderService.assignStaff(id, staffId))));
    }

    @PostMapping("/{id}/out-for-delivery")
    public ResponseEntity<ApiResponse<OrderResponse>> outForDelivery(@PathVariable Long id) {

        return ResponseEntity.ok(ApiResponse.success("Out for delivery",
                OrderMapper.toResponse(orderService.outForDelivery(id))));
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<ApiResponse<OrderResponse>> complete(@PathVariable Long id) {

        return ResponseEntity.ok(ApiResponse.success("Delivered",
                OrderMapper.toResponse(orderService.completeOrder(id))));
    }

    public ResponseEntity<ApiResponse<OrderResponse>> verifyPayment(
            @RequestParam String orderId,
            @RequestParam String paymentId,
            @RequestParam String signature) {

        Order order = orderService.verifyPayment(orderId, paymentId, signature);

        return ResponseEntity.ok(
                ApiResponse.success("Payment verified",
                        OrderMapper.toResponse(order))
        );

    }
}