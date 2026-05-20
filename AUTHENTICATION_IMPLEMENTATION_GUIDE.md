# Secure Role-Based Authentication & Single-Tab Session Protection Implementation Guide

## 🔐 Overview

This document provides a comprehensive guide to the secure role-based authentication system with single-tab session protection implemented for the QuickCart E-Commerce platform.

### Key Features
✅ JWT-based authentication  
✅ Role-based access control (SUPERADMIN, ADMIN, VENDOR, USER)  
✅ Single-tab session protection  
✅ Automatic logout on 401/403 errors  
✅ Secure password hashing (BCrypt)  
✅ Token expiration handling  
✅ Production-grade exception handling  

---

## 📋 Backend Architecture

### 1. **Database Schema**

#### User Entity (`com.quickcart.backend.model.User`)
```java
@Entity
@Table(name = "userapi")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;                           // Primary key
    
    @Column(unique = true, nullable = false)
    private String email;                      // Unique identifier
    
    private String name;                       // User full name
    private String mobileNumber;               // 10-digit mobile
    
    @Column(nullable = false)
    private String role;                       // SUPERADMIN, ADMIN, VENDOR, USER
    
    @Column(columnDefinition = "LONGTEXT")
    private String activeToken;                // Current valid JWT token (single-tab protection)
    
    private LocalDateTime lastLoginTime;       // Timestamp of last login
}
```

**New Columns Added:**
- `activeToken` - Stores the latest JWT token. When a user logs in from another device/tab, the old token is invalidated by replacing it.
- `lastLoginTime` - Tracks user login timestamp for audit purposes.

---

### 2. **JWT Configuration** 

#### JwtUtil Component (`com.quickcart.backend.config.JwtUtil`)

**Key Methods:**

```java
/**
 * Generate JWT token with email and role
 * Token expiration: 24 hours
 * Algorithm: HS256
 */
public String generateToken(String email, String role) {
    return Jwts.builder()
            .setSubject(email)
            .claim("role", role)
            .setIssuedAt(new Date())
            .setExpiration(new Date(System.currentTimeMillis() + TOKEN_EXPIRATION))
            .signWith(getSignKey(), SignatureAlgorithm.HS256)
            .compact();
}

/**
 * Validate JWT token and check signature
 */
public boolean validateToken(String token) {
    try {
        Jwts.parserBuilder()
                .setSigningKey(getSignKey())
                .build()
                .parseClaimsJws(token);
        return true;
    } catch (SignatureException | ExpiredJwtException | IllegalArgumentException e) {
        return false;
    }
}

/**
 * Extract claims from token
 */
public Claims extractAllClaims(String token) {
    return Jwts.parserBuilder()
            .setSigningKey(getSignKey())
            .build()
            .parseClaimsJws(token)
            .getBody();
}

/**
 * Extract role from token
 */
public String extractRole(String token) {
    Claims claims = extractAllClaims(token);
    return claims.get("role", String.class);
}
```

---

### 3. **JWT Authentication Filter**

#### JwtAuthenticationFilter (`com.quickcart.backend.config.JwtAuthenticationFilter`)

**Functionality:**
1. Extracts JWT token from `Authorization: Bearer <token>` header
2. Validates token signature and expiration
3. Checks if token matches user's `activeToken` (single-tab protection)
4. Validates user exists and has correct role
5. Sets authentication in SecurityContext
6. Returns 401 Unauthorized for invalid/expired tokens

**Flow:**
```
Request → Extract Token → Validate Token → Check Active Token Match → 
Validate User → Set Authentication → Continue Filter Chain
```

**Single-Tab Protection Logic:**
```java
// Check if the token matches the active token (single-tab session protection)
if (user.getActiveToken() == null || !user.getActiveToken().equals(token)) {
    sendUnauthorizedError(response, "Session expired. Please login again");
    return;
}
```

---

### 4. **Spring Security Configuration**

