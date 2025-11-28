# API Key Authentication Implementation Guide

## 📋 Overview

API Key authentication digunakan untuk **service-to-service communication** antara Tour Package Service dengan Billing Service. Implementasi ini memungkinkan Billing Service untuk memanggil endpoint tertentu tanpa memerlukan JWT token user.

## 🎯 Protected Endpoints

Endpoint berikut dilindungi dengan API Key authentication:

1. **Payment Confirmation**: `POST /api/package/payment/confirm`
   - Dipanggil oleh Billing Service untuk mengkonfirmasi pembayaran
   - Update status package menjadi "Payment Confirmed"
   - Deduct customer saldo

2. **Topup Saldo**: `POST /api/users/topup`
   - Dipanggil oleh Billing Service untuk menambah saldo customer
   - Request body: `{ "userId": "string", "amount": number }`

3. **Payment Saldo**: `POST /api/users/payment`
   - Dipanggil oleh Billing Service untuk mengurangi saldo customer
   - Request body: `{ "userId": "string", "amount": number }`

## 🔧 Implementation Steps

### Step 1: Create Request DTO

**File**: `SaldoUpdateRequestDTO.java`

```java
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SaldoUpdateRequestDTO {
    
    @NotBlank(message = "User ID is required")
    private String userId;
    
    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be positive")
    private BigDecimal amount;
}
```

### Step 2: Add Service Methods

**Interface**: `EndUserRestService.java`

```java
/**
 * Topup customer saldo (API_KEY protected)
 */
UserResponseDTO topupSaldo(String userId, BigDecimal amount);

/**
 * Deduct customer saldo for payment (API_KEY protected)
 */
UserResponseDTO paymentSaldo(String userId, BigDecimal amount);
```

**Implementation**: `EndUserRestServiceImpl.java`

```java
@Override
@Transactional
public UserResponseDTO topupSaldo(String userId, BigDecimal amount) {
    EndUser user = findUserByIdentifier(userId);
    
    if (user == null) {
        throw new IllegalArgumentException("User not found");
    }
    
    if (!"Customer".equalsIgnoreCase(user.getRole().getName())) {
        throw new IllegalArgumentException("Only customers can have saldo balance");
    }
    
    BigDecimal currentSaldo = user.getSaldo() != null ? user.getSaldo() : BigDecimal.ZERO;
    user.setSaldo(currentSaldo.add(amount));
    
    EndUser updatedUser = endUserRepository.save(user);
    return convertToUserResponseDTO(updatedUser);
}

@Override
@Transactional
public UserResponseDTO paymentSaldo(String userId, BigDecimal amount) {
    EndUser user = findUserByIdentifier(userId);
    
    if (user == null) {
        throw new IllegalArgumentException("User not found");
    }
    
    if (!"Customer".equalsIgnoreCase(user.getRole().getName())) {
        throw new IllegalArgumentException("Only customers can have saldo balance");
    }
    
    BigDecimal currentSaldo = user.getSaldo() != null ? user.getSaldo() : BigDecimal.ZERO;
    if (currentSaldo.compareTo(amount) < 0) {
        throw new IllegalArgumentException("Insufficient balance");
    }
    
    user.setSaldo(currentSaldo.subtract(amount));
    
    EndUser updatedUser = endUserRepository.save(user);
    return convertToUserResponseDTO(updatedUser);
}
```

### Step 3: Create REST Endpoints

**File**: `EndUserRestController.java`

```java
/**
 * TOPUP CUSTOMER SALDO (API_KEY protected)
 * POST /api/users/topup
 */
@PostMapping("/topup")
public ResponseEntity<BaseResponseDTO<UserResponseDTO>> topupSaldo(
        @Valid @RequestBody SaldoUpdateRequestDTO request,
        BindingResult bindingResult) {
    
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
    }
}

/**
 * PAYMENT DEDUCT CUSTOMER SALDO (API_KEY protected)
 * POST /api/users/payment
 */
@PostMapping("/payment")
public ResponseEntity<BaseResponseDTO<UserResponseDTO>> paymentSaldo(
        @Valid @RequestBody SaldoUpdateRequestDTO request,
        BindingResult bindingResult) {
    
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
    }
}
```

### Step 4: Configure API Key Filter

**File**: `ApiKeyAuthFilter.java`

