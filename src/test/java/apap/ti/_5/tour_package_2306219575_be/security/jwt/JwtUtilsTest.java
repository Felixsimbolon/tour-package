package apap.ti._5.tour_package_2306219575_be.security.jwt;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("JwtUtils Tests")
class JwtUtilsTest {

    @InjectMocks
    private JwtUtils jwtUtils;

    private String testSecret;
    private int testExpirationMs;
    private UUID testUserId;

    @BeforeEach
    void setUp() {
        // Use a secret key that's at least 256 bits (32 bytes) for HS256
        testSecret = "ThisIsAVerySecureSecretKeyForJWTTokenGeneration123456";
        testExpirationMs = 86400000; // 24 hours

        // Set values using reflection
        ReflectionTestUtils.setField(jwtUtils, "jwtSecret", testSecret);
        ReflectionTestUtils.setField(jwtUtils, "jwtExpirationMs", testExpirationMs);

        testUserId = UUID.randomUUID();
        
        // Clear security context before each test
        SecurityContextHolder.clearContext();
    }

    // ==================== GENERATE JWT TOKEN TESTS ====================
    @Nested
    @DisplayName("generateJwtToken Tests")
    class GenerateJwtTokenTests {

        @Test
        @DisplayName("Should generate valid JWT token")
        void generateJwtToken_Success() {
            String token = jwtUtils.generateJwtToken(
                    testUserId.toString(),
                    "testuser",
                    "test@example.com",
                    "Test User",
                    "Customer"
            );

            assertNotNull(token);
            assertFalse(token.isEmpty());
            assertTrue(token.split("\\.").length == 3); // JWT has 3 parts
        }

        @Test
        @DisplayName("Should generate different tokens for different users")
        void generateJwtToken_DifferentUsers() {
            String token1 = jwtUtils.generateJwtToken(
                    UUID.randomUUID().toString(),
                    "user1",
                    "user1@example.com",
                    "User One",
                    "Customer"
            );

            String token2 = jwtUtils.generateJwtToken(
                    UUID.randomUUID().toString(),
                    "user2",
                    "user2@example.com",
                    "User Two",
                    "Superadmin"
            );

            assertNotEquals(token1, token2);
        }

        @Test
        @DisplayName("Should generate token with all claims")
        void generateJwtToken_AllClaims() {
            String id = testUserId.toString();
            String username = "testuser";
            String email = "test@example.com";
            String name = "Test User";
            String role = "Customer";

            String token = jwtUtils.generateJwtToken(id, username, email, name, role);

            // Verify by extracting claims
            assertEquals(username, jwtUtils.getUserNameFromJwtToken(token));
            assertEquals(id, jwtUtils.getIdFromJwtToken(token));
            assertEquals(email, jwtUtils.getEmailFromJwtToken(token));
            assertEquals(name, jwtUtils.getNameFromJwtToken(token));
            assertEquals(role, jwtUtils.getRoleFromJwtToken(token));
        }

        @Test
        @DisplayName("Should generate token for vendor roles")
        void generateJwtToken_VendorRoles() {
            String[] vendorRoles = {
                    "Flight Airline",
                    "Accommodation Owner",
                    "Rental Vendor",
                    "Insurance Provider",
                    "Tour Package Vendor"
            };

            for (String role : vendorRoles) {
                String token = jwtUtils.generateJwtToken(
                        testUserId.toString(),
                        "vendor",
                        "vendor@example.com",
                        "Vendor Name",
                        role
                );

                assertNotNull(token);
                assertEquals(role, jwtUtils.getRoleFromJwtToken(token));
            }
        }
    }

    // ==================== GET CLAIMS FROM TOKEN TESTS ====================
    @Nested
    @DisplayName("Get Claims From Token Tests")
    class GetClaimsFromTokenTests {

        private String validToken;

        @BeforeEach
        void setUpToken() {
            validToken = jwtUtils.generateJwtToken(
                    testUserId.toString(),
                    "testuser",
                    "test@example.com",
                    "Test User",
                    "Customer"
            );
        }

