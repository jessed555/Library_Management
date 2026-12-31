package org.example.library_management.Config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/** Settings for the Swagger page at /swagger-ui.html, including the Authorize button for the JWT. */
@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Library Management API",
                version = "1.0",
                description = """
                        Manage books, users and loans.

                        **How to log in:** call `POST /auth/register` or `POST /auth/login`, copy the `token` \
                        from the response, click **Authorize** and paste it in.

                        Every endpoint except register and login needs a token, and returns 401 without one."""),
        security = @SecurityRequirement(name = "bearerAuth"))
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class OpenApiConfig {
}
