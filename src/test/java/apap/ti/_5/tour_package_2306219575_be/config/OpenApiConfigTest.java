// package apap.ti._5.tour_package_2306219575_be.config;

// import io.swagger.v3.oas.models.OpenAPI;
// import io.swagger.v3.oas.models.Operation;
// import io.swagger.v3.oas.models.PathItem;
// import io.swagger.v3.oas.models.Paths;
// import io.swagger.v3.oas.models.info.Contact;
// import io.swagger.v3.oas.models.info.Info;
// import io.swagger.v3.oas.models.info.License;
// import io.swagger.v3.oas.models.responses.ApiResponse;
// import io.swagger.v3.oas.models.responses.ApiResponses;
// import io.swagger.v3.oas.models.security.SecurityScheme;
// import io.swagger.v3.oas.models.servers.Server;
// import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.DisplayName;
// import org.junit.jupiter.api.Nested;
// import org.junit.jupiter.api.Test;
// import org.junit.jupiter.api.extension.ExtendWith;
// import org.junit.jupiter.params.ParameterizedTest;
// import org.junit.jupiter.params.provider.CsvSource;
// import org.junit.jupiter.params.provider.ValueSource;
// import org.mockito.junit.jupiter.MockitoExtension;
// import org.springdoc.core.customizers.OpenApiCustomizer;

// import java.util.List;

// import static org.junit.jupiter.api.Assertions.*;

// @ExtendWith(MockitoExtension.class)
// @DisplayName("OpenApiConfig Tests")
// class OpenApiConfigTest {

//     private OpenApiConfig openApiConfig;

//     @BeforeEach
//     void setUp() {
//         openApiConfig = new OpenApiConfig();
//     }

//     @Nested
//     @DisplayName("customOpenAPI Bean Tests")
//     class CustomOpenAPITests {

//         @Test
//         @DisplayName("Should create OpenAPI bean")
//         void customOpenAPI_ShouldReturnOpenAPI() {
//             OpenAPI openAPI = openApiConfig.customOpenAPI();

//             assertNotNull(openAPI);
//             assertTrue(openAPI instanceof OpenAPI);
//         }

//         @Test
//         @DisplayName("Should have correct API info")
//         void customOpenAPI_ShouldHaveCorrectInfo() {
//             OpenAPI openAPI = openApiConfig.customOpenAPI();
//             Info info = openAPI.getInfo();

//             assertNotNull(info);
//             assertEquals("Tour Package API Documentation", info.getTitle());
//             assertEquals("1.0.0", info.getVersion());
//             assertTrue(info.getDescription().contains("REST API documentation"));
//             assertTrue(info.getDescription().contains("Tour Package Management System"));
//         }

//         @Test
//         @DisplayName("Should have correct contact info")
//         void customOpenAPI_ShouldHaveCorrectContact() {
//             OpenAPI openAPI = openApiConfig.customOpenAPI();
//             Contact contact = openAPI.getInfo().getContact();

//             assertNotNull(contact);
//             assertEquals("APAP TI 2025", contact.getName());
//             assertEquals("apap@cs.ui.ac.id", contact.getEmail());
//             assertEquals("https://cs.ui.ac.id", contact.getUrl());
//         }

//         @Test
//         @DisplayName("Should have MIT license")
//         void customOpenAPI_ShouldHaveMITLicense() {
//             OpenAPI openAPI = openApiConfig.customOpenAPI();
//             License license = openAPI.getInfo().getLicense();

//             assertNotNull(license);
//             assertEquals("MIT License", license.getName());
//             assertEquals("https://opensource.org/licenses/MIT", license.getUrl());
//         }

//         @Test
//         @DisplayName("Should have two servers configured")
//         void customOpenAPI_ShouldHaveTwoServers() {
//             OpenAPI openAPI = openApiConfig.customOpenAPI();
//             List<Server> servers = openAPI.getServers();

//             assertNotNull(servers);
//             assertEquals(2, servers.size());
//         }

//         @Test
//         @DisplayName("Should have production server")
//         void customOpenAPI_ShouldHaveProductionServer() {
//             OpenAPI openAPI = openApiConfig.customOpenAPI();
//             List<Server> servers = openAPI.getServers();

//             Server productionServer = servers.stream()
//                     .filter(s -> s.getDescription().contains("Production"))
//                     .findFirst()
//                     .orElse(null);

//             assertNotNull(productionServer);
//             // URL is http (not https) as defined in OpenApiConfig
//             assertEquals("http://2306219575-be.hafizmuh.site", productionServer.getUrl());
//             assertEquals("Production Server", productionServer.getDescription());
//         }

