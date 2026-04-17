package com.ecommerce.mapper;

import com.ecommerce.dto.ProductResponse;
import com.ecommerce.entity.Product;

public class ProductMapper {

    public static ProductResponse toResponse(Product product) {
        if (product == null) return null;

        String categoryName = product.getCategory() != null
                ? product.getCategory().getName()
                : null;

        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStock(),
                categoryName,
                product.getImageUrls() // ✅ Add multi-image support
        );
    }
}