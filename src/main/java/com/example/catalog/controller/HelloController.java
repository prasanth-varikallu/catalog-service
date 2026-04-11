package com.example.catalog.controller;

import com.example.catalog.model.Product;
import com.example.catalog.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import org.springframework.web.bind.annotation.GetMapping;


@RestController
public class HelloController {
    @Autowired
    private ProductRepository productRepository;

    @GetMapping("/hello")
    public Mono<String> hello() {
        return Mono.just("Hello webflux");
    }

    @GetMapping("/products")
    Flux<Product> list() {
        return productRepository.findAll();
    }

    @PostMapping("/products")
    Mono<Product> create(@RequestBody Product p)
    {
        return productRepository.save(new Product(null, p.name()));
    }
    
}