package com.example.catalog.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Document("products")
public record Product(
        @Id String id,
        String sku,
        String name,
        String description,
        BigDecimal price,
        String currency,
        List<String> tags,
        boolean active,
        Instant createdAt,
        Integer stockLevel
) {
    public Product withStockLevel(Integer stockLevel) {
        return new Product(id, sku, name, description, price, currency, tags, active, createdAt, stockLevel);
    }
}