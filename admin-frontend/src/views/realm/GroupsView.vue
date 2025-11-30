<script setup lang="ts">
import { ref, onMounted, computed, watch } from 'vue';
import { useRoute } from 'vue-router';
import { useToast } from 'primevue/usetoast';

import Card from 'primevue/card';
import Tree from 'primevue/tree';
import Button from 'primevue/button';
import InputText from 'primevue/inputtext';
import IconField from 'primevue/iconfield';
import InputIcon from 'primevue/inputicon';
import Tag from 'primevue/tag';
import ProgressSpinner from 'primevue/progressspinner';
import Dialog from 'primevue/dialog';
import ConfirmDialog from 'primevue/confirmdialog';
import { useConfirm } from 'primevue/useconfirm';
import type { TreeSelectionKeys, TreeNode } from 'primevue/tree';

import { fetchGroups, createGroup, updateGroup, deleteGroup, fetchGroupMembers, type Group, type GroupRequest, type User } from '@/services/realm';

const route = useRoute();
const toast = useToast();
const confirm = useConfirm();

const realmName = computed(() => route.params.realmName as string);

const loading = ref(true);
const groups = ref<TreeNode[]>([]);
const expandedKeys = ref<Record<string, boolean>>({});
const selectedKey = ref<TreeSelectionKeys>({});
const dialogVisible = ref(false);
const dialogMode = ref<'create' | 'edit'>('create');
const saving = ref(false);
const selectedGroup = ref<Group | null>(null);
const groupMembers = ref<User[]>([]);
const loadingMembers = ref(false);

const formData = ref<GroupRequest>({
  name: '',
});

// 그룹 데이터를 Tree 노드로 변환
const convertToTreeNodes = (groupList: Group[]): TreeNode[] => {
  return groupList.map((group) => ({
    key: group.id,
    label: group.name,
    data: group,
    icon: 'pi pi-folder',
    children: group.subGroups ? convertToTreeNodes(group.subGroups) : [],
  }));
};

const loadGroups = async () => {
  loading.value = true;
  try {
    const data = await fetchGroups(realmName.value);
    groups.value = convertToTreeNodes(data);
    // 모든 그룹 펼치기
    const keys: Record<string, boolean> = {};
    const collectKeys = (nodes: TreeNode[]) => {
      nodes.forEach((node) => {
        keys[node.key as string] = true;
        if (node.children) collectKeys(node.children);
      });
    };
    collectKeys(groups.value);
    expandedKeys.value = keys;
  } catch (error: any) {
    toast.add({
      severity: 'error',
      summary: '오류',
      detail: '그룹 목록을 불러오는데 실패했습니다.',
      life: 3000,
    });
    console.error('Failed to load groups:', error);
  } finally {
    loading.value = false;
  }
};

const loadGroupMembers = async (groupId: string) => {
  loadingMembers.value = true;
  try {
    groupMembers.value = await fetchGroupMembers(realmName.value, groupId);
  } catch (error: any) {
    groupMembers.value = [];
    console.error('Failed to load group members:', error);
  } finally {
    loadingMembers.value = false;
  }
};

// 선택된 그룹 변경 감지
watch(selectedKey, (newValue) => {
  if (newValue && Object.keys(newValue).length > 0) {
    const groupId = Object.keys(newValue)[0];
    // 선택된 그룹 데이터 찾기
    const findGroup = (nodes: TreeNode[]): Group | null => {
      for (const node of nodes) {
        if (node.key === groupId) return node.data as Group;
        if (node.children) {
          const found = findGroup(node.children);
          if (found) return found;
        }
      }
      return null;
    };
    selectedGroup.value = findGroup(groups.value);
    if (selectedGroup.value) {
      loadGroupMembers(selectedGroup.value.id);
    }
  } else {
    selectedGroup.value = null;
    groupMembers.value = [];
  }
});

const hasSelection = () => {
  return selectedKey.value && Object.keys(selectedKey.value).length > 0;
};

const openCreateDialog = () => {
  dialogMode.value = 'create';
  formData.value = { name: '' };
  dialogVisible.value = true;
};

const openEditDialog = () => {
  if (!selectedGroup.value) return;
  dialogMode.value = 'edit';
  formData.value = { name: selectedGroup.value.name };
  dialogVisible.value = true;
};

const saveGroup = async () => {
  saving.value = true;
  try {
    if (dialogMode.value === 'create') {
      await createGroup(realmName.value, formData.value);
      toast.add({
        severity: 'success',
        summary: '성공',
        detail: '그룹이 생성되었습니다.',
        life: 3000,
      });
    } else if (selectedGroup.value) {
      await updateGroup(realmName.value, selectedGroup.value.id, formData.value);
      toast.add({
        severity: 'success',
        summary: '성공',
        detail: '그룹이 수정되었습니다.',
        life: 3000,
      });
    }
    dialogVisible.value = false;
    await loadGroups();
  } catch (error: any) {
    toast.add({
      severity: 'error',
      summary: '오류',
      detail: error.response?.data?.message || '저장에 실패했습니다.',
      life: 3000,
    });
  } finally {
    saving.value = false;
  }
};

