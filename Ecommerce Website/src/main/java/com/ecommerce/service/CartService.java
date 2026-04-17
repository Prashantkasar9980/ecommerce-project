package com.ecommerce.service;

import com.ecommerce.entity.*;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class CartService {

    private static final Logger logger = LoggerFactory.getLogger(CartService.class);

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    public Cart addToCart(Long userId, Long productId, int quantity) {

        logger.info("Adding to cart: userId={}, productId={}, quantity={}", userId, productId, quantity);

        Cart cart = cartRepository.findByUserId(userId)
                .orElseGet(() -> {
                    logger.info("Cart not found, creating new cart for userId={}", userId);
                    Cart newCart = new Cart();
                    newCart.setUserId(userId);
                    return cartRepository.save(newCart);
                });

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> {
                    logger.error("Product not found with id={}", productId);
                    return new ResourceNotFoundException("Product not found");
                });

        CartItem item = new CartItem();
        item.setCart(cart);
        item.setProduct(product);
        item.setQuantity(quantity);

        cartItemRepository.save(item);

        logger.info("Item added to cart successfully");

        return cart;
    }

    public void removeItem(Long cartItemId) {

        logger.info("Removing cart item: {}", cartItemId);

        if (!cartItemRepository.existsById(cartItemId)) {
            logger.error("Cart item not found: {}", cartItemId);
            throw new ResourceNotFoundException("Cart item not found");
        }

        cartItemRepository.deleteById(cartItemId);

        logger.info("Cart item removed successfully");
    }
}