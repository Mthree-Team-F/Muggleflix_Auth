# MuggleFlix API Documentation

## 1. Implemented Structure

### `src/main/java/com/example/muggleflix/config`
- `PasswordConfig`
- Provides a `PasswordEncoder` bean using BCrypt.

### `src/main/java/com/example/muggleflix/controller`
- `AuthController`
- `UserController`
- `MovieController`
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
- `Movie`
- JPA entity backed by the `movies` table.
- Stores the movie name, Azure Blob URL, and timestamps.

### `src/main/java/com/example/muggleflix/exception`
- Custom runtime exceptions for duplicate email, invalid login, not found, and validation problems.
- `GlobalExceptionHandler` converts exceptions into consistent HTTP error responses.

### `src/main/java/com/example/muggleflix/mapper`
- `UserMapper`
- Converts `User` entities into response DTOs.

### `src/main/java/com/example/muggleflix/repository`
- `UserRepository`
- `MovieRepository`
- Spring Data JPA repository for database access.

### `src/main/java/com/example/muggleflix/service`
- `UserService`
- `MovieService`
- `service/impl/UserServiceImpl`
- `service/impl/MovieServiceImpl`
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

## 3. Movie API

The movie API stores movie metadata in MySQL and uploads the actual media file to Azure Blob Storage.

### 3.1 Movie Entity

Table: `movies`

Fields:
- `id`
- `movie_name`
- `movie_url`
- `created_at`
- `updated_at`

Notes:
- `movie_name` is the display title for the media.
- `movie_url` stores the Azure Blob Storage URL for the uploaded file.
- The raw video file is not stored in the database.

### 3.2 Create Movie

- `POST /api/movies`
- Content-Type: `multipart/form-data`

Request body:
```text
movieName: The Matrix
movieFile: <binary file>
```

Example form-data fields:
- `movieName` = `The Matrix`
- `movieFile` = video file upload

Response:
```json
{
  "id": 1,
  "movieName": "The Matrix",
  "movieUrl": "https://<account>.blob.core.windows.net/test/movies/<blob-name>",
  "createdAt": "2026-06-11T06:15:00Z",
  "updatedAt": "2026-06-11T06:15:00Z"
}
```

### 3.3 Get All Movies

- `GET /api/movies`
- Optional query parameter: `movieName`
- Search is case-insensitive and uses partial matching (`LIKE %movieName%`)

Example:
`GET /api/movies?movieName=matrix`

Response:
```json
[
  {
    "id": 1,
    "movieName": "The Matrix",
    "movieUrl": "https://<account>.blob.core.windows.net/test/movies/<blob-name>",
    "createdAt": "2026-06-11T06:15:00Z",
    "updatedAt": "2026-06-11T06:15:00Z"
  }
]
```

Behavior:
- If `movieName` is provided, the API returns only movies whose names contain the query text.
- If `movieName` is omitted, the API returns all movies ordered by newest first.

### 3.4 Get Movie by ID

- `GET /api/movies/{id}`

Response:
```json
{
  "id": 1,
  "movieName": "The Matrix",
  "movieUrl": "https://<account>.blob.core.windows.net/test/movies/<blob-name>",
  "createdAt": "2026-06-11T06:15:00Z",
  "updatedAt": "2026-06-11T06:15:00Z"
}
```

### 3.5 Update Movie

- `PUT /api/movies/{id}`
- Content-Type: `multipart/form-data`
- At least one field must be provided.

Request body:
```text
movieName: The Matrix Reloaded
movieFile: <binary file>
```

Valid update combinations:
- `movieName` only
- `movieFile` only
- both together

Behavior:
- If `movieFile` is provided, the new file is uploaded to Azure Blob Storage first.
- The previous blob is deleted after the new upload succeeds.
- If only `movieName` is provided, only the database row is updated.

### 3.6 Delete Movie

- `DELETE /api/movies/{id}`

Behavior:
- Deletes the movie row from the database.
- Deletes the referenced blob from Azure Blob Storage if it exists.

## 4. Validation Rules

- Email must be valid and unique.
- Password must be at least 8 characters.
- Confirm password must match password during registration.
- Card number must contain 13 to 19 digits.
- Card expiry month must be `01` to `12`.
- Card expiry year must be 2 or 4 digits.
- CVC must be 3 or 4 digits.
- Movie name is required when creating a movie.
- Movie file is required when creating a movie.
- Movie update requires at least one field.
- Azure settings come from environment variables:
  - `AZURE_STORAGE_CONNECTION_STRING`
  - `AZURE_CONTAINER_NAME`

## 5. Data Storage Rules

- Passwords are stored as BCrypt hashes.
- Raw card numbers are not stored.
- Only the last 4 digits of the card number are stored.
- CVC is never persisted.
- Movie media is stored in Azure Blob Storage, not in MySQL.

## 6. Error Responses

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
