# Multi-Role Authentication System

This document explains the complete login and register system for all user roles in the QuickCart e-commerce platform.

## Supported Roles

The system supports 4 user roles:

1. **CUSTOMER** - Shoppers who browse and purchase products
2. **VENDOR** - Sellers who manage their store and inventory
3. **ADMIN** - Administrators who manage the platform
4. **SUPERADMIN** - Super administrators with full system control

## Frontend Routes

### Role Selection
- **Path**: `/roles`
- **Component**: `RoleSelectionPage.js`
- **Description**: Central hub where users can select their role and navigate to login/register

### Customer
- **Login**: `/customer-login` → `CustomerLoginPage.js`
- **Register**: `/register` → `RegisterPage.js`

### Vendor
- **Login**: `/vendor-login` → `VendorLoginPage.js`
- **Register**: `/vendor-register` → `VendorRegisterPage.js`

### Admin
- **Login**: `/admin-login` → `AdminLoginPage.js`
- **Register**: `/admin-register` → `AdminRegisterPage.js`

### Superadmin
- **Login**: `/superadmin-login` → `SuperadminLoginPage.js`
- **Register**: `/superadmin-register` → `SuperadminRegisterPage.js`

## Backend Endpoints

### User Registration

#### General Registration (with role in body)
```
POST /users/register
Body: {
  "name": "John Doe",
  "email": "john@gmail.com",
  "mobileNumber": "9876543210",
  "password": "SecurePass@123",
  "role": "CUSTOMER"
}
```

#### Role-Specific Registration Endpoints
```
POST /users/register/customer
POST /users/register/vendor
POST /users/register/admin
POST /users/register/superadmin
```

### User Login

#### General Login (with role in URL)
```
POST /users/login/{role}
Body: {
  "email": "john@gmail.com",
  "password": "SecurePass@123"
}
```

Example:
```
POST /users/login/CUSTOMER
POST /users/login/VENDOR
POST /users/login/ADMIN
POST /users/login/SUPERADMIN
```

#### Generic Login (returns token with role)
```
POST /users/login
Body: {
  "email": "john@gmail.com",
  "password": "SecurePass@123"
}
```

## Validation Rules

### Email Validation
- Must be a valid Gmail address
- Must end with `@gmail.com`
- Must be unique (no duplicates)

### Mobile Number Validation
- Must be exactly 10 digits
- Must contain only numbers

### Password Validation
- Minimum 8 characters
- Must contain at least 1 uppercase letter (A-Z)
- Must contain at least 1 lowercase letter (a-z)
- Must contain at least 1 digit (0-9)
- Must contain at least 1 special character (@$!%*?&)

**Example valid password**: `SecurePass@123`

## JWT Token Structure

The JWT token returned on successful login contains:
- **Subject (sub)**: User's email
- **Role (role)**: User's role (CUSTOMER, VENDOR, ADMIN, SUPERADMIN)
- **Issued At (iat)**: Token creation time
- **Expiration (exp)**: Token expiration (1 hour from creation)

## LocalStorage Data

After successful login, the following data is stored in browser localStorage:

```javascript
localStorage.setItem("token", "JWT_TOKEN_HERE");      // JWT Token
localStorage.setItem("role", "CUSTOMER");              // User Role
localStorage.setItem("username", "john@gmail.com");    // User's email
```

## Login and Register Flow

### Customer Registration Flow
1. User navigates to `/roles`
2. Clicks "Register" under Customer
3. Fills in: Name, Email, Mobile, Password
4. System validates input
5. Creates account with role = "CUSTOMER"
6. Redirects to `/customer-login`

### Customer Login Flow
1. User navigates to `/customer-login`
2. Enters Email and Password
3. System validates credentials with role check
4. Generates JWT token with role embedded
5. Stores token, role, and username in localStorage
6. Redirects based on pending product or to home

### Vendor Registration Flow
1. User navigates to `/roles`
2. Clicks "Register" under Vendor
3. Fills in: Name, Email, Mobile, Password
4. System validates input
5. Creates account with role = "VENDOR"
6. Redirects to `/vendor-login`

### Vendor Login Flow
1. User navigates to `/vendor-login`
2. Enters Email and Password
3. System validates credentials and role
4. Generates JWT token with VENDOR role
5. Stores token and role in localStorage
6. Redirects to `/vendor-dashboard` (to be created)

### Admin Registration & Login
Similar to Vendor, but with role = "ADMIN"
- Register: `/admin-register` → `/admin-login`
- Dashboard: `/admin-dashboard` (to be created)

