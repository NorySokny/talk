# Talk App

Spring Boot 3.4.9 / Java 17 chat backend. JWT-authenticated REST API plus a STOMP-over-WebSocket layer for private messaging, backed by MySQL via Spring Data JPA. Ships with a minimal built-in demo UI for manually trying it out.

## Requirements

- Java 17
- Maven (or use the bundled `./mvnw`)
- MySQL (not bundled for local dev — see below)
- Docker + Docker Compose, only if using the containerized flow

## Running locally

```bash
mvn spring-boot:run
# or
./run.sh
```

This uses `src/main/resources/application.properties`, which points at `jdbc:mysql://127.0.0.1:3305/talk_db` with `root`/`123456@Abc`. There's no bundled MySQL for this path — start your own instance on port 3305 with a `talk_db` database, or point the datasource properties at whatever MySQL you have running.

On first run against an empty `users` table, the app auto-seeds an `admin` / `admin123` user with every permission attached (`PermissionGeneratorRunner` runs before `DefaultUserInitializer` at startup) — that's how you get your first login.

Once running, open `http://localhost:8080` for the built-in demo chat UI, or talk to the REST API directly.

## Running with Docker Compose

```bash
cp .env.example .env   # then fill in real values, especially JWT_SECRET
docker compose up -d
```

`.env` variables (see `.env.example`):

| Variable | Purpose |
|---|---|
| `APP_VERSION` | Docker image tag to run (`sokny/talk-app:$APP_VERSION`) |
| `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD` | MySQL connection (compose runs its own `talk-db` container, host DB port 3307) |
| `SPRING_PROFILES_ACTIVE`, `SERVER_PORT` | Spring profile and host port the app is exposed on |
| `JWT_SECRET`, `JWT_EXPIRATION_MS`, `JWT_REFRESH_EXPIRATION_MS` | Token signing key and lifetimes — generate a real secret with `openssl rand -base64 64`, never commit it |
| `CORS_ALLOWED_ORIGINS` | Origin allowed to call the REST API |

`build.sh` builds and pushes a new image, bumping `version.txt`. Note: `version.txt` currently stores a `APP_VERSION=v2.9`-style line, but `build.sh`'s bump logic expects a bare `major.minor.patch` string — the two are out of sync, so treat the auto-bump step in `build.sh` as unreliable until that's fixed. `deploy.sh` (run on the deploy host, in `/var/www/chat`) just does `docker compose pull && docker compose up -d`.

## Tests

```bash
mvn test                          # unit tests
mvn verify -P integration-tests   # *IntegrationTest.java / *IT.java / *HttpTest.java
```

Test coverage is minimal — `UserServiceTest` is the only test that actually runs today. `AuthControllerTest` and `UserControllerTest` are commented-out placeholders. Passing tests don't mean a feature works; verify manually.

`.gitlab-ci.yml` currently runs an `npm install && npm run build` Node.js stage, which doesn't build this Java project at all — don't treat it as the CI/build source of truth.

## Architecture

Layered Spring MVC: `controller` (+ `controller/api`) → `service` → `repository` (Spring Data JPA) → MySQL. DTOs/mappers in `dto`, JPA entities in `model`, exceptions in `exception` with a single `@ControllerAdvice` (`GlobalExceptionHandler`). Most success responses are wrapped in `ApiResponse<T>` (`status`, `success`, `message`, `data`).

### Auth

- JWT, stateless (`SessionCreationPolicy.STATELESS`), CSRF disabled. Configured in `config/SecurityConfig`.
- Public paths: `/api/auth/**`, `/ws/**`, `/uploads/**`, static assets. Everything else — including `/api/users/**` — requires authentication.
- Token logic lives in `com.chat.talk.utils.JwtUtil` (the only one wired in; ignore the codebase, there is no leftover duplicate).
- RBAC: `PermissionService` auto-generates `<MODEL>_<ACTION>` permissions per model; endpoints are gated with `@PreAuthorize("hasAuthority('...')")`.

| Endpoint | Auth |
|---|---|
| `POST /api/auth/{signin,signup,refresh,logout}` | public |
| `GET /api/users/me` | any authenticated user |
| `POST /users/create`, `PATCH /users/update/{id}`, `GET /users/index` | `USER_CREATE` / `USER_UPDATE` / `USER_VIEW` — note: mapped at `/users`, not `/api/users`, despite living in the `controller` package |
| `/api/roles/**`, `/api/permissions` | `ROLE_*` / `PERMISSION_VIEW` |
| `/api/messages/**` | `MESSAGE_VIEW`, plus the caller must be sender or receiver |
| `/api/media/**` | see File uploads below |

### WebSocket / chat

- STOMP endpoint `/ws` (SockJS + raw), broker prefixes `/topic`/`/queue`, app prefix `/app`, user prefix `/user`.
- Since `/ws/**` is `permitAll` at the HTTP layer, WS auth is separate: a `ChannelInterceptor` in `WebSocketConfig` reads the `Authorization` header off the STOMP `CONNECT` frame and sets the principal manually — it does not go through the normal JWT filter.
- `ChatController` handles `@MessageMapping("/chat.addUser")` and `@MessageMapping("/chat.privateMessage")`, delivering via `convertAndSendToUser(..., "/queue/messages")`. Persistence goes through `MessageService.saveMessage`.

### File uploads

- `upload.path` (`./uploads` by default) is read separately by `FileStorageService` and `MediaRestController` — they duplicate upload/validation logic rather than one calling the other.
- Only `POST /api/media/upload-profile` is functional (validates type/size, stores the file, sets `User.profileImage`). `/api/media/profile-upload` and `/api/media/upload` are stub endpoints that log and return a placeholder — they don't persist anything.
- The `Message` entity already has a `file` column, but the WebSocket chat payload (`MessageRequest`) doesn't expose a file field yet — sending a file as a chat message isn't wired up end-to-end.

### Demo UI

`src/main/resources/static/index.html` (+ `js/auth.js`, `js/main.js`) is a minimal hand-built chat UI served directly by Spring, useful for manually exercising login + private chat. It's a prototype, not a reference frontend: the sidebar user list is hardcoded HTML, and the "Register here" link points at `/register`, which nothing serves — sign up via `POST /api/auth/signup` directly.

## Repo notes

- `back.java` and `test.java` at the repo root are tracked scratch/reference files, not part of the app — Maven only compiles `src/main/java`, so they're never built.
- See `CLAUDE.md` for more implementation detail aimed at AI coding assistants working in this repo.
