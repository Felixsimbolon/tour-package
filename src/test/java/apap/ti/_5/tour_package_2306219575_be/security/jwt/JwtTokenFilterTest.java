package apap.ti._5.tour_package_2306219575_be.security.jwt;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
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
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.IOException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("JwtTokenFilter Tests")
class JwtTokenFilterTest {

    @Mock
    private JwtUtils jwtUtils;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    @InjectMocks
    private JwtTokenFilter jwtTokenFilter;

    private UUID testUserId;
    private String validToken;

    @BeforeEach
    void setUp() {
        testUserId = UUID.randomUUID();
        validToken = "valid.jwt.token";
        SecurityContextHolder.clearContext();
    }

    // ==================== COOKIE AUTHENTICATION TESTS ====================
    @Nested
    @DisplayName("Cookie Authentication Tests")
    class CookieAuthenticationTests {

        @Test
        @DisplayName("Should authenticate user from JWT cookie")
        void doFilterInternal_ValidCookie_Success() throws ServletException, IOException {
            Cookie jwtCookie = new Cookie("JWT_TOKEN", validToken);
            when(request.getCookies()).thenReturn(new Cookie[]{jwtCookie});
            when(request.getRequestURI()).thenReturn("/api/test");
            when(jwtUtils.validateJwtToken(validToken)).thenReturn(true);
            when(jwtUtils.getIdFromJwtToken(validToken)).thenReturn(testUserId.toString());
            when(jwtUtils.getUserNameFromJwtToken(validToken)).thenReturn("testuser");
            when(jwtUtils.getEmailFromJwtToken(validToken)).thenReturn("test@example.com");
            when(jwtUtils.getNameFromJwtToken(validToken)).thenReturn("Test User");
            when(jwtUtils.getRoleFromJwtToken(validToken)).thenReturn("Customer");

            jwtTokenFilter.doFilterInternal(request, response, filterChain);

            assertNotNull(SecurityContextHolder.getContext().getAuthentication());
            assertEquals("testuser", 
                    ((JwtUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal()).getUsername());
            verify(filterChain).doFilter(request, response);
        }

        @Test
        @DisplayName("Should skip authentication when no cookies present")
        void doFilterInternal_NoCookies() throws ServletException, IOException {
            when(request.getCookies()).thenReturn(null);
            when(request.getHeader("Authorization")).thenReturn(null);

            jwtTokenFilter.doFilterInternal(request, response, filterChain);

            assertNull(SecurityContextHolder.getContext().getAuthentication());
            verify(filterChain).doFilter(request, response);
        }

        @Test
        @DisplayName("Should skip JWT cookie with empty value")
        void doFilterInternal_EmptyCookieValue() throws ServletException, IOException {
            Cookie emptyCookie = new Cookie("JWT_TOKEN", "");
            when(request.getCookies()).thenReturn(new Cookie[]{emptyCookie});
            when(request.getHeader("Authorization")).thenReturn(null);

            jwtTokenFilter.doFilterInternal(request, response, filterChain);

            assertNull(SecurityContextHolder.getContext().getAuthentication());
            verify(filterChain).doFilter(request, response);
        }

        @Test
        @DisplayName("Should ignore non-JWT cookies")
        void doFilterInternal_OtherCookies() throws ServletException, IOException {
            Cookie otherCookie = new Cookie("OTHER_COOKIE", "somevalue");
            when(request.getCookies()).thenReturn(new Cookie[]{otherCookie});
            when(request.getHeader("Authorization")).thenReturn(null);

            jwtTokenFilter.doFilterInternal(request, response, filterChain);

            assertNull(SecurityContextHolder.getContext().getAuthentication());
            verify(filterChain).doFilter(request, response);
        }

        @Test
        @DisplayName("Should prioritize JWT cookie over other cookies")
        void doFilterInternal_MultipleCookies_PrioritizeJwt() throws ServletException, IOException {
            Cookie otherCookie = new Cookie("OTHER", "value");
            Cookie jwtCookie = new Cookie("JWT_TOKEN", validToken);
            when(request.getCookies()).thenReturn(new Cookie[]{otherCookie, jwtCookie});
            when(request.getRequestURI()).thenReturn("/api/test");
            when(jwtUtils.validateJwtToken(validToken)).thenReturn(true);
            when(jwtUtils.getIdFromJwtToken(validToken)).thenReturn(testUserId.toString());
            when(jwtUtils.getUserNameFromJwtToken(validToken)).thenReturn("testuser");
            when(jwtUtils.getEmailFromJwtToken(validToken)).thenReturn("test@example.com");
            when(jwtUtils.getNameFromJwtToken(validToken)).thenReturn("Test User");
            when(jwtUtils.getRoleFromJwtToken(validToken)).thenReturn("Customer");

            jwtTokenFilter.doFilterInternal(request, response, filterChain);

            assertNotNull(SecurityContextHolder.getContext().getAuthentication());
            verify(filterChain).doFilter(request, response);
        }
    }

