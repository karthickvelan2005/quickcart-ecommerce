# Authentication System - Quick Start Guide

## 🚀 Quick Setup

### Backend Setup (Spring Boot)

#### Step 1: Database Migration
Add these columns to the `userapi` table:

```sql
ALTER TABLE userapi ADD COLUMN activeToken LONGTEXT;
ALTER TABLE userapi ADD COLUMN lastLoginTime TIMESTAMP;
```

#### Step 2: Run Backend
```bash
cd backend
mvn clean install
mvn spring-boot:run
```

Backend will start on `http://localhost:8080`

---

### Frontend Setup (React)

#### Step 1: Install Dependencies
```bash
cd frontend
npm install
```

#### Step 2: Create .env file
```
REACT_APP_API_URL=http://localhost:8080
```

#### Step 3: Start Frontend
```bash
npm start
```

Frontend will start on `http://localhost:3000`

---

## 📝 Testing the Authentication System

### Test 1: User Registration

**Endpoint:** POST `/api/auth/register`

**Request:**
```json
{
    "name": "John Doe",
    "email": "john@gmail.com",
    "password": "SecurePass@123",
    "mobileNumber": "9876543210",
    "role": "USER"
}
```

**Expected Response:** 201 Created
```json
{
    "message": "Registration successful. Please login."
}
```

---

### Test 2: User Login

**Endpoint:** POST `/api/auth/login`

**Request:**
```json
{
    "email": "john@gmail.com",
    "password": "SecurePass@123"
}
```

**Expected Response:** 200 OK
```json
{
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "email": "john@gmail.com",
    "role": "USER",
    "name": "John Doe",
    "userId": 1,
    "message": "Login successful"
}
```

**In Frontend:**
- Token stored in `localStorage.authToken`
- Role stored in `localStorage.userRole`
- Redirect to `/` (home page)

---

### Test 3: Access Protected Endpoint

**Endpoint:** GET `/api/user/profile`

**Request Headers:**
```
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
Content-Type: application/json
```

**Expected Response:** 200 OK (if user has access)

---

### Test 4: Invalid Token

**Endpoint:** GET `/api/user/profile`

**Request Headers:**
```
Authorization: Bearer invalid.token.here
Content-Type: application/json
```

**Expected Response:** 401 Unauthorized
```json
{
    "status": 401,
    "message": "Invalid or expired token",
    "timestamp": "2024-05-20T10:30:45"
}
```

**In Frontend:**
- Auto-logout triggered
- Redirect to `/login`

---

### Test 5: Role-Based Access Denial

**Setup:**
1. Register as USER
2. Get USER token
3. Try to access ADMIN endpoint

**Endpoint:** GET `/api/admin/dashboard`

**Request Headers:**
```
Authorization: Bearer <USER_TOKEN>
```

**Expected Response:** 403 Forbidden
```json
{
    "status": 403,
    "message": "Access Denied",
    "timestamp": "2024-05-20T10:30:45"
}
```

**In Frontend:**
- Redirect to `/unauthorized`
- Show error message

---

### Test 6: Single-Tab Session Protection

**Scenario:**
1. User logs in from Tab 1 → token1, activeToken = token1
2. Same user logs in from Tab 2 → token2, activeToken = token2
3. Tab 1 makes API request with token1

**Endpoint:** GET `/api/user/profile`

**Request Headers (Tab 1):**
```
Authorization: Bearer <TOKEN1>
```

**Expected Response:** 401 Unauthorized
```json
{
    "status": 401,
    "message": "Session expired. Please login again",
    "timestamp": "2024-05-20T10:30:45"
}
```

**In Frontend (Tab 1):**
- Shows 401 error
- Auto-logs out
- Redirect to `/login`

---

### Test 7: Token Expiration

**Token Expiration:** 24 hours

**After 24 hours:**
```
Any API request with expired token
```

