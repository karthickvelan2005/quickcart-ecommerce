# Configuration & Integration Reference

## 🔧 Backend Configuration

### application.properties
```properties
# Server Configuration
server.port=8080
server.servlet.context-path=/

# Database Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/ecommerce
spring.datasource.username=root
spring.datasource.password=password

# JPA/Hibernate Configuration
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect
spring.jpa.properties.hibernate.format_sql=true

# Logging
logging.level.root=INFO
logging.level.com.quickcart.backend=DEBUG
logging.level.org.springframework.security=DEBUG

# CORS Configuration
server.servlet.session.tracking-modes=none
```

### pom.xml Dependencies (Verify)
```xml
<!-- Spring Boot Starters -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>

<!-- JWT -->
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-api</artifactId>
    <version>0.12.3</version>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-impl</artifactId>
    <version>0.12.3</version>
    <scope>runtime</scope>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-jackson</artifactId>
    <version>0.12.3</version>
    <scope>runtime</scope>
</dependency>

<!-- MySQL -->
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <scope>runtime</scope>
</dependency>
```

---

## 🎨 Frontend Configuration

### .env
```
REACT_APP_API_URL=http://localhost:8080
REACT_APP_JWT_EXPIRATION=86400000
```

### package.json Dependencies (Verify)
```json
{
  "dependencies": {
    "react": "^18.2.0",
    "react-dom": "^18.2.0",
    "react-router-dom": "^6.14.0",
    "axios": "^1.4.0"
  }
}
```

---

## 🔄 Single-Tab Session Protection - How It Works

### Scenario 1: Normal Login
```
User: john@gmail.com
Password: SecurePass@123
Role: USER

Backend:
1. Validate credentials
2. Generate JWT token (token1)
3. Find User in database
4. UPDATE userapi SET activeToken = 'token1' WHERE email = 'john@gmail.com'
5. Return token1 to frontend

Frontend:
1. Receive token1
2. localStorage.setItem('authToken', token1)
3. Make requests with Authorization: Bearer token1
4. Backend validates: token1 == User.activeToken ✓
5. Request succeeds
```

### Scenario 2: Same User Logs In From Another Tab (Single-Tab Protection)

```
Tab 1: User logged in with token1, activeToken = token1
Tab 2: User enters credentials and clicks Login

Backend (Tab 2):
1. Validate credentials
2. Generate JWT token (token2)
3. Find User in database
4. UPDATE userapi SET activeToken = 'token2' WHERE email = 'john@gmail.com'
   [token1 is now replaced in database]
5. Return token2 to frontend

Frontend (Tab 2):
1. Receive token2
2. localStorage.setItem('authToken', token2)
3. Redirect to dashboard
4. Tab 2 now works normally with token2

Backend (Tab 1 - Meanwhile):
1. User makes API request with Authorization: Bearer token1
2. JWT Filter extracts token1
3. Validates token1: signature ✓, expiration ✓
4. Finds User in database
5. Checks: token1 == User.activeToken ?
   token1 != token2 ✗
6. Token mismatch detected!
7. Send 401 Unauthorized: "Session expired. Please login again"

Frontend (Tab 1):
1. Receive 401 response
2. Axios interceptor catches 401
3. Clear localStorage
4. Redirect to /login
5. Show error message
6. User must login again
```

### Scenario 3: User Logs Out

```
User: john@gmail.com
Current Token: token1

Frontend:
1. Click Logout button
2. POST /api/auth/logout with Authorization: Bearer token1

Backend:
1. Extract token1 from header
2. Find User: john@gmail.com
3. UPDATE userapi SET activeToken = NULL WHERE email = 'john@gmail.com'
4. Return success message

Frontend:
1. Receive success response
2. localStorage.removeItem('authToken')
3. localStorage.removeItem('userRole')
4. Redirect to /login

If user tries to use old token1:
1. POST /api/profile with Authorization: Bearer token1
2. Backend finds User
3. Checks: token1 == User.activeToken ?
   token1 != NULL ✗
4. Send 401 Unauthorized: "Session expired. Please login again"
```

### Scenario 4: Different Users

```
User A: alice@gmail.com
Token: tokenA
activeToken in DB: tokenA

User B: bob@gmail.com
Token: tokenB
activeToken in DB: tokenB

User A Makes Request:
1. POST /api/user/profile with Bearer tokenA
2. JWT Filter extracts tokenA
3. Extracts email: alice@gmail.com from token claims
4. Finds User alice in database
5. Checks: tokenA == alice.activeToken ✓
6. Request succeeds

User B Makes Request:
1. POST /api/user/profile with Bearer tokenB
2. JWT Filter extracts tokenB
3. Extracts email: bob@gmail.com from token claims
4. Finds User bob in database
5. Checks: tokenB == bob.activeToken ✓
6. Request succeeds

[Independent sessions - both can be logged in simultaneously]
```

