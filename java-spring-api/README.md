# Product API — Spring Boot

A small, production-shaped REST API for managing products. In-memory store (no
database needed to run), with validation, RFC 7807 error responses, actuator
health, tests, and a Dockerfile.

## Requirements

- Java 17+
- Maven 3.8+ (or use the Dockerfile)

## Run

```bash
cd java-spring-api
mvn spring-boot:run
```

The API starts on **http://localhost:8080**.

## Build & test

```bash
mvn clean package        # runs tests, builds target/product-api-0.0.1-SNAPSHOT.jar
java -jar target/product-api-0.0.1-SNAPSHOT.jar
```

## Docker

```bash
docker build -t product-api .
docker run -p 8080:8080 product-api
```

## Endpoints

| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/products` | List all products (`?name=` to filter) |
| GET | `/api/products/{id}` | Get one product |
| POST | `/api/products` | Create a product |
| PUT | `/api/products/{id}` | Update a product |
| DELETE | `/api/products/{id}` | Delete a product |
| GET | `/actuator/health` | Health check |

## Examples

```bash
# Create
curl -i -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{"name":"Wireless Mouse","description":"Ergonomic 2.4GHz mouse","price":799.00}'

# List
curl http://localhost:8080/api/products

# Filter by name
curl "http://localhost:8080/api/products?name=wireless"

# Get one
curl http://localhost:8080/api/products/1

# Update
curl -X PUT http://localhost:8080/api/products/1 \
  -H "Content-Type: application/json" \
  -d '{"name":"Wireless Mouse Pro","description":"Updated","price":999.00}'

# Delete
curl -X DELETE http://localhost:8080/api/products/1
```

## Validation

Requests are validated with Jakarta Bean Validation:

- `name` — required, max 120 chars
- `description` — optional, max 1000 chars
- `price` — required, zero or positive

Invalid requests return `400` with a `errors` map:

```json
{
  "title": "Validation failed",
  "status": 400,
  "detail": "Request validation failed",
  "errors": { "name": "name is required" }
}
```

## Project structure

```
java-spring-api/
├── pom.xml
├── Dockerfile
└── src
    ├── main
    │   ├── java/com/example/product
    │   │   ├── ProductApiApplication.java
    │   │   ├── controller/ProductController.java
    │   │   ├── service/ProductService.java
    │   │   ├── model/Product.java
    │   │   ├── dto/ProductRequest.java
    │   │   └── exception/
    │   └── resources/application.yml
    └── test/java/com/example/product/ProductControllerTest.java
```

## Next steps

- Replace the in-memory `Map` in `ProductService` with Spring Data JPA + a
  database (PostgreSQL) and add Flyway migrations.
- Add OpenAPI/Swagger via `springdoc-openapi`.
- Wire it into the `charts/product` Helm chart in this repo for Kubernetes.
