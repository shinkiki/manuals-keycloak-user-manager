<script setup lang="ts">
import { ref, onMounted } from 'vue';

import Card from 'primevue/card';
import DataTable from 'primevue/datatable';
import Column from 'primevue/column';
import Button from 'primevue/button';
import InputText from 'primevue/inputtext';
import IconField from 'primevue/iconfield';
import InputIcon from 'primevue/inputicon';
import Tag from 'primevue/tag';
import ProgressSpinner from 'primevue/progressspinner';

const loading = ref(true);
const clients = ref<any[]>([]);

onMounted(async () => {
  setTimeout(() => {
    clients.value = [
      { id: '1', clientId: 'admin-console', name: 'Admin Console', protocol: 'openid-connect', enabled: true, publicClient: false },
      { id: '2', clientId: 'web-app', name: 'Web Application', protocol: 'openid-connect', enabled: true, publicClient: true },
      { id: '3', clientId: 'mobile-app', name: 'Mobile App', protocol: 'openid-connect', enabled: true, publicClient: true },
    ];
    loading.value = false;
  }, 500);
});

const getStatusSeverity = (enabled: boolean) => {
  return enabled ? 'success' : 'danger';
};
</script>

<template>
  <div class="clients-view">
    <header class="page-header">
      <div class="header-content">
        <h1><i class="pi pi-desktop"></i> 클라이언트 관리</h1>
        <p class="subtitle">OAuth/OIDC 클라이언트를 관리합니다.</p>
      </div>
      <Button label="클라이언트 추가" icon="pi pi-plus" />
    </header>

    <Card>
      <template #content>
        <div class="table-toolbar">
          <IconField>
            <InputIcon class="pi pi-search" />
            <InputText placeholder="클라이언트 검색..." class="search-input" />
          </IconField>
        </div>

        <ProgressSpinner v-if="loading" class="loading-spinner" />

        <DataTable
          v-else
          :value="clients"
          :paginator="true"
          :rows="10"
          dataKey="id"
          responsiveLayout="scroll"
          stripedRows
        >
          <Column field="clientId" header="클라이언트 ID" sortable>
            <template #body="{ data }">
              <div class="client-cell">
                <i class="pi pi-desktop"></i>
                <span class="client-id">{{ data.clientId }}</span>
              </div>
            </template>
          </Column>
          <Column field="name" header="이름" />
          <Column field="protocol" header="프로토콜">
            <template #body="{ data }">
              <Tag severity="info" :value="data.protocol" />
            </template>
          </Column>
          <Column field="publicClient" header="유형" sortable>
            <template #body="{ data }">
              <Tag :severity="data.publicClient ? 'warning' : 'secondary'" :value="data.publicClient ? 'Public' : 'Confidential'" />
            </template>
          </Column>
          <Column field="enabled" header="상태" sortable>
            <template #body="{ data }">
              <Tag :severity="getStatusSeverity(data.enabled)" :value="data.enabled ? '활성' : '비활성'" />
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
.clients-view {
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
  color: var(--cyan-500);
}

.subtitle {
  color: var(--text-color-secondary);
  font-size: 0.9rem;
  margin: 0;
}

.table-toolbar {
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

.client-cell {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.client-cell i {
  color: var(--cyan-500);
}

.client-id {
  font-weight: 600;
  color: var(--text-color);
  font-family: monospace;
}

.action-buttons {
  display: flex;
  gap: 0.25rem;
}
</style>