#### SecurityConfig (`com.quickcart.backend.config.SecurityConfig`)

**Configuration Details:**

```java
@Bean
public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http
            // Disable CSRF for stateless API
            .csrf(csrf -> csrf.disable())
            
            // Exception handling
            .exceptionHandling(exceptionHandling -> exceptionHandling
                    .authenticationEntryPoint(customAuthenticationEntryPoint)
                    .accessDeniedHandler(customAccessDeniedHandler)
            )
            
            // Stateless session policy
            .sessionManagement(sessionManagement -> sessionManagement
                    .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            
            // Authorization rules
            .authorizeHttpRequests(auth -> auth
                    // Public endpoints
                    .requestMatchers("/auth/**").permitAll()
                    .requestMatchers("/api/auth/**").permitAll()
                    
                    // Role-based endpoints
                    .requestMatchers("/api/superadmin/**").hasRole("SUPERADMIN")
                    .requestMatchers("/api/admin/**").hasRole("ADMIN")
                    .requestMatchers("/api/vendor/**").hasRole("VENDOR")
                    .requestMatchers("/api/user/**").hasRole("USER")
                    
                    // All other requests require authentication
                    .anyRequest().authenticated()
            );

    // Add JWT filter before default filter
    http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
    
    return http.build();
}
```

**Role Prefix:** Spring Security automatically adds `ROLE_` prefix, so `ADMIN` becomes `ROLE_ADMIN`.

---

### 5. **Exception Handling**

#### Custom Exceptions

```java
// UnauthorizedException (401)
public class UnauthorizedException extends RuntimeException {
    // Thrown when: invalid token, expired token, no token provided
}

// AccessDeniedException (403)
public class AccessDeniedException extends RuntimeException {
    // Thrown when: user lacks required role/permissions
}

// InvalidTokenException (401)
public class InvalidTokenException extends RuntimeException {
    // Thrown when: token is malformed or invalid
}
```

#### Global Exception Handler

```java
@ControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(UnauthorizedException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ResponseEntity<ErrorResponse> handleUnauthorizedException(...) {
        // Returns: {"status": 401, "message": "...", "timestamp": "..."}
    }
    
    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ResponseEntity<ErrorResponse> handleAccessDeniedException(...) {
        // Returns: {"status": 403, "message": "Access Denied", "timestamp": "..."}
    }
}
```

#### Error Response Format

```json
{
    "status": 401,
    "message": "Unauthorized Access",
    "timestamp": "2024-05-20T10:30:45"
}
```

---

### 6. **Authentication Controller**

#### AuthenticationController (`com.quickcart.backend.controller.AuthenticationController`)

**Endpoints:**

##### POST `/api/auth/login`
```json
// Request
{
    "email": "admin@gmail.com",
    "password": "Password@123"
}

// Response (Success)
{
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "email": "admin@gmail.com",
    "role": "ADMIN",
    "name": "John Doe",
    "userId": 1,
    "message": "Login successful"
}

// Response (Failure)
{
    "status": 401,
    "message": "Invalid email or password",
    "timestamp": "2024-05-20T10:30:45"
}
```

**Single-Tab Session Protection:**
```java
// When user logs in:
1. Generate new JWT token
2. Find user in database
3. Update user.activeToken = newToken (invalidates old token)
4. Update user.lastLoginTime = now()
5. Save user to database
6. Return token to client
```

##### POST `/api/auth/register`
```json
// Request
{
    "name": "John Doe",
    "email": "john@gmail.com",
    "password": "Password@123",
    "mobileNumber": "9876543210",
    "role": "VENDOR"
}

// Response
{
    "message": "Registration successful. Please login."
}
```

**Password Requirements:**
- Minimum 8 characters
- At least one uppercase letter
- At least one lowercase letter
- At least one number
- At least one special character (@$!%*?&)

##### POST `/api/auth/logout`
```
// Clears activeToken from database
// After logout, old tokens return 401 Unauthorized
```