    // ==================== AUTHORIZATION HEADER TESTS ====================
    @Nested
    @DisplayName("Authorization Header Tests")
    class AuthorizationHeaderTests {

        @Test
        @DisplayName("Should authenticate from Authorization header when no cookie")
        void doFilterInternal_AuthorizationHeader_Success() throws ServletException, IOException {
            when(request.getCookies()).thenReturn(null);
            when(request.getHeader("Authorization")).thenReturn("Bearer " + validToken);
            when(request.getRequestURI()).thenReturn("/api/test");
            when(jwtUtils.validateJwtToken(validToken)).thenReturn(true);
            when(jwtUtils.getIdFromJwtToken(validToken)).thenReturn(testUserId.toString());
            when(jwtUtils.getUserNameFromJwtToken(validToken)).thenReturn("testuser");
            when(jwtUtils.getEmailFromJwtToken(validToken)).thenReturn("test@example.com");
            when(jwtUtils.getNameFromJwtToken(validToken)).thenReturn("Test User");
            when(jwtUtils.getRoleFromJwtToken(validToken)).thenReturn("Customer");

            jwtTokenFilter.doFilterInternal(request, response, filterChain);

            assertNotNull(SecurityContextHolder.getContext().getAuthentication());
            verify(filterChain).doFilter(request, response);
        }

        @Test
        @DisplayName("Should ignore Authorization header without Bearer prefix")
        void doFilterInternal_AuthorizationHeaderWithoutBearer() throws ServletException, IOException {
            when(request.getCookies()).thenReturn(null);
            when(request.getHeader("Authorization")).thenReturn(validToken);

            jwtTokenFilter.doFilterInternal(request, response, filterChain);

            assertNull(SecurityContextHolder.getContext().getAuthentication());
            verify(filterChain).doFilter(request, response);
        }

        @Test
        @DisplayName("Should ignore empty Authorization header")
        void doFilterInternal_EmptyAuthorizationHeader() throws ServletException, IOException {
            when(request.getCookies()).thenReturn(null);
            when(request.getHeader("Authorization")).thenReturn("");

            jwtTokenFilter.doFilterInternal(request, response, filterChain);

            assertNull(SecurityContextHolder.getContext().getAuthentication());
            verify(filterChain).doFilter(request, response);
        }

        @Test
        @DisplayName("Should prioritize cookie over Authorization header")
        void doFilterInternal_CookiePriorityOverHeader() throws ServletException, IOException {
            String cookieToken = "cookie.jwt.token";
            String headerToken = "header.jwt.token";
            
            Cookie jwtCookie = new Cookie("JWT_TOKEN", cookieToken);
            when(request.getCookies()).thenReturn(new Cookie[]{jwtCookie});
            when(request.getHeader("Authorization")).thenReturn("Bearer " + headerToken);
            when(request.getRequestURI()).thenReturn("/api/test");
            when(jwtUtils.validateJwtToken(cookieToken)).thenReturn(true);
            when(jwtUtils.getIdFromJwtToken(cookieToken)).thenReturn(testUserId.toString());
            when(jwtUtils.getUserNameFromJwtToken(cookieToken)).thenReturn("cookieuser");
            when(jwtUtils.getEmailFromJwtToken(cookieToken)).thenReturn("cookie@example.com");
            when(jwtUtils.getNameFromJwtToken(cookieToken)).thenReturn("Cookie User");
            when(jwtUtils.getRoleFromJwtToken(cookieToken)).thenReturn("Customer");

            jwtTokenFilter.doFilterInternal(request, response, filterChain);

            // Should use cookie token, not header token
            verify(jwtUtils).validateJwtToken(cookieToken);
            verify(jwtUtils, never()).validateJwtToken(headerToken);
            assertEquals("cookieuser",
                    ((JwtUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal()).getUsername());
        }
    }

