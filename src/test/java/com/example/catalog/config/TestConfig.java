package com.example.catalog.config;

import com.example.catalog.repository.InMemoryProductRepository;
import com.example.catalog.repository.ProductRepository;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

@TestConfiguration
public class TestConfig {
    @Bean
    @Primary
    public ProductRepository inMemoryProductRepository() {
        return new InMemoryProductRepository();
    }
}
