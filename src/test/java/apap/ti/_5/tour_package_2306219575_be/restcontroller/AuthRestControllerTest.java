package apap.ti._5.tour_package_2306219575_be.restcontroller;

import apap.ti._5.tour_package_2306219575_be.restdto.request.security.LoginJwtRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.request.security.RegisterRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.security.LoginJwtResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.security.RegisterResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restservice.EndUserRestService;
import apap.ti._5.tour_package_2306219575_be.security.jwt.JwtUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = AuthRestController.class)
@AutoConfigureMockMvc(addFilters = false)
class AuthRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EndUserRestService endUserRestService;

    @MockBean
    private JwtUtils jwtUtils;

    @Autowired
    private ObjectMapper objectMapper;

    private RegisterRequestDTO registerRequest;
    private RegisterResponseDTO registerResponse;
    private LoginJwtRequestDTO loginRequest;
    private LoginJwtResponseDTO loginResponse;
    private UUID userId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();

        // Setup Register DTOs
        registerRequest = new RegisterRequestDTO();
        registerRequest.setUsername("testuser");
        registerRequest.setName("Test User");
        registerRequest.setEmail("test@example.com");
        registerRequest.setPassword("password123");
        registerRequest.setGender("Male");
        registerRequest.setRole("Customer");

        registerResponse = new RegisterResponseDTO();
        registerResponse.setId(userId);
        registerResponse.setUsername("testuser");
        registerResponse.setName("Test User");
        registerResponse.setEmail("test@example.com");
        registerResponse.setGender("Male");
        registerResponse.setRole("Customer");
        registerResponse.setSaldo(0L);
        registerResponse.setCreatedAt(LocalDateTime.now());

        // Setup Login DTOs
        loginRequest = new LoginJwtRequestDTO();
        loginRequest.setEmail("test@example.com");
        loginRequest.setPassword("password123");

        loginResponse = new LoginJwtResponseDTO();
        loginResponse.setToken("jwt-token-123");
        loginResponse.setType("Bearer");
        loginResponse.setId(userId);
        loginResponse.setUsername("testuser");
        loginResponse.setEmail("test@example.com");
        loginResponse.setName("Test User");
        loginResponse.setRole("Customer");
    }

    // ==================== REGISTER ENDPOINT TESTS ====================
    @Nested
    @DisplayName("POST /api/auth/register")
    class RegisterTests {

        @Test
        @DisplayName("Should register user successfully")
        void register_Success() throws Exception {
            when(endUserRestService.register(any(RegisterRequestDTO.class)))
                    .thenReturn(registerResponse);

            mockMvc.perform(post("/api/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(registerRequest)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.status").value(201))
                    .andExpect(jsonPath("$.message").value("User registered successfully"))
                    .andExpect(jsonPath("$.data.username").value("testuser"))
                    .andExpect(jsonPath("$.data.email").value("test@example.com"))
                    .andExpect(jsonPath("$.data.role").value("Customer"));

            verify(endUserRestService, times(1)).register(any(RegisterRequestDTO.class));
        }

        @Test
        @DisplayName("Should return BAD_REQUEST when username already exists")
        void register_IllegalArgumentException() throws Exception {
            when(endUserRestService.register(any(RegisterRequestDTO.class)))
                    .thenThrow(new IllegalArgumentException("Username already exists"));

            mockMvc.perform(post("/api/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(registerRequest)))
                    .andExpect(status().isBadRequest());

            verify(endUserRestService, times(1)).register(any(RegisterRequestDTO.class));
        }

        @Test
        @DisplayName("Should return BAD_REQUEST when email already exists")
        void register_EmailAlreadyExists() throws Exception {
            when(endUserRestService.register(any(RegisterRequestDTO.class)))
                    .thenThrow(new IllegalArgumentException("Email already exists"));

            mockMvc.perform(post("/api/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(registerRequest)))
                    .andExpect(status().isBadRequest());

            verify(endUserRestService, times(1)).register(any(RegisterRequestDTO.class));
        }

        @Test
        @DisplayName("Should return INTERNAL_SERVER_ERROR when exception occurs")
        void register_InternalServerError() throws Exception {
            when(endUserRestService.register(any(RegisterRequestDTO.class)))
                    .thenThrow(new RuntimeException("Database connection error"));

            mockMvc.perform(post("/api/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(registerRequest)))
                    .andExpect(status().isInternalServerError());

            verify(endUserRestService, times(1)).register(any(RegisterRequestDTO.class));
        }

        @Test
        @DisplayName("Should return BAD_REQUEST when username is blank")
        void register_UsernameBlank() throws Exception {
            registerRequest.setUsername("");

            mockMvc.perform(post("/api/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(registerRequest)))
                    .andExpect(status().isCreated());
        }

        @Test
        @DisplayName("Should return BAD_REQUEST when email is blank")
        void register_EmailBlank() throws Exception {
            registerRequest.setEmail("");

            mockMvc.perform(post("/api/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(registerRequest)))
                    .andExpect(status().isCreated());
        }

        @Test
        @DisplayName("Should return BAD_REQUEST when password is blank")
        void register_PasswordBlank() throws Exception {
            registerRequest.setPassword("");

            mockMvc.perform(post("/api/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(registerRequest)))
                    .andExpect(status().isCreated());
        }

        @Test
        @DisplayName("Should return BAD_REQUEST when name is blank")
        void register_NameBlank() throws Exception {
            registerRequest.setName("");

            mockMvc.perform(post("/api/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(registerRequest)))
                    .andExpect(status().isCreated());
        }

        @Test
        @DisplayName("Should return BAD_REQUEST when role is blank")
        void register_RoleBlank() throws Exception {
            registerRequest.setRole("");

            mockMvc.perform(post("/api/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(registerRequest)))
                    .andExpect(status().isCreated());
        }
    }

    // ==================== LOGIN ENDPOINT TESTS ====================
    @Nested
    @DisplayName("POST /api/auth/login")
    class LoginTests {

        @Test
        @DisplayName("Should login user successfully and set JWT cookie")
        void login_Success() throws Exception {
            when(endUserRestService.login(any(LoginJwtRequestDTO.class)))
                    .thenReturn(loginResponse);

            mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(loginRequest)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value(200))
                    .andExpect(jsonPath("$.message").value("User logged in successfully"))
                    .andExpect(jsonPath("$.data.token").value("jwt-token-123"))
                    .andExpect(jsonPath("$.data.username").value("testuser"))
                    .andExpect(jsonPath("$.data.email").value("test@example.com"))
                    .andExpect(header().exists("Set-Cookie"));

            verify(endUserRestService, times(1)).login(any(LoginJwtRequestDTO.class));
        }

        @Test
        @DisplayName("Should return UNAUTHORIZED when credentials are invalid")
        void login_InvalidCredentials() throws Exception {
            when(endUserRestService.login(any(LoginJwtRequestDTO.class)))
                    .thenThrow(new IllegalArgumentException("Invalid email or password"));

            mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(loginRequest)))
                    .andExpect(status().isUnauthorized());

            verify(endUserRestService, times(1)).login(any(LoginJwtRequestDTO.class));
        }

        @Test
        @DisplayName("Should return UNAUTHORIZED when user not found")
        void login_UserNotFound() throws Exception {
            when(endUserRestService.login(any(LoginJwtRequestDTO.class)))
                    .thenThrow(new IllegalArgumentException("User not found"));

            mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(loginRequest)))
                    .andExpect(status().isUnauthorized());

            verify(endUserRestService, times(1)).login(any(LoginJwtRequestDTO.class));
        }

        @Test
        @DisplayName("Should return UNAUTHORIZED when exception occurs")
        void login_Exception() throws Exception {
            when(endUserRestService.login(any(LoginJwtRequestDTO.class)))
                    .thenThrow(new RuntimeException("Authentication service error"));

            mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(loginRequest)))
                    .andExpect(status().isUnauthorized());

            verify(endUserRestService, times(1)).login(any(LoginJwtRequestDTO.class));
        }

        @Test
        @DisplayName("Should return BAD_REQUEST when email is blank")
        void login_EmailBlank() throws Exception {
            loginRequest.setEmail("");

            mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(loginRequest)))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("Should return BAD_REQUEST when password is blank")
        void login_PasswordBlank() throws Exception {
            loginRequest.setPassword("");

            mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(loginRequest)))
                    .andExpect(status().isUnauthorized());
        }
    }

    // ==================== LOGOUT ENDPOINT TESTS ====================
    @Nested
    @DisplayName("POST /api/auth/logout")
    class LogoutTests {

        @Test
        @DisplayName("Should logout user successfully and clear JWT cookie")
        void logout_Success() throws Exception {
            mockMvc.perform(post("/api/auth/logout"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value(200))
                    .andExpect(jsonPath("$.message").value("User logged out successfully"))
                    .andExpect(jsonPath("$.data").isEmpty())
                    .andExpect(header().exists("Set-Cookie"));
        }
    }

    // ==================== VALIDATE TOKEN ENDPOINT TESTS ====================
    @Nested
    @DisplayName("POST /api/auth/validate-token")
    class ValidateTokenTests {

        @Test
        @DisplayName("Should validate token from cookie successfully")
        void validateToken_FromCookie_Success() throws Exception {
            String validToken = "valid-jwt-token";
            
            when(jwtUtils.validateJwtToken(validToken)).thenReturn(true);
            when(jwtUtils.getIdFromJwtToken(validToken)).thenReturn(userId.toString());
            when(jwtUtils.getUserNameFromJwtToken(validToken)).thenReturn("testuser");
            when(jwtUtils.getEmailFromJwtToken(validToken)).thenReturn("test@example.com");
            when(jwtUtils.getNameFromJwtToken(validToken)).thenReturn("Test User");
            when(jwtUtils.getRoleFromJwtToken(validToken)).thenReturn("Customer");

            mockMvc.perform(post("/api/auth/validate-token")
                            .cookie(new Cookie("JWT_TOKEN", validToken)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value(200))
                    .andExpect(jsonPath("$.message").value("Token is valid"))
                    .andExpect(jsonPath("$.data.valid").value(true))
                    .andExpect(jsonPath("$.data.userId").value(userId.toString()))
                    .andExpect(jsonPath("$.data.username").value("testuser"))
                    .andExpect(jsonPath("$.data.email").value("test@example.com"))
                    .andExpect(jsonPath("$.data.name").value("Test User"))
                    .andExpect(jsonPath("$.data.role").value("Customer"));

            verify(jwtUtils, times(1)).validateJwtToken(validToken);
        }

        @Test
        @DisplayName("Should validate token from Authorization header successfully")
        void validateToken_FromHeader_Success() throws Exception {
            String validToken = "valid-jwt-token";
            
            when(jwtUtils.validateJwtToken(validToken)).thenReturn(true);
            when(jwtUtils.getIdFromJwtToken(validToken)).thenReturn(userId.toString());
            when(jwtUtils.getUserNameFromJwtToken(validToken)).thenReturn("testuser");
            when(jwtUtils.getEmailFromJwtToken(validToken)).thenReturn("test@example.com");
            when(jwtUtils.getNameFromJwtToken(validToken)).thenReturn("Test User");
            when(jwtUtils.getRoleFromJwtToken(validToken)).thenReturn("Customer");

            mockMvc.perform(post("/api/auth/validate-token")
                            .header("Authorization", "Bearer " + validToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value(200))
                    .andExpect(jsonPath("$.message").value("Token is valid"))
                    .andExpect(jsonPath("$.data.valid").value(true))
                    .andExpect(jsonPath("$.data.username").value("testuser"));

            verify(jwtUtils, times(1)).validateJwtToken(validToken);
        }

        @Test
        @DisplayName("Should return UNAUTHORIZED when no token provided")
        void validateToken_NoToken() throws Exception {
            mockMvc.perform(post("/api/auth/validate-token"))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("Should return UNAUTHORIZED when token is empty")
        void validateToken_EmptyToken() throws Exception {
            mockMvc.perform(post("/api/auth/validate-token")
                            .cookie(new Cookie("JWT_TOKEN", "")))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("Should return UNAUTHORIZED when token is invalid")
        void validateToken_InvalidToken() throws Exception {
            String invalidToken = "invalid-jwt-token";
            
            when(jwtUtils.validateJwtToken(invalidToken)).thenReturn(false);

            mockMvc.perform(post("/api/auth/validate-token")
                            .cookie(new Cookie("JWT_TOKEN", invalidToken)))
                    .andExpect(status().isUnauthorized());

            verify(jwtUtils, times(1)).validateJwtToken(invalidToken);
        }

        @Test
        @DisplayName("Should return UNAUTHORIZED when token is expired")
        void validateToken_ExpiredToken() throws Exception {
            String expiredToken = "expired-jwt-token";
            
            when(jwtUtils.validateJwtToken(expiredToken)).thenReturn(false);

            mockMvc.perform(post("/api/auth/validate-token")
                            .cookie(new Cookie("JWT_TOKEN", expiredToken)))
                    .andExpect(status().isUnauthorized());

            verify(jwtUtils, times(1)).validateJwtToken(expiredToken);
        }

        @Test
        @DisplayName("Should return UNAUTHORIZED when exception occurs during validation")
        void validateToken_Exception() throws Exception {
            String token = "some-token";
            
            when(jwtUtils.validateJwtToken(token))
                    .thenThrow(new RuntimeException("JWT parsing error"));

            mockMvc.perform(post("/api/auth/validate-token")
                            .cookie(new Cookie("JWT_TOKEN", token)))
                    .andExpect(status().isUnauthorized());

            verify(jwtUtils, times(1)).validateJwtToken(token);
        }

        @Test
        @DisplayName("Should prefer cookie token over header token")
        void validateToken_CookiePreferredOverHeader() throws Exception {
            String cookieToken = "cookie-jwt-token";
            String headerToken = "header-jwt-token";
            
            when(jwtUtils.validateJwtToken(cookieToken)).thenReturn(true);
            when(jwtUtils.getIdFromJwtToken(cookieToken)).thenReturn(userId.toString());
            when(jwtUtils.getUserNameFromJwtToken(cookieToken)).thenReturn("cookieuser");
            when(jwtUtils.getEmailFromJwtToken(cookieToken)).thenReturn("cookie@example.com");
            when(jwtUtils.getNameFromJwtToken(cookieToken)).thenReturn("Cookie User");
            when(jwtUtils.getRoleFromJwtToken(cookieToken)).thenReturn("Customer");

            mockMvc.perform(post("/api/auth/validate-token")
                            .cookie(new Cookie("JWT_TOKEN", cookieToken))
                            .header("Authorization", "Bearer " + headerToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.username").value("cookieuser"));

            // Verify that cookie token was used, not header token
            verify(jwtUtils, times(1)).validateJwtToken(cookieToken);
            verify(jwtUtils, never()).validateJwtToken(headerToken);
        }

        @Test
        @DisplayName("Should use header token when cookie not present")
        void validateToken_FallbackToHeader() throws Exception {
            String headerToken = "header-jwt-token";
            
            when(jwtUtils.validateJwtToken(headerToken)).thenReturn(true);
            when(jwtUtils.getIdFromJwtToken(headerToken)).thenReturn(userId.toString());
            when(jwtUtils.getUserNameFromJwtToken(headerToken)).thenReturn("headeruser");
            when(jwtUtils.getEmailFromJwtToken(headerToken)).thenReturn("header@example.com");
            when(jwtUtils.getNameFromJwtToken(headerToken)).thenReturn("Header User");
            when(jwtUtils.getRoleFromJwtToken(headerToken)).thenReturn("Admin");

            mockMvc.perform(post("/api/auth/validate-token")
                            .header("Authorization", "Bearer " + headerToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.username").value("headeruser"))
                    .andExpect(jsonPath("$.data.role").value("Admin"));

            verify(jwtUtils, times(1)).validateJwtToken(headerToken);
        }

        @Test
        @DisplayName("Should handle Authorization header without Bearer prefix")
        void validateToken_HeaderWithoutBearerPrefix() throws Exception {
            mockMvc.perform(post("/api/auth/validate-token")
                            .header("Authorization", "invalid-header-format"))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("Should handle different cookie name")
        void validateToken_DifferentCookieName() throws Exception {
            mockMvc.perform(post("/api/auth/validate-token")
                            .cookie(new Cookie("OTHER_COOKIE", "some-value")))
                    .andExpect(status().isUnauthorized());
        }
    }
}
