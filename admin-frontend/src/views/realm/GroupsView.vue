<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRoute } from 'vue-router';

import Card from 'primevue/card';
import Tree from 'primevue/tree';
import Button from 'primevue/button';
import InputText from 'primevue/inputtext';
import IconField from 'primevue/iconfield';
import InputIcon from 'primevue/inputicon';
import Tag from 'primevue/tag';
import ProgressSpinner from 'primevue/progressspinner';
import type { TreeSelectionKeys } from 'primevue/tree';

const route = useRoute();
const realmName = route.params.realmName as string;

const loading = ref(true);
const groups = ref<any[]>([]);
const expandedKeys = ref<Record<string, boolean>>({});
const selectedKey = ref<TreeSelectionKeys>({});

onMounted(async () => {
  // Keycloak Admin API에서 그룹 목록 조회 예정
  setTimeout(() => {
    groups.value = [
      {
        key: '1',
        label: '개발팀',
        data: { id: '1', name: '개발팀', memberCount: 15 },
        icon: 'pi pi-folder',
        children: [
          { key: '1-1', label: '프론트엔드', data: { id: '1-1', name: '프론트엔드', memberCount: 5 }, icon: 'pi pi-folder' },
          { key: '1-2', label: '백엔드', data: { id: '1-2', name: '백엔드', memberCount: 7 }, icon: 'pi pi-folder' },
          { key: '1-3', label: 'DevOps', data: { id: '1-3', name: 'DevOps', memberCount: 3 }, icon: 'pi pi-folder' },
        ],
      },
      {
        key: '2',
        label: '운영팀',
        data: { id: '2', name: '운영팀', memberCount: 8 },
        icon: 'pi pi-folder',
        children: [
          { key: '2-1', label: '고객지원', data: { id: '2-1', name: '고객지원', memberCount: 5 }, icon: 'pi pi-folder' },
          { key: '2-2', label: '시스템관리', data: { id: '2-2', name: '시스템관리', memberCount: 3 }, icon: 'pi pi-folder' },
        ],
      },
      {
        key: '3',
        label: '경영지원',
        data: { id: '3', name: '경영지원', memberCount: 10 },
        icon: 'pi pi-folder',
      },
    ];
    expandedKeys.value = { '1': true, '2': true };
    loading.value = false;
  }, 500);
});

const hasSelection = () => {
  return selectedKey.value && Object.keys(selectedKey.value).length > 0;
};
</script>

<template>
  <div class="groups-view">
    <header class="page-header">
      <div class="header-content">
        <h1><i class="pi pi-sitemap"></i> 그룹 관리</h1>
        <p class="subtitle">
          <Tag severity="info" :value="realmName" /> 렐름의 그룹을 관리합니다.
        </p>
      </div>
      <Button label="그룹 추가" icon="pi pi-plus" />
    </header>

    <div class="groups-layout">
      <Card class="groups-tree-card">
        <template #title>
          <div class="card-title">
            <span>그룹 트리</span>
            <Button icon="pi pi-refresh" text rounded size="small" aria-label="새로고침" />
          </div>
        </template>
        <template #content>
          <div class="search-box">
            <IconField>
              <InputIcon class="pi pi-search" />
              <InputText placeholder="그룹 검색..." class="search-input" />
            </IconField>
          </div>

          <ProgressSpinner v-if="loading" class="loading-spinner" />

          <Tree
            v-else
            :value="groups"
            v-model:expandedKeys="expandedKeys"
            v-model:selectionKeys="selectedKey"
            selectionMode="single"
            class="groups-tree"
          >
            <template #default="{ node }">
              <div class="tree-node">
                <span class="node-label">{{ node.label }}</span>
                <Tag severity="secondary" :value="`${node.data.memberCount}명`" class="member-count" />
              </div>
            </template>
          </Tree>
        </template>
      </Card>

      <Card class="group-detail-card">
        <template #title>
          그룹 상세
        </template>
        <template #content>
          <div v-if="!hasSelection()" class="no-selection">
            <i class="pi pi-info-circle"></i>
            <p>왼쪽 트리에서 그룹을 선택하세요.</p>
          </div>
          <div v-else class="group-details">
            <div class="detail-section">
              <h3>기본 정보</h3>
              <div class="detail-grid">
                <div class="detail-item">
                  <span class="detail-label">그룹명</span>
                  <span class="detail-value">선택된 그룹</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">경로</span>
                  <span class="detail-value">/그룹경로</span>
                </div>
              </div>
            </div>
            <div class="detail-actions">
              <Button label="수정" icon="pi pi-pencil" severity="info" />
              <Button label="삭제" icon="pi pi-trash" severity="danger" outlined />
            </div>
          </div>
        </template>
      </Card>
    </div>
  </div>
</template>

<style scoped>
.groups-view {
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
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.groups-layout {
  display: grid;
  grid-template-columns: 400px 1fr;
  gap: 1.5rem;
}

.card-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-box {
  margin-bottom: 1rem;
}

.search-input {
  width: 100%;
}

.loading-spinner {
  display: flex;
  justify-content: center;
  padding: 2rem;
}

.groups-tree {
  border: none;
  padding: 0;
}

.tree-node {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.node-label {
  font-weight: 500;
}

.member-count {
  font-size: 0.7rem;
}

.no-selection {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 3rem;
  color: var(--text-color-muted);
  text-align: center;
}

.no-selection i {
  font-size: 3rem;
  margin-bottom: 1rem;
}

.group-details {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.detail-section h3 {
  font-size: 1rem;
  color: var(--text-color);
  margin: 0 0 1rem;
  padding-bottom: 0.5rem;
  border-bottom: 1px solid var(--surface-border);
}

.detail-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 1rem;
}

.detail-item {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

.detail-label {
  font-size: 0.75rem;
  color: var(--text-color-secondary);
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

.detail-value {
  font-weight: 600;
  color: var(--text-color);
}

.detail-actions {
  display: flex;
  gap: 0.5rem;
  padding-top: 1rem;
  border-top: 1px solid var(--surface-border);
}

@media (max-width: 1024px) {
  .groups-layout {
    grid-template-columns: 1fr;
  }
}
</style>