##### GET `/api/auth/validate`
```json
// Validates current JWT token
// Returns 401 if token is invalid or doesn't match activeToken
```

---

### 7. **Role-Based Endpoint Protection**

**API Endpoint Structure:**

```
/api/superadmin/**    → Only SUPERADMIN role
/api/admin/**         → Only ADMIN role
/api/vendor/**        → Only VENDOR role
/api/user/**          → Only USER role
```

**Protection Mechanism:**

```java
.authorizeHttpRequests(auth -> auth
    .requestMatchers("/api/superadmin/**").hasRole("SUPERADMIN")
    .requestMatchers("/api/admin/**").hasRole("ADMIN")
    .requestMatchers("/api/vendor/**").hasRole("VENDOR")
    .requestMatchers("/api/user/**").hasRole("USER")
)
```

If user tries to access `/api/admin/**` with VENDOR role:
→ JWT Filter validates token ✓
→ SecurityContext checks role ✗
→ CustomAccessDeniedHandler triggered
→ Returns 403 Forbidden response

---

## 🎨 Frontend Architecture

### 1. **API Client Setup**

#### apiClient.js (`src/services/apiClient.js`)

```javascript
// Axios instance with interceptors
const apiClient = axios.create({
    baseURL: 'http://localhost:8080',
    headers: { 'Content-Type': 'application/json' }
});

// Request Interceptor: Add token to every request
apiClient.interceptors.request.use((config) => {
    const token = localStorage.getItem('authToken');
    if (token) {
        config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
});

// Response Interceptor: Handle 401/403
apiClient.interceptors.response.use(
    (response) => response,
    (error) => {
        if (error.response?.status === 401) {
            // Session expired - redirect to login
            localStorage.removeItem('authToken');
            window.location.href = '/login';
        } else if (error.response?.status === 403) {
            // Access denied - redirect to unauthorized
            window.location.href = '/unauthorized';
        }
        return Promise.reject(error);
    }
);
```

---

### 2. **Authentication Service**

#### AuthService.js (`src/services/AuthService.js`)

**Static Methods:**

```javascript
// Login user
static async login(email, password) {
    const response = await apiClient.post('/api/auth/login', {email, password});
    this.storeAuthData(response.data);
    return response.data;
}

// Register user
static async register(userData) {
    return apiClient.post('/api/auth/register', userData);
}

// Logout user
static async logout() {
    const response = await apiClient.post('/api/auth/logout');
    this.clearAuthData();
    return response.data;
}

// Validate token
static async validateToken() {
    return apiClient.get('/api/auth/validate');
}

// Check if authenticated
static isAuthenticated() {
    return !!localStorage.getItem('authToken');
}

// Check if user has role
static hasRole(requiredRole) {
    return localStorage.getItem('userRole') === requiredRole;
}

// Store auth data
static storeAuthData(authData) {
    localStorage.setItem('authToken', authData.token);
    localStorage.setItem('userRole', authData.role);
    localStorage.setItem('userEmail', authData.email);
    localStorage.setItem('userId', authData.userId);
    localStorage.setItem('userName', authData.name);
}

// Clear auth data
static clearAuthData() {
    localStorage.removeItem('authToken');
    localStorage.removeItem('userRole');
    // ... etc
}
```

---

### 3. **Protected Routes**

#### ProtectedRoute.js (`src/components/ProtectedRoute.js`)

```javascript
const ProtectedRoute = ({ component: Component, requiredRole = null }) => {
    const isAuthenticated = AuthService.isAuthenticated();
    
    if (!isAuthenticated) {
        return <Navigate to="/login" replace />;
    }

    if (requiredRole) {
        const userRole = AuthService.getStoredRole();
        if (userRole !== requiredRole) {
            return <Navigate to="/unauthorized" replace />;
        }
    }

    return <Component />;
};
```

**Usage in App.js:**

