import { createRouter, createWebHistory, type NavigationGuardNext, type RouteLocationNormalized } from 'vue-router';
import PermissionManagementView from '@/views/PermissionManagementView.vue';
import UnauthorizedView from '@/views/UnauthorizedView.vue';
import { useAuthStore } from '@/stores/auth';

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      redirect: '/permissions',
    },
    {
      path: '/permissions',
      name: 'permissions',
      component: PermissionManagementView,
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
  ],
});

async function authGuard(
  to: RouteLocationNormalized,
  _from: RouteLocationNormalized,
  next: NavigationGuardNext,
) {
  const authStore = useAuthStore();
  try {
    if (!authStore.initialized) {
      await authStore.bootstrap();
    }

    if (to.meta.requiresSuperAdmin && !authStore.hasSuperRole) {
      return next({ name: 'unauthorized' });
    }

    return next();
  } catch (error) {
    console.error('[Router] authentication failed', error);
    await authStore.logout();
    return next(false);
  }
}

router.beforeEach((to: RouteLocationNormalized, from: RouteLocationNormalized, next: NavigationGuardNext) => {
  if (to.meta.requiresAuth) {
    authGuard(to, from, next);
  } else {
    next();
  }
});

export default router;
