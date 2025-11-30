import { createRouter, createWebHistory, type NavigationGuardNext, type RouteLocationNormalized } from 'vue-router';
import { useAuthStore } from '@/stores/auth';

// Views - Lazy loading
const DashboardView = () => import('@/views/DashboardView.vue');
const UnauthorizedView = () => import('@/views/UnauthorizedView.vue');

// Realm-based views
const UsersView = () => import('@/views/realm/UsersView.vue');
const RolesView = () => import('@/views/realm/RolesView.vue');
const GroupsView = () => import('@/views/realm/GroupsView.vue');

// Permission views
const ResourcesView = () => import('@/views/permissions/ResourcesView.vue');
const MappingsView = () => import('@/views/permissions/MappingsView.vue');

// Settings views
const ClientsView = () => import('@/views/settings/ClientsView.vue');

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      redirect: '/dashboard',
    },
    {
      path: '/dashboard',
      name: 'dashboard',
      component: DashboardView,
      meta: {
        requiresAuth: true,
        requiresSuperAdmin: true,
      },
    },
    // 렐름 기반 라우트
    {
      path: '/realms/:realmName/users',
      name: 'realm-users',
      component: UsersView,
      meta: {
        requiresAuth: true,
        requiresSuperAdmin: true,
      },
    },
    {
      path: '/realms/:realmName/roles',
      name: 'realm-roles',
      component: RolesView,
      meta: {
        requiresAuth: true,
        requiresSuperAdmin: true,
      },
    },
    {
      path: '/realms/:realmName/groups',
      name: 'realm-groups',
      component: GroupsView,
      meta: {
        requiresAuth: true,
        requiresSuperAdmin: true,
      },
    },
    // 권한 설정 라우트
    {
      path: '/permissions/resources',
      name: 'permission-resources',
      component: ResourcesView,
      meta: {
        requiresAuth: true,
        requiresSuperAdmin: true,
      },
    },
    {
      path: '/permissions/mappings',
      name: 'permission-mappings',
      component: MappingsView,
      meta: {
        requiresAuth: true,
        requiresSuperAdmin: true,
      },
    },
    // 설정 라우트
    {
      path: '/settings/clients',
      name: 'settings-clients',
      component: ClientsView,
      meta: {
        requiresAuth: true,
        requiresSuperAdmin: true,
      },
    },
    {
      path: '/unauthorized',
      name: 'unauthorized',
      component: UnauthorizedView,
    },
    // 기존 /permissions 경로를 리소스 페이지로 리다이렉트
    {
      path: '/permissions',
      redirect: '/permissions/resources',
    },
  ],
});

router.beforeEach(async (to: RouteLocationNormalized, _from: RouteLocationNormalized, next: NavigationGuardNext) => {
  const authStore = useAuthStore();
  
  console.log('[Router] beforeEach:', { 
    path: to.path, 
    initialized: authStore.initialized, 
    initializing: authStore.initializing 
  });

  // Always initialize auth first if not done yet
  if (!authStore.initialized) {
    if (authStore.initializing) {
      // Wait for initialization to complete
      console.log('[Router] Waiting for auth initialization...');
      await new Promise<void>((resolve) => {
        const checkInterval = setInterval(() => {
          if (authStore.initialized || authStore.error) {
            clearInterval(checkInterval);
            resolve();
          }
        }, 50);
      });
    } else {
      try {
        console.log('[Router] Starting bootstrap...');
        await authStore.bootstrap();
        console.log('[Router] Bootstrap completed');
      } catch (error) {
        console.error('[Router] bootstrap failed', error);
        if (to.name === 'unauthorized') {
          return next();
        }
        return next(false);
      }
    }
  }

  console.log('[Router] Auth state:', { 
    initialized: authStore.initialized, 
    hasSuperRole: authStore.hasSuperRole,
    roles: authStore.roles
  });

  // For unauthorized page, redirect to dashboard if user actually has super role
  if (to.name === 'unauthorized' && authStore.initialized && authStore.hasSuperRole) {
    console.log('[Router] Redirecting from unauthorized to dashboard');
    return next({ name: 'dashboard' });
  }

  // After auth is initialized, check permissions
  if (to.meta.requiresAuth || to.meta.requiresSuperAdmin) {
    if (to.meta.requiresSuperAdmin && !authStore.hasSuperRole) {
      console.log('[Router] No super role, redirecting to unauthorized');
      return next({ name: 'unauthorized' });
    }
    return next();
  }

  next();
});

export default router;
