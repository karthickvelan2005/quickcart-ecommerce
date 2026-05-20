# Multi-Role Authentication Architecture & Quick Reference

## System Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                      FRONTEND (React)                            │
├─────────────────────────────────────────────────────────────────┤
│                                                                   │
│  Home Page (/)  ──→  Navbar  ──→  Login/Sign In                 │
│                                    ↓                              │
│                        RoleSelectionPage (/roles)                │
│                              │                                    │
│        ┌─────────────────────┼─────────────────────┐            │
│        ↓                     ↓                     ↓              │
│    CUSTOMER            VENDOR              ADMIN/SUPERADMIN      │
│        │                     │                     │              │
│   ┌────┴────┐           ┌────┴────┐          ┌────┴────┐        │
│   ↓         ↓           ↓         ↓          ↓         ↓         │
│  Login  Register      Login  Register      Login  Register       │
│   ↓         ↓           ↓         ↓          ↓         ↓         │
│  /customer- /register   /vendor- /vendor-   /admin-  /admin-    │
│   login               login    register    login    register    │
│   ↓         ↓           ↓         ↓          ↓         ↓         │
│  [Store JWT Token + Role in localStorage]                        │
│   ↓                                                               │
│  [Navigate to dashboard]                                         │
│                                                                   │
└─────────────────────────────────────────────────────────────────┘
                              ↑ API Calls ↓
┌─────────────────────────────────────────────────────────────────┐
│                      BACKEND (Spring Boot)                       │
├─────────────────────────────────────────────────────────────────┤
│                                                                   │
│  UserController (/users)                                        │
│  ├── POST /register/customer     ──→ UserService                │
│  ├── POST /register/vendor                    ├── Validate      │
│  ├── POST /register/admin                     ├── Save User    │
│  ├── POST /register/superadmin                └── Return Status │
│  ├── POST /login/CUSTOMER        ──→ UserService                │
│  ├── POST /login/VENDOR                       ├── Check Email   │
│  ├── POST /login/ADMIN                        ├── Check Password│
│  ├── POST /login/SUPERADMIN                   ├── Check Role    │
│  └── POST /login                              └── Generate JWT  │
│                                                                   │
│  JwtUtil                                                         │
│  ├── generateTokenWithRole()  ──→ JWT with role claim           │
│  ├── extractEmail()            ──→ Get email from token         │
│  ├── extractRole()             ──→ Get role from token          │
│  └── validateToken()           ──→ Verify token signature       │
│                                                                   │
│  User Model (Entity)                                            │
│  ├── id                                                          │
│  ├── name                                                        │
│  ├── email (unique)                                              │
│  ├── mobileNumber                                                │
│  ├── password                                                    │
│  └── role (CUSTOMER/VENDOR/ADMIN/SUPERADMIN)                   │
│                                                                   │
│  Database (MySQL)                                                │
│  └── userapi table (stores all users)                           │
│                                                                   │
└─────────────────────────────────────────────────────────────────┘
```

## User Registration Flow

```
User clicks "Register" 
         ↓
Select Role (Customer/Vendor/Admin/Superadmin)
         ↓
Fill Registration Form
  - Name
  - Email (Gmail only)
  - Mobile (10 digits)
  - Password (Strong)
         ↓
Submit to Backend
  POST /users/register/{role}
         ↓
Backend Validation
  ✓ Check if email exists
  ✓ Validate email format (@gmail.com)
  ✓ Validate mobile (10 digits)
  ✓ Validate password strength
         ↓
  ✗ Return error message if any validation fails
         ↓
Save User to Database
  - Set role = specified role
  - Store password (PLAIN TEXT - needs bcrypt!)
         ↓
Return Success Message
         ↓
Frontend: Show success alert
         ↓
Redirect to Role-Specific Login Page
         ↓
User ready to login
```

## User Login Flow

```
User clicks "Login" 
         ↓
Select Role or Navigate to Role-Specific Login
         ↓
Fill Login Form
  - Email
  - Password
         ↓
Submit to Backend
  POST /users/login/{role}
  {
    "email": "user@gmail.com",
    "password": "SecurePass@123"
  }
         ↓
Backend Authentication
  ✓ Find user by email
  ✓ Compare password (PLAIN TEXT - needs bcrypt!)
  ✓ Verify role matches
         ↓
  ✗ If any check fails: Return "Invalid Email, Password, or Role"
         ↓
Generate JWT Token with Role
  Token Payload:
  {
    "sub": "user@gmail.com",
    "role": "CUSTOMER|VENDOR|ADMIN|SUPERADMIN",
    "iat": 1716123456,
    "exp": 1716127056
  }
         ↓
Return JWT Token to Frontend
         ↓
Frontend: Store in localStorage
  localStorage.setItem("token", "<JWT_TOKEN>");
  localStorage.setItem("role", "<ROLE>");
  localStorage.setItem("username", "<EMAIL>");
         ↓
Show "Login Successful" alert
         ↓
Redirect to Role-Specific Dashboard
  (Dashboards not yet created)
         ↓
