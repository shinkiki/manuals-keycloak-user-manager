import { defineStore } from 'pinia';
import { fetchRealms } from '@/services/realm';

const STORAGE_KEY = 'manuals_selected_realm';

export interface RealmInfo {
  name: string;
  displayName: string;
  enabled: boolean;
}

interface RealmState {
  realms: RealmInfo[];
  selectedRealm: string | null;
  loading: boolean;
  error: string | null;
}

export const useRealmStore = defineStore('realm', {
  state: (): RealmState => ({
    realms: [],
    selectedRealm: null,
    loading: false,
    error: null,
  }),

  getters: {
    currentRealm: (state): RealmInfo | null => {
      if (!state.selectedRealm) return null;
      return state.realms.find((r) => r.name === state.selectedRealm) ?? null;
    },
    hasRealms: (state): boolean => state.realms.length > 0,
    realmNames: (state): string[] => state.realms.map((r) => r.name),
  },

  actions: {
    async loadRealms() {
      if (this.loading) return;
      
      this.loading = true;
      this.error = null;

      try {
        const realms = await fetchRealms();
        this.realms = realms;

        // 저장된 렐름이 있으면 복원, 없으면 첫 번째 렐름 선택
        const savedRealm = localStorage.getItem(STORAGE_KEY);
        if (savedRealm && realms.some((r: RealmInfo) => r.name === savedRealm)) {
          this.selectedRealm = savedRealm;
        } else if (realms.length > 0 && realms[0]) {
          this.selectedRealm = realms[0].name;
        }

        console.log('[Realm] Loaded realms:', realms.map((r: RealmInfo) => r.name));
        console.log('[Realm] Selected realm:', this.selectedRealm);
      } catch (error) {
        const message = error instanceof Error ? error.message : 'Failed to load realms';
        this.error = message;
        console.error('[Realm] Failed to load realms:', error);
      } finally {
        this.loading = false;
      }
    },

    selectRealm(realmName: string) {
      if (!this.realms.some((r) => r.name === realmName)) {
        console.warn(`[Realm] Realm "${realmName}" not found`);
        return;
      }

      this.selectedRealm = realmName;
      localStorage.setItem(STORAGE_KEY, realmName);
      console.log('[Realm] Selected realm changed to:', realmName);
    },

    clearSelection() {
      this.selectedRealm = null;
      localStorage.removeItem(STORAGE_KEY);
    },
  },
});

export type RealmStore = ReturnType<typeof useRealmStore>;