//         @Test
//         @DisplayName("Should have local development server")
//         void customOpenAPI_ShouldHaveLocalServer() {
//             OpenAPI openAPI = openApiConfig.customOpenAPI();
//             List<Server> servers = openAPI.getServers();

//             Server localServer = servers.stream()
//                     .filter(s -> s.getDescription().contains("Local"))
//                     .findFirst()
//                     .orElse(null);

//             assertNotNull(localServer);
//             assertEquals("http://localhost:8081", localServer.getUrl());
//             assertEquals("Local Development Server", localServer.getDescription());
//         }

//         @Test
//         @DisplayName("Should have security requirements")
//         void customOpenAPI_ShouldHaveSecurityRequirements() {
//             OpenAPI openAPI = openApiConfig.customOpenAPI();

//             assertNotNull(openAPI.getSecurity());
//             assertFalse(openAPI.getSecurity().isEmpty());
//         }

//         @Test
//         @DisplayName("Should have JWT Cookie security scheme")
//         void customOpenAPI_ShouldHaveJWTCookieSecurityScheme() {
//             OpenAPI openAPI = openApiConfig.customOpenAPI();
//             SecurityScheme jwtCookieScheme = openAPI.getComponents()
//                     .getSecuritySchemes()
//                     .get("JWT Cookie Authentication");

//             assertNotNull(jwtCookieScheme);
//             assertEquals(SecurityScheme.Type.APIKEY, jwtCookieScheme.getType());
//             assertEquals(SecurityScheme.In.COOKIE, jwtCookieScheme.getIn());
//             assertEquals("JWT_TOKEN", jwtCookieScheme.getName());
//             assertTrue(jwtCookieScheme.getDescription().contains("JWT token stored in HTTP-only cookie"));
//         }

//         @Test
//         @DisplayName("Should have Bearer security scheme")
//         void customOpenAPI_ShouldHaveBearerSecurityScheme() {
//             OpenAPI openAPI = openApiConfig.customOpenAPI();
//             SecurityScheme bearerScheme = openAPI.getComponents()
//                     .getSecuritySchemes()
//                     .get("Bearer Authentication");

//             assertNotNull(bearerScheme);
//             assertEquals(SecurityScheme.Type.HTTP, bearerScheme.getType());
//             assertEquals("bearer", bearerScheme.getScheme());
//             assertEquals("JWT", bearerScheme.getBearerFormat());
//             assertTrue(bearerScheme.getDescription().contains("Authorization header"));
//         }

//         @Test
//         @DisplayName("Should have components with security schemes")
//         void customOpenAPI_ShouldHaveComponents() {
//             OpenAPI openAPI = openApiConfig.customOpenAPI();

//             assertNotNull(openAPI.getComponents());
//             assertNotNull(openAPI.getComponents().getSecuritySchemes());
//             assertEquals(2, openAPI.getComponents().getSecuritySchemes().size());
//         }

//         @Test
//         @DisplayName("Should have security requirement with both authentication methods")
//         void customOpenAPI_ShouldHaveBothAuthMethodsInSecurityRequirement() {
//             OpenAPI openAPI = openApiConfig.customOpenAPI();

//             assertNotNull(openAPI.getSecurity());
//             assertEquals(1, openAPI.getSecurity().size());
            
//             var securityRequirement = openAPI.getSecurity().get(0);
//             assertTrue(securityRequirement.containsKey("JWT Cookie Authentication"));
//             assertTrue(securityRequirement.containsKey("Bearer Authentication"));
//         }
//     }

//     @Nested
//     @DisplayName("responseExamplesCustomizer Bean Tests")
//     class ResponseExamplesCustomizerTests {

//         @Test
//         @DisplayName("Should create OpenApiCustomizer bean")
//         void responseExamplesCustomizer_ShouldReturnOpenApiCustomizer() {
//             OpenApiCustomizer customizer = openApiConfig.responseExamplesCustomizer();

//             assertNotNull(customizer);
//         }

//         @Test
//         @DisplayName("Should customize OpenAPI responses")
//         void responseExamplesCustomizer_ShouldCustomizeOpenAPI() {
//             OpenApiCustomizer customizer = openApiConfig.responseExamplesCustomizer();
//             OpenAPI openAPI = createMockOpenAPI();

//             // Should not throw exception
//             assertDoesNotThrow(() -> customizer.customize(openAPI));
//         }

//         @Test
//         @DisplayName("Should handle OpenAPI with null paths")
//         void responseExamplesCustomizer_ShouldHandleNullPaths() {
//             OpenApiCustomizer customizer = openApiConfig.responseExamplesCustomizer();
//             OpenAPI openAPI = new OpenAPI();
//             openAPI.setPaths(null);

