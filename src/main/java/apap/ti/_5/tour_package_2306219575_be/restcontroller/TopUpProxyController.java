package apap.ti._5.tour_package_2306219575_be.restcontroller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Proxy Controller for External Top-Up API
 * This controller forwards requests to the external top-up microservice
 * and handles JWT token forwarding from cookies to Authorization header.
 */
@RestController
@RequestMapping("/api/proxy/topup")
@Tag(name = "Top-Up Proxy", description = "Proxy APIs for external top-up service")
public class TopUpProxyController {

    @Value("${external.topup.api.url:http://2306240061-be.hafizmuh.site/api}")
    private String externalTopUpApiUrl;

    private final RestTemplate restTemplate;

    public TopUpProxyController() {
        this.restTemplate = new RestTemplate();
    }

    /**
     * Get top-up history for a user
     * Proxies request to external top-up service with JWT token
     */
    @Operation(summary = "Get top-up history", description = "Retrieve top-up transaction history for a user (proxied to external service)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Top-up history retrieved successfully"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "404", description = "User not found"),
        @ApiResponse(responseCode = "500", description = "Internal server error or external service unavailable")
    })
    @PreAuthorize("hasAnyAuthority('Superadmin', 'Customer')")
    @GetMapping("/history/{userId}")
    public ResponseEntity<Object> getTopUpHistory(
            @Parameter(description = "User ID") @PathVariable String userId,
            HttpServletRequest request) {
        try {
            // Extract JWT token from cookie
            String jwtToken = extractJwtTokenFromCookies(request);
            
            // Prepare headers with Authorization
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            if (jwtToken != null) {
                headers.set("Authorization", "Bearer " + jwtToken);
            }
            
            HttpEntity<String> entity = new HttpEntity<>(headers);
            
            // Forward request to external API
            String externalUrl = externalTopUpApiUrl + "/top-up/customer/" + userId;
            
            ResponseEntity<Object> response = restTemplate.exchange(
                externalUrl,
                HttpMethod.GET,
                entity,
                Object.class
            );
            
            return ResponseEntity.status(response.getStatusCode()).body(response.getBody());
            
        } catch (Exception e) {
            // Handle errors from external service
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse(
                    HttpStatus.INTERNAL_SERVER_ERROR.value(),
                    "Failed to fetch top-up history: " + e.getMessage()
                ));
        }
    }

    /**
     * Get top-up policy
     * Proxies request to external top-up service
     */
    @Operation(summary = "Get top-up policy", description = "Retrieve top-up policy from external service")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Policy retrieved successfully"),
        @ApiResponse(responseCode = "500", description = "Internal server error or external service unavailable")
    })
    @GetMapping("/policy")
    public ResponseEntity<Object> getTopUpPolicy(HttpServletRequest request) {
        try {
            // Extract JWT token from cookie
            String jwtToken = extractJwtTokenFromCookies(request);
            
            // Prepare headers with Authorization
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            if (jwtToken != null) {
                headers.set("Authorization", "Bearer " + jwtToken);
            }
            
            HttpEntity<String> entity = new HttpEntity<>(headers);
            
            // Forward request to external API
            String externalUrl = externalTopUpApiUrl + "/policy";
            
            ResponseEntity<Object> response = restTemplate.exchange(
                externalUrl,
                HttpMethod.GET,
                entity,
                Object.class
            );
            
            return ResponseEntity.status(response.getStatusCode()).body(response.getBody());
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse(
                    HttpStatus.INTERNAL_SERVER_ERROR.value(),
                    "Failed to fetch top-up policy: " + e.getMessage()
                ));
        }
    }

    /**
     * Extract JWT token from request cookies
     */
    private String extractJwtTokenFromCookies(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("JWT_TOKEN".equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }
        return null;
    }

    /**
     * Simple error response class
     */
    private static class ErrorResponse {
        private int status;
        private String message;

        public ErrorResponse(int status, String message) {
            this.status = status;
            this.message = message;
        }

        public int getStatus() { return status; }
        public String getMessage() { return message; }
    }
}
