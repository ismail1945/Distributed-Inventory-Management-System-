# Distributed Inventory Management System

A Spring Boot + MySQL backend implementing JWT authentication, role-based authorization, product management, inventory tracking, and warehouse management with layered architecture.

## Tech Stack
- Java 17
- Spring Boot (Web, Security, Data JPA, Validation)
- MySQL + Hibernate/JPA
- JWT (jjwt)

## Implemented Features
- JWT auth APIs (`/api/auth/register`, `/api/auth/login`)
- Role-based authorization (`ADMIN`, `MANAGER`, `USER`)
- Product CRUD APIs with optimized search and pagination
- Inventory tracking APIs (upsert, adjust, lookup)
- Warehouse management CRUD APIs
- Centralized exception handling and request validation

## Run
```bash
mvn spring-boot:run
```

Environment variables (optional):
- `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`
- `JWT_SECRET` (base64 secret)
- `JWT_EXPIRATION_SECONDS`

## API Summary
- `POST /api/auth/register`
- `POST /api/auth/login`
- `POST|PUT|DELETE /api/products` (role restricted)
- `GET /api/products` (search: `query`, `category`, `minPrice`, `maxPrice`, `page`, `size`)
- `POST|PUT|GET|DELETE /api/warehouses` (role restricted for write)
- `POST /api/inventories`
- `PATCH /api/inventories/adjust`
- `GET /api/inventories?productId=&warehouseId=`