```java
@Component
public class ApiKeyAuthFilter extends OncePerRequestFilter {

    @Value("${app.api.key:BILLING_SERVICE_API_KEY_2024}")
    private String validApiKey;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        String requestPath = request.getRequestURI();
        
        // Apply API Key auth for these endpoints
        boolean requiresApiKey = requestPath.startsWith("/api/package/payment/confirm") ||
                                 requestPath.equals("/api/users/topup") ||
                                 requestPath.equals("/api/users/payment");
        
        if (requiresApiKey) {
            String apiKey = request.getHeader("X-API-Key");
            
            if (apiKey == null || apiKey.isEmpty()) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json");
                response.getWriter().write("{\"message\": \"API Key is required\", \"status\": 401}");
                return;
            }
            
            if (!validApiKey.equals(apiKey)) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.setContentType("application/json");
                response.getWriter().write("{\"message\": \"Invalid API Key\", \"status\": 403}");
                return;
            }
            
            // Set authentication for API Key
            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                    "BILLING_SERVICE", 
                    null, 
                    Collections.singletonList(new SimpleGrantedAuthority("ROLE_API"))
            );
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }
        
        filterChain.doFilter(request, response);
    }
}
```

### Step 5: Configure in Security Chain

**File**: `WebSecurityConfig.java`

Filter sudah otomatis terdaftar karena menggunakan `@Component` annotation dan extends `OncePerRequestFilter`. Filter ini akan dijalankan **sebelum** JWT authentication filter.

### Step 6: Configure API Key in application.yaml

**File**: `application.yaml`

```yaml
app:
  api:
    key: ${API_KEY:BILLING_SERVICE_API_KEY_2024}
```

Environment variable `API_KEY` dapat di-set di:
- Docker Compose: `environment: API_KEY=your_secret_key`
- Kubernetes: Secret/ConfigMap
- GitLab CI/CD: Variables (masked)
- Local: System environment variable

## 🧪 Testing

### Using cURL

**Topup Saldo:**
```bash
curl -X POST "http://localhost:8081/api/users/topup" \
  -H "Content-Type: application/json" \
  -H "X-API-Key: BILLING_SERVICE_API_KEY_2024" \
  -d '{
    "userId": "user-uuid-here",
    "amount": 100000
  }'
```

**Payment Saldo:**
```bash
curl -X POST "http://localhost:8081/api/users/payment" \
  -H "Content-Type: application/json" \
  -H "X-API-Key: BILLING_SERVICE_API_KEY_2024" \
  -d '{
    "userId": "user-uuid-here",
    "amount": 50000
  }'
```

### Using Bruno/Postman

1. Create new POST request
2. URL: `http://localhost:8081/api/users/topup` atau `/payment`
3. Headers:
   - `Content-Type: application/json`
   - `X-API-Key: BILLING_SERVICE_API_KEY_2024`
4. Body (raw JSON):
   ```json
   {
     "userId": "550e8400-e29b-41d4-a716-446655440000",
     "amount": 100000
   }
   ```

### Expected Responses

**Success (200 OK):**
```json
{
  "status": 200,
  "message": "Saldo berhasil ditambahkan",
  "data": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "username": "customer1",
    "email": "customer@example.com",
    "name": "Customer Name",
    "role": "Customer",
    "saldo": 150000,
    "createdAt": "2024-01-01T10:00:00",
    "updatedAt": "2024-01-01T11:00:00"
  },
  "timestamp": "2024-01-01T11:00:00.000+00:00"
}
```

**Missing API Key (401 Unauthorized):**
```json
{
  "message": "API Key is required",
  "status": 401
}
```

**Invalid API Key (403 Forbidden):**
```json
{
  "message": "Invalid API Key",
  "status": 403
}
```

**User Not Found (400 Bad Request):**
```json
{
  "status": 400,
  "message": "User not found with identifier: xxx",
  "timestamp": "2024-01-01T11:00:00.000+00:00"
}
```

**Insufficient Balance (400 Bad Request) - untuk payment:**
```json
{
  "status": 400,
  "message": "Insufficient balance. Current saldo: 50000, Required: 100000",
  "timestamp": "2024-01-01T11:00:00.000+00:00"
}
```

## 🔒 Security Best Practices

### 1. Store API Key Securely

**DON'T**: Hard-code in source code
```java
private String validApiKey = "BILLING_SERVICE_API_KEY_2024"; // ❌ BAD
```