    // ==================== INVALID TOKEN TESTS ====================
    @Nested
    @DisplayName("Invalid Token Tests")
    class InvalidTokenTests {

        @Test
        @DisplayName("Should not authenticate with invalid token")
        void doFilterInternal_InvalidToken() throws ServletException, IOException {
            Cookie jwtCookie = new Cookie("JWT_TOKEN", "invalid.token");
            when(request.getCookies()).thenReturn(new Cookie[]{jwtCookie});
            when(request.getRequestURI()).thenReturn("/api/test");
            when(jwtUtils.validateJwtToken("invalid.token")).thenReturn(false);

            jwtTokenFilter.doFilterInternal(request, response, filterChain);

            assertNull(SecurityContextHolder.getContext().getAuthentication());
            verify(filterChain).doFilter(request, response);
        }

        @Test
        @DisplayName("Should clear context and continue on exception")
        void doFilterInternal_ExceptionDuringAuthentication() throws ServletException, IOException {
            Cookie jwtCookie = new Cookie("JWT_TOKEN", validToken);
            when(request.getCookies()).thenReturn(new Cookie[]{jwtCookie});
            when(jwtUtils.validateJwtToken(validToken)).thenReturn(true);
            when(jwtUtils.getIdFromJwtToken(validToken)).thenThrow(new RuntimeException("Parse error"));

            jwtTokenFilter.doFilterInternal(request, response, filterChain);

            assertNull(SecurityContextHolder.getContext().getAuthentication());
            verify(filterChain).doFilter(request, response);
        }

        @Test
        @DisplayName("Should handle invalid UUID in token")
        void doFilterInternal_InvalidUuidInToken() throws ServletException, IOException {
            Cookie jwtCookie = new Cookie("JWT_TOKEN", validToken);
            when(request.getCookies()).thenReturn(new Cookie[]{jwtCookie});
            when(jwtUtils.validateJwtToken(validToken)).thenReturn(true);
            when(jwtUtils.getIdFromJwtToken(validToken)).thenReturn("invalid-uuid");

            jwtTokenFilter.doFilterInternal(request, response, filterChain);

            // Should throw exception and clear context
            assertNull(SecurityContextHolder.getContext().getAuthentication());
            verify(filterChain).doFilter(request, response);
        }
    }

    // ==================== ROLE AUTHENTICATION TESTS ====================
    @Nested
    @DisplayName("Role Authentication Tests")
    class RoleAuthenticationTests {

        @Test
        @DisplayName("Should authenticate Superadmin role")
        void doFilterInternal_SuperadminRole() throws ServletException, IOException {
            Cookie jwtCookie = new Cookie("JWT_TOKEN", validToken);
            when(request.getCookies()).thenReturn(new Cookie[]{jwtCookie});
            when(request.getRequestURI()).thenReturn("/api/admin");
            when(jwtUtils.validateJwtToken(validToken)).thenReturn(true);
            when(jwtUtils.getIdFromJwtToken(validToken)).thenReturn(testUserId.toString());
            when(jwtUtils.getUserNameFromJwtToken(validToken)).thenReturn("admin");
            when(jwtUtils.getEmailFromJwtToken(validToken)).thenReturn("admin@example.com");
            when(jwtUtils.getNameFromJwtToken(validToken)).thenReturn("Admin User");
            when(jwtUtils.getRoleFromJwtToken(validToken)).thenReturn("Superadmin");

            jwtTokenFilter.doFilterInternal(request, response, filterChain);

            JwtUserDetails userDetails = (JwtUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            assertEquals("Superadmin", userDetails.getRole());
            assertTrue(userDetails.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("Superadmin")));
        }

