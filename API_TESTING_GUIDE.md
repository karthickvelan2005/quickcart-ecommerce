# API Testing Guide - Multi-Role Authentication

## Test Server Setup

Ensure your backend is running:
```bash
cd backend
mvn spring-boot:run
```

Backend runs on: `http://localhost:8080`

## CUSTOMER Role - Complete Flow

### 1. Register Customer

**Endpoint**: `POST http://localhost:8080/users/register/customer`

**Using cURL**:
```bash
curl -X POST http://localhost:8080/users/register/customer \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Customer",
    "email": "johncustomer@gmail.com",
    "mobileNumber": "9876543210",
    "password": "CustomerPass@123"
  }'
```

**Using Postman**:
1. Create new POST request
2. URL: `http://localhost:8080/users/register/customer`
3. Body (JSON):
```json
{
  "name": "John Customer",
  "email": "johncustomer@gmail.com",
  "mobileNumber": "9876543210",
  "password": "CustomerPass@123"
}
```
4. Click Send

**Expected Response**:
```
Status: 200 OK
Body: "User Registered Successfully"
```

### 2. Login Customer

**Endpoint**: `POST http://localhost:8080/users/login/CUSTOMER`

**Using cURL**:
```bash
curl -X POST http://localhost:8080/users/login/CUSTOMER \
  -H "Content-Type: application/json" \
  -d '{
    "email": "johncustomer@gmail.com",
    "password": "CustomerPass@123"
  }'
```

**Using Postman**:
1. Create new POST request
2. URL: `http://localhost:8080/users/login/CUSTOMER`
3. Body (JSON):
```json
{
  "email": "johncustomer@gmail.com",
  "password": "CustomerPass@123"
}
```
4. Click Send

**Expected Response**:
```
Status: 200 OK
Body: eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJqb2huY3VzdG9tZXJAZ21haWwuY29tIiwicm9sZSI6IkNVU1RPTUVSIiwiaWF0IjoxNzE2MTIzNDU2LCJleHAiOjE3MTYxMjcwNTZ9.XYZ...
```

**Copy the JWT token** for later use

---

## VENDOR Role - Complete Flow

### 1. Register Vendor

**Endpoint**: `POST http://localhost:8080/users/register/vendor`

**Using Postman**:
1. URL: `http://localhost:8080/users/register/vendor`
2. Body (JSON):
```json
{
  "name": "Acme Store",
  "email": "vendor@gmail.com",
  "mobileNumber": "9876543211",
  "password": "VendorPass@123"
}
```

**Expected Response**:
```
"User Registered Successfully"
```

### 2. Login Vendor

**Endpoint**: `POST http://localhost:8080/users/login/VENDOR`

**Using Postman**:
1. URL: `http://localhost:8080/users/login/VENDOR`
2. Body (JSON):
```json
{
  "email": "vendor@gmail.com",
  "password": "VendorPass@123"
}
```

**Expected Response**: JWT Token

---

## ADMIN Role - Complete Flow

### 1. Register Admin

**Endpoint**: `POST http://localhost:8080/users/register/admin`

**Postman Body**:
```json
{
  "name": "Admin User",
  "email": "admin@gmail.com",
  "mobileNumber": "9876543212",
  "password": "AdminPass@123"
}
```

**Expected Response**:
```
"User Registered Successfully"
```

### 2. Login Admin

**Endpoint**: `POST http://localhost:8080/users/login/ADMIN`

**Postman Body**:
```json
{
  "email": "admin@gmail.com",
  "password": "AdminPass@123"
}
```

**Expected Response**: JWT Token

---

## SUPERADMIN Role - Complete Flow

### 1. Register Superadmin

**Endpoint**: `POST http://localhost:8080/users/register/superadmin`

**Postman Body**:
```json
{
  "name": "Super Admin",
  "email": "superadmin@gmail.com",
  "mobileNumber": "9876543213",
  "password": "SuperPass@123"
}
```

**Expected Response**:
```
"User Registered Successfully"
```

