package apap.ti._5.tour_package_2306219575_be.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ApiKeyAuthFilter Tests")
class ApiKeyAuthFilterTest {

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    @InjectMocks
    private ApiKeyAuthFilter apiKeyAuthFilter;

    private String validApiKey;
    private StringWriter responseWriter;

    @BeforeEach
    void setUp() throws IOException {
        validApiKey = "test-api-key-12345";
        ReflectionTestUtils.setField(apiKeyAuthFilter, "validApiKey", validApiKey);
        
        SecurityContextHolder.clearContext();
        
        responseWriter = new StringWriter();
        PrintWriter printWriter = new PrintWriter(responseWriter);
        lenient().when(response.getWriter()).thenReturn(printWriter);
    }

    // ==================== NON-PROTECTED ENDPOINTS TESTS ====================
    @Nested
    @DisplayName("Non-Protected Endpoints Tests")
    class NonProtectedEndpointsTests {

        @Test
        @DisplayName("Should pass through for non-protected endpoints")
        void doFilterInternal_NonProtectedEndpoint() throws ServletException, IOException {
            when(request.getRequestURI()).thenReturn("/api/auth/login");

            apiKeyAuthFilter.doFilterInternal(request, response, filterChain);

            verify(filterChain).doFilter(request, response);
            verify(response, never()).setStatus(anyInt());
        }

        @Test
        @DisplayName("Should pass through for regular API endpoints")
        void doFilterInternal_RegularApiEndpoint() throws ServletException, IOException {
            when(request.getRequestURI()).thenReturn("/api/packages");

            apiKeyAuthFilter.doFilterInternal(request, response, filterChain);

            verify(filterChain).doFilter(request, response);
        }

        @Test
        @DisplayName("Should pass through for user detail endpoint")
        void doFilterInternal_UserDetailEndpoint() throws ServletException, IOException {
            when(request.getRequestURI()).thenReturn("/api/users/detail");

            apiKeyAuthFilter.doFilterInternal(request, response, filterChain);

            verify(filterChain).doFilter(request, response);
        }

        @Test
        @DisplayName("Should pass through for activities endpoint")
        void doFilterInternal_ActivitiesEndpoint() throws ServletException, IOException {
            when(request.getRequestURI()).thenReturn("/api/activities");

            apiKeyAuthFilter.doFilterInternal(request, response, filterChain);

            verify(filterChain).doFilter(request, response);
        }
    }

    // ==================== PAYMENT CONFIRM ENDPOINT TESTS ====================
    @Nested
    @DisplayName("Payment Confirm Endpoint Tests")
    class PaymentConfirmEndpointTests {

        @Test
        @DisplayName("Should authenticate with valid API key for payment confirm")
        void doFilterInternal_PaymentConfirm_ValidApiKey() throws ServletException, IOException {
            when(request.getRequestURI()).thenReturn("/api/package/payment/confirm");
            when(request.getHeader("X-API-Key")).thenReturn(validApiKey);

            apiKeyAuthFilter.doFilterInternal(request, response, filterChain);

            assertNotNull(SecurityContextHolder.getContext().getAuthentication());
            assertEquals("API_SERVICE", SecurityContextHolder.getContext().getAuthentication().getPrincipal());
            verify(filterChain).doFilter(request, response);
        }

        @Test
        @DisplayName("Should reject missing API key for payment confirm")
        void doFilterInternal_PaymentConfirm_MissingApiKey() throws ServletException, IOException {
            when(request.getRequestURI()).thenReturn("/api/package/payment/confirm");
            when(request.getHeader("X-API-Key")).thenReturn(null);

            apiKeyAuthFilter.doFilterInternal(request, response, filterChain);

            verify(response).setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            verify(response).setContentType("application/json");
            verify(filterChain, never()).doFilter(request, response);
        }

        @Test
        @DisplayName("Should reject empty API key for payment confirm")
        void doFilterInternal_PaymentConfirm_EmptyApiKey() throws ServletException, IOException {
            when(request.getRequestURI()).thenReturn("/api/package/payment/confirm");
            when(request.getHeader("X-API-Key")).thenReturn("");

            apiKeyAuthFilter.doFilterInternal(request, response, filterChain);

            verify(response).setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            verify(filterChain, never()).doFilter(request, response);
        }

