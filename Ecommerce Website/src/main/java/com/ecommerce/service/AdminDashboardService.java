package com.ecommerce.service;

import com.ecommerce.dto.AdminDashboardDto;
import com.ecommerce.dto.ProductDto;
import com.ecommerce.entity.Product;
import com.ecommerce.entity.User;
import com.ecommerce.enums.ProductStatus;
import com.ecommerce.enums.RoleType;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminDashboardService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final OpenAIService openAIService;
    private final UserRepository userRepository;

    // -------------------- DASHBOARD --------------------
    public AdminDashboardDto getDashboard() {

        BigDecimal revenue = orderRepository.getTotalRevenue();
        Long totalOrders = orderRepository.getTotalOrders();

        List<String> topProducts = productRepository.getTopSellingProducts();
        List<String> lowStock = productRepository.getLowStockProducts();

        // 🔥 AI INSIGHTS (safe fallback)
        String aiInsights;
        try {
            aiInsights = openAIService.generateDashboardInsights(
                    revenue, totalOrders, topProducts, lowStock
            );
        } catch (Exception e) {
            aiInsights = "AI insights currently unavailable.";
        }

        return new AdminDashboardDto(
                revenue != null ? revenue : BigDecimal.ZERO,
                totalOrders,
                topProducts,
                lowStock,
                aiInsights
        );
    }

    // -------------------- ROLE MANAGEMENT --------------------
    public String makeSeller(Long userId) {
        User user = userRepository.findById(userId).orElseThrow();
        user.setRoleType(RoleType.SELLER);
        userRepository.save(user);
        return "User promoted to SELLER";
    }

    public String makeStaff(Long userId) {
        User user = userRepository.findById(userId).orElseThrow();
        user.setRoleType(RoleType.STAFF);
        userRepository.save(user);
        return "User promoted to STAFF";
    }

    // -------------------- PRODUCT APPROVAL --------------------
    public String approveProduct(Long productId) {
        Product product = productRepository.findById(productId).orElseThrow();
        product.setStatus(ProductStatus.APPROVED);
        productRepository.save(product);
        return "Product approved";
    }

    public String rejectProduct(Long productId) {
        Product product = productRepository.findById(productId).orElseThrow();
        product.setStatus(ProductStatus.REJECTED);
        productRepository.save(product);
        return "Product rejected";
    }

}