---

## 🔐 Role-Based Access Control Flow

### Request to Protected Endpoint

```
User with ADMIN role tries to access /api/admin/dashboard

Frontend:
1. GET /api/admin/dashboard
2. Authorization: Bearer <ADMIN_TOKEN>
3. Cookie: (none, stateless)

Backend:
1. JwtAuthenticationFilter intercepts
2. Extracts token from header ✓
3. Validates token signature ✓
4. Validates token not expired ✓
5. Extracts claims:
   - email: admin@gmail.com
   - role: ADMIN
6. Finds User in DB ✓
7. Checks activeToken match ✓
8. Creates UsernamePasswordAuthenticationToken
9. Sets authorities: [ROLE_ADMIN]
10. SecurityContext has authentication ✓

RequestMatcher Phase:
11. Incoming request: /api/admin/dashboard
12. Security rule: requestMatchers("/api/admin/**").hasRole("ADMIN")
13. Check authorities: [ROLE_ADMIN] contains ROLE_ADMIN? YES ✓
14. ALLOWED

Controller:
15. Handler processes request
16. Return response with 200 OK
```

### Invalid Role Access

```
User with USER role tries to access /api/admin/dashboard

Frontend:
1. GET /api/admin/dashboard
2. Authorization: Bearer <USER_TOKEN>

Backend:
1. JwtAuthenticationFilter intercepts
2. Extracts token from header ✓
3. Validates token ✓
4. Extracts claims:
   - email: user@gmail.com
   - role: USER
5. Creates UsernamePasswordAuthenticationToken
6. Sets authorities: [ROLE_USER]

RequestMatcher Phase:
7. Incoming request: /api/admin/dashboard
8. Security rule: requestMatchers("/api/admin/**").hasRole("ADMIN")
9. Check authorities: [ROLE_USER] contains ROLE_ADMIN? NO ✗
10. DENIED

CustomAccessDeniedHandler:
11. Response Status: 403 Forbidden
12. Response Body:
    {
        "status": 403,
        "message": "Access Denied",
        "timestamp": "2024-05-20T10:30:45"
    }

Frontend:
13. Receive 403 response
14. Axios interceptor catches 403
15. Redirect to /unauthorized
16. Show "Access Denied" message
```

---

## 💾 Database Schema - Single-Tab Protection

### Before Implementation
```sql
CREATE TABLE userapi (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255),
    email VARCHAR(255) UNIQUE,
    mobileNumber VARCHAR(10),
    role VARCHAR(50)
);
```

### After Implementation
```sql
ALTER TABLE userapi ADD COLUMN activeToken LONGTEXT;
ALTER TABLE userapi ADD COLUMN lastLoginTime TIMESTAMP;

-- Updated Table
CREATE TABLE userapi (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255),
    email VARCHAR(255) UNIQUE,
    mobileNumber VARCHAR(10),
    role VARCHAR(50) NOT NULL,
    activeToken LONGTEXT,          -- NEW: Stores current JWT
    lastLoginTime TIMESTAMP         -- NEW: Tracks login time
);
```

### Example Data
```sql
-- User A: Single Tab
INSERT INTO userapi VALUES (
    1, 
    'John Doe', 
    'john@gmail.com', 
    '9876543210', 
    'USER',
    'eyJhbGciOiJIUzI1NiJ9...',  -- activeToken
    '2024-05-20 10:30:45'        -- lastLoginTime
);

-- User A logs in from another tab
UPDATE userapi SET 
    activeToken = 'eyJhbGciOiJIUzI1NiJ9...',  -- NEW TOKEN
    lastLoginTime = '2024-05-20 10:35:12'
WHERE email = 'john@gmail.com';
-- Previous token is replaced, old tab receives 401
```

---

## 🎯 JWT Token Structure

### Token Composition
```
Header.Payload.Signature
```

### Header
```json
{
    "alg": "HS256",
    "typ": "JWT"
}
```

### Payload
```json
{
    "sub": "john@gmail.com",      // email
    "role": "USER",                // user role
    "iat": 1684935600,             // issued at
    "exp": 1685022000              // expiration (24 hours later)
}
```

### Signature
```
HMACSHA256(
    base64UrlEncode(header) + "." + base64UrlEncode(payload),
    "quickcartsecretkeyquickcartsecretkeylonger"
)
```

