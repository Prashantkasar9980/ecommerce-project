package com.ecommerce.config;

import com.ecommerce.entity.User;
import com.ecommerce.enums.RoleType;
import com.ecommerce.enums.UserStatus;
import com.ecommerce.repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Configuration
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Override
    public void run(String... args) {

        if (userRepository.findByEmail("admin@gmail.com").isEmpty()) {

            User admin = new User();
            admin.setName("Admin");
            admin.setEmail("admin@gmail.com");
            admin.setPassword(encoder.encode("admin123"));

            // ✅ FIX HERE
            admin.setRoleType(RoleType.ADMIN);
            admin.setUserStatus(UserStatus.ACTIVE);

            userRepository.save(admin);
        }
    }
}