# Tour Package API Documentation

## 📚 Akses Dokumentasi API

### **Production (Deployed)**
🌐 **Swagger UI**: [https://2306219575-be.hafizmuh.site/swagger-ui.html](https://2306219575-be.hafizmuh.site/swagger-ui.html)

📄 **OpenAPI JSON**: [https://2306219575-be.hafizmuh.site/v3/api-docs](https://2306219575-be.hafizmuh.site/v3/api-docs)

### **Local Development**
🌐 **Swagger UI**: [http://localhost:8081/swagger-ui.html](http://localhost:8081/swagger-ui.html)

📄 **OpenAPI JSON**: [http://localhost:8081/v3/api-docs](http://localhost:8081/v3/api-docs)

---

## 🔐 Authentication

API ini mendukung **3 metode autentikasi**:

### 1. **Cookie-based Authentication (Recommended for Web)**
- Token disimpan di HTTP-only cookie dengan nama `JWT_TOKEN`
- Otomatis dikirim oleh browser pada setiap request
- Lebih aman dari XSS attacks
- Digunakan untuk endpoint yang memerlukan autentikasi user

### 2. **Bearer Token Authentication**
- Token dikirim via HTTP header: `Authorization: Bearer <token>`
- Untuk client non-browser (mobile app, service-to-service)
- Digunakan untuk endpoint yang memerlukan autentikasi user

### 3. **API Key Authentication**
- API Key dikirim via HTTP header: `X-API-Key: <your_api_key>`
- Khusus untuk **service-to-service communication**
- Digunakan untuk endpoint berikut:
  - `POST /api/package/payment/confirm` - Konfirmasi pembayaran dari Billing Service
  - `POST /api/users/topup` - Topup saldo customer (dari Billing Service)
  - `POST /api/users/payment` - Deduct saldo customer untuk pembayaran (dari Billing Service)
- Default API Key: `BILLING_SERVICE_API_KEY_2024` (dapat dikonfigurasi via `app.api.key`)

---

## 🚀 Cara Menggunakan Swagger UI

### **Step 1: Login untuk mendapatkan Token**
1. Buka Swagger UI
2. Scroll ke **Auth Controller**
3. Expand endpoint `POST /api/auth/login`
4. Klik **"Try it out"**
5. Masukkan credentials:
   ```json
   {
     "username": "your_username",
     "password": "your_password"
   }
   ```
6. Klik **"Execute"**
7. Token akan otomatis tersimpan di cookie

### **Step 2: Test Endpoint yang Membutuhkan Authentication**
Setelah login, semua request ke endpoint authenticated akan otomatis menyertakan token dari cookie.

Atau, jika ingin menggunakan Bearer token:
1. Klik tombol **"Authorize"** di kanan atas Swagger UI
2. Pilih **"Bearer Authentication"**
3. Masukkan token (tanpa "Bearer " prefix)
4. Klik **"Authorize"**
5. Sekarang bisa test semua endpoint

---

## 📋 API Endpoints Overview

### **Authentication**
- `POST /api/auth/register` - Register user baru
- `POST /api/auth/login` - Login dan dapatkan JWT token
- `POST /api/auth/logout` - Logout dan clear cookie
- `POST /api/auth/validate-token` - Validasi token (untuk microservices)

### **Users Management**
- `GET /api/users` - Get all users (Admin only)
- `GET /api/users/{id}` - Get user by ID
- `PUT /api/users/{id}` - Update user profile
- `GET /api/users/customers` - Get all customers
- `POST /api/users/topup` - Topup customer saldo (**API_KEY protected**)
- `POST /api/users/payment` - Deduct customer saldo for payment (**API_KEY protected**)

### **Packages**
- `GET /api/packages` - Get all packages
- `GET /api/packages/{id}` - Get package by ID
- `POST /api/packages` - Create new package (Travel Agent only)
- `PUT /api/packages/{id}` - Update package (Travel Agent only)
- `DELETE /api/packages/{id}` - Soft delete package (Travel Agent only)
- `PUT /api/packages/{id}/process` - Process package order (Travel Agent only)

### **Plans**
- `GET /api/plans` - Get all plans
- `GET /api/plans/{id}` - Get plan by ID
- `POST /api/plans` - Create new plan (Travel Agent only)
- `PUT /api/plans/{id}` - Update plan (Travel Agent only)
- `DELETE /api/plans/{id}` - Soft delete plan (Travel Agent only)

### **Activities**
- `GET /api/activities` - Get all activities
- `POST /api/activities` - Create new activity (Travel Agent only)

### **Ordered Quantities**
- `POST /api/ordered-quantities` - Add activity to package
- `PUT /api/ordered-quantities/{id}` - Update ordered quantity
- `DELETE /api/ordered-quantities/{id}` - Remove activity from package

### **Statistics**
- `GET /api/statistics` - Get business statistics (Travel Agent only)

### **Wilayah (Indonesian Regions)**
- `GET /api/wilayah/provinces` - Get all provinces
- `GET /api/wilayah/regencies/{provinceId}` - Get regencies by province
- `GET /api/wilayah/districts/{regencyId}` - Get districts by regency

---

## 🔒 Authorization Roles

### **Customer**
- Dapat melihat packages, plans, activities
- Dapat membuat order (tidak ada di endpoint saat ini)

### **Travel Agent**
- Semua akses Customer
- Dapat create, update, delete packages, plans, activities
- Dapat melihat statistics
- Dapat manage users

### **Admin**
- Full access ke semua endpoints

---

## 📝 Request & Response Examples

### **Login Request**
```bash
curl -X POST https://2306219575-be.hafizmuh.site/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "password123"
  }'
```

### **Login Response**
```json
{
  "status": 200,
  "message": "User logged in successfully",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "type": "Bearer",
    "id": "uuid-here",
    "username": "testuser",
    "email": "test@example.com",
    "role": "CUSTOMER"
  },
  "timestamp": "2025-11-19T02:00:00.000+00:00"
}
```

### **Validate Token Request**
```bash
curl -X POST https://2306219575-be.hafizmuh.site/api/auth/validate-token \
  --cookie "JWT_TOKEN=your_token_here"
```

### **Validate Token Response**
```json
{
  "status": 200,
  "message": "Token is valid",
  "data": {
    "valid": true,
    "userId": "uuid-here",
    "username": "testuser",
    "email": "test@example.com",
    "name": "Test User",
    "role": "CUSTOMER"
  },
  "timestamp": "2025-11-19T02:00:00.000+00:00"
}
```

---

## 🌐 CORS Configuration

API ini sudah dikonfigurasi untuk **allow all origins** (`*`) untuk development. 

Untuk production, sebaiknya set `CORS_ALLOWED_ORIGINS` di GitLab CI/CD Variables dengan specific origins:
```
CORS_ALLOWED_ORIGINS=https://2306219575-fe.hafizmuh.site,https://other-domain.com
```

---

## 🔧 Environment Variables

Pastikan environment variables berikut sudah di-set di Kubernetes deployment:

- `DATABASE_URL_PROD_2` - PostgreSQL connection URL
- `DATABASE_USERNAME` - Database username
- `DATABASE_PASSWORD` - Database password
- `JWT_SECRET_KEY` - Secret key untuk sign JWT tokens
- `CORS_ALLOWED_ORIGINS` - Allowed origins untuk CORS (gunakan `*` untuk allow all)

---

## 📖 Additional Resources

- **Spring Boot Version**: 3.5.7
- **Java Version**: 21
- **JWT Library**: jjwt 0.12.6
- **API Documentation**: SpringDoc OpenAPI 2.3.0

---

## 💡 Tips

1. **Testing dengan Postman**: Import OpenAPI JSON ke Postman untuk collection lengkap
2. **Cookie Authentication**: Pastikan "Send cookies" enabled di HTTP client
3. **Bearer Token**: Gunakan untuk mobile apps atau service-to-service calls
4. **Token Expiration**: Default 24 jam (86400000 ms)

---

## 🐛 Troubleshooting

### Token Invalid/Expired
- Re-login untuk mendapatkan token baru
- Check apakah cookie masih ada di browser

### CORS Errors
- Pastikan `CORS_ALLOWED_ORIGINS` sudah di-set
- Check browser console untuk detail error

### 403 Forbidden
- Check role permissions (Customer vs Travel Agent)
- Endpoint mungkin memerlukan role tertentu

---

## 📞 Support

Untuk issues atau questions, silakan hubungi:
- Email: apap@cs.ui.ac.id
- Repository: [GitLab APAP TI 2025]

---

**Last Updated**: November 19, 2025
