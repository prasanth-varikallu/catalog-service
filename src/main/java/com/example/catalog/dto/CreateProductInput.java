package com.example.catalog.dto;

public record CreateProductInput(
        String sku,
        String name,
        String description,
        java.math.BigDecimal price,
        String currency,
        java.util.List<String> tags,
        boolean active
) {}
