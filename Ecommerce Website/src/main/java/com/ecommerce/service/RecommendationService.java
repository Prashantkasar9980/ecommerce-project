package com.ecommerce.service;

import com.ecommerce.dto.ProductDto;
import com.ecommerce.dto.RecommendationResponse;
import com.ecommerce.entity.Order;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.cache.annotation.Cacheable;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RecommendationService {

    private final OrderRepository orderRepository;
    private final OpenAIService openAIService;
    private final ProductRepository productRepository;

    @Cacheable(value = "recommendations", key = "#userId")
    public RecommendationResponse getRecommendations(Long userId) {

        // 1. Get user orders
        List<Order> orders = orderRepository.findByUserId(userId);

        // 2. Extract purchased product IDs
        List<Long> purchasedProductIds = orders.stream()
                .flatMap(order -> order.getItems().stream())
                .map(item -> item.getProduct().getId())
                .distinct()
                .toList();

        // 3. Get recommended product IDs from OpenAI
        List<Long> recommendedIds = openAIService.getRecommendedProducts(purchasedProductIds);

        // 4. Fetch full product details and map to ProductDto (all fields)
        List<ProductDto> products = productRepository.findAllById(recommendedIds)
                .stream()
                .map(p -> new ProductDto(
                        p.getId(),
                        p.getName(),
                        p.getDescription(),
                        p.getPrice(),
                        p.getStock(),
                        p.getCategory() != null ? p.getCategory().getId() : null,
                        p.getImageUrls()
                ))
                .toList();

        return new RecommendationResponse(userId, products);
    }
}