package com.sandhya.expensesplitter.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

// This adds "Authorize" button to Swagger UI so you can test protected endpoints
@Configuration
@OpenAPIDefinition(
    info = @Info(
        title = "Expense Splitter API",
        version = "1.0",
        description = "Group expense splitting with debt simplification algorithm",
        contact = @Contact(name = "Sandhya Sharma", email = "sandhya24102001@gmail.com")
    ),
    servers = @Server(url = "http://localhost:8080"),
    security = @SecurityRequirement(name = "bearerAuth")
)
@SecurityScheme(
    name = "bearerAuth",
    description = "JWT auth - paste token from /api/auth/login response",
    scheme = "bearer",
    type = SecuritySchemeType.HTTP,
    bearerFormat = "JWT",
    in = SecuritySchemeIn.HEADER
)
public class OpenApiConfig {}