        @Test
        @DisplayName("getUserNameFromJwtToken should return correct username")
        void getUserNameFromJwtToken_Success() {
            String username = jwtUtils.getUserNameFromJwtToken(validToken);
            assertEquals("testuser", username);
        }

        @Test
        @DisplayName("getIdFromJwtToken should return correct id")
        void getIdFromJwtToken_Success() {
            String id = jwtUtils.getIdFromJwtToken(validToken);
            assertEquals(testUserId.toString(), id);
        }

        @Test
        @DisplayName("getEmailFromJwtToken should return correct email")
        void getEmailFromJwtToken_Success() {
            String email = jwtUtils.getEmailFromJwtToken(validToken);
            assertEquals("test@example.com", email);
        }

        @Test
        @DisplayName("getNameFromJwtToken should return correct name")
        void getNameFromJwtToken_Success() {
            String name = jwtUtils.getNameFromJwtToken(validToken);
            assertEquals("Test User", name);
        }

        @Test
        @DisplayName("getRoleFromJwtToken should return correct role")
        void getRoleFromJwtToken_Success() {
            String role = jwtUtils.getRoleFromJwtToken(validToken);
            assertEquals("Customer", role);
        }

        @Test
        @DisplayName("Should handle special characters in claims")
        void getClaims_SpecialCharacters() {
            String tokenWithSpecialChars = jwtUtils.generateJwtToken(
                    testUserId.toString(),
                    "user@123",
                    "test+special@example.com",
                    "O'Brien-Smith Jr.",
                    "Tour Package Vendor"
            );

            assertEquals("user@123", jwtUtils.getUserNameFromJwtToken(tokenWithSpecialChars));
            assertEquals("test+special@example.com", jwtUtils.getEmailFromJwtToken(tokenWithSpecialChars));
            assertEquals("O'Brien-Smith Jr.", jwtUtils.getNameFromJwtToken(tokenWithSpecialChars));
        }
    }

    // ==================== VALIDATE JWT TOKEN TESTS ====================
    @Nested
    @DisplayName("validateJwtToken Tests")
    class ValidateJwtTokenTests {

        @Test
        @DisplayName("Should return true for valid token")
        void validateJwtToken_ValidToken() {
            String validToken = jwtUtils.generateJwtToken(
                    testUserId.toString(),
                    "testuser",
                    "test@example.com",
                    "Test User",
                    "Customer"
            );

            assertTrue(jwtUtils.validateJwtToken(validToken));
        }

        @Test
        @DisplayName("Should return false for invalid signature")
        void validateJwtToken_InvalidSignature() {
            String validToken = jwtUtils.generateJwtToken(
                    testUserId.toString(),
                    "testuser",
                    "test@example.com",
                    "Test User",
                    "Customer"
            );

            // Tamper with the token
            String tamperedToken = validToken.substring(0, validToken.length() - 5) + "XXXXX";

            assertFalse(jwtUtils.validateJwtToken(tamperedToken));
        }

        @Test
        @DisplayName("Should return false for malformed token")
        void validateJwtToken_MalformedToken() {
            assertFalse(jwtUtils.validateJwtToken("not.a.valid.jwt.token"));
            assertFalse(jwtUtils.validateJwtToken("malformed"));
            assertFalse(jwtUtils.validateJwtToken("a.b"));
        }

        @Test
        @DisplayName("Should return false for empty token")
        void validateJwtToken_EmptyToken() {
            assertFalse(jwtUtils.validateJwtToken(""));
        }

        @Test
        @DisplayName("Should return false for null-like token")
        void validateJwtToken_NullLikeToken() {
            assertFalse(jwtUtils.validateJwtToken("null"));
        }

