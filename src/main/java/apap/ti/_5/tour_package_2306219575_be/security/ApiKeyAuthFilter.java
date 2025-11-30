package apap.ti._5.tour_package_2306219575_be.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Component
public class ApiKeyAuthFilter extends OncePerRequestFilter {

    @Value("${tour-package-be.app.api.key:DEFAULT_API_KEY}")
    private String validApiKey;

    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                    HttpServletResponse response, 
                                    FilterChain filterChain)
            throws ServletException, IOException {
        
        String requestPath = request.getRequestURI();
        
        // Check if this endpoint requires API Key authentication
        boolean requiresApiKey = requestPath.startsWith("/api/package/payment/confirm") ||
                                 requestPath.startsWith("/api/users/topup") ||
                                 requestPath.startsWith("/api/users/payment");
        
        if (requiresApiKey) {
            String apiKey = request.getHeader("X-API-Key");
            
            // Check if API Key header exists
            if (apiKey == null || apiKey.isEmpty()) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json");
                response.getWriter().write("{\"status\": 401, \"message\": \"API Key is required\", \"error\": \"Missing X-API-Key header\"}");
                return;
            }
            
            // Validate API Key
            if (!validApiKey.equals(apiKey)) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.setContentType("application/json");
                response.getWriter().write("{\"status\": 403, \"message\": \"Invalid API Key\", \"error\": \"The provided API Key is not valid\"}");
                return;
            }
            
            // Set authentication for API Key
            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                    "API_SERVICE", 
                    null, 
                    Collections.singletonList(new SimpleGrantedAuthority("ROLE_API_KEY"))
            );
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }
        
        filterChain.doFilter(request, response);
    }
}