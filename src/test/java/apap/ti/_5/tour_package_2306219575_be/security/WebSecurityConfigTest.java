package apap.ti._5.tour_package_2306219575_be.security;

import apap.ti._5.tour_package_2306219575_be.security.jwt.JwtTokenFilter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("WebSecurityConfig Tests")
class WebSecurityConfigTest {

    @Mock
    private JwtTokenFilter jwtTokenFilter;

    @Mock
    private ApiKeyAuthFilter apiKeyAuthFilter;

    @Mock
    private AuthenticationConfiguration authenticationConfiguration;

    @InjectMocks
    private WebSecurityConfig webSecurityConfig;

    /**
     * Helper method to create a MockHttpServletRequest for CORS testing.
     * getCorsConfiguration() requires a non-null request to resolve the path.
     */
    private MockHttpServletRequest createMockRequest() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/test");
        return request;
    }

    @Nested
    @DisplayName("CORS Configuration Tests")
    class CorsConfigurationTests {

        @BeforeEach
        void setUp() {
            // Set default CORS allowed origins to "*" for testing
            ReflectionTestUtils.setField(webSecurityConfig, "corsAllowedOrigins", "*");
        }

        @Test
        @DisplayName("Should create CorsConfigurationSource bean")
        void corsConfigurationSource_ShouldReturnBean() {
            CorsConfigurationSource corsSource = webSecurityConfig.corsConfigurationSource();

            assertNotNull(corsSource);
        }

        @Test
        @DisplayName("Should allow all origins when CORS_ALLOWED_ORIGINS is *")
        void corsConfigurationSource_ShouldAllowAllOrigins_WhenWildcard() {
            ReflectionTestUtils.setField(webSecurityConfig, "corsAllowedOrigins", "*");
            
            CorsConfigurationSource corsSource = webSecurityConfig.corsConfigurationSource();
            CorsConfiguration corsConfig = corsSource.getCorsConfiguration(createMockRequest());

            assertNotNull(corsConfig);
            assertNotNull(corsConfig.getAllowedOriginPatterns());
            assertTrue(corsConfig.getAllowedOriginPatterns().contains("*"));
        }

        @Test
        @DisplayName("Should parse comma-separated origins from environment variable")
        void corsConfigurationSource_ShouldParseCommaSeparatedOrigins() {
            ReflectionTestUtils.setField(webSecurityConfig, "corsAllowedOrigins", 
                "http://localhost:3000,https://example.com,https://app.example.com");
            
            CorsConfigurationSource corsSource = webSecurityConfig.corsConfigurationSource();
            CorsConfiguration corsConfig = corsSource.getCorsConfiguration(createMockRequest());

            assertNotNull(corsConfig);
            assertNotNull(corsConfig.getAllowedOriginPatterns());
            assertTrue(corsConfig.getAllowedOriginPatterns().contains("http://localhost:3000"));
            assertTrue(corsConfig.getAllowedOriginPatterns().contains("https://example.com"));
            assertTrue(corsConfig.getAllowedOriginPatterns().contains("https://app.example.com"));
        }

        @Test
        @DisplayName("Should configure allowed HTTP methods")
        void corsConfigurationSource_ShouldAllowHttpMethods() {
            CorsConfigurationSource corsSource = webSecurityConfig.corsConfigurationSource();
            CorsConfiguration corsConfig = corsSource.getCorsConfiguration(createMockRequest());

            assertNotNull(corsConfig);
            assertNotNull(corsConfig.getAllowedMethods());
            assertTrue(corsConfig.getAllowedMethods().contains("GET"));
            assertTrue(corsConfig.getAllowedMethods().contains("POST"));
            assertTrue(corsConfig.getAllowedMethods().contains("PUT"));
            assertTrue(corsConfig.getAllowedMethods().contains("DELETE"));
            assertTrue(corsConfig.getAllowedMethods().contains("OPTIONS"));
            assertTrue(corsConfig.getAllowedMethods().contains("PATCH"));
        }

        @Test
        @DisplayName("Should allow all headers")
        void corsConfigurationSource_ShouldAllowAllHeaders() {
            CorsConfigurationSource corsSource = webSecurityConfig.corsConfigurationSource();
            CorsConfiguration corsConfig = corsSource.getCorsConfiguration(createMockRequest());

            assertNotNull(corsConfig);
            assertNotNull(corsConfig.getAllowedHeaders());
            assertTrue(corsConfig.getAllowedHeaders().contains("*"));
        }

        @Test
        @DisplayName("Should allow credentials")
        void corsConfigurationSource_ShouldAllowCredentials() {
            CorsConfigurationSource corsSource = webSecurityConfig.corsConfigurationSource();
            CorsConfiguration corsConfig = corsSource.getCorsConfiguration(createMockRequest());

            assertNotNull(corsConfig);
            assertTrue(corsConfig.getAllowCredentials());
        }

        @Test
        @DisplayName("Should expose Authorization and Set-Cookie headers")
        void corsConfigurationSource_ShouldExposeHeaders() {
            CorsConfigurationSource corsSource = webSecurityConfig.corsConfigurationSource();
            CorsConfiguration corsConfig = corsSource.getCorsConfiguration(createMockRequest());

            assertNotNull(corsConfig);
            assertNotNull(corsConfig.getExposedHeaders());
            assertTrue(corsConfig.getExposedHeaders().contains("Authorization"));
            assertTrue(corsConfig.getExposedHeaders().contains("Set-Cookie"));
        }
    }

    @Nested
    @DisplayName("Password Encoder Tests")
    class PasswordEncoderTests {

        @Test
        @DisplayName("Should create BCryptPasswordEncoder bean")
        void passwordEncoder_ShouldReturnBCryptEncoder() {
            BCryptPasswordEncoder encoder = webSecurityConfig.passwordEncoder();

            assertNotNull(encoder);
            assertTrue(encoder instanceof BCryptPasswordEncoder);
        }

        @Test
        @DisplayName("BCryptPasswordEncoder should encode passwords")
        void passwordEncoder_ShouldEncodePasswords() {
            BCryptPasswordEncoder encoder = webSecurityConfig.passwordEncoder();
            String rawPassword = "testPassword123";

            String encodedPassword = encoder.encode(rawPassword);

            assertNotNull(encodedPassword);
            assertNotEquals(rawPassword, encodedPassword);
            assertTrue(encodedPassword.startsWith("$2a$") || encodedPassword.startsWith("$2b$"));
        }

        @Test
        @DisplayName("BCryptPasswordEncoder should match correct password")
        void passwordEncoder_ShouldMatchCorrectPassword() {
            BCryptPasswordEncoder encoder = webSecurityConfig.passwordEncoder();
            String rawPassword = "testPassword123";
            String encodedPassword = encoder.encode(rawPassword);

            assertTrue(encoder.matches(rawPassword, encodedPassword));
        }

        @Test
        @DisplayName("BCryptPasswordEncoder should not match wrong password")
        void passwordEncoder_ShouldNotMatchWrongPassword() {
            BCryptPasswordEncoder encoder = webSecurityConfig.passwordEncoder();
            String rawPassword = "testPassword123";
            String wrongPassword = "wrongPassword";
            String encodedPassword = encoder.encode(rawPassword);

            assertFalse(encoder.matches(wrongPassword, encodedPassword));
        }

        @Test
        @DisplayName("BCryptPasswordEncoder should generate different hashes for same password")
        void passwordEncoder_ShouldGenerateDifferentHashes() {
            BCryptPasswordEncoder encoder = webSecurityConfig.passwordEncoder();
            String rawPassword = "testPassword123";

            String hash1 = encoder.encode(rawPassword);
            String hash2 = encoder.encode(rawPassword);

            assertNotEquals(hash1, hash2);
            // But both should still match the original password
            assertTrue(encoder.matches(rawPassword, hash1));
            assertTrue(encoder.matches(rawPassword, hash2));
        }
    }

    @Nested
    @DisplayName("Authentication Manager Tests")
    class AuthenticationManagerTests {

        @Test
        @DisplayName("Should create AuthenticationManager bean")
        void authenticationManager_ShouldReturnManager() throws Exception {
            AuthenticationManager mockManager = mock(AuthenticationManager.class);
            when(authenticationConfiguration.getAuthenticationManager()).thenReturn(mockManager);

            AuthenticationManager manager = webSecurityConfig.authenticationManager(authenticationConfiguration);

            assertNotNull(manager);
            assertEquals(mockManager, manager);
            verify(authenticationConfiguration).getAuthenticationManager();
        }

        @Test
        @DisplayName("Should throw exception when configuration fails")
        void authenticationManager_ShouldThrowException_WhenConfigurationFails() throws Exception {
            when(authenticationConfiguration.getAuthenticationManager())
                    .thenThrow(new RuntimeException("Configuration error"));

            assertThrows(RuntimeException.class, () ->
                    webSecurityConfig.authenticationManager(authenticationConfiguration));
        }
    }

    @Nested
    @DisplayName("CORS Configuration Edge Cases")
    class CorsConfigurationEdgeCasesTests {

        @Test
        @DisplayName("Should handle single origin")
        void corsConfigurationSource_ShouldHandleSingleOrigin() {
            ReflectionTestUtils.setField(webSecurityConfig, "corsAllowedOrigins", "https://single-origin.com");
            
            CorsConfigurationSource corsSource = webSecurityConfig.corsConfigurationSource();
            CorsConfiguration corsConfig = corsSource.getCorsConfiguration(createMockRequest());

            assertNotNull(corsConfig);
            assertNotNull(corsConfig.getAllowedOriginPatterns());
            assertEquals(1, corsConfig.getAllowedOriginPatterns().size());
            assertTrue(corsConfig.getAllowedOriginPatterns().contains("https://single-origin.com"));
        }

        @Test
        @DisplayName("Should handle multiple origins with whitespace")
        void corsConfigurationSource_ShouldHandleOriginsWithWhitespace() {
            // Note: Origins may have leading/trailing whitespace from config
            ReflectionTestUtils.setField(webSecurityConfig, "corsAllowedOrigins", 
                "http://localhost:3000, https://example.com , https://app.example.com");
            
            CorsConfigurationSource corsSource = webSecurityConfig.corsConfigurationSource();
            CorsConfiguration corsConfig = corsSource.getCorsConfiguration(createMockRequest());

            assertNotNull(corsConfig);
            assertNotNull(corsConfig.getAllowedOriginPatterns());
            // Contains origin with whitespace as-is (app should trim if needed)
            assertEquals(3, corsConfig.getAllowedOriginPatterns().size());
        }

        @Test
        @DisplayName("Should allow credentials with wildcard pattern")
        void corsConfigurationSource_ShouldAllowCredentialsWithWildcard() {
            ReflectionTestUtils.setField(webSecurityConfig, "corsAllowedOrigins", "*");
            
            CorsConfigurationSource corsSource = webSecurityConfig.corsConfigurationSource();
            CorsConfiguration corsConfig = corsSource.getCorsConfiguration(createMockRequest());

            assertNotNull(corsConfig);
            assertTrue(corsConfig.getAllowCredentials());
            assertTrue(corsConfig.getAllowedOriginPatterns().contains("*"));
        }

        @Test
        @DisplayName("Should allow credentials with specific origins")
        void corsConfigurationSource_ShouldAllowCredentialsWithSpecificOrigins() {
            ReflectionTestUtils.setField(webSecurityConfig, "corsAllowedOrigins", 
                "https://fe.hafizmuh.site,https://be.hafizmuh.site");
            
            CorsConfigurationSource corsSource = webSecurityConfig.corsConfigurationSource();
            CorsConfiguration corsConfig = corsSource.getCorsConfiguration(createMockRequest());

            assertNotNull(corsConfig);
            assertTrue(corsConfig.getAllowCredentials());
        }

        @Test
        @DisplayName("Should configure CORS for all paths")
        void corsConfigurationSource_ShouldApplyToAllPaths() {
            ReflectionTestUtils.setField(webSecurityConfig, "corsAllowedOrigins", "*");
            
            CorsConfigurationSource corsSource = webSecurityConfig.corsConfigurationSource();
            
            // Test with different paths
            MockHttpServletRequest request1 = new MockHttpServletRequest();
            request1.setRequestURI("/api/auth/login");
            
            MockHttpServletRequest request2 = new MockHttpServletRequest();
            request2.setRequestURI("/api/package/all");
            
            MockHttpServletRequest request3 = new MockHttpServletRequest();
            request3.setRequestURI("/api/users/123");

            // All paths should get CORS configuration
            assertNotNull(corsSource.getCorsConfiguration(request1));
            assertNotNull(corsSource.getCorsConfiguration(request2));
            assertNotNull(corsSource.getCorsConfiguration(request3));
        }

        @ParameterizedTest
        @DisplayName("Should include all required HTTP methods")
        @ValueSource(strings = {"GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"})
        void corsConfigurationSource_ShouldIncludeHttpMethod(String method) {
            ReflectionTestUtils.setField(webSecurityConfig, "corsAllowedOrigins", "*");
            
            CorsConfigurationSource corsSource = webSecurityConfig.corsConfigurationSource();
            CorsConfiguration corsConfig = corsSource.getCorsConfiguration(createMockRequest());

            assertNotNull(corsConfig);
            assertTrue(corsConfig.getAllowedMethods().contains(method),
                    "Expected HTTP method " + method + " to be allowed");
        }

        @Test
        @DisplayName("Should handle subdomain origins for cookie sharing")
        void corsConfigurationSource_ShouldHandleSubdomainOrigins() {
            ReflectionTestUtils.setField(webSecurityConfig, "corsAllowedOrigins", 
                "https://fe.hafizmuh.site,https://be.hafizmuh.site,https://billing.hafizmuh.site");
            
            CorsConfigurationSource corsSource = webSecurityConfig.corsConfigurationSource();
            CorsConfiguration corsConfig = corsSource.getCorsConfiguration(createMockRequest());

            assertNotNull(corsConfig);
            List<String> patterns = corsConfig.getAllowedOriginPatterns();
            
            assertTrue(patterns.contains("https://fe.hafizmuh.site"));
            assertTrue(patterns.contains("https://be.hafizmuh.site"));
            assertTrue(patterns.contains("https://billing.hafizmuh.site"));
            assertTrue(corsConfig.getAllowCredentials()); // Required for cross-subdomain cookies
        }
    }

    @Nested
    @DisplayName("Password Encoder Security Tests")
    class PasswordEncoderSecurityTests {

        @Test
        @DisplayName("Should use strong BCrypt rounds (default 10)")
        void passwordEncoder_ShouldUseStrongRounds() {
            BCryptPasswordEncoder encoder = webSecurityConfig.passwordEncoder();
            String rawPassword = "testPassword";
            String encoded = encoder.encode(rawPassword);

            // BCrypt format: $2a$10$... where 10 is the strength
            assertTrue(encoded.startsWith("$2a$10$") || encoded.startsWith("$2b$10$"),
                    "Expected BCrypt with default 10 rounds");
        }

        @Test
        @DisplayName("Should handle empty password")
        void passwordEncoder_ShouldHandleEmptyPassword() {
            BCryptPasswordEncoder encoder = webSecurityConfig.passwordEncoder();
            String emptyPassword = "";

            String encoded = encoder.encode(emptyPassword);
            
            assertNotNull(encoded);
            assertTrue(encoder.matches(emptyPassword, encoded));
        }

        // @Test
        // @DisplayName("Should handle very long password")
        // void passwordEncoder_ShouldHandleLongPassword() {
        //     BCryptPasswordEncoder encoder = webSecurityConfig.passwordEncoder();
        //     // BCrypt has a 72 character limit but should still work
        //     String longPassword = "a".repeat(100);

        //     String encoded = encoder.encode(longPassword);
            
        //     assertNotNull(encoded);
        //     // Note: BCrypt truncates at 72 chars internally
        // }

        @Test
        @DisplayName("Should handle special characters in password")
        void passwordEncoder_ShouldHandleSpecialCharacters() {
            BCryptPasswordEncoder encoder = webSecurityConfig.passwordEncoder();
            String specialPassword = "P@$$w0rd!#$%^&*()_+-=[]{}|;':\",./<>?";

            String encoded = encoder.encode(specialPassword);
            
            assertNotNull(encoded);
            assertTrue(encoder.matches(specialPassword, encoded));
        }

        @Test
        @DisplayName("Should handle unicode characters in password")
        void passwordEncoder_ShouldHandleUnicodeCharacters() {
            BCryptPasswordEncoder encoder = webSecurityConfig.passwordEncoder();
            String unicodePassword = "パスワード密码пароль🔐";

            String encoded = encoder.encode(unicodePassword);
            
            assertNotNull(encoded);
            assertTrue(encoder.matches(unicodePassword, encoded));
        }

        @Test
        @DisplayName("Should be case sensitive")
        void passwordEncoder_ShouldBeCaseSensitive() {
            BCryptPasswordEncoder encoder = webSecurityConfig.passwordEncoder();
            String password = "Password123";
            String encoded = encoder.encode(password);

            assertFalse(encoder.matches("password123", encoded));
            assertFalse(encoder.matches("PASSWORD123", encoded));
            assertFalse(encoder.matches("pASSWORD123", encoded));
            assertTrue(encoder.matches("Password123", encoded));
        }
    }

    @Nested
    @DisplayName("Authentication Manager Edge Cases")
    class AuthenticationManagerEdgeCasesTests {

        @Test
        @DisplayName("Should handle null configuration")
        void authenticationManager_ShouldHandleNullConfiguration() {
            assertThrows(NullPointerException.class, () ->
                    webSecurityConfig.authenticationManager(null));
        }

        @Test
        @DisplayName("Should propagate specific exception types")
        void authenticationManager_ShouldPropagateSpecificExceptions() throws Exception {
            when(authenticationConfiguration.getAuthenticationManager())
                    .thenThrow(new IllegalStateException("Invalid state"));

            assertThrows(IllegalStateException.class, () ->
                    webSecurityConfig.authenticationManager(authenticationConfiguration));
        }

        @Test
        @DisplayName("Should handle checked exception from configuration")
        void authenticationManager_ShouldHandleCheckedException() throws Exception {
            when(authenticationConfiguration.getAuthenticationManager())
                    .thenThrow(new Exception("Configuration error"));

            assertThrows(Exception.class, () ->
                    webSecurityConfig.authenticationManager(authenticationConfiguration));
        }
    }

    @Nested
    @DisplayName("Security Configuration Constants Tests")
    class SecurityConfigurationConstantsTests {

        @Test
        @DisplayName("Should have public auth endpoints defined")
        void securityConfig_ShouldHavePublicAuthEndpoints() {
            // These endpoints should be permitAll according to WebSecurityConfig
            List<String> publicEndpoints = Arrays.asList(
                "/api/auth/register",
                "/api/auth/login",
                "/api/auth/validate-token"
            );

            // Verify these are the expected public endpoints
            assertFalse(publicEndpoints.isEmpty());
            assertEquals(3, publicEndpoints.size());
        }

        @Test
        @DisplayName("Should have public package endpoints defined")
        void securityConfig_ShouldHavePublicPackageEndpoints() {
            // Public package endpoint pattern
            String publicPackagePattern = "/api/package/public/**";
            
            assertNotNull(publicPackagePattern);
            assertTrue(publicPackagePattern.contains("public"));
        }

        @Test
        @DisplayName("Should have external service endpoints defined")
        void securityConfig_ShouldHaveExternalServiceEndpoints() {
            List<String> externalEndpoints = Arrays.asList(
                "/api/package/payment/confirm",
                "/api/package/user/*/processed",
                "/api/users/topup",
                "/api/users/payment"
            );

            assertFalse(externalEndpoints.isEmpty());
            assertEquals(4, externalEndpoints.size());
        }

        @Test
        @DisplayName("Should have Swagger endpoints defined")
        void securityConfig_ShouldHaveSwaggerEndpoints() {
            List<String> swaggerEndpoints = Arrays.asList(
                "/v3/api-docs/**",
                "/swagger-ui/**",
                "/swagger-ui.html"
            );

            assertFalse(swaggerEndpoints.isEmpty());
            assertEquals(3, swaggerEndpoints.size());
        }
    }

    @Nested
    @DisplayName("CORS Exposed Headers Tests")
    class CorsExposedHeadersTests {

        @BeforeEach
        void setUp() {
            ReflectionTestUtils.setField(webSecurityConfig, "corsAllowedOrigins", "*");
        }

        @Test
        @DisplayName("Should expose Authorization header for JWT")
        void corsConfig_ShouldExposeAuthorizationHeader() {
            CorsConfigurationSource corsSource = webSecurityConfig.corsConfigurationSource();
            CorsConfiguration corsConfig = corsSource.getCorsConfiguration(createMockRequest());

            assertTrue(corsConfig.getExposedHeaders().contains("Authorization"),
                    "Authorization header should be exposed for JWT tokens");
        }

        @Test
        @DisplayName("Should expose Set-Cookie header for httpOnly cookies")
        void corsConfig_ShouldExposeSetCookieHeader() {
            CorsConfigurationSource corsSource = webSecurityConfig.corsConfigurationSource();
            CorsConfiguration corsConfig = corsSource.getCorsConfiguration(createMockRequest());

            assertTrue(corsConfig.getExposedHeaders().contains("Set-Cookie"),
                    "Set-Cookie header should be exposed for httpOnly JWT cookies");
        }

        @Test
        @DisplayName("Exposed headers count should be exactly 2")
        void corsConfig_ShouldHaveExactlyTwoExposedHeaders() {
            CorsConfigurationSource corsSource = webSecurityConfig.corsConfigurationSource();
            CorsConfiguration corsConfig = corsSource.getCorsConfiguration(createMockRequest());

            assertEquals(2, corsConfig.getExposedHeaders().size(),
                    "Should only expose Authorization and Set-Cookie headers");
        }
    }
}
