# Catalog Service

The **Catalog Service** is a core component of the Retail Management microservices demo. It is responsible for managing product metadata and providing a high-performance GraphQL interface for browsing products.

## Features
- **GraphQL API**: Offers a flexible query interface for product information.
- **Reactive Stack**: Built using Spring Boot WebFlux for non-blocking I/O and scalability.
- **Event-Driven Updates**: 
  - Produces `ProductCreated` events to Kafka when a new product is added.
  - Consumes `StockUpdated` events from the Inventory Service to reflect real-time stock levels.
- **Polyglot Persistence**: Uses MongoDB for document-based storage of product metadata.
- **Distributed Tracing**: Integrated with Zipkin for observability.

## Tech Stack
- **Java 25**
- **Spring Boot 3.5.x** (WebFlux)
- **Spring Data MongoDB Reactive**
- **Spring GraphQL**
- **Spring Kafka**
- **Micrometer Tracing + Zipkin**

## Configuration
- **Port**: 8080 (internal)
- **Database**: `mongodb://mongodb:27017/catalog`
- **Kafka**: `kafka:9092`
- **Zipkin**: `http://zipkin:9411/api/v2/spans`

## Running the Service

### Prerequisites
- Java 25
- Maven
- MongoDB and Kafka running (or use Docker Compose)

### Locally
```bash
./mvnw spring-boot:run
```

### Docker
```bash
docker build -t catalog-service .
docker run -p 8080:8080 catalog-service
```

