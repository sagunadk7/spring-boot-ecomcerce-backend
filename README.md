# Spring Boot Ecommerce Backend

A stateless REST API for a multi-vendor ecommerce platform, built with Spring Boot 4 and PostgreSQL. It supports phone-number OTP login, JWT-protected requests, product and inventory management, shopping carts, customer orders, and vendor order-item fulfillment.

## Features

- OTP-based login with five-minute verification codes
- JWT bearer authentication and role-aware Spring Security principals
- Product CRUD with category, price, currency, and stock fields
- Product ownership checks for update and delete operations
- Shopping cart with quantity merging and insufficient-stock validation
- Order creation from the full cart and automatic cart clearing
- Customer order history and order lookup
- Paginated vendor order items and order-item status updates
- JPA auditing with created and updated timestamps
- PostgreSQL persistence through Spring Data JPA/Hibernate

## Technology

| Component | Technology |
| --- | --- |
| Language | Java 21 |
| Framework | Spring Boot 4.1.2 |
| Web | Spring MVC / `spring-boot-starter-webmvc` |
| Persistence | Spring Data JPA, Hibernate |
| Database | PostgreSQL |
| Security | Spring Security, JJWT 0.13.0 |
| Validation | Jakarta Bean Validation |
| Build | Maven Wrapper |
| Utilities | Lombok |

## Project Structure

```text
src/main/java/com/sagun/ecommerce_backend/
├── config/             # Security and JPA auditing
├── controller/         # REST controllers
├── customExceptions/   # Domain exceptions
├── dto/                # API request and response records
├── entity/             # JPA entities
├── enums/              # Roles, OTP types, categories, and order statuses
├── filter/             # JWT authentication filter
├── globalExceptions/   # Exception-handling definitions
├── principal/          # Authenticated UserDetails implementation
├── repository/         # Spring Data repositories
├── service/            # Authentication and business logic
└── utils/              # JWT and OTP utilities
```

## Prerequisites

- Java 21
- PostgreSQL
- A PostgreSQL database and credentials
- A secret key of at least 32 characters for HMAC-SHA JWT signing

The included Maven Wrapper means a separate Maven installation is not required.

## Configuration

The application requires environment variables; no database or JWT defaults are provided in `application.properties`.

| Variable | Required | Description | Example |
| --- | --- | --- | --- |
| `SPRING_DATASOURCE_URL` | Yes | PostgreSQL JDBC URL | `jdbc:postgresql://localhost:5432/ecommerce` |
| `SPRING_DATASOURCE_USERNAME` | Yes | Database username | `ecommerce` |
| `SPRING_DATASOURCE_PASSWORD` | Yes | Database password | `change-me` |
| `JWT_ACCESS_TOKEN_EXPIRATION` | Yes | Access-token lifetime in milliseconds | `900000` |
| `JWT_SECRET_KEY` | Yes | HMAC signing key; keep this secret | `replace-with-at-least-32-random-characters` |

Create a database before starting the application:

```sql
CREATE DATABASE ecommerce;
```

For local development, export the variables:

```bash
export SPRING_DATASOURCE_URL='jdbc:postgresql://localhost:5432/ecommerce'
export SPRING_DATASOURCE_USERNAME='ecommerce'
export SPRING_DATASOURCE_PASSWORD='change-me'
export JWT_ACCESS_TOKEN_EXPIRATION='900000'
export JWT_SECRET_KEY='replace-with-at-least-32-random-characters'
```

On Windows PowerShell:

```powershell
$env:SPRING_DATASOURCE_URL="jdbc:postgresql://localhost:5432/ecommerce"
$env:SPRING_DATASOURCE_USERNAME="ecommerce"
$env:SPRING_DATASOURCE_PASSWORD="change-me"
$env:JWT_ACCESS_TOKEN_EXPIRATION="900000"
$env:JWT_SECRET_KEY="replace-with-at-least-32-random-characters"
```

Hibernate uses `spring.jpa.hibernate.ddl-auto=update`, and SQL logging is enabled in `application.properties`.

## Running the Application

Linux/macOS:

```bash
./mvnw spring-boot:run
```

Windows:

```powershell
mvnw.cmd spring-boot:run
```

The API listens on `http://localhost:8080` by default.

Build and run the JAR:

```bash
./mvnw clean package
java -jar target/ecommerce-backend-0.0.1-SNAPSHOT.jar
```

## Authentication

Only these endpoints are public:

- `POST /api/v1/auth/get-code`
- `POST /api/v1/auth/verify-otp`

Every other endpoint requires:

```http
Authorization: Bearer <access-token>
```

### 1. Request an OTP

Send the 10-digit phone number as a JSON string:

```bash
curl --request POST 'http://localhost:8080/api/v1/auth/get-code' \
  --header 'Content-Type: application/json' \
  --data '"9812345678"'
```

The response includes the OTP, expiry timestamp, and remaining lifetime:

```json
{
  "message": "Verification code sent successfully",
  "otp": "123456",
  "expiresAt": "2026-12-14T05:00:00",
  "expiresInSeconds": 300
}
```

If an active OTP already exists, the API returns that code and its remaining lifetime. Requesting a code creates or reuses a user record. OTPs expire after five minutes.

> **Development behavior:** the OTP is returned in the API response. This repository does not send SMS messages. Replace this with a secure delivery provider before production use and never expose OTP values in production responses.

### 2. Verify the OTP

