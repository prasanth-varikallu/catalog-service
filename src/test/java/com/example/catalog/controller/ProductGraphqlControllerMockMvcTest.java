package com.example.catalog.controller;

import com.example.catalog.config.TestConfig;
import com.example.catalog.model.Product;


import com.example.catalog.repository.InMemoryProductRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;


import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
@Import({TestConfig.class, GraphqlControllerAdvice.class})
class ProductGraphqlControllerMockMvcTest {

    @Autowired
    WebTestClient webTestClient;

    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    InMemoryProductRepository repo;

    @BeforeEach
    void beforeEach() {
        repo.clear();
    }

    @Test
    void productBySku_found() throws Exception {
        Product p = new Product("id1", "SKU123", "Name", "Desc", BigDecimal.valueOf(12.34), "USD", List.of("t1"), true, Instant.now());
        repo.put(p);

        String query = "query($sku:String!){ productBySku(sku:$sku){ id sku name description price currency tags active createdAt } }";
        String payload = objectMapper.writeValueAsString(Map.of("query", query, "variables", Map.of("sku", "SKU123")));

        webTestClient.post().uri("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(payload)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.data.productBySku.sku").isEqualTo("SKU123");
    }

    @Test
    void products_activeOnly_withTag() throws Exception {
        Product p1 = new Product("id1", "S1", "N1", "D1", BigDecimal.valueOf(1.0), "USD", List.of("red"), true, Instant.now());
        Product p2 = new Product("id2", "S2", "N2", "D2", BigDecimal.valueOf(2.0), "USD", List.of("blue"), true, Instant.now());
        repo.put(p1); repo.put(p2);

        String query = "query($activeOnly:Boolean,$tag:String){ products(activeOnly:$activeOnly, tag:$tag){ sku tags active } }";
        String payload = objectMapper.writeValueAsString(Map.of("query", query, "variables", Map.of("activeOnly", true, "tag", "red")));

        var body = webTestClient.post().uri("/graphql")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(payload)
                .exchange()
                .expectStatus().isOk()
                .expectBody();

                body.jsonPath("$.data.products[0].sku").isEqualTo("S1")
                .jsonPath("$..data.products[0].active").isEqualTo(true)
                .jsonPath("$..data.products[0].tags[0]").isEqualTo("red");


    }

    @Test
    void createProduct_defaultsApplied() throws Exception {
        String mutation = "mutation($in: CreateProductInput!){ createProduct(input:$in){ id sku currency tags active } }";
        Map<String, Object> input = new HashMap<>();
        input.put("sku", "NEW1");
        input.put("name", "New");
        input.put("description", "Desc");
        input.put("price", 9.99);
        // omit currency and tags to rely on defaults in controller
        input.put("active", true);

        String payload = objectMapper.writeValueAsString(Map.of("query", mutation, "variables", Map.of("in", input)));

     var body =   webTestClient.post().uri("/graphql")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(payload)
                .exchange()
                .expectStatus().isOk()
                .expectBody();

                body.jsonPath("$.data.createProduct.sku").isEqualTo("NEW1")
                .jsonPath("$.data.createProduct.active").isEqualTo(true)
                .jsonPath("$.data.createProduct.tags").value( v -> {
                    List<String> list = (List<String>) v;
                    assertThat(list).hasSize(0);})
                .jsonPath("$.data.createProduct.currency").isEqualTo("USD");

    }

    @Test
    void deactivateProduct_unknown_returnsError() throws Exception {
        String mutation = "mutation($sku:String!){ deactivateProduct(sku:$sku){ sku } }";
        String payload = objectMapper.writeValueAsString(Map.of("query", mutation, "variables", Map.of("sku", "NOPE")));

        var body = webTestClient.post().uri("/graphql")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(payload)
                .exchange()
                .expectStatus().isOk()
                .expectBody();
        body
                .jsonPath("$.errors").isArray()
                .jsonPath("$.errors[0].message").isEqualTo("Unknown sku: NOPE");

    }
}

