<script setup lang="ts">
import { computed } from 'vue';
import { RouterView } from 'vue-router';
import { storeToRefs } from 'pinia';
import { useAuthStore } from '@/stores/auth';

const authStore = useAuthStore();
const { profile, initialized, error } = storeToRefs(authStore);

const userName = computed(() => {
  if (!profile.value) return '';
  const { firstName, lastName, username } = profile.value;
  return [firstName, lastName].filter(Boolean).join(' ') || username || '';
});

const handleLogout = () => {
  authStore.logout();
};
</script>

<template>
  <div class="app-shell" v-if="initialized">
    <header class="app-header">
      <div>
        <p class="product-label">Manuals Admin Console</p>
        <h1>권한 설정 프레임워크</h1>
      </div>
      <div class="user-pill" v-if="profile">
        <div class="avatar">{{ userName.charAt(0).toUpperCase() }}</div>
        <div>
          <p class="user-name">{{ userName }}</p>
          <button type="button" class="link" @click="handleLogout">로그아웃</button>
        </div>
      </div>
    </header>
    <main>
      <RouterView />
    </main>
  </div>
  <div v-else class="loading-state">
    <p>Keycloak 세션을 준비하는 중...</p>
    <p v-if="error" class="error">{{ error }}</p>
  </div>
</template>

<style scoped>
.app-shell {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  padding: 2rem clamp(1rem, 5vw, 4rem);
  gap: 2rem;
}

.app-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 1rem;
}

.product-label {
  text-transform: uppercase;
  letter-spacing: 0.12em;
  font-size: 0.75rem;
  color: #9ca3af;
}

h1 {
  margin-top: 0.3rem;
}

.user-pill {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding: 0.5rem 1rem;
  background: #111827;
  color: #fff;
  border-radius: 999px;
}

.avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: #1f2937;
  display: grid;
  place-items: center;
  font-weight: 700;
}

.user-name {
  font-weight: 600;
}

.link {
  border: none;
  background: transparent;
  color: #fbbf24;
  cursor: pointer;
  font-weight: 600;
}

.loading-state {
  min-height: 100vh;
  display: grid;
  place-items: center;
  color: #6b7280;
}

.loading-state .error {
  color: #dc2626;
}

main {
  flex: 1;
}
</style>
