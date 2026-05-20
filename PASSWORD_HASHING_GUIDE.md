# Password Hashing Implementation Guide

## Overview
Passwords are now securely stored using BCrypt hashing with separate tables for each user role (Customer, Vendor, Admin, Superadmin).

## Database Tables

### 1. **customer_password** table
- `id` (Primary Key)
- `user_id` (Foreign Key, Unique)
- `hashed_password` (TEXT, encrypted password)
- `created_at` (Timestamp)
- `updated_at` (Timestamp)

### 2. **vendor_password** table
- `id` (Primary Key)
- `user_id` (Foreign Key, Unique)
- `hashed_password` (TEXT, encrypted password)
- `created_at` (Timestamp)
- `updated_at` (Timestamp)

### 3. **admin_password** table
- `id` (Primary Key)
- `user_id` (Foreign Key, Unique)
- `hashed_password` (TEXT, encrypted password)
- `created_at` (Timestamp)
- `updated_at` (Timestamp)

### 4. **superadmin_password** table
- `id` (Primary Key)
- `user_id` (Foreign Key, Unique)
- `hashed_password` (TEXT, encrypted password)
- `created_at` (Timestamp)
- `updated_at` (Timestamp)

## Model Classes

### User.java
- **Changes**: Removed `password` field (no longer stores passwords)
- **Fields**: id, name, email, mobileNumber, role

### Password Model Classes (New)
- `CustomerPassword.java` - Stores customer passwords
- `VendorPassword.java` - Stores vendor passwords
- `AdminPassword.java` - Stores admin passwords
- `SuperadminPassword.java` - Stores superadmin passwords

Each password class includes:
- `userId` - Links to user
- `hashedPassword` - BCrypt hashed password
- `createdAt` - Record creation timestamp
- `updatedAt` - Record last update timestamp

## Repository Classes (New)

- `CustomerPasswordRepository` - Interface to access customer passwords
- `VendorPasswordRepository` - Interface to access vendor passwords
- `AdminPasswordRepository` - Interface to access admin passwords
- `SuperadminPasswordRepository` - Interface to access superadmin passwords

Each repository provides:
- `findByUserId(Long userId)` - Find password by user ID

## Service Classes

### PasswordService.java (New)
Utility service for password operations:

```java
// Hash a plain text password
String hashedPassword = passwordService.hashPassword(plainPassword);

// Verify password
boolean isValid = passwordService.verifyPassword(plainPassword, hashedPassword);
```

**Features**:
- Uses BCryptPasswordEncoder (Spring Security)
- Secure password hashing with salt
- Constant-time password verification (prevents timing attacks)

### UserService.java (Updated)
Updated registration and login flow:

#### Registration (registerUser)
```java
public String registerUser(User user, String plainPassword)
```
- Validates user role, email, mobile, password
- Saves user to `userapi` table (without password)
- Hashes password using BCrypt
- Saves hashed password to role-specific table

#### Login (loginUser)
```java
public String loginUser(String email, String plainPassword)
```
- Retrieves user from `userapi` table
- Fetches hashed password from role-specific table
- Verifies password using BCryptPasswordEncoder
- Generates JWT token on success

#### Login with Role (loginUserByRole)
```java
public String loginUserByRole(String email, String plainPassword, String role)
```
- Same as loginUser but also validates the role
- Ensures user is logging in with correct role

## Password Requirements

Passwords must contain:
- At least 1 uppercase letter (A-Z)
- At least 1 lowercase letter (a-z)
- At least 1 digit (0-9)
- At least 1 special character (@$!%*?&)
- Minimum 8 characters length

**Regex Pattern**: `^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[@$!%*?&]).{8,}$`

## How It Works

### Registration Flow
1. User submits registration form with plain password
2. UserService validates all fields
3. User saved to `userapi` table
4. Plain password hashed using BCrypt
5. Hashed password saved to appropriate role table
6. Plain password never stored

### Login Flow
1. User submits email and password
2. User retrieved from `userapi` table
3. Role determined from user record
4. Hashed password retrieved from role-specific table
5. BCrypt verifies plain password against hashed password
6. If valid, JWT token generated and returned
7. Invalid password rejected securely (same time comparison)

## Security Features

1. **BCrypt Hashing**
   - One-way hashing (cannot be reversed)
   - Automatic salt generation and storage
   - Configurable work factor (currently default)

2. **Separation of Concerns**
   - User data separate from password data
   - Role-specific password tables
   - Easier to audit and manage

3. **Timing Attack Prevention**
   - BCrypt's `matches()` method uses constant-time comparison
   - Prevents attackers from guessing passwords through timing analysis

4. **No Plain Text**
   - Passwords never stored in User table
   - Only hashed values in password tables
   - Even database admins cannot see passwords

5. **Automatic Timestamps**
   - Track when passwords were created/updated
   - Useful for security audits
   - Can enforce password change policies

## Configuration

### Spring Security Integration
The project uses `spring-boot-starter-security` which provides:
- BCryptPasswordEncoder bean
- Password encoding automatically managed
- Can be injected as dependency

### Future Enhancements
1. Password reset functionality with email verification
2. Password change history
3. Force password expiration (e.g., every 90 days)
4. Failed login attempt tracking
5. Account lockout after N failed attempts
6. Multi-factor authentication

## Testing

### Sample Registration
```json
POST /register
{
  "name": "John Doe",
  "email": "john@gmail.com",
  "mobileNumber": "9876543210",
  "role": "CUSTOMER",
  "plainPassword": "SecurePass123@"
}
```

### Sample Login
```json
POST /login
{
  "email": "john@gmail.com",
  "password": "SecurePass123@"
}
```

## API Controller Updates Required

Update your controller methods to accept plain password separately:

**Before**:
```java
@PostMapping("/register")
public String register(@RequestBody User user) {
    return userService.registerUser(user);
}
```

**After**:
```java
@PostMapping("/register")
public String register(@RequestBody RegistrationRequest request) {
    User user = new User();
    user.setName(request.getName());
    user.setEmail(request.getEmail());
    user.setMobileNumber(request.getMobileNumber());
    user.setRole(request.getRole());
    return userService.registerUser(user, request.getPassword());
}
```

## Database Migration

When deploying to existing database:
1. Create new password tables
2. For existing users, you'll need to:
   - Ask users to reset their passwords
   - Or manually hash existing passwords (if known)
3. Update application code
4. Test thoroughly before production deployment