### 2. Login Superadmin

**Endpoint**: `POST http://localhost:8080/users/login/SUPERADMIN`

**Postman Body**:
```json
{
  "email": "superadmin@gmail.com",
  "password": "SuperPass@123"
}
```

**Expected Response**: JWT Token

---

## Generic Login (Detect Role)

**Endpoint**: `POST http://localhost:8080/users/login`

This endpoint returns JWT with the user's actual role

**Postman Body**:
```json
{
  "email": "johncustomer@gmail.com",
  "password": "CustomerPass@123"
}
```

**Expected Response**: JWT Token with role included

---

## Validation Error Tests

### Test 1: Invalid Email Format

**Endpoint**: `POST http://localhost:8080/users/register/customer`

**Invalid Email** (not Gmail):
```json
{
  "name": "Test User",
  "email": "test@yahoo.com",
  "mobileNumber": "9876543210",
  "password": "TestPass@123"
}
```

**Response**:
```
"Email must contain @gmail.com"
```

### Test 2: Invalid Mobile Number

**Endpoint**: `POST http://localhost:8080/users/register/customer`

**Invalid Mobile** (9 digits instead of 10):
```json
{
  "name": "Test User",
  "email": "test@gmail.com",
  "mobileNumber": "987654321",
  "password": "TestPass@123"
}
```

**Response**:
```
"Mobile number must be exactly 10 digits"
```

### Test 3: Weak Password

**Endpoint**: `POST http://localhost:8080/users/register/customer`

**Weak Password** (no uppercase):
```json
{
  "name": "Test User",
  "email": "test@gmail.com",
  "mobileNumber": "9876543210",
  "password": "testpass@123"
}
```

**Response**:
```
"Password must contain uppercase, lowercase, number, special character and minimum 8 characters"
```

### Test 4: Duplicate Email

**After registering johncustomer@gmail.com**

**Endpoint**: `POST http://localhost:8080/users/register/customer`

**Duplicate Email**:
```json
{
  "name": "Another User",
  "email": "johncustomer@gmail.com",
  "mobileNumber": "1234567890",
  "password": "AnotherPass@123"
}
```

**Response**:
```
"Email Already Exists"
```

### Test 5: Invalid Credentials on Login

**Endpoint**: `POST http://localhost:8080/users/login/CUSTOMER`

**Wrong Password**:
```json
{
  "email": "johncustomer@gmail.com",
  "password": "WrongPassword@123"
}
```

**Response**:
```
"Invalid Email, Password, or Role"
```

### Test 6: Wrong Role on Login

**Endpoint**: `POST http://localhost:8080/users/login/VENDOR`

**User registered as CUSTOMER, trying to login as VENDOR**:
```json
{
  "email": "johncustomer@gmail.com",
  "password": "CustomerPass@123"
}
```

**Response**:
```
"Invalid Email, Password, or Role"
```

---

## Postman Collection (JSON Format)

Save this as `QuickCart-MultiRole-Auth.postman_collection.json`:

```json
{
  "info": {
    "name": "QuickCart Multi-Role Authentication",
    "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"
  },
  "item": [
    {
      "name": "CUSTOMER",
      "item": [
        {
          "name": "Register Customer",
          "request": {
            "method": "POST",
            "url": "http://localhost:8080/users/register/customer",
            "header": [
              {
                "key": "Content-Type",
                "value": "application/json"
              }
            ],
            "body": {
              "mode": "raw",
              "raw": "{\n  \"name\": \"John Customer\",\n  \"email\": \"johncustomer@gmail.com\",\n  \"mobileNumber\": \"9876543210\",\n  \"password\": \"CustomerPass@123\"\n}"
            }
          }
        },
        {
          "name": "Login Customer",
          "request": {
            "method": "POST",
            "url": "http://localhost:8080/users/login/CUSTOMER",
            "header": [
              {
                "key": "Content-Type",
                "value": "application/json"
              }
            ],
            "body": {
              "mode": "raw",
              "raw": "{\n  \"email\": \"johncustomer@gmail.com\",\n  \"password\": \"CustomerPass@123\"\n}"
            }
          }
        }
      ]
    },
    {
      "name": "VENDOR",
      "item": [
        {
          "name": "Register Vendor",
          "request": {
            "method": "POST",
            "url": "http://localhost:8080/users/register/vendor",
            "header": [
              {
                "key": "Content-Type",
                "value": "application/json"
              }
            ],
            "body": {
              "mode": "raw",
              "raw": "{\n  \"name\": \"Acme Store\",\n  \"email\": \"vendor@gmail.com\",\n  \"mobileNumber\": \"9876543211\",\n  \"password\": \"VendorPass@123\"\n}"
            }
          }
        },
        {
          "name": "Login Vendor",
          "request": {
            "method": "POST",
            "url": "http://localhost:8080/users/login/VENDOR",
            "header": [
              {
                "key": "Content-Type",
                "value": "application/json"
              }
            ],
            "body": {
              "mode": "raw",
              "raw": "{\n  \"email\": \"vendor@gmail.com\",\n  \"password\": \"VendorPass@123\"\n}"
            }
          }
        }
      ]
    },
    {
      "name": "ADMIN",
      "item": [
        {
          "name": "Register Admin",
          "request": {
            "method": "POST",
            "url": "http://localhost:8080/users/register/admin",
            "header": [
              {
                "key": "Content-Type",
                "value": "application/json"
              }
            ],
            "body": {
              "mode": "raw",
              "raw": "{\n  \"name\": \"Admin User\",\n  \"email\": \"admin@gmail.com\",\n  \"mobileNumber\": \"9876543212\",\n  \"password\": \"AdminPass@123\"\n}"
            }
          }
        },
        {
          "name": "Login Admin",
          "request": {
            "method": "POST",
            "url": "http://localhost:8080/users/login/ADMIN",
            "header": [
              {
                "key": "Content-Type",
                "value": "application/json"
              }
            ],
            "body": {
              "mode": "raw",
              "raw": "{\n  \"email\": \"admin@gmail.com\",\n  \"password\": \"AdminPass@123\"\n}"
            }
          }
        }
      ]
    },
    {
      "name": "SUPERADMIN",
      "item": [
        {
          "name": "Register Superadmin",
          "request": {
            "method": "POST",
            "url": "http://localhost:8080/users/register/superadmin",
            "header": [
              {
                "key": "Content-Type",
                "value": "application/json"
              }
            ],
            "body": {
              "mode": "raw",
              "raw": "{\n  \"name\": \"Super Admin\",\n  \"email\": \"superadmin@gmail.com\",\n  \"mobileNumber\": \"9876543213\",\n  \"password\": \"SuperPass@123\"\n}"
            }
          }
        },
        {
          "name": "Login Superadmin",
          "request": {
            "method": "POST",
            "url": "http://localhost:8080/users/login/SUPERADMIN",
            "header": [
              {
                "key": "Content-Type",
                "value": "application/json"
              }
            ],
            "body": {
              "mode": "raw",
              "raw": "{\n  \"email\": \"superadmin@gmail.com\",\n  \"password\": \"SuperPass@123\"\n}"
            }
          }
        }
      ]
    },
    {
      "name": "Generic",
      "item": [
        {
          "name": "Generic Login",
          "request": {
            "method": "POST",
            "url": "http://localhost:8080/users/login",
            "header": [
              {
                "key": "Content-Type",
                "value": "application/json"
              }
            ],
            "body": {
              "mode": "raw",
              "raw": "{\n  \"email\": \"johncustomer@gmail.com\",\n  \"password\": \"CustomerPass@123\"\n}"
            }
          }
        }
      ]
    },
    {
      "name": "Error Tests",
      "item": [
        {
          "name": "Error: Invalid Email",
          "request": {
            "method": "POST",
            "url": "http://localhost:8080/users/register/customer",
            "body": {
              "mode": "raw",
              "raw": "{\n  \"name\": \"Test\",\n  \"email\": \"test@yahoo.com\",\n  \"mobileNumber\": \"9876543210\",\n  \"password\": \"TestPass@123\"\n}"
            }
          }
        },
        {
          "name": "Error: Weak Password",
          "request": {
            "method": "POST",
            "url": "http://localhost:8080/users/register/customer",
            "body": {
              "mode": "raw",
              "raw": "{\n  \"name\": \"Test\",\n  \"email\": \"test@gmail.com\",\n  \"mobileNumber\": \"9876543210\",\n  \"password\": \"weak\"\n}"
            }
          }
        }
      ]
    }
  ]
}
```

