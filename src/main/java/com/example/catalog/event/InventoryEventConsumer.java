package com.example.catalog.event;

import com.example.catalog.repository.ProductRepository;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class InventoryEventConsumer {

  private final ProductRepository productRepository;
  private final ObjectMapper objectMapper;

  public InventoryEventConsumer(ProductRepository productRepository, ObjectMapper objectMapper) {
    this.productRepository = productRepository;
    this.objectMapper = objectMapper;
  }

  @KafkaListener(topics = "inventory.v1", groupId = "catalog-group")
  public void onInventoryEvent(String message) {
    System.out.println("catalog-service received inventory event: " + message);
    try {
      InventoryEvent event = objectMapper.readValue(message, InventoryEvent.class);
      if ("StockUpdated".equals(event.type()) || "InventoryReserved".equals(event.type())) {
          updateStock(event.sku(), event.stock());
      }
    } catch (JsonProcessingException e) {
      System.err.println("Error parsing inventory event: " + e.getMessage());
    }
  }

  private void updateStock(String sku, int stock) {
      productRepository.findBySku(sku)
          .flatMap(product -> productRepository.save(product.withStockLevel(stock)))
          .subscribe(p -> System.out.println("Updated catalog stock for sku: " + p.sku() + " to " + p.stockLevel()));
  }

  @JsonIgnoreProperties(ignoreUnknown = true)
  public record InventoryEvent(String type, String sku, int qty, int stock) {}
}
