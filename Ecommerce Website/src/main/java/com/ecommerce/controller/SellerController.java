package com.ecommerce.controller;

import com.ecommerce.dto.ProductDto;
import com.ecommerce.dto.SellerDashboardDto;
import com.ecommerce.entity.Product;
import com.ecommerce.service.SellerService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/seller")
@RequiredArgsConstructor
public class SellerController {

    private final SellerService sellerService;

    // ✅ Add product (seller provides multiple image URLs)
    @PostMapping("/products")
    public String addProduct(@RequestBody ProductDto productDto,
                             @RequestParam Long sellerId) {
        return sellerService.addProduct(productDto, sellerId);
    }

    // ✅ Get seller's products
    @GetMapping("/products")
    public List<ProductDto> getProducts(@RequestParam Long sellerId) {
        return sellerService.getSellerProducts(sellerId);
    }

    // ✅ Seller dashboard (products, sold count, stock, revenue)
    @GetMapping("/dashboard")
    public SellerDashboardDto getDashboard(@RequestParam Long sellerId) {
        return sellerService.getSellerDashboard(sellerId);
    }
}