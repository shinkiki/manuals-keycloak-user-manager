import { defineStore } from 'pinia';
import Keycloak, { type KeycloakProfile, type KeycloakUserInfo } from 'keycloak-js';

const SUPER_ROLE_FALLBACK = 'ROLE_SUPER_ADMIN';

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
      const tokenParsed = state.keycloak?.tokenParsed as {
        realm_access?: { roles?: string[] };
      } | undefined;
      return tokenParsed?.realm_access?.roles ?? [];
    },
    superRole(): string {
      return import.meta.env.VITE_SUPER_ROLE || SUPER_ROLE_FALLBACK;
    },
    hasSuperRole(): boolean {
      return this.roles.includes(this.superRole);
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
        return;
      }
      try {
        await this.keycloak.updateToken(minValidity);
      } catch (error) {
        console.error('[Auth] token refresh failed', error);
        await this.logout();
      }
    },
    setupTokenRefresh() {
      if (!this.keycloak) {
        return;
      }
      this.clearRefreshTimer();
      this.refreshTimerId = globalThis.setInterval(() => {
        this.refreshToken().catch((error) => console.error(error));
      }, 20000);
    },
    clearRefreshTimer() {
      if (this.refreshTimerId) {
        globalThis.clearInterval(this.refreshTimerId);
        this.refreshTimerId = null;
      }
    },
    async logout() {
      this.clearRefreshTimer();
      const redirectUri = globalThis.location?.origin ?? globalThis.location?.href ?? '';
      if (this.keycloak) {
        await this.keycloak.logout({ redirectUri });
      } else {
        globalThis.location.href = redirectUri;
      }
    },
    async loadProfile(client: Keycloak): Promise<KeycloakProfile> {
      try {
        const profile = await client.loadUserProfile();
        if (profile) {
          return profile;
        }
        throw new Error('Empty profile received from Keycloak');
      } catch (error) {
        console.warn('[Auth] loadUserProfile failed, falling back to userinfo', error);
        const userInfo = await client.loadUserInfo();
        return this.mapUserInfoToProfile(userInfo);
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