User is now authenticated!
```

## Role-Specific Endpoints

### CUSTOMER
```
Register: POST /users/register/customer
Login:    POST /users/login/CUSTOMER
```

### VENDOR
```
Register: POST /users/register/vendor
Login:    POST /users/login/VENDOR
```

### ADMIN
```
Register: POST /users/register/admin
Login:    POST /users/login/ADMIN
```

### SUPERADMIN
```
Register: POST /users/register/superadmin
Login:    POST /users/login/SUPERADMIN
```

## Validation Rules Quick Reference

```
EMAIL
├─ Must be Gmail (@gmail.com)
├─ Must be unique
└─ Regex: ^[A-Za-z0-9+_.-]+@gmail\.com$

MOBILE
├─ Must be exactly 10 digits
├─ Numbers only
└─ Regex: ^[0-9]{10}$

PASSWORD
├─ Minimum 8 characters
├─ At least 1 UPPERCASE letter (A-Z)
├─ At least 1 lowercase letter (a-z)
├─ At least 1 digit (0-9)
├─ At least 1 special character (@$!%*?&)
└─ Regex: ^(?=.*[A-Z])(?=.*[a-z])(?=.*\d)(?=.*[@$!%*?&]).{8,}$

Examples:
✓ SecurePass@123
✓ MyPassword@456
✓ Test@Pass789
✗ password123 (no uppercase, no special)
✗ PASSWORD@123 (no lowercase)
✗ Pass@123 (7 chars, too short)
```

## Frontend Routes Map

```
/                           Home Page
/roles                      Role Selection Hub
/customer-login             Customer Login
/register                   Customer Register
/vendor-login               Vendor Login
/vendor-register            Vendor Register
/admin-login                Admin Login
/admin-register             Admin Register
/superadmin-login           Superadmin Login
/superadmin-register        Superadmin Register
/login                      Original Login (keep for compatibility)
```

## API Response Examples

### Success - Registration
```
Status: 200 OK
Body: "User Registered Successfully"
```

### Success - Login
```
Status: 200 OK
Body: "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJ..."
      (JWT Token containing email and role)
```

### Error - Invalid Email Format
```
Status: 200 OK
Body: "Email must contain @gmail.com"
```

### Error - Invalid Mobile
```
Status: 200 OK
Body: "Mobile number must be exactly 10 digits"
```

### Error - Weak Password
```
Status: 200 OK
Body: "Password must contain uppercase, lowercase, number, special character and minimum 8 characters"
```

### Error - Email Already Exists
```
Status: 200 OK
Body: "Email Already Exists"
```

### Error - Invalid Login Credentials
```
Status: 200 OK
Body: "Invalid Email, Password, or Role"
```

## Browser LocalStorage After Login

```
Key: "token"
Value: "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJqb2huQGdtYWlsLmNvbSIsInJvbGUiOiJDVVNUT01FUiIsImlhdCI6MTcxNjEyMzQ1NiwiZXhwIjoxNzE2MTI3MDU2fQ.xyz..."

Key: "role"
Value: "CUSTOMER" | "VENDOR" | "ADMIN" | "SUPERADMIN"

Key: "username"
Value: "user@gmail.com"
```

## JWT Token Decoded

```json
{
  "alg": "HS256",
  "typ": "JWT"
}
.
{
  "sub": "john@gmail.com",
  "role": "CUSTOMER",
  "iat": 1716123456,
  "exp": 1716127056
}
.
[Signature]
```

## File Organization

```
Backend/
├── config/
│   └── JwtUtil.java ← Role support added
├── controller/
│   └── UserController.java ← Role endpoints added
├── service/
│   └── UserService.java ← Role validation added
└── model/
    └── User.java (unchanged)

Frontend/
├── App.js ← All routes added
├── components/
│   └── Navbar.js ← Link to /roles added
└── pages/
    ├── RoleSelectionPage.js ← NEW
    ├── AdminLoginPage.js ← NEW
    ├── AdminRegisterPage.js ← NEW
    ├── VendorLoginPage.js ← NEW
    ├── VendorRegisterPage.js ← NEW
    ├── SuperadminLoginPage.js ← NEW
    ├── SuperadminRegisterPage.js ← NEW
    ├── CustomerLoginPage.js (unchanged)
    └── RegisterPage.js (unchanged)
```

## Getting Started

1. **Start Backend**
   ```bash
   cd backend
   mvn spring-boot:run
   # Runs on http://localhost:8080
   ```

2. **Start Frontend**
   ```bash
   cd frontend
   npm start
   # Runs on http://localhost:3000
   ```

3. **Navigate to Role Selection**
   ```
   http://localhost:3000/roles
   ```

4. **Register a Test User**
   - Choose a role
   - Fill the form with valid data
   - Login with the credentials

## Security Checklist

- [ ] Hash passwords with BCrypt
- [ ] Use environment variables for JWT secret
- [ ] Restrict CORS to frontend domain only
- [ ] Add rate limiting to login endpoint
- [ ] Add email verification during registration
- [ ] Implement token refresh mechanism
- [ ] Add role-based access control middleware
- [ ] Add audit logging for auth events
- [ ] Use HTTPS in production
- [ ] Add 2FA for admin/superadmin roles

---

**Status**: ✅ Complete Multi-Role Authentication System
**Last Updated**: May 19, 2026
