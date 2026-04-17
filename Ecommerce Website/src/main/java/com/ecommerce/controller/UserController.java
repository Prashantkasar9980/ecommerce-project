package com.ecommerce.controller;

import com.ecommerce.dto.*;
import com.ecommerce.enums.ProductStatus;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.service.UserService;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final ProductRepository productRepository;

    // PROFILE
    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<UserProfileResponse>> getProfile(
            @RequestParam String email) {

        return ResponseEntity.ok(
                ApiResponse.success("Profile fetched",
                        userService.getProfile(email))
        );
    }

    // UPDATE PROFILE
    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<UserProfileResponse>> updateProfile(
            @RequestParam String email,
            @RequestBody UpdateProfileRequest request) {

        return ResponseEntity.ok(
                ApiResponse.success("Profile updated",
                        userService.updateProfile(email, request))
        );
    }

    // ADMIN: GET USERS
    @GetMapping("/all")
    public ResponseEntity<ApiResponse<List<UserProfileResponse>>> getAllUsers() {

        return ResponseEntity.ok(
                ApiResponse.success("Users fetched",
                        userService.getAllUsers())
        );
    }

    @GetMapping("/products")
    public List<ProductDto> getAllProducts(Pageable pageable) {
        return productRepository.findByStatus(ProductStatus.APPROVED,pageable)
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
    }
}