**Expected Response:** 401 Unauthorized
```json
{
    "status": 401,
    "message": "Invalid or expired token",
    "timestamp": "2024-05-20T10:30:45"
}
```

---

### Test 8: Logout

**Endpoint:** POST `/api/auth/logout`

**Request Headers:**
```
Authorization: Bearer <VALID_TOKEN>
```

**Expected Response:** 200 OK
```json
{
    "message": "Logout successful"
}
```

**In Frontend:**
- Token cleared from localStorage
- Redirect to `/login`

**After Logout:**
- Old token returns 401 (activeToken is null in database)

---

## 🔍 Using Postman for Testing

### Setup Postman Environment

1. **Create Environment Variables:**
   - `baseUrl`: `http://localhost:8080`
   - `authToken`: (empty initially)
   - `userRole`: (empty initially)

2. **Create Login Request:**
   ```
   POST {{baseUrl}}/api/auth/login
   ```

3. **In Tests Tab, add script:**
   ```javascript
   if (pm.response.code === 200) {
       pm.environment.set("authToken", pm.response.json().token);
       pm.environment.set("userRole", pm.response.json().role);
   }
   ```

4. **Use {{authToken}} in Authorization Headers** for protected endpoints

---

## 💡 Frontend Usage Examples

### Example 1: Login in Component

```javascript
import AuthService from '../services/AuthService';
import { useNavigate } from 'react-router-dom';

function LoginComponent() {
    const navigate = useNavigate();
    
    const handleLogin = async (email, password) => {
        try {
            const response = await AuthService.login(email, password);
            // Token auto-stored in localStorage
            // Redirect based on role
            if (response.role === 'ADMIN') {
                navigate('/admin-dashboard');
            } else if (response.role === 'VENDOR') {
                navigate('/vendor-dashboard');
            } else {
                navigate('/');
            }
        } catch (error) {
            console.log('Login failed:', error);
        }
    };
}
```

### Example 2: Protected Route

```javascript
import ProtectedRoute from './ProtectedRoute';
import AdminDashboard from './AdminDashboard';

<Route
    path="/admin-dashboard"
    element={
        <ProtectedRoute 
            component={AdminDashboard} 
            requiredRole="ADMIN" 
        />
    }
/>
```

### Example 3: Check Authentication

```javascript
import AuthService from '../services/AuthService';

function NavBar() {
    const isLoggedIn = AuthService.isAuthenticated();
    const userRole = AuthService.getStoredRole();
    const userName = AuthService.getStoredName();
    
    const handleLogout = async () => {
        await AuthService.logout();
        // Redirected to login automatically
    };
    
    return (
        <nav>
            {isLoggedIn ? (
                <>
                    <span>Hello, {userName} ({userRole})</span>
                    <button onClick={handleLogout}>Logout</button>
                </>
            ) : (
                <a href="/login">Login</a>
            )}
        </nav>
    );
}
```

### Example 4: API Call with Token

```javascript
import apiClient from '../services/apiClient';

// Token is automatically added to every request
async function getProfile() {
    try {
        const response = await apiClient.get('/api/user/profile');
        return response.data;
    } catch (error) {
        // 401/403 handled by interceptor
        // Auto-redirect to login/unauthorized
    }
}
```

---

## 🐛 Debugging Tips

### Check if Token is Valid

```javascript
// In browser console
import AuthService from './services/AuthService';

// Get stored token
const token = AuthService.getStoredToken();
console.log('Token:', token);

// Get user role
const role = AuthService.getStoredRole();
console.log('Role:', role);

// Check if authenticated
console.log('Authenticated:', AuthService.isAuthenticated());

// Validate token
AuthService.validateToken().then(response => {
    console.log('Token is valid:', response);
}).catch(error => {
    console.log('Token is invalid:', error);
});
```

### Check Backend Logs

```bash
# Look for JWT validation logs
# Should show: "JWT token validated successfully"
# Or: "Session expired. Token mismatch."
```

### Test API with cURL