```javascript
<Route
    path="/admin-dashboard"
    element={<ProtectedRoute component={AdminDashboard} requiredRole="ADMIN" />}
/>
```

---

### 4. **Enhanced Login Page**

#### EnhancedLoginPage.js (`src/pages/EnhancedLoginPage.js`)

**Features:**
- Email and password input
- Password visibility toggle
- Error message display
- Loading state
- Role-based redirection
- Responsive design

**Flow:**
1. User enters credentials
2. Click "Login"
3. Call `AuthService.login(email, password)`
4. API returns JWT token
5. Store token in localStorage
6. Redirect to role-appropriate dashboard
7. If login fails, show error message

---

### 5. **Enhanced Register Page**

#### EnhancedRegisterPage.js (`src/pages/EnhancedRegisterPage.js`)

**Features:**
- Form validation (email, password strength, mobile)
- Password confirmation
- Role selection dropdown
- Error and success messages
- Redirect to login after registration

**Password Requirements Display:**
```
✓ Uppercase letter
✓ Lowercase letter  
✓ Number
✓ Special character (@$!%*?&)
✓ Minimum 8 characters
```

---

### 6. **Unauthorized Page**

#### UnauthorizedPage.js (`src/pages/UnauthorizedPage.js`)

**Shows when:**
- User tries to access role-restricted URL
- Receives 403 Forbidden response
- Manual navigation to protected route without permission

---

### 7. **App.js Routing**

```javascript
<Routes>
    {/* Public routes */}
    <Route path="/" element={<ProductPage />} />
    <Route path="/login" element={<EnhancedLoginPage />} />
    <Route path="/register" element={<EnhancedRegisterPage />} />
    
    {/* Protected routes */}
    <Route
        path="/superadmin-dashboard"
        element={<ProtectedRoute component={SuperadminDashboard} requiredRole="SUPERADMIN" />}
    />
    <Route
        path="/admin-dashboard"
        element={<ProtectedRoute component={AdminDashboard} requiredRole="ADMIN" />}
    />
    <Route
        path="/vendor-dashboard"
        element={<ProtectedRoute component={VendorDashboard} requiredRole="VENDOR" />}
    />
    
    {/* Error pages */}
    <Route path="/unauthorized" element={<UnauthorizedPage />} />
</Routes>
```

---

## 🔄 Authentication Flow Diagrams

### Login Flow
```
User Enters Credentials
        ↓
POST /api/auth/login
        ↓
JwtUtil generates JWT token
        ↓
User.activeToken = newToken (previous invalidated)
        ↓
Return token to frontend
        ↓
Store in localStorage
        ↓
Redirect to dashboard
```

### Request with Token
```
Frontend Request
        ↓
Add token to Authorization header
        ↓
Backend receives request
        ↓
JwtAuthenticationFilter extracts token
        ↓
Validate token signature
        ↓
Check token matches User.activeToken
        ↓
Extract role from token
        ↓
Set authentication in SecurityContext
        ↓
SecurityConfig validates role
        ↓
Allow/Deny based on endpoint role requirement
```

### Logout Flow
```
User clicks Logout
        ↓
POST /api/auth/logout
        ↓
Clear User.activeToken
        ↓
Clear localStorage on frontend
        ↓
Redirect to /login
        ↓
Old tokens now return 401 (activeToken mismatch)
```

### Single-Tab Session Protection
```
Tab 1: User logs in
        ↓
activeToken = token1
        ↓
Tab 2: User logs in (same account)
        ↓
activeToken = token2 (token1 invalidated)
        ↓
Tab 1: Make request with token1
        ↓
Token valid? ✓ But doesn't match activeToken ✗
        ↓
Return 401 Unauthorized
        ↓
Tab 1: Auto logout, redirect to /login
```

---

## 🧪 Testing the Authentication System

