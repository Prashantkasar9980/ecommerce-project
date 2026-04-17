package com.ecommerce.config;

import com.ecommerce.entity.Category;
import com.ecommerce.entity.Product;
import com.ecommerce.entity.User;
import com.ecommerce.enums.ProductStatus;
import com.ecommerce.repository.CategoryRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

@Component
@RequiredArgsConstructor
public class ProductDataSeeder {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    @PostConstruct
    public void seedProducts() {
        if (productRepository.count() > 0) return;

        User admin = userRepository.findByEmail("admin@gmail.com").orElseThrow();

        List<Category> categories = categoryRepository.saveAll(
                Arrays.asList(
                        new Category(null, "Shoes"),
                        new Category(null, "Electronics"),
                        new Category(null, "Clothing")
                )
        );

        List<String> sampleImages = Arrays.asList(
                "https://picsum.photos/200?random=1",
                "https://picsum.photos/200?random=2",
                "https://picsum.photos/200?random=3",
                "https://picsum.photos/200?random=4"
        );

        Random random = new Random();

        for (int i = 1; i <= 50; i++) {
            Product p = new Product();
            p.setName("Product " + i);
            p.setDescription("Description " + i);
            p.setPrice(BigDecimal.valueOf(500 + random.nextInt(5000)));
            p.setStock(10 + random.nextInt(50));
            p.setCategory(categories.get(random.nextInt(categories.size())));
            p.setSeller(admin);
            p.setStatus(ProductStatus.APPROVED);

            // 🔥 Assign 2–3 random images per product
            p.setImageUrls(
                    sampleImages.subList(0, 2 + random.nextInt(2))
            );

            productRepository.save(p);
        }

        System.out.println("✅ Seeder products with multiple images created!");
    }
}