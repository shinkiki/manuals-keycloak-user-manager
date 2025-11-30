<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue';
import { RouterView, useRoute, useRouter } from 'vue-router';
import { storeToRefs } from 'pinia';
import { useAuthStore } from '@/stores/auth';
import { useRealmStore } from '@/stores/realm';

import Button from 'primevue/button';
import Select from 'primevue/select';
import PanelMenu from 'primevue/panelmenu';
import Avatar from 'primevue/avatar';
import ProgressSpinner from 'primevue/progressspinner';
import Toast from 'primevue/toast';
import type { MenuItem } from 'primevue/menuitem';

const authStore = useAuthStore();
const realmStore = useRealmStore();
const { profile, initialized, error, hasSuperRole } = storeToRefs(authStore);
const { realms, selectedRealm, loading: realmLoading } = storeToRefs(realmStore);
const route = useRoute();
const router = useRouter();

// 메뉴 확장 상태 관리 - 기본적으로 모두 접힘
const expandedKeys = ref<Record<string, boolean>>({});

const userName = computed(() => {
  if (!profile.value) return '';
  const { firstName, lastName, username } = profile.value;
  return [firstName, lastName].filter(Boolean).join(' ') || username || '';
});

const userInitial = computed(() => {
  return userName.value.charAt(0).toUpperCase() || 'U';
});

const realmOptions = computed(() => {
  return realms.value.map((r) => ({
    label: r.displayName || r.name,
    value: r.name,
  }));
});

const menuItems = computed<MenuItem[]>(() => {
  const realm = selectedRealm.value;
  return [
    {
      key: 'dashboard',
      label: '대시보드',
      icon: 'pi pi-home',
      command: () => router.push('/dashboard'),
      class: route.path === '/dashboard' ? 'active-menu-item' : '',
    },
    {
      key: 'realm-management',
      label: '렐름 관리',
      icon: 'pi pi-globe',
      items: [
        {
          key: 'users',
          label: '사용자 관리',
          icon: 'pi pi-users',
          command: () => router.push('/realms/' + realm + '/users'),
          class: route.path.includes('/users') ? 'active-menu-item' : '',
        },
        {
          key: 'roles',
          label: '역할 관리',
          icon: 'pi pi-shield',
          command: () => router.push('/realms/' + realm + '/roles'),
          class: route.path.includes('/roles') ? 'active-menu-item' : '',
        },
        {
          key: 'groups',
          label: '그룹 관리',
          icon: 'pi pi-sitemap',
          command: () => router.push('/realms/' + realm + '/groups'),
          class: route.path.includes('/groups') ? 'active-menu-item' : '',
        },
      ],
    },
    {
      key: 'permissions',
      label: '권한 설정',
      icon: 'pi pi-lock',
      items: [
        {
          key: 'resources',
          label: '리소스 정의',
          icon: 'pi pi-box',
          command: () => router.push('/permissions/resources'),
          class: route.path.includes('/resources') ? 'active-menu-item' : '',
        },
        {
          key: 'mappings',
          label: '권한 매핑',
          icon: 'pi pi-link',
          command: () => router.push('/permissions/mappings'),
          class: route.path.includes('/mappings') ? 'active-menu-item' : '',
        },
      ],
    },
    {
      key: 'settings',
      label: '시스템 설정',
      icon: 'pi pi-cog',
      items: [
        {
          key: 'clients',
          label: '클라이언트 관리',
          icon: 'pi pi-desktop',
          command: () => router.push('/settings/clients'),
          class: route.path.includes('/clients') ? 'active-menu-item' : '',
        },
      ],
    },
  ];
});

const handleRealmChange = (value: string) => {
  realmStore.selectRealm(value);
  router.push('/dashboard');
};

const handleLogout = async () => {
  try {
    await authStore.logout();
  } catch (err) {
    console.error('[App] logout error:', err);
  }
};

onMounted(async () => {
  if (hasSuperRole.value) {
    await realmStore.loadRealms();
  }
});

watch(initialized, async (isInitialized) => {
  if (isInitialized && hasSuperRole.value) {
    await realmStore.loadRealms();
  }
});
</script>

