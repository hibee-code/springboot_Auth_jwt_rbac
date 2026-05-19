# Spring Boot JWT Authentication & RBAC System

A production-ready RESTful API for user authentication and authorization using **JWT tokens** and **role-based access control (RBAC)** built with Spring Boot 3, Spring Security 6, and PostgreSQL.

## 🚀 Features

- ✅ **User Registration & Login** - Secure user account creation and authentication
- ✅ **JWT Token Authentication** - Stateless authentication using JSON Web Tokens
- ✅ **Role-Based Access Control** - USER and ADMIN roles with method-level security
- ✅ **Password Hashing** - BCrypt password encryption
- ✅ **Token Validation** - Automatic JWT validation on protected endpoints
- ✅ **Error Handling** - Standardized error responses
- ✅ **API Documentation** - Interactive Swagger UI documentation
- ✅ **PostgreSQL Database** - Persistent data storage with JPA/Hibernate

## 🛠️ Technology Stack

- **Java 17**
- **Spring Boot 3.2.1**
- **Spring Security 6**
- **Spring Data JPA**
- **PostgreSQL** - Database
- **JSON Web Tokens (JWT)** - Authentication
- **Lombok** - Boilerplate reduction
- **SpringDoc OpenAPI 3** - API documentation
- **Maven** - Build tool

## 📋 Prerequisites

- Java 17 or higher
- PostgreSQL 12 or higher
- Maven 3.6+
- Git

## ⚙️ Installation & Setup

### 1. Clone the repository

```bash
git clone <repository-url>
cd springboot_Auth_jwt_rbac
```

### 2. Configure PostgreSQL Database

Create a PostgreSQL database:

```bash
# Using psql
psql -U postgres
CREATE DATABASE spring_auth;
\q
```

Or using the command line:

```bash
createdb -U postgres spring_auth
```

### 3. Update Database Configuration (Optional)

Edit `src/main/resources/application.properties` if you need to change database credentials:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/spring_auth
spring.datasource.username=postgres
spring.datasource.password=root
```

### 4. Build the Project

```bash
mvn clean install
```

### 5. Run the Application

```bash
mvn spring-boot:run
```

Or run the JAR file:

```bash
java -jar target/jwt-auth-rbac-0.0.1-SNAPSHOT.jar
```

The application will start on **http://localhost:8080**

## 📚 API Documentation

### Swagger UI

Access the interactive API documentation at:

```
http://localhost:8080/swagger-ui.html
```

### OpenAPI Specification

Get the OpenAPI JSON specification at:

```
http://localhost:8080/v3/api-docs
```

## 🔐 API Endpoints

### Authentication Endpoints (Public)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Register a new user |
| POST | `/api/auth/login` | Login user and get JWT token |

### User Endpoints (Protected)

| Method | Endpoint | Description | Required Role |
|--------|----------|-------------|---------------|
| GET | `/api/users/me` | Get current user profile | USER, ADMIN |
| GET | `/api/users` | Get all users | ADMIN |
| GET | `/api/users/{id}` | Get user by ID | ADMIN |
| DELETE | `/api/users/{id}` | Delete user | ADMIN |

## 🧪 Testing the API

### 1. Register a New User

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@example.com",
    "password": "password123",
    "fullName": "John Doe"
  }'
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "email": "user@example.com",
  "fullName": "John Doe",
  "role": "USER",
  "expiresIn": 3600000
}
```

### 2. Login

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@example.com",mvn spring-boot:run
    "password": "password123"
  }'
```

### 3. Access Protected Endpoint

```bash
curl -X GET http://localhost:8080/api/users/me \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### 4. Test Without Token (Should Return 401)

```bash
curl -X GET http://localhost:8080/api/users/me
```

## 🗂️ Project Structure

