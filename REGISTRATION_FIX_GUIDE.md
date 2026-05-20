# Registration Issue - Solution

## Problem
Customer and Superadmin registration is failing because the **frontend form is missing the mobile number field**.

## Root Cause
The registration form only has:
- Full Name
- Email Address  
- Password
- Create Account button

But the backend requires:
- name ✓ (has field)
- email ✓ (has field)
- mobileNumber ✗ (MISSING!)
- password ✓ (has field)
- role (optional - defaults to CUSTOMER)

## Solution

### Required Data for Registration
The frontend must send this JSON structure:

```json
{
  "name": "KARTHICKVELAN",
  "email": "karthickvelan00@gmail.com",
  "mobileNumber": "9876543210",
  "password": "SecurePass123@",
  "role": "CUSTOMER"
}
```

### Frontend Updates Needed

#### 1. Add Mobile Number Input Field
In your registration component, add an input field for mobile number:

```jsx
<input 
  type="tel" 
  placeholder="10-digit mobile number"
  value={mobileNumber}
  onChange={(e) => setMobileNumber(e.target.value)}
  pattern="[0-9]{10}"
  required
/>
```

#### 2. Update Registration Form State
```jsx
const [formData, setFormData] = useState({
  name: "",
  email: "",
  mobileNumber: "",  // ADD THIS
  password: "",
  role: "CUSTOMER"   // ADD THIS
});
```

#### 3. Update Registration API Call
```jsx
const response = await fetch("/users/register", {
  method: "POST",
  headers: { "Content-Type": "application/json" },
  body: JSON.stringify({
    name: formData.name,
    email: formData.email,
    mobileNumber: formData.mobileNumber,  // SEND THIS
    password: formData.password,
    role: formData.role  // OPTIONAL - defaults to CUSTOMER if not sent
  })
});
```

## Validation Rules

### Mobile Number
- Must be exactly **10 digits**
- Only numbers (0-9)
- Example: `9876543210` ✓
- Invalid: `98765-43210` ✗

### Email
- Must be **@gmail.com** only
- Example: `user@gmail.com` ✓
- Invalid: `user@yahoo.com` ✗

### Password
- Minimum **8 characters**
- Must have at least 1 **UPPERCASE** letter (A-Z)
- Must have at least 1 **lowercase** letter (a-z)
- Must have at least 1 **digit** (0-9)
- Must have at least 1 **special character** (@$!%*?&)
- Example: `SecurePass123@` ✓
- Invalid: `password123` ✗ (no uppercase, no special char)

### Role
- Optional field
- Valid values: `CUSTOMER`, `VENDOR`, `ADMIN`, `SUPERADMIN`
- Defaults to `CUSTOMER` if not specified

## Backend Error Messages

The backend will now return specific error messages if validation fails:

1. "Name is required"
2. "Email is required"
3. "Mobile Number is required"
4. "Password is required"
5. "Mobile number must be exactly 10 digits"
6. "Email must contain @gmail.com"
7. "Email Already Exists"
8. "Password must contain uppercase, lowercase, number, special character and minimum 8 characters"
9. "User Registered Successfully" (on success)

## Database Verification

After successful registration, data will appear in:

### For Customer Registration:
- User record in `userapi` table
- Hashed password in `customer_password` table

### For Superadmin Registration:
- User record in `userapi` table  
- Hashed password in `superadmin_password` table

## Testing

### Test 1: Valid Customer Registration
```json
POST /users/register
{
  "name": "John Doe",
  "email": "john@gmail.com",
  "mobileNumber": "9876543210",
  "password": "ValidPass123@",
  "role": "CUSTOMER"
}
```

### Test 2: Valid Superadmin Registration  
```json
POST /users/register
{
  "name": "Admin User",
  "email": "admin@gmail.com",
  "mobileNumber": "9876543211",
  "password": "AdminPass123@"
}
```

## Next Steps

1. ✅ Add mobile number input field to registration form
2. ✅ Ensure mobile number is captured and sent to backend
3. ✅ Test registration with valid data
4. ✅ Check database for customer_password and superadmin_password records
