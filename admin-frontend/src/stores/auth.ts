import { defineStore } from 'pinia';
import Keycloak, { type KeycloakProfile } from 'keycloak-js';

const SUPER_ROLE_FALLBACK = 'ROLE_SUPER_ADMIN';
const ROLE_PREFIX = 'ROLE_';

// keycloak-js의 loadUserInfo() 반환 타입
interface KeycloakUserInfo {
  sub?: string;
  preferred_username?: string;
  email?: string;
  given_name?: string;
  family_name?: string;
  [key: string]: unknown;
}

type TokenRoles = {
  realm_access?: { roles?: string[] };
  resource_access?: Record<string, { roles?: string[] }>;
};

const normalizeRoleName = (role?: string | null): string | null => {
  if (!role) {
    return null;
  }
  const trimmed = role.trim();
  if (!trimmed) {
    return null;
  }
  const upper = trimmed.toUpperCase();
  return upper.startsWith(ROLE_PREFIX) ? upper : `${ROLE_PREFIX}${upper}`;
};

interface AuthState {
  keycloak: Keycloak | null;
  profile: KeycloakProfile | null;
  initialized: boolean;
  initializing: boolean;
  refreshTimerId: number | null;
  error: string | null;
}

export const useAuthStore = defineStore('auth', {
  state: (): AuthState => ({
    keycloak: null,
    profile: null,
    initialized: false,
    initializing: false,
    refreshTimerId: null,
    error: null,
  }),
  getters: {
    token: (state) => state.keycloak?.token ?? '',
    refreshTokenValue: (state) => state.keycloak?.refreshToken ?? '',
    roles: (state) => {
      const tokenParsed = state.keycloak?.tokenParsed as TokenRoles | undefined;
      const realmRoles = tokenParsed?.realm_access?.roles ?? [];
      const resourceRoles = Object.values(tokenParsed?.resource_access ?? {}).flatMap(
        (access) => access?.roles ?? [],
      );
      const uniqueRoles = new Set(
        [...realmRoles, ...resourceRoles].filter(
          (role): role is string => typeof role === 'string' && role.trim().length > 0,
        ),
      );
      return Array.from(uniqueRoles);
    },
    superRole(): string {
      return import.meta.env.VITE_SUPER_ROLE || SUPER_ROLE_FALLBACK;
    },
    hasSuperRole(): boolean {
      const expected = normalizeRoleName(this.superRole);
      if (!expected) {
        console.warn('[Auth] hasSuperRole: expected role is empty');
        return false;
      }
      const roles = this.roles;
      const result = roles.some((role) => normalizeRoleName(role) === expected);
      console.log('[Auth] hasSuperRole check:', { expected, roles, result });
      return result;
    },
  },
  actions: {
    async bootstrap() {
      if (this.initialized || this.initializing) {
        return;
      }
      this.initializing = true;
      try {
        const client = new Keycloak({
          url: import.meta.env.VITE_KEYCLOAK_URL,
          realm: import.meta.env.VITE_KEYCLOAK_REALM,
          clientId: import.meta.env.VITE_KEYCLOAK_CLIENT_ID,
        });

        const authenticated = await client.init({
          onLoad: 'login-required',
          pkceMethod: 'S256',
          checkLoginIframe: false,
        });

        if (!authenticated) {
          throw new Error('Keycloak authentication failed.');
        }

        this.keycloak = client;
        
        // Debug: log token contents
        console.log('[Auth] Token parsed:', client.tokenParsed);
        console.log('[Auth] realm_access:', client.tokenParsed?.realm_access);
        console.log('[Auth] resource_access:', client.tokenParsed?.resource_access);
        
        this.profile = await this.loadProfile(client);
        this.initialized = true;
        this.error = null;
        this.setupTokenRefresh();
      } catch (error) {
        const message = error instanceof Error ? error.message : 'Unknown authentication error';
        this.error = message;
        console.error('[Auth] bootstrap failed', error);
        throw error;
      } finally {
        this.initializing = false;
      }
    },
    async refreshToken(minValidity = 30) {
      if (!this.keycloak) {
        return false;
      }
      try {
        const refreshed = await this.keycloak.updateToken(minValidity);
        if (refreshed) {
          console.log('[Auth] Token refreshed successfully');
        }
        return true;
      } catch (error) {
        console.error('[Auth] Token refresh failed:', error);
        // 토큰 갱신 실패 시 바로 로그아웃하지 않고 false 반환
        // 토큰이 아직 유효할 수 있으므로 다음 시도까지 대기
        return false;
      }
    },
    setupTokenRefresh() {
      if (!this.keycloak) {
        return;
      }
      this.clearRefreshTimer();
      
      let consecutiveFailures = 0;
      const maxFailures = 3;
      
      this.refreshTimerId = globalThis.setInterval(async () => {
        try {
          // 토큰이 만료되기 60초 전에 갱신 시도
          const success = await this.refreshToken(60);
          if (success) {
            consecutiveFailures = 0;
          } else {
            consecutiveFailures++;
            console.warn(`[Auth] Token refresh failed (${consecutiveFailures}/${maxFailures})`);
            
            // 연속 실패 횟수가 최대치를 초과하고, 토큰이 실제로 만료된 경우에만 로그아웃
            if (consecutiveFailures >= maxFailures && this.keycloak?.isTokenExpired(0)) {
              console.error('[Auth] Token expired and refresh failed. Logging out.');
              await this.logout();
            }
          }
        } catch (error) {
          console.error('[Auth] Token refresh error:', error);
        }
      }, 30000); // 30초마다 체크 (기존 20초에서 변경)
    },
    clearRefreshTimer() {
      if (this.refreshTimerId) {
        globalThis.clearInterval(this.refreshTimerId);
        this.refreshTimerId = null;
      }
    },
    async logout() {
      console.log('[Auth] logout() called');
      this.clearRefreshTimer();
      
      const keycloakUrl = import.meta.env.VITE_KEYCLOAK_URL;
      const realm = import.meta.env.VITE_KEYCLOAK_REALM;
      const clientId = import.meta.env.VITE_KEYCLOAK_CLIENT_ID;
      const redirectUri = encodeURIComponent(globalThis.location?.origin ?? '');
      
      // 상태 초기화
      this.keycloak = null;
      this.profile = null;
      this.initialized = false;
      this.error = null;
      
      // Keycloak 로그아웃 URL로 직접 리다이렉트
      // id_token_hint 없이 로그아웃하면 확인 페이지가 나올 수 있음
      const logoutUrl = `${keycloakUrl}/realms/${realm}/protocol/openid-connect/logout?client_id=${clientId}&post_logout_redirect_uri=${redirectUri}`;
      
      console.log('[Auth] Redirecting to logout URL:', logoutUrl);
      globalThis.location.href = logoutUrl;
    },
    async loadProfile(client: Keycloak): Promise<KeycloakProfile> {
      // 먼저 토큰에서 직접 프로필 정보 추출 시도 (401 오류 방지)
      const tokenParsed = client.tokenParsed as Record<string, unknown> | undefined;
      if (tokenParsed?.sub) {
        console.log('[Auth] Loading profile from token');
        return {
          id: tokenParsed.sub as string,
          username: (tokenParsed.preferred_username as string) ?? (tokenParsed.sub as string),
          email: tokenParsed.email as string | undefined,
          firstName: tokenParsed.given_name as string | undefined,
          lastName: tokenParsed.family_name as string | undefined,
        } satisfies KeycloakProfile;
      }
      
      // 토큰에 정보가 없으면 userinfo 엔드포인트 사용
      try {
        console.log('[Auth] Loading profile from userinfo endpoint');
        const userInfo = await client.loadUserInfo();
        return this.mapUserInfoToProfile(userInfo);
      } catch (error) {
        console.error('[Auth] loadUserInfo failed', error);
        throw new Error('Failed to load user profile');
      }
    },
    mapUserInfoToProfile(userInfo: KeycloakUserInfo): KeycloakProfile {
      if (!userInfo?.sub) {
        throw new Error('Keycloak userinfo response missing subject claim');
      }
      return {
        id: userInfo.sub,
        username: userInfo.preferred_username ?? userInfo.sub,
        email: userInfo.email,
        firstName: userInfo.given_name,
        lastName: userInfo.family_name,
      } satisfies KeycloakProfile;
    },
  },
});

export type AuthStore = ReturnType<typeof useAuthStore>;
