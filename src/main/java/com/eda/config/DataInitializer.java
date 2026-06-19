package com.eda.config;

import com.eda.entity.AppUser;
import com.eda.entity.Product;
import com.eda.repository.AppUserRepository;
import com.eda.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final ProductRepository productRepository;
    private final AppUserRepository userRepository;

    @Override
    public void run(String... args) {
        log.info("🌱 Seeding initial data...");

        // Products
        productRepository.save(Product.builder().name("Laptop").price(new BigDecimal("75000")).stock(10).lowStockThreshold(3).build());
        productRepository.save(Product.builder().name("Mobile").price(new BigDecimal("25000")).stock(8).lowStockThreshold(3).build());
        productRepository.save(Product.builder().name("Headphones").price(new BigDecimal("5000")).stock(5).lowStockThreshold(2).build());
        productRepository.save(Product.builder().name("Keyboard").price(new BigDecimal("3000")).stock(4).lowStockThreshold(5).build()); // already below threshold!

        // Users
        userRepository.save(AppUser.builder().name("Rahul Sharma").email("rahul@test.com").phone("9876543210").rewardPoints(0).build());
        userRepository.save(AppUser.builder().name("Priya Singh").email("priya@test.com").phone("8765432109").rewardPoints(50).build());

        log.info("✅ Data seeded: {} products, {} users",
                productRepository.count(), userRepository.count());
    }
}
