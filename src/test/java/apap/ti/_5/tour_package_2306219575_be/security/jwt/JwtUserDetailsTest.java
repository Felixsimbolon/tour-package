package apap.ti._5.tour_package_2306219575_be.security.jwt;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("JwtUserDetails Tests")
class JwtUserDetailsTest {

    private JwtUserDetails jwtUserDetails;
    private UUID userId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        jwtUserDetails = new JwtUserDetails(
                userId,
                "testuser",
                "test@example.com",
                "Test User",
                "Customer"
        );
    }

    // ==================== CONSTRUCTOR AND GETTER TESTS ====================
    @Nested
    @DisplayName("Constructor and Getter Tests")
    class ConstructorAndGetterTests {

        @Test
        @DisplayName("Should create JwtUserDetails with all fields")
        void constructor_AllFields() {
            assertNotNull(jwtUserDetails);
            assertEquals(userId, jwtUserDetails.getId());
            assertEquals("testuser", jwtUserDetails.getUsername());
            assertEquals("test@example.com", jwtUserDetails.getEmail());
            assertEquals("Test User", jwtUserDetails.getName());
            assertEquals("Customer", jwtUserDetails.getRole());
        }

        @Test
        @DisplayName("Should return correct id")
        void getId_ReturnsCorrectId() {
            assertEquals(userId, jwtUserDetails.getId());
        }

        @Test
        @DisplayName("Should return correct username")
        void getUsername_ReturnsCorrectUsername() {
            assertEquals("testuser", jwtUserDetails.getUsername());
        }

        @Test
        @DisplayName("Should return correct email")
        void getEmail_ReturnsCorrectEmail() {
            assertEquals("test@example.com", jwtUserDetails.getEmail());
        }

        @Test
        @DisplayName("Should return correct name")
        void getName_ReturnsCorrectName() {
            assertEquals("Test User", jwtUserDetails.getName());
        }

        @Test
        @DisplayName("Should return correct role")
        void getRole_ReturnsCorrectRole() {
            assertEquals("Customer", jwtUserDetails.getRole());
        }

        @Test
        @DisplayName("Should create with different roles")
        void constructor_DifferentRoles() {
            JwtUserDetails superadmin = new JwtUserDetails(
                    UUID.randomUUID(), "admin", "admin@test.com", "Admin", "Superadmin"
            );
            assertEquals("Superadmin", superadmin.getRole());

            JwtUserDetails vendor = new JwtUserDetails(
                    UUID.randomUUID(), "vendor", "vendor@test.com", "Vendor", "Tour Package Vendor"
            );
            assertEquals("Tour Package Vendor", vendor.getRole());
        }
    }

    // ==================== USER DETAILS INTERFACE TESTS ====================
    @Nested
    @DisplayName("UserDetails Interface Tests")
    class UserDetailsInterfaceTests {

        @Test
        @DisplayName("getAuthorities should return role as authority")
        void getAuthorities_ReturnsRoleAsAuthority() {
            Collection<? extends GrantedAuthority> authorities = jwtUserDetails.getAuthorities();

            assertNotNull(authorities);
            assertEquals(1, authorities.size());
            
            GrantedAuthority authority = authorities.iterator().next();
            assertEquals("Customer", authority.getAuthority());
        }

        @Test
        @DisplayName("getAuthorities should return correct authority for Superadmin")
        void getAuthorities_SuperadminRole() {
            JwtUserDetails superadmin = new JwtUserDetails(
                    UUID.randomUUID(), "admin", "admin@test.com", "Admin", "Superadmin"
            );

            Collection<? extends GrantedAuthority> authorities = superadmin.getAuthorities();
            assertEquals("Superadmin", authorities.iterator().next().getAuthority());
        }

        @Test
        @DisplayName("getAuthorities should return correct authority for vendor roles")
        void getAuthorities_VendorRoles() {
            String[] vendorRoles = {
                    "Flight Airline",
                    "Accommodation Owner",
                    "Rental Vendor",
                    "Insurance Provider",
                    "Tour Package Vendor"
            };

            for (String role : vendorRoles) {
                JwtUserDetails vendor = new JwtUserDetails(
                        UUID.randomUUID(), "vendor", "vendor@test.com", "Vendor", role
                );
                assertEquals(role, vendor.getAuthorities().iterator().next().getAuthority());
            }
        }

        @Test
        @DisplayName("getPassword should return null")
        void getPassword_ReturnsNull() {
            assertNull(jwtUserDetails.getPassword());
        }

        @Test
        @DisplayName("isAccountNonExpired should return true")
        void isAccountNonExpired_ReturnsTrue() {
            assertTrue(jwtUserDetails.isAccountNonExpired());
        }

        @Test
        @DisplayName("isAccountNonLocked should return true")
        void isAccountNonLocked_ReturnsTrue() {
            assertTrue(jwtUserDetails.isAccountNonLocked());
        }

        @Test
        @DisplayName("isCredentialsNonExpired should return true")
        void isCredentialsNonExpired_ReturnsTrue() {
            assertTrue(jwtUserDetails.isCredentialsNonExpired());
        }

        @Test
        @DisplayName("isEnabled should return true")
        void isEnabled_ReturnsTrue() {
            assertTrue(jwtUserDetails.isEnabled());
        }
    }

    // ==================== EDGE CASE TESTS ====================
    @Nested
    @DisplayName("Edge Case Tests")
    class EdgeCaseTests {

        @Test
        @DisplayName("Should handle null values in constructor")
        void constructor_NullValues() {
            JwtUserDetails nullDetails = new JwtUserDetails(null, null, null, null, null);
            
            assertNull(nullDetails.getId());
            assertNull(nullDetails.getUsername());
            assertNull(nullDetails.getEmail());
            assertNull(nullDetails.getName());
            assertNull(nullDetails.getRole());
        }

        @Test
        @DisplayName("Should handle empty strings")
        void constructor_EmptyStrings() {
            JwtUserDetails emptyDetails = new JwtUserDetails(
                    userId, "", "", "", ""
            );

            assertEquals("", emptyDetails.getUsername());
            assertEquals("", emptyDetails.getEmail());
            assertEquals("", emptyDetails.getName());
            assertEquals("", emptyDetails.getRole());
        }

      

        @Test
        @DisplayName("Should handle special characters in fields")
        void constructor_SpecialCharacters() {
            JwtUserDetails specialChars = new JwtUserDetails(
                    userId,
                    "user@123",
                    "test+special@example.com",
                    "O'Brien-Smith",
                    "Tour Package Vendor"
            );

            assertEquals("user@123", specialChars.getUsername());
            assertEquals("test+special@example.com", specialChars.getEmail());
            assertEquals("O'Brien-Smith", specialChars.getName());
        }

        @Test
        @DisplayName("Should handle unicode characters")
        void constructor_UnicodeCharacters() {
            JwtUserDetails unicodeDetails = new JwtUserDetails(
                    userId,
                    "用户",
                    "test@example.com",
                    "日本語名前",
                    "Customer"
            );

            assertEquals("用户", unicodeDetails.getUsername());
            assertEquals("日本語名前", unicodeDetails.getName());
        }
    }

    // ==================== MULTIPLE INSTANCES TESTS ====================
    @Nested
    @DisplayName("Multiple Instances Tests")
    class MultipleInstancesTests {

        @Test
        @DisplayName("Different instances should have different UUIDs")
        void differentInstances_DifferentUUIDs() {
            UUID id1 = UUID.randomUUID();
            UUID id2 = UUID.randomUUID();

            JwtUserDetails user1 = new JwtUserDetails(id1, "user1", "user1@test.com", "User 1", "Customer");
            JwtUserDetails user2 = new JwtUserDetails(id2, "user2", "user2@test.com", "User 2", "Customer");

            assertNotEquals(user1.getId(), user2.getId());
            assertNotEquals(user1.getUsername(), user2.getUsername());
        }

        @Test
        @DisplayName("Same data should produce equivalent objects")
        void sameData_EquivalentObjects() {
            JwtUserDetails user1 = new JwtUserDetails(userId, "user", "user@test.com", "User", "Customer");
            JwtUserDetails user2 = new JwtUserDetails(userId, "user", "user@test.com", "User", "Customer");

            assertEquals(user1.getId(), user2.getId());
            assertEquals(user1.getUsername(), user2.getUsername());
            assertEquals(user1.getEmail(), user2.getEmail());
            assertEquals(user1.getName(), user2.getName());
            assertEquals(user1.getRole(), user2.getRole());
        }
    }
}