//             // Should not throw NullPointerException
//             assertDoesNotThrow(() -> customizer.customize(openAPI));
//         }

//         @Test
//         @DisplayName("Should handle OpenAPI with empty paths")
//         void responseExamplesCustomizer_ShouldHandleEmptyPaths() {
//             OpenApiCustomizer customizer = openApiConfig.responseExamplesCustomizer();
//             OpenAPI openAPI = new OpenAPI();
//             openAPI.setPaths(new Paths());

//             assertDoesNotThrow(() -> customizer.customize(openAPI));
//         }

//         @Test
//         @DisplayName("Should handle operation with null responses")
//         void responseExamplesCustomizer_ShouldHandleNullResponses() {
//             OpenApiCustomizer customizer = openApiConfig.responseExamplesCustomizer();
//             OpenAPI openAPI = new OpenAPI();
//             Paths paths = new Paths();
//             PathItem pathItem = new PathItem();
//             Operation operation = new Operation();
//             operation.setResponses(null);
//             pathItem.setGet(operation);
//             paths.addPathItem("/test", pathItem);
//             openAPI.setPaths(paths);

//             assertDoesNotThrow(() -> customizer.customize(openAPI));
//         }

//         @ParameterizedTest
//         @DisplayName("Should add example for status code")
//         @ValueSource(strings = {"200", "201", "400", "401", "403", "404", "500"})
//         void responseExamplesCustomizer_ShouldAddExampleForStatusCode(String statusCode) {
//             OpenApiCustomizer customizer = openApiConfig.responseExamplesCustomizer();
//             OpenAPI openAPI = createMockOpenAPIWithStatus(statusCode, "Test Description");

//             customizer.customize(openAPI);

//             ApiResponse response = openAPI.getPaths().get("/test").getGet().getResponses().get(statusCode);
//             assertNotNull(response.getContent());
//             assertTrue(response.getContent().containsKey("application/json"));
//         }

//         @Test
//         @DisplayName("Should handle unknown status code")
//         void responseExamplesCustomizer_ShouldHandleUnknownStatusCode() {
//             OpenApiCustomizer customizer = openApiConfig.responseExamplesCustomizer();
//             OpenAPI openAPI = createMockOpenAPIWithStatus("418", "I'm a teapot");

//             assertDoesNotThrow(() -> customizer.customize(openAPI));
            
//             // Unknown status code should not have content added (returns null from getExampleForStatusCode)
//             ApiResponse response = openAPI.getPaths().get("/test").getGet().getResponses().get("418");
//             assertNull(response.getContent());
//         }

//         @Test
//         @DisplayName("Should use description in example message")
//         void responseExamplesCustomizer_ShouldUseDescriptionInExample() {
//             OpenApiCustomizer customizer = openApiConfig.responseExamplesCustomizer();
//             OpenAPI openAPI = createMockOpenAPIWithStatus("200", "Success message");

//             customizer.customize(openAPI);

//             ApiResponse response = openAPI.getPaths().get("/test").getGet().getResponses().get("200");
//             assertNotNull(response.getContent());
//         }

//         @Test
//         @DisplayName("Should handle null description")
//         void responseExamplesCustomizer_ShouldHandleNullDescription() {
//             OpenApiCustomizer customizer = openApiConfig.responseExamplesCustomizer();
//             OpenAPI openAPI = createMockOpenAPIWithStatus("200", null);

//             assertDoesNotThrow(() -> customizer.customize(openAPI));
//         }

//         @ParameterizedTest
//         @DisplayName("Should generate correct JSON structure for status code")
//         @CsvSource({
//             "200, 200",
//             "201, 201",
//             "400, 400",
//             "401, 401",
//             "403, 403",
//             "404, 404",
//             "500, 500"
//         })
//         void responseExamplesCustomizer_ShouldGenerateCorrectJsonStructure(String statusCode, int expectedStatus) {
//             OpenApiCustomizer customizer = openApiConfig.responseExamplesCustomizer();
//             OpenAPI openAPI = createMockOpenAPIWithStatus(statusCode, "Test");

//             customizer.customize(openAPI);

//             ApiResponse response = openAPI.getPaths().get("/test").getGet().getResponses().get(statusCode);
//             assertNotNull(response.getContent());
//             assertNotNull(response.getContent().get("application/json"));
//             assertNotNull(response.getContent().get("application/json").getExamples());
//             assertTrue(response.getContent().get("application/json").getExamples().containsKey("default"));
//         }

//         @Test
//         @DisplayName("Should handle multiple paths and operations")
//         void responseExamplesCustomizer_ShouldHandleMultiplePathsAndOperations() {
//             OpenApiCustomizer customizer = openApiConfig.responseExamplesCustomizer();
//             OpenAPI openAPI = new OpenAPI();
//             Paths paths = new Paths();
            
