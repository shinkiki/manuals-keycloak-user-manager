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
const roles = ref<any[]>([]);
const searchQuery = ref('');

onMounted(async () => {
  // TODO: Keycloak Admin API에서 역할 목록 조회
  setTimeout(() => {
    roles.value = [
      { id: '1', name: 'admin', description: '관리자 역할', composite: false, clientRole: false },
      { id: '2', name: 'user', description: '일반 사용자 역할', composite: false, clientRole: false },
      { id: '3', name: 'manager', description: '매니저 역할', composite: true, clientRole: false },
    ];
    loading.value = false;
  }, 500);
});
</script>

<template>
  <div class="roles-view">
    <header class="page-header">
      <div class="header-content">
        <h1><i class="pi pi-shield"></i> 역할 관리</h1>
        <p class="subtitle">
          <Tag severity="info" :value="realmName" /> 렐름의 역할을 관리합니다.
        </p>
      </div>
      <Button label="역할 추가" icon="pi pi-plus" />
    </header>

    <Card>
      <template #content>
        <div class="table-toolbar">
          <IconField>
            <InputIcon class="pi pi-search" />
            <InputText v-model="searchQuery" placeholder="역할 검색..." class="search-input" />
          </IconField>
          <Button icon="pi pi-refresh" text rounded aria-label="새로고침" />
        </div>

        <ProgressSpinner v-if="loading" class="loading-spinner" />

        <DataTable
          v-else
          :value="roles"
          :paginator="true"
          :rows="10"
          :rowsPerPageOptions="[10, 25, 50]"
          dataKey="id"
          responsiveLayout="scroll"
          class="roles-table"
          stripedRows
        >
          <Column field="name" header="역할명" sortable>
            <template #body="{ data }">
              <div class="role-cell">
                <i class="pi pi-shield role-icon"></i>
                <span class="role-name">{{ data.name }}</span>
              </div>
            </template>
          </Column>
          <Column field="description" header="설명" />
          <Column field="composite" header="유형" sortable>
            <template #body="{ data }">
              <Tag :severity="data.composite ? 'warning' : 'secondary'" :value="data.composite ? '복합' : '단일'" />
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
.roles-view {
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
  color: var(--yellow-500);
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

.role-cell {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.role-icon {
  color: var(--yellow-500);
}

.role-name {
  font-weight: 600;
  color: var(--text-color);
}

.action-buttons {
  display: flex;
  gap: 0.25rem;
}
</style>
