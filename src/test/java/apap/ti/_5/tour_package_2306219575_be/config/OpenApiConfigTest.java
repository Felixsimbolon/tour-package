package apap.ti._5.tour_package_2306219575_be.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("OpenApiConfig Tests")
class OpenApiConfigTest {

    private OpenApiConfig openApiConfig;

    @BeforeEach
    void setUp() {
        openApiConfig = new OpenApiConfig();
    }

    @Nested
    @DisplayName("customOpenAPI Bean Tests")
    class CustomOpenAPITests {

        @Test
        @DisplayName("Should create OpenAPI bean")
        void customOpenAPI_ShouldReturnOpenAPI() {
            OpenAPI openAPI = openApiConfig.customOpenAPI();

            assertNotNull(openAPI);
            assertTrue(openAPI instanceof OpenAPI);
        }

        @Test
        @DisplayName("Should have correct API info")
        void customOpenAPI_ShouldHaveCorrectInfo() {
            OpenAPI openAPI = openApiConfig.customOpenAPI();
            Info info = openAPI.getInfo();

            assertNotNull(info);
            assertEquals("Tour Package API Documentation", info.getTitle());
            assertEquals("1.0.0", info.getVersion());
            assertTrue(info.getDescription().contains("REST API documentation"));
            assertTrue(info.getDescription().contains("Tour Package Management System"));
        }

        @Test
        @DisplayName("Should have correct contact info")
        void customOpenAPI_ShouldHaveCorrectContact() {
            OpenAPI openAPI = openApiConfig.customOpenAPI();
            Contact contact = openAPI.getInfo().getContact();

            assertNotNull(contact);
            assertEquals("APAP TI 2025", contact.getName());
            assertEquals("apap@cs.ui.ac.id", contact.getEmail());
            assertEquals("https://cs.ui.ac.id", contact.getUrl());
        }

        @Test
        @DisplayName("Should have MIT license")
        void customOpenAPI_ShouldHaveMITLicense() {
            OpenAPI openAPI = openApiConfig.customOpenAPI();
            License license = openAPI.getInfo().getLicense();

            assertNotNull(license);
            assertEquals("MIT License", license.getName());
            assertEquals("https://opensource.org/licenses/MIT", license.getUrl());
        }

        @Test
        @DisplayName("Should have two servers configured")
        void customOpenAPI_ShouldHaveTwoServers() {
            OpenAPI openAPI = openApiConfig.customOpenAPI();
            List<Server> servers = openAPI.getServers();

            assertNotNull(servers);
            assertEquals(2, servers.size());
        }

        @Test
        @DisplayName("Should have production server")
        void customOpenAPI_ShouldHaveProductionServer() {
            OpenAPI openAPI = openApiConfig.customOpenAPI();
            List<Server> servers = openAPI.getServers();

            Server productionServer = servers.stream()
                    .filter(s -> s.getDescription().contains("Production"))
                    .findFirst()
                    .orElse(null);

            assertNotNull(productionServer);
            assertEquals("https://2306219575-be.hafizmuh.site", productionServer.getUrl());
            assertEquals("Production Server", productionServer.getDescription());
        }

        @Test
        @DisplayName("Should have local development server")
        void customOpenAPI_ShouldHaveLocalServer() {
            OpenAPI openAPI = openApiConfig.customOpenAPI();
            List<Server> servers = openAPI.getServers();

            Server localServer = servers.stream()
                    .filter(s -> s.getDescription().contains("Local"))
                    .findFirst()
                    .orElse(null);

            assertNotNull(localServer);
            assertEquals("http://localhost:8081", localServer.getUrl());
            assertEquals("Local Development Server", localServer.getDescription());
        }

        @Test
        @DisplayName("Should have security requirements")
        void customOpenAPI_ShouldHaveSecurityRequirements() {
            OpenAPI openAPI = openApiConfig.customOpenAPI();

            assertNotNull(openAPI.getSecurity());
            assertFalse(openAPI.getSecurity().isEmpty());
        }

        @Test
        @DisplayName("Should have JWT Cookie security scheme")
        void customOpenAPI_ShouldHaveJWTCookieSecurityScheme() {
            OpenAPI openAPI = openApiConfig.customOpenAPI();
            SecurityScheme jwtCookieScheme = openAPI.getComponents()
                    .getSecuritySchemes()
                    .get("JWT Cookie Authentication");

            assertNotNull(jwtCookieScheme);
            assertEquals(SecurityScheme.Type.APIKEY, jwtCookieScheme.getType());
            assertEquals(SecurityScheme.In.COOKIE, jwtCookieScheme.getIn());
            assertEquals("JWT_TOKEN", jwtCookieScheme.getName());
            assertTrue(jwtCookieScheme.getDescription().contains("JWT token stored in HTTP-only cookie"));
        }

        @Test
        @DisplayName("Should have Bearer security scheme")
        void customOpenAPI_ShouldHaveBearerSecurityScheme() {
            OpenAPI openAPI = openApiConfig.customOpenAPI();
            SecurityScheme bearerScheme = openAPI.getComponents()
                    .getSecuritySchemes()
                    .get("Bearer Authentication");

            assertNotNull(bearerScheme);
            assertEquals(SecurityScheme.Type.HTTP, bearerScheme.getType());
            assertEquals("bearer", bearerScheme.getScheme());
            assertEquals("JWT", bearerScheme.getBearerFormat());
            assertTrue(bearerScheme.getDescription().contains("Authorization header"));
        }

        @Test
        @DisplayName("Should have components with security schemes")
        void customOpenAPI_ShouldHaveComponents() {
            OpenAPI openAPI = openApiConfig.customOpenAPI();

            assertNotNull(openAPI.getComponents());
            assertNotNull(openAPI.getComponents().getSecuritySchemes());
            assertEquals(2, openAPI.getComponents().getSecuritySchemes().size());
        }
    }
}
