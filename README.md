# 🛒 CommerceHub — E-Commerce Backend System

![Java](https://img.shields.io/badge/Java-17-blue?logo=java)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-brightgreen?logo=springboot)
![MySQL](https://img.shields.io/badge/MySQL-8.0-orange?logo=mysql)
![JWT](https://img.shields.io/badge/Auth-JWT-yellow)
![Docker](https://img.shields.io/badge/Docker-Compose-blue?logo=docker)
![Swagger](https://img.shields.io/badge/Docs-Swagger%20UI-green?logo=swagger)

---

## 📌 1. Project Overview

**CommerceHub** is a production-grade **E-Commerce Backend System** built with **Java 17** and **Spring Boot 3**. It provides a complete set of REST APIs to manage an online shopping platform including users, products, shopping cart, orders, payments, and inventory.

### Business Purpose
An e-commerce company needs a scalable backend to manage all online shopping operations — including product listing, user registration, shopping cart, order placement, and payment management. This system exposes REST APIs that can be consumed by any web or mobile client.

### Key Features
- 🔐 JWT-based Authentication and Authorization
- 👥 Role-based Access Control (ADMIN / CUSTOMER)
- 🛍️ Product listing with Pagination and Filtering
- 🛒 Shopping Cart Management
- 📦 Order Placement and Status Tracking
- 💳 Payment Simulation
- 📊 Automatic Inventory Management
- 📧 Email Notifications for Order Confirmation
- 📄 Swagger UI API Documentation
- 🐳 Docker + Docker Compose Containerization
- 🧪 JUnit 5 + Mockito Unit Tests
- 📝 SLF4J / Logback Logging

### Tech Stack

| Component        | Technology                      |
|------------------|---------------------------------|
| Language         | Java 17                         |
| Framework        | Spring Boot 3.x                 |
| ORM              | Spring Data JPA / Hibernate     |
| Database         | MySQL 8.0                       |
| Security         | Spring Security + JWT           |
| Build Tool       | Maven                           |
| Testing          | JUnit 5, Mockito                |
| Logging          | SLF4J / Logback                 |
| Documentation    | Swagger UI (SpringDoc OpenAPI)  |
| Containerization | Docker + Docker Compose         |
| Email            | Spring Mail (Gmail SMTP)        |

---

## 🚀 2. How to Run Locally

### Prerequisites
- Java 17+
- Maven 3.8+
- MySQL 8.0
- Git
- Docker Desktop (for Docker option)

---

### Option A — Run Without Docker

#### Step 1 — Clone the Repository
```bash
git clone https://github.com/Codexsubu/commercehub.git
cd commercehub
```

#### Step 2 — Create MySQL Database
```sql
CREATE DATABASE commercehub_db;
```

#### Step 3 — Configure application.properties
Open `src/main/resources/application.properties` and update:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/commercehub_db
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

jwt.secret=your_jwt_secret_key
jwt.expiration=86400000

spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=your-email@gmail.com
spring.mail.password=your-app-password
```

#### Step 4 — Build and Run
```bash
mvn clean install
mvn spring-boot:run
```

#### Step 5 — Access the Application
```
API Base URL : http://localhost:8080/api
Swagger UI   : http://localhost:8080/swagger-ui/index.html
```

---

### Option B — Run With Docker

#### Step 1 — Clone the Repository
```bash
git clone https://github.com/Codexsubu/commercehub.git
cd commercehub
```

#### Step 2 — Start All Containers
```bash
docker-compose up --build
```

This starts:
- `commercehub_app` → Spring Boot App on port `8080`
- `commercehub_mysql` → MySQL 8.0 on port `3306`

#### Step 3 — Access the Application
```
API Base URL : http://localhost:8080/api
Swagger UI   : http://localhost:8080/swagger-ui/index.html
```

#### Step 4 — Stop Containers
```bash
docker-compose down
```

---

## 📡 3. API Documentation

### Swagger UI (Full Interactive Docs)
```
http://localhost:8080/swagger-ui/index.html
```

### Authentication
All protected endpoints require JWT token in the header:
```
Authorization: Bearer <your_jwt_token>
```

---

### 👤 User APIs

| Method | Endpoint              | Access        | Description         |
|--------|-----------------------|---------------|---------------------|
| POST   | /api/users/register   | Public        | Register new user   |
| POST   | /api/users/login      | Public        | Login & get JWT     |
| GET    | /api/users/{id}       | Authenticated | Get user by ID      |
| PUT    | /api/users/{id}       | Authenticated | Update user profile |
| DELETE | /api/users/{id}       | Admin only    | Delete user         |
| GET    | /api/users            | Admin only    | Get all users       |

**Register Request:**
```json
{
  "name": "John Doe",
  "email": "john@example.com",
  "password": "password123"
}
```
**Login Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "email": "john@example.com",
  "role": "CUSTOMER"
}
```

---

### 📦 Product APIs

| Method | Endpoint           | Access | Description                  |
|--------|--------------------|--------|------------------------------|
| POST   | /api/products      | Admin  | Add new product              |
| GET    | /api/products      | Public | Get all products (paginated) |
| GET    | /api/products/{id} | Public | Get product by ID            |
| PUT    | /api/products/{id} | Admin  | Update product               |
| DELETE | /api/products/{id} | Admin  | Delete product               |

**Query Parameters:**
```
?page=0&size=10&sortBy=price&category=Electronics&minPrice=100&maxPrice=5000
```

---

### 🛒 Cart APIs

| Method | Endpoint                     | Access   | Description      |
|--------|------------------------------|----------|------------------|
| POST   | /api/cart/add/{productId}    | Customer | Add to cart      |
| PUT    | /api/cart/update/{productId} | Customer | Update quantity  |
| DELETE | /api/cart/remove/{productId} | Customer | Remove from cart |
| GET    | /api/cart                    | Customer | View cart        |

---

### 📋 Order APIs

| Method | Endpoint                | Access   | Description           |
|--------|-------------------------|----------|-----------------------|
| POST   | /api/orders/checkout    | Customer | Place order from cart |
| GET    | /api/orders             | Customer | View order history    |
| GET    | /api/orders/{id}        | Auth     | Get order by ID       |
| PUT    | /api/orders/{id}/status | Admin    | Update order status   |

**Order Status Flow:**
```
PLACED → SHIPPED → DELIVERED
PLACED → CANCELLED
```

---

### 💳 Payment APIs

| Method | Endpoint                    | Access   | Description      |
|--------|-----------------------------|----------|------------------|
| POST   | /api/payments/pay/{orderId} | Customer | Simulate payment |

---

## 🗄 4. Database Schema

### 🔗 Relationships Between Tables

| Relationship | Type | Description |
|---|---|---|
| USERS → ORDERS | One to Many (1:N) | One user can place many orders |
| USERS → CARTS | One to One (1:1) | Each user has exactly one cart |
| CARTS → CART_ITEMS | One to Many (1:N) | One cart can have many cart items |
| ORDERS → ORDER_ITEMS | One to Many (1:N) | One order can have many order items |
| PRODUCTS → CART_ITEMS | One to Many (1:N) | One product can be in many cart items |
| PRODUCTS → ORDER_ITEMS | One to Many (1:N) | One product can be in many order items |

### Entity Relationship Overview
```
USERS ──(1:1)──► CARTS ──(1:N)──► CART_ITEMS ──(N:1)──► PRODUCTS
  │                                                            ▲
  └──(1:N)──► ORDERS ──(1:N)──► ORDER_ITEMS ──(N:1)──────────┘
```

---

### 📋 Table: users
| Column   | Type         | Constraints              |
|----------|--------------|--------------------------|
| id       | BIGINT       | PK, AUTO_INCREMENT       |
| name     | VARCHAR(100) | NOT NULL                 |
| email    | VARCHAR(100) | UNIQUE, NOT NULL         |
| password | VARCHAR(255) | NOT NULL                 |
| role     | ENUM         | ADMIN, CUSTOMER          |

---

### 📋 Table: products
| Column      | Type         | Constraints        |
|-------------|--------------|--------------------|
| id          | BIGINT       | PK, AUTO_INCREMENT |
| name        | VARCHAR(100) | NOT NULL           |
| description | TEXT         |                    |
| price       | DOUBLE       | NOT NULL           |
| stock       | INT          | NOT NULL           |
| category    | VARCHAR(50)  |                    |
| image_url   | VARCHAR(255) |                    |
| rating      | DOUBLE       |                    |

---

### 📋 Table: carts
| Column      | Type   | Constraints        |
|-------------|--------|--------------------|
| id          | BIGINT | PK, AUTO_INCREMENT |
| user_id     | BIGINT | FK → users(id)     |
| total_price | DOUBLE |                    |

---

### 📋 Table: cart_items
| Column     | Type   | Constraints        |
|------------|--------|--------------------|
| id         | BIGINT | PK, AUTO_INCREMENT |
| cart_id    | BIGINT | FK → carts(id)     |
| product_id | BIGINT | FK → products(id)  |
| quantity   | INT    | NOT NULL           |

---

### 📋 Table: orders
| Column         | Type        | Constraints                           |
|----------------|-------------|---------------------------------------|
| id             | BIGINT      | PK, AUTO_INCREMENT                    |
| user_id        | BIGINT      | FK → users(id)                        |
| total_amount   | DOUBLE      | NOT NULL                              |
| order_date     | DATETIME    |                                       |
| order_status   | ENUM        | PLACED, SHIPPED, DELIVERED, CANCELLED |
| payment_status | ENUM        | PENDING, SUCCESS, FAILED              |
| payment_mode   | VARCHAR(50) |                                       |

---

### 📋 Table: order_items
| Column     | Type   | Constraints        |
|------------|--------|--------------------|
| id         | BIGINT | PK, AUTO_INCREMENT |
| order_id   | BIGINT | FK → orders(id)    |
| product_id | BIGINT | FK → products(id)  |
| quantity   | INT    | NOT NULL           |
| price      | DOUBLE | NOT NULL           |

---

## 📸 5. API Screenshots & ER Diagram

### ER Diagram
![ER Diagram](./SCREENSHOT/ER_Diagram_CommerceHub.png)

### API Testing Screenshots

| File | Description |
|------|-------------|
| [User APIs](./SCREENSHOT/USER_APIS.pdf) | Register, Login, Get, Update, Delete |
| [Product APIs](./SCREENSHOT/Product_APIs.pdf) | Add, Get, Pagination, Filter, Update, Delete |
| [Order APIs](./SCREENSHOT/oreder_api.pdf) | Checkout, Order by ID, Get All Orders |
| [Payment APIs](./SCREENSHOT/Payment_api.pdf) | Process Payment, Payment Success |

---

## 📮 6. Postman Collection

Import `CommerceHub API.postman_collection` in Postman to test all APIs.

1. Open Postman → Click **Import**
2. Select `CommerceHub API.postman_collection`
3. Call Register → Login → Copy JWT token
4. Set token in Authorization header as `Bearer <token>`
5. Test all endpoints ✅

---

## 🧪 7. Running Tests

```bash
mvn test
```

Tests cover:
- UserServiceTest — Unit tests with Mockito
- ProductServiceTest — Unit tests with Mockito
- OrderServiceTest — Unit tests with Mockito

---

## 📁 8. Project Structure

```
com.incture.commercehub
 ┣ 📂 controller
 ┃ ┣ UserController.java
 ┃ ┣ ProductController.java
 ┃ ┣ CartController.java
 ┃ ┣ OrderController.java
 ┃ ┗ PaymentController.java
 ┣ 📂 service
 ┃ ┗ 📂 impl
 ┃   ┣ UserServiceImpl.java
 ┃   ┣ ProductServiceImpl.java
 ┃   ┣ CartServiceImpl.java
 ┃   ┣ OrderServiceImpl.java
 ┃   ┗ PaymentServiceImpl.java
 ┣ 📂 repository
 ┣ 📂 entity
 ┣ 📂 dto
 ┃ ┣ 📂 request
 ┃ ┗ 📂 response
 ┣ 📂 exception
 ┣ 📂 config
 ┗ 📂 utils
     ┗ JwtUtil.java
```

---

## 👨‍💻 Author

**Subarna Rani Sahu**
- 📧 subarna.r.sahu@gmail.com
- 🐙 [GitHub](https://github.com/Codexsubu)

> Built as part of **Incture Technologies** Java Training Program.
