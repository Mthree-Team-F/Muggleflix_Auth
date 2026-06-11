# MuggleFlix Streaming Service Flow

This document explains how the movie upload and playback flow works in MuggleFlix.

## 1. What the streaming feature does

The streaming feature lets a logged-in user:

- upload a movie file
- store the movie metadata in MySQL
- store the actual video file in Azure Blob Storage
- search movies by name
- open a movie later using the saved `movie_url`

The database does not store the raw video file. It stores only the movie name and the Azure blob URL.

## 2. Configuration

The application reads these values from `src/main/resources/application.properties`:

- `azure.storage.connection-string`
- `azure.storage.container-name`
- `azure.storage.container-xlx-name`

For the current movie flow, the active container is `azure.storage.container-name`.

## 3. End-to-end flow

### 3.1 Upload movie

1. The frontend sends a `multipart/form-data` request to `POST /api/movies`.
2. The request contains:
   - `movieName`
   - `movieFile`
3. `MovieController` receives the request.
4. `MovieServiceImpl` validates the input.
5. `MovieStorageService` uploads the file to Azure Blob Storage.
6. Azure returns a blob URL.
7. The service saves a `Movie` row in MySQL with:
   - `movie_name`
   - `movie_url`
8. The API returns the saved movie response to the client.

### 3.2 Search movies

1. The frontend calls `GET /api/movies?movieName=...`.
2. `MovieController` forwards the optional `movieName` query.
3. `MovieServiceImpl` performs a case-insensitive partial match search.
4. If `movieName` is present, the backend uses a `LIKE %movieName%` style lookup.
5. If `movieName` is missing, the backend returns all movies ordered by newest first.

### 3.3 Open a movie

1. The frontend calls `GET /api/movies/{id}`.
2. The backend looks up the movie row by ID.
3. The response includes `movieUrl`.
4. The frontend can use that URL to load or stream the blob content.

### 3.4 Update movie

1. The frontend sends `PUT /api/movies/{id}` as `multipart/form-data`.
2. `movieName` and/or `movieFile` may be included.
3. If a new file is uploaded:
   - the new file is sent to Azure Blob Storage
   - the movie row is updated with the new URL
   - the previous blob is deleted after the new upload succeeds

### 3.5 Delete movie

1. The frontend calls `DELETE /api/movies/{id}`.
2. The backend loads the movie row.
3. The blob referenced by `movie_url` is deleted from Azure Blob Storage.
4. The movie row is deleted from MySQL.

## 4. API surface

### Create movie

- `POST /api/movies`
- Content-Type: `multipart/form-data`

Request body:

```text
movieName: The Matrix
movieFile: <binary file>
```

### Search movies

- `GET /api/movies`
- Optional query:
  - `movieName`

Example:

```text
GET /api/movies?movieName=matrix
```

### Get movie by ID

- `GET /api/movies/{id}`

### Update movie

- `PUT /api/movies/{id}`
- Content-Type: `multipart/form-data`

Request body example:

```text
movieName: The Matrix Reloaded
movieFile: <binary file>
```

### Delete movie

- `DELETE /api/movies/{id}`

## 5. Important implementation notes

- The service stores only metadata in MySQL.
- The uploaded file lives in Azure Blob Storage.
- If Azure storage is not configured, movie upload returns `503 Service Unavailable`.
- The app can still start without Azure, but movie upload/delete needs the storage config.
- Search is case-insensitive and uses partial matching on `movie_name`.

## 6. Related files

- [application.properties](./src/main/resources/application.properties)
- [MovieController.java](./src/main/java/com/example/muggleflix/controller/MovieController.java)
- [MovieServiceImpl.java](./src/main/java/com/example/muggleflix/service/impl/MovieServiceImpl.java)
- [MovieStorageConfig.java](./src/main/java/com/example/muggleflix/config/MovieStorageConfig.java)
- [Movie.java](./src/main/java/com/example/muggleflix/entity/Movie.java)
