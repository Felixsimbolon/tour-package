package apap.ti._5.tour_package_2306219575_be.restcontroller;

import apap.ti._5.tour_package_2306219575_be.restdto.request.enduser.SaldoUpdateRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.request.enduser.UpdateEndUserRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.BaseResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.enduser.UserResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restservice.EndUserRestService;
import apap.ti._5.tour_package_2306219575_be.security.jwt.JwtUserDetails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.BindingResult;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EndUserRestControllerTest {

    @Mock
    private EndUserRestService endUserRestService;

    @Mock
    private BindingResult bindingResult;

    @InjectMocks
    private EndUserRestController endUserRestController;

    private UserResponseDTO userResponse;
    private UpdateEndUserRequestDTO updateRequest;
    private SaldoUpdateRequestDTO saldoRequest;
    private UUID userId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();

        userResponse = UserResponseDTO.builder()
                .id(userId)
                .username("testuser")
                .name("Test User")
                .email("test@example.com")
                .gender("Male")
                .role("Customer")
                .saldo(100000L)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        updateRequest = new UpdateEndUserRequestDTO();
        updateRequest.setUsername("updateduser");
        updateRequest.setName("Updated User");
        updateRequest.setEmail("updated@example.com");
        updateRequest.setPassword("newpassword");
        updateRequest.setGender("Female");
        updateRequest.setSaldo(200000L);

        saldoRequest = new SaldoUpdateRequestDTO();
        saldoRequest.setUserId(userId.toString());
        saldoRequest.setAmount(50000L);
    }

    private void setSecurityContext(String role, UUID id) {
        JwtUserDetails userDetails = new JwtUserDetails(
                id,
                "testuser",
                "test@example.com",
                "Test User",
                role
        );
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                userDetails,
                null,
                userDetails.getAuthorities()
        );
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    // ==================== GET ALL END USERS TESTS ====================
    @Nested
    @DisplayName("getAllEndUsers Tests")
    class GetAllEndUsersTests {

        @Test
        @DisplayName("Should get all users successfully without role filter")
        void getAllEndUsers_Success() {
            List<UserResponseDTO> users = Arrays.asList(userResponse);
            when(endUserRestService.getAllEndUsers(null)).thenReturn(users);

            ResponseEntity<BaseResponseDTO<List<UserResponseDTO>>> response = 
                    endUserRestController.getAllEndUsers(null);

            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(HttpStatus.OK.value(), response.getBody().getStatus());
            assertEquals("Successfully retrieved all users", response.getBody().getMessage());
            assertEquals(1, response.getBody().getData().size());

            verify(endUserRestService, times(1)).getAllEndUsers(null);
        }

        @Test
        @DisplayName("Should get all users with role filter successfully")
        void getAllEndUsers_WithRoleFilter() {
            List<UserResponseDTO> users = Arrays.asList(userResponse);
            when(endUserRestService.getAllEndUsers("Customer")).thenReturn(users);

            ResponseEntity<BaseResponseDTO<List<UserResponseDTO>>> response = 
                    endUserRestController.getAllEndUsers("Customer");

            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals("Successfully retrieved all users with role: Customer", response.getBody().getMessage());

            verify(endUserRestService, times(1)).getAllEndUsers("Customer");
        }

        @Test
        @DisplayName("Should return BAD_REQUEST when IllegalArgumentException")
        void getAllEndUsers_IllegalArgumentException() {
            when(endUserRestService.getAllEndUsers("InvalidRole"))
                    .thenThrow(new IllegalArgumentException("Invalid role"));

            ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                    endUserRestController.getAllEndUsers("InvalidRole"));

            assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
            assertTrue(exception.getReason().contains("Invalid role"));

            verify(endUserRestService, times(1)).getAllEndUsers("InvalidRole");
        }

        @Test
        @DisplayName("Should return INTERNAL_SERVER_ERROR when exception occurs")
        void getAllEndUsers_InternalServerError() {
            when(endUserRestService.getAllEndUsers(null))
                    .thenThrow(new RuntimeException("Database error"));

            ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                    endUserRestController.getAllEndUsers(null));

            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, exception.getStatusCode());
            assertTrue(exception.getReason().contains("Database error"));

            verify(endUserRestService, times(1)).getAllEndUsers(null);
        }
    }

    // ==================== GET USER DETAIL TESTS ====================
    @Nested
    @DisplayName("getUserDetail Tests")
    class GetUserDetailTests {

        @Test
        @DisplayName("Should get user detail successfully")
        void getUserDetail_Success() {
            when(endUserRestService.getUserDetail(userId.toString())).thenReturn(userResponse);

            ResponseEntity<BaseResponseDTO<UserResponseDTO>> response = 
                    endUserRestController.getUserDetail(userId.toString());

            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals("Successfully retrieved user detail", response.getBody().getMessage());
            assertEquals("testuser", response.getBody().getData().getUsername());

            verify(endUserRestService, times(1)).getUserDetail(userId.toString());
        }

        @Test
        @DisplayName("Should get user detail by username")
        void getUserDetail_ByUsername() {
            when(endUserRestService.getUserDetail("testuser")).thenReturn(userResponse);

            ResponseEntity<BaseResponseDTO<UserResponseDTO>> response = 
                    endUserRestController.getUserDetail("testuser");

            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());

            verify(endUserRestService, times(1)).getUserDetail("testuser");
        }

        @Test
        @DisplayName("Should get user detail by email")
        void getUserDetail_ByEmail() {
            when(endUserRestService.getUserDetail("test@example.com")).thenReturn(userResponse);

            ResponseEntity<BaseResponseDTO<UserResponseDTO>> response = 
                    endUserRestController.getUserDetail("test@example.com");

            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());

            verify(endUserRestService, times(1)).getUserDetail("test@example.com");
        }

        @Test
        @DisplayName("Should return NOT_FOUND when user not found")
        void getUserDetail_NotFound() {
            when(endUserRestService.getUserDetail("nonexistent"))
                    .thenThrow(new IllegalArgumentException("User not found"));

            ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                    endUserRestController.getUserDetail("nonexistent"));

            assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
            assertTrue(exception.getReason().contains("User not found"));

            verify(endUserRestService, times(1)).getUserDetail("nonexistent");
        }

        @Test
        @DisplayName("Should return INTERNAL_SERVER_ERROR when exception occurs")
        void getUserDetail_InternalServerError() {
            when(endUserRestService.getUserDetail(anyString()))
                    .thenThrow(new RuntimeException("Database error"));

            ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                    endUserRestController.getUserDetail("testuser"));

            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, exception.getStatusCode());
            assertTrue(exception.getReason().contains("Database error"));

            verify(endUserRestService, times(1)).getUserDetail("testuser");
        }
    }

    // ==================== GET ALL CUSTOMERS TESTS ====================
    @Nested
    @DisplayName("getAllCustomers Tests")
    class GetAllCustomersTests {

        @Test
        @DisplayName("Should get all customers successfully")
        void getAllCustomers_Success() {
            List<UserResponseDTO> customers = Arrays.asList(userResponse);
            when(endUserRestService.getAllCustomers(null)).thenReturn(customers);

            ResponseEntity<BaseResponseDTO<List<UserResponseDTO>>> response = 
                    endUserRestController.getAllCustomers(null);

            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals("Successfully retrieved all customers", response.getBody().getMessage());

            verify(endUserRestService, times(1)).getAllCustomers(null);
        }

        @Test
        @DisplayName("Should get all customers with search filter")
        void getAllCustomers_WithSearch() {
            List<UserResponseDTO> customers = Arrays.asList(userResponse);
            when(endUserRestService.getAllCustomers("test")).thenReturn(customers);

            ResponseEntity<BaseResponseDTO<List<UserResponseDTO>>> response = 
                    endUserRestController.getAllCustomers("test");

            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals("Successfully retrieved customers matching search: test", response.getBody().getMessage());

            verify(endUserRestService, times(1)).getAllCustomers("test");
        }

        @Test
        @DisplayName("Should return BAD_REQUEST when IllegalArgumentException")
        void getAllCustomers_IllegalArgumentException() {
            when(endUserRestService.getAllCustomers("invalid"))
                    .thenThrow(new IllegalArgumentException("Invalid search"));

            ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                    endUserRestController.getAllCustomers("invalid"));

            assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
            assertTrue(exception.getReason().contains("Invalid search"));

            verify(endUserRestService, times(1)).getAllCustomers("invalid");
        }

        @Test
        @DisplayName("Should return INTERNAL_SERVER_ERROR when exception occurs")
        void getAllCustomers_InternalServerError() {
            when(endUserRestService.getAllCustomers(null))
                    .thenThrow(new RuntimeException("Database error"));

            ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                    endUserRestController.getAllCustomers(null));

            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, exception.getStatusCode());
            assertTrue(exception.getReason().contains("Database error"));

            verify(endUserRestService, times(1)).getAllCustomers(null);
        }
    }

    // ==================== UPDATE END USER TESTS ====================
    @Nested
    @DisplayName("updateEndUser Tests")
    class UpdateEndUserTests {

        @BeforeEach
        void setUpAuth() {
            setSecurityContext("Customer", userId);
        }

        @Test
        @DisplayName("Should update user successfully")
        void updateEndUser_Success() {
            when(bindingResult.hasErrors()).thenReturn(false);
            when(endUserRestService.updateEndUser(
                    eq(userId.toString()),
                    any(UpdateEndUserRequestDTO.class),
                    eq("Customer"),
                    eq(userId)))
                    .thenReturn(userResponse);

            ResponseEntity<BaseResponseDTO<UserResponseDTO>> response = 
                    endUserRestController.updateEndUser(userId.toString(), updateRequest, bindingResult);

            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals("EndUser berhasil diperbarui", response.getBody().getMessage());

            verify(endUserRestService, times(1)).updateEndUser(
                    eq(userId.toString()),
                    any(UpdateEndUserRequestDTO.class),
                    eq("Customer"),
                    eq(userId));
        }

        @Test
        @DisplayName("Should return BAD_REQUEST when validation fails")
        void updateEndUser_ValidationError() {
            when(bindingResult.hasErrors()).thenReturn(true);
            org.springframework.validation.ObjectError error = 
                    new org.springframework.validation.ObjectError("updateRequest", "Validation failed");
            when(bindingResult.getAllErrors()).thenReturn(java.util.Collections.singletonList(error));

            ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                    endUserRestController.updateEndUser(userId.toString(), updateRequest, bindingResult));

            assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
            verify(endUserRestService, never()).updateEndUser(anyString(), any(), anyString(), any());
        }

        @Test
        @DisplayName("Should update user as Superadmin")
        void updateEndUser_AsSuperadmin() {
            UUID superadminId = UUID.randomUUID();
            setSecurityContext("Superadmin", superadminId);

            when(bindingResult.hasErrors()).thenReturn(false);
            when(endUserRestService.updateEndUser(
                    eq(userId.toString()),
                    any(UpdateEndUserRequestDTO.class),
                    eq("Superadmin"),
                    eq(superadminId)))
                    .thenReturn(userResponse);

            ResponseEntity<BaseResponseDTO<UserResponseDTO>> response = 
                    endUserRestController.updateEndUser(userId.toString(), updateRequest, bindingResult);

            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());

            verify(endUserRestService, times(1)).updateEndUser(
                    eq(userId.toString()),
                    any(UpdateEndUserRequestDTO.class),
                    eq("Superadmin"),
                    eq(superadminId));
        }

        @Test
        @DisplayName("Should return BAD_REQUEST when not authorized")
        void updateEndUser_NotAuthorized() {
            when(bindingResult.hasErrors()).thenReturn(false);
            when(endUserRestService.updateEndUser(
                    anyString(),
                    any(UpdateEndUserRequestDTO.class),
                    anyString(),
                    any(UUID.class)))
                    .thenThrow(new IllegalArgumentException("Not authorized"));

            ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                    endUserRestController.updateEndUser(UUID.randomUUID().toString(), updateRequest, bindingResult));

            assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
            assertTrue(exception.getReason().contains("Not authorized"));
        }

        @Test
        @DisplayName("Should return BAD_REQUEST when user not found")
        void updateEndUser_UserNotFound() {
            when(bindingResult.hasErrors()).thenReturn(false);
            when(endUserRestService.updateEndUser(
                    anyString(),
                    any(UpdateEndUserRequestDTO.class),
                    anyString(),
                    any(UUID.class)))
                    .thenThrow(new IllegalArgumentException("User not found"));

            ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                    endUserRestController.updateEndUser("nonexistent", updateRequest, bindingResult));

            assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
            assertTrue(exception.getReason().contains("User not found"));
        }

        @Test
        @DisplayName("Should return INTERNAL_SERVER_ERROR when exception occurs")
        void updateEndUser_InternalServerError() {
            when(bindingResult.hasErrors()).thenReturn(false);
            when(endUserRestService.updateEndUser(
                    anyString(),
                    any(UpdateEndUserRequestDTO.class),
                    anyString(),
                    any(UUID.class)))
                    .thenThrow(new RuntimeException("Database error"));

            ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                    endUserRestController.updateEndUser(userId.toString(), updateRequest, bindingResult));

            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, exception.getStatusCode());
            assertTrue(exception.getReason().contains("Database error"));
        }
    }

    // ==================== TOPUP SALDO TESTS ====================
    @Nested
    @DisplayName("topupSaldo Tests")
    class TopupSaldoTests {

        @Test
        @DisplayName("Should topup saldo successfully")
        void topupSaldo_Success() {
            UserResponseDTO updatedUser = UserResponseDTO.builder()
                    .id(userId)
                    .username("testuser")
                    .saldo(150000L)
                    .build();

            when(bindingResult.hasErrors()).thenReturn(false);
            when(endUserRestService.topupSaldo(userId.toString(), 50000L))
                    .thenReturn(updatedUser);

            ResponseEntity<BaseResponseDTO<UserResponseDTO>> response = 
                    endUserRestController.topupSaldo(saldoRequest, bindingResult);

            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals("Saldo berhasil ditambahkan", response.getBody().getMessage());
            assertEquals(150000L, response.getBody().getData().getSaldo());

            verify(endUserRestService, times(1)).topupSaldo(userId.toString(), 50000L);
        }

        @Test
        @DisplayName("Should return BAD_REQUEST when validation fails")
        void topupSaldo_ValidationError() {
            when(bindingResult.hasErrors()).thenReturn(true);
            org.springframework.validation.ObjectError error = 
                    new org.springframework.validation.ObjectError("saldoRequest", "Invalid amount");
            when(bindingResult.getAllErrors()).thenReturn(java.util.Collections.singletonList(error));

            ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                    endUserRestController.topupSaldo(saldoRequest, bindingResult));

            assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
            verify(endUserRestService, never()).topupSaldo(anyString(), anyLong());
        }

        @Test
        @DisplayName("Should return BAD_REQUEST when user not found")
        void topupSaldo_UserNotFound() {
            when(bindingResult.hasErrors()).thenReturn(false);
            when(endUserRestService.topupSaldo(anyString(), anyLong()))
                    .thenThrow(new IllegalArgumentException("User not found"));

            ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                    endUserRestController.topupSaldo(saldoRequest, bindingResult));

            assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
            assertTrue(exception.getReason().contains("User not found"));
        }

        @Test
        @DisplayName("Should return BAD_REQUEST when not a customer")
        void topupSaldo_NotCustomer() {
            when(bindingResult.hasErrors()).thenReturn(false);
            when(endUserRestService.topupSaldo(anyString(), anyLong()))
                    .thenThrow(new IllegalArgumentException("Only customers can topup"));

            ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                    endUserRestController.topupSaldo(saldoRequest, bindingResult));

            assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
            assertTrue(exception.getReason().contains("Only customers can topup"));
        }

        @Test
        @DisplayName("Should return INTERNAL_SERVER_ERROR when exception occurs")
        void topupSaldo_InternalServerError() {
            when(bindingResult.hasErrors()).thenReturn(false);
            when(endUserRestService.topupSaldo(anyString(), anyLong()))
                    .thenThrow(new RuntimeException("Database error"));

            ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                    endUserRestController.topupSaldo(saldoRequest, bindingResult));

            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, exception.getStatusCode());
            assertTrue(exception.getReason().contains("Database error"));
        }
    }

    // ==================== PAYMENT SALDO TESTS ====================
    @Nested
    @DisplayName("paymentSaldo Tests")
    class PaymentSaldoTests {

        @Test
        @DisplayName("Should process payment successfully")
        void paymentSaldo_Success() {
            UserResponseDTO updatedUser = UserResponseDTO.builder()
                    .id(userId)
                    .username("testuser")
                    .saldo(50000L)
                    .build();

            when(bindingResult.hasErrors()).thenReturn(false);
            when(endUserRestService.paymentSaldo(userId.toString(), 50000L))
                    .thenReturn(updatedUser);

            ResponseEntity<BaseResponseDTO<UserResponseDTO>> response = 
                    endUserRestController.paymentSaldo(saldoRequest, bindingResult);

            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals("Pembayaran berhasil, saldo telah dikurangi", response.getBody().getMessage());
            assertEquals(50000L, response.getBody().getData().getSaldo());

            verify(endUserRestService, times(1)).paymentSaldo(userId.toString(), 50000L);
        }

        @Test
        @DisplayName("Should return BAD_REQUEST when validation fails")
        void paymentSaldo_ValidationError() {
            when(bindingResult.hasErrors()).thenReturn(true);
            org.springframework.validation.ObjectError error = 
                    new org.springframework.validation.ObjectError("saldoRequest", "Invalid amount");
            when(bindingResult.getAllErrors()).thenReturn(java.util.Collections.singletonList(error));

            ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                    endUserRestController.paymentSaldo(saldoRequest, bindingResult));

            assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
            verify(endUserRestService, never()).paymentSaldo(anyString(), anyLong());
        }

        @Test
        @DisplayName("Should return BAD_REQUEST when user not found")
        void paymentSaldo_UserNotFound() {
            when(bindingResult.hasErrors()).thenReturn(false);
            when(endUserRestService.paymentSaldo(anyString(), anyLong()))
                    .thenThrow(new IllegalArgumentException("User not found"));

            ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                    endUserRestController.paymentSaldo(saldoRequest, bindingResult));

            assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
            assertTrue(exception.getReason().contains("User not found"));
        }

        @Test
        @DisplayName("Should return BAD_REQUEST when insufficient saldo")
        void paymentSaldo_InsufficientSaldo() {
            when(bindingResult.hasErrors()).thenReturn(false);
            when(endUserRestService.paymentSaldo(anyString(), anyLong()))
                    .thenThrow(new IllegalArgumentException("Insufficient saldo"));

            ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                    endUserRestController.paymentSaldo(saldoRequest, bindingResult));

            assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
            assertTrue(exception.getReason().contains("Insufficient saldo"));
        }

        @Test
        @DisplayName("Should return BAD_REQUEST when not a customer")
        void paymentSaldo_NotCustomer() {
            when(bindingResult.hasErrors()).thenReturn(false);
            when(endUserRestService.paymentSaldo(anyString(), anyLong()))
                    .thenThrow(new IllegalArgumentException("Only customers can pay"));

            ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                    endUserRestController.paymentSaldo(saldoRequest, bindingResult));

            assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
            assertTrue(exception.getReason().contains("Only customers can pay"));
        }

        @Test
        @DisplayName("Should return INTERNAL_SERVER_ERROR when exception occurs")
        void paymentSaldo_InternalServerError() {
            when(bindingResult.hasErrors()).thenReturn(false);
            when(endUserRestService.paymentSaldo(anyString(), anyLong()))
                    .thenThrow(new RuntimeException("Database error"));

            ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                    endUserRestController.paymentSaldo(saldoRequest, bindingResult));

            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, exception.getStatusCode());
            assertTrue(exception.getReason().contains("Database error"));
        }
    }
}
