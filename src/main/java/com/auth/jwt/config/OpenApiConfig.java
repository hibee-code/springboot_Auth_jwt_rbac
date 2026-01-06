package com.auth.jwt.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI/Swagger configuration
 * Configures API documentation with JWT authentication support
 */
@Configuration
@OpenAPIDefinition(info = @Info(title = "JWT Authentication & RBAC API", version = "1.0.0", description = """
        Production-ready RESTful API for user authentication and authorization using JWT tokens and role-based access control.

        ## Features
        - User registration and login
        - JWT-based authentication
        - Role-based authorization (USER, ADMIN)
        - Secure password hashing with BCrypt
        - Protected endpoints with method-level security

        ## Authentication
        1. Register a new user or login with existing credentials
        2. Copy the JWT token from the response
        3. Click the "Authorize" button and enter: Bearer {token}
        4. Access protected endpoints
        """, contact = @Contact(name = "API Support", email = "support@example.com"), license = @License(name = "MIT License", url = "https://opensource.org/licenses/MIT")), servers = {
        @Server(url = "http://localhost:8080", description = "Local Development Server")
})
@SecurityScheme(name = "Bearer Authentication", type = SecuritySchemeType.HTTP, bearerFormat = "JWT", scheme = "bearer", description = "Enter JWT token obtained from login/register endpoint")
public class OpenApiConfig {
}
