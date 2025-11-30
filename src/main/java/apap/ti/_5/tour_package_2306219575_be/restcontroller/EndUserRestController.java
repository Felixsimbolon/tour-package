package apap.ti._5.tour_package_2306219575_be.restcontroller;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import apap.ti._5.tour_package_2306219575_be.restdto.request.enduser.UpdateEndUserRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.request.enduser.SaldoUpdateRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.BaseResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.ErrorResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.enduser.UserResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restservice.EndUserRestService;
import apap.ti._5.tour_package_2306219575_be.security.jwt.JwtUserDetails;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/users")
@Tag(name = "User", description = "User management APIs")
public class EndUserRestController {
    
    @Autowired
    private EndUserRestService endUserRestService;
    
    /**
     * GET ALL END USERS (Superadmin only)
     * GET /api/users
     * Query param: role (optional)
     */
    @Operation(summary = "Get all users", description = "Retrieve all users, optionally filtered by role (Superadmin only)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Users retrieved successfully",
            content = @Content(schema = @Schema(implementation = BaseResponseDTO.class))),
        @ApiResponse(responseCode = "400", description = "Invalid role",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "403", description = "Access denied",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "500", description = "Internal server error",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @GetMapping("/all")
    @PreAuthorize("hasAuthority('Superadmin')")
    public ResponseEntity<BaseResponseDTO<List<UserResponseDTO>>> getAllEndUsers(
            @Parameter(description = "Filter by role") @RequestParam(required = false) String role) {
        
        try {
            List<UserResponseDTO> users = endUserRestService.getAllEndUsers(role);
            
            BaseResponseDTO<List<UserResponseDTO>> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.OK.value());
            response.setMessage(role != null ? 
                "Successfully retrieved all users with role: " + role : 
                "Successfully retrieved all users");
            response.setData(users);
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return new ResponseEntity<>(response, HttpStatus.OK);
            
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (Exception e) {
            throw new ResponseStatusException(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An error occurred while retrieving users: " + e.getMessage()
            );
        }
    }
    
    /**
     * GET USER DETAIL (All authenticated users)
     * GET /api/users/detail
     * Query param: search (required) - can be UUID (id), username, or email
     */
    @Operation(summary = "Get user detail", description = "Retrieve user details by ID, username, or email")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "User retrieved successfully",
            content = @Content(schema = @Schema(implementation = BaseResponseDTO.class))),
        @ApiResponse(responseCode = "404", description = "User not found",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "500", description = "Internal server error",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @GetMapping("/detail")
    public ResponseEntity<BaseResponseDTO<UserResponseDTO>> getUserDetail(
            @Parameter(description = "Search by ID, username, or email") @RequestParam(required = true) String search) {
        
        try {
            UserResponseDTO user = endUserRestService.getUserDetail(search);
            
            BaseResponseDTO<UserResponseDTO> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.OK.value());
            response.setMessage("Successfully retrieved user detail");
            response.setData(user);
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return new ResponseEntity<>(response, HttpStatus.OK);
            
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (Exception e) {
            throw new ResponseStatusException(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An error occurred while retrieving user detail: " + e.getMessage()
            );
        }
    }
    
    /**
     * GET ALL CUSTOMERS (Superadmin and all Vendors)
     * GET /api/users/customers
     * Query param: search (optional) - search by name or email
     */
    @Operation(summary = "Get all customers", description = "Retrieve all customers, optionally filtered by search term (Superadmin and Vendors only)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Customers retrieved successfully",
            content = @Content(schema = @Schema(implementation = BaseResponseDTO.class))),
        @ApiResponse(responseCode = "400", description = "Invalid request",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "403", description = "Access denied",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "500", description = "Internal server error",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @GetMapping("/customers")
    @PreAuthorize("hasAnyAuthority('Superadmin', 'Flight Airline', 'Accommodation Owner', 'Rental Vendor', 'Insurance Provider', 'Tour Package Vendor')")
    public ResponseEntity<BaseResponseDTO<List<UserResponseDTO>>> getAllCustomers(
            @Parameter(description = "Search by name or email") @RequestParam(required = false) String search) {
        
        try {
            List<UserResponseDTO> customers = endUserRestService.getAllCustomers(search);
            
            BaseResponseDTO<List<UserResponseDTO>> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.OK.value());
            response.setMessage(search != null ? 
                "Successfully retrieved customers matching search: " + search : 
                "Successfully retrieved all customers");
            response.setData(customers);
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return new ResponseEntity<>(response, HttpStatus.OK);
            
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (Exception e) {
            throw new ResponseStatusException(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An error occurred while retrieving customers: " + e.getMessage()
            );
        }
    }
    
    /**
     * UPDATE END USER (All authenticated users)
     * PUT /api/users/{identifier}
     * identifier can be: UUID (id), username, or email
     * 
     * Authorization:
     * - Superadmin: Can update any user (including saldo)
     * - Other users: Can only update themselves (cannot update saldo)
     */
    @Operation(summary = "Update user", description = "Update user information. Superadmin can update any user, others can only update themselves")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "User updated successfully",
            content = @Content(schema = @Schema(implementation = BaseResponseDTO.class))),
        @ApiResponse(responseCode = "400", description = "Invalid request data or validation failed",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "403", description = "Access denied - not authorized to update this user",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "500", description = "Internal server error",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PutMapping("/{identifier}")
    public ResponseEntity<BaseResponseDTO<UserResponseDTO>> updateEndUser(
            @Parameter(description = "User identifier (UUID, username, or email)") @PathVariable String identifier,
            @Valid @RequestBody UpdateEndUserRequestDTO request,
            BindingResult bindingResult) {
        
        // Validasi input
        if (bindingResult.hasErrors()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                bindingResult.getAllErrors().get(0).getDefaultMessage()
            );
        }
        
        try {
            // Get current authenticated user
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            JwtUserDetails userDetails = (JwtUserDetails) authentication.getPrincipal();
            
            String currentUserRole = userDetails.getRole();
            UUID currentUserId = userDetails.getId();
            
            UserResponseDTO updatedUser = endUserRestService.updateEndUser(
                identifier, 
                request, 
                currentUserRole, 
                currentUserId
            );
            
            BaseResponseDTO<UserResponseDTO> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.OK.value());
            response.setMessage("EndUser berhasil diperbarui");
            response.setData(updatedUser);
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return new ResponseEntity<>(response, HttpStatus.OK);
            
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (Exception e) {
            throw new ResponseStatusException(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An error occurred while updating user: " + e.getMessage()
            );
        }
    }
    
    /**
     * TOPUP CUSTOMER SALDO (API_KEY protected)
     * POST /api/users/topup
     * 
     * Protected by API_KEY authentication
     * Body: { "userId": "string", "amount": number }
     */
    @Operation(summary = "Top up saldo", description = "Add balance to customer's account (API_KEY protected)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Saldo topped up successfully",
            content = @Content(schema = @Schema(implementation = BaseResponseDTO.class))),
        @ApiResponse(responseCode = "400", description = "Invalid request data or user not found",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "401", description = "Unauthorized - Invalid API key",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "500", description = "Internal server error",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PostMapping("/topup")
    public ResponseEntity<BaseResponseDTO<UserResponseDTO>> topupSaldo(
            @Valid @RequestBody SaldoUpdateRequestDTO request,
            BindingResult bindingResult) {
        
        // Validasi input
        if (bindingResult.hasErrors()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                bindingResult.getAllErrors().get(0).getDefaultMessage()
            );
        }
        
        try {
            UserResponseDTO updatedUser = endUserRestService.topupSaldo(
                request.getUserId(), 
                request.getAmount()
            );
            
            BaseResponseDTO<UserResponseDTO> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.OK.value());
            response.setMessage("Saldo berhasil ditambahkan");
            response.setData(updatedUser);
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return new ResponseEntity<>(response, HttpStatus.OK);
            
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (Exception e) {
            throw new ResponseStatusException(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An error occurred while topping up saldo: " + e.getMessage()
            );
        }
    }
    
    /**
     * PAYMENT DEDUCT CUSTOMER SALDO (API_KEY protected)
     * POST /api/users/payment
     * 
     * Protected by API_KEY authentication
     * Body: { "userId": "string", "amount": number }
     */
    @Operation(summary = "Payment deduction", description = "Deduct balance from customer's account for payment (API_KEY protected)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Payment processed successfully",
            content = @Content(schema = @Schema(implementation = BaseResponseDTO.class))),
        @ApiResponse(responseCode = "400", description = "Invalid request, user not found, or insufficient balance",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "401", description = "Unauthorized - Invalid API key",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "500", description = "Internal server error",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PostMapping("/payment")
    public ResponseEntity<BaseResponseDTO<UserResponseDTO>> paymentSaldo(
            @Valid @RequestBody SaldoUpdateRequestDTO request,
            BindingResult bindingResult) {
        
        // Validasi input
        if (bindingResult.hasErrors()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                bindingResult.getAllErrors().get(0).getDefaultMessage()
            );
        }
        
        try {
            UserResponseDTO updatedUser = endUserRestService.paymentSaldo(
                request.getUserId(), 
                request.getAmount()
            );
            
            BaseResponseDTO<UserResponseDTO> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.OK.value());
            response.setMessage("Pembayaran berhasil, saldo telah dikurangi");
            response.setData(updatedUser);
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return new ResponseEntity<>(response, HttpStatus.OK);
            
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (Exception e) {
            throw new ResponseStatusException(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An error occurred while processing payment: " + e.getMessage()
            );
        }
    }
}
