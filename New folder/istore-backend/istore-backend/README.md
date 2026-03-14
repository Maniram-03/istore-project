# iStore Backend Setup Guide

## Prerequisites (Install பண்ண வேண்டியவை)
1. Java 17+ → https://adoptium.net/
2. Maven → https://maven.apache.org/download.cgi
3. MySQL 8.0+ → https://dev.mysql.com/downloads/mysql/
4. IntelliJ IDEA (Recommended) → https://www.jetbrains.com/idea/

---

## Step 1: MySQL Setup

MySQL Workbench-ல திற, இந்த commands run பண்ணு:

```sql
CREATE DATABASE istore_db;
```

Spring Boot automatically tables create பண்ணும் (ddl-auto=update).

---

## Step 2: application.properties Update பண்ணு

`src/main/resources/application.properties` திற:

```properties
spring.datasource.password=உன்_mysql_password
spring.mail.username=உன்_gmail@gmail.com
spring.mail.password=உன்_gmail_app_password
```

## Gmail App Password எடுக்க:
1. Gmail → Settings → Security → 2-Step Verification ON பண்ணு
2. Settings → Security → App Passwords
3. "Mail" + "Windows Computer" select பண்ணு
4. Generate பண்ணி password copy பண்ணு
5. application.properties-ல paste பண்ணு

---

## Step 3: Build & Run

```bash
cd istore-backend
mvn clean install
mvn spring-boot:run
```

OR IntelliJ-ல:
- File → Open → istore-backend folder
- IstoreApplication.java → Right click → Run

Backend starts at: http://localhost:8080

---

## Step 4: Frontend Integration

உன் HTML file-ல existing `<script>` tag-ஐ replace பண்ணு:

1. `frontend-api-integration.js` file-ல உள்ள code-ஐ copy பண்ணு
2. உன் HTML-ல `<script>` section-ல paste பண்ணு
3. Existing handleLoginClick, handleSignupClick, handleOrder, 
   showOrderHistory, checkLoginStatus, logout functions-ஐ
   புதுசான functions-ஆல் replace பண்ணு

---

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /api/auth/signup | New account create |
| POST | /api/auth/login | Login |
| GET  | /api/auth/profile | Profile info |
| GET  | /api/auth/verify | Token verify |
| POST | /api/orders/place | Place order |
| GET  | /api/orders/history | Order history |

---

## Test API (curl or Postman)

```bash
# Signup test
curl -X POST http://localhost:8080/api/auth/signup \
  -H "Content-Type: application/json" \
  -d '{"name":"Test User","email":"test@gmail.com","phone":"9876543210","password":"test123"}'

# Login test
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"test@gmail.com","password":"test123"}'
```

---

## Project Structure

```
istore-backend/
├── pom.xml                          ← Dependencies
├── database-setup.sql               ← MySQL script
├── frontend-api-integration.js      ← Frontend JS
└── src/main/java/com/istore/
    ├── IstoreApplication.java        ← Main class
    ├── config/
    │   ├── JwtUtil.java             ← JWT Token
    │   └── SecurityConfig.java      ← CORS + Security
    ├── controller/
    │   ├── AuthController.java      ← Auth endpoints
    │   └── OrderController.java     ← Order endpoints
    ├── model/
    │   ├── User.java                ← Users table
    │   └── Order.java               ← Orders table
    ├── repository/
    │   ├── UserRepository.java      ← DB queries (users)
    │   └── OrderRepository.java     ← DB queries (orders)
    └── service/
        ├── AuthService.java         ← Login/Signup logic
        └── OrderService.java        ← Order + Email logic
```
