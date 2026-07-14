# Warehouse Accounting System

A REST API for managing an online store's warehouse, including products, categories, warehouses, stock levels, reservations, discounts, and a comprehensive audit trail of movements.

## Tech Stack

- **Java 17**, **Spring Boot 3.2.5**
- **Spring Web**, **Spring Data JPA (Hibernate)**, **Spring Security**, **Spring AOP**, **Bean Validation**
- **MySQL 8** (Primary database)
- **Flyway** (Database migrations)
- **JWT** (Authentication)
- **springdoc-openapi (Swagger UI)** (API documentation)
- **JUnit 5**, **Mockito**, **AssertJ** (Testing)
- **Jacoco** (Code coverage, 80%+ target)
- **Docker / Docker Compose** (Containerization)

## Architecture

The project follows a layered architecture:

- `controller`: Handles HTTP requests, input validation, and DTO mapping.
- `service`: Contains core business logic and transaction management.
- `repository`: Spring Data JPA interfaces for database access.
- `entity`: JPA entities mapped to the database.
- `dto`: Request and response data transfer objects.
- `security`: JWT configuration and security filters.
- `aspect`: AOP-based cross-cutting concerns (e.g., logging).
- `exception`: Global exception handling (`@RestControllerAdvice`).

## Database Schema

9 normalized tables:

| Table              | Description                                    |
|--------------------|------------------------------------------------|
| `roles`            | User roles (ADMIN, MANAGER, USER)              |
| `users`            | System users linked to roles                   |
| `categories`       | Product categories                             |
| `products`         | Products with SKU, price, category FK          |
| `warehouses`       | Physical warehouse locations                   |
| `stock`            | Current quantities per product and warehouse   |
| `stock_movements`  | Immutable ledger for all IN/OUT operations     |
| `discounts`        | Time-bound discount campaigns per product      |
| `reservations`     | Pending/completed/cancelled reservations       |
| `reservation_stock`| Join table for reservation-stock relationships |

## Roles & Permissions

| Role    | Permissions                                                          |
|---------|----------------------------------------------------------------------|
| ADMIN   | Full access: manage users, warehouses, products, stock, reservations |
| MANAGER | Manage categories, products, stock movements, complete reservations  |
| USER    | Browse catalog, view stock, make/cancel reservations                 |

## Quick Start

### Prerequisites

- Docker & Docker Compose **or** Java 17 + Maven + MySQL 8

### Environment Variables

Create a `.env` file in the project root:

```env
MYSQL_ROOT_PASSWORD=rootpassword
MYSQL_DATABASE=warehouse
MYSQL_USER=warehouse_user
MYSQL_PASSWORD=warehouse_pass
JWT_SECRET=your-256-bit-jwt-secret-key-change-in-production
```

For local development (without Docker), the application defaults to:
- `DB_HOST=localhost`, `DB_PORT=3306`, `DB_NAME=warehouse`
- `DB_USER=warehouse_user`, `DB_PASSWORD=warehouse_pass`
- `JWT_SECRET=dev-secret-key`

### Docker (Recommended)

```bash
docker compose up --build
```

API available at `http://localhost:8080`.

### Local Development

```bash
mvn spring-boot:run
```

## API Reference

### Auth

```bash
# Register
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"user@shop.com","password":"password123","fullName":"John Doe"}'
# Response: 201 {"token":"eyJ...","email":"user@shop.com","role":"USER"}

# Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"user@shop.com","password":"password123"}'
# Response: 200 {"token":"eyJ...","email":"user@shop.com","role":"USER"}
```

### Categories

```bash
# List all
curl http://localhost:8080/api/categories

# Create (ADMIN/MANAGER)
curl -X POST http://localhost:8080/api/categories \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{"name":"Electronics","description":"Electronic devices"}'
```

### Products

```bash
# List with optional ?categoryId=1
curl http://localhost:8080/api/products?page=0&size=20

# Get by ID
curl http://localhost:8080/api/products/1

# Create (ADMIN/MANAGER)
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{"sku":"SKU-001","name":"Wireless Mouse","description":"Ergonomic mouse","price":29.99,"categoryId":1}'

# Delete (ADMIN only)
curl -X DELETE http://localhost:8080/api/products/1 \
  -H "Authorization: Bearer <token>"
```

### Warehouses

```bash
# List all (public)
curl http://localhost:8080/api/warehouses

# Create (ADMIN only)
curl -X POST http://localhost:8080/api/warehouses \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{"name":"Main Warehouse","address":"123 Storage Ave"}'
```

### Stock

```bash
# View stock levels (public)
curl "http://localhost:8080/api/stock?productId=1&warehouseId=1&page=0&size=20"

# Register movement (ADMIN/MANAGER)
curl -X POST http://localhost:8080/api/stock/movements \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{"productId":1,"warehouseId":1,"type":"IN","quantity":50,"comment":"New shipment"}'

# View movement history
curl http://localhost:8080/api/stock/1/movements \
  -H "Authorization: Bearer <token>"
```

### Reservations

```bash
# Create reservation (USER only)
curl -X POST http://localhost:8080/api/reservations \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{"productId":1,"warehouseId":1,"quantity":3}'

# List own reservations (USER) / all (ADMIN)
curl http://localhost:8080/api/reservations \
  -H "Authorization: Bearer <token>"

# Cancel (OWNER or ADMIN)
curl -X PATCH http://localhost:8080/api/reservations/1/cancel \
  -H "Authorization: Bearer <token>"

# Complete (ADMIN/MANAGER)
curl -X PATCH http://localhost:8080/api/reservations/1/complete \
  -H "Authorization: Bearer <token>"
```

### Discounts

```bash
# List all (ADMIN only)
curl http://localhost:8080/api/discounts \
  -H "Authorization: Bearer <token>"

# Create
curl -X POST http://localhost:8080/api/discounts \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{"productId":1,"discountPercent":20,"startDate":"2026-07-15T00:00:00","endDate":"2026-08-15T00:00:00"}'
```

### Users (ADMIN only)

```bash
# List users
curl http://localhost:8080/api/users \
  -H "Authorization: Bearer <token>"

# Update user role
curl -X PATCH http://localhost:8080/api/users/1/role \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{"role":"MANAGER"}'
```

## Testing

```bash
# Run all tests with coverage
mvn clean test

# View coverage report
open target/site/jacoco/index.html
```

Current coverage: **80%+ line coverage** across business logic, controllers, and security layer.

## API Documentation

Once running:
- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON:** `http://localhost:8080/v3/api-docs`