### Import Collection into Postman

1. Open Postman
2. Click "Import" button
3. Select "Paste Raw Text"
4. Paste the JSON above
5. Click "Import"

---

## Testing Checklist

Use this checklist to verify all functionality:

### Registration Tests
- [ ] Register Customer with valid data
- [ ] Register Vendor with valid data
- [ ] Register Admin with valid data
- [ ] Register Superadmin with valid data
- [ ] Reject invalid email (non-Gmail)
- [ ] Reject invalid mobile (not 10 digits)
- [ ] Reject weak password
- [ ] Reject duplicate email

### Login Tests
- [ ] Login as Customer with correct credentials
- [ ] Login as Vendor with correct credentials
- [ ] Login as Admin with correct credentials
- [ ] Login as Superadmin with correct credentials
- [ ] Reject wrong password
- [ ] Reject wrong email
- [ ] Reject wrong role (customer trying vendor login)
- [ ] Generic login returns token with correct role

### Token Tests
- [ ] Token contains email (sub claim)
- [ ] Token contains role
- [ ] Token has expiration (1 hour)
- [ ] Token can be decoded and verified

### Frontend Tests
- [ ] Navigate to /roles shows all 4 role options
- [ ] Click register for each role shows correct page
- [ ] Click login for each role shows correct page
- [ ] Navbar shows role selection when not logged in
- [ ] After login, token stored in localStorage
- [ ] Role stored in localStorage
- [ ] Username stored in localStorage

---

## Database Verification

Check database after registration:

**Query to verify users in database**:
```sql
SELECT * FROM userapi;

-- Check specific user
SELECT * FROM userapi WHERE email = 'johncustomer@gmail.com';

-- Count users by role
SELECT role, COUNT(*) FROM userapi GROUP BY role;
```

**Expected output after testing**:
```
+----+----------------+------------------------+-----------+------------------+--+
| id | name           | email                  | mobile    | password         | role |
+----+----------------+------------------------+-----------+------------------+--+
| 1  | John Customer  | johncustomer@gmail.com | 9876543210| CustomerPass@123 | CUSTOMER |
| 2  | Acme Store     | vendor@gmail.com       | 9876543211| VendorPass@123   | VENDOR |
| 3  | Admin User     | admin@gmail.com        | 9876543212| AdminPass@123    | ADMIN |
| 4  | Super Admin    | superadmin@gmail.com   | 9876543213| SuperPass@123    | SUPERADMIN |
+----+----------------+------------------------+-----------+------------------+--+
```

---

## Troubleshooting

### Problem: "Connection refused" error
**Solution**: Ensure backend is running with `mvn spring-boot:run`

### Problem: Token returned but can't use it
**Solution**: 
1. Verify token is copied completely
2. Check token hasn't expired (1 hour validity)
3. Decode token to verify it contains role

### Problem: Email validation fails
**Solution**: 
1. Ensure email ends with @gmail.com
2. Check for typos
3. Email must be unique across all roles

### Problem: Wrong role login attempt
**Solution**: 
This is intentional! Users registered with one role cannot login with another role.
Register the user with the correct role first.

### Problem: CORS error in frontend
**Solution**: 
Backend has `@CrossOrigin("*")` so all origins allowed.
Check that backend URL is `http://localhost:8080`

---

**Last Updated**: May 19, 2026