        @Test
        @DisplayName("Should reject invalid API key for payment confirm")
        void doFilterInternal_PaymentConfirm_InvalidApiKey() throws ServletException, IOException {
            when(request.getRequestURI()).thenReturn("/api/package/payment/confirm");
            when(request.getHeader("X-API-Key")).thenReturn("invalid-api-key");

            apiKeyAuthFilter.doFilterInternal(request, response, filterChain);

            verify(response).setStatus(HttpServletResponse.SC_FORBIDDEN);
            verify(response).setContentType("application/json");
            verify(filterChain, never()).doFilter(request, response);
        }
    }

    // ==================== TOPUP ENDPOINT TESTS ====================
    @Nested
    @DisplayName("Topup Endpoint Tests")
    class TopupEndpointTests {

        @Test
        @DisplayName("Should authenticate with valid API key for topup")
        void doFilterInternal_Topup_ValidApiKey() throws ServletException, IOException {
            when(request.getRequestURI()).thenReturn("/api/users/topup");
            when(request.getHeader("X-API-Key")).thenReturn(validApiKey);

            apiKeyAuthFilter.doFilterInternal(request, response, filterChain);

            assertNotNull(SecurityContextHolder.getContext().getAuthentication());
            verify(filterChain).doFilter(request, response);
        }

        @Test
        @DisplayName("Should reject missing API key for topup")
        void doFilterInternal_Topup_MissingApiKey() throws ServletException, IOException {
            when(request.getRequestURI()).thenReturn("/api/users/topup");
            when(request.getHeader("X-API-Key")).thenReturn(null);

            apiKeyAuthFilter.doFilterInternal(request, response, filterChain);

            verify(response).setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            verify(filterChain, never()).doFilter(request, response);
        }

        @Test
        @DisplayName("Should reject invalid API key for topup")
        void doFilterInternal_Topup_InvalidApiKey() throws ServletException, IOException {
            when(request.getRequestURI()).thenReturn("/api/users/topup");
            when(request.getHeader("X-API-Key")).thenReturn("wrong-key");

            apiKeyAuthFilter.doFilterInternal(request, response, filterChain);

            verify(response).setStatus(HttpServletResponse.SC_FORBIDDEN);
            verify(filterChain, never()).doFilter(request, response);
        }
    }

    // ==================== PAYMENT ENDPOINT TESTS ====================
    @Nested
    @DisplayName("Payment Endpoint Tests")
    class PaymentEndpointTests {

        @Test
        @DisplayName("Should authenticate with valid API key for payment")
        void doFilterInternal_Payment_ValidApiKey() throws ServletException, IOException {
            when(request.getRequestURI()).thenReturn("/api/users/payment");
            when(request.getHeader("X-API-Key")).thenReturn(validApiKey);

            apiKeyAuthFilter.doFilterInternal(request, response, filterChain);

            assertNotNull(SecurityContextHolder.getContext().getAuthentication());
            verify(filterChain).doFilter(request, response);
        }

        @Test
        @DisplayName("Should reject missing API key for payment")
        void doFilterInternal_Payment_MissingApiKey() throws ServletException, IOException {
            when(request.getRequestURI()).thenReturn("/api/users/payment");
            when(request.getHeader("X-API-Key")).thenReturn(null);

            apiKeyAuthFilter.doFilterInternal(request, response, filterChain);

            verify(response).setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            verify(filterChain, never()).doFilter(request, response);
        }

        @Test
        @DisplayName("Should reject invalid API key for payment")
        void doFilterInternal_Payment_InvalidApiKey() throws ServletException, IOException {
            when(request.getRequestURI()).thenReturn("/api/users/payment");
            when(request.getHeader("X-API-Key")).thenReturn("bad-key");

            apiKeyAuthFilter.doFilterInternal(request, response, filterChain);

            verify(response).setStatus(HttpServletResponse.SC_FORBIDDEN);
            verify(filterChain, never()).doFilter(request, response);
        }
    }

    // ==================== AUTHENTICATION CONTEXT TESTS ====================
    @Nested
    @DisplayName("Authentication Context Tests")
    class AuthenticationContextTests {

        @Test
        @DisplayName("Should set correct principal for API key authentication")
        void doFilterInternal_SetsPrincipal() throws ServletException, IOException {
            when(request.getRequestURI()).thenReturn("/api/users/topup");
            when(request.getHeader("X-API-Key")).thenReturn(validApiKey);

            apiKeyAuthFilter.doFilterInternal(request, response, filterChain);

            assertEquals("API_SERVICE", 
                    SecurityContextHolder.getContext().getAuthentication().getPrincipal());
        }

