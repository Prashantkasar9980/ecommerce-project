package com.ecommerce.dto;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AdminDashboardDto {

    private BigDecimal totalRevenue;
    private Long totalOrders;
    private List<String> topProducts;
    private List<String> lowStockProducts;
    private String aiInsights;
}