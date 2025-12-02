# Manuals Keycloak User Manager

Reference implementation of a manual governance platform that includes:

- **Admin Frontend** – Vue 3 + Vite + PrimeVue SPA for managing Keycloak realms, users, roles, groups, and RBAC permissions
- **Spring API** – Spring Boot 3.4 Resource Server with Keycloak Admin Client integration and DB-backed resource authorization
- **Keycloak 26.0.5** – Identity Provider for authentication and role assignment
- **PostgreSQL 16** – Separate databases for Keycloak and application RBAC data
- **Reverse Proxy** – NGINX front routing `/` (SPA), `/api` (Spring), `/auth` (Keycloak)

## Tech Stack

| Component | Version |
|-----------|---------|
| Java | 21 |
| Spring Boot | 3.4.12 |
| Keycloak | 26.0.5 |
| keycloak-admin-client | 26.0.5 |
| Vue | 3.5.12 |
| Vite | 6.0.1 |
| PrimeVue | 4.5.0 |
| PostgreSQL | 16.11 |
| Nginx | 1.27 |

## Quick Start (Docker)

1. Clone and run:

   ```bash
   docker compose up --build
   ```

2. Access the admin console:
   - **URL:** http://localhost:8080
   - **Login:** `admin` / `admin`

3. Access points:

   | URL | Description |
   |-----|-------------|
   | http://localhost:8080 | Admin Console (SPA) |
   | http://localhost:8080/api | Spring API |
   | http://localhost:8080/auth | Keycloak Admin Console |

4. Stop the stack:

   ```bash
   docker compose down -v
   ```

## Local Development

### Prerequisites

- Java 21
- Node.js 20+
- Docker (for Keycloak)

### Option 1: Full Docker Stack + Local Backend Debug

1. Start the Docker stack:
   ```bash
   docker compose up -d
   ```

2. Run backend locally (connects to Docker Keycloak):
   ```bash
   cd backend
   KEYCLOAK_ISSUER_URI=http://localhost:8080/auth/realms/manuals \
   KEYCLOAK_SERVER_URL=http://localhost:8080/auth \
   KEYCLOAK_ADMIN_REALM=master \
   KEYCLOAK_ADMIN_USERNAME=admin \
   KEYCLOAK_ADMIN_PASSWORD=admin \
   SERVER_PORT=8081 \
   ./gradlew bootRun
   ```

3. Run frontend locally:
   ```bash
   cd admin-frontend
   npm install
   VITE_API_BASE_URL=http://localhost:8081 npm run dev
   ```

### Option 2: Minimal Docker (Keycloak Only)

1. Start only Keycloak and DBs:
   ```bash
   docker compose up -d keycloak keycloak-db reverse-proxy
   ```

2. Run backend with H2 in-memory DB:
   ```bash
   cd backend
   KEYCLOAK_ISSUER_URI=http://localhost:8080/auth/realms/manuals \
   KEYCLOAK_SERVER_URL=http://localhost:8080/auth \
   KEYCLOAK_ADMIN_REALM=master \
   KEYCLOAK_ADMIN_USERNAME=admin \
   KEYCLOAK_ADMIN_PASSWORD=admin \
   SERVER_PORT=8081 \
   ./gradlew bootRun
   ```

3. Run frontend:
   ```bash
   cd admin-frontend
   npm install
   VITE_API_BASE_URL=http://localhost:8081 \
   VITE_KEYCLOAK_URL=http://localhost:8080/auth \
   npm run dev
   ```

### VS Code Launch Configuration

For VS Code users, a debug configuration is available in `.vscode/launch.json`:
- **Spring Boot Debug (8081)** – Starts backend on port 8081 connecting to Docker Keycloak

### Running Tests

```bash
# Backend tests
cd backend && ./gradlew test

# Frontend type check and build
cd admin-frontend && npm run build
```

## Key Features

### Multi-Realm Management (Super Admin)

Super Admins can manage multiple Keycloak realms from a single admin console:

- **Realm Selector** – Dropdown in sidebar to switch realms
- **User Management** – Create, edit, delete users per realm
- **Role Management** – Manage realm roles
- **Group Management** – Organize users into groups
- **Client Management** – View and manage OAuth2 clients

### RBAC (Role-Based Access Control)

DB-backed resource authorization system:

