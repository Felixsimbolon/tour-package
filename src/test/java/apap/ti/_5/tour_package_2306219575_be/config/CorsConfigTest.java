package apap.ti._5.tour_package_2306219575_be.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.servlet.config.annotation.CorsRegistration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CorsConfig Tests")
class CorsConfigTest {

    private CorsConfig corsConfig;

    @BeforeEach
    void setUp() {
        corsConfig = new CorsConfig();
    }

    @Nested
    @DisplayName("corsConfigurer Bean Tests")
    class CorsConfigurerTests {

        @Test
        @DisplayName("Should create WebMvcConfigurer bean")
        void corsConfigurer_ShouldReturnWebMvcConfigurer() {
            WebMvcConfigurer configurer = corsConfig.corsConfigurer();

            assertNotNull(configurer);
            assertTrue(configurer instanceof WebMvcConfigurer);
        }

        @Test
        @DisplayName("Should configure CORS mappings correctly")
        void corsConfigurer_ShouldConfigureCorsMapping() {
            WebMvcConfigurer configurer = corsConfig.corsConfigurer();

            CorsRegistry registry = mock(CorsRegistry.class);
            CorsRegistration registration = mock(CorsRegistration.class);

            when(registry.addMapping("/**")).thenReturn(registration);
            when(registration.allowedOriginPatterns("http://localhost:*", "http://127.0.0.1:*")).thenReturn(registration);
            when(registration.allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH")).thenReturn(registration);
            when(registration.allowedHeaders("*")).thenReturn(registration);
            when(registration.allowCredentials(true)).thenReturn(registration);
            when(registration.exposedHeaders("Authorization", "Set-Cookie")).thenReturn(registration);

            configurer.addCorsMappings(registry);

            verify(registry).addMapping("/**");
            verify(registration).allowedOriginPatterns("http://localhost:*", "http://127.0.0.1:*");
            verify(registration).allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH");
            verify(registration).allowedHeaders("*");
            verify(registration).allowCredentials(true);
            verify(registration).exposedHeaders("Authorization", "Set-Cookie");
        }

        @Test
        @DisplayName("Should allow all paths with /**")
        void corsConfigurer_ShouldAllowAllPaths() {
            WebMvcConfigurer configurer = corsConfig.corsConfigurer();

            CorsRegistry registry = mock(CorsRegistry.class);
            CorsRegistration registration = mock(CorsRegistration.class);

            when(registry.addMapping(anyString())).thenReturn(registration);
            when(registration.allowedOriginPatterns(any(String[].class))).thenReturn(registration);
            when(registration.allowedMethods(any(String[].class))).thenReturn(registration);
            when(registration.allowedHeaders(anyString())).thenReturn(registration);
            when(registration.allowCredentials(anyBoolean())).thenReturn(registration);
            when(registration.exposedHeaders(any(String[].class))).thenReturn(registration);

            configurer.addCorsMappings(registry);

            verify(registry).addMapping("/**");
        }

        @Test
        @DisplayName("Should enable credentials for cookies")
        void corsConfigurer_ShouldEnableCredentials() {
            WebMvcConfigurer configurer = corsConfig.corsConfigurer();

            CorsRegistry registry = mock(CorsRegistry.class);
            CorsRegistration registration = mock(CorsRegistration.class);

            when(registry.addMapping(anyString())).thenReturn(registration);
            when(registration.allowedOriginPatterns(any(String[].class))).thenReturn(registration);
            when(registration.allowedMethods(any(String[].class))).thenReturn(registration);
            when(registration.allowedHeaders(anyString())).thenReturn(registration);
            when(registration.allowCredentials(anyBoolean())).thenReturn(registration);
            when(registration.exposedHeaders(any(String[].class))).thenReturn(registration);

            configurer.addCorsMappings(registry);

            verify(registration).allowCredentials(true);
        }

        @Test
        @DisplayName("Should expose Authorization and Set-Cookie headers")
        void corsConfigurer_ShouldExposeHeaders() {
            WebMvcConfigurer configurer = corsConfig.corsConfigurer();

            CorsRegistry registry = mock(CorsRegistry.class);
            CorsRegistration registration = mock(CorsRegistration.class);

            when(registry.addMapping(anyString())).thenReturn(registration);
            when(registration.allowedOriginPatterns(any(String[].class))).thenReturn(registration);
            when(registration.allowedMethods(any(String[].class))).thenReturn(registration);
            when(registration.allowedHeaders(anyString())).thenReturn(registration);
            when(registration.allowCredentials(anyBoolean())).thenReturn(registration);
            when(registration.exposedHeaders(any(String[].class))).thenReturn(registration);

            configurer.addCorsMappings(registry);

            verify(registration).exposedHeaders("Authorization", "Set-Cookie");
        }
    }
}
