<script setup lang="ts">
import { computed } from 'vue';
import { useRouter } from 'vue-router';
import { storeToRefs } from 'pinia';
import { useRealmStore } from '@/stores/realm';
import { useAuthStore } from '@/stores/auth';

import Card from 'primevue/card';
import Button from 'primevue/button';

const router = useRouter();
const realmStore = useRealmStore();
const authStore = useAuthStore();
const { realms, selectedRealm } = storeToRefs(realmStore);
const { hasSuperRole, profile } = storeToRefs(authStore);

const realmCount = computed(() => realms.value.length);

const userName = computed(() => {
  if (!profile.value) return '';
  const { firstName, lastName, username } = profile.value;
  return [firstName, lastName].filter(Boolean).join(' ') || username || '';
});

const navigateTo = (path: string) => {
  router.push(path);
};
</script>

<template>
  <div class="dashboard">
    <header class="page-header">
      <div class="header-content">
        <h1><i class="pi pi-home"></i> 대시보드</h1>
        <p class="subtitle">시스템 현황을 한눈에 확인하세요.</p>
      </div>
      <div class="header-welcome" v-if="userName">
        환영합니다, <strong>{{ userName }}</strong>님
      </div>
    </header>

    <div class="stats-grid">
      <Card class="stat-card realms">
        <template #content>
          <div class="stat-body">
            <div class="stat-icon">
              <i class="pi pi-globe"></i>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ realmCount }}</span>
              <span class="stat-label">렐름</span>
            </div>
          </div>
        </template>
      </Card>

      <Card class="stat-card users">
        <template #content>
          <div class="stat-body">
            <div class="stat-icon">
              <i class="pi pi-users"></i>
            </div>
            <div class="stat-info">
              <span class="stat-value">-</span>
              <span class="stat-label">사용자</span>
            </div>
          </div>
        </template>
      </Card>

      <Card class="stat-card roles">
        <template #content>
          <div class="stat-body">
            <div class="stat-icon">
              <i class="pi pi-shield"></i>
            </div>
            <div class="stat-info">
              <span class="stat-value">-</span>
              <span class="stat-label">역할</span>
            </div>
          </div>
        </template>
      </Card>

      <Card class="stat-card groups">
        <template #content>
          <div class="stat-body">
            <div class="stat-icon">
              <i class="pi pi-sitemap"></i>
            </div>
            <div class="stat-info">
              <span class="stat-value">-</span>
              <span class="stat-label">그룹</span>
            </div>
          </div>
        </template>
      </Card>
    </div>

    <Card class="quick-actions-card">
      <template #title>
        <i class="pi pi-bolt"></i> 빠른 작업
      </template>
      <template #content>
        <div class="action-grid">
          <Button
            v-if="selectedRealm"
            @click="navigateTo(`/realms/${selectedRealm}/users`)"
            class="action-btn"
            outlined
          >
            <i class="pi pi-user-plus"></i>
            <span>사용자 관리</span>
          </Button>

          <Button
            v-if="selectedRealm"
            @click="navigateTo(`/realms/${selectedRealm}/roles`)"
            class="action-btn"
            outlined
          >
            <i class="pi pi-shield"></i>
            <span>역할 관리</span>
          </Button>

          <Button
            v-if="selectedRealm"
            @click="navigateTo(`/realms/${selectedRealm}/groups`)"
            class="action-btn"
            outlined
          >
            <i class="pi pi-sitemap"></i>
            <span>그룹 관리</span>
          </Button>

          <Button
            @click="navigateTo('/permissions/resources')"
            class="action-btn"
            outlined
          >
            <i class="pi pi-box"></i>
            <span>리소스 정의</span>
          </Button>
        </div>
      </template>
    </Card>

    <Card class="system-info-card" v-if="hasSuperRole">
      <template #title>
        <i class="pi pi-info-circle"></i> 시스템 정보
      </template>
      <template #content>
        <div class="info-grid">
          <div class="info-item">
            <span class="info-label">선택된 렐름</span>
            <span class="info-value">{{ selectedRealm || '-' }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">전체 렐름 수</span>
            <span class="info-value">{{ realmCount }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">권한 레벨</span>
            <span class="info-value badge">Super Admin</span>
          </div>
        </div>
      </template>
    </Card>
  </div>
</template>

<style scoped>
.dashboard {
  max-width: 1400px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 2rem;
}

.header-content h1 {
  font-size: 1.75rem;
  font-weight: 700;
  color: var(--text-color);
  margin: 0 0 0.5rem;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.header-content h1 i {
  color: var(--primary-color);
}

.subtitle {
  color: var(--text-color-secondary);
  font-size: 0.95rem;
  margin: 0;
}

.header-welcome {
  background: var(--surface-hover);
  padding: 0.75rem 1.25rem;
  border-radius: var(--border-radius);
  color: var(--text-color-secondary);
  font-size: 0.9rem;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 1.5rem;
  margin-bottom: 2rem;
}

.stat-card {
  border-radius: var(--border-radius-lg);
  overflow: hidden;
}

.stat-card.realms {
  border-left: 4px solid var(--primary-color);
}

.stat-card.users {
  border-left: 4px solid var(--green-500);
}

.stat-card.roles {
  border-left: 4px solid var(--yellow-500);
}

.stat-card.groups {
  border-left: 4px solid var(--purple-500);
}

.stat-body {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: var(--border-radius-lg);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.5rem;
}

.stat-card.realms .stat-icon {
  background: var(--primary-50);
  color: var(--primary-color);
}

.stat-card.users .stat-icon {
  background: var(--green-50);
  color: var(--green-500);
}

.stat-card.roles .stat-icon {
  background: var(--yellow-50);
  color: var(--yellow-500);
}

.stat-card.groups .stat-icon {
  background: var(--purple-50);
  color: var(--purple-500);
}

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: 1.75rem;
  font-weight: 700;
  color: var(--text-color);
  line-height: 1;
}

.stat-label {
  font-size: 0.85rem;
  color: var(--text-color-secondary);
  margin-top: 0.25rem;
}

.quick-actions-card {
  margin-bottom: 2rem;
}

.quick-actions-card :deep(.p-card-title) {
  font-size: 1.1rem;
  display: flex;
  align-items: center;
  gap: 0.5rem;
  color: var(--text-color);
}

.action-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 1rem;
}

.action-btn {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.5rem;
  padding: 1.25rem;
  height: auto;
}

.action-btn i {
  font-size: 1.5rem;
}

.system-info-card :deep(.p-card-title) {
  font-size: 1.1rem;
  display: flex;
  align-items: center;
  gap: 0.5rem;
  color: var(--text-color);
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 1.5rem;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

.info-label {
  font-size: 0.8rem;
  color: var(--text-color-secondary);
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

.info-value {
  font-size: 1rem;
  font-weight: 600;
  color: var(--text-color);
}

.info-value.badge {
  display: inline-block;
  background: var(--primary-100);
  color: var(--primary-700);
  padding: 0.25rem 0.75rem;
  border-radius: 20px;
  font-size: 0.8rem;
  width: fit-content;
}

@media (max-width: 1024px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .action-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .info-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 640px) {
  .page-header {
    flex-direction: column;
    gap: 1rem;
  }

  .stats-grid {
    grid-template-columns: 1fr;
  }

  .action-grid {
    grid-template-columns: 1fr;
  }

  .info-grid {
    grid-template-columns: 1fr;
  }
}
</style>
