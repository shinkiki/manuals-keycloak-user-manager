# Manuals Framework Beta – Reference Architecture

## 1. High-level topology

```
┌──────────────────────────┐       ┌──────────────────────┐
│  Internet / Developers   │──────▶│   Reverse Proxy      │
└──────────────────────────┘       │ (NGINX, :80/:443)    │
                                   └────────┬────────────┘
                                            │
                 ┌───────────────────────────┴──────────────────────────┐
                 │                                                      │
        ┌────────▼────────┐                                  ┌─────────▼────────┐
        │ Admin Frontend  │                                  │ Spring API       │
        │ (Vue3 + Vite,   │                                  │ (Resource Server │
        │  :5173)         │                                  │   :8080)         │
        └────────┬────────┘                                  └─────────┬────────┘
                 │                                                     │
    ┌────────────▼────────────┐                         ┌──────────────▼────────────┐
    │ Keycloak (OpenID, :8081)│◀───────────────────────▶│ Keycloak DB (Postgres)    │
    └─────────────────────────┘                         └───────────────────────────┘
                 │                                                     │
                 └──────────────────────────────────────┬──────────────┘
                                                        │
                                          ┌─────────────▼─────────────┐
                                          │ App DB (Postgres)         │
                                          │ Resources + Role mapping  │
                                          └───────────────────────────┘
```

- **Reverse proxy** terminates TLS, rewrites `/api/*` to Spring API, `/admin/*` to Vue static bundle, and proxies `/auth` Keycloak endpoints.
- **Admin Frontend** is a SPA dedicated to governance tasks (role/resource CRUD, mapping management). It authenticates via Keycloak (PKCE) and consumes the Spring API via JWT Bearer tokens.
- **Spring API** exposes business APIs plus `/auth/**` management APIs. It uses `spring-boot-starter-oauth2-resource-server` with Keycloak JWKS. Authorization checks combine Keycloak roles with DB-backed resource permissions.
- **Keycloak** holds users, realms, clients, and base roles (e.g., `ROLE_SUPER_ADMIN`).
- **PostgreSQL (keycloak-db)** is dedicated to Keycloak persistence.
- **PostgreSQL (app-db)** stores application data, notably `resource_definition`, `role_resource_permission`, etc.

All containers run inside Docker Compose with two networks:

| Network         | Purpose                          | Members                                        |
|-----------------|----------------------------------|------------------------------------------------|
| `edge-net`      | Public-facing proxy connections  | `reverse-proxy`, `admin-frontend`              |
| `service-net`   | Internal service traffic         | `reverse-proxy`, `spring-api`, `keycloak`, `keycloak-db`, `app-db`, `admin-frontend`

## 2. Authentication & authorization

1. Admin logs into SPA → Keycloak Authorization Code (PKCE) flow.
2. SPA receives access token + refresh token. Access token includes Keycloak realm roles.
3. SPA attaches `Authorization: Bearer <token>` to API requests.
4. Spring API validates JWT signature using JWKS and enforces Resource Server configuration.
5. For protected endpoints, custom `ResourcePermissionEvaluator` loads DB `resourceKey` definitions + mapping table `role_resource_permission`. Evaluation result requires:
   - Token contains Keycloak role.
   - `ROLE_SUPER_ADMIN` bypasses all restrictions.
   - Otherwise the role-resource pair must be present and (optionally) action-specific (READ/WRITE/MANAGE) matches the controller annotation.

### Database tables (app-db)

| Table                      | Columns                                                                                       |
|----------------------------|-----------------------------------------------------------------------------------------------|
| `resource_definition`      | `id (uuid)`, `resource_key (varchar unique)`, `name`, `type (API/SCREEN/FEATURE)`, `metadata` |
| `role_permission`          | `id`, `role_name`, `resource_id (fk)`, `actions (jsonb)`                                      |
| `audit_entry` *(optional)* | `id`, `actor`, `action`, `resource_key`, `changed_at`, `payload`                              |

## 3. Admin UI functional requirements

1. **Role 목록 탭**
   - Fetch Keycloak roles via Spring API, which proxies Keycloak Admin REST (service account credentials).
   - Display role name, description, user count (optional). Filter/search.
2. **Resource 관리 탭**
   - CRUD grid for `resource_definition` table.
   - Bulk import/export via CSV/JSON.
3. **Role-Resource 매핑 탭**
   - Matrix or master-detail layout: select role ⇒ checkboxes for resources grouped by type.
   - Persist via `/auth/role-permissions/{roleName}` endpoints.
4. Only `ROLE_SUPER_ADMIN` can access this page; enforce route guard + backend security.

## 4. Keycloak setup

- Realm: `manuals`
- Clients:
  - `admin-frontend` (public, PKCE enforced, redirect `http://localhost:5173/*`).
  - `spring-api` (confidential, service account for admin REST calls).
- Roles: `ROLE_SUPER_ADMIN`, `ROLE_ADMIN`, `ROLE_EDITOR`, ...
- Groups optional; map to composite roles if needed.

## 5. Service configuration summary

| Service          | Base image / build                      | Ports | Environment highlights                                                   |
|------------------|------------------------------------------|-------|---------------------------------------------------------------------------|
| reverse-proxy    | `nginx:1.27-alpine` + custom conf        | 80/443| Upstreams to `spring-api:8080`, `admin-frontend:4173`, `keycloak:8081`.   |
| admin-frontend   | `node:20` build → `nginx` static serve   | 4173  | `VITE_KEYCLOAK_*`, `VITE_API_BASE_URL=/api`.                              |
| spring-api       | `eclipse-temurin:21-jdk` Gradle build    | 8080  | DB credentials, Keycloak issuer, admin client secret.                     |
| keycloak         | `quay.io/keycloak/keycloak:25.0`         | 8081  | `KC_DB=postgres`, `KC_DB_URL`, `KEYCLOAK_ADMIN`, `KEYCLOAK_ADMIN_PASSWORD`|
| keycloak-db      | `postgres:16-alpine`                     | 8432  | `POSTGRES_DB=keycloak`, credentials from `.env`.                          |
| app-db           | `postgres:16-alpine`                     | 8433  | `POSTGRES_DB=manuals_app`.                                                |

## 6. Deployment phases

1. **Local dev**: `docker compose up --build`. Vue dev server and Spring dev profile can also run outside Docker.
2. **CI**: build backend jar + frontend static bundle, run tests, publish images to registry, then full compose for integration tests.
3. **Prod**: replicate Compose topology in Kubernetes (Ingress, StatefulSets) or Docker Swarm.

## 7. Next steps

- Implement Spring Boot skeleton with resource-based authorization layer.
- Scaffold Vue app with RBAC pages.
- Provide database migration scripts via Flyway.
- Author docker-compose & env templates.
