package apap.ti._5.tour_package_2306219575_be.restservice;

import apap.ti._5.tour_package_2306219575_be.restdto.external.BaseResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.external.BillResponseDTO;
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
import java.util.HashMap;
import java.util.Map;

@Service
public class ExternalApiService {

    @Autowired
    private RestTemplate restTemplate;

    @Value("${external.billing-service-url:http://2306211660-be.hafizmuh.site}")
    private String billingServiceUrl;

    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Content-Type", "application/json");

        // Get token from current HTTP request
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            String authHeader = request.getHeader("Authorization");
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                headers.set("Authorization", authHeader);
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
}
