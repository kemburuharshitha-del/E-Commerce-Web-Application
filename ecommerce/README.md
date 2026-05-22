# 🛒 E-Commerce Application — Spring Boot

A full-stack online store with product management, cart, checkout, and role-based access control.

---

## 🏗️ Tech Stack

| Layer | Technology |
|-------|-----------|
| Backend Framework | Spring Boot 3.2 |
| Language | Java 17 |
| Security | Spring Security + JWT |
| ORM | Spring Data JPA (Hibernate) |
| Database | MySQL 8.x |
| Build Tool | Maven |
| IDE | IntelliJ IDEA / Eclipse |

---

## 📁 Project Structure

```
ecommerce-app/
├── pom.xml
└── src/main/java/com/ecommerce/
    ├── EcommerceApplication.java      ← Spring Boot entry point
    ├── model/
    │   ├── User.java                  ← User entity (ADMIN / USER roles)
    │   ├── Product.java               ← Product catalog entity
    │   ├── Cart.java + CartItem.java  ← Shopping cart
    │   └── Order.java + OrderItem.java← Order & line items
    ├── repository/
    │   ├── UserRepository.java
    │   ├── ProductRepository.java     ← Custom search queries
    │   ├── CartRepository.java
    │   └── OrderRepository.java       ← Revenue & stats queries
    ├── service/
    │   ├── ProductService.java        ← CRUD + stock management
    │   ├── CartService.java           ← Add/remove/update items
    │   └── OrderService.java          ← Checkout + status tracking
    ├── controller/
    │   ├── AuthController.java        ← /api/auth/login, /register
    │   ├── ProductController.java     ← /api/products
    │   ├── CartController.java        ← /api/cart
    │   └── OrderController.java       ← /api/orders
    ├── security/
    │   ├── JwtUtils.java              ← Token generation & validation
    │   ├── AuthTokenFilter.java       ← JWT filter (per request)
    │   └── UserDetailsServiceImpl.java
    ├── config/
    │   ├── SecurityConfig.java        ← Route permissions, CORS
    │   ├── GlobalExceptionHandler.java
    │   └── DataSeeder.java            ← Seeds admin user + products
    └── dto/
        ├── LoginRequest.java
        ├── RegisterRequest.java
        ├── CartRequest.java
        └── CheckoutRequest.java
```

---

## ⚙️ Setup Instructions

### Prerequisites
- Java 17+ (Download: https://adoptium.net/)
- Maven 3.8+ (`mvn -version`)
- MySQL 8.0+ running locally
- IDE: IntelliJ IDEA or Eclipse

### Step 1 — Create the MySQL Database
```sql
CREATE DATABASE ecommerce_db;
```
The schema is auto-created by Hibernate on first run (`ddl-auto=update`).

### Step 2 — Configure Database Credentials
Edit `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/ecommerce_db
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD
```

### Step 3 — Build & Run
```bash
# Option A: Maven CLI
mvn spring-boot:run

# Option B: Compile JAR and run
mvn clean package
java -jar target/ecommerce-app-1.0.0.jar
```

### Step 4 — Eclipse Import (if using Eclipse)
1. File → Import → Existing Maven Projects
2. Browse to the project root folder
3. Click Finish — Eclipse auto-imports dependencies
4. Right-click `EcommerceApplication.java` → Run As → Spring Boot App

### Step 5 — First Login
After startup, the DataSeeder creates:
```
Admin:  username=admin   password=admin123
User:   username=user1   password=user123
```

---

## 🔌 REST API Reference

### Authentication
```
POST  /api/auth/register     Register new user
POST  /api/auth/login        Login → returns JWT token
```

### Products (Public)
```
GET   /api/products                     List all (paginated)
GET   /api/products/{id}                Get by ID
GET   /api/products/search?keyword=     Search by name/desc
GET   /api/products/category/{cat}      Filter by category
```

### Products (Admin Only — requires JWT with ADMIN role)
```
POST  /api/products          Create product
PUT   /api/products/{id}     Update product
DELETE /api/products/{id}    Soft-delete product
```

### Cart (Authenticated Users)
```
GET    /api/cart              View cart
POST   /api/cart/add          Add item { productId, quantity }
PUT    /api/cart/update/{id}  Update quantity
DELETE /api/cart/remove/{id}  Remove item
DELETE /api/cart/clear        Empty cart
```

### Orders (Authenticated Users)
```
POST  /api/orders/checkout        Place order from cart
GET   /api/orders/my-orders       My order history
GET   /api/orders/{id}            Order detail
```

### Orders (Admin Only)
```
GET   /api/orders/admin/all                Get all orders (paginated)
PUT   /api/orders/admin/{id}/status        Update order status
```

### Order Status Flow
```
PENDING → CONFIRMED → PROCESSING → SHIPPED → DELIVERED
       ↘ CANCELLED (from any state)
```

---

## 🔐 Authentication Flow

1. Client calls `POST /api/auth/login` with username + password
2. Server returns a JWT token (valid 24 hours)
3. Client sends token in every request header:
   ```
   Authorization: Bearer <token>
   ```
4. `AuthTokenFilter` validates the JWT and loads user into Security Context
5. `@PreAuthorize("hasRole('ADMIN')")` protects admin endpoints

---

## 📦 Sample API Requests (cURL)

```bash
# Register
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"john","email":"john@test.com","password":"pass123","fullName":"John Doe"}'

# Login (save the token)
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"john","password":"pass123"}' | python3 -c "import sys,json; print(json.load(sys.stdin)['token'])")

# Browse products
curl http://localhost:8080/api/products

# Add to cart
curl -X POST http://localhost:8080/api/cart/add \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"productId":1,"quantity":2}'

# Checkout
curl -X POST http://localhost:8080/api/orders/checkout \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"shippingAddress":"123 Main St, Hyderabad","paymentMethod":"COD"}'
```

---

## 🧪 Testing with Postman / Swagger

To add Swagger UI, add this dependency to `pom.xml`:
```xml
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>2.3.0</version>
</dependency>
```
Then open: http://localhost:8080/swagger-ui.html

---

## 🗄️ Database Schema (auto-generated by JPA)

```
users          → id, username, email, password, role, full_name, ...
products       → id, name, description, price, stock, category, active, ...
carts          → id, user_id
cart_items     → id, cart_id, product_id, quantity
orders         → id, user_id, status, total_amount, shipping_address, ...
order_items    → id, order_id, product_id, quantity, unit_price
```

---

## 🚀 Next Steps & Enhancements

- [ ] Add PostgreSQL support (change driver + dialect in `application.properties`)
- [ ] Integrate Razorpay / PayPal for real payments
- [ ] Add product image upload (Multer / AWS S3)
- [ ] Build React frontend (Vite + Axios + React Query)
- [ ] Add Redis cache for product catalog
- [ ] Deploy to AWS EC2 + RDS or Railway.app
- [ ] Write unit tests with JUnit 5 + Mockito
- [ ] Add email notifications for order confirmation

---

## 💡 Using PostgreSQL Instead of MySQL

1. Replace MySQL dependency in `pom.xml`:
```xml
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <scope>runtime</scope>
</dependency>
```
2. Update `application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/ecommerce_db
spring.datasource.driver-class-name=org.postgresql.Driver
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
```
