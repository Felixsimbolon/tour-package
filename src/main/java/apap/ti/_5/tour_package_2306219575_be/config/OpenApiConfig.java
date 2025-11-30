package apap.ti._5.tour_package_2306219575_be.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.examples.Example;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Tour Package API Documentation")
                        .version("1.0.0")
                        .description("REST API documentation for Tour Package Management System - Backend Service 2")
                        .contact(new Contact()
                                .name("APAP TI 2025")
                                .email("apap@cs.ui.ac.id")
                                .url("https://cs.ui.ac.id"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server()
                                .url("http://2306219575-be.hafizmuh.site")
                                .description("Production Server"),
                        new Server()
                                .url("http://localhost:8081")
                                .description("Local Development Server")))
                .addSecurityItem(new SecurityRequirement()
                        .addList("JWT Cookie Authentication")
                        .addList("Bearer Authentication"))
                .components(new Components()
                        .addSecuritySchemes("JWT Cookie Authentication", new SecurityScheme()
                                .type(SecurityScheme.Type.APIKEY)
                                .in(SecurityScheme.In.COOKIE)
                                .name("JWT_TOKEN")
                                .description("JWT token stored in HTTP-only cookie"))
                        .addSecuritySchemes("Bearer Authentication", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("JWT token in Authorization header (Bearer <token>)")));
    }

    @Bean
    public OpenApiCustomizer responseExamplesCustomizer() {
        return openApi -> {
            if (openApi.getPaths() == null) {
                return;
            }
            openApi.getPaths().values().forEach(pathItem -> {
                pathItem.readOperations().forEach(operation -> {
                    if (operation.getResponses() != null) {
                        operation.getResponses().forEach((code, response) -> {
                            updateResponseExample(code, response);
                        });
                    }
                });
            });
        };
    }

    private void updateResponseExample(String code, ApiResponse response) {
        String exampleJson = getExampleForStatusCode(code, response.getDescription());
        
        if (exampleJson != null) {
            MediaType mediaType = new MediaType();
            Example example = new Example();
            example.setValue(exampleJson);
            mediaType.addExamples("default", example);
            
            Content content = new Content();
            content.addMediaType("application/json", mediaType);
            response.setContent(content);
        }
    }

    private String getExampleForStatusCode(String code, String description) {
        String message = description != null ? description : "Error";
        
        switch (code) {
            case "200":
                return "{\"status\":200,\"message\":\"" + message + "\",\"timestamp\":\"2025-11-30T12:00:00.000+07:00\",\"data\":{}}";
            case "201":
                return "{\"status\":201,\"message\":\"" + message + "\",\"timestamp\":\"2025-11-30T12:00:00.000+07:00\",\"data\":{}}";
            case "400":
                return "{\"status\":400,\"message\":\"" + message + "\",\"timestamp\":\"2025-11-30T12:00:00.000+07:00\",\"data\":null}";
            case "401":
                return "{\"status\":401,\"message\":\"Unauthorized - Please login first\",\"timestamp\":\"2025-11-30T12:00:00.000+07:00\",\"data\":null}";
            case "403":
                return "{\"status\":403,\"message\":\"You are not authorized to access this resource.\",\"timestamp\":\"2025-11-30T12:00:00.000+07:00\",\"data\":null}";
            case "404":
                return "{\"status\":404,\"message\":\"" + message + "\",\"timestamp\":\"2025-11-30T12:00:00.000+07:00\",\"data\":null}";
            case "500":
                return "{\"status\":500,\"message\":\"An unexpected error occurred\",\"timestamp\":\"2025-11-30T12:00:00.000+07:00\",\"data\":null}";
            default:
                return null;
        }
    }
}
