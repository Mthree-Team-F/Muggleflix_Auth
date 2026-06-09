# MuggleFlix API Documentation

## 1. Implemented Structure

### `src/main/java/com/example/muggleflix/config`
- `PasswordConfig`
- Provides a `PasswordEncoder` bean using BCrypt.

### `src/main/java/com/example/muggleflix/controller`
- `AuthController`
- `UserController`
- Exposes REST endpoints for registration, login, and CRUD operations.

### `src/main/java/com/example/muggleflix/dto`
- `dto/auth`
  - `RegisterRequest`
  - `LoginRequest`
  - `AuthResponse`
- `dto/user`
  - `UserResponse`
  - `UserUpdateRequest`
- These classes define request and response payloads for the API layer.

### `src/main/java/com/example/muggleflix/entity`
- `User`
- JPA entity backed by the `users` table.

### `src/main/java/com/example/muggleflix/exception`
- Custom runtime exceptions for duplicate email, invalid login, not found, and validation problems.
- `GlobalExceptionHandler` converts exceptions into consistent HTTP error responses.

### `src/main/java/com/example/muggleflix/mapper`
- `UserMapper`
- Converts `User` entities into response DTOs.

### `src/main/java/com/example/muggleflix/repository`
- `UserRepository`
- Spring Data JPA repository for database access.

### `src/main/java/com/example/muggleflix/service`
- `UserService`
- `service/impl/UserServiceImpl`
- Contains business logic for registration, login, read, update, and delete.

### `src/test/java/com/example/muggleflix/service/impl`
- `UserServiceImplTest`
- Unit tests for the service layer.

## 2. API Endpoints

### 2.1 Register User
- `POST /api/auth/register`

Request:
```json
{
  "email": "user@example.com",
  "password": "Password123!",
  "confirmPassword": "Password123!",
  "cardHolderName": "Harry Potter",
  "cardNumber": "4111111111111111",
  "cardExpiryMonth": "08",
  "cardExpiryYear": "2028",
  "cvc": "123"
}
```

Response:
```json
{
  "message": "Registration successful",
  "user": {
    "id": 1,
    "email": "user@example.com",
    "cardHolderName": "Harry Potter",
    "cardLast4": "1111",
    "cardExpiryMonth": "08",
    "cardExpiryYear": "2028",
    "createdAt": "2026-06-09T05:23:11Z",
    "updatedAt": "2026-06-09T05:23:11Z"
  }
}
```

### 2.2 Login User
- `POST /api/auth/login`

Request:
```json
{
  "email": "user@example.com",
  "password": "Password123!"
}
```

Response:
```json
{
  "message": "Login successful",
  "user": {
    "id": 1,
    "email": "user@example.com",
    "cardHolderName": "Harry Potter",
    "cardLast4": "1111",
    "cardExpiryMonth": "08",
    "cardExpiryYear": "2028",
    "createdAt": "2026-06-09T05:23:11Z",
    "updatedAt": "2026-06-09T05:23:11Z"
  }
}
```

### 2.3 Create User
- `POST /api/users`
- Uses the same payload as registration.
- Intended for CRUD-style usage when you want a direct user creation endpoint.

### 2.4 Get All Users
- `GET /api/users`

Response: array of `UserResponse`

### 2.5 Get User by ID
- `GET /api/users/{id}`

### 2.6 Update User
- `PUT /api/users/{id}`

Request fields are optional:
```json
{
  "email": "new@example.com",
  "password": "NewPassword123!",
  "cardHolderName": "New Name",
  "cardNumber": "5555444433331111",
  "cardExpiryMonth": "12",
  "cardExpiryYear": "2030"
}
```

### 2.7 Delete User
- `DELETE /api/users/{id}`

## 3. Validation Rules

- Email must be valid and unique.
- Password must be at least 8 characters.
- Confirm password must match password during registration.
- Card number must contain 13 to 19 digits.
- Card expiry month must be `01` to `12`.
- Card expiry year must be 2 or 4 digits.
- CVC must be 3 or 4 digits.

## 4. Data Storage Rules

- Passwords are stored as BCrypt hashes.
- Raw card numbers are not stored.
- Only the last 4 digits of the card number are stored.
- CVC is never persisted.

## 5. Error Responses

All errors are returned in a consistent structure:
```json
{
  "timestamp": "2026-06-09T05:23:11Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/auth/register",
  "details": [
    "email: must be a well-formed email address"
  ]
}
```