```bash
# Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"john@gmail.com","password":"SecurePass@123"}' \
  -v

# Extract token from response
# Use it in next request

# Get profile with token
curl -X GET http://localhost:8080/api/user/profile \
  -H "Authorization: Bearer <YOUR_TOKEN>" \
  -v
```

---

## 📋 Files Created/Modified

### Backend Files
```
✅ src/main/java/com/quickcart/backend/model/User.java (MODIFIED)
✅ src/main/java/com/quickcart/backend/config/JwtUtil.java (MODIFIED)
✅ src/main/java/com/quickcart/backend/config/JwtAuthenticationFilter.java (NEW)
✅ src/main/java/com/quickcart/backend/config/SecurityConfig.java (MODIFIED)
✅ src/main/java/com/quickcart/backend/config/CustomAuthenticationEntryPoint.java (NEW)
✅ src/main/java/com/quickcart/backend/config/CustomAccessDeniedHandler.java (NEW)
✅ src/main/java/com/quickcart/backend/dto/AuthRequest.java (NEW)
✅ src/main/java/com/quickcart/backend/dto/AuthResponse.java (NEW)
✅ src/main/java/com/quickcart/backend/dto/ErrorResponse.java (NEW)
✅ src/main/java/com/quickcart/backend/exception/UnauthorizedException.java (NEW)
✅ src/main/java/com/quickcart/backend/exception/AccessDeniedException.java (NEW)
✅ src/main/java/com/quickcart/backend/exception/InvalidTokenException.java (NEW)
✅ src/main/java/com/quickcart/backend/exception/GlobalExceptionHandler.java (NEW)
✅ src/main/java/com/quickcart/backend/controller/AuthenticationController.java (NEW)
✅ src/main/java/com/quickcart/backend/service/AuthenticationService.java (NEW)
✅ src/main/java/com/quickcart/backend/service/UserService.java (MODIFIED - added getUserByEmail)
```

### Frontend Files
```
✅ src/services/apiClient.js (NEW)
✅ src/services/AuthService.js (NEW)
✅ src/components/ProtectedRoute.js (NEW)
✅ src/pages/EnhancedLoginPage.js (NEW)
✅ src/pages/EnhancedLoginPage.css (NEW)
✅ src/pages/EnhancedRegisterPage.js (NEW)
✅ src/pages/EnhancedRegisterPage.css (NEW)
✅ src/pages/UnauthorizedPage.js (NEW)
✅ src/pages/UnauthorizedPage.css (NEW)
✅ src/App.js (MODIFIED)
```

### Documentation Files
```
✅ AUTHENTICATION_IMPLEMENTATION_GUIDE.md (NEW)
✅ QUICK_START_GUIDE.md (NEW)
```

---

## ✅ Verification Checklist

- [ ] Backend compiles without errors
- [ ] Database migrations applied (activeToken, lastLoginTime columns added)
- [ ] Backend runs on port 8080
- [ ] Frontend runs on port 3000
- [ ] Can register new user
- [ ] Can login successfully
- [ ] Token stored in localStorage
- [ ] Can access protected routes
- [ ] 401 error redirects to login
- [ ] 403 error redirects to unauthorized
- [ ] Single-tab session protection works (test login from 2 tabs)
- [ ] Logout clears token
- [ ] Old token returns 401 after logout

---

## 🎓 Next Steps

1. **Integrate with Existing Dashboard Pages**
   - Update AdminDashboard to use role-based data
   - Update VendorDashboard similarly
   - Update SuperadminDashboard similarly

2. **Add Additional Features**
   - Forgot password functionality
   - Email verification
   - Two-factor authentication
   - Password reset

3. **Enhance Security**
   - Implement refresh tokens
   - Add rate limiting
   - Implement CORS properly
   - Add request signing

4. **Monitoring**
   - Log authentication events
   - Monitor failed login attempts
   - Track active sessions

---

**Version:** 1.0  
**Last Updated:** May 20, 2024
