package com.ecommerce.controller;

import com.ecommerce.dto.ApiResponse;
import com.ecommerce.dto.CartResponse;
import com.ecommerce.mapper.CartMapper;
import com.ecommerce.entity.Cart;
import com.ecommerce.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    @PostMapping("/add")
    public ResponseEntity<ApiResponse<CartResponse>> addToCart(
            @RequestParam Long userId,
            @RequestParam Long productId,
            @RequestParam int quantity) {

        Cart cart = cartService.addToCart(userId, productId, quantity);

        CartResponse response = CartMapper.toResponse(cart);

        return ResponseEntity.ok(
                ApiResponse.success("Item added to cart", response)
        );
    }

    @DeleteMapping("/remove")
    public ResponseEntity<ApiResponse<String>> removeItem(
            @RequestParam Long cartItemId) {

        cartService.removeItem(cartItemId);

        return ResponseEntity.ok(
                ApiResponse.success("Item removed from cart", null)
        );
    }
}