- **Resource Definitions** – Define protected resources (API endpoints, UI sections)
- **Permission Mappings** – Map roles to resources with specific actions (READ, WRITE, MANAGE)

## Environment Variables

### Backend (Spring)

| Variable | Default | Description |
|----------|---------|-------------|
| `SERVER_PORT` | 8080 | Server port |
| `KEYCLOAK_ISSUER_URI` | http://localhost:8081/realms/manuals | JWT issuer URI |
| `KEYCLOAK_SERVER_URL` | http://localhost:8081 | Keycloak server URL for Admin Client |
| `KEYCLOAK_ADMIN_REALM` | master | Realm for Admin Client authentication |
| `KEYCLOAK_ADMIN_USERNAME` | admin | Admin username |
| `KEYCLOAK_ADMIN_PASSWORD` | admin | Admin password |
| `APP_DB_JDBC_URL` | jdbc:h2:mem:manuals | Database URL |

### Frontend (Vite)

| Variable | Default | Description |
|----------|---------|-------------|
| `VITE_API_BASE_URL` | /api | Backend API URL |
| `VITE_KEYCLOAK_URL` | http://localhost:8080/auth | Keycloak URL |
| `VITE_KEYCLOAK_REALM` | manuals | Keycloak realm |
| `VITE_KEYCLOAK_CLIENT_ID` | admin-frontend | OAuth2 client ID |

## Keycloak Setup

### Realm Import

- File: `infra/keycloak/manuals-realm-export.json`
- Includes:
  - Realm: `manuals`
  - Clients: `admin-frontend`, `spring-api`
  - Roles: `ROLE_SUPER_ADMIN`, `ROLE_ADMIN`, `ROLE_EDITOR`
  - Initial user: `admin` / `admin` (has `ROLE_SUPER_ADMIN`)

### Initial Login

After starting the Docker stack:
1. Navigate to http://localhost:8080
2. Login with `admin` / `admin`
3. You'll see the Admin Console and realm selector (Super Admin only)

## Database Migrations

Flyway manages database schema:

- `V1__create_rbac_tables.sql` – Creates resource definitions and permissions tables
- `V2__seed_initial_permissions.sql` – Seeds sample resources and role mappings

| Resource Key | Description | Default Permissions |
|--------------|-------------|---------------------|
| `api:resources` | Resource definitions API | Super Admin (MANAGE), Admin (MANAGE), Editor (READ) |
| `api:role-permissions` | Role permissions API | Super Admin (MANAGE), Admin (WRITE) |
| `ui:permission-management` | Admin UI access | Super Admin (MANAGE), Editor (READ) |

## Project Structure

```
├── admin-frontend/          # Vue 3 SPA
│   ├── src/
│   │   ├── components/      # Reusable components
│   │   ├── views/           # Page components
│   │   ├── stores/          # Pinia stores
│   │   ├── services/        # API services
│   │   └── router/          # Vue Router config
│   └── Dockerfile
├── backend/                 # Spring Boot API
│   ├── src/main/java/
│   │   └── com/manuals/framework/
│   │       ├── config/      # Spring config
│   │       ├── controller/  # REST controllers
│   │       ├── service/     # Business logic
│   │       └── security/    # Security config
│   └── Dockerfile
├── infra/
│   ├── keycloak/           # Keycloak realm export and themes
│   └── nginx/              # Reverse proxy config
├── docs/                   # Architecture documentation
├── docker-compose.yml
└── .env                    # Environment variables
```

## Documentation

- `docs/architecture.md` – System topology, authentication model, data design
- `docs/framework-roadmap.md` – Remaining work checklist for production hardening

## Troubleshooting

### JWT Decoder Bean Conflict

If you see "required a single bean, but 2 were found" error:
- Remove `jwk-set-uri` from `application.yml` when using `issuer-uri`
- The `issuer-uri` auto-discovers the JWK endpoint

### Keycloak Connection Issues

If backend fails to connect to Keycloak:
- Check Keycloak is running: `docker compose ps`
- Check Keycloak logs: `docker logs manuals-framework-beta-keycloak-1`
- Verify `KEYCLOAK_ISSUER_URI` matches the realm URL

### keycloak-admin-client Version Mismatch

If you see `UnrecognizedPropertyException` error:
- Ensure `keycloak-admin-client` version in `build.gradle.kts` matches Keycloak server version (26.0.5)

## License

MIT
