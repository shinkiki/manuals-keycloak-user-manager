# Manuals Framework Beta

매뉴얼 거버넌스 플랫폼의 레퍼런스 구현입니다. 다음 구성 요소를 포함합니다.

- **Admin Frontend** – 리소스/역할/매핑 관리를 위한 Vue 3 + Vite 기반 SPA
- **Spring API** – DB 기반 리소스 인가를 제공하는 Spring Boot 3 Resource Server
- **Keycloak** – 인증 및 역할 발급을 담당하는 IdP
- **PostgreSQL** – Keycloak 전용 DB와 애플리케이션 RBAC 데이터 DB를 분리 운영
- **Reverse Proxy** – `/`(SPA), `/api`(Spring), `/auth`(Keycloak)을 라우팅하는 NGINX 프론트

## 로컬 개발 환경

- **백엔드:** `cd backend && ./gradlew bootRun` (기본 H2 메모리 DB 사용)
   - Docker reverse-proxy가 호스트 `8080` 포트를 점유한 상태라면, 디버그 시 백엔드를 `8081`로 실행하세요. 예: `SERVER_PORT=8081 ./gradlew bootRun` 또는 `.vscode/launch.json` 디버그 구성을 사용합니다.
- **프론트엔드:** `cd admin-frontend && npm install && npm run dev`
- **테스트:**
  - 백엔드: `./gradlew test`
  - 프론트엔드: `npm run build` (타입 체크 + 프로덕션 번들)

## Docker 스택 실행 절차

1. `.env.example`을 `.env`로 복사하고, Keycloak/Spring 비밀값 등을 수정합니다.
2. 루트에서 전체 스택을 빌드 후 실행합니다.

   ```bash
   docker compose up --build
   ```

3. 주요 접속 포인트

   | 주소                     | 설명                         |
   |--------------------------|------------------------------|
   | http://localhost:8080    | Reverse Proxy (SPA 제공)     |
   | http://localhost:8080/api| Spring API (Proxy 경유)      |
   | http://localhost:8080/auth| Keycloak Admin Console      |

4. 종료 및 볼륨 정리

   ```bash
   docker compose down -v
   ```

> Keycloak 리다이렉트가 외부에서 보이는 호스트/포트를 사용하도록 `.env`의 `KC_HOSTNAME_URL` 값을 설정하세요. 기본값은 `http://localhost:8080/auth`이며, 프록시 포트를 변경했다면 이 값도 같이 수정해야 합니다.

### Keycloak / Postgres 단독 실행 팁

풀 스택이 아닌, 특정 서비스만 별도로 띄워서 로컬 개발과 연동하고 싶다면 다음과 같이 진행할 수 있습니다.

1. **애플리케이션 DB (app-db)만 실행**
   ```bash
   docker compose up -d app-db
   ```
   - 기본 포트 `5432`. `.env`의 `APP_DB_*` 값을 그대로 사용합니다.
   - 백엔드 `application.yml`에서 `APP_DB_JDBC_URL`을 `jdbc:postgresql://localhost:5432/manuals_app` 으로 override하면 로컬 Spring 인스턴스가 이 컨테이너에 연결됩니다.

2. **Keycloak DB (keycloak-db)만 실행**
   ```bash
   docker compose up -d keycloak-db
   ```
   - 포트 `5432` (Compose 내부에서는 별도 네트워크지만 단독 실행 시 localhost로 접근 가능). 환경 변수 `KEYCLOAK_DB_USERNAME/PASSWORD`를 사용합니다.

3. **Keycloak만 실행 (DB 선행 필요)**
   ```bash
   docker compose up -d keycloak
   ```
   - `keycloak-db`가 먼저 실행/Healthy 상태여야 합니다.
   - Keycloak은 컨테이너 내부 8080 포트 (`/auth` 경로)로만 노출됩니다. 호스트에서 `http://localhost:8080/auth`로 접근하려면 reverse-proxy 서비스도 함께 실행해 포트를 개방하세요.

     ```bash
     docker compose up -d reverse-proxy keycloak keycloak-db
     ```

   - reverse-proxy 없이 Keycloak만 직접 노출하려면 임시로 포트를 매핑한 override 파일을 만들거나 `docker compose run --service-ports keycloak`처럼 서비스 포트를 외부로 열어야 합니다.
   - `infra/keycloak/manuals-realm-export.json`을 통해 realm import를 수행할 수 있습니다.

4. **전체 스택 없이 개별 조합**
   - 예: `app-db`, `keycloak-db`, `keycloak`만 띄운 뒤, 프론트/백엔드는 로컬 모드(`npm run dev -- --host --port 4174`, `SERVER_PORT=8081 ./gradlew bootRun`)로 실행하면서 `.env`를 통해 외부 DB/Keycloak을 참조하도록 설정.

> `docker compose up -d <service>` 방식으로 필요한 컨테이너만 기동하면, 로컬에서 실행 중인 서비스와 혼합해 테스트할 수 있습니다. 종료 시에는 `docker compose down <service>` 또는 전체 정리를 위해 `docker compose down -v`를 실행하세요.

## Keycloak Realm Import

- 파일 위치: `infra/keycloak/manuals-realm-export.json`
- 구성: Realm `manuals`, 클라이언트(`admin-frontend`, `spring-api`), 역할(`ROLE_SUPER_ADMIN`, `ROLE_ADMIN`, `ROLE_EDITOR`), 초기 사용자 `admin / admin`
- 방법: Keycloak Admin Console → *Realm settings* → *Import* 메뉴에서 JSON 업로드, 혹은 Keycloak 실행 시 `--import-realm` 옵션으로 마운트
- `spring-api` 클라이언트 시크릿 기본값은 `change-me`이므로 `.env`의 `KEYCLOAK_ADMIN_CLIENT_SECRET`과 반드시 동기화하세요.

## 기본 RBAC Seed 데이터

Flyway 마이그레이션 `V2__seed_initial_permissions.sql`이 다음 리소스와 권한 매핑을 미리 생성합니다.

| 리소스 키                     | 설명                         | 기본 역할/Action                |
|------------------------------|------------------------------|----------------------------------|
| `api:resources`              | 리소스 정의 API              | Super Admin (MANAGE), Admin (MANAGE), Editor (READ) |
| `api:role-permissions`       | 역할-리소스 매핑 API        | Super Admin (MANAGE), Admin (WRITE) |
| `ui:permission-management`   | 권한 관리 화면               | Super Admin (MANAGE), Editor (READ) |

이 시드 덕분에 Admin UI를 띄우자마자 리소스/역할 데이터가 표시되며, Keycloak realm import와 맞물려 바로 권한 검증을 진행할 수 있습니다.

## 참고 문서

- `docs/architecture.md` – 전체 토폴로지, 인증/인가 모델, 데이터 구조
- `docs/framework-roadmap.md` – 프로덕션 강화를 위한 남은 TODO 체크리스트

필요 시 Dockerfile, Compose Override, Keycloak Realm Export 등을 확장하여 환경에 맞게 커스터마이즈하면 됩니다.
