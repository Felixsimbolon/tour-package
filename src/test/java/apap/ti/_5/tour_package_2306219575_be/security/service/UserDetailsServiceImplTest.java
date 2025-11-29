package apap.ti._5.tour_package_2306219575_be.security.service;

import apap.ti._5.tour_package_2306219575_be.model.EndUser;
import apap.ti._5.tour_package_2306219575_be.model.Role;
import apap.ti._5.tour_package_2306219575_be.repository.UserDb;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Collection;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserDetailsServiceImpl Tests")
class UserDetailsServiceImplTest {

    @Mock
    private UserDb userDb;

    @InjectMocks
    private UserDetailsServiceImpl userDetailsService;

    private EndUser testUser;
    private Role testRole;
    private UUID userId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        
        testRole = new Role();
        testRole.setId(1L);
        testRole.setRoleName("Customer");

        testUser = new EndUser();
        testUser.setId(userId);
        testUser.setUsername("testuser");
        testUser.setPassword("encodedPassword123");
        testUser.setEmail("test@example.com");
        testUser.setName("Test User");
        testUser.setRole(testRole);
    }

    // ==================== LOAD USER BY USERNAME TESTS ====================
    @Nested
    @DisplayName("loadUserByUsername Tests")
    class LoadUserByUsernameTests {

        @Test
        @DisplayName("Should load user successfully")
        void loadUserByUsername_Success() {
            when(userDb.findByUsername("testuser")).thenReturn(testUser);

            UserDetails userDetails = userDetailsService.loadUserByUsername("testuser");

            assertNotNull(userDetails);
            assertEquals("testuser", userDetails.getUsername());
            assertEquals("encodedPassword123", userDetails.getPassword());
            verify(userDb, times(1)).findByUsername("testuser");
        }

        @Test
        @DisplayName("Should return correct authorities")
        void loadUserByUsername_CorrectAuthorities() {
            when(userDb.findByUsername("testuser")).thenReturn(testUser);

            UserDetails userDetails = userDetailsService.loadUserByUsername("testuser");

            Collection<? extends GrantedAuthority> authorities = userDetails.getAuthorities();
            assertNotNull(authorities);
            assertEquals(1, authorities.size());
            assertTrue(authorities.stream()
                    .anyMatch(a -> a.getAuthority().equals("Customer")));
        }

        @Test
        @DisplayName("Should load Superadmin user")
        void loadUserByUsername_Superadmin() {
            Role superadminRole = new Role();
            superadminRole.setId(2L);
            superadminRole.setRoleName("Superadmin");
            
            EndUser superadmin = new EndUser();
            superadmin.setId(UUID.randomUUID());
            superadmin.setUsername("admin");
            superadmin.setPassword("adminPassword");
            superadmin.setRole(superadminRole);

            when(userDb.findByUsername("admin")).thenReturn(superadmin);

            UserDetails userDetails = userDetailsService.loadUserByUsername("admin");

            assertEquals("admin", userDetails.getUsername());
            assertTrue(userDetails.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("Superadmin")));
        }

        @Test
        @DisplayName("Should load vendor users with correct roles")
        void loadUserByUsername_VendorRoles() {
            String[] vendorRoles = {
                    "Flight Airline",
                    "Accommodation Owner",
                    "Rental Vendor",
                    "Insurance Provider",
                    "Tour Package Vendor"
            };

            for (String roleName : vendorRoles) {
                Role vendorRole = new Role();
                vendorRole.setId(3L);
                vendorRole.setRoleName(roleName);

                EndUser vendor = new EndUser();
                vendor.setId(UUID.randomUUID());
                vendor.setUsername("vendor_" + roleName.replace(" ", "_").toLowerCase());
                vendor.setPassword("vendorPassword");
                vendor.setRole(vendorRole);

                when(userDb.findByUsername(vendor.getUsername())).thenReturn(vendor);

                UserDetails userDetails = userDetailsService.loadUserByUsername(vendor.getUsername());

                assertTrue(userDetails.getAuthorities().stream()
                        .anyMatch(a -> a.getAuthority().equals(roleName)));
            }
        }

        @Test
        @DisplayName("Should throw NullPointerException when user not found")
        void loadUserByUsername_UserNotFound() {
            when(userDb.findByUsername("nonexistent")).thenReturn(null);

            assertThrows(NullPointerException.class, () -> 
                    userDetailsService.loadUserByUsername("nonexistent"));
            
            verify(userDb, times(1)).findByUsername("nonexistent");
        }

        @Test
        @DisplayName("Should handle empty username")
        void loadUserByUsername_EmptyUsername() {
            when(userDb.findByUsername("")).thenReturn(null);

            assertThrows(NullPointerException.class, () -> 
                    userDetailsService.loadUserByUsername(""));
        }
    }

    // ==================== USER DETAILS PROPERTIES TESTS ====================
    @Nested
    @DisplayName("UserDetails Properties Tests")
    class UserDetailsPropertiesTests {

        @Test
        @DisplayName("Should have correct username property")
        void loadUserByUsername_UsernameProperty() {
            when(userDb.findByUsername("testuser")).thenReturn(testUser);

            UserDetails userDetails = userDetailsService.loadUserByUsername("testuser");

            assertEquals("testuser", userDetails.getUsername());
        }

        @Test
        @DisplayName("Should have correct password property")
        void loadUserByUsername_PasswordProperty() {
            when(userDb.findByUsername("testuser")).thenReturn(testUser);

            UserDetails userDetails = userDetailsService.loadUserByUsername("testuser");

            assertEquals("encodedPassword123", userDetails.getPassword());
        }

        @Test
        @DisplayName("Should have account non-expired by default")
        void loadUserByUsername_AccountNonExpired() {
            when(userDb.findByUsername("testuser")).thenReturn(testUser);

            UserDetails userDetails = userDetailsService.loadUserByUsername("testuser");

            assertTrue(userDetails.isAccountNonExpired());
        }

        @Test
        @DisplayName("Should have account non-locked by default")
        void loadUserByUsername_AccountNonLocked() {
            when(userDb.findByUsername("testuser")).thenReturn(testUser);

            UserDetails userDetails = userDetailsService.loadUserByUsername("testuser");

            assertTrue(userDetails.isAccountNonLocked());
        }

        @Test
        @DisplayName("Should have credentials non-expired by default")
        void loadUserByUsername_CredentialsNonExpired() {
            when(userDb.findByUsername("testuser")).thenReturn(testUser);

            UserDetails userDetails = userDetailsService.loadUserByUsername("testuser");

            assertTrue(userDetails.isCredentialsNonExpired());
        }

        @Test
        @DisplayName("Should be enabled by default")
        void loadUserByUsername_Enabled() {
            when(userDb.findByUsername("testuser")).thenReturn(testUser);

            UserDetails userDetails = userDetailsService.loadUserByUsername("testuser");

            assertTrue(userDetails.isEnabled());
        }
    }

    // ==================== EDGE CASE TESTS ====================
    @Nested
    @DisplayName("Edge Case Tests")
    class EdgeCaseTests {

        @Test
        @DisplayName("Should handle special characters in username")
        void loadUserByUsername_SpecialCharacters() {
            EndUser specialUser = new EndUser();
            specialUser.setId(UUID.randomUUID());
            specialUser.setUsername("user@domain.com");
            specialUser.setPassword("password");
            specialUser.setRole(testRole);

            when(userDb.findByUsername("user@domain.com")).thenReturn(specialUser);

            UserDetails userDetails = userDetailsService.loadUserByUsername("user@domain.com");

            assertEquals("user@domain.com", userDetails.getUsername());
        }

        @Test
        @DisplayName("Should handle unicode username")
        void loadUserByUsername_UnicodeUsername() {
            EndUser unicodeUser = new EndUser();
            unicodeUser.setId(UUID.randomUUID());
            unicodeUser.setUsername("用户");
            unicodeUser.setPassword("password");
            unicodeUser.setRole(testRole);

            when(userDb.findByUsername("用户")).thenReturn(unicodeUser);

            UserDetails userDetails = userDetailsService.loadUserByUsername("用户");

            assertEquals("用户", userDetails.getUsername());
        }

        @Test
        @DisplayName("Should handle long username")
        void loadUserByUsername_LongUsername() {
            String longUsername = "a".repeat(255);
            EndUser longUser = new EndUser();
            longUser.setId(UUID.randomUUID());
            longUser.setUsername(longUsername);
            longUser.setPassword("password");
            longUser.setRole(testRole);

            when(userDb.findByUsername(longUsername)).thenReturn(longUser);

            UserDetails userDetails = userDetailsService.loadUserByUsername(longUsername);

            assertEquals(longUsername, userDetails.getUsername());
        }

        @Test
        @DisplayName("Should handle user with complex password")
        void loadUserByUsername_ComplexPassword() {
            String complexPassword = "$2a$10$N9qo8uLOickgx2ZMRZoMye.IjqQBr.KjAoZoMyeiLzmZ";
            testUser.setPassword(complexPassword);

            when(userDb.findByUsername("testuser")).thenReturn(testUser);

            UserDetails userDetails = userDetailsService.loadUserByUsername("testuser");

            assertEquals(complexPassword, userDetails.getPassword());
        }
    }

    // ==================== REPOSITORY INTERACTION TESTS ====================
    @Nested
    @DisplayName("Repository Interaction Tests")
    class RepositoryInteractionTests {

        @Test
        @DisplayName("Should call repository with correct username")
        void loadUserByUsername_CallsRepositoryCorrectly() {
            when(userDb.findByUsername("testuser")).thenReturn(testUser);

            userDetailsService.loadUserByUsername("testuser");

            verify(userDb, times(1)).findByUsername("testuser");
        }

        @Test
        @DisplayName("Should only call repository once per request")
        void loadUserByUsername_SingleRepositoryCall() {
            when(userDb.findByUsername("testuser")).thenReturn(testUser);

            userDetailsService.loadUserByUsername("testuser");

            verify(userDb, times(1)).findByUsername(anyString());
        }

        @Test
        @DisplayName("Should handle repository returning different users")
        void loadUserByUsername_DifferentUsers() {
            EndUser user1 = new EndUser();
            user1.setUsername("user1");
            user1.setPassword("pass1");
            user1.setRole(testRole);

            EndUser user2 = new EndUser();
            user2.setUsername("user2");
            user2.setPassword("pass2");
            user2.setRole(testRole);

            when(userDb.findByUsername("user1")).thenReturn(user1);
            when(userDb.findByUsername("user2")).thenReturn(user2);

            UserDetails details1 = userDetailsService.loadUserByUsername("user1");
            UserDetails details2 = userDetailsService.loadUserByUsername("user2");

            assertEquals("user1", details1.getUsername());
            assertEquals("user2", details2.getUsername());
            assertNotEquals(details1.getUsername(), details2.getUsername());
        }
    }
}