//             // First path with GET
//             PathItem pathItem1 = new PathItem();
//             Operation getOp = new Operation();
//             ApiResponses getResponses = new ApiResponses();
//             getResponses.addApiResponse("200", new ApiResponse().description("OK"));
//             getOp.setResponses(getResponses);
//             pathItem1.setGet(getOp);
            
//             // POST on same path
//             Operation postOp = new Operation();
//             ApiResponses postResponses = new ApiResponses();
//             postResponses.addApiResponse("201", new ApiResponse().description("Created"));
//             postOp.setResponses(postResponses);
//             pathItem1.setPost(postOp);
            
//             paths.addPathItem("/api/test", pathItem1);
            
//             // Second path
//             PathItem pathItem2 = new PathItem();
//             Operation deleteOp = new Operation();
//             ApiResponses deleteResponses = new ApiResponses();
//             deleteResponses.addApiResponse("404", new ApiResponse().description("Not Found"));
//             deleteOp.setResponses(deleteResponses);
//             pathItem2.setDelete(deleteOp);
//             paths.addPathItem("/api/test/{id}", pathItem2);
            
//             openAPI.setPaths(paths);

//             assertDoesNotThrow(() -> customizer.customize(openAPI));

//             // Verify all responses were customized
//             assertNotNull(openAPI.getPaths().get("/api/test").getGet().getResponses().get("200").getContent());
//             assertNotNull(openAPI.getPaths().get("/api/test").getPost().getResponses().get("201").getContent());
//             assertNotNull(openAPI.getPaths().get("/api/test/{id}").getDelete().getResponses().get("404").getContent());
//         }

//         @Test
//         @DisplayName("Should handle PUT operation")
//         void responseExamplesCustomizer_ShouldHandlePutOperation() {
//             OpenApiCustomizer customizer = openApiConfig.responseExamplesCustomizer();
//             OpenAPI openAPI = new OpenAPI();
//             Paths paths = new Paths();
            
//             PathItem pathItem = new PathItem();
//             Operation putOp = new Operation();
//             ApiResponses putResponses = new ApiResponses();
//             putResponses.addApiResponse("200", new ApiResponse().description("Updated"));
//             putOp.setResponses(putResponses);
//             pathItem.setPut(putOp);
//             paths.addPathItem("/api/resource", pathItem);
//             openAPI.setPaths(paths);

//             customizer.customize(openAPI);

//             assertNotNull(openAPI.getPaths().get("/api/resource").getPut().getResponses().get("200").getContent());
//         }

//         @Test
//         @DisplayName("Should handle PATCH operation")
//         void responseExamplesCustomizer_ShouldHandlePatchOperation() {
//             OpenApiCustomizer customizer = openApiConfig.responseExamplesCustomizer();
//             OpenAPI openAPI = new OpenAPI();
//             Paths paths = new Paths();
            
//             PathItem pathItem = new PathItem();
//             Operation patchOp = new Operation();
//             ApiResponses patchResponses = new ApiResponses();
//             patchResponses.addApiResponse("200", new ApiResponse().description("Patched"));
//             patchOp.setResponses(patchResponses);
//             pathItem.setPatch(patchOp);
//             paths.addPathItem("/api/resource", pathItem);
//             openAPI.setPaths(paths);

//             customizer.customize(openAPI);

//             assertNotNull(openAPI.getPaths().get("/api/resource").getPatch().getResponses().get("200").getContent());
//         }

//         private OpenAPI createMockOpenAPI() {
//             OpenAPI openAPI = new OpenAPI();
//             Paths paths = new Paths();
//             PathItem pathItem = new PathItem();
//             Operation operation = new Operation();
//             ApiResponses apiResponses = new ApiResponses();
//             apiResponses.addApiResponse("200", new ApiResponse().description("Success"));
//             operation.setResponses(apiResponses);
//             pathItem.setGet(operation);
//             paths.addPathItem("/test", pathItem);
//             openAPI.setPaths(paths);
//             return openAPI;
//         }

//         private OpenAPI createMockOpenAPIWithStatus(String statusCode, String description) {
//             OpenAPI openAPI = new OpenAPI();
//             Paths paths = new Paths();
//             PathItem pathItem = new PathItem();
//             Operation operation = new Operation();
//             ApiResponses apiResponses = new ApiResponses();
//             apiResponses.addApiResponse(statusCode, new ApiResponse().description(description));
//             operation.setResponses(apiResponses);
//             pathItem.setGet(operation);
//             paths.addPathItem("/test", pathItem);
//             openAPI.setPaths(paths);
//             return openAPI;
//         }
//     }
// }