const confirmDelete = () => {
  if (!selectedGroup.value) return;
  const group = selectedGroup.value;
  
  confirm.require({
    message: `'${group.name}' 그룹을 삭제하시겠습니까?`,
    header: '삭제 확인',
    icon: 'pi pi-exclamation-triangle',
    rejectClass: 'p-button-secondary p-button-outlined',
    rejectLabel: '취소',
    acceptLabel: '삭제',
    acceptClass: 'p-button-danger',
    accept: async () => {
      try {
        await deleteGroup(realmName.value, group.id);
        toast.add({
          severity: 'success',
          summary: '성공',
          detail: '그룹이 삭제되었습니다.',
          life: 3000,
        });
        selectedKey.value = {};
        selectedGroup.value = null;
        await loadGroups();
      } catch (error: any) {
        toast.add({
          severity: 'error',
          summary: '오류',
          detail: '삭제에 실패했습니다.',
          life: 3000,
        });
        console.error('Failed to delete group:', error);
      }
    },
  });
};

onMounted(() => {
  loadGroups();
});
</script>

<template>
  <div class="groups-view">
    <ConfirmDialog />
    
    <header class="page-header">
      <div class="header-content">
        <h1><i class="pi pi-sitemap"></i> 그룹 관리</h1>
        <p class="subtitle">
          <Tag severity="info" :value="realmName" /> 렐름의 그룹을 관리합니다.
        </p>
      </div>
      <Button label="그룹 추가" icon="pi pi-plus" @click="openCreateDialog" />
    </header>

    <div class="groups-layout">
      <Card class="groups-tree-card">
        <template #title>
          <div class="card-title">
            <span>그룹 트리</span>
            <Button icon="pi pi-refresh" text rounded size="small" aria-label="새로고침" @click="loadGroups" :loading="loading" />
          </div>
        </template>
        <template #content>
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
              </div>
            </template>
          </Tree>
          
          <div v-if="!loading && groups.length === 0" class="empty-tree">
            <p>그룹이 없습니다.</p>
          </div>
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
          <div v-else-if="selectedGroup" class="group-details">
            <div class="detail-section">
              <h3>기본 정보</h3>
              <div class="detail-grid">
                <div class="detail-item">
                  <span class="detail-label">그룹명</span>
                  <span class="detail-value">{{ selectedGroup.name }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">경로</span>
                  <span class="detail-value">{{ selectedGroup.path }}</span>
                </div>
              </div>
            </div>

            <div class="detail-section">
              <h3>그룹 멤버 ({{ groupMembers.length }}명)</h3>
              <ProgressSpinner v-if="loadingMembers" class="loading-spinner-small" />
              <div v-else-if="groupMembers.length > 0" class="members-list">
                <div v-for="member in groupMembers" :key="member.id" class="member-item">
                  <i class="pi pi-user"></i>
                  <span>{{ member.username }}</span>
                  <span class="member-email">{{ member.email }}</span>
                </div>
              </div>
              <div v-else class="no-members">
                <p>그룹에 멤버가 없습니다.</p>
              </div>
            </div>

            <div class="detail-actions">
              <Button label="수정" icon="pi pi-pencil" severity="info" @click="openEditDialog" />
              <Button label="삭제" icon="pi pi-trash" severity="danger" outlined @click="confirmDelete" />
            </div>
          </div>
        </template>
      </Card>
    </div>

    <!-- Create/Edit Dialog -->
    <Dialog
      v-model:visible="dialogVisible"
      :header="dialogMode === 'create' ? '그룹 추가' : '그룹 수정'"
      :style="{ width: '400px' }"
      :modal="true"
    >
      <div class="form-field">
        <label for="name">그룹명 *</label>
        <InputText
          id="name"
          v-model="formData.name"
          class="w-full"
          placeholder="그룹명을 입력하세요"
        />
      </div>

      <template #footer>
        <Button label="취소" severity="secondary" text @click="dialogVisible = false" />
        <Button
          :label="dialogMode === 'create' ? '생성' : '저장'"
          icon="pi pi-check"
          @click="saveGroup"
          :loading="saving"
          :disabled="!formData.name"
        />
      </template>
    </Dialog>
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

.loading-spinner {
  display: flex;
  justify-content: center;
  padding: 2rem;
}

.loading-spinner-small {
  width: 30px;
  height: 30px;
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

.empty-tree {
  text-align: center;
  padding: 2rem;
  color: var(--text-color-secondary);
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

.members-list {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
  max-height: 200px;
  overflow-y: auto;
}

.member-item {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.5rem;
  background: var(--surface-50);
  border-radius: 4px;
}

.member-item i {
  color: var(--primary-color);
}

.member-email {
  color: var(--text-color-secondary);
  font-size: 0.85rem;
  margin-left: auto;
}

.no-members {
  text-align: center;
  padding: 1rem;
  color: var(--text-color-secondary);
}

.detail-actions {
  display: flex;
  gap: 0.5rem;
  padding-top: 1rem;
  border-top: 1px solid var(--surface-border);
}

.form-field {
  margin-bottom: 1rem;
}

.form-field label {
  display: block;
  margin-bottom: 0.5rem;
  font-weight: 500;
  color: var(--text-color);
}

.w-full {
  width: 100%;
}

@media (max-width: 1024px) {
  .groups-layout {
    grid-template-columns: 1fr;
  }
}
</style>
