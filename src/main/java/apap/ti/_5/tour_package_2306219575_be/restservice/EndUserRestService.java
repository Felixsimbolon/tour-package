package apap.ti._5.tour_package_2306219575_be.restservice;

import apap.ti._5.tour_package_2306219575_be.model.EndUser;
import apap.ti._5.tour_package_2306219575_be.restdto.request.enduser.UpdateEndUserRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.request.security.LoginJwtRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.request.security.RegisterRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.enduser.UserResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.security.LoginJwtResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.security.RegisterResponseDTO;

import java.util.List;
import java.util.UUID;

public interface EndUserRestService {
    
    /**
     * Register new user
     */
    RegisterResponseDTO register(RegisterRequestDTO request);

    /**
     * Login user
     */
    LoginJwtResponseDTO login(LoginJwtRequestDTO request);

    /**
     * Initialize default roles and superadmin
     */
    void initializeDefaultData();
    
    /**
     * Get all end users (Superadmin only)
     * @param role Optional filter by role
     * @return List of all users
     */
    List<UserResponseDTO> getAllEndUsers(String role);
    
    /**
     * Get all customers (Superadmin and all Vendors)
     * @param search Optional search by name or email
     * @return List of customers
     */
    List<UserResponseDTO> getAllCustomers(String search);
    
    /**
     * Get user detail by id, username, or email
     * @param identifier Can be UUID (id), username, or email
     * @return User details
     */
    UserResponseDTO getUserDetail(String identifier);
    
    /**
     * Update end user
     * @param identifier Can be UUID (id), username, or email
     * @param request Update request DTO
     * @param currentUserRole Role of the user making the request
     * @param currentUserId ID of the user making the request
     * @return Updated user details
     */
    UserResponseDTO updateEndUser(String identifier, UpdateEndUserRequestDTO request, String currentUserRole, UUID currentUserId);
    
    /**
     * Topup customer saldo (API_KEY protected)
     * @param userId User ID to topup
     * @param amount Amount to add
     * @return Updated user details
     */
    UserResponseDTO topupSaldo(String userId, Long amount);
    
    /**
     * Deduct customer saldo for payment (API_KEY protected)
     * @param userId User ID to deduct from
     * @param amount Amount to deduct
     * @return Updated user details
     */
    UserResponseDTO paymentSaldo(String userId, Long amount);
}
