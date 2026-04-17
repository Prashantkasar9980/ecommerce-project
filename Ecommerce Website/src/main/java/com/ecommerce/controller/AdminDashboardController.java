package com.ecommerce.controller;

import com.ecommerce.dto.AdminDashboardDto;
import com.ecommerce.entity.Product;

import com.ecommerce.entity.User;
import com.ecommerce.enums.ProductStatus;
import com.ecommerce.enums.RoleType;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.service.AdminDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final AdminDashboardService dashboardService;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    @GetMapping
    public AdminDashboardDto getDashboard() {
        return dashboardService.getDashboard();
    }

    @PutMapping("/users/{id}/make-seller")
    public String makeSeller(@PathVariable Long id) {
        User user = userRepository.findById(id).orElseThrow();
        user.setRoleType(RoleType.SELLER);
        userRepository.save(user);
        return "User promoted to Seller";
    }

    @PutMapping("/users/{id}/make-staff")
    public String makeStaff(@PathVariable Long id) {
        User user = userRepository.findById(id).orElseThrow();
        user.setRoleType(RoleType.STAFF);
        userRepository.save(user);
        return "User promoted to Staff";
    }

    @PutMapping("/products/{id}/approve")
    public String approveProduct(@PathVariable Long id) {
        Product product = productRepository.findById(id).orElseThrow();
        product.setStatus(ProductStatus.APPROVED);
        productRepository.save(product);
        return "Product approved";
    }

    @PutMapping("/products/{id}/reject")
    public String rejectProduct(@PathVariable Long id) {
        Product product = productRepository.findById(id).orElseThrow();
        product.setStatus(ProductStatus.REJECTED);
        productRepository.save(product);
        return "Product rejected";
    }

    @GetMapping("/staff")
    public List<User> getAllStaff() {
        return userRepository.findByRoleType(RoleType.STAFF);
    }
}