<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRoute } from 'vue-router';

import Card from 'primevue/card';
import DataTable from 'primevue/datatable';
import Column from 'primevue/column';
import Button from 'primevue/button';
import InputText from 'primevue/inputtext';
import IconField from 'primevue/iconfield';
import InputIcon from 'primevue/inputicon';
import Tag from 'primevue/tag';
import ProgressSpinner from 'primevue/progressspinner';

const route = useRoute();
const realmName = route.params.realmName as string;

const loading = ref(true);
const users = ref<any[]>([]);
const searchQuery = ref('');

onMounted(async () => {
  // TODO: Keycloak Admin API에서 사용자 목록 조회
  setTimeout(() => {
    users.value = [
      { id: '1', username: 'admin', email: 'admin@example.com', firstName: 'Admin', lastName: 'User', enabled: true },
      { id: '2', username: 'user1', email: 'user1@example.com', firstName: 'Test', lastName: 'User', enabled: true },
      { id: '3', username: 'user2', email: 'user2@example.com', firstName: 'Demo', lastName: 'User', enabled: false },
    ];
    loading.value = false;
  }, 500);
});

const getSeverity = (enabled: boolean) => {
  return enabled ? 'success' : 'danger';
};
</script>

<template>
  <div class="users-view">
    <header class="page-header">
      <div class="header-content">
        <h1><i class="pi pi-users"></i> 사용자 관리</h1>
        <p class="subtitle">
          <Tag severity="info" :value="realmName" /> 렐름의 사용자를 관리합니다.
        </p>
      </div>
      <Button label="사용자 추가" icon="pi pi-plus" />
    </header>

    <Card>
      <template #content>
        <div class="table-toolbar">
          <IconField>
            <InputIcon class="pi pi-search" />
            <InputText v-model="searchQuery" placeholder="사용자 검색..." class="search-input" />
          </IconField>
          <Button icon="pi pi-refresh" text rounded aria-label="새로고침" />
        </div>

        <ProgressSpinner v-if="loading" class="loading-spinner" />

        <DataTable
          v-else
          :value="users"
          :paginator="true"
          :rows="10"
          :rowsPerPageOptions="[10, 25, 50]"
          dataKey="id"
          :globalFilterFields="['username', 'email', 'firstName', 'lastName']"
          responsiveLayout="scroll"
          class="users-table"
          stripedRows
        >
          <Column field="username" header="사용자명" sortable>
            <template #body="{ data }">
              <div class="user-cell">
                <span class="username">{{ data.username }}</span>
              </div>
            </template>
          </Column>
          <Column field="email" header="이메일" sortable />
          <Column header="이름" sortable>
            <template #body="{ data }">
              {{ data.firstName }} {{ data.lastName }}
            </template>
          </Column>
          <Column field="enabled" header="상태" sortable>
            <template #body="{ data }">
              <Tag :severity="getSeverity(data.enabled)" :value="data.enabled ? '활성' : '비활성'" />
            </template>
          </Column>
          <Column header="작업" style="width: 150px">
            <template #body>
              <div class="action-buttons">
                <Button icon="pi pi-pencil" text rounded severity="info" v-tooltip="'수정'" />
                <Button icon="pi pi-trash" text rounded severity="danger" v-tooltip="'삭제'" />
              </div>
            </template>
          </Column>
        </DataTable>
      </template>
    </Card>
  </div>
</template>

<style scoped>
.users-view {
  max-width: 1400px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 1.5rem;
}

.header-content h1 {
  font-size: 1.5rem;
  font-weight: 700;
  color: var(--text-color);
  margin: 0 0 0.5rem;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.header-content h1 i {
  color: var(--green-500);
}

.subtitle {
  color: var(--text-color-secondary);
  font-size: 0.9rem;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.table-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
}

.search-input {
  width: 300px;
}

.loading-spinner {
  display: flex;
  justify-content: center;
  padding: 3rem;
}

.user-cell {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.username {
  font-weight: 600;
  color: var(--text-color);
}

.action-buttons {
  display: flex;
  gap: 0.25rem;
}

.users-table :deep(.p-datatable-header) {
  background: transparent;
  border: none;
}
</style>
