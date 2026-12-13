# Spring Boot Ecommerce Backend

A RESTful ecommerce backend built with Spring Boot. It provides OTP-based authentication, product management, shopping carts, customer orders, vendor order management, and JWT authorization.

## Features

- Phone-number and OTP login
- Stateless JWT authentication
- Role-aware user principals
- Product creation, retrieval, update, and deletion
- Shopping cart add, view, and remove operations
- Customer order creation and order history
- Vendor order-item listing and status updates
- PostgreSQL persistence with Spring Data JPA
- Bean validation and centralized exception handling

## Tech Stack

| Component | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4.1.2 |
| Data | Spring Data JPA / Hibernate |
| Database | PostgreSQL |
| Security | Spring Security, JWT |
| Build | Maven Wrapper |
| Validation | Jakarta Validation |
| Utility | Lombok |

## Project Structure

```text
src/main/java/com/sagun/ecommerce_backend/
├── config/             # Security and JPA auditing configuration
├── controller/         # REST API endpoints
├── customExceptions/   # Domain-specific exceptions
├── dto/                # Request and response models
├── entity/             # JPA entities
├── enums/              # Roles, statuses, categories, and OTP types
├── filter/             # JWT authentication filter
├── globalExceptions/   # Centralized exception handling
├── principal/          # Authenticated user principal
├── repository/         # Spring Data repositories
├── service/            # Business logic
└── utils/              # JWT and OTP utilities
```

## Prerequisites

- Java 21 or newer
- PostgreSQL 13 or newer
- Maven is not required separately; use the included Maven Wrapper

## Database Setup

Create a PostgreSQL database and user matching the application defaults:

```sql
CREATE DATABASE ecommerce;
CREATE USER ecommerceadmin WITH PASSWORD 'elogin@1';
GRANT ALL PRIVILEGES ON DATABASE ecommerce TO ecommerceadmin;
```

The default connection settings are in `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/ecommerce
spring.datasource.username=ecommerceadmin
spring.datasource.password=elogin@1
spring.jpa.hibernate.ddl-auto=update
```

You can override them with Spring Boot environment variables:

```bash
export SPRING_DATASOURCE_URL='jdbc:postgresql://localhost:5432/ecommerce'
export SPRING_DATASOURCE_USERNAME='ecommerceadmin'
export SPRING_DATASOURCE_PASSWORD='your-password'
```

## Run the Application

On Linux or macOS:

```bash
./mvnw spring-boot:run
```

On Windows:

```powershell
mvnw.cmd spring-boot:run
```

The API starts at `http://localhost:8080` by default.

## Authentication

Authentication uses a 10-digit phone number and a six-digit OTP.

1. Request an OTP by sending the phone number as a JSON string.
2. The OTP is returned in the API response. It is also stored in the database and expires after five minutes.
3. Verify the OTP to receive a bearer JWT.
4. Send the token in subsequent requests:

```http
Authorization: Bearer <access-token>
```

JWT access tokens expire after 15 minutes.

### Request an OTP

```bash
curl --request POST 'http://localhost:8080/api/v1/auth/get-code' \
  --header 'Content-Type: application/json' \
  --data '"9812345678"'
```

### Verify an OTP

```bash
curl --request POST 'http://localhost:8080/api/v1/auth/verify-otp' \
  --header 'Content-Type: application/json' \
  --data '{
    "phoneNumber": "9812345678",
    "otp": "123456"
  }'
```

## API Overview

All endpoints use the `/api/v1` base path. Authentication endpoints are public; the remaining endpoints require a valid JWT.

| Area | Method | Endpoint | Description |
|---|---|---|---|
| Auth | `POST` | `/auth/get-code` | Request a login OTP |
| Auth | `POST` | `/auth/verify-otp` | Verify OTP and return a JWT |
| Profile | `PATCH` | `/user-profile` | Update the authenticated user's profile |
| Products | `POST` | `/products` | Add a product |
| Products | `GET` | `/products/{productId}` | Get a product by ID |
| Products | `PUT` | `/products/{productId}` | Update a product |
| Products | `DELETE` | `/products/{productId}` | Delete a product |
| Products | `GET` | `/products` | List products owned by the authenticated user |
| Cart | `POST` | `/cart/items` | Add one or more items to the cart |
| Cart | `GET` | `/cart` | Get the authenticated user's cart |
| Cart | `GET` | `/cart/items/{itemId}` | Get a cart item |
| Cart | `DELETE` | `/cart/items/{cartItemId}` | Remove a cart item |
| Customer orders | `GET` | `/user/order` | List the customer's orders |
| Customer orders | `POST` | `/user/order` | Create an order from the cart |
| Customer orders | `GET` | `/user/order/{orderId}` | Get a customer order by ID |
| Vendor orders | `GET` | `/vendor/order-items` | Page through vendor order items |
| Vendor orders | `PATCH` | `/vendor/order-items/{id}/status` | Update an order-item status |

## Testing

Run the test suite:

```bash
./mvnw test
```

## Build

Build and package the application:

```bash
./mvnw clean package
```

The generated JAR is written to `target/ecommerce-backend-0.0.1-SNAPSHOT.jar`.

Run the packaged application:

```bash
java -jar target/ecommerce-backend-0.0.1-SNAPSHOT.jar
```

## Development Notes

- JPA auditing and Hibernate schema updates are enabled for the configured datasource.
- OTPs are currently returned in the login response for development/testing. A production deployment should integrate an SMS provider and avoid exposing OTP values.
- The JWT signing key is currently defined in application code. Move it to a secure environment variable or secrets manager before deploying.
- Use HTTPS and strong, rotated database and signing credentials in production.
