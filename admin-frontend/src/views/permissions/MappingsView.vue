<script setup lang="ts">
import { ref, onMounted } from 'vue';

import Card from 'primevue/card';
import DataTable from 'primevue/datatable';
import Column from 'primevue/column';
import Button from 'primevue/button';
import Tag from 'primevue/tag';
import ProgressSpinner from 'primevue/progressspinner';

const loading = ref(true);
const mappings = ref<any[]>([]);

onMounted(async () => {
  setTimeout(() => {
    mappings.value = [
      { id: '1', role: 'admin', resource: 'users', scopes: ['read', 'write', 'delete'], policy: 'Allow' },
      { id: '2', role: 'admin', resource: 'reports', scopes: ['read', 'export'], policy: 'Allow' },
      { id: '3', role: 'user', resource: 'users', scopes: ['read'], policy: 'Allow' },
      { id: '4', role: 'manager', resource: 'reports', scopes: ['read', 'export'], policy: 'Allow' },
    ];
    loading.value = false;
  }, 500);
});

const getPolicySeverity = (policy: string) => {
  return policy === 'Allow' ? 'success' : 'danger';
};
</script>

<template>
  <div class="mappings-view">
    <header class="page-header">
      <div class="header-content">
        <h1><i class="pi pi-link"></i> 권한 매핑</h1>
        <p class="subtitle">역할과 리소스 간의 권한을 매핑합니다.</p>
      </div>
      <Button label="매핑 추가" icon="pi pi-plus" />
    </header>

    <Card>
      <template #content>
        <ProgressSpinner v-if="loading" class="loading-spinner" />

        <DataTable
          v-else
          :value="mappings"
          :paginator="true"
          :rows="10"
          dataKey="id"
          responsiveLayout="scroll"
          stripedRows
        >
          <Column field="role" header="역할" sortable>
            <template #body="{ data }">
              <div class="role-cell">
                <i class="pi pi-shield"></i>
                <span>{{ data.role }}</span>
              </div>
            </template>
          </Column>
          <Column field="resource" header="리소스" sortable>
            <template #body="{ data }">
              <div class="resource-cell">
                <i class="pi pi-box"></i>
                <span>{{ data.resource }}</span>
              </div>
            </template>
          </Column>
          <Column field="scopes" header="스코프">
            <template #body="{ data }">
              <div class="scopes-cell">
                <Tag v-for="scope in data.scopes" :key="scope" severity="secondary" :value="scope" class="scope-tag" />
              </div>
            </template>
          </Column>
          <Column field="policy" header="정책" sortable>
            <template #body="{ data }">
              <Tag :severity="getPolicySeverity(data.policy)" :value="data.policy" />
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
.mappings-view {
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
  color: var(--purple-500);
}

.subtitle {
  color: var(--text-color-secondary);
  font-size: 0.9rem;
  margin: 0;
}

.loading-spinner {
  display: flex;
  justify-content: center;
  padding: 3rem;
}

.role-cell, .resource-cell {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-weight: 500;
}

.role-cell i {
  color: var(--yellow-500);
}

.resource-cell i {
  color: var(--primary-color);
}

.scopes-cell {
  display: flex;
  flex-wrap: wrap;
  gap: 0.25rem;
}

.scope-tag {
  font-size: 0.7rem;
}

.action-buttons {
  display: flex;
  gap: 0.25rem;
}
</style>
