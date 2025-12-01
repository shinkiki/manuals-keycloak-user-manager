# Manuals Framework Beta

매뉴얼 거버넌스 플랫폼의 레퍼런스 구현입니다. 다음 구성 요소를 포함합니다.

- **Admin Frontend** – Keycloak 렐름, 사용자, 역할, 그룹 및 RBAC 권한을 관리하는 Vue 3 + Vite + PrimeVue 기반 SPA
- **Spring API** – Keycloak Admin Client와 DB 기반 리소스 인가를 제공하는 Spring Boot 3.4 Resource Server
- **Keycloak 26.0.5** – 인증 및 역할 발급을 담당하는 IdP
- **PostgreSQL 16** – Keycloak 전용 DB와 애플리케이션 RBAC 데이터 DB를 분리 운영
- **Reverse Proxy** – `/`(SPA), `/api`(Spring), `/auth`(Keycloak)을 라우팅하는 NGINX 프론트

## 기술 스택

| 구성 요소 | 버전 |
|-----------|------|
| Java | 21 |
| Spring Boot | 3.4.12 |
| Keycloak | 26.0.5 |
| keycloak-admin-client | 26.0.5 |
| Vue | 3.5.12 |
| Vite | 6.0.1 |
| PrimeVue | 4.5.0 |
| PostgreSQL | 16.11 |
| Nginx | 1.27 |

## 빠른 시작 (Docker)

1. 저장소를 클론하고 실행합니다:

   ```bash
   docker compose up --build
   ```

2. 관리 콘솔에 접속합니다:
   - **URL:** http://localhost:8080
   - **로그인:** `admin` / `admin`

3. 접속 포인트:

   | URL | 설명 |
   |-----|------|
   | http://localhost:8080 | Admin Console (SPA) |
   | http://localhost:8080/api | Spring API |
   | http://localhost:8080/auth | Keycloak Admin Console |

4. 스택 종료:

   ```bash
   docker compose down -v
   ```

## 로컬 개발 환경

### 필수 요구사항

- Java 21
- Node.js 20+
- Docker (Keycloak용)

### 옵션 1: 전체 Docker 스택 + 로컬 백엔드 디버깅

1. Docker 스택을 시작합니다:
   ```bash
   docker compose up -d
   ```

2. 백엔드를 로컬에서 실행합니다 (Docker Keycloak에 연결):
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

3. 프론트엔드를 로컬에서 실행합니다:
   ```bash
   cd admin-frontend
   npm install
   VITE_API_BASE_URL=http://localhost:8081 npm run dev
   ```

### 옵션 2: 최소 Docker (Keycloak만)

1. Keycloak과 DB만 시작합니다:
   ```bash
   docker compose up -d keycloak keycloak-db reverse-proxy
   ```

2. H2 인메모리 DB로 백엔드를 실행합니다:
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

3. 프론트엔드를 실행합니다:
   ```bash
   cd admin-frontend
   npm install
   VITE_API_BASE_URL=http://localhost:8081 \
   VITE_KEYCLOAK_URL=http://localhost:8080/auth \
   npm run dev
   ```

### VS Code 실행 구성

VS Code 사용자를 위해 `.vscode/launch.json`에 디버그 구성이 준비되어 있습니다:
- **Spring Boot Debug (8081)** – 포트 8081에서 Docker Keycloak 연결로 백엔드 시작

### 테스트 실행

```bash
# 백엔드 테스트
cd backend && ./gradlew test

# 프론트엔드 타입 체크 및 빌드
cd admin-frontend && npm run build
```

## 주요 기능

### 멀티 렐름 관리 (Super Admin)

Super Admin은 단일 관리 콘솔에서 여러 Keycloak 렐름을 관리할 수 있습니다:

- **렐름 선택기** – 사이드바의 드롭다운으로 렐름 전환
- **사용자 관리** – 렐름별 사용자 생성, 수정, 삭제
- **역할 관리** – 렐름 역할 관리
- **그룹 관리** – 사용자를 그룹으로 조직화
- **클라이언트 관리** – OAuth2 클라이언트 조회 및 관리

### RBAC (역할 기반 접근 제어)

DB 기반 리소스 인가 시스템:

- **리소스 정의** – 보호할 리소스 정의 (API 엔드포인트, UI 섹션)
- **권한 매핑** – 역할을 리소스에 특정 액션(READ, WRITE, MANAGE)과 매핑

## 환경 변수

### 백엔드 (Spring)