        @Test
        @DisplayName("Should authenticate vendor roles")
        void doFilterInternal_VendorRoles() throws ServletException, IOException {
            String[] vendorRoles = {
                    "Flight Airline",
                    "Accommodation Owner",
                    "Rental Vendor",
                    "Insurance Provider",
                    "Tour Package Vendor"
            };

            for (String role : vendorRoles) {
                SecurityContextHolder.clearContext();
                
                Cookie jwtCookie = new Cookie("JWT_TOKEN", validToken);
                when(request.getCookies()).thenReturn(new Cookie[]{jwtCookie});
                when(request.getRequestURI()).thenReturn("/api/vendor");
                when(jwtUtils.validateJwtToken(validToken)).thenReturn(true);
                when(jwtUtils.getIdFromJwtToken(validToken)).thenReturn(testUserId.toString());
                when(jwtUtils.getUserNameFromJwtToken(validToken)).thenReturn("vendor");
                when(jwtUtils.getEmailFromJwtToken(validToken)).thenReturn("vendor@example.com");
                when(jwtUtils.getNameFromJwtToken(validToken)).thenReturn("Vendor User");
                when(jwtUtils.getRoleFromJwtToken(validToken)).thenReturn(role);

                jwtTokenFilter.doFilterInternal(request, response, filterChain);

                JwtUserDetails userDetails = (JwtUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
                assertEquals(role, userDetails.getRole());
            }
        }
    }

    // ==================== FILTER CHAIN TESTS ====================
    @Nested
    @DisplayName("Filter Chain Tests")
    class FilterChainTests {

        @Test
        @DisplayName("Should always continue filter chain on success")
        void doFilterInternal_AlwaysContinuesChain_OnSuccess() throws ServletException, IOException {
            Cookie jwtCookie = new Cookie("JWT_TOKEN", validToken);
            when(request.getCookies()).thenReturn(new Cookie[]{jwtCookie});
            when(request.getRequestURI()).thenReturn("/api/test");
            when(jwtUtils.validateJwtToken(validToken)).thenReturn(true);
            when(jwtUtils.getIdFromJwtToken(validToken)).thenReturn(testUserId.toString());
            when(jwtUtils.getUserNameFromJwtToken(validToken)).thenReturn("testuser");
            when(jwtUtils.getEmailFromJwtToken(validToken)).thenReturn("test@example.com");
            when(jwtUtils.getNameFromJwtToken(validToken)).thenReturn("Test User");
            when(jwtUtils.getRoleFromJwtToken(validToken)).thenReturn("Customer");

            jwtTokenFilter.doFilterInternal(request, response, filterChain);

            verify(filterChain, times(1)).doFilter(request, response);
        }

        @Test
        @DisplayName("Should always continue filter chain on failure")
        void doFilterInternal_AlwaysContinuesChain_OnFailure() throws ServletException, IOException {
            when(request.getCookies()).thenReturn(null);
            when(request.getHeader("Authorization")).thenReturn(null);

            jwtTokenFilter.doFilterInternal(request, response, filterChain);

            verify(filterChain, times(1)).doFilter(request, response);
        }

        @Test
        @DisplayName("Should continue filter chain even on exception")
        void doFilterInternal_ContinuesChain_OnException() throws ServletException, IOException {
            Cookie jwtCookie = new Cookie("JWT_TOKEN", validToken);
            when(request.getCookies()).thenReturn(new Cookie[]{jwtCookie});
            when(jwtUtils.validateJwtToken(validToken)).thenThrow(new RuntimeException("Validation error"));

            jwtTokenFilter.doFilterInternal(request, response, filterChain);

            verify(filterChain, times(1)).doFilter(request, response);
        }
    }
}
