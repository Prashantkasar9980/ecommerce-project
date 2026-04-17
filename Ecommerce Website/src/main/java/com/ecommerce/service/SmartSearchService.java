package com.ecommerce.service;

import com.ecommerce.dto.ProductDto;
import com.ecommerce.entity.Product;
import com.ecommerce.repository.ProductRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class SmartSearchService {

    private final OpenAIService openAIService;
    private final ProductRepository productRepository;

    @Cacheable(value = "smartSearch", key = "#query + '-' + #page + '-' + #size")
    public Page<ProductDto> search(String query, int page, int size) {

        Map<String, Object> filters = openAIService.extractSearchFilters(query);

        String name = (String) filters.get("name");
        Double minPrice = (Double) filters.get("minPrice");
        Double maxPrice = (Double) filters.get("maxPrice");

        List<Product> products =
                productRepository.smartSearch(name, minPrice, maxPrice);

        Pageable pageable = PageRequest.of(page, size);

        int start = Math.min(page * size, products.size());
        int end = Math.min(start + size, products.size());

        List<ProductDto> dtoList = products.subList(start, end).stream()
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

        return new PageImpl<>(dtoList, pageable, products.size());
    }
}