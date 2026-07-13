# Game Review API

RESTful API for game rating and reviews, built with Spring Boot and JWT-based authentication.

## Tech Stack

- Java / Spring Boot
- Spring Data JPA
- Spring Security (JWT)
- Maven

## Authentication

The API uses stateless JWT authentication. Register a user, then log in to receive a token. Include it in the `Authorization` header for protected endpoints.

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/auth/register` | Register a new user (`login`, `password`, `role`) |
| POST | `/auth/login` | Authenticate and receive a JWT (`login`, `password`) |

## Endpoints

### Games

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/games` | List all games |
| POST | `/games` | Create a game (`title`, `platform`) |
| GET | `/games/{id}` | Get game by ID |
| PUT | `/games/{id}` | Update a game |
| DELETE | `/games/{id}` | Delete a game |
| PATCH | `/games/{id}/title` | Update game title |
| PATCH | `/games/{id}/platform` | Update game platform |

Supported platforms: `PS5`, `XBOX_SERIES`, `PC`, `SWITCH2`

### Posts (Reviews)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/posts` | List all posts |
| POST | `/posts` | Create a post (`title`, `content`, `gameId`, `stars`) |
| GET | `/posts/{id}` | Get post by ID |
| PUT | `/posts/{id}` | Update a post |
| DELETE | `/posts/{id}` | Delete a post |
| PATCH | `/posts/{id}/title` | Update post title |
| PATCH | `/posts/{id}/content` | Update post content |
| PATCH | `/posts/{id}/stars` | Update post rating |
| PATCH | `/posts/{id}/game` | Reassign post to another game |

### Profiles

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/profiles` | List all profiles |
| POST | `/profiles` | Create a profile (`username`, `bio`) |
| GET | `/profiles/{id}` | Get profile by ID |
| PUT | `/profiles/{id}` | Update a profile |
| DELETE | `/profiles/{id}` | Delete a profile |
| PATCH | `/profiles/{id}/username` | Update username |
| PATCH | `/profiles/{id}/bio` | Update bio |

## Data Models

**Game**: `id`, `title`, `slug`, `platform`

**Post**: `id`, `title`, `slug`, `content`, `stars`, `gameId`, `gameTitle`, `profileId`, `profileUsername`

**Profile**: `id`, `userId`, `username`, `slug`, `bio`

## Running Locally

```bash
git clone git@github.com:german-fros/game-review-API.git
cd game-review-API
mvn spring-boot:run
```

Default server: `http://localhost:8080`

## API Documentation

Interactive OpenAPI/Swagger documentation available at `/swagger-ui.html` once the application is running.
