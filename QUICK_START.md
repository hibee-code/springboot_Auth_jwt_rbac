# Quick Start Guide - Spring Boot JWT Auth

## 🚀 Quick Setup (5 minutes)

### 1. Start PostgreSQL Database

```bash
# Create database
createdb -U postgres spring_auth
```

### 2. Start Application

```bash
cd /home/ibrahim/springboot_Auth_jwt_rbac
mvn spring-boot:run
```

Wait for: `Started JwtAuthApplication in X.XXX seconds`

### 3. Open Swagger UI

```
http://localhost:8080/swagger-ui.html
```

---

## 🧪 Quick API Test

### Test 1: Register User

**Endpoint**: POST `/api/auth/register`

**Request**:
```json
{
  "email": "test@example.com",
  "password": "password123",
  "fullName": "Test User"
}
```

**Expected Response** (201 Created):
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "email": "test@example.com",
  "fullName": "Test User",
  "role": "USER",
  "expiresIn": 3600000
}
```

**Copy the token!**

---

### Test 2: Get Profile (Protected)

**Endpoint**: GET `/api/users/me`

**Authorization**: Bearer {paste-token-here}

**Expected Response** (200 OK):
```json
{
  "id": 1,
  "email": "test@example.com",
  "fullName": "Test User",
  "role": "USER",
  "createdAt": "2026-01-06T13:21:49"
}
```

---

### Test 3: Try Admin Endpoint (Should Fail)

**Endpoint**: GET `/api/users`

**Authorization**: Bearer {your-user-token}

**Expected Response** (403 Forbidden):
```json
{
  "timestamp": "2026-01-06T13:21:49",
  "status": 403,
  "error": "Forbidden",
  "message": "Access denied",
  "path": "/api/users"
}
```

---

## 🔐 Create Admin User

### Option 1: Using psql

```bash
psql -U postgres -d spring_auth

# Update role
UPDATE users SET role = 'ADMIN' WHERE email = 'test@example.com';

# Verify
SELECT id, email, full_name, role FROM users;

# Exit
\q
```

### Option 2: Register New Admin

```bash
# 1. Register new user via API
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@example.com",
    "password": "admin123",
    "fullName": "Admin User"
  }'

# 2. Update in database
psql -U postgres -d spring_auth -c \
  "UPDATE users SET role = 'ADMIN' WHERE email = 'admin@example.com';"

# 3. Login to get admin token
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@example.com",
    "password": "admin123"
  }'
```

---

## 🎯 Test Admin Endpoints

After logging in as admin, test these endpoints:

### Get All Users
```bash
curl -X GET http://localhost:8080/api/users \
  -H "Authorization: Bearer {admin-token}"
```

### Get User by ID
```bash
curl -X GET http://localhost:8080/api/users/1 \
  -H "Authorization: Bearer {admin-token}"
```

### Delete User (doesn't work on yourself)
```bash
curl -X DELETE http://localhost:8080/api/users/2 \
  -H "Authorization: Bearer {admin-token}"
```

---

## 🐛 Common Issues

### Issue: Database Connection Failed

**Error**: `Connection refused`

**Solution**:
```bash
# Check PostgreSQL is running
sudo systemctl status postgresql

# Start if not running
sudo systemctl start postgresql
```

---

### Issue: Database Does Not Exist

**Error**: `database "auth_db" does not exist`

**Solution**:
```bash
createdb -U postgres spring_auth
```

---

### Issue: Port Already in Use

**Error**: `Port 8080 is already in use`

**Solution 1**: Change port in `application.properties`:
```properties
server.port=8081
```

**Solution 2**: Kill process using port:
```bash
lsof -ti:8080 | xargs kill -9
```

---

### Issue: JWT Token Expired

**Error**: `JWT token has expired`

**Solution**: Login again to get a new token (tokens expire after 1 hour)

---

## 📊 Database Schema

After starting the application, check created tables:

```bash
psql -U postgres -d spring_auth

# List tables
\dt

# Describe users table
\d users

# View all users
SELECT id, email, full_name, role, created_at FROM users;
```

---

## 🔧 Useful Commands

### Maven Commands

```bash
# Clean and compile
mvn clean compile

# Run tests
mvn test

# Package application
mvn package

# Run application
mvn spring-boot:run

# Skip tests
mvn clean install -DskipTests
```

### Application Commands

```bash
# Run JAR directly
java -jar target/jwt-auth-rbac-0.0.1-SNAPSHOT.jar

# Run with different profile
java -jar target/jwt-auth-rbac-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev

# Run on different port
java -jar target/jwt-auth-rbac-0.0.1-SNAPSHOT.jar --server.port=8081
```

---

## 📱 Using Swagger UI

1. Navigate to: `http://localhost:8080/swagger-ui.html`
2. Expand `Authentication` section
3. Try out `/api/auth/register` endpoint
4. Copy the JWT token from response
5. Click **"Authorize"** button (top right)
6. Enter: `Bearer {your-token}`
7. Click **"Authorize"**
8. Now you can test protected endpoints!

---

## 🎉 Success Checklist

- [ ] PostgreSQL database created
- [ ] Application starts without errors
- [ ] Swagger UI accessible
- [ ] User registration works
- [ ] Login returns JWT token
- [ ] Protected endpoints require token
- [ ] Admin user created
- [ ] Role-based access control works

---

## 📚 Additional Resources

- **Full Documentation**: [README.md](file:///home/ibrahim/springboot_Auth_jwt_rbac/README.md)
- **Implementation Details**: [walkthrough.md](file:///home/ibrahim/.gemini/antigravity/brain/86190290-0ac1-4bea-a7d6-205f4a444e37/walkthrough.md)
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI Spec**: http://localhost:8080/v3/api-docs

---

**Happy Testing! 🚀**
