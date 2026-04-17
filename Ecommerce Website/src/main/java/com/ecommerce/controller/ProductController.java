package com.ecommerce.controller;

import com.ecommerce.dto.*;
import com.ecommerce.mapper.ProductMapper;
import com.ecommerce.service.ProductService;
import com.ecommerce.service.SmartSearchService;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private SmartSearchService smartSearchService;

    // ✅ CREATE PRODUCT
    @PostMapping
    public ResponseEntity<ApiResponse<ProductResponse>> createProduct(
            @RequestBody ProductRequest request) {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Product created successfully",
                        ProductMapper.toResponse(
                                productService.createProduct(request)
                        )
                )
        );
    }

    // ✅ GET ALL (ONLY APPROVED + PAGINATION + CACHE SAFE)
    @GetMapping
    public ResponseEntity<ApiResponse<Page<ProductDto>>> getAllProducts(
            @RequestParam int page,
            @RequestParam int size) {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Products fetched successfully",
                        productService.getAllProducts(page, size)
                )
        );
    }

    // ✅ SEARCH (APPROVED + PAGINATION)
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Page<ProductDto>>> searchProducts(
            @RequestParam String keyword,
            @RequestParam int page,
            @RequestParam int size) {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Search results fetched",
                        productService.searchProducts(keyword, page, size)
                )
        );
    }

    // ✅ SMART SEARCH (AI + PAGINATION)
    @PostMapping("/smart-search")
    @Operation(summary = "AI Smart Product Search")
    public ResponseEntity<ApiResponse<Page<ProductDto>>> smartSearch(
            @RequestBody String query,
            @RequestParam int page,
            @RequestParam int size) {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Smart search results",
                        smartSearchService.search(query, page, size)
                )
        );
    }
}