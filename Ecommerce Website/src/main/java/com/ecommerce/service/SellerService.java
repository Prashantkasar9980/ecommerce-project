package com.ecommerce.service;

import com.ecommerce.dto.ProductDto;
import com.ecommerce.dto.SellerDashboardDto;
import com.ecommerce.entity.OrderItem;
import com.ecommerce.entity.Product;
import com.ecommerce.entity.User;
import com.ecommerce.repository.OrderItemRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SellerService {

    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final OrderItemRepository orderItemRepository;

    public String addProduct(ProductDto productDto, Long sellerId) {
        User seller = userRepository.findById(sellerId).orElseThrow();

        Product product = new Product();
        product.setName(productDto.getName());
        product.setDescription(productDto.getDescription());
        product.setPrice(productDto.getPrice());
        product.setStock(productDto.getStock());
        product.setCategory(productDto.getCategoryId() != null ?
                new com.ecommerce.entity.Category(productDto.getCategoryId(), null) : null);
        product.setSeller(seller);
        product.setStatus(com.ecommerce.enums.ProductStatus.PENDING);
        product.setImageUrls(productDto.getImageUrls());

        productRepository.save(product);
        return "Product added and waiting for admin approval";
    }

    public List<ProductDto> getSellerProducts(Long sellerId) {
        List<Product> products = productRepository.findBySellerId(sellerId);
        return products.stream()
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

    public SellerDashboardDto getSellerDashboard(Long sellerId) {
        List<Product> products = productRepository.findBySellerId(sellerId);

        List<ProductDto> productDtos = products.stream()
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

        Map<Long, Long> soldCount = orderItemRepository.countSoldByProductIds(
                products.stream().map(Product::getId).toList()
        );

        Map<Long, Integer> remainingStock = products.stream()
                .collect(Collectors.toMap(Product::getId, Product::getStock));

        BigDecimal totalRevenue = orderItemRepository.sumRevenueBySeller(sellerId);

        return new SellerDashboardDto(productDtos, soldCount, remainingStock, totalRevenue);
    }
}