### Superadmin Registration & Login
Similar to Vendor, but with role = "SUPERADMIN"
- Register: `/superadmin-register` → `/superadmin-login`
- Dashboard: `/superadmin-dashboard` (to be created)

## Security Considerations

1. **Password Hashing**: Currently using plain text comparison (MUST be changed to bcrypt in production)
2. **JWT Secret**: Change the SECRET in `JwtUtil.java` to a strong, unique key
3. **HTTPS**: Always use HTTPS in production
4. **Token Validation**: Validate JWT token on every protected endpoint
5. **CORS**: Currently allowing all origins with `@CrossOrigin("*")` - restrict in production

## API Response Examples

### Successful Registration
```
Status: 200
Response: "User Registered Successfully"
```

### Successful Login
```
Status: 200
Response: "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJqb2huQGdtYWlsLmNvbSIsInJvbGUiOiJDVVNUT01FUiIsImlhdCI6MTcxNjEyMzQ1NiwiZXhwIjoxNzE2MTI3MDU2fQ.xyz..."
```

### Validation Errors
```
Status: 200
Response: "Email must contain @gmail.com"
Response: "Mobile number must be exactly 10 digits"
Response: "Password must contain uppercase, lowercase, number, special character and minimum 8 characters"
Response: "Email Already Exists"
```

### Failed Login
```
Status: 200
Response: "Invalid Email, Password, or Role"
```

## Database Schema

### User Table (userapi)
```sql
CREATE TABLE userapi (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255),
    email VARCHAR(255) UNIQUE NOT NULL,
    mobile_number VARCHAR(10),
    password VARCHAR(255),
    role VARCHAR(20)
);
```

## Future Enhancements

1. **Add Password Hashing**: Implement BCrypt for password security
2. **Add Email Verification**: Send verification emails during registration
3. **Add Role-Based Access Control (RBAC)**: Create middleware to verify role on protected routes
4. **Add Dashboard Pages**: Create dashboard pages for each role
5. **Add Password Reset**: Implement forgot password functionality
6. **Add Token Refresh**: Implement JWT token refresh mechanism
7. **Add Rate Limiting**: Prevent brute force attacks on login
8. **Add Audit Logging**: Log all authentication events
9. **Add Two-Factor Authentication (2FA)**: Add SMS/email OTP verification
10. **Add User Profile Management**: Allow users to update their information

## Testing the System

### Using Postman or similar tools:

1. **Register a Customer**
   ```
   POST http://localhost:8080/users/register/customer
   {
     "name": "Test Customer",
     "email": "customer@gmail.com",
     "mobileNumber": "9876543210",
     "password": "TestPass@123"
   }
   ```

2. **Login as Customer**
   ```
   POST http://localhost:8080/users/login/CUSTOMER
   {
     "email": "customer@gmail.com",
     "password": "TestPass@123"
   }
   ```

3. **Register a Vendor**
   ```
   POST http://localhost:8080/users/register/vendor
   {
     "name": "Test Vendor",
     "email": "vendor@gmail.com",
     "mobileNumber": "9876543211",
     "password": "VendorPass@123"
   }
   ```

4. **Login as Vendor**
   ```
   POST http://localhost:8080/users/login/VENDOR
   {
     "email": "vendor@gmail.com",
     "password": "VendorPass@123"
   }
   ```

## Troubleshooting

### Token not working
- Ensure token is passed in Authorization header: `Bearer <token>`
- Check token expiration (1 hour)
- Verify JWT secret key matches in backend

### CORS errors
- Ensure backend allows your frontend domain
- Check @CrossOrigin annotation in controller

### Login fails with correct credentials
- Verify user exists in database
- Check role matches in request
- Ensure database connection is active

## Files Modified

### Backend
- `UserController.java` - Added role-specific endpoints
- `UserService.java` - Enhanced validation and role-based login
- `JwtUtil.java` - Added role to JWT token

### Frontend
- `App.js` - Added routes for all role-based pages
- `Navbar.js` - Updated login link to role selection
- `RoleSelectionPage.js` - New role selection hub
- `AdminLoginPage.js` - New admin login page
- `AdminRegisterPage.js` - New admin registration page
- `VendorLoginPage.js` - New vendor login page
- `VendorRegisterPage.js` - New vendor registration page
- `SuperadminLoginPage.js` - New superadmin login page
- `SuperadminRegisterPage.js` - New superadmin registration page
