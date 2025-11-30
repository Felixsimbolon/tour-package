package apap.ti._5.tour_package_2306219575_be.restcontroller;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import apap.ti._5.tour_package_2306219575_be.restdto.request.security.LoginJwtRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.request.security.RegisterRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.BaseResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.ErrorResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.security.LoginJwtResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.security.RegisterResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restservice.EndUserRestService;
import apap.ti._5.tour_package_2306219575_be.security.jwt.JwtUtils;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Authentication and authorization APIs")
public class AuthRestController {
    
    @Autowired
    private EndUserRestService endUserRestService;

    @Autowired
    private JwtUtils jwtUtils;

    private static final String JWT_COOKIE_NAME = "JWT_TOKEN";
    private static final int COOKIE_MAX_AGE = 24 * 60 * 60; // 24 hours

    /**
     * Register endpoint
     * POST /api/auth/register
     */
    @Operation(summary = "Register a new user", description = "Create a new user account")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "User registered successfully",
            content = @Content(schema = @Schema(implementation = BaseResponseDTO.class))),
        @ApiResponse(responseCode = "400", description = "Invalid request data",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "500", description = "Internal server error",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PostMapping("/register")
    public ResponseEntity<BaseResponseDTO<RegisterResponseDTO>> register(
            @Valid @RequestBody RegisterRequestDTO request,
            BindingResult bindingResult) {
        
        // Validasi input
        if (bindingResult.hasErrors()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, 
                bindingResult.getAllErrors().get(0).getDefaultMessage()
            );
        }

        try {
            RegisterResponseDTO register = endUserRestService.register(request);
            BaseResponseDTO<RegisterResponseDTO> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.CREATED.value());
            response.setMessage("User registered successfully");
            response.setData(register);
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            return new ResponseEntity<>(response, HttpStatus.CREATED);

        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (Exception e) {
            throw new ResponseStatusException(
                HttpStatus.INTERNAL_SERVER_ERROR, 
                "An error occurred during registration: " + e.getMessage()
            );
        }
    }

    /**
     * Login endpoint - Sets JWT token in HTTP-only cookie
     * POST /api/auth/login
     */
    @Operation(summary = "User login", description = "Authenticate user and return JWT token in HTTP-only cookie")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Login successful",
            content = @Content(schema = @Schema(implementation = BaseResponseDTO.class))),
        @ApiResponse(responseCode = "400", description = "Invalid request data",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "401", description = "Invalid credentials",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PostMapping("/login")
    public ResponseEntity<BaseResponseDTO<LoginJwtResponseDTO>> login(
            @Valid @RequestBody LoginJwtRequestDTO request,
            BindingResult bindingResult,
            HttpServletResponse response) {
        
        // Validasi input
        if (bindingResult.hasErrors()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, 
                bindingResult.getAllErrors().get(0).getDefaultMessage()
            );
        }

        try {
            LoginJwtResponseDTO login = endUserRestService.login(request);
            
            // Set JWT token in HTTP-only cookie
            ResponseCookie jwtCookie = ResponseCookie.from(JWT_COOKIE_NAME, login.getToken())
                    .httpOnly(true)  // Cannot be accessed by JavaScript (XSS protection)
                    .secure(false)    // Set to true in production with HTTPS
                    .path("/")
                    .maxAge(COOKIE_MAX_AGE)
                    .sameSite("Lax")  // CSRF protection, use "None" if cross-domain needed
                    .build();
            
            response.addHeader("Set-Cookie", jwtCookie.toString());
            
            BaseResponseDTO<LoginJwtResponseDTO> responseDTO = new BaseResponseDTO<>();
            responseDTO.setStatus(HttpStatus.OK.value());
            responseDTO.setMessage("User logged in successfully");
            responseDTO.setData(login);
            responseDTO.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            return new ResponseEntity<>(responseDTO, HttpStatus.OK);
            
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, e.getMessage());
        } catch (Exception e) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED, 
                "Invalid credentials: " + e.getMessage()
            );
        }
    }

    /**
     * Logout endpoint - Clears JWT cookie
     * POST /api/auth/logout
     */
    @Operation(summary = "User logout", description = "Clear JWT cookie and logout user")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Logout successful",
            content = @Content(schema = @Schema(implementation = BaseResponseDTO.class))),
        @ApiResponse(responseCode = "500", description = "Internal server error",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PostMapping("/logout")
    public ResponseEntity<BaseResponseDTO<Object>> logout(HttpServletResponse response) {
        try {
            // Clear JWT cookie
            ResponseCookie jwtCookie = ResponseCookie.from(JWT_COOKIE_NAME, "")
                    .httpOnly(true)
                    .secure(false)
                    .path("/")
                    .maxAge(0)  // Expire immediately
                    .sameSite("Lax")
                    .build();
            
            response.addHeader("Set-Cookie", jwtCookie.toString());
            
            BaseResponseDTO<Object> responseDTO = new BaseResponseDTO<>();
            responseDTO.setStatus(HttpStatus.OK.value());
            responseDTO.setMessage("User logged out successfully");
            responseDTO.setData(null);
            responseDTO.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            return new ResponseEntity<>(responseDTO, HttpStatus.OK);
            
        } catch (Exception e) {
            throw new ResponseStatusException(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An error occurred during logout: " + e.getMessage()
            );
        }
    }

    /**
     * Validate Token endpoint - For microservices to check token validity
     * POST /api/auth/validate-token
     * Accepts token in cookie or Authorization header
     */
    @Operation(summary = "Validate JWT token", description = "Check if JWT token is valid and extract user information")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Token is valid",
            content = @Content(schema = @Schema(implementation = BaseResponseDTO.class))),
        @ApiResponse(responseCode = "401", description = "Invalid or expired token",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PostMapping("/validate-token")
    public ResponseEntity<BaseResponseDTO<Map<String, Object>>> validateToken(HttpServletRequest request) {
        try {
            // Try to get token from cookie first
            String jwt = null;
            if (request.getCookies() != null) {
                for (Cookie cookie : request.getCookies()) {
                    if (JWT_COOKIE_NAME.equals(cookie.getName())) {
                        jwt = cookie.getValue();
                        break;
                    }
                }
            }
            
            // Fallback: get token from Authorization header
            if (jwt == null) {
                String bearerToken = request.getHeader("Authorization");
                if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
                    jwt = bearerToken.substring(7);
                }
            }
            
            if (jwt == null || jwt.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "No token provided");
            }
            
            // Validate token
            if (!jwtUtils.validateJwtToken(jwt)) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid or expired token");
            }
            
            // Extract user info from token
            String userId = jwtUtils.getIdFromJwtToken(jwt);
            String username = jwtUtils.getUserNameFromJwtToken(jwt);
            String email = jwtUtils.getEmailFromJwtToken(jwt);
            String name = jwtUtils.getNameFromJwtToken(jwt);
            String role = jwtUtils.getRoleFromJwtToken(jwt);
            
            Map<String, Object> tokenInfo = new HashMap<>();
            tokenInfo.put("valid", true);
            tokenInfo.put("userId", userId);
            tokenInfo.put("username", username);
            tokenInfo.put("email", email);
            tokenInfo.put("name", name);
            tokenInfo.put("role", role);
            
            BaseResponseDTO<Map<String, Object>> responseDTO = new BaseResponseDTO<>();
            responseDTO.setStatus(HttpStatus.OK.value());
            responseDTO.setMessage("Token is valid");
            responseDTO.setData(tokenInfo);
            responseDTO.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            return new ResponseEntity<>(responseDTO, HttpStatus.OK);
            
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Token validation failed: " + e.getMessage()
            );
        }
    }
}
