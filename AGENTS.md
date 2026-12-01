# AGENTS.md

DonaTrack: a donation-management platform built as a set of independent Spring Boot 4 microservices (UTN DDSI group project). Code, domain names, and docs are in Spanish.

## Layout, build, run

- There is **no root pom/aggregator**. Each service is its own Maven project with its own wrapper; always build/test/run from inside the module directory.
  - `donaciones` :8080 (PostgreSQL/JPA) — donations, donors, entities, goods
  - `notificaciones` :8081 (MongoDB + mail/Twilio/SMS)
  - `incentivos` :8082 (PostgreSQL/JPA) — missions, ranking, badges
  - `logistica` :8083 (MongoDB; REST **and** GraphQL) — trucks, routes, deliveries
  - `frontend` :8084 (Thymeleaf MVC; proxies login through `autenticacion`) — all user panels
  - `autenticacion` :8085 (Keycloak/OIDC; **no database**)
- Commands (per module):
  - PowerShell: `.\mvnw.cmd clean package -DskipTests`, `.\mvnw.cmd test`, `.\mvnw.cmd spring-boot:run`
  - Bash: `./mvnw ...`
  - Single test: `.\mvnw.cmd test -Dtest=GestorRutaTest` (works for `*Test`/`*IntegrationTest`)
- Requires **JDK 25** (`java.version=25`) and a correct `JAVA_HOME`; the wrapper aborts without it. There is no lint/format/typecheck step.
- `docker.sh` builds/saves images only for the 5 backends; `frontend` has a Dockerfile but is not in the script.

## Configuration

- Each module's `src/main/resources/application.properties` is the source of truth. Most values are `${ENV_VAR}` with no default, so the app will not start until those environment variables are set; read that file for exact names.
- `frontend.login.habilitado=false` (`FRONTEND_LOGIN_HABILITADO`, default `true`) runs the frontend in demo mode (no Keycloak, no token). With login on, start at `http://127.0.0.1:8084` and keep `AUTH_URL=http://127.0.0.1:8085` / `FRONTEND_URL=http://127.0.0.1:8084`; Keycloak must have the auth service's redirect URI `${AUTH_URL}/login/oauth2/code/keycloak` registered.
- JWT validation in the 4 business services is off by default (`SEGURIDAD_JWT_HABILITADA=false`) so demo mode works. Set `SEGURIDAD_JWT_HABILITADA=true` plus `KEYCLOAK_URL_INTERNA`, `KEYCLOAK_URL_PUBLICA`, `KEYCLOAK_REALM` to make them OAuth2 resource servers; `URL_PUBLICA` must match the token `iss`, `URL_INTERNA` is used to fetch the JWKS.
- `AUTH_URL` (auth service) and `FRONTEND_URL` must be reachable by the browser and **share the same host** (e.g. both `http://127.0.0.1`): `/auth/callback` receives the auth session cookie only on the same host. The auth cookie is `DONATRACK_AUTH_SESSION` (host-only, port-independent).
- `donaciones`/`incentivos` load `src/main/resources/data.sql` only when `HIBERNATE_LOAD_DATA_SQL` enables SQL init (e.g. `always`); schema mode via `HIBERNATE_DDL`.
- `logistica`/`notificaciones` use MongoDB; keep `spring.mongodb.representation.uuid=standard` (UUID encoding must match across services).
- Spring Boot 4 / Jackson 3: use `tools.jackson.databind.*` for `JsonMapper`/core, but annotations are still `com.fasterxml.jackson.annotation.*`.
- Manual API collections live in `Bruno Diseño/`; automation workflow in `n8n/DonaTrack.json`.

## Service wiring

- Async donaciones → logistica goes through RabbitMQ exchange `logistica.exchange`. Queue/routing-key names are instance-specific and must match on both sides: `donaciones/.../broker/NombresRabbit.java` ↔ `logistica/.../config/RabbitMQConfig.java`. Queue names embed `LOGISTICA_INSTANCIA_ID`; progress is pulled with request/reply.
- Sync REST: donaciones → incentivos/notificaciones; incentivos → notificaciones and n8n; frontend → all services (see `frontend/.../client/`).
- Auth: Keycloak realm `donatrack`, fronted by `autenticacion` :8085 (the only service that talks to Keycloak). Login flow: frontend → `${AUTH_URL}/oauth2/authorization/keycloak` → Keycloak → `autenticacion` → `${FRONTEND_URL}/auth/callback`; there the frontend calls `GET ${AUTH_URL}/sesion` forwarding the browser `Cookie` header and saves token + rol in its HTTP session (`SesionFrontend`); `/sesion` uses the registered `OAuth2AuthorizedClientManager` to refresh the Keycloak token when it is expired. Logout `/cerrar-sesion` redirects to `${AUTH_URL}/salir`.
- Tokens carry roles in `realm_access.roles` (`ADMIN`, `DONANTE`, **`ENTIDAD_BENEFICIARIA`**, `CHOFER`; never `REPRESENTANTE`) and the custom claim `referencia_id` (donor/entity UUID). Frontend guards `/donante/**`, `/entidad/**`, `/admin/**`, `/chofer/**` by role; `SesionFrontend` adds `Authorization: Bearer` to calls to the APIs.
- With JWT on, each business service's `.../config/SeguridadConfig.java` keeps GETs public, requires a token for mutations and applies role rules (donaciones ADMIN/ENTIDAD_BENEFICIARIA; logistica ADMIN/CHOFER/ENTIDAD_BENEFICIARIA; incentivos insignias DONANTE/ADMIN). Internal server-to-server endpoints stay `permitAll` because async/cron flows have no user token: notificaciones `/notificaciones/**`; incentivos `/donantes/**`, `/donaciones/**`, `/contactos/**`.

## Conventions and gotchas

- Keep names in Spanish (`Gestor...`, `Donacion`, `...Exception`); do not introduce English domain names.
- Layering: `controller` → `service`/`Gestor...` → `repository`, with `dto` + `mapper` at the API boundary. Put logic in the gestores; REST and GraphQL controllers stay thin.
- `logistica` serves REST and GraphQL. A new GraphQL operation needs both a method in `LogisticaGraphQlController` and an entry in `logistica/src/main/resources/graphql/schema.graphqls`; map new domain errors in `GraphQlExceptionResolver`.
- `*Test`/`*IntegrationTest` suites are plain JUnit 5 + Mockito (no Spring context, no external services) and run offline. They wire real gestores to mocked repositories via hand-written builders (`donaciones/.../ContextoDonaciones.java`, `logistica/.../integracion/ContextoLogistica.java`) that also break `@Lazy` cycles with `ReflectionTestUtils`. Adding/removing a gestor or strategy constructor parameter requires updating these builders.
- `@SpringBootTest ...ApplicationTests` context-load tests need the runtime env vars above (exceptions: `autenticacion` uses the `test` profile with fakes). A module's full `test` can fail without environment; prefer focused `-Dtest=` runs.
- `notificaciones/src/main/resources/secrets.properties` is local/git-ignored config — never commit secrets there.