| 변수 | 기본값 | 설명 |
|------|--------|------|
| `SERVER_PORT` | 8080 | 서버 포트 |
| `KEYCLOAK_ISSUER_URI` | http://localhost:8081/realms/manuals | JWT 발급자 URI |
| `KEYCLOAK_SERVER_URL` | http://localhost:8081 | Admin Client용 Keycloak 서버 URL |
| `KEYCLOAK_ADMIN_REALM` | master | Admin Client 인증용 렐름 |
| `KEYCLOAK_ADMIN_USERNAME` | admin | 관리자 사용자명 |
| `KEYCLOAK_ADMIN_PASSWORD` | admin | 관리자 비밀번호 |
| `APP_DB_JDBC_URL` | jdbc:h2:mem:manuals | 데이터베이스 URL |

### 프론트엔드 (Vite)

| 변수 | 기본값 | 설명 |
|------|--------|------|
| `VITE_API_BASE_URL` | /api | 백엔드 API URL |
| `VITE_KEYCLOAK_URL` | http://localhost:8080/auth | Keycloak URL |
| `VITE_KEYCLOAK_REALM` | manuals | Keycloak 렐름 |
| `VITE_KEYCLOAK_CLIENT_ID` | admin-frontend | OAuth2 클라이언트 ID |

## Keycloak 설정

### 렐름 Import

- 파일: `infra/keycloak/manuals-realm-export.json`
- 포함 내용:
  - 렐름: `manuals`
  - 클라이언트: `admin-frontend`, `spring-api`
  - 역할: `ROLE_SUPER_ADMIN`, `ROLE_ADMIN`, `ROLE_EDITOR`
  - 초기 사용자: `admin` / `admin` (`ROLE_SUPER_ADMIN` 보유)

### 초기 로그인

Docker 스택 시작 후:
1. http://localhost:8080 으로 이동
2. `admin` / `admin` 으로 로그인
3. Admin Console과 렐름 선택기(Super Admin만) 확인

## 데이터베이스 마이그레이션

Flyway가 데이터베이스 스키마를 관리합니다:

- `V1__create_rbac_tables.sql` – 리소스 정의 및 권한 테이블 생성
- `V2__seed_initial_permissions.sql` – 샘플 리소스 및 역할 매핑 시드

| 리소스 키 | 설명 | 기본 권한 |
|-----------|------|-----------|
| `api:resources` | 리소스 정의 API | Super Admin (MANAGE), Admin (MANAGE), Editor (READ) |
| `api:role-permissions` | 역할 권한 API | Super Admin (MANAGE), Admin (WRITE) |
| `ui:permission-management` | Admin UI 접근 | Super Admin (MANAGE), Editor (READ) |

## 프로젝트 구조

```
├── admin-frontend/          # Vue 3 SPA
│   ├── src/
│   │   ├── components/      # 재사용 컴포넌트
│   │   ├── views/           # 페이지 컴포넌트
│   │   ├── stores/          # Pinia 스토어
│   │   ├── services/        # API 서비스
│   │   └── router/          # Vue Router 설정
│   └── Dockerfile
├── backend/                 # Spring Boot API
│   ├── src/main/java/
│   │   └── com/manuals/framework/
│   │       ├── config/      # Spring 설정
│   │       ├── controller/  # REST 컨트롤러
│   │       ├── service/     # 비즈니스 로직
│   │       └── security/    # 보안 설정
│   └── Dockerfile
├── infra/
│   ├── keycloak/           # Keycloak 렐름 export 및 테마
│   └── nginx/              # Reverse proxy 설정
├── docs/                   # 아키텍처 문서
├── docker-compose.yml
└── .env                    # 환경 변수
```

## 문서

- `docs/architecture.md` – 시스템 토폴로지, 인증 모델, 데이터 설계
- `docs/framework-roadmap.md` – 프로덕션 강화를 위한 남은 작업 체크리스트

## 문제 해결

### JWT Decoder 빈 충돌

"required a single bean, but 2 were found" 에러가 발생하면:
- `issuer-uri`를 사용할 때 `application.yml`에서 `jwk-set-uri` 제거
- `issuer-uri`가 JWK 엔드포인트를 자동으로 발견합니다

### Keycloak 연결 문제

백엔드가 Keycloak에 연결하지 못하면:
- Keycloak 실행 확인: `docker compose ps`
- Keycloak 로그 확인: `docker logs manuals-framework-beta-keycloak-1`
- `KEYCLOAK_ISSUER_URI`가 렐름 URL과 일치하는지 확인

### keycloak-admin-client 버전 불일치

`UnrecognizedPropertyException` 에러가 발생하면:
- `build.gradle.kts`의 `keycloak-admin-client` 버전이 Keycloak 서버 버전(26.0.5)과 일치하는지 확인

## 라이선스

MIT
