package apap.ti._5.tour_package_2306219575_be.restcontroller;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import apap.ti._5.tour_package_2306219575_be.restdto.response.BaseResponseDTO;

/**
 * Global Exception Handler untuk REST API
 * Menangani semua exception yang terjadi di Controller dan mengubahnya menjadi JSON response
 */
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Handle ResponseStatusException (yang kita throw di Controller)
     * Contoh: throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Username already exists")
     */
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<BaseResponseDTO<Object>> handleResponseStatusException(ResponseStatusException ex) {
        logger.error("🔴 ResponseStatusException caught: {} - Status: {}", ex.getReason(), ex.getStatusCode());
        
        BaseResponseDTO<Object> response = new BaseResponseDTO<>();
        response.setStatus(ex.getStatusCode().value());
        response.setMessage(ex.getReason());
        response.setData(null);
        response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
        
        return new ResponseEntity<>(response, ex.getStatusCode());
    }

    /**
     * Handle validation errors (dari @Valid di RequestBody)
     * Contoh: @NotBlank, @Email, dll di RegisterRequestDTO
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<BaseResponseDTO<Map<String, String>>> handleValidationException(
            MethodArgumentNotValidException ex) {
        
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        BaseResponseDTO<Map<String, String>> response = new BaseResponseDTO<>();
        response.setStatus(HttpStatus.BAD_REQUEST.value());
        response.setMessage("Validation failed");
        response.setData(errors);
        response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
        
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handle IllegalArgumentException (dari Service layer)
     * Contoh: throw new IllegalArgumentException("Username already exists")
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<BaseResponseDTO<Object>> handleIllegalArgumentException(IllegalArgumentException ex) {
        logger.error("🔴 IllegalArgumentException caught: {}", ex.getMessage());
        
        BaseResponseDTO<Object> response = new BaseResponseDTO<>();
        response.setStatus(HttpStatus.BAD_REQUEST.value());
        response.setMessage(ex.getMessage());
        response.setData(null);
        response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
        
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handle AccessDeniedException (dari @PreAuthorize yang gagal)
     * Ini terjadi ketika user tidak memiliki authority yang diperlukan
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<BaseResponseDTO<Object>> handleAccessDeniedException(AccessDeniedException ex) {
        logger.error("🔴 AccessDeniedException caught: {}", ex.getMessage());
        
        BaseResponseDTO<Object> response = new BaseResponseDTO<>();
        response.setStatus(HttpStatus.FORBIDDEN.value());
        response.setMessage("You are not authorized to access this resource.");
        response.setData(null);
        response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
        
        return new ResponseEntity<>(response, HttpStatus.FORBIDDEN);
    }

    /**
     * Handle generic Exception (catch-all untuk unexpected errors)
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<BaseResponseDTO<Object>> handleGenericException(Exception ex) {
        BaseResponseDTO<Object> response = new BaseResponseDTO<>();
        response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
        response.setMessage("An unexpected error occurred: " + ex.getMessage());
        response.setData(null);
        response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
        
        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
