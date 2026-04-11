package com.example.catalog.controller;

import com.example.catalog.model.Product;
import com.example.catalog.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import java.time.Instant;
import java.util.List;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Controller
public class ProductGraphqlController {

    @Autowired
    private ProductRepository repo;


    @QueryMapping
    public Mono<Product> productBySku(@Argument String sku) {
        return repo.findBySku(sku);
    }

    @QueryMapping
    public Flux<Product> products(@Argument boolean activeOnly, @Argument String tag) {
        Flux<Product> base = activeOnly ? repo.findByActive(true) : repo.findAll();
        if (tag == null || tag.isBlank()) return base;
        return base.filter(p -> p.tags() != null && p.tags().contains(tag));
    }

    @MutationMapping
    public Mono<Product> createProduct(@Argument CreateProductInput input) {
        var p = new Product(
                null,
                input.sku(),
                input.name(),
                input.description(),
                input.price(),
                input.currency() == null ? "USD" : input.currency(),
                input.tags() == null ? List.of() : input.tags(),
                input.active(),
                Instant.now()
        );
        return repo.save(p);
    }

    @MutationMapping
    public Mono<Product> deactivateProduct(@Argument String sku) {
        return repo.findBySku(sku)
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Unknown sku: " + sku)))
                .flatMap(p -> repo.save(new Product(
                        p.id(), p.sku(), p.name(), p.description(), p.price(), p.currency(),
                        p.tags(), false, p.createdAt()
                )));
    }

    // GraphQL input mapping
    public record CreateProductInput(
            String sku,
            String name,
            String description,
            java.math.BigDecimal price,
            String currency,
            java.util.List<String> tags,
            boolean active
    ) {}
}

