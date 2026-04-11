package com.example.catalog.repository;

import com.example.catalog.model.Product;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ProductRepository extends ReactiveCrudRepository<Product, String> {
    Mono<Product> findBySku(String sku);
    Flux<Product> findByActive(boolean active);
}
