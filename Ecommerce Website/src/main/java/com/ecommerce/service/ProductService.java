package com.ecommerce.service;

import com.ecommerce.dto.ProductDto;
import com.ecommerce.dto.ProductRequest;
import com.ecommerce.entity.*;
import com.ecommerce.enums.ProductStatus;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    // ✅ CREATE PRODUCT
    @CacheEvict(value = "products", allEntries = true)
    public Product createProduct(ProductRequest request) {

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        Product product = new Product();
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        product.setCategory(category);
        product.setImageUrls(request.getImageUrls());

        // IMPORTANT: default status
        product.setStatus(ProductStatus.PENDING);

        return productRepository.save(product);
    }

    // ✅ GET APPROVED PRODUCTS (CACHE SAFE DTO)
    @Cacheable(value = "products", key = "#page + '-' + #size")
    public Page<ProductDto> getAllProducts(int page, int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());

        Page<Product> products =
                productRepository.findByStatus(ProductStatus.APPROVED, pageable);

        List<ProductDto> dtoList = products.getContent().stream()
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

        return new PageImpl<>(dtoList, pageable, products.getTotalElements());
    }

    // ✅ SEARCH APPROVED PRODUCTS
    public Page<ProductDto> searchProducts(String keyword, int page, int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());

        Page<Product> products =
                productRepository.findByNameContainingIgnoreCaseAndStatus(
                        keyword,
                        ProductStatus.APPROVED,
                        pageable
                );

        List<ProductDto> dtoList = products.getContent().stream()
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

        return new PageImpl<>(dtoList, pageable, products.getTotalElements());
    }
}