<template>
  <Toast />
  <div class="app-layout" v-if="initialized">
    <aside class="sidebar" aria-label="Main Navigation">
      <div class="sidebar-header">
        <div class="logo-section">
          <i class="pi pi-server logo-icon"></i>
          <div class="logo-text">
            <span class="product-label">MANUALS</span>
            <span class="product-title">Admin Console</span>
          </div>
        </div>
      </div>

      <div class="realm-selector" v-if="hasSuperRole && realms.length > 0">
        <div class="realm-label">
          <i class="pi pi-globe"></i>
          <span>렐름 선택</span>
        </div>
        <Select
          :modelValue="selectedRealm"
          @update:modelValue="handleRealmChange"
          :options="realmOptions"
          optionLabel="label"
          optionValue="value"
          :disabled="realmLoading"
          class="realm-select"
          placeholder="렐름을 선택하세요"
          :pt="{
            listContainer: { class: 'realm-select-panel' },
            list: { class: 'realm-select-list' },
            option: { class: 'realm-select-option' }
          }"
        />
      </div>

      <nav class="sidebar-nav" aria-label="Menu">
        <PanelMenu :model="menuItems" v-model:expandedKeys="expandedKeys" class="sidebar-menu" />
      </nav>

      <div class="sidebar-footer">
        <div class="user-info" v-if="profile">
          <Avatar :label="userInitial" shape="circle" class="user-avatar" />
          <div class="user-details">
            <span class="user-name">{{ userName }}</span>
            <span class="user-role" v-if="hasSuperRole">Super Admin</span>
          </div>
          <Button
            icon="pi pi-sign-out"
            severity="secondary"
            text
            rounded
            @click="handleLogout"
            v-tooltip.top="'로그아웃'"
            class="logout-btn"
            aria-label="로그아웃"
          />
        </div>
      </div>
    </aside>

    <main class="main-content">
      <RouterView />
    </main>
  </div>

  <div v-else class="loading-state">
    <div class="loading-content">
      <ProgressSpinner strokeWidth="4" />
      <p class="loading-text">Keycloak 세션을 준비하는 중...</p>
      <p v-if="error" class="error-text">{{ error }}</p>
    </div>
  </div>
</template>

<style scoped>
.app-layout {
  display: flex;
  min-height: 100vh;
}

.sidebar {
  width: 280px;
  background: #1e293b;
  color: #fff;
  display: flex;
  flex-direction: column;
  position: fixed;
  top: 0;
  left: 0;
  bottom: 0;
  z-index: 100;
  box-shadow: var(--shadow-lg);
}

.sidebar-header {
  padding: 1.5rem;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  background: #0f172a;
}