        @Test
        @DisplayName("Should return false for expired token")
        void validateJwtToken_ExpiredToken() {
            // Set very short expiration
            ReflectionTestUtils.setField(jwtUtils, "jwtExpirationMs", 1); // 1 millisecond

            String expiredToken = jwtUtils.generateJwtToken(
                    testUserId.toString(),
                    "testuser",
                    "test@example.com",
                    "Test User",
                    "Customer"
            );

            // Wait for token to expire
            try {
                Thread.sleep(10);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            assertFalse(jwtUtils.validateJwtToken(expiredToken));

            // Reset expiration
            ReflectionTestUtils.setField(jwtUtils, "jwtExpirationMs", testExpirationMs);
        }

        @Test
        @DisplayName("Should return false for token with different secret")
        void validateJwtToken_DifferentSecret() {
            String validToken = jwtUtils.generateJwtToken(
                    testUserId.toString(),
                    "testuser",
                    "test@example.com",
                    "Test User",
                    "Customer"
            );

            // Change secret
            ReflectionTestUtils.setField(jwtUtils, "jwtSecret", 
                    "DifferentSecretKeyForTestingPurposesOnly12345678");

            assertFalse(jwtUtils.validateJwtToken(validToken));

            // Reset secret
            ReflectionTestUtils.setField(jwtUtils, "jwtSecret", testSecret);
        }
    }

    // ==================== GET CURRENT USERNAME TESTS ====================
    @Nested
    @DisplayName("getCurrentUsername Tests")
    class GetCurrentUsernameTests {

        @Test
        @DisplayName("Should return username when User is authenticated")
        void getCurrentUsername_WithUserAuthentication() {
            User user = new User("authenticatedUser", "password", Collections.emptyList());
            UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                    user, null, user.getAuthorities()
            );
            SecurityContextHolder.getContext().setAuthentication(auth);

            String username = jwtUtils.getCurrentUsername();
            assertEquals("authenticatedUser", username);
        }

        @Test
        @DisplayName("Should return null when no authentication")
        void getCurrentUsername_NoAuthentication() {
            SecurityContextHolder.clearContext();

            String username = jwtUtils.getCurrentUsername();
            assertNull(username);
        }

        @Test
        @DisplayName("Should return null when principal is not User type")
        void getCurrentUsername_NonUserPrincipal() {
            UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                    "stringPrincipal", null, Collections.emptyList()
            );
            SecurityContextHolder.getContext().setAuthentication(auth);

            String username = jwtUtils.getCurrentUsername();
            assertNull(username);
        }

        @Test
        @DisplayName("Should return null when principal is JwtUserDetails")
        void getCurrentUsername_JwtUserDetailsPrincipal() {
            JwtUserDetails jwtUserDetails = new JwtUserDetails(
                    testUserId, "jwtUser", "jwt@test.com", "JWT User", "Customer"
            );
            UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                    jwtUserDetails, null, jwtUserDetails.getAuthorities()
            );
            SecurityContextHolder.getContext().setAuthentication(auth);

            // getCurrentUsername specifically checks for User type, not JwtUserDetails
            String username = jwtUtils.getCurrentUsername();
            assertNull(username);
        }
    }

    // ==================== EDGE CASE TESTS ====================
    @Nested
    @DisplayName("Edge Case Tests")
    class EdgeCaseTests {

        @Test
        @DisplayName("Should handle unicode characters in claims")
        void generateAndValidate_UnicodeCharacters() {
            String token = jwtUtils.generateJwtToken(
                    testUserId.toString(),
                    "用户名",
                    "test@example.com",
                    "日本語の名前",
                    "Customer"
            );

            assertTrue(jwtUtils.validateJwtToken(token));
            assertEquals("用户名", jwtUtils.getUserNameFromJwtToken(token));
            assertEquals("日本語の名前", jwtUtils.getNameFromJwtToken(token));
        }

        @Test
        @DisplayName("Should handle long string values")
        void generateAndValidate_LongStrings() {
            String longName = "A".repeat(500);
            String token = jwtUtils.generateJwtToken(
                    testUserId.toString(),
                    "username",
                    "test@example.com",
                    longName,
                    "Customer"
            );

            assertTrue(jwtUtils.validateJwtToken(token));
            assertEquals(longName, jwtUtils.getNameFromJwtToken(token));
        }

       
    }
}
