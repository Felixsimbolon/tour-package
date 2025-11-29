package apap.ti._5.tour_package_2306219575_be.restservice;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import apap.ti._5.tour_package_2306219575_be.model.EndUser;
import apap.ti._5.tour_package_2306219575_be.model.Role;
import apap.ti._5.tour_package_2306219575_be.repository.UserDb;
import apap.ti._5.tour_package_2306219575_be.repository.RoleRepository;
import apap.ti._5.tour_package_2306219575_be.restdto.request.enduser.UpdateEndUserRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.request.security.LoginJwtRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.request.security.RegisterRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.enduser.UserResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.security.LoginJwtResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.security.RegisterResponseDTO;
import apap.ti._5.tour_package_2306219575_be.security.jwt.JwtUtils;

@Service
public class EndUserRestServiceImpl implements EndUserRestService {
    
    @Autowired
    private UserDb endUserRepository;
    
    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @PostConstruct
    public void initializeDefaultData() {
        // Initialize roles
        String[] roleNames = {
            "Superadmin",
            "Accommodation Owner",
            "Flight Airline",
            "Customer",
            "Insurance Provider",
            "Tour Package Vendor",
            "Rental Vendor"
        };

        for (String roleName : roleNames) {
            if (roleRepository.findByRoleName(roleName).isEmpty()) {
                Role role = new Role();
                role.setRoleName(roleName);
                roleRepository.save(role);
            }
        }

        // Initialize Superadmin user
        if (endUserRepository.findByUsername("superadmin") == null) {
            EndUser superadmin = EndUser.builder()
                .username("superadmin")
                .name("Super Administrator")
                .email("superadmin@tourpackage.com")
                .password(passwordEncoder.encode("superadmin123"))
                .gender("Other")
                .saldo(null)
                .isDeleted(false)
                .role(roleRepository.findByRoleName("Superadmin").orElse(null))
                .build();
            endUserRepository.save(superadmin);
        }
    }

