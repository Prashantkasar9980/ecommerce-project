package com.ecommerce.service;
import org.springframework.cache.annotation.Cacheable;
import com.ecommerce.entity.Product;
import com.ecommerce.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final OpenAIService openAIService;
    private final ProductRepository productRepository;

    private final Map<Long, List<String>> chatMemory = new HashMap<>();

    @Cacheable(value = "chat", key = "#message")
    public String chat(Long userId, String message) {

        // 1. Store history
        chatMemory.putIfAbsent(userId, new ArrayList<>());
        chatMemory.get(userId).add(message);

        // 2. Get last 5 messages
        List<String> history = chatMemory.get(userId)
                .stream()
                .skip(Math.max(0, chatMemory.get(userId).size() - 5))
                .toList();

        String context = String.join("\n", history);

        // 3. Continue same logic
        Map<String, Object> filters = openAIService.extractSearchFilters(message);

        String name = (String) filters.get("name");
        Double minPrice = (Double) filters.get("minPrice");
        Double maxPrice = (Double) filters.get("maxPrice");

        List<Product> products = productRepository.smartSearch(name, minPrice, maxPrice);

        String productData = products.stream()
                .limit(5)
                .map(p -> p.getName() + " - ₹" + p.getPrice())
                .reduce("", (a, b) -> a + "\n" + b);

        return openAIService.generateChatResponse(context, productData);
    }
}