**DO**: Use environment variables
```yaml
app:
  api:
    key: ${API_KEY:default_value_for_local_dev}
```

### 2. Use Different Keys per Environment

- **Development**: Simple key untuk testing lokal
- **Staging**: Random generated key
- **Production**: Strong random key (32+ characters)

Generate strong key:
```bash
# Using OpenSSL
openssl rand -base64 32

# Using Python
python -c "import secrets; print(secrets.token_urlsafe(32))"

# Using Node.js
node -e "console.log(require('crypto').randomBytes(32).toString('base64'))"
```

### 3. GitLab CI/CD Configuration

1. Go to GitLab Project → Settings → CI/CD → Variables
2. Add new variable:
   - **Key**: `API_KEY`
   - **Value**: Your generated strong key
   - **Type**: Variable
   - **Flags**: ✅ Masked, ✅ Protected

3. Update `.gitlab-ci.yml`:
```yaml
deploy:production:
  stage: deploy
  script:
    - kubectl set env deployment/tour-package-be API_KEY=$API_KEY
  environment:
    name: production
```

### 4. Docker Compose Configuration

```yaml
services:
  tour-package-be-2:
    image: registry.gitlab.com/your-repo/tour-package-be:latest
    environment:
      - API_KEY=${API_KEY}
    # or use env_file
    env_file:
      - .env.production
```

`.env.production` (add to .gitignore):
```
API_KEY=your_production_api_key_here
```

### 5. Kubernetes Configuration

Create secret:
```bash
kubectl create secret generic tour-package-secrets \
  --from-literal=api-key='your_production_api_key_here'
```

Use in deployment:
```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: tour-package-be
spec:
  template:
    spec:
      containers:
      - name: app
        image: your-image
        env:
        - name: API_KEY
          valueFrom:
            secretKeyRef:
              name: tour-package-secrets
              key: api-key
```

### 6. Rotate Keys Regularly

- Set reminder to rotate API keys every 90 days
- Implement key versioning for zero-downtime rotation
- Keep audit log of key usage

### 7. Monitor API Key Usage

Add logging in filter:
```java
if (requiresApiKey) {
    String apiKey = request.getHeader("X-API-Key");
    
    // Log API Key usage
    logger.info("API Key request: path={}, ip={}", 
                requestPath, 
                request.getRemoteAddr());
    
    if (!validApiKey.equals(apiKey)) {
        logger.warn("Invalid API Key attempt: path={}, ip={}", 
                    requestPath, 
                    request.getRemoteAddr());
    }
}
```

## 🔄 Integration with Billing Service

Billing Service harus mengirim API Key di header `X-API-Key` saat memanggil endpoint:

```java
// Example in Billing Service
RestTemplate restTemplate = new RestTemplate();
HttpHeaders headers = new HttpHeaders();
headers.set("X-API-Key", apiKey);
headers.setContentType(MediaType.APPLICATION_JSON);

SaldoUpdateRequestDTO request = new SaldoUpdateRequestDTO(userId, amount);
HttpEntity<SaldoUpdateRequestDTO> entity = new HttpEntity<>(request, headers);

ResponseEntity<BaseResponseDTO> response = restTemplate.postForEntity(
    "http://tour-package-service:8081/api/users/topup",
    entity,
    BaseResponseDTO.class
);
```

## 📝 Summary

### Files Modified:
1. ✅ `SaldoUpdateRequestDTO.java` - Request DTO untuk topup/payment
2. ✅ `EndUserRestService.java` - Interface dengan topupSaldo() dan paymentSaldo()
3. ✅ `EndUserRestServiceImpl.java` - Implementasi business logic
4. ✅ `EndUserRestController.java` - REST endpoints untuk topup dan payment
5. ✅ `ApiKeyAuthFilter.java` - Filter untuk validasi API Key
6. ✅ `API_DOCUMENTATION.md` - Dokumentasi API yang telah diupdate

### Key Features:
- ✅ API Key authentication untuk service-to-service communication
- ✅ Topup saldo: menambah saldo customer
- ✅ Payment saldo: mengurangi saldo customer dengan validasi balance
- ✅ Validation: User must be a Customer role
- ✅ Transaction support: @Transactional untuk data consistency
- ✅ Error handling: Comprehensive error messages
- ✅ Security: Environment variable untuk API Key
