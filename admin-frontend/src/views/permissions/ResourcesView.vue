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
const resources = ref<any[]>([]);

onMounted(async () => {
  setTimeout(() => {
    resources.value = [
      { id: '1', name: 'users', displayName: '사용자 리소스', type: 'API', scopes: ['read', 'write', 'delete'] },
      { id: '2', name: 'reports', displayName: '리포트 리소스', type: 'API', scopes: ['read', 'export'] },
      { id: '3', name: 'settings', displayName: '설정 리소스', type: 'API', scopes: ['read', 'write'] },
    ];
    loading.value = false;
  }, 500);
});
</script>

<template>
  <div class="resources-view">
    <header class="page-header">
      <div class="header-content">
        <h1><i class="pi pi-box"></i> 리소스 정의</h1>
        <p class="subtitle">보호할 리소스와 스코프를 정의합니다.</p>
      </div>
      <Button label="리소스 추가" icon="pi pi-plus" />
    </header>

    <Card>
      <template #content>
        <div class="table-toolbar">
          <IconField>
            <InputIcon class="pi pi-search" />
            <InputText placeholder="리소스 검색..." class="search-input" />
          </IconField>
        </div>

        <ProgressSpinner v-if="loading" class="loading-spinner" />

        <DataTable
          v-else
          :value="resources"
          :paginator="true"
          :rows="10"
          dataKey="id"
          responsiveLayout="scroll"
          stripedRows
        >
          <Column field="name" header="리소스 이름" sortable>
            <template #body="{ data }">
              <div class="resource-cell">
                <i class="pi pi-box resource-icon"></i>
                <span class="resource-name">{{ data.name }}</span>
              </div>
            </template>
          </Column>
          <Column field="displayName" header="표시 이름" />
          <Column field="type" header="유형">
            <template #body="{ data }">
              <Tag severity="info" :value="data.type" />
            </template>
          </Column>
          <Column field="scopes" header="스코프">
            <template #body="{ data }">
              <div class="scopes-cell">
                <Tag v-for="scope in data.scopes" :key="scope" severity="secondary" :value="scope" class="scope-tag" />
              </div>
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
.resources-view {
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
  color: var(--primary-color);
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

.resource-cell {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.resource-icon {
  color: var(--primary-color);
}

.resource-name {
  font-weight: 600;
  color: var(--text-color);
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
