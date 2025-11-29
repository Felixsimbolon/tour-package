package apap.ti._5.tour_package_2306219575_be.restservice;

import apap.ti._5.tour_package_2306219575_be.model.EndUser;
import apap.ti._5.tour_package_2306219575_be.model.Role;
import apap.ti._5.tour_package_2306219575_be.repository.RoleRepository;
import apap.ti._5.tour_package_2306219575_be.repository.UserDb;
import apap.ti._5.tour_package_2306219575_be.restdto.request.enduser.UpdateEndUserRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.request.security.LoginJwtRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.request.security.RegisterRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.enduser.UserResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.security.LoginJwtResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.security.RegisterResponseDTO;
import apap.ti._5.tour_package_2306219575_be.security.jwt.JwtUtils;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EndUserRestServiceImplTest {

    @Mock
    private UserDb endUserRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private JwtUtils jwtUtils;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private BCryptPasswordEncoder passwordEncoder;

    @Mock
    private Authentication authentication;

    @Mock
    private SecurityContext securityContext;

    @InjectMocks
    private EndUserRestServiceImpl endUserRestService;

    private Role customerRole;
    private Role vendorRole;
    private Role superadminRole;
    private EndUser testCustomer;
    private EndUser testVendor;
    private EndUser testSuperadmin;
    private UUID testCustomerId;
    private UUID testVendorId;
    private UUID testSuperadminId;

    @BeforeEach
    void setUp() {
        testCustomerId = UUID.randomUUID();
        testVendorId = UUID.randomUUID();
        testSuperadminId = UUID.randomUUID();

        // Setup roles
        customerRole = Role.builder().id(1L).roleName("Customer").build();
        vendorRole = Role.builder().id(2L).roleName("Tour Package Vendor").build();
        superadminRole = Role.builder().id(3L).roleName("Superadmin").build();

        // Setup users
        testCustomer = EndUser.builder()
                .id(testCustomerId)
                .username("customer1")
                .name("Customer One")
                .email("customer@test.com")
                .password("encodedPassword")
                .gender("Male")
                .role(customerRole)
                .saldo(100000L)
                .isDeleted(false)
                .createdAt(LocalDateTime.now())
                .build();

        testVendor = EndUser.builder()
                .id(testVendorId)
                .username("vendor1")
                .name("Vendor One")
                .email("vendor@test.com")
                .password("encodedPassword")
                .gender("Female")
                .role(vendorRole)
                .saldo(null)
                .isDeleted(false)
                .createdAt(LocalDateTime.now())
                .build();

        testSuperadmin = EndUser.builder()
                .id(testSuperadminId)
                .username("superadmin")
                .name("Super Admin")
                .email("superadmin@tourpackage.com")
                .password("encodedPassword")
                .gender("Other")
                .role(superadminRole)
                .saldo(null)
                .isDeleted(false)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    // ==================== REGISTER TESTS ====================
    @Nested
    @DisplayName("register Tests")
    class RegisterTests {

        @Test
        @DisplayName("Should register customer successfully")
        void register_Customer_Success() {
            RegisterRequestDTO request = new RegisterRequestDTO();
            request.setUsername("newcustomer");
            request.setName("New Customer");
            request.setEmail("newcustomer@test.com");
            request.setPassword("password123");
            request.setGender("Male");
            request.setRole("Customer");

            when(roleRepository.findByRoleName("Customer")).thenReturn(Optional.of(customerRole));
            when(endUserRepository.existsByUsernameNotDeleted("newcustomer")).thenReturn(false);
            when(endUserRepository.existsByEmailNotDeleted("newcustomer@test.com")).thenReturn(false);
            when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
            when(endUserRepository.save(any(EndUser.class))).thenAnswer(inv -> {
                EndUser user = inv.getArgument(0);
                user.setId(UUID.randomUUID());
                user.setCreatedAt(LocalDateTime.now());
                return user;
            });

            RegisterResponseDTO result = endUserRestService.register(request);

            assertNotNull(result);
            assertEquals("newcustomer", result.getUsername());
            assertEquals("New Customer", result.getName());
            assertEquals("newcustomer@test.com", result.getEmail());
            assertEquals("Customer", result.getRole());
            assertEquals(0L, result.getSaldo());
            verify(endUserRepository).save(any(EndUser.class));
        }

        @Test
        @DisplayName("Should register vendor successfully with null saldo")
        void register_Vendor_Success() {
            RegisterRequestDTO request = new RegisterRequestDTO();
            request.setUsername("newvendor");
            request.setName("New Vendor");
            request.setEmail("newvendor@test.com");
            request.setPassword("password123");
            request.setGender("Female");
            request.setRole("Tour Package Vendor");

            when(roleRepository.findByRoleName("Tour Package Vendor")).thenReturn(Optional.of(vendorRole));
            when(endUserRepository.existsByUsernameNotDeleted("newvendor")).thenReturn(false);
            when(endUserRepository.existsByEmailNotDeleted("newvendor@test.com")).thenReturn(false);
            when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
            when(endUserRepository.save(any(EndUser.class))).thenAnswer(inv -> {
                EndUser user = inv.getArgument(0);
                user.setId(UUID.randomUUID());
                user.setCreatedAt(LocalDateTime.now());
                return user;
            });

            RegisterResponseDTO result = endUserRestService.register(request);

            assertNotNull(result);
            assertEquals("Tour Package Vendor", result.getRole());
            assertNull(result.getSaldo());
        }

        @Test
        @DisplayName("Should throw exception when registering as Superadmin")
        void register_Superadmin_ThrowsException() {
            RegisterRequestDTO request = new RegisterRequestDTO();
            request.setUsername("newsuperadmin");
            request.setRole("Superadmin");

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> endUserRestService.register(request));
            assertTrue(ex.getMessage().contains("Cannot register as Superadmin"));
        }

        @Test
        @DisplayName("Should throw exception when username already exists")
        void register_DuplicateUsername_ThrowsException() {
            RegisterRequestDTO request = new RegisterRequestDTO();
            request.setUsername("customer1");
            request.setEmail("new@test.com");
            request.setRole("Customer");

            when(endUserRepository.existsByUsernameNotDeleted("customer1")).thenReturn(true);

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> endUserRestService.register(request));
            assertEquals("Username already exists", ex.getMessage());
        }

        @Test
        @DisplayName("Should throw exception when email already exists")
        void register_DuplicateEmail_ThrowsException() {
            RegisterRequestDTO request = new RegisterRequestDTO();
            request.setUsername("newuser");
            request.setEmail("customer@test.com");
            request.setRole("Customer");

            when(endUserRepository.existsByUsernameNotDeleted("newuser")).thenReturn(false);
            when(endUserRepository.existsByEmailNotDeleted("customer@test.com")).thenReturn(true);

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> endUserRestService.register(request));
            assertEquals("Email already exists", ex.getMessage());
        }

        @Test
        @DisplayName("Should throw exception when role is invalid")
        void register_InvalidRole_ThrowsException() {
            RegisterRequestDTO request = new RegisterRequestDTO();
            request.setUsername("newuser");
            request.setEmail("new@test.com");
            request.setRole("InvalidRole");

            when(endUserRepository.existsByUsernameNotDeleted("newuser")).thenReturn(false);
            when(endUserRepository.existsByEmailNotDeleted("new@test.com")).thenReturn(false);
            when(roleRepository.findByRoleName("InvalidRole")).thenReturn(Optional.empty());

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> endUserRestService.register(request));
            assertTrue(ex.getMessage().contains("Invalid role"));
        }
    }

    // ==================== LOGIN TESTS ====================
    @Nested
    @DisplayName("login Tests")
    class LoginTests {

        @Test
        @DisplayName("Should login successfully with valid credentials")
        void login_ValidCredentials_Success() {
            LoginJwtRequestDTO request = new LoginJwtRequestDTO();
            request.setEmail("customer@test.com");
            request.setPassword("password123");

            when(endUserRepository.findByEmailNotDeleted("customer@test.com"))
                    .thenReturn(Optional.of(testCustomer));
            when(passwordEncoder.matches("password123", "encodedPassword")).thenReturn(true);
            when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                    .thenReturn(authentication);
            when(jwtUtils.generateJwtToken(anyString(), anyString(), anyString(), anyString(), anyString()))
                    .thenReturn("jwt-token");

            LoginJwtResponseDTO result = endUserRestService.login(request);

            assertNotNull(result);
            assertEquals("jwt-token", result.getToken());
            assertEquals(testCustomerId, result.getId());
            assertEquals("customer1", result.getUsername());
            assertEquals("customer@test.com", result.getEmail());
            assertEquals("Customer", result.getRole());
            verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        }

        @Test
        @DisplayName("Should throw exception when user not found by email")
        void login_UserNotFound_ThrowsException() {
            LoginJwtRequestDTO request = new LoginJwtRequestDTO();
            request.setEmail("nonexistent@test.com");
            request.setPassword("password123");

            when(endUserRepository.findByEmailNotDeleted("nonexistent@test.com"))
                    .thenReturn(Optional.empty());

            UsernameNotFoundException ex = assertThrows(UsernameNotFoundException.class,
                    () -> endUserRestService.login(request));
            assertTrue(ex.getMessage().contains("Invalid credentials or user not found"));
        }

        @Test
        @DisplayName("Should throw exception when password is incorrect")
        void login_IncorrectPassword_ThrowsException() {
            LoginJwtRequestDTO request = new LoginJwtRequestDTO();
            request.setEmail("customer@test.com");
            request.setPassword("wrongpassword");

            when(endUserRepository.findByEmailNotDeleted("customer@test.com"))
                    .thenReturn(Optional.of(testCustomer));
            when(passwordEncoder.matches("wrongpassword", "encodedPassword")).thenReturn(false);

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> endUserRestService.login(request));
            assertTrue(ex.getMessage().contains("Invalid credentials or user not found"));
        }
    }

    // ==================== GET ALL END USERS TESTS ====================
    @Nested
    @DisplayName("getAllEndUsers Tests")
    class GetAllEndUsersTests {

        @Test
        @DisplayName("Should get all users without filter")
        void getAllEndUsers_NoFilter_Success() {
            List<EndUser> users = Arrays.asList(testCustomer, testVendor, testSuperadmin);
            when(endUserRepository.findAllNotDeleted()).thenReturn(users);

            List<UserResponseDTO> result = endUserRestService.getAllEndUsers(null);

            assertNotNull(result);
            assertEquals(3, result.size());
        }

        @Test
        @DisplayName("Should filter users by role")
        void getAllEndUsers_WithRoleFilter_Success() {
            List<EndUser> users = Arrays.asList(testCustomer, testVendor);
            when(roleRepository.findByRoleName("Customer")).thenReturn(Optional.of(customerRole));
            when(endUserRepository.findAllNotDeleted()).thenReturn(users);

            List<UserResponseDTO> result = endUserRestService.getAllEndUsers("Customer");

            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals("Customer", result.get(0).getRole());
        }

        @Test
        @DisplayName("Should throw exception when role filter is invalid")
        void getAllEndUsers_InvalidRole_ThrowsException() {
            when(roleRepository.findByRoleName("InvalidRole")).thenReturn(Optional.empty());

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> endUserRestService.getAllEndUsers("InvalidRole"));
            assertTrue(ex.getMessage().contains("Invalid role"));
        }

        @Test
        @DisplayName("Should return empty list when no users found")
        void getAllEndUsers_EmptyList_Success() {
            when(endUserRepository.findAllNotDeleted()).thenReturn(Collections.emptyList());

            List<UserResponseDTO> result = endUserRestService.getAllEndUsers(null);

            assertNotNull(result);
            assertTrue(result.isEmpty());
        }
    }

    // ==================== GET ALL CUSTOMERS TESTS ====================
    @Nested
    @DisplayName("getAllCustomers Tests")
    class GetAllCustomersTests {

        @Test
        @DisplayName("Should get all customers without search")
        void getAllCustomers_NoSearch_Success() {
            EndUser customer2 = EndUser.builder()
                    .id(UUID.randomUUID())
                    .username("customer2")
                    .name("Customer Two")
                    .email("customer2@test.com")
                    .role(customerRole)
                    .isDeleted(false)
                    .build();

            List<EndUser> users = Arrays.asList(testCustomer, customer2, testVendor);
            when(roleRepository.findByRoleName("Customer")).thenReturn(Optional.of(customerRole));
            when(endUserRepository.findAllNotDeleted()).thenReturn(users);

            List<UserResponseDTO> result = endUserRestService.getAllCustomers(null);

            assertNotNull(result);
            assertEquals(2, result.size());
        }

        @Test
        @DisplayName("Should search customers by name")
        void getAllCustomers_SearchByName_Success() {
            List<EndUser> users = Arrays.asList(testCustomer, testVendor);
            when(roleRepository.findByRoleName("Customer")).thenReturn(Optional.of(customerRole));
            when(endUserRepository.findAllNotDeleted()).thenReturn(users);

            List<UserResponseDTO> result = endUserRestService.getAllCustomers("Customer One");

            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals("Customer One", result.get(0).getName());
        }

        @Test
        @DisplayName("Should search customers by email")
        void getAllCustomers_SearchByEmail_Success() {
            List<EndUser> users = Arrays.asList(testCustomer);
            when(roleRepository.findByRoleName("Customer")).thenReturn(Optional.of(customerRole));
            when(endUserRepository.findAllNotDeleted()).thenReturn(users);

            List<UserResponseDTO> result = endUserRestService.getAllCustomers("customer@test");

            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals("customer@test.com", result.get(0).getEmail());
        }

        @Test
        @DisplayName("Should be case insensitive in search")
        void getAllCustomers_CaseInsensitiveSearch_Success() {
            List<EndUser> users = Arrays.asList(testCustomer);
            when(roleRepository.findByRoleName("Customer")).thenReturn(Optional.of(customerRole));
            when(endUserRepository.findAllNotDeleted()).thenReturn(users);

            List<UserResponseDTO> result = endUserRestService.getAllCustomers("CUSTOMER ONE");

            assertNotNull(result);
            assertEquals(1, result.size());
        }

        @Test
        @DisplayName("Should throw exception when Customer role not found")
        void getAllCustomers_CustomerRoleNotFound_ThrowsException() {
            when(roleRepository.findByRoleName("Customer")).thenReturn(Optional.empty());

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> endUserRestService.getAllCustomers(null));
            assertTrue(ex.getMessage().contains("Customer role not found"));
        }

        @Test
        @DisplayName("Should return empty list when no customers match search")
        void getAllCustomers_NoMatch_ReturnsEmpty() {
            List<EndUser> users = Arrays.asList(testCustomer);
            when(roleRepository.findByRoleName("Customer")).thenReturn(Optional.of(customerRole));
            when(endUserRepository.findAllNotDeleted()).thenReturn(users);

            List<UserResponseDTO> result = endUserRestService.getAllCustomers("NonExistent");

            assertNotNull(result);
            assertTrue(result.isEmpty());
        }
    }

    // ==================== GET USER DETAIL TESTS ====================
    @Nested
    @DisplayName("getUserDetail Tests")
    class GetUserDetailTests {

        @Test
        @DisplayName("Should find user by UUID")
        void getUserDetail_ByUUID_Success() {
            when(endUserRepository.findByIdNotDeleted(testCustomerId))
                    .thenReturn(Optional.of(testCustomer));

            UserResponseDTO result = endUserRestService.getUserDetail(testCustomerId.toString());

            assertNotNull(result);
            assertEquals(testCustomerId, result.getId());
            assertEquals("customer1", result.getUsername());
        }

        @Test
        @DisplayName("Should find user by username")
        void getUserDetail_ByUsername_Success() {
            lenient().when(endUserRepository.findByIdNotDeleted(any())).thenReturn(Optional.empty());
            when(endUserRepository.findByUsernameNotDeleted("customer1"))
                    .thenReturn(Optional.of(testCustomer));

            UserResponseDTO result = endUserRestService.getUserDetail("customer1");

            assertNotNull(result);
            assertEquals("customer1", result.getUsername());
        }

        @Test
        @DisplayName("Should find user by email")
        void getUserDetail_ByEmail_Success() {
            lenient().when(endUserRepository.findByIdNotDeleted(any())).thenReturn(Optional.empty());
            lenient().when(endUserRepository.findByUsernameNotDeleted("customer@test.com"))
                    .thenReturn(Optional.empty());
            when(endUserRepository.findByEmailNotDeleted("customer@test.com"))
                    .thenReturn(Optional.of(testCustomer));

            UserResponseDTO result = endUserRestService.getUserDetail("customer@test.com");

            assertNotNull(result);
            assertEquals("customer@test.com", result.getEmail());
        }

        @Test
        @DisplayName("Should throw exception when user not found")
        void getUserDetail_NotFound_ThrowsException() {
            lenient().when(endUserRepository.findByIdNotDeleted(any())).thenReturn(Optional.empty());
            lenient().when(endUserRepository.findByUsernameNotDeleted(anyString())).thenReturn(Optional.empty());
            when(endUserRepository.findByEmailNotDeleted(anyString())).thenReturn(Optional.empty());

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> endUserRestService.getUserDetail("nonexistent"));
            assertTrue(ex.getMessage().contains("User not found"));
        }
    }

    // ==================== UPDATE END USER TESTS ====================
    @Nested
    @DisplayName("updateEndUser Tests")
    class UpdateEndUserTests {

        @Test
        @DisplayName("Should update own user successfully")
        void updateEndUser_Self_Success() {
            UpdateEndUserRequestDTO request = new UpdateEndUserRequestDTO();
            request.setName("Updated Name");
            request.setEmail("newemail@test.com");

            when(endUserRepository.findByIdNotDeleted(testCustomerId))
                    .thenReturn(Optional.of(testCustomer));
            when(endUserRepository.existsByEmailNotDeleted("newemail@test.com")).thenReturn(false);
            when(endUserRepository.save(any(EndUser.class))).thenAnswer(inv -> inv.getArgument(0));

            UserResponseDTO result = endUserRestService.updateEndUser(
                    testCustomerId.toString(), request, "Customer", testCustomerId);

            assertNotNull(result);
            assertEquals("Updated Name", result.getName());
        }

        @Test
        @DisplayName("Should allow Superadmin to update any user")
        void updateEndUser_Superadmin_Success() {
            UpdateEndUserRequestDTO request = new UpdateEndUserRequestDTO();
            request.setName("Updated by Admin");
            request.setSaldo(500000L);

            when(endUserRepository.findByIdNotDeleted(testCustomerId))
                    .thenReturn(Optional.of(testCustomer));
            when(endUserRepository.save(any(EndUser.class))).thenAnswer(inv -> inv.getArgument(0));

            UserResponseDTO result = endUserRestService.updateEndUser(
                    testCustomerId.toString(), request, "Superadmin", testSuperadminId);

            assertNotNull(result);
            assertEquals("Updated by Admin", result.getName());
            assertEquals(500000L, result.getSaldo());
        }

        @Test
        @DisplayName("Should throw exception when non-Superadmin updates other user")
        void updateEndUser_NotAuthorized_ThrowsException() {
            UpdateEndUserRequestDTO request = new UpdateEndUserRequestDTO();
            request.setName("Unauthorized Update");

            when(endUserRepository.findByIdNotDeleted(testCustomerId))
                    .thenReturn(Optional.of(testCustomer));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> endUserRestService.updateEndUser(
                            testCustomerId.toString(), request, "Customer", testVendorId));
            assertTrue(ex.getMessage().contains("not authorized to update other users"));
        }

        @Test
        @DisplayName("Should throw exception when non-Superadmin tries to update saldo")
        void updateEndUser_NonSuperadminUpdatesSaldo_ThrowsException() {
            UpdateEndUserRequestDTO request = new UpdateEndUserRequestDTO();
            request.setSaldo(999999L);

            when(endUserRepository.findByIdNotDeleted(testCustomerId))
                    .thenReturn(Optional.of(testCustomer));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> endUserRestService.updateEndUser(
                            testCustomerId.toString(), request, "Customer", testCustomerId));
            assertTrue(ex.getMessage().contains("not authorized to update saldo"));
        }

        @Test
        @DisplayName("Should throw exception when updating to existing username")
        void updateEndUser_DuplicateUsername_ThrowsException() {
            UpdateEndUserRequestDTO request = new UpdateEndUserRequestDTO();
            request.setUsername("vendor1");

            when(endUserRepository.findByIdNotDeleted(testCustomerId))
                    .thenReturn(Optional.of(testCustomer));
            when(endUserRepository.existsByUsernameNotDeleted("vendor1")).thenReturn(true);

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> endUserRestService.updateEndUser(
                            testCustomerId.toString(), request, "Customer", testCustomerId));
            assertEquals("Username already exists", ex.getMessage());
        }

        @Test
        @DisplayName("Should throw exception when updating to existing email")
        void updateEndUser_DuplicateEmail_ThrowsException() {
            UpdateEndUserRequestDTO request = new UpdateEndUserRequestDTO();
            request.setEmail("vendor@test.com");

            when(endUserRepository.findByIdNotDeleted(testCustomerId))
                    .thenReturn(Optional.of(testCustomer));
            when(endUserRepository.existsByEmailNotDeleted("vendor@test.com")).thenReturn(true);

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> endUserRestService.updateEndUser(
                            testCustomerId.toString(), request, "Customer", testCustomerId));
            assertEquals("Email already exists", ex.getMessage());
        }

        @Test
        @DisplayName("Should update password when provided")
        void updateEndUser_UpdatePassword_Success() {
            UpdateEndUserRequestDTO request = new UpdateEndUserRequestDTO();
            request.setPassword("newpassword123");

            when(endUserRepository.findByIdNotDeleted(testCustomerId))
                    .thenReturn(Optional.of(testCustomer));
            when(passwordEncoder.encode("newpassword123")).thenReturn("newEncodedPassword");
            when(endUserRepository.save(any(EndUser.class))).thenAnswer(inv -> inv.getArgument(0));

            endUserRestService.updateEndUser(
                    testCustomerId.toString(), request, "Customer", testCustomerId);

            verify(passwordEncoder).encode("newpassword123");
        }

        @Test
        @DisplayName("Should not update password when empty")
        void updateEndUser_EmptyPassword_SkipsPasswordUpdate() {
            UpdateEndUserRequestDTO request = new UpdateEndUserRequestDTO();
            request.setPassword("");
            request.setName("Updated Name");

            when(endUserRepository.findByIdNotDeleted(testCustomerId))
                    .thenReturn(Optional.of(testCustomer));
            when(endUserRepository.save(any(EndUser.class))).thenAnswer(inv -> inv.getArgument(0));

            endUserRestService.updateEndUser(
                    testCustomerId.toString(), request, "Customer", testCustomerId);

            verify(passwordEncoder, never()).encode(anyString());
        }

        @Test
        @DisplayName("Should throw exception when user not found")
        void updateEndUser_UserNotFound_ThrowsException() {
            UpdateEndUserRequestDTO request = new UpdateEndUserRequestDTO();

            lenient().when(endUserRepository.findByIdNotDeleted(any())).thenReturn(Optional.empty());
            lenient().when(endUserRepository.findByUsernameNotDeleted(anyString())).thenReturn(Optional.empty());
            when(endUserRepository.findByEmailNotDeleted(anyString())).thenReturn(Optional.empty());

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> endUserRestService.updateEndUser(
                            "nonexistent", request, "Customer", testCustomerId));
            assertTrue(ex.getMessage().contains("User not found"));
        }
    }

    // ==================== TOPUP SALDO TESTS ====================
    @Nested
    @DisplayName("topupSaldo Tests")
    class TopupSaldoTests {

        @Test
        @DisplayName("Should topup saldo successfully for customer")
        void topupSaldo_Customer_Success() {
            when(endUserRepository.findByIdNotDeleted(testCustomerId))
                    .thenReturn(Optional.of(testCustomer));
            when(endUserRepository.save(any(EndUser.class))).thenAnswer(inv -> inv.getArgument(0));

            UserResponseDTO result = endUserRestService.topupSaldo(testCustomerId.toString(), 50000L);

            assertNotNull(result);
            assertEquals(150000L, result.getSaldo());
            verify(endUserRepository).save(any(EndUser.class));
        }

        @Test
        @DisplayName("Should initialize saldo to 0 if null before topup")
        void topupSaldo_NullSaldo_InitializesToZero() {
            testCustomer.setSaldo(null);
            when(endUserRepository.findByIdNotDeleted(testCustomerId))
                    .thenReturn(Optional.of(testCustomer));
            when(endUserRepository.save(any(EndUser.class))).thenAnswer(inv -> inv.getArgument(0));

            UserResponseDTO result = endUserRestService.topupSaldo(testCustomerId.toString(), 50000L);

            assertNotNull(result);
            assertEquals(50000L, result.getSaldo());
        }

        @Test
        @DisplayName("Should throw exception when user not found")
        void topupSaldo_UserNotFound_ThrowsException() {
            lenient().when(endUserRepository.findByIdNotDeleted(any())).thenReturn(Optional.empty());
            lenient().when(endUserRepository.findByUsernameNotDeleted(anyString())).thenReturn(Optional.empty());
            when(endUserRepository.findByEmailNotDeleted(anyString())).thenReturn(Optional.empty());

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> endUserRestService.topupSaldo("nonexistent", 50000L));
            assertTrue(ex.getMessage().contains("User not found"));
        }

        @Test
        @DisplayName("Should throw exception when user is not customer")
        void topupSaldo_NotCustomer_ThrowsException() {
            when(endUserRepository.findByIdNotDeleted(testVendorId))
                    .thenReturn(Optional.of(testVendor));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> endUserRestService.topupSaldo(testVendorId.toString(), 50000L));
            assertTrue(ex.getMessage().contains("Only customers can have saldo balance"));
        }

        @Test
        @DisplayName("Should find user by username for topup")
        void topupSaldo_ByUsername_Success() {
            lenient().when(endUserRepository.findByIdNotDeleted(any())).thenReturn(Optional.empty());
            when(endUserRepository.findByUsernameNotDeleted("customer1"))
                    .thenReturn(Optional.of(testCustomer));
            when(endUserRepository.save(any(EndUser.class))).thenAnswer(inv -> inv.getArgument(0));

            UserResponseDTO result = endUserRestService.topupSaldo("customer1", 25000L);

            assertNotNull(result);
            assertEquals(125000L, result.getSaldo());
        }

        @Test
        @DisplayName("Should find user by email for topup")
        void topupSaldo_ByEmail_Success() {
            lenient().when(endUserRepository.findByIdNotDeleted(any())).thenReturn(Optional.empty());
            lenient().when(endUserRepository.findByUsernameNotDeleted(anyString())).thenReturn(Optional.empty());
            when(endUserRepository.findByEmailNotDeleted("customer@test.com"))
                    .thenReturn(Optional.of(testCustomer));
            when(endUserRepository.save(any(EndUser.class))).thenAnswer(inv -> inv.getArgument(0));

            UserResponseDTO result = endUserRestService.topupSaldo("customer@test.com", 30000L);

            assertNotNull(result);
            assertEquals(130000L, result.getSaldo());
        }
    }

    // ==================== PAYMENT SALDO TESTS ====================
    @Nested
    @DisplayName("paymentSaldo Tests")
    class PaymentSaldoTests {

        @Test
        @DisplayName("Should deduct saldo successfully for customer")
        void paymentSaldo_Customer_Success() {
            when(endUserRepository.findByIdNotDeleted(testCustomerId))
                    .thenReturn(Optional.of(testCustomer));
            when(endUserRepository.save(any(EndUser.class))).thenAnswer(inv -> inv.getArgument(0));

            UserResponseDTO result = endUserRestService.paymentSaldo(testCustomerId.toString(), 30000L);

            assertNotNull(result);
            assertEquals(70000L, result.getSaldo());
            verify(endUserRepository).save(any(EndUser.class));
        }

        @Test
        @DisplayName("Should throw exception when insufficient balance")
        void paymentSaldo_InsufficientBalance_ThrowsException() {
            when(endUserRepository.findByIdNotDeleted(testCustomerId))
                    .thenReturn(Optional.of(testCustomer));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> endUserRestService.paymentSaldo(testCustomerId.toString(), 150000L));
            assertTrue(ex.getMessage().contains("Insufficient balance"));
        }

        @Test
        @DisplayName("Should throw exception when saldo is null")
        void paymentSaldo_NullSaldo_ThrowsException() {
            testCustomer.setSaldo(null);
            when(endUserRepository.findByIdNotDeleted(testCustomerId))
                    .thenReturn(Optional.of(testCustomer));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> endUserRestService.paymentSaldo(testCustomerId.toString(), 10000L));
            assertTrue(ex.getMessage().contains("Insufficient balance"));
        }

        @Test
        @DisplayName("Should throw exception when saldo becomes negative")
        void paymentSaldo_NegativeSaldo_ThrowsException() {
            testCustomer.setSaldo(-5000L);
            when(endUserRepository.findByIdNotDeleted(testCustomerId))
                    .thenReturn(Optional.of(testCustomer));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> endUserRestService.paymentSaldo(testCustomerId.toString(), 10000L));
            assertTrue(ex.getMessage().contains("Insufficient balance"));
        }

        @Test
        @DisplayName("Should throw exception when user not found")
        void paymentSaldo_UserNotFound_ThrowsException() {
            lenient().when(endUserRepository.findByIdNotDeleted(any())).thenReturn(Optional.empty());
            lenient().when(endUserRepository.findByUsernameNotDeleted(anyString())).thenReturn(Optional.empty());
            when(endUserRepository.findByEmailNotDeleted(anyString())).thenReturn(Optional.empty());

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> endUserRestService.paymentSaldo("nonexistent", 10000L));
            assertTrue(ex.getMessage().contains("User not found"));
        }

        @Test
        @DisplayName("Should throw exception when user is not customer")
        void paymentSaldo_NotCustomer_ThrowsException() {
            when(endUserRepository.findByIdNotDeleted(testVendorId))
                    .thenReturn(Optional.of(testVendor));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> endUserRestService.paymentSaldo(testVendorId.toString(), 10000L));
            assertTrue(ex.getMessage().contains("Only customers can have saldo balance"));
        }

        @Test
        @DisplayName("Should allow payment with exact balance")
        void paymentSaldo_ExactBalance_Success() {
            when(endUserRepository.findByIdNotDeleted(testCustomerId))
                    .thenReturn(Optional.of(testCustomer));
            when(endUserRepository.save(any(EndUser.class))).thenAnswer(inv -> inv.getArgument(0));

            UserResponseDTO result = endUserRestService.paymentSaldo(testCustomerId.toString(), 100000L);

            assertNotNull(result);
            assertEquals(0L, result.getSaldo());
        }
    }
    @Nested
    @DisplayName("initializeDefaultData Tests")
    class InitDefaultDataTests {

        @Test
        @DisplayName("Should initialize roles and superadmin when not exist")
        void initializeDefaultData_Success() {
            // Mock role repository to return empty for all roles
            lenient().when(roleRepository.findByRoleName(anyString())).thenReturn(Optional.empty());
            lenient().when(endUserRepository.findByUsername("superadmin")).thenReturn(null);
            lenient().when(passwordEncoder.encode("superadmin123")).thenReturn("encodedSuperadminPassword");
            lenient().when(roleRepository.save(any(Role.class))).thenAnswer(inv -> inv.getArgument(0));
            lenient().when(endUserRepository.save(any(EndUser.class))).thenAnswer(inv -> inv.getArgument(0));

            // Call @PostConstruct method manually
            endUserRestService.initializeDefaultData();

            // Verify roles were saved (7 roles)
            verify(roleRepository, atLeast(7)).save(any(Role.class));
            
            // Verify superadmin was created
            verify(endUserRepository, atLeastOnce()).save(any(EndUser.class));
        }

        @Test
        @DisplayName("Should skip initialization when roles already exist")
        void initializeDefaultData_SkipsWhenExists() {
            // Mock role repository to return existing roles
            when(roleRepository.findByRoleName(anyString())).thenReturn(Optional.of(customerRole));
            when(endUserRepository.findByUsername("superadmin")).thenReturn(testSuperadmin);

            endUserRestService.initializeDefaultData();

            // Verify roles were NOT saved
            verify(roleRepository, never()).save(any(Role.class));
            
            // Verify superadmin was NOT created
            verify(endUserRepository, never()).save(any(EndUser.class));
        }
    }

    // ==================== ADDITIONAL COVERAGE TESTS ====================
    @Nested
    @DisplayName("Additional Coverage Tests")
    class AdditionalCoverageTests {

        // ========== getAllEndUsers - Additional Tests ==========
        
        @Test
        @DisplayName("Should handle empty string roleFilter as null")
        void getAllEndUsers_EmptyStringFilter_TreatsAsNull() {
            List<EndUser> users = Arrays.asList(testCustomer, testVendor, testSuperadmin);
            when(endUserRepository.findAllNotDeleted()).thenReturn(users);

            List<UserResponseDTO> result = endUserRestService.getAllEndUsers("");

            assertNotNull(result);
            assertEquals(3, result.size()); // Should return all users
        }

        @Test
        @DisplayName("Should filter users by vendor role")
        void getAllEndUsers_FilterByVendorRole_Success() {
            List<EndUser> users = Arrays.asList(testCustomer, testVendor);
            when(roleRepository.findByRoleName("Tour Package Vendor")).thenReturn(Optional.of(vendorRole));
            when(endUserRepository.findAllNotDeleted()).thenReturn(users);

            List<UserResponseDTO> result = endUserRestService.getAllEndUsers("Tour Package Vendor");

            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals("Tour Package Vendor", result.get(0).getRole());
        }

        @Test
        @DisplayName("Should return empty list when role has no users")
        void getAllEndUsers_RoleWithNoUsers_ReturnsEmpty() {
            List<EndUser> users = Arrays.asList(testCustomer);
            Role insuranceRole = Role.builder().id(5L).roleName("Insurance Provider").build();
            
            when(roleRepository.findByRoleName("Insurance Provider")).thenReturn(Optional.of(insuranceRole));
            when(endUserRepository.findAllNotDeleted()).thenReturn(users);

            List<UserResponseDTO> result = endUserRestService.getAllEndUsers("Insurance Provider");

            assertNotNull(result);
            assertTrue(result.isEmpty());
        }

        // ========== getAllCustomers - Additional Tests ==========
        
        @Test
        @DisplayName("Should handle empty string search as null")
        void getAllCustomers_EmptyStringSearch_TreatsAsNull() {
            EndUser customer2 = EndUser.builder()
                    .id(UUID.randomUUID())
                    .username("customer2")
                    .name("Customer Two")
                    .email("customer2@test.com")
                    .role(customerRole)
                    .isDeleted(false)
                    .build();

            List<EndUser> users = Arrays.asList(testCustomer, customer2);
            when(roleRepository.findByRoleName("Customer")).thenReturn(Optional.of(customerRole));
            when(endUserRepository.findAllNotDeleted()).thenReturn(users);

            List<UserResponseDTO> result = endUserRestService.getAllCustomers("");

            assertNotNull(result);
            assertEquals(2, result.size()); // Should return all customers
        }

        @Test
        @DisplayName("Should search customers by partial name match")
        void getAllCustomers_PartialNameMatch_Success() {
            List<EndUser> users = Arrays.asList(testCustomer);
            when(roleRepository.findByRoleName("Customer")).thenReturn(Optional.of(customerRole));
            when(endUserRepository.findAllNotDeleted()).thenReturn(users);

            List<UserResponseDTO> result = endUserRestService.getAllCustomers("Custom");

            assertNotNull(result);
            assertEquals(1, result.size());
        }

        @Test
        @DisplayName("Should search customers by partial email match")
        void getAllCustomers_PartialEmailMatch_Success() {
            List<EndUser> users = Arrays.asList(testCustomer);
            when(roleRepository.findByRoleName("Customer")).thenReturn(Optional.of(customerRole));
            when(endUserRepository.findAllNotDeleted()).thenReturn(users);

            List<UserResponseDTO> result = endUserRestService.getAllCustomers("@test");

            assertNotNull(result);
            assertEquals(1, result.size());
        }

        // ========== getUserDetail - Additional Tests ==========

        @Test
        @DisplayName("Should handle invalid UUID format gracefully")
        void getUserDetail_InvalidUUID_TriesUsername() {
            when(endUserRepository.findByUsernameNotDeleted("not-a-uuid"))
                    .thenReturn(Optional.of(testCustomer));

            UserResponseDTO result = endUserRestService.getUserDetail("not-a-uuid");

            assertNotNull(result);
            assertEquals("customer1", result.getUsername());
        }

        @Test
        @DisplayName("Should prioritize UUID over username when valid UUID provided")
        void getUserDetail_ValidUUID_SkipsUsername() {
            when(endUserRepository.findByIdNotDeleted(testCustomerId))
                    .thenReturn(Optional.of(testCustomer));

            UserResponseDTO result = endUserRestService.getUserDetail(testCustomerId.toString());

            assertNotNull(result);
            verify(endUserRepository).findByIdNotDeleted(testCustomerId);
            verify(endUserRepository, never()).findByUsernameNotDeleted(anyString());
        }

        @Test
        @DisplayName("Should fallback to email when UUID and username not found")
        void getUserDetail_FallbackToEmail_Success() {
            String notUuid = "customer@test.com";
            lenient().when(endUserRepository.findByUsernameNotDeleted(notUuid))
                    .thenReturn(Optional.empty());
            when(endUserRepository.findByEmailNotDeleted(notUuid))
                    .thenReturn(Optional.of(testCustomer));

            UserResponseDTO result = endUserRestService.getUserDetail(notUuid);

            assertNotNull(result);
            assertEquals("customer@test.com", result.getEmail());
        }

        // ========== updateEndUser - Additional Partial Update Tests ==========

        @Test
        @DisplayName("Should update only username when provided")
        void updateEndUser_OnlyUsername_Success() {
            UpdateEndUserRequestDTO request = new UpdateEndUserRequestDTO();
            request.setUsername("newusername");

            when(endUserRepository.findByIdNotDeleted(testCustomerId))
                    .thenReturn(Optional.of(testCustomer));
            when(endUserRepository.existsByUsernameNotDeleted("newusername")).thenReturn(false);
            when(endUserRepository.save(any(EndUser.class))).thenAnswer(inv -> inv.getArgument(0));

            UserResponseDTO result = endUserRestService.updateEndUser(
                    testCustomerId.toString(), request, "Customer", testCustomerId);

            assertNotNull(result);
            assertEquals("newusername", result.getUsername());
        }

        @Test
        @DisplayName("Should not update username when same as current")
        void updateEndUser_SameUsername_NoValidation() {
            UpdateEndUserRequestDTO request = new UpdateEndUserRequestDTO();
            request.setUsername("customer1"); // Same as current

            when(endUserRepository.findByIdNotDeleted(testCustomerId))
                    .thenReturn(Optional.of(testCustomer));
            when(endUserRepository.save(any(EndUser.class))).thenAnswer(inv -> inv.getArgument(0));

            UserResponseDTO result = endUserRestService.updateEndUser(
                    testCustomerId.toString(), request, "Customer", testCustomerId);

            assertNotNull(result);
            verify(endUserRepository, never()).existsByUsernameNotDeleted("customer1");
        }

        @Test
        @DisplayName("Should not update email when same as current")
        void updateEndUser_SameEmail_NoValidation() {
            UpdateEndUserRequestDTO request = new UpdateEndUserRequestDTO();
            request.setEmail("customer@test.com"); // Same as current

            when(endUserRepository.findByIdNotDeleted(testCustomerId))
                    .thenReturn(Optional.of(testCustomer));
            when(endUserRepository.save(any(EndUser.class))).thenAnswer(inv -> inv.getArgument(0));

            UserResponseDTO result = endUserRestService.updateEndUser(
                    testCustomerId.toString(), request, "Customer", testCustomerId);

            assertNotNull(result);
            verify(endUserRepository, never()).existsByEmailNotDeleted("customer@test.com");
        }

        @Test
        @DisplayName("Should update only gender when provided")
        void updateEndUser_OnlyGender_Success() {
            UpdateEndUserRequestDTO request = new UpdateEndUserRequestDTO();
            request.setGender("Female");

            when(endUserRepository.findByIdNotDeleted(testCustomerId))
                    .thenReturn(Optional.of(testCustomer));
            when(endUserRepository.save(any(EndUser.class))).thenAnswer(inv -> inv.getArgument(0));

            UserResponseDTO result = endUserRestService.updateEndUser(
                    testCustomerId.toString(), request, "Customer", testCustomerId);

            assertNotNull(result);
            assertEquals("Female", result.getGender());
        }

        @Test
        @DisplayName("Should update multiple fields at once")
        void updateEndUser_MultipleFields_Success() {
            UpdateEndUserRequestDTO request = new UpdateEndUserRequestDTO();
            request.setName("New Name");
            request.setUsername("newusername");
            request.setEmail("newemail@test.com");
            request.setGender("Other");

            when(endUserRepository.findByIdNotDeleted(testCustomerId))
                    .thenReturn(Optional.of(testCustomer));
            when(endUserRepository.existsByUsernameNotDeleted("newusername")).thenReturn(false);
            when(endUserRepository.existsByEmailNotDeleted("newemail@test.com")).thenReturn(false);
            when(endUserRepository.save(any(EndUser.class))).thenAnswer(inv -> inv.getArgument(0));

            UserResponseDTO result = endUserRestService.updateEndUser(
                    testCustomerId.toString(), request, "Customer", testCustomerId);

            assertNotNull(result);
            assertEquals("New Name", result.getName());
            assertEquals("newusername", result.getUsername());
            assertEquals("newemail@test.com", result.getEmail());
            assertEquals("Other", result.getGender());
        }

        @Test
        @DisplayName("Should allow null password update")
        void updateEndUser_NullPassword_NoUpdate() {
            UpdateEndUserRequestDTO request = new UpdateEndUserRequestDTO();
            request.setPassword(null);
            request.setName("Updated Name");

            when(endUserRepository.findByIdNotDeleted(testCustomerId))
                    .thenReturn(Optional.of(testCustomer));
            when(endUserRepository.save(any(EndUser.class))).thenAnswer(inv -> inv.getArgument(0));

            endUserRestService.updateEndUser(
                    testCustomerId.toString(), request, "Customer", testCustomerId);

            verify(passwordEncoder, never()).encode(anyString());
        }

        @Test
        @DisplayName("Should update by username identifier")
        void updateEndUser_ByUsername_Success() {
            UpdateEndUserRequestDTO request = new UpdateEndUserRequestDTO();
            request.setName("Updated Name");

            lenient().when(endUserRepository.findByIdNotDeleted(any())).thenReturn(Optional.empty());
            when(endUserRepository.findByUsernameNotDeleted("customer1"))
                    .thenReturn(Optional.of(testCustomer));
            when(endUserRepository.save(any(EndUser.class))).thenAnswer(inv -> inv.getArgument(0));

            UserResponseDTO result = endUserRestService.updateEndUser(
                    "customer1", request, "Customer", testCustomerId);

            assertNotNull(result);
            assertEquals("Updated Name", result.getName());
        }

        @Test
        @DisplayName("Should update by email identifier")
        void updateEndUser_ByEmail_Success() {
            UpdateEndUserRequestDTO request = new UpdateEndUserRequestDTO();
            request.setName("Updated Name");

            lenient().when(endUserRepository.findByIdNotDeleted(any())).thenReturn(Optional.empty());
            lenient().when(endUserRepository.findByUsernameNotDeleted("customer@test.com"))
                    .thenReturn(Optional.empty());
            when(endUserRepository.findByEmailNotDeleted("customer@test.com"))
                    .thenReturn(Optional.of(testCustomer));
            when(endUserRepository.save(any(EndUser.class))).thenAnswer(inv -> inv.getArgument(0));

            UserResponseDTO result = endUserRestService.updateEndUser(
                    "customer@test.com", request, "Customer", testCustomerId);

            assertNotNull(result);
            assertEquals("Updated Name", result.getName());
        }

        @Test
        @DisplayName("Should allow Superadmin to update without saldo in request")
        void updateEndUser_SuperadminWithoutSaldo_Success() {
            UpdateEndUserRequestDTO request = new UpdateEndUserRequestDTO();
            request.setName("Updated by Admin");
            // No saldo in request

            when(endUserRepository.findByIdNotDeleted(testCustomerId))
                    .thenReturn(Optional.of(testCustomer));
            when(endUserRepository.save(any(EndUser.class))).thenAnswer(inv -> inv.getArgument(0));

            UserResponseDTO result = endUserRestService.updateEndUser(
                    testCustomerId.toString(), request, "Superadmin", testSuperadminId);

            assertNotNull(result);
            assertEquals("Updated by Admin", result.getName());
            assertEquals(100000L, result.getSaldo()); // Unchanged
        }

        // ========== topupSaldo - Additional Tests ==========

        @Test
        @DisplayName("Should handle large topup amount")
        void topupSaldo_LargeAmount_Success() {
            when(endUserRepository.findByIdNotDeleted(testCustomerId))
                    .thenReturn(Optional.of(testCustomer));
            when(endUserRepository.save(any(EndUser.class))).thenAnswer(inv -> inv.getArgument(0));

            UserResponseDTO result = endUserRestService.topupSaldo(testCustomerId.toString(), 10000000L);

            assertNotNull(result);
            assertEquals(10100000L, result.getSaldo());
        }

        @Test
        @DisplayName("Should topup saldo starting from 0")
        void topupSaldo_FromZero_Success() {
            testCustomer.setSaldo(0L);
            when(endUserRepository.findByIdNotDeleted(testCustomerId))
                    .thenReturn(Optional.of(testCustomer));
            when(endUserRepository.save(any(EndUser.class))).thenAnswer(inv -> inv.getArgument(0));

            UserResponseDTO result = endUserRestService.topupSaldo(testCustomerId.toString(), 100000L);

            assertNotNull(result);
            assertEquals(100000L, result.getSaldo());
        }

        // ========== paymentSaldo - Additional Tests ==========

        @Test
        @DisplayName("Should handle payment by username")
        void paymentSaldo_ByUsername_Success() {
            lenient().when(endUserRepository.findByIdNotDeleted(any())).thenReturn(Optional.empty());
            when(endUserRepository.findByUsernameNotDeleted("customer1"))
                    .thenReturn(Optional.of(testCustomer));
            when(endUserRepository.save(any(EndUser.class))).thenAnswer(inv -> inv.getArgument(0));

            UserResponseDTO result = endUserRestService.paymentSaldo("customer1", 20000L);

            assertNotNull(result);
            assertEquals(80000L, result.getSaldo());
        }

        @Test
        @DisplayName("Should handle payment by email")
        void paymentSaldo_ByEmail_Success() {
            lenient().when(endUserRepository.findByIdNotDeleted(any())).thenReturn(Optional.empty());
            lenient().when(endUserRepository.findByUsernameNotDeleted("customer@test.com"))
                    .thenReturn(Optional.empty());
            when(endUserRepository.findByEmailNotDeleted("customer@test.com"))
                    .thenReturn(Optional.of(testCustomer));
            when(endUserRepository.save(any(EndUser.class))).thenAnswer(inv -> inv.getArgument(0));

            UserResponseDTO result = endUserRestService.paymentSaldo("customer@test.com", 25000L);

            assertNotNull(result);
            assertEquals(75000L, result.getSaldo());
        }

        @Test
        @DisplayName("Should throw when payment amount equals zero balance")
        void paymentSaldo_ZeroBalance_ThrowsException() {
            testCustomer.setSaldo(0L);
            when(endUserRepository.findByIdNotDeleted(testCustomerId))
                    .thenReturn(Optional.of(testCustomer));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> endUserRestService.paymentSaldo(testCustomerId.toString(), 1000L));
            assertTrue(ex.getMessage().contains("Insufficient balance"));
        }

        @Test
        @DisplayName("Should throw when saldo is exactly negative")
        void paymentSaldo_ExactlyNegative_ThrowsException() {
            testCustomer.setSaldo(-1L);
            when(endUserRepository.findByIdNotDeleted(testCustomerId))
                    .thenReturn(Optional.of(testCustomer));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> endUserRestService.paymentSaldo(testCustomerId.toString(), 1000L));
            assertTrue(ex.getMessage().contains("Insufficient balance"));
        }

        // ========== findUserByIdentifier - Edge Cases ==========

        @Test
        @DisplayName("Should handle mixed case UUID search")
        void findUserByIdentifier_MixedCaseUUID_Success() {
            String mixedCaseUUID = testCustomerId.toString().toUpperCase();
            when(endUserRepository.findByIdNotDeleted(testCustomerId))
                    .thenReturn(Optional.of(testCustomer));

            UserResponseDTO result = endUserRestService.getUserDetail(mixedCaseUUID);

            assertNotNull(result);
        }

        // ========== convertToUserResponseDTO - Test Coverage ==========

        @Test
        @DisplayName("Should convert user with all fields populated")
        void convertToUserResponseDTO_AllFields_Success() {
            testCustomer.setUpdatedAt(LocalDateTime.now());
            
            when(endUserRepository.findByIdNotDeleted(testCustomerId))
                    .thenReturn(Optional.of(testCustomer));

            UserResponseDTO result = endUserRestService.getUserDetail(testCustomerId.toString());

            assertNotNull(result);
            assertNotNull(result.getId());
            assertNotNull(result.getUsername());
            assertNotNull(result.getName());
            assertNotNull(result.getEmail());
            assertNotNull(result.getGender());
            assertNotNull(result.getRole());
            assertNotNull(result.getSaldo());
            assertNotNull(result.getCreatedAt());
            assertNotNull(result.getUpdatedAt());
        }

        @Test
        @DisplayName("Should convert user with null updatedAt")
        void convertToUserResponseDTO_NullUpdatedAt_Success() {
            testCustomer.setUpdatedAt(null);
            
            when(endUserRepository.findByIdNotDeleted(testCustomerId))
                    .thenReturn(Optional.of(testCustomer));

            UserResponseDTO result = endUserRestService.getUserDetail(testCustomerId.toString());

            assertNotNull(result);
            assertNull(result.getUpdatedAt());
        }

        @Test
        @DisplayName("Should convert vendor with null saldo")
        void convertToUserResponseDTO_NullSaldo_Success() {
            when(endUserRepository.findByIdNotDeleted(testVendorId))
                    .thenReturn(Optional.of(testVendor));

            UserResponseDTO result = endUserRestService.getUserDetail(testVendorId.toString());

            assertNotNull(result);
            assertNull(result.getSaldo());
        }

        // ========== register - Additional Validations ==========

        @Test
        @DisplayName("Should register with case-insensitive Superadmin check")
        void register_SuperadminCaseInsensitive_ThrowsException() {
            RegisterRequestDTO request = new RegisterRequestDTO();
            request.setRole("SUPERADMIN");

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> endUserRestService.register(request));
            assertTrue(ex.getMessage().contains("Cannot register as Superadmin"));
        }

        @Test
        @DisplayName("Should register with lowercase superadmin role")
        void register_SuperadminLowercase_ThrowsException() {
            RegisterRequestDTO request = new RegisterRequestDTO();
            request.setRole("superadmin");

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> endUserRestService.register(request));
            assertTrue(ex.getMessage().contains("Cannot register as Superadmin"));
        }

        @Test
        @DisplayName("Should register Accommodation Owner successfully")
        void register_AccommodationOwner_Success() {
            Role accommodationRole = Role.builder().id(4L).roleName("Accommodation Owner").build();
            RegisterRequestDTO request = new RegisterRequestDTO();
            request.setUsername("accommodation1");
            request.setName("Accommodation Owner");
            request.setEmail("accommodation@test.com");
            request.setPassword("password123");
            request.setGender("Male");
            request.setRole("Accommodation Owner");

            when(roleRepository.findByRoleName("Accommodation Owner")).thenReturn(Optional.of(accommodationRole));
            when(endUserRepository.existsByUsernameNotDeleted("accommodation1")).thenReturn(false);
            when(endUserRepository.existsByEmailNotDeleted("accommodation@test.com")).thenReturn(false);
            when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
            when(endUserRepository.save(any(EndUser.class))).thenAnswer(inv -> {
                EndUser user = inv.getArgument(0);
                user.setId(UUID.randomUUID());
                user.setCreatedAt(LocalDateTime.now());
                return user;
            });

            RegisterResponseDTO result = endUserRestService.register(request);

            assertNotNull(result);
            assertEquals("Accommodation Owner", result.getRole());
            assertNull(result.getSaldo()); // Non-customer roles have null saldo
        }

        @Test
        @DisplayName("Should register Rental Vendor successfully")
        void register_RentalVendor_Success() {
            Role rentalRole = Role.builder().id(6L).roleName("Rental Vendor").build();
            RegisterRequestDTO request = new RegisterRequestDTO();
            request.setUsername("rental1");
            request.setName("Rental Vendor");
            request.setEmail("rental@test.com");
            request.setPassword("password123");
            request.setGender("Female");
            request.setRole("Rental Vendor");

            when(roleRepository.findByRoleName("Rental Vendor")).thenReturn(Optional.of(rentalRole));
            when(endUserRepository.existsByUsernameNotDeleted("rental1")).thenReturn(false);
            when(endUserRepository.existsByEmailNotDeleted("rental@test.com")).thenReturn(false);
            when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
            when(endUserRepository.save(any(EndUser.class))).thenAnswer(inv -> {
                EndUser user = inv.getArgument(0);
                user.setId(UUID.randomUUID());
                user.setCreatedAt(LocalDateTime.now());
                return user;
            });

            RegisterResponseDTO result = endUserRestService.register(request);

            assertNotNull(result);
            assertEquals("Rental Vendor", result.getRole());
            assertNull(result.getSaldo());
        }
    }

}