    @Override
    public RegisterResponseDTO register(RegisterRequestDTO request) {
        // Validasi: tidak boleh register sebagai Superadmin
        if ("Superadmin".equalsIgnoreCase(request.getRole())) {
            throw new IllegalArgumentException("Cannot register as Superadmin. Superadmin can only be created by the system.");
        }

        // Validasi: username harus unique
        if (endUserRepository.existsByUsernameNotDeleted(request.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }

        // Validasi: email harus unique
        if (endUserRepository.existsByEmailNotDeleted(request.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }

        // Validasi: role harus ada di database
        Role role = roleRepository.findByRoleName(request.getRole())
            .orElseThrow(() -> new IllegalArgumentException("Invalid role: " + request.getRole()));

        // Create new user
        EndUser newUser = EndUser.builder()
            .username(request.getUsername())
            .name(request.getName())
            .email(request.getEmail())
            .password(passwordEncoder.encode(request.getPassword()))
            .gender(request.getGender())
            .saldo("Customer".equalsIgnoreCase(request.getRole()) ? 0L : null)
            .isDeleted(false)
            .role(role)
            .build();
        
        EndUser savedUser = endUserRepository.save(newUser);

        // Return response (tanpa password)
        return new RegisterResponseDTO(
            savedUser.getId(),
            savedUser.getUsername(),
            savedUser.getName(),
            savedUser.getEmail(),
            savedUser.getGender(),
            savedUser.getRole().getRoleName(),
            savedUser.getSaldo(),
            savedUser.getCreatedAt()
        );
    }

    @Override
    public LoginJwtResponseDTO login(LoginJwtRequestDTO request) {
        // Validasi: user harus ada berdasarkan email
        EndUser user = endUserRepository.findByEmailNotDeleted(request.getEmail())
            .orElseThrow(() -> new UsernameNotFoundException("Invalid credentials or user not found."));

        // Validasi: password harus benar
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid credentials or user not found.");
        }

        // Authenticate menggunakan username (bukan email)
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(user.getUsername(), request.getPassword())
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        // Generate JWT token
        String jwt = jwtUtils.generateJwtToken(
            user.getId().toString(),
            user.getUsername(),
            user.getEmail(),
            user.getName(),
            user.getRole().getRoleName()
        );

        // Return response with JWT token
        return new LoginJwtResponseDTO(
            jwt,
            user.getId(),
            user.getUsername(),
            user.getEmail(),
            user.getName(),
            user.getRole().getRoleName()
        );
    }

    @Override
    public List<UserResponseDTO> getAllEndUsers(String roleFilter) {
        List<EndUser> users;
        
        if (roleFilter != null && !roleFilter.isEmpty()) {
            // Filter by role
            Role role = roleRepository.findByRoleName(roleFilter)
                .orElseThrow(() -> new IllegalArgumentException("Invalid role: " + roleFilter));
            
            users = endUserRepository.findAllNotDeleted().stream()
                .filter(user -> user.getRole().getId().equals(role.getId()))
                .collect(Collectors.toList());
        } else {
            // Get all users
            users = endUserRepository.findAllNotDeleted();
        }
        
        return users.stream()
            .map(this::convertToUserResponseDTO)
            .collect(Collectors.toList());
    }

    @Override
    public List<UserResponseDTO> getAllCustomers(String search) {
        List<EndUser> customers;
        
        // Get Customer role
        Role customerRole = roleRepository.findByRoleName("Customer")
            .orElseThrow(() -> new IllegalArgumentException("Customer role not found"));
        
        if (search != null && !search.isEmpty()) {
            // Search by name or email
            customers = endUserRepository.findAllNotDeleted().stream()
                .filter(user -> user.getRole().getId().equals(customerRole.getId()))
                .filter(user -> 
                    user.getName().toLowerCase().contains(search.toLowerCase()) ||
                    user.getEmail().toLowerCase().contains(search.toLowerCase())
                )
                .collect(Collectors.toList());
        } else {
            // Get all customers
            customers = endUserRepository.findAllNotDeleted().stream()
                .filter(user -> user.getRole().getId().equals(customerRole.getId()))
                .collect(Collectors.toList());
        }
        
        return customers.stream()
            .map(this::convertToUserResponseDTO)
            .collect(Collectors.toList());
    }

    @Override
    public UserResponseDTO getUserDetail(String identifier) {
        EndUser user = null;
        
        // Try to parse as UUID first
        try {
            UUID uuid = UUID.fromString(identifier);
            user = endUserRepository.findByIdNotDeleted(uuid)
                .orElse(null);
        } catch (IllegalArgumentException e) {
            // Not a valid UUID, continue to other searches
        }
        
        // If not found by ID, try username
        if (user == null) {
            user = endUserRepository.findByUsernameNotDeleted(identifier)
                .orElse(null);
        }
        
        // If not found by username, try email
        if (user == null) {
            user = endUserRepository.findByEmailNotDeleted(identifier)
                .orElse(null);
        }
        
        if (user == null) {
            throw new IllegalArgumentException("User not found with identifier: " + identifier);
        }
        
        return convertToUserResponseDTO(user);
    }
    
    /**
     * Helper method to convert EndUser to UserResponseDTO
     */
    private UserResponseDTO convertToUserResponseDTO(EndUser user) {
        return UserResponseDTO.builder()
            .id(user.getId())
            .username(user.getUsername())
            .name(user.getName())
            .email(user.getEmail())
            .gender(user.getGender())
            .role(user.getRole().getRoleName())
            .saldo(user.getSaldo())
            .createdAt(user.getCreatedAt())
            .updatedAt(user.getUpdatedAt())
            .build();
    }

    @Override
    public UserResponseDTO updateEndUser(String identifier, UpdateEndUserRequestDTO request, 
                                         String currentUserRole, UUID currentUserId) {
        // Find user to update
        EndUser userToUpdate = findUserByIdentifier(identifier);
        
        if (userToUpdate == null) {
            throw new IllegalArgumentException("User not found with identifier: " + identifier);
        }
        
        // Authorization check
        boolean isSuperadmin = "Superadmin".equalsIgnoreCase(currentUserRole);
        boolean isUpdatingSelf = userToUpdate.getId().equals(currentUserId);
        
        // Non-superadmin can only update themselves
        if (!isSuperadmin && !isUpdatingSelf) {
            throw new IllegalArgumentException("You are not authorized to update other users");
        }
        
        // Check if non-superadmin is trying to update saldo
        if (!isSuperadmin && request.getSaldo() != null) {
            throw new IllegalArgumentException("You are not authorized to update saldo. Only Superadmin can update saldo.");
        }
        
        // Validation: username must be unique (if changed)
        if (request.getUsername() != null && !request.getUsername().equals(userToUpdate.getUsername())) {
            if (endUserRepository.existsByUsernameNotDeleted(request.getUsername())) {
                throw new IllegalArgumentException("Username already exists");
            }
            userToUpdate.setUsername(request.getUsername());
        }
        
        // Validation: email must be unique (if changed)
        if (request.getEmail() != null && !request.getEmail().equals(userToUpdate.getEmail())) {
            if (endUserRepository.existsByEmailNotDeleted(request.getEmail())) {
                throw new IllegalArgumentException("Email already exists");
            }
            userToUpdate.setEmail(request.getEmail());
        }
        
        // Update fields
        if (request.getName() != null) {
            userToUpdate.setName(request.getName());
        }
        
        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            userToUpdate.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        
        if (request.getGender() != null) {
            userToUpdate.setGender(request.getGender());
        }
        
        // Only Superadmin can update saldo
        if (isSuperadmin && request.getSaldo() != null) {
            userToUpdate.setSaldo(request.getSaldo());
        }
        
        // Save updated user
        EndUser updatedUser = endUserRepository.save(userToUpdate);
        
        return convertToUserResponseDTO(updatedUser);
    }
    
    /**
     * Helper method to find user by identifier (UUID, username, or email)
     */
    private EndUser findUserByIdentifier(String identifier) {
        EndUser user = null;
        
        // Try to parse as UUID first
        try {
            UUID uuid = UUID.fromString(identifier);
            user = endUserRepository.findByIdNotDeleted(uuid).orElse(null);
        } catch (IllegalArgumentException e) {
            // Not a valid UUID, continue to other searches
        }
        
        // If not found by ID, try username
        if (user == null) {
            user = endUserRepository.findByUsernameNotDeleted(identifier).orElse(null);
        }
        
        // If not found by username, try email
        if (user == null) {
            user = endUserRepository.findByEmailNotDeleted(identifier).orElse(null);
        }
        
        return user;
    }
    
    @Override
    @Transactional
    public UserResponseDTO topupSaldo(String userId, Long amount) {
        // Find user by identifier
        EndUser user = findUserByIdentifier(userId);
        
        if (user == null) {
            throw new IllegalArgumentException("User not found with identifier: " + userId);
        }
        
        // Check if user is a Customer
        if (!"Customer".equalsIgnoreCase(user.getRole().getRoleName())) {
            throw new IllegalArgumentException("Only customers can have saldo balance");
        }
        
        // Add amount to current saldo
        Long currentSaldo = user.getSaldo() != null ? user.getSaldo() : 0L;
        user.setSaldo(currentSaldo + amount);
        
        // Save updated user
        EndUser updatedUser = endUserRepository.save(user);
        
        return convertToUserResponseDTO(updatedUser);
    }
    
    @Override
    @Transactional
    public UserResponseDTO paymentSaldo(String userId, Long amount) {
        // Find user by identifier
        EndUser user = findUserByIdentifier(userId);
        
        if (user == null) {
            throw new IllegalArgumentException("User not found with identifier: " + userId);
        }
        
        // Check if user is a Customer
        if (!"Customer".equalsIgnoreCase(user.getRole().getRoleName())) {
            throw new IllegalArgumentException("Only customers can have saldo balance");
        }
        
        // Check if user has sufficient balance
        Long currentSaldo = user.getSaldo() != null ? user.getSaldo() : 0;
        if (currentSaldo < 0 || currentSaldo < amount) {
            throw new IllegalArgumentException("Insufficient balance. Current saldo: " + currentSaldo + ", Required: " + amount);
        }
        
        // Deduct amount from current saldo
        user.setSaldo(currentSaldo - amount);
        
        // Save updated user
        EndUser updatedUser = endUserRepository.save(user);
        
        return convertToUserResponseDTO(updatedUser);
    }
}