```
springboot_Auth_jwt_rbac/
├── src/
│   ├── main/
│   │   ├── java/com/auth/jwt/
│   │   │   ├── config/              # Configuration classes
│   │   │   │   ├── ApplicationConfig.java
│   │   │   │   ├── OpenApiConfig.java
│   │   │   │   └── SecurityConfig.java
│   │   │   ├── controller/          # REST controllers
│   │   │   │   ├── AuthenticationController.java
│   │   │   │   └── UserController.java
│   │   │   ├── dto/                 # Data Transfer Objects
│   │   │   │   ├── AuthResponse.java
│   │   │   │   ├── ErrorResponse.java
│   │   │   │   ├── LoginRequest.java
│   │   │   │   ├── RegisterRequest.java
│   │   │   │   └── UserResponse.java
│   │   │   ├── entity/              # JPA entities
│   │   │   │   ├── Role.java
│   │   │   │   └── User.java
│   │   │   ├── exception/           # Custom exceptions
│   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   ├── InvalidCredentialsException.java
│   │   │   │   ├── ResourceNotFoundException.java
│   │   │   │   ├── UnauthorizedAccessException.java
│   │   │   │   └── UserAlreadyExistsException.java
│   │   │   ├── filter/              # Security filters
│   │   │   │   └── JwtAuthenticationFilter.java
│   │   │   ├── repository/          # Data repositories
│   │   │   │   └── UserRepository.java
│   │   │   ├── security/            # Security utilities
│   │   │   │   ├── CustomUserDetailsService.java
│   │   │   │   └── JwtUtil.java
│   │   │   ├── service/             # Business logic
│   │   │   │   ├── AuthenticationService.java
│   │   │   │   └── UserService.java
│   │   │   └── JwtAuthApplication.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/                        # Test files
├── pom.xml
└── README.md
```

## 🔒 Security Best Practices

### Implemented Security Features

1. **Password Hashing** - All passwords are hashed using BCrypt before storage
2. **JWT Token Security** - Tokens are signed with a secret key and validated on each request
3. **Token Expiration** - Tokens expire after 1 hour (configurable)
4. **Stateless Authentication** - No server-side session storage
5. **Role-Based Authorization** - Method-level security with `@PreAuthorize`
6. **Input Validation** - Request validation using Bean Validation
7. **Error Security** - Sensitive information is not leaked in error messages

### Production Recommendations

⚠️ **Important**: Before deploying to production:

1. **Change JWT Secret** - Store in environment variables or secrets manager
2. **Use HTTPS** - Enable SSL/TLS for all communications
3. **Database Security** - Use strong database passwords and restrict access
4. **Environment Variables** - Externalize all sensitive configuration
5. **CORS Configuration** - Configure CORS policies for your frontend domain
6. **Rate Limiting** - Implement rate limiting to prevent brute force attacks
7. **Logging & Monitoring** - Add comprehensive logging and monitoring

## 🎯 How Authentication Works

1. **Registration/Login** → User provides credentials
2. **Password Verification** → Password is verified using BCrypt
3. **JWT Generation** → Server generates JWT token with user info
4. **Token Response** → Token is sent to client
5. **Client Storage** → Client stores token (localStorage/sessionStorage)
6. **Protected Requests** → Client sends token in Authorization header
7. **Token Validation** → Server validates token on each request
8. **Access Granted** → User accesses protected resources

## 📝 Configuration

### JWT Configuration

Edit `src/main/resources/application.properties`:

```properties
# JWT secret key (Base64 encoded) - CHANGE IN PRODUCTION!
jwt.secret=404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970

# JWT expiration time in milliseconds (1 hour = 3600000 ms)
jwt.expiration=3600000
```

### Database Configuration

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/todo_db
spring.datasource.username=postgres
spring.datasource.password=root
```

## 🧑‍💼 Creating an Admin User

The system assigns the USER role by default. To create an admin user:

1. Register a new user via API
2. Manually update the role in the database:

```sql
UPDATE users SET role = 'ADMIN' WHERE email = 'admin@example.com';
```

Or use a database client to manually set the role to `ADMIN`.

## 📊 Database Schema

### Users Table

| Column | Type | Constraints |
|--------|------|-------------|
| id | BIGSERIAL | PRIMARY KEY |
| email | VARCHAR(100) | UNIQUE, NOT NULL |
| password | VARCHAR(255) | NOT NULL |
| full_name | VARCHAR(100) | NOT NULL |
| role | VARCHAR(20) | NOT NULL |
| created_at | TIMESTAMP | NOT NULL |
| updated_at | TIMESTAMP | NOT NULL |

## 🐛 Troubleshooting

### Database Connection Issues

```
Error: Connection refused
```

**Solution**: Ensure PostgreSQL is running and credentials are correct.

### JWT Token Expired

```
Error: JWT token has expired
```

**Solution**: Login again to get a new token.

### Access Denied (403)

```
Error: Access denied
```

**Solution**: Ensure you have the required role (ADMIN) for the endpoint.

## 📄 License

This project is licensed under the MIT License.

## 👨‍💻 Author

Spring Boot JWT Auth Team

## 🤝 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

---

**Happy Coding! 🚀**
