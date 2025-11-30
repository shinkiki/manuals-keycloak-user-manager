# Manuals Framework Beta

Reference implementation for the manuals governance platform. It bundles:

- **Admin Frontend** – Vue 3 + Vite SPA for managing resources, roles, and mappings.
- **Spring API** – Spring Boot 3 resource server with DB-backed resource authorization.
- **Keycloak** – Identity provider for authentication and role issuance.
- **PostgreSQL** – Separate databases for Keycloak and application RBAC data.
- **Reverse Proxy** – NGINX front door that routes `/` to the SPA, `/api` to Spring, and `/auth` to Keycloak.

## Local development

- **Backend:** `cd backend && ./gradlew bootRun` (defaults to in-memory H2)
   - When the Docker reverse proxy occupies host `8080`, run the API on `8081` for debugging (e.g., `SERVER_PORT=8081 ./gradlew bootRun` or use the VS Code launch config in `.vscode/launch.json`).
- **Frontend:** `cd admin-frontend && npm install && npm run dev`
- **Tests:**
  - Backend: `./gradlew test`
  - Frontend: `npm run build` (type-check + production bundle)

## Docker stack

1. Copy `.env.example` to `.env` and adjust secrets (admin credentials, DB passwords, Keycloak client secret, etc.).
2. Build and run the full stack:

   ```bash
   docker compose up --build
   ```

3. Access points:

   | URL                   | Description                     |
   |-----------------------|---------------------------------| 
   | http://localhost:8080 | Reverse proxy (serves the SPA)  |
   | http://localhost:8080/api | Spring API via proxy       |
   | http://localhost:8080/auth | Keycloak (proxied)        |

4. Stop the stack and remove containers:

   ```bash
   docker compose down -v
   ```

> Keycloak picks up `KC_HOSTNAME_URL` from your `.env` to determine the external URL it should link back to (defaults to `http://localhost:8080/auth`). Override it if you expose the proxy on a different host or port.

### Keycloak realm import

- File: `infra/keycloak/manuals-realm-export.json`
- Contains realm `manuals`, clients (`admin-frontend`, `spring-api`), roles (`ROLE_SUPER_ADMIN`, `ROLE_ADMIN`, `ROLE_EDITOR`), and a seed user `superadmin / ChangeMe123!`.
- Import via Keycloak Admin Console → *Realm settings* → *Import*, or mount the JSON when starting Keycloak with `--import-realm`.

> **Note:** The `spring-api` client secret defaults to `change-me`; keep `.env` and Keycloak client secret aligned.

### Seeded RBAC data

Flyway migration `V2__seed_initial_permissions.sql` inserts sample resource definitions and role mappings so the admin UI has immediate data:

| Resource key                   | Description                    | Default roles/actions                |
|--------------------------------|--------------------------------|--------------------------------------|
| `api:resources`               | Resource Definition API        | Super Admin (MANAGE), Admin (MANAGE), Editor (READ) |
| `api:role-permissions`        | Role Permission API            | Super Admin (MANAGE), Admin (WRITE)  |
| `ui:permission-management`    | Admin UI access                | Super Admin (MANAGE), Editor (READ)  |

## Project docs

- `docs/architecture.md` – topology, auth model, and data design.
- `docs/framework-roadmap.md` – remaining work checklist for production hardening.
- `README.ko.md` – Korean version of this guide.

Feel free to keep iterating on Dockerfiles, compose overrides, and Keycloak realm exports as the framework matures.
