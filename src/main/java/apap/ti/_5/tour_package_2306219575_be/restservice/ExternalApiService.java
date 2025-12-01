package apap.ti._5.tour_package_2306219575_be.restservice;

import apap.ti._5.tour_package_2306219575_be.restdto.external.BaseResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.external.BillResponseDTO;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ExternalApiService {

    @Autowired
    private RestTemplate restTemplate;

    @Value("${external.billing-service-url:http://2306211660-be.hafizmuh.site}")
    private String billingServiceUrl;

    private static final String JWT_COOKIE_NAME = "JWT_TOKEN";

    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Content-Type", "application/json");

        // Get token from current HTTP request (either from Cookie or Authorization header)
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            
            String jwt = null;
            
            // First, try to get JWT from Cookie (primary method)
            if (request.getCookies() != null) {
                for (Cookie cookie : request.getCookies()) {
                    if (JWT_COOKIE_NAME.equals(cookie.getName())) {
                        jwt = cookie.getValue();
                        break;
                    }
                }
            }
            
            // Fallback: try Authorization header
            if (jwt == null) {
                String authHeader = request.getHeader("Authorization");
                if (authHeader != null && authHeader.startsWith("Bearer ")) {
                    jwt = authHeader.substring(7);
                }
            }
            
            // Set Authorization header for external API call
            if (jwt != null && !jwt.isEmpty()) {
                headers.set("Authorization", "Bearer " + jwt);
                System.out.println("[ExternalApiService] JWT token found and added to headers");
            } else {
                System.out.println("[ExternalApiService] WARNING: No JWT token found in cookies or headers");
            }
        }

        return headers;
    }

    public BillResponseDTO createBill(String userId, String serviceName, String packageId, BigDecimal amount, String description) {
        try {
            String url = billingServiceUrl + "/api/bill/create";
            HttpHeaders headers = createHeaders();

            System.out.println("[ExternalApiService] Creating bill at: " + url);
            System.out.println("[ExternalApiService] User ID: " + userId);
            System.out.println("[ExternalApiService] Service Name: " + serviceName);
            System.out.println("[ExternalApiService] Package ID: " + packageId);
            System.out.println("[ExternalApiService] Amount: " + amount);
            
            // Build request body
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("customerId", userId);
            requestBody.put("serviceName", serviceName);
            requestBody.put("serviceReferenceId", packageId);
            requestBody.put("amount", amount);
            requestBody.put("description", description);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<BaseResponseDTO<BillResponseDTO>> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                entity,
                new ParameterizedTypeReference<BaseResponseDTO<BillResponseDTO>>() {}
            );

            if (response.getBody() != null && response.getBody().getData() != null) {
                BillResponseDTO bill = response.getBody().getData();
                System.out.println("[ExternalApiService] Successfully created bill with ID: " + bill.getId());
                return bill;
            }

            System.err.println("[ExternalApiService] Bill creation response body is null");
            return null;
        } catch (Exception e) {
            System.err.println("[ExternalApiService] ERROR creating bill");
            System.err.println("[ExternalApiService] Error type: " + e.getClass().getName());
            System.err.println("[ExternalApiService] Error message: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Get customer bills from billing service using JWT of current logged-in user.
     * Calls GET /api/bill/customer endpoint.
     * 
     * @return List of BillResponseDTO for the current user, or empty list if error
     */
    public List<BillResponseDTO> getCustomerBills() {
        try {
            String url = billingServiceUrl + "/api/bill/customer";
            HttpHeaders headers = createHeaders();

            System.out.println("[ExternalApiService] Getting customer bills from: " + url);

            HttpEntity<Void> entity = new HttpEntity<>(headers);

            ResponseEntity<BaseResponseDTO<List<BillResponseDTO>>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                new ParameterizedTypeReference<BaseResponseDTO<List<BillResponseDTO>>>() {}
            );

            if (response.getBody() != null && response.getBody().getData() != null) {
                List<BillResponseDTO> bills = response.getBody().getData();
                System.out.println("[ExternalApiService] Successfully retrieved " + bills.size() + " bills");
                return bills;
            }

            System.out.println("[ExternalApiService] No bills found or response body is null");
            return new ArrayList<>();
        } catch (Exception e) {
            System.err.println("[ExternalApiService] ERROR getting customer bills");
            System.err.println("[ExternalApiService] Error type: " + e.getClass().getName());
            System.err.println("[ExternalApiService] Error message: " + e.getMessage());
            // Return empty list instead of throwing - don't break getAllPackages if billing fails
            return new ArrayList<>();
        }
    }
}
