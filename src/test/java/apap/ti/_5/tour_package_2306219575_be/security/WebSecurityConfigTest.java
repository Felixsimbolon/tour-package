package apap.ti._5.tour_package_2306219575_be.security;

import apap.ti._5.tour_package_2306219575_be.security.jwt.JwtTokenFilter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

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
            CorsConfiguration corsConfig = corsSource.getCorsConfiguration(null);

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
            CorsConfiguration corsConfig = corsSource.getCorsConfiguration(null);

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
            CorsConfiguration corsConfig = corsSource.getCorsConfiguration(null);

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
            CorsConfiguration corsConfig = corsSource.getCorsConfiguration(null);

            assertNotNull(corsConfig);
            assertNotNull(corsConfig.getAllowedHeaders());
            assertTrue(corsConfig.getAllowedHeaders().contains("*"));
        }

        @Test
        @DisplayName("Should allow credentials")
        void corsConfigurationSource_ShouldAllowCredentials() {
            CorsConfigurationSource corsSource = webSecurityConfig.corsConfigurationSource();
            CorsConfiguration corsConfig = corsSource.getCorsConfiguration(null);

            assertNotNull(corsConfig);
            assertTrue(corsConfig.getAllowCredentials());
        }

        @Test
        @DisplayName("Should expose Authorization and Set-Cookie headers")
        void corsConfigurationSource_ShouldExposeHeaders() {
            CorsConfigurationSource corsSource = webSecurityConfig.corsConfigurationSource();
            CorsConfiguration corsConfig = corsSource.getCorsConfiguration(null);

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
}