```bash
curl --request POST 'http://localhost:8080/api/v1/auth/verify-otp' \
  --header 'Content-Type: application/json' \
  --data '{
    "phoneNumber": "9812345678",
    "otp": "123456"
  }'
```

Successful verification returns:

```json
{
  "accessToken": "<jwt>",
  "tokenType": "Bearer",
  "expiresInSeconds": 900
}
```

The OTP is cleared after successful verification. Set `JWT_ACCESS_TOKEN_EXPIRATION=900000` for an equivalent 15-minute JWT lifetime.

## API Reference

### Authentication

| Method | Endpoint | Auth | Description |
| --- | --- | --- | --- |
| `POST` | `/api/v1/auth/get-code` | Public | Create or reuse a six-digit OTP for a 10-digit phone number |
| `POST` | `/api/v1/auth/verify-otp` | Public | Verify the OTP and return a bearer JWT |

### Profile

| Method | Endpoint | Auth | Description |
| --- | --- | --- | --- |
| `PATCH` | `/api/v1/user-profile` | JWT | Update username, phone number, or email |

Example:

```bash
curl --request PATCH 'http://localhost:8080/api/v1/user-profile' \
  --header 'Authorization: Bearer <access-token>' \
  --header 'Content-Type: application/json' \
  --data '{
    "username": "store-owner",
    "phoneNumber": "9812345678",
    "email": "owner@example.com"
  }'
```

### Products

| Method | Endpoint | Auth | Description |
| --- | --- | --- | --- |
| `POST` | `/api/v1/products` | JWT | Add a product for the authenticated user |
| `GET` | `/api/v1/products/{productId}` | JWT | Retrieve a product |
| `PUT` | `/api/v1/products/{productId}` | JWT | Update a product owned by the authenticated user |
| `DELETE` | `/api/v1/products/{productId}` | JWT | Delete a product owned by the authenticated user |
| `GET` | `/api/v1/products` | JWT | List products owned by the authenticated user |

Create a product:

```json
{
  "productName": "Wireless Keyboard",
  "description": "Compact Bluetooth keyboard",
  "categories": ["ELECTRONICS"],
  "price": 49.99,
  "currency": "USD",
  "stockQuantity": 25
}
```

Product names must contain 5-100 characters. Categories may contain `ELECTRONICS`, `CLOTHING`, `HOME`, or `BOOKS`. Currency must be exactly three characters, price must be positive, and stock quantity cannot be negative.

### Cart

| Method | Endpoint | Auth | Description |
| --- | --- | --- | --- |
| `POST` | `/api/v1/cart/items` | JWT | Add or merge one or more product quantities |
| `GET` | `/api/v1/cart` | JWT | Retrieve the current cart |
| `GET` | `/api/v1/cart/items/{itemId}` | JWT | Retrieve one cart item |
| `DELETE` | `/api/v1/cart/items/{cartItemId}` | JWT | Remove a cart item |

Add cart items:

```json
[
  {
    "productId": 10,
    "quantity": 2
  },
  {
    "productId": 11,
    "quantity": 1
  }
]
```

Duplicate product entries in the same request are combined. The response includes accepted items, calculated subtotals, total quantity and price, currencies, and a `CartIssue` entry for missing products or insufficient stock.

### Customer Orders

| Method | Endpoint | Auth | Description |
| --- | --- | --- | --- |
| `GET` | `/api/v1/user/order` | JWT | List the authenticated customer's orders |
| `POST` | `/api/v1/user/order` | JWT | Create an order from all valid cart items |
| `GET` | `/api/v1/user/order/{orderId}` | JWT | Retrieve one of the customer's orders |

Creating an order snapshots the cart item product name, unit price, currency, quantity, and vendor. It returns an order containing item line totals and clears the cart after the order is saved.

### Vendor Order Items

| Method | Endpoint | Auth | Description |
| --- | --- | --- | --- |
| `GET` | `/api/v1/vendor/order-items` | JWT | Paginate order items assigned to the authenticated vendor |
| `PATCH` | `/api/v1/vendor/order-items/{id}/status?status=<STATUS>` | JWT | Update an owned order item's status |

Valid status values are `PENDING`, `CONFIRMED`, `SHIPPED`, `DELIVERED`, and `CANCELLED`.

Spring Data pagination parameters are supported, for example:

```text
GET /api/v1/vendor/order-items?page=0&size=20&sort=createdAt,desc
```

Delivered and cancelled items cannot be changed again.

## Data Model

- `User`: phone number, optional username/email, role list, and enabled state
- `LoginCode`: six-digit code and expiry associated with a user
- `Product`: vendor owner, name, description, categories, price, currency, and stock
- `Cart` / `CartItem`: one cart per user and one quantity record per product
- `Order` / `OrderItem`: customer order and vendor-specific order-item snapshots
- `BaseEntity`: identity, JPA auditing timestamps, and optimistic locking version

## Tests

Run the test suite:

```bash
./mvnw test
```

The current test suite verifies that the Spring application context loads successfully.

## Production Checklist

- Use HTTPS and a trusted reverse proxy
- Replace OTP responses with SMS/email delivery
- Store the JWT secret and database credentials in a secrets manager
- Set a strong, environment-specific JWT signing key
- Configure CORS for the expected frontend origins
- Use managed migrations instead of relying on Hibernate schema updates
- Restrict SQL logging and add centralized structured logging
- Add integration tests for authentication, stock validation, ownership, and order flows
