package com.example.demo.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Auth Application API",
                description = "Generic authentication application that can be used with any application. " +
                        "Supports local authentication with JWT tokens and OAuth2 integration with Google and GitHub.",
                contact = @Contact(
                        name = "Sachin Kumar",
                        url = "https://www.sachin.com",
                        email = "iamsachin@gmail.com"
                ),
                version = "1.0.0",
                license = @License(
                        name = "Apache 2.0",
                        url = "https://www.apache.org/licenses/LICENSE-2.0"
                )
        ),
        servers = {
                @Server(
                        description = "Local Development Server",
                        url = "http://localhost:9090"
                ),
                @Server(
                        description = "Production Server",
                        url = "https://api.example.com"
                )
        },
        security = {
                @SecurityRequirement(name = "bearerAuth")
        }
)
@SecurityScheme(
        name = "bearerAuth",
        description = "JWT authentication token. Use the access token received from login/register endpoints.",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT"
)
public class APIDocConfig {
    // This class configures OpenAPI/Swagger documentation for the API
    // Access the documentation at: http://localhost:8080/swagger-ui.html
}