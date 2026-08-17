# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project overview

Spring Boot 3.4.9 / Java 17 chat backend (`com.chat.talk`), built with Maven. Provides REST APIs, JWT auth, and a STOMP-over-WebSocket chat layer, backed by MySQL via Spring Data JPA.

## Common commands

```bash
# Run the app locally (uses src/main/resources/application.properties)
mvn spring-boot:run
# or
./run.sh

# Build the jar
mvn clean package -DskipTests

# Run unit tests (excludes *IntegrationTest.java, *IT.java, *HttpTest.java — see pom.xml profiles)
mvn test

# Run a single test class / method
mvn test -Dtest=UserServiceTest
mvn test -Dtest=UserServiceTest#testGetGreeting

# Run integration tests (maven-failsafe-plugin, activated via the `integration-tests` profile)
mvn verify -P integration-tests

# Docker build/deploy (bumps version.txt, builds & pushes sokny/talk-app image)
./build.sh
./deploy.sh   # pulls image and runs `docker compose up -d` on the deploy host
```

There is no local MySQL bundled by default — `application.properties` points at `jdbc:mysql://127.0.0.1:3305/talk_db`, while `docker-compose.yml` wires up a `talk-db` MySQL container for the containerized flow (env-driven via `.env`, see `.env.example`).

## Architecture

Standard layered Spring MVC structure: `controller` (MVC + `controller/api` REST) → `service` → `repository` (Spring Data JPA) → MySQL. DTOs/mappers live in `dto`; JPA entities in `model`; custom exceptions in `exception` with a single `@ControllerAdvice` (`GlobalExceptionHandler`) translating them to `ErrorResponse`.

### Auth & security

- JWT-based, stateless (`SessionCreationPolicy.STATELESS`), configured in `config/SecurityConfig`. CSRF is disabled.
- `permitAll` paths: `/api/auth/**`, `/ws/**`, `/uploads/**`, and static assets (`/`, `/index.html`, `/css/**`, `/js/**`, `/images/**`). Everything else, including `/api/users/**`, requires authentication.
- Token creation/validation lives in `com.chat.talk.utils.JwtUtil` — this is the one wired into `SecurityConfig`, `WebSocketConfig`, `JwtAuthenticationFilter`, and `AuthService`.
- Permission model: `PermissionService.generatePermissionsForModel(name)` auto-generates `<MODEL>_<ACTION>` permission rows (CREATE/EDIT/UPDATE/DELETE/VIEW/READ) for a fixed list of models. Startup ordering matters: `PermissionGeneratorRunner` (`@Order(1)`) seeds permissions before `DefaultUserInitializer` (`@Order(2)`) creates a default `admin`/`admin123` user+role with all permissions attached, only when the `users` table is empty.

### WebSocket / chat

- STOMP endpoint at `/ws` (both SockJS and raw), configured in `config/WebSocketConfig`. Broker prefixes: `/topic`, `/queue`; app prefix `/app`; user destination prefix `/user`.
- Because `/ws/**` is `permitAll` at the HTTP security layer, JWT auth for WebSocket clients happens separately: a `ChannelInterceptor` in `WebSocketConfig` reads the `Authorization` header off the STOMP `CONNECT` frame and sets the STOMP principal manually — it does **not** go through `JwtAuthenticationFilter`.
- `ChatController` handles `@MessageMapping` destinations (`/chat.addUser`, `/chat.privateMessage`) and pushes to clients via `SimpMessagingTemplate` (`convertAndSendToUser`). Message persistence goes through `MessageService.saveMessage`.

### File uploads

- `upload.path` (`./uploads` by default) is the local disk location for uploaded files, read via `@Value` in both `FileStorageService` and `MediaRestController` — these two currently duplicate upload/validation logic rather than one calling the other. In `MediaRestController`, `/profile-upload` and `/upload` are stub/placeholder endpoints that don't persist anything (they just log and return `"TEST"`). `/upload-profile` is the functional path: it validates content-type/size, stores the file via `FileStorageService`, and calls `userService.updateProfileById` to set the user's `profileImage`.

## Stray files

`back.java` and `test.java` at the repo root are scratch/reference code, not part of the app — Maven only compiles `src/main/java`, so these are never built. Don't treat them as live source.

## Testing notes

Test coverage is minimal: `UserServiceTest` (constructs `UserService` directly, no Spring context) is the only test that actually runs. `AuthControllerTest` and `UserControllerTest` are fully commented-out placeholders. Don't assume behavior is verified by existing tests — check manually or add coverage as needed.

## CI/CD

`.gitlab-ci.yml` currently defines a Node.js build stage (`npm install && npm run build`), which does not match this Maven/Java project — treat it as unreliable/likely stale rather than the source of truth for how this project is actually built and deployed. The real build/deploy path is the Maven/Docker flow above (`Dockerfile`, `build.sh`, `deploy.sh`, `docker-compose.yml`).
