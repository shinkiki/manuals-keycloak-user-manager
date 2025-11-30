<template>
  <section class="view-card">
    <h1>접근 권한이 없습니다</h1>
    <p>이 페이지는 최상위 관리자만 접근할 수 있습니다. 다른 계정으로 다시 로그인해주세요.</p>
    <button type="button" class="btn" @click="handleLogout">로그아웃</button>
  </section>
</template>

<script setup lang="ts">
import { useAuthStore } from '@/stores/auth';

const authStore = useAuthStore();

const handleLogout = async () => {
  await authStore.logout();
};
</script>
