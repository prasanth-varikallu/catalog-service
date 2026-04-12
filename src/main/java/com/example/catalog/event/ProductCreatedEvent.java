package com.example.catalog.event;

import java.math.BigDecimal;
import java.util.List;

public record ProductCreatedEvent(
    String type,
    String sku,
    String name,
    BigDecimal price,
    List<String> tags
) {}