### Complete Token Example
```
eyJhbGciOiJIUzI1NiJ9
.
eyJzdWIiOiJqb2huQGdtYWlsLmNvbSIsInJvbGUiOiJVU0VSIiwiaWF0IjoxNjg0OTM1NjAwLCJleHAiOjE2ODUwMjIwMDB9
.
-cVe7Dp3c6hC_kLr2yJh_xL5pQjX6Hy9mK2JqN8oL4I
```

---

## 📊 Request/Response Flow Charts

### Successful Login
```
Client                          Backend
  |                              |
  |--1. POST /api/auth/login-->  |
  |     {email, password}        |
  |                              |--2. Validate credentials
  |                              |--3. Generate JWT
  |                              |--4. Update activeToken in DB
  |  <--5. 200 OK + token--------|
  |     {token, role, etc}       |
  |                              |
```

### Protected API Request
```
Client                          Backend
  |                              |
  |--1. GET /api/user/profile--> |
  |     Authorization: Bearer X  |
  |                              |--2. Extract token
  |                              |--3. Validate signature
  |                              |--4. Check expiration
  |                              |--5. Check activeToken match
  |                              |--6. Validate role
  |  <--7. 200 OK + data---------|
  |     {profile data}           |
  |                              |
```

### Failed Auth Request
```
Client                          Backend
  |                              |
  |--1. GET /api/admin/dash----> |
  |     Authorization: Bearer X  |
  |     (USER token, not ADMIN)  |
  |                              |--2. Extract token
  |                              |--3. Validate OK ✓
  |                              |--4. Check role
  |                              |--5. Role mismatch ✗
  |  <--6. 403 Forbidden---------|
  |     {error message}          |
  |                              |
```

---

## ⚙️ Security Layers

### Layer 1: Transport Security
```
✓ HTTPS (in production)
✓ Bearer token in header (not in URL)
✓ Secure localStorage (JavaScript accessible only)
```

### Layer 2: Token Security
```
✓ HS256 signature verification
✓ 24-hour expiration
✓ Secure secret key (32+ bytes)
✓ Claims validation (email, role)
```

### Layer 3: Session Security
```
✓ Stateless (no server-side sessions)
✓ Single-tab protection (activeToken check)
✓ Token mismatch detection
✓ Automatic token invalidation on login
```

### Layer 4: Access Control
```
✓ Role-based endpoint authorization
✓ RequestMatcher validation
✓ CustomAccessDeniedHandler
✓ Error message sanitization
```

---

## 🔄 Token Lifecycle

### Timeline
```
Time 0:     Token generated
            exp = current_time + 24 hours

Time 12h:   Token is valid, activeToken matches
            Request succeeds

Time 23h:   Token is still valid
            Request succeeds

Time 24h:   Token EXPIRED
            validateToken() returns false
            Return 401 Unauthorized
            User must login again

OR

Time 1h:    Same user logs in from another tab
            New token generated
            activeToken = new_token
            Old token still valid but doesn't match activeToken
            Return 401 "Session expired"
            Old tab receives logout
```

---

## 🧪 Testing Command Reference

### Test Registration
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Test User",
    "email": "test@gmail.com",
    "password": "Test@1234",
    "mobileNumber": "9876543210",
    "role": "USER"
  }'
```

### Test Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@gmail.com",
    "password": "Test@1234"
  }' \
  -v
# Save the token from response
```

### Test Protected Endpoint
```bash
curl -X GET http://localhost:8080/api/user/profile \
  -H "Authorization: Bearer <YOUR_TOKEN>" \
  -v
```

### Test Invalid Token
```bash
curl -X GET http://localhost:8080/api/user/profile \
  -H "Authorization: Bearer invalid.token.here" \
  -v
# Should return 401
```

### Test Role Mismatch
```bash
# Get USER token
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"user@gmail.com","password":"User@1234"}' \
  -v
# Save USER_TOKEN

# Try to access ADMIN endpoint
curl -X GET http://localhost:8080/api/admin/dashboard \
  -H "Authorization: Bearer <USER_TOKEN>" \
  -v
# Should return 403
```

---

## 📝 Integration Checklist

- [ ] Database migrations executed
  - [ ] activeToken column added
  - [ ] lastLoginTime column added

- [ ] Backend compiled
  - [ ] All new classes created
  - [ ] No compilation errors
  - [ ] Tests pass

- [ ] Frontend built
  - [ ] All components created
  - [ ] No build errors
  - [ ] CSS properly imported

- [ ] Configuration done
  - [ ] application.properties configured
  - [ ] .env configured
  - [ ] API URL correct

- [ ] Testing completed
  - [ ] Registration works
  - [ ] Login works
  - [ ] Token stored correctly
  - [ ] Protected routes work
  - [ ] Role validation works
  - [ ] Single-tab protection works

---

**This configuration ensures enterprise-grade security with single-tab session protection!**
