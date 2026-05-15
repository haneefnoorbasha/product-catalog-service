# Product Service — Basic Developer Guide

A production-grade Spring Boot microservice for managing product catalog data in the Retail Store e-commerce platform.

---

## Table of Contents

1. [Tech Stack](#1-tech-stack)
2. [Project Structure](#2-project-structure)
3. [Getting Started](#3-getting-started)
4. [API Reference](#4-api-reference)
5. [Design Patterns](#5-design-patterns)
6. [Domain Model](#6-domain-model)
7. [Exception Handling](#7-exception-handling)
8. [Pagination & Sorting](#8-pagination--sorting)
9. [Validation Rules](#9-validation-rules)
10. [Logging](#10-logging)
11. [Database](#11-database)
12. [Swagger / OpenAPI](#12-swagger--openapi)
13. [Testing](#13-testing)
14. [Production Checklist](#14-production-checklist)

---

## 1. Tech Stack

| Component | Technology |
|-----------|------------|
| Framework | Spring Boot 3.3 |
| Language | Java 17 |
| Persistence | Spring Data JPA + H2 (dev) |
| DTO Mapping | MapStruct 1.5 |
| Boilerplate reduction | Lombok 1.18 |
| Validation | Jakarta Bean Validation |
| API Documentation | SpringDoc OpenAPI 3 (Swagger UI) |
| Logging | SLF4J + Logback (Spring Boot default) |
| Build | Maven |

---

## 2. Project Structure

```
src/main/java/com/tip/ecom/
├── ProductServiceApplication.java   # Entry point (@SpringBootApplication)
│
├── config/
│   ├── JpaConfig.java               # @EnableJpaAuditing, @EnableAsync
│   └── OpenApiConfig.java           # OpenAPI / Swagger bean
│
├── constants/
│   └── AppConstants.java            # API paths, defaults, messages, sort keys
│
├── controller/
│   └── ProductController.java       # REST endpoints (7 endpoints)
│
├── dto/
│   ├── request/
│   │   ├── ProductRequest.java      # Create payload (6 fields, fully validated)
│   │   └── ProductUpdateRequest.java# Update payload (all fields optional)
│   └── response/
│       ├── ApiResponse.java         # Generic envelope with factory methods
│       ├── PagedResponse.java       # Pagination wrapper with factory method
│       └── ProductResponse.java     # Read model returned to callers
│
├── entity/
│   └── Product.java                 # JPA entity with audit columns
│
├── event/
│   ├── ProductCreatedEvent.java     # Spring ApplicationEvent (Observer pattern)
│   └── ProductEventListener.java   # Async event handler
│
├── exception/
│   ├── ErrorCode.java               # Enum: error code + HTTP status
│   ├── ErrorResponse.java           # Structured error body
│   ├── BusinessException.java       # Base runtime exception
│   ├── ProductNotFoundException.java
│   ├── DuplicateSkuException.java
│   └── GlobalExceptionHandler.java  # @RestControllerAdvice
│
├── mapper/
│   └── ProductMapper.java           # MapStruct interface (entity ↔ DTO)
│
├── repository/
│   └── ProductRepository.java       # JpaRepository + custom finders
│
├── service/
│   ├── ProductService.java          # Interface (contract)
│   └── impl/
│       └── ProductServiceImpl.java  # Implementation
│
└── strategy/
    ├── SortStrategy.java            # Strategy interface
    ├── SortStrategyFactory.java     # Factory (discovers all Strategy beans)
    └── impl/
        ├── NameSortStrategy.java    # name_asc
        ├── NameDescSortStrategy.java# name_desc
        ├── PriceAscSortStrategy.java# price_asc
        ├── PriceDescSortStrategy.java# price_desc
        ├── NewestFirstSortStrategy.java # newest
        └── OldestFirstSortStrategy.java # oldest
```

---

## 3. Getting Started

### Prerequisites
- Java 17+
- Maven 3.8+

### Run locally
```bash
cd product-service
mvn spring-boot:run
```

The service starts on **http://localhost:8080**.

| URL | Purpose |
|-----|---------|
| http://localhost:8080/swagger-ui.html | Interactive API docs |
| http://localhost:8080/api-docs | Raw OpenAPI JSON |
| http://localhost:8080/h2-console | In-memory DB console (JDBC URL: `jdbc:h2:mem:productdb`) |

### Build & test
```bash
mvn clean verify          # compile + test
mvn clean package -DskipTests  # fat JAR only
java -jar target/product-service-1.0.0.jar
```

---

## 4. API Reference

Base path: `/api/v1/products`

| Method | Endpoint | Description | Status |
|--------|----------|-------------|--------|
| `POST` | `/` | Create a product | `201 Created` |
| `GET` | `/{id}` | Get product by ID | `200 OK` |
| `GET` | `/sku/{sku}` | Get product by SKU | `200 OK` |
| `GET` | `/` | List all products (paginated) | `200 OK` |
| `GET` | `/category/{category}` | List by category (paginated) | `200 OK` |
| `GET` | `/search?name=` | Search by name (paginated) | `200 OK` |
| `PUT` | `/{id}` | Update product (partial) | `200 OK` |
| `DELETE` | `/{id}` | Delete product | `200 OK` |

### Create product — example request body
```json
{
  "name": "Wireless Headphones Pro",
  "sku": "WHP-2024-BLK",
  "description": "Premium noise-cancelling wireless headphones",
  "price": 129.99,
  "stockQuantity": 50,
  "category": "Electronics"
}
```

### Standard response envelope
```json
{
  "success": true,
  "message": "Product created successfully",
  "data": { ... },
  "timestamp": "2024-05-14T10:30:00"
}
```

### Error response envelope
```json
{
  "status": 422,
  "errorCode": "PRODUCT_004",
  "error": "Unprocessable Entity",
  "message": "Validation failed. Check 'fieldErrors' for details.",
  "path": "/api/v1/products",
  "timestamp": "2024-05-14T10:30:00",
  "fieldErrors": {
    "price": "Price must be greater than zero",
    "sku": "SKU must contain only uppercase letters, digits, and hyphens"
  }
}
```

### Pagination query parameters

| Parameter | Default | Description |
|-----------|---------|-------------|
| `page` | `0` | Zero-based page index |
| `size` | `10` | Items per page (1–100) |
| `sortBy` | `name_asc` | Sort strategy key (see §8) |

---

## 5. Design Patterns

### 5.1 Repository Pattern
`ProductRepository` extends `JpaRepository<Product, Long>`. All database access goes through this interface; the service never touches JPA directly.

### 5.2 Service Layer (Interface + Implementation)
`ProductService` (interface) defines the contract. `ProductServiceImpl` is the sole implementation. Callers depend only on the interface, making swapping or mocking trivial.

### 5.3 Builder Pattern — Lombok `@Builder`
All model classes (`Product`, `ProductRequest`, `ProductUpdateRequest`, `ProductResponse`, `ApiResponse`, `PagedResponse`, `ErrorResponse`) use `@Builder`. This makes test setup and construction readable without large constructors.

```java
ProductRequest req = ProductRequest.builder()
        .name("Widget")
        .sku("WGT-001")
        .price(new BigDecimal("9.99"))
        .stockQuantity(100)
        .category("Misc")
        .build();
```

### 5.4 Factory Method Pattern — `ApiResponse` & `PagedResponse`
Static factory methods create correctly initialised response objects without exposing constructor details:

```java
ApiResponse.success(data)          // wraps any payload
ApiResponse.created(data)          // for 201 Created
ApiResponse.noContent(message)     // for delete confirmation
PagedResponse.of(springDataPage)   // converts Page<T> to PagedResponse<T>
```

### 5.5 Strategy Pattern — Sort Strategies
`SortStrategy` interface has 6 implementations, one per sort option. `SortStrategyFactory` autowires all of them and provides O(1) lookup by name. Adding a new sort option requires only a new `@Component` class — no changes to existing code (Open/Closed Principle).

```
sortBy=price_asc  →  PriceAscSortStrategy  →  Sort.by(ASC, "price")
sortBy=newest     →  NewestFirstSortStrategy → Sort.by(DESC, "createdAt")
```

### 5.6 Observer Pattern — Spring Application Events
When a product is created, `ProductServiceImpl` publishes a `ProductCreatedEvent`. `ProductEventListener` reacts asynchronously (via `@Async`). The service has zero knowledge of what listeners exist.

```
createProduct() → ApplicationEventPublisher.publishEvent(ProductCreatedEvent)
                          ↓  (async)
              ProductEventListener.onProductCreated()
```

**Extension point:** to send an email, update a search index, or push to Kafka, add a new `@EventListener` method — no service code changes required.

### 5.7 DTO Pattern (Request / Response separation)
- `ProductRequest` / `ProductUpdateRequest` — carry inbound data + validation rules.
- `ProductResponse` — read-only view returned to callers.
- `Product` (entity) — internal persistence model, never returned directly.

This decouples the API contract from the database schema.

### 5.8 Mapper/Transformer Pattern — MapStruct
`ProductMapper` is a compile-time generated mapper that handles all field-by-field conversions between the entity and DTOs. Null-safe partial updates are done with:

```java
@BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
void updateEntityFromRequest(ProductUpdateRequest request, @MappingTarget Product product);
```

### 5.9 Chain of Responsibility — Global Exception Handler
`GlobalExceptionHandler` handles exceptions in order from most specific to most general:

```
ProductNotFoundException
  → DuplicateSkuException
    → BusinessException
      → MethodArgumentNotValidException
        → ConstraintViolationException
          → Exception  (catch-all)
```

Each handler produces a standardised `ErrorResponse` with the appropriate HTTP status code.

### 5.10 Singleton Pattern
Every Spring `@Service`, `@Repository`, `@RestController`, `@Component` bean is a singleton (Spring default scope). State is never stored in bean fields; all data flows through method parameters.

---

## 6. Domain Model

### `Product` entity fields

| Field | Type | Constraints | Notes |
|-------|------|-------------|-------|
| `id` | `Long` | Auto-generated | PK |
| `name` | `String` | Not null, 2–100 chars | Display name |
| `sku` | `String` | Not null, unique, 3–50 chars, `[A-Z0-9\-]+` | Stock Keeping Unit |
| `description` | `String` | Optional, max 500 chars | |
| `price` | `BigDecimal` | Not null, > 0, precision(10,2) | USD |
| `stockQuantity` | `Integer` | Not null, ≥ 0 | |
| `category` | `String` | Not null, 2–50 chars | |
| `createdAt` | `LocalDateTime` | Auto-set on insert | JPA audit |
| `updatedAt` | `LocalDateTime` | Auto-set on update | JPA audit |

SKU is immutable after creation and cannot be changed via the update endpoint.

---

## 7. Exception Handling

| Exception | HTTP Status | Error Code |
|-----------|-------------|------------|
| `ProductNotFoundException` | 404 Not Found | `PRODUCT_001` |
| `DuplicateSkuException` | 409 Conflict | `PRODUCT_002` |
| `BusinessException` | 400 Bad Request | `PRODUCT_003` |
| `MethodArgumentNotValidException` | 422 Unprocessable Entity | `PRODUCT_004` |
| `ConstraintViolationException` | 400 Bad Request | `PRODUCT_003` |
| `MethodArgumentTypeMismatchException` | 400 Bad Request | `PRODUCT_003` |
| Unhandled `Exception` | 500 Internal Server Error | `SYSTEM_001` |

All errors follow the same `ErrorResponse` envelope. Field-level validation failures include a `fieldErrors` map showing which field failed and why.

---

## 8. Pagination & Sorting

All list endpoints accept `page`, `size`, and `sortBy` query parameters.

### Available `sortBy` values

| Key | Sorts by |
|-----|----------|
| `name_asc` (default) | Name A → Z |
| `name_desc` | Name Z → A |
| `price_asc` | Price lowest first |
| `price_desc` | Price highest first |
| `newest` | Created date, newest first |
| `oldest` | Created date, oldest first |

An unknown `sortBy` value falls back to `name_asc` with a `WARN` log entry.

### Adding a new sort strategy
1. Create a class implementing `SortStrategy` and annotate it `@Component`.
2. Add the key constant to `AppConstants`.
3. Done — no other changes needed.

---

## 9. Validation Rules

### `ProductRequest` (create)

| Field | Rule |
|-------|------|
| `name` | Required, 2–100 characters |
| `sku` | Required, 3–50 characters, pattern `[A-Z0-9\-]+` |
| `description` | Optional, max 500 characters |
| `price` | Required, > 0.00, max 8 integer + 2 decimal digits |
| `stockQuantity` | Required, ≥ 0 |
| `category` | Required, 2–50 characters |

### `ProductUpdateRequest` (update)
All fields are optional. If present, the same format rules as above apply.

---

## 10. Logging

SLF4J is used via Lombok's `@Slf4j` annotation. Log levels:

| Level | Used for |
|-------|----------|
| `DEBUG` | Method entry, parameters, SQL queries |
| `INFO` | Successful mutations (create / update / delete) with IDs |
| `WARN` | Business rule violations, unknown sort strategies, duplicate SKU attempts |
| `ERROR` | Unexpected exceptions (caught by global handler) |

Configure levels in `application.properties`:
```properties
logging.level.com.tip.ecom=DEBUG       # all service code
logging.level.org.hibernate.SQL=DEBUG  # SQL statements
```

---

## 11. Database

The service uses **H2 in-memory** for local development. Seed data is loaded from `src/main/resources/data.sql` on every startup.

### Switching to PostgreSQL (production)
1. Add the PostgreSQL driver dependency:
   ```xml
   <dependency>
       <groupId>org.postgresql</groupId>
       <artifactId>postgresql</artifactId>
       <scope>runtime</scope>
   </dependency>
   ```
2. Update `application.properties` (or use environment variables):
   ```properties
   spring.datasource.url=jdbc:postgresql://localhost:5432/productdb
   spring.datasource.username=postgres
   spring.datasource.password=secret
   spring.jpa.hibernate.ddl-auto=validate
   spring.h2.console.enabled=false
   ```
3. Use Flyway or Liquibase for schema migrations.

---

## 12. Swagger / OpenAPI

| URL | Description |
|-----|-------------|
| `/swagger-ui.html` | Interactive Swagger UI |
| `/api-docs` | OpenAPI 3 JSON spec |

Every endpoint is annotated with:
- `@Tag` at class level (groups endpoints)
- `@Operation` with summary and description
- `@ApiResponses` with response codes and descriptions
- `@Parameter` on non-obvious query params
- `@Schema` on all DTO fields with examples

---

## 13. Testing

Tests live in `src/test/java/com/tip/ecom/`.

```bash
mvn test                   # run all tests
mvn test -Dtest=ProductServiceApplicationTests  # single class
```

Current test coverage in `ProductServiceApplicationTests`:

| Test | Verifies |
|------|----------|
| `contextLoads` | Spring context starts successfully |
| `createProduct_success` | Full create flow with audit timestamps |
| `createProduct_duplicateSku_throwsException` | `DuplicateSkuException` on duplicate SKU |
| `getProductById_notFound_throwsException` | `ProductNotFoundException` for unknown ID |
| `deleteProduct_thenGetById_throwsException` | Delete then fetch → 404 |
| `getAllProducts_returnsPaginatedResult` | Pagination structure is correct |

### Adding new tests
- Integration tests: use `@SpringBootTest` + H2 (already configured).
- Unit tests: use `@ExtendWith(MockitoExtension.class)` and mock `ProductRepository`.

---

## 14. Production Checklist

Before deploying to production, address the following:

- [ ] Replace H2 with PostgreSQL; set `ddl-auto=validate`
- [ ] Externalise credentials via environment variables or a secrets manager (Vault, AWS Secrets Manager)
- [ ] Add Spring Security (JWT / OAuth 2 for API authentication)
- [ ] Enable HTTPS (TLS termination at load balancer or via `server.ssl.*`)
- [ ] Set `spring.h2.console.enabled=false`
- [ ] Add Spring Boot Actuator for health/metrics (`/actuator/health`)
- [ ] Configure Micrometer + Prometheus/Grafana for observability
- [ ] Add database migrations with Flyway or Liquibase
- [ ] Set up structured JSON logging for log aggregation (Logstash, Splunk, CloudWatch)
- [ ] Add rate limiting (bucket4j or API gateway)
- [ ] Upgrade Spring Boot parent to the latest patch version for CVE fixes
- [ ] Configure CORS for known front-end origins only

---

*Generated for Retail Store Platform — product-service v1.0.0*
