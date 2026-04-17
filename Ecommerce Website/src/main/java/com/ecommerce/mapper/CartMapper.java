package com.ecommerce.mapper;

import com.ecommerce.dto.*;
import com.ecommerce.entity.*;

import java.util.List;
import java.util.stream.Collectors;

public class CartMapper {

    public static CartResponse toResponse(Cart cart) {

        if (cart == null) return null;

        List<CartItemResponse> items = cart.getItems() != null
                ? cart.getItems().stream()
                .map(item -> new CartItemResponse(
                        item.getProduct() != null ? item.getProduct().getId() : null,
                        item.getProduct() != null ? item.getProduct().getName() : null,
                        item.getQuantity(),
                        item.getProduct() != null ? item.getProduct().getPrice() : null
                ))
                .collect(Collectors.toList())
                : null;

        return new CartResponse(
                cart.getId(),
                cart.getUserId(),
                items
        );
    }
}