        @Test
        @DisplayName("Should set correct authority for API key authentication")
        void doFilterInternal_SetsAuthority() throws ServletException, IOException {
            when(request.getRequestURI()).thenReturn("/api/users/topup");
            when(request.getHeader("X-API-Key")).thenReturn(validApiKey);

            apiKeyAuthFilter.doFilterInternal(request, response, filterChain);

            assertTrue(SecurityContextHolder.getContext().getAuthentication().getAuthorities()
                    .stream().anyMatch(a -> a.getAuthority().equals("ROLE_API_KEY")));
        }

        @Test
        @DisplayName("Should not set authentication for invalid key")
        void doFilterInternal_NoAuthForInvalidKey() throws ServletException, IOException {
            when(request.getRequestURI()).thenReturn("/api/users/topup");
            when(request.getHeader("X-API-Key")).thenReturn("invalid");

            apiKeyAuthFilter.doFilterInternal(request, response, filterChain);

            assertNull(SecurityContextHolder.getContext().getAuthentication());
        }
    }

    // ==================== ERROR RESPONSE TESTS ====================
    @Nested
    @DisplayName("Error Response Tests")
    class ErrorResponseTests {

        @Test
        @DisplayName("Should return 401 with correct message for missing API key")
        void doFilterInternal_MissingApiKey_CorrectResponse() throws ServletException, IOException {
            when(request.getRequestURI()).thenReturn("/api/users/topup");
            when(request.getHeader("X-API-Key")).thenReturn(null);

            apiKeyAuthFilter.doFilterInternal(request, response, filterChain);

            verify(response).setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            verify(response).setContentType("application/json");
            
            String responseContent = responseWriter.toString();
            assertTrue(responseContent.contains("401"));
            assertTrue(responseContent.contains("API Key is required"));
        }

        @Test
        @DisplayName("Should return 403 with correct message for invalid API key")
        void doFilterInternal_InvalidApiKey_CorrectResponse() throws ServletException, IOException {
            when(request.getRequestURI()).thenReturn("/api/users/topup");
            when(request.getHeader("X-API-Key")).thenReturn("invalid-key");

            apiKeyAuthFilter.doFilterInternal(request, response, filterChain);

            verify(response).setStatus(HttpServletResponse.SC_FORBIDDEN);
            verify(response).setContentType("application/json");
            
            String responseContent = responseWriter.toString();
            assertTrue(responseContent.contains("403"));
            assertTrue(responseContent.contains("Invalid API Key"));
        }
    }

    // ==================== PATH MATCHING TESTS ====================
    @Nested
    @DisplayName("Path Matching Tests")
    class PathMatchingTests {

        @Test
        @DisplayName("Should require API key for paths starting with /api/package/payment/confirm")
        void doFilterInternal_PaymentConfirmSubpath() throws ServletException, IOException {
            when(request.getRequestURI()).thenReturn("/api/package/payment/confirm/123");
            when(request.getHeader("X-API-Key")).thenReturn(validApiKey);

            apiKeyAuthFilter.doFilterInternal(request, response, filterChain);

            assertNotNull(SecurityContextHolder.getContext().getAuthentication());
            verify(filterChain).doFilter(request, response);
        }

        @Test
        @DisplayName("Should require API key for paths starting with /api/users/topup")
        void doFilterInternal_TopupSubpath() throws ServletException, IOException {
            when(request.getRequestURI()).thenReturn("/api/users/topup/batch");
            when(request.getHeader("X-API-Key")).thenReturn(validApiKey);

            apiKeyAuthFilter.doFilterInternal(request, response, filterChain);

            assertNotNull(SecurityContextHolder.getContext().getAuthentication());
        }

        @Test
        @DisplayName("Should require API key for paths starting with /api/users/payment")
        void doFilterInternal_PaymentSubpath() throws ServletException, IOException {
            when(request.getRequestURI()).thenReturn("/api/users/payment/process");
            when(request.getHeader("X-API-Key")).thenReturn(validApiKey);

            apiKeyAuthFilter.doFilterInternal(request, response, filterChain);

            assertNotNull(SecurityContextHolder.getContext().getAuthentication());
        }

        @Test
        @DisplayName("Should not require API key for similar but different paths")
        void doFilterInternal_SimilarPaths_NoApiKeyRequired() throws ServletException, IOException {
            // These paths don't start with the protected prefixes
            String[] nonProtectedPaths = {
                    "/api/packages/payment",
                    "/api/user/topup",
                    "/api/users/details"
            };

            for (String path : nonProtectedPaths) {
                when(request.getRequestURI()).thenReturn(path);

                apiKeyAuthFilter.doFilterInternal(request, response, filterChain);

                verify(filterChain, atLeastOnce()).doFilter(request, response);
            }
        }
    }
}
