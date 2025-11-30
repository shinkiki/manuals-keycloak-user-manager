# Framework Delivery Roadmap

This checklist captures the remaining work required to deliver the full Docker-based governance framework that combines the Vue admin console, Spring API, Keycloak, and dual PostgreSQL databases. Items are grouped so they can be tackled incrementally and tracked during implementation.

## 1. Backend (Spring API)

- [ ] **RBAC enforcement polish**
  - Harden `AuthorizationService` to cache resource definitions and invalidate when CRUD operations occur.
  - Add method-level annotations for common actions (READ, WRITE, MANAGE) and align them with `Action` enum semantics.
- [ ] **Admin APIs completeness**
  - Finish validation + error handling for `/auth/resources` CRUD endpoints (duplicate keys, optimistic locking).
  - Provide bulk import/export endpoints for resources and role mappings.
- [ ] **Observability**
  - Add structured audit logging when mappings are modified.
  - Expose actuator health endpoints for container orchestration checks.
- [ ] **Profiles & config**
  - Introduce `local` vs `container` Spring profiles to swap H2/Postgres automatically.
  - Externalize Keycloak admin credentials via Docker secrets / `.env`.

## 2. Admin Frontend (Vue + Vite)

- [ ] **Role tab**
  - Wire Keycloak role list with pagination/search plus detail drawer.
  - Surface user counts or linked groups when available.
- [ ] **Resource tab**
  - Finish CRUD interactions (create/edit/delete modals, optimistic updates, validation, metadata editor).
  - Add CSV/JSON import-export helpers.
- [ ] **Role ↔ Resource mapping tab**
  - Implement matrix UI with sticky columns, bulk select/deselect, and optimistic checkbox updates.
  - Support action granularity (READ/WRITE/MANAGE) per cell.
- [ ] **UX polish**
  - Add empty states, skeleton loaders, and toast notifications.
  - Guard entire admin route so only `ROLE_SUPER_ADMIN` may enter.

## 3. Keycloak & Identity

- [ ] Provision Keycloak realm `manuals` with clients (`admin-frontend`, `spring-api`).
- [ ] Configure service account credentials for `spring-api` client and map `ROLE_SUPER_ADMIN`.
- [ ] Automate import of base roles/groups and optional demo users via `realm-export.json` in Docker image.
- [ ] Enable token exchange / refresh logic in frontend store with silent refresh or rotating refresh token usage.

## 4. Databases

- [ ] **App DB (Postgres)**
  - Create managed volume, initialize schema via Flyway container on startup.
  - Seed baseline resources + sample mappings for demos.
- [ ] **Keycloak DB**
  - Separate persistent volume and credentials; ensure backup strategy is documented.

## 5. Docker & Reverse Proxy

- [ ] Draft `docker-compose.yml` with services: `reverse-proxy`, `admin-frontend`, `spring-api`, `keycloak`, `keycloak-db`, `app-db` plus shared networks (`edge-net`, `service-net`).
- [ ] Create Dockerfile for Spring API (multi-stage Gradle build → slim run image) and for Admin Frontend (node build stage + nginx serve stage).
- [ ] Author NGINX config mapping `/`→frontend, `/api`→Spring, `/auth`→Keycloak with request/response header limits tuned to avoid 431 errors.
- [ ] Provide `.env` template aligning container hostnames, secrets, and port mappings.

## 6. CI/CD & Tooling

- [ ] Add GitHub Actions (or alternative) workflow that runs `./gradlew test`, `npm run build`, lints, then builds and pushes Docker images.
- [ ] Include security scans (OWASP dependency check / Trivy) and lint hooks.
- [ ] Document developer onboarding: `make dev-up`, `make dev-down`, port usage, Keycloak credentials.

---
Progress should be updated in this document (or an issue tracker) as each box is completed to keep the implementation aligned with the original framework design.
