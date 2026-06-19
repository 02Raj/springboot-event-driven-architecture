package com.eda.service;

import com.eda.entity.Product;
import com.eda.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    @Transactional
    public Product createProduct(String name, BigDecimal price, int stock, int threshold) {
        return productRepository.save(
            Product.builder()
                .name(name)
                .price(price)
                .stock(stock)
                .lowStockThreshold(threshold)
                .build()
        );
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }
}
