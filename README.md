# RentVideo - Online Video Rental System API

A RESTful API service built with **Spring Boot 3** for managing an online video rental system, featuring JWT authentication, role-based authorization, and MySQL persistence.

---

## 🗂 Project Structure

```
src/
├── main/
│   ├── java/com/rentvideo/
│   │   ├── RentVideoApplication.java          # Entry point
│   │   ├── config/
│   │   │   ├── ApplicationConfig.java          # Beans: UserDetailsService, PasswordEncoder
│   │   │   └── SecurityConfig.java             # Security filter chain
│   │   ├── controller/
│   │   │   ├── AuthController.java             # /api/auth/** (public)
│   │   │   ├── VideoController.java            # /api/videos/**
│   │   │   ├── RentalController.java           # /api/rentals/**, /api/books/**
│   │   │   └── UserController.java             # /api/users/**
│   │   ├── dto/
│   │   │   ├── request/                        # Input DTOs
│   │   │   └── response/                       # Output DTOs
│   │   ├── entity/                             # JPA entities
│   │   ├── exception/                          # Custom exceptions + GlobalExceptionHandler
│   │   ├── repository/                         # Spring Data JPA repositories
│   │   ├── security/                           # JWT filter, service, entry point
│   │   └── service/                            # Business logic
│   └── resources/
│       └── application.properties
└── test/
    ├── java/com/rentvideo/
    │   ├── service/                            # Unit tests
    │   └── controller/                         # Integration tests
    └── resources/
        └── application.properties              # H2 test config
```

---

## 🚀 Getting Started

### Prerequisites
- **Java 17+**
- **Maven 3.8+**
- **MySQL 8+**

### 1. Database Setup

Create a MySQL database (auto-created if `createDatabaseIfNotExist=true`):
```sql
CREATE DATABASE rent_video_db;
```

### 2. Configure Application

Edit `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/rent_video_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=<your_password>
```

### 3. Run the Application
```bash
mvn spring-boot:run
```

The API will start at `http://localhost:8080`

### 4. Run Tests
```bash
mvn test
```
Tests use an **H2 in-memory database** automatically (no MySQL needed for tests).

---

## 🔐 Authentication

This service uses **JWT Bearer Token** authentication.

1. **Register** → `POST /api/auth/register`
2. **Login** → `POST /api/auth/login`
3. Use the returned `token` in the `Authorization` header: `Bearer <token>`

---

## 📋 API Endpoints

### Auth (Public)

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/auth/register` | Register a new user |
| `POST` | `/api/auth/login` | Login and receive JWT token |

### Videos (Authenticated)

| Method | Endpoint | Role | Description |
|--------|----------|------|-------------|
| `GET` | `/api/videos` | Any | Get all videos |
| `GET` | `/api/videos/available` | Any | Get available videos |
| `GET` | `/api/videos/{id}` | Any | Get video by ID |
| `GET` | `/api/videos/genre/{genre}` | Any | Filter by genre |
| `GET` | `/api/videos/search?title={title}` | Any | Search by title |
| `POST` | `/api/videos` | **ADMIN** | Create a video |
| `PUT` | `/api/videos/{id}` | **ADMIN** | Update a video |
| `DELETE` | `/api/videos/{id}` | **ADMIN** | Delete a video |
| `POST` | `/api/videos/{videoId}/rent` | Any | Rent a video |
| `POST` | `/api/videos/{videoId}/return` | Any | Return a video |

### Rentals (Authenticated)

| Method | Endpoint | Role | Description |
|--------|----------|------|-------------|
| `POST` | `/api/books/{videoId}/return` | Any | Return a video (spec alias) |
| `GET` | `/api/rentals/my` | Any | View my rental history |
| `GET` | `/api/rentals/my/active` | Any | View my active rentals |
| `GET` | `/api/rentals` | **ADMIN** | View all system rentals |

### Users (Authenticated)

| Method | Endpoint | Role | Description |
|--------|----------|------|-------------|
| `GET` | `/api/users/me` | Any | Get my profile |
| `GET` | `/api/users` | **ADMIN** | List all users |
| `GET` | `/api/users/{id}` | **ADMIN** | Get user by ID |

---

## 📦 Request/Response Examples

### Register
```json
POST /api/auth/register
{
  "email": "john@example.com",
  "password": "password123",
  "firstName": "John",
  "lastName": "Doe",
  "role": "CUSTOMER"
}
```

### Login
```json
POST /api/auth/login
{
  "email": "john@example.com",
  "password": "password123"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "type": "Bearer",
  "userId": 1,
  "email": "john@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "role": "CUSTOMER"
}
```

### Create Video (ADMIN)
```json
POST /api/videos
Authorization: Bearer <token>

{
  "title": "The Matrix",
  "director": "Wachowski Sisters",
  "genre": "SCIENCE_FICTION",
  "available": true
}
```

### Rent a Video
```json
POST /api/videos/1/rent
Authorization: Bearer <token>
```

---

## 🔒 Business Rules

- **Role defaults to `CUSTOMER`** if not provided at registration.
- **Password hashed** using BCrypt.
- **Max 2 active rentals** per user — returns `400 Bad Request` if exceeded.
- Only **ADMIN** can create, update, delete videos.
- Any authenticated user (**CUSTOMER** or **ADMIN**) can browse and rent videos.
- A user **cannot rent** a video already rented by them.
- A user **cannot return** a video they haven't rented.

## 📋 Genre Options

```
ACTION, COMEDY, DRAMA, HORROR, THRILLER, ROMANCE,
SCIENCE_FICTION, DOCUMENTARY, ANIMATION, ADVENTURE,
FANTASY, MYSTERY, OTHER
```

## ⚠️ HTTP Status Codes

| Status | Meaning |
|--------|---------|
| `200` | OK |
| `201` | Created |
| `204` | No Content (delete) |
| `400` | Bad Request (validation / rental limit) |
| `401` | Unauthorized (missing/invalid token) |
| `403` | Forbidden (insufficient role) |
| `404` | Not Found |
| `409` | Conflict (duplicate email) |
| `500` | Internal Server Error |

---

## 🧪 Testing

```bash
# Run all tests (uses H2 in-memory DB)
mvn test

# Run only unit tests
mvn test -pl . -Dtest="*ServiceTest"

# Run only integration tests
mvn test -pl . -Dtest="*IntegrationTest"
```

Tests included:
- `AuthServiceTest` - Unit tests for registration & login
- `VideoServiceTest` - Unit tests for video CRUD
- `RentalServiceTest` - Unit tests for rental business logic
- `AuthControllerIntegrationTest` - REST integration tests for auth
- `VideoControllerIntegrationTest` - REST integration tests for videos & rentals

---

## 🗄️ Database Schema

```
users
  - id (PK, auto-increment)
  - email (unique, not null)
  - password (BCrypt hashed, not null)
  - first_name (not null)
  - last_name (not null)
  - role (ENUM: CUSTOMER, ADMIN, not null)

videos
  - id (PK, auto-increment)
  - title (not null)
  - director (not null)
  - genre (ENUM, not null)
  - available (boolean, not null)

rentals
  - id (PK, auto-increment)
  - user_id (FK → users.id, not null)
  - video_id (FK → videos.id, not null)
  - rented_at (datetime, not null)
  - returned_at (datetime, nullable)
  - active (boolean, not null)
```
