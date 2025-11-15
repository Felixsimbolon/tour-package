package apap.ti._5.tour_package_2306219575_be.restcontroller;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import apap.ti._5.tour_package_2306219575_be.restdto.request.security.LoginJwtRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.request.security.RegisterRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.BaseResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.security.LoginJwtResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.security.RegisterResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restservice.EndUserRestService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthRestController {
    
    @Autowired
    private EndUserRestService endUserRestService;

    /**
     * Register endpoint
     * POST /api/auth/register
     */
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
     * Login endpoint
     * POST /api/auth/login
     */
    @PostMapping("/login")
    public ResponseEntity<BaseResponseDTO<LoginJwtResponseDTO>> login(
            @Valid @RequestBody LoginJwtRequestDTO request,
            BindingResult bindingResult) {
        
        // Validasi input
        if (bindingResult.hasErrors()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, 
                bindingResult.getAllErrors().get(0).getDefaultMessage()
            );
        }

        try {
            LoginJwtResponseDTO login = endUserRestService.login(request);
            BaseResponseDTO<LoginJwtResponseDTO> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.OK.value());
            response.setMessage("User logged in successfully");
            response.setData(login);
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, e.getMessage());
        } catch (Exception e) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED, 
                "Invalid credentials: " + e.getMessage()
            );
        }
    }
}