### Test Scenario 1: Successful Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@gmail.com","password":"Admin@123"}'
```

Expected Response: 200 OK with JWT token

### Test Scenario 2: Invalid Credentials
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@gmail.com","password":"wrongpassword"}'
```

Expected Response: 401 Unauthorized

### Test Scenario 3: Unauthorized Role Access
```bash
# Login as USER
curl -X POST http://localhost:8080/api/auth/login \
  -d '{"email":"user@gmail.com","password":"User@123"}' \
  -H "Content-Type: application/json"

# Try to access ADMIN endpoint with USER token
curl -X GET http://localhost:8080/api/admin/dashboard \
  -H "Authorization: Bearer <USER_TOKEN>"
```

Expected Response: 403 Forbidden

### Test Scenario 4: Single-Tab Session Protection
1. Open browser Tab 1, login as ADMIN → activeToken = token1
2. Open browser Tab 2, login as ADMIN (same account) → activeToken = token2
3. In Tab 1, make API request with token1
4. Expected: 401 Unauthorized ("Session expired")

---

## 🔒 Security Best Practices Implemented

✅ **JWT Token Signing** - HS256 algorithm with strong secret key
✅ **Token Expiration** - 24-hour expiration with client-side validation
✅ **BCrypt Password Hashing** - Industry-standard password hashing
✅ **Single-Tab Session Protection** - Only latest token is valid
✅ **Stateless Authentication** - No server-side sessions
✅ **CSRF Disabled** - Safe for stateless API
✅ **Role-Based Access Control** - Endpoint-level authorization
✅ **Automatic Logout** - 401/403 triggers immediate logout
✅ **Secure Headers** - JWT in Authorization header
✅ **Input Validation** - Email, mobile, password validation

---

## 📋 Migration Checklist

- [x] Update User entity with activeToken field
- [x] Enhance JwtUtil for comprehensive token management
- [x] Create JWT authentication filter
- [x] Configure Spring Security with role-based access
- [x] Create custom exception classes
- [x] Create global exception handler
- [x] Create authentication controller with login/register/logout
- [x] Update authentication service
- [x] Create frontend API client with interceptors
- [x] Create AuthService for frontend
- [x] Create ProtectedRoute component
- [x] Create unauthorized page
- [x] Create enhanced login page
- [x] Create enhanced register page
- [x] Update App.js routing
- [x] Add comprehensive documentation

---

## 🚀 Deployment Notes

1. **Update application.properties:**
   ```properties
   spring.jpa.hibernate.ddl-auto=update
   spring.datasource.url=jdbc:mysql://localhost:3306/ecommerce
   spring.datasource.username=root
   spring.datasource.password=password
   ```

2. **Environment Variables:**
   - JWT_SECRET (keep secure)
   - DATABASE_URL
   - API_ENDPOINT

3. **Database Migration:**
   - Add `activeToken` column (LONGTEXT)
   - Add `lastLoginTime` column (TIMESTAMP)

4. **Frontend Configuration:**
   ```javascript
   REACT_APP_API_URL=http://localhost:8080
   ```

---

## 📞 Support & Troubleshooting

### Common Issues

**Issue: 401 Unauthorized for valid token**
- Check if token matches User.activeToken
- Verify token hasn't expired (24 hours)
- Ensure token format: `Bearer <token>`

**Issue: 403 Forbidden on accessible endpoint**
- Verify user role matches endpoint requirement
- Check SecurityConfig routing rules
- Confirm role is included in JWT claims

**Issue: Auto logout not working**
- Check axios interceptor is properly configured
- Verify 401/403 response status codes
- Ensure localStorage clearing logic is correct

---

## 📚 Additional Resources

- Spring Security Documentation: https://spring.io/projects/spring-security
- JWT.io: https://jwt.io
- React Router: https://reactrouter.com
- Axios: https://axios-http.com
- BCrypt: https://www.mindrot.org/projects/jbcrypt/

---

**Last Updated:** May 20, 2024
**Version:** 1.0
**Author:** Development Team
