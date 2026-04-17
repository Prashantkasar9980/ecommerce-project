package com.ecommerce.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SellerDashboardDto {
    private List<ProductDto> products;
    private Map<Long, Long> soldCount; // productId → quantity sold
    private Map<Long, Integer> remainingStock;
    private BigDecimal totalRevenue;
}