.logo-section {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.logo-icon {
  font-size: 2rem;
  color: #60a5fa;
}

.logo-text {
  display: flex;
  flex-direction: column;
}

.product-label {
  font-size: 0.65rem;
  font-weight: 600;
  letter-spacing: 0.15em;
  color: #94a3b8;
  text-transform: uppercase;
}

.product-title {
  font-size: 1.1rem;
  font-weight: 700;
  color: #fff;
}

.realm-selector {
  padding: 1rem 1.25rem;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  background: rgba(0, 0, 0, 0.15);
}

.realm-label {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-size: 0.75rem;
  color: #94a3b8;
  margin-bottom: 0.5rem;
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

.realm-select {
  width: 100%;
}

/* Realm Select 다크 테마 스타일 */
:deep(.realm-select.p-select) {
  background: rgba(255, 255, 255, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.15);
  border-radius: 8px;
  transition: all 0.2s ease;
}

:deep(.realm-select.p-select:hover) {
  background: rgba(255, 255, 255, 0.12);
  border-color: rgba(255, 255, 255, 0.25);
}

:deep(.realm-select.p-select:focus),
:deep(.realm-select.p-select.p-focus) {
  background: rgba(255, 255, 255, 0.12);
  border-color: #3b82f6;
  box-shadow: 0 0 0 2px rgba(59, 130, 246, 0.3);
}

:deep(.realm-select .p-select-label) {
  color: #f1f5f9;
  font-weight: 500;
  padding: 0.625rem 0.875rem;
}

:deep(.realm-select .p-select-label.p-placeholder) {
  color: #94a3b8;
}

:deep(.realm-select .p-select-dropdown) {
  color: #94a3b8;
  width: 2.5rem;
}

:deep(.realm-select .p-select-dropdown:hover) {
  color: #f1f5f9;
}

:deep(.realm-select .p-select-clear-icon) {
  color: #94a3b8;
}

.sidebar-nav {
  flex: 1;
  padding: 1rem 0.75rem;
  overflow-y: auto;
}

.sidebar-menu {
  background: transparent;
  border: none;
}

:deep(.sidebar-menu .p-panelmenu-panel) {
  margin-bottom: 0.25rem;
  border: none !important;
  background: transparent !important;
}

:deep(.sidebar-menu .p-panelmenu-header) {
  background: transparent !important;
  border: none !important;
  outline: none !important;
}

:deep(.sidebar-menu .p-panelmenu-header-content) {
  background: transparent !important;
  border: none !important;
  border-radius: 6px;
  transition: all 0.2s ease;
  outline: none !important;
  box-shadow: none !important;
}

:deep(.sidebar-menu .p-panelmenu-header-content:hover) {
  background: rgba(255, 255, 255, 0.08) !important;
}

:deep(.sidebar-menu .p-panelmenu-header-content .p-panelmenu-header-link) {
  color: #f1f5f9 !important;
  padding: 0.75rem 1rem;
  font-weight: 600;
  border: none !important;
  outline: none !important;
  box-shadow: none !important;
}

:deep(.sidebar-menu .p-panelmenu-header-content .p-panelmenu-header-link:focus) {
  box-shadow: none !important;
  outline: none !important;
}

:deep(.sidebar-menu .p-panelmenu-header-content .p-panelmenu-header-link .p-menuitem-icon) {
  color: #60a5fa !important;
}

:deep(.sidebar-menu .p-panelmenu-content) {
  background: transparent !important;
  border: none !important;
  padding: 0 0 0 0.5rem;
  margin: 0;
}

:deep(.sidebar-menu .p-panelmenu-submenu) {
  padding: 0;
  margin: 0;
  list-style: none;
}

:deep(.sidebar-menu .p-menuitem) {
  margin: 0.125rem 0;
}

:deep(.sidebar-menu .p-menuitem-content) {
  background: transparent !important;
  border: none !important;
  border-radius: 6px;
  transition: all 0.2s ease;
}

:deep(.sidebar-menu .p-menuitem-content:hover) {
  background: rgba(255, 255, 255, 0.15) !important;
}

:deep(.sidebar-menu .p-menuitem-link) {
  color: #f1f5f9 !important;
  padding: 0.6rem 1rem;
  font-weight: 600;
  border: none !important;
  outline: none !important;
  box-shadow: none !important;
}

:deep(.sidebar-menu .p-menuitem-link:focus) {
  box-shadow: none !important;
  outline: none !important;
}

:deep(.sidebar-menu .p-menuitem-link .p-menuitem-icon) {
  color: #60a5fa !important;
  margin-right: 0.5rem;
}

:deep(.sidebar-menu .p-menuitem-content:hover .p-menuitem-link) {
  color: #ffffff !important;
}

:deep(.sidebar-menu .p-menuitem-content:hover .p-menuitem-link .p-menuitem-icon) {
  color: #60a5fa !important;
}

:deep(.sidebar-menu .active-menu-item .p-menuitem-content) {
  background: #3b82f6 !important;
}

:deep(.sidebar-menu .active-menu-item .p-menuitem-link) {
  color: #ffffff !important;
}

:deep(.sidebar-menu .active-menu-item .p-menuitem-link .p-menuitem-icon) {
  color: #ffffff !important;
}

:deep(.sidebar-menu .p-submenu-icon) {
  color: #cbd5e1 !important;
}

:deep(.sidebar-menu .p-panelmenu-header-content:hover .p-submenu-icon) {
  color: #ffffff !important;
}

/* 서브메뉴 아이템 (p-panelmenu-item-label) 스타일 */
:deep(.sidebar-menu .p-panelmenu-item-link) {
  color: #f1f5f9 !important;
  padding: 0.6rem 1rem;
  font-weight: 600;
  border: none !important;
  outline: none !important;
  box-shadow: none !important;
  text-decoration: none !important;
}

:deep(.sidebar-menu .p-panelmenu-item-label) {
  color: #f1f5f9 !important;
  font-weight: 600;
}

:deep(.sidebar-menu .p-panelmenu-item-icon) {
  color: #60a5fa !important;
  margin-right: 0.5rem;
}

:deep(.sidebar-menu .p-panelmenu-item-content) {
  background: transparent !important;
  border: none !important;
  border-radius: 6px;
  transition: all 0.2s ease;
}

:deep(.sidebar-menu .p-panelmenu-item-content:hover) {
  background: rgba(255, 255, 255, 0.15) !important;
}

:deep(.sidebar-menu .p-panelmenu-item-content:hover .p-panelmenu-item-label) {
  color: #ffffff !important;
}

:deep(.sidebar-menu .p-panelmenu-item-content:hover .p-panelmenu-item-icon) {
  color: #60a5fa !important;
}

/* 포커스 링 제거 */
:deep(.sidebar-menu *:focus) {
  box-shadow: none !important;
  outline: none !important;
}

.sidebar-footer {
  padding: 1rem;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
  background: #0f172a;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.user-avatar {
  background: #3b82f6;
  color: #fff;
  font-weight: 600;
}

.user-details {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
}

.user-name {
  font-weight: 600;
  font-size: 0.9rem;
  color: #f8fafc;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.user-role {
  font-size: 0.7rem;
  color: #60a5fa;
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

.logout-btn {
  color: #fbbf24 !important;
}

.logout-btn:hover {
  color: #f59e0b !important;
  background: rgba(251, 191, 36, 0.15) !important;
}

.main-content {
  flex: 1;
  margin-left: 280px;
  padding: 2rem;
  background: var(--surface-ground);
  min-height: 100vh;
}

.loading-state {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--surface-ground);
}

.loading-content {
  text-align: center;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 1rem;
}

.loading-text {
  color: var(--text-color-secondary);
  font-size: 1rem;
}

.error-text {
  color: var(--red-500);
  font-size: 0.9rem;
}

@media (max-width: 768px) {
  .sidebar {
    width: 100%;
    position: relative;
    height: auto;
  }

  .main-content {
    margin-left: 0;
  }

  .app-layout {
    flex-direction: column;
  }
}
</style>
