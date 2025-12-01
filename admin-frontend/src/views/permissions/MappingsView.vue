<script setup lang="ts">
import { ref, onMounted, computed, watch } from 'vue';
import { useConfirm } from 'primevue/useconfirm';
import { useToast } from 'primevue/usetoast';

import Card from 'primevue/card';
import DataTable from 'primevue/datatable';
import Column from 'primevue/column';
import Button from 'primevue/button';
import Tag from 'primevue/tag';
import ProgressSpinner from 'primevue/progressspinner';
import Dialog from 'primevue/dialog';
import Select from 'primevue/select';
import Checkbox from 'primevue/checkbox';
import ConfirmDialog from 'primevue/confirmdialog';
import Toast from 'primevue/toast';

import type { RolePermission, ResourceDefinition, Action, RolePermissionUpdateRequest } from '@/types/rbac';
import {
  fetchAllRolePermissions,
  fetchResources,
  updateRolePermissions,
  deleteRolePermissions,
} from '@/services/permissions';
import { fetchRoles as fetchRealmRoles, type Role } from '@/services/realm';
import { useRealmStore } from '@/stores/realm';

const realmStore = useRealmStore();
const confirm = useConfirm();
const toast = useToast();

const loading = ref(true);
const mappings = ref<RolePermission[]>([]);
const resources = ref<ResourceDefinition[]>([]);
const roles = ref<Role[]>([]);

// Dialog state
const dialogVisible = ref(false);
const dialogMode = ref<'add' | 'edit'>('add');
const selectedMapping = ref<RolePermission | null>(null);
const saving = ref(false);

// Form data
const formData = ref({
  roleName: '',
  resourceKey: '',
  actions: [] as Action[],
});

const availableActions: Action[] = ['READ', 'WRITE', 'MANAGE'];

// Grouped mappings by role for better display
const groupedMappings = computed(() => {
  const groups: Record<string, RolePermission[]> = {};
  mappings.value.forEach(m => {
    if (!groups[m.roleName]) {
      groups[m.roleName] = [];
    }
    groups[m.roleName]!.push(m);
  });
  return groups;
});

const dialogTitle = computed(() => dialogMode.value === 'add' ? '권한 매핑 추가' : '권한 매핑 수정');

const availableResources = computed(() => {
  return resources.value.map(r => ({
    label: `${r.name} (${r.resourceKey})`,
    value: r.resourceKey,
  }));
});

const availableRoles = computed(() => {
  return roles.value.map(r => ({
    label: r.name,
    value: r.name,
  }));
});

const loadData = async () => {
  loading.value = true;
  try {
    // 렐름이 선택되지 않았으면 역할 목록을 빈 배열로 설정
    const realmName = realmStore.selectedRealm;
    
    const [mappingsData, resourcesData] = await Promise.all([
      fetchAllRolePermissions(),
      fetchResources(),
    ]);
    
    // 렐름이 선택된 경우에만 역할 목록 조회
    let rolesData: Role[] = [];
    if (realmName) {
      rolesData = await fetchRealmRoles(realmName);
    }
    
    mappings.value = mappingsData;
    resources.value = resourcesData;
    roles.value = rolesData;
  } catch (error) {
    console.error('Failed to fetch data:', error);
    toast.add({ severity: 'error', summary: '오류', detail: '데이터를 불러오는데 실패했습니다.', life: 3000 });
  } finally {
    loading.value = false;
  }
};

// 렐름이 변경되면 데이터 다시 로드
watch(() => realmStore.selectedRealm, () => {
  loadData();
});

const openAddDialog = () => {
  dialogMode.value = 'add';
  selectedMapping.value = null;
  formData.value = {
    roleName: '',
    resourceKey: '',
    actions: ['READ'],
  };
  dialogVisible.value = true;
};

const openEditDialog = (mapping: RolePermission) => {
  dialogMode.value = 'edit';
  selectedMapping.value = mapping;
  formData.value = {
    roleName: mapping.roleName,
    resourceKey: mapping.resource.resourceKey,
    actions: [...mapping.actions],
  };
  dialogVisible.value = true;
};

const saveMapping = async () => {
  if (!formData.value.roleName || !formData.value.resourceKey || formData.value.actions.length === 0) {
    toast.add({ severity: 'warn', summary: '경고', detail: '역할, 리소스, 액션을 모두 선택해주세요.', life: 3000 });
    return;
  }

  saving.value = true;
  try {
    // Get existing permissions for this role
    const existingPermissions = mappings.value.filter(m => m.roleName === formData.value.roleName);
    
    // Build new assignments list
    const assignments: RolePermissionUpdateRequest['assignments'] = existingPermissions
      .filter(p => {
        // In edit mode, exclude the current mapping to be replaced
        if (dialogMode.value === 'edit' && selectedMapping.value) {
          return p.resource.resourceKey !== selectedMapping.value.resource.resourceKey;
        }
        // In add mode, exclude if same resource already exists
        return p.resource.resourceKey !== formData.value.resourceKey;
      })
      .map(p => ({
        resourceKey: p.resource.resourceKey,
        actions: [...p.actions],
      }));

    // Add the new/updated mapping
    assignments.push({
      resourceKey: formData.value.resourceKey,
      actions: formData.value.actions,
    });

    const payload: RolePermissionUpdateRequest = {
      roleName: formData.value.roleName,
      assignments,
    };

    await updateRolePermissions(formData.value.roleName, payload);
    toast.add({
      severity: 'success',
      summary: '성공',
      detail: dialogMode.value === 'add' ? '권한 매핑이 추가되었습니다.' : '권한 매핑이 수정되었습니다.',
      life: 3000,
    });

    dialogVisible.value = false;
    await loadData();
  } catch (error: any) {
    console.error('Failed to save mapping:', error);
    const message = error.response?.data?.message || '권한 매핑 저장에 실패했습니다.';
    toast.add({ severity: 'error', summary: '오류', detail: message, life: 3000 });
  } finally {
    saving.value = false;
  }
};

const confirmDeleteMapping = (mapping: RolePermission) => {
  confirm.require({
    message: `"${mapping.roleName}" 역할의 "${mapping.resource.name}" 리소스에 대한 권한을 삭제하시겠습니까?`,
    header: '권한 매핑 삭제',
    icon: 'pi pi-exclamation-triangle',
    rejectLabel: '취소',
    acceptLabel: '삭제',
    rejectClass: 'p-button-secondary p-button-outlined',
    acceptClass: 'p-button-danger',
    accept: async () => {
      try {
        // Get existing permissions for this role excluding the one to delete
        const existingPermissions = mappings.value.filter(
          m => m.roleName === mapping.roleName && m.resource.resourceKey !== mapping.resource.resourceKey
        );

        if (existingPermissions.length === 0) {
          // If no more permissions, delete all for this role
          await deleteRolePermissions(mapping.roleName);
        } else {
          // Update with remaining permissions
          const payload: RolePermissionUpdateRequest = {
            roleName: mapping.roleName,
            assignments: existingPermissions.map(p => ({
              resourceKey: p.resource.resourceKey,
              actions: [...p.actions],
            })),
          };
          await updateRolePermissions(mapping.roleName, payload);
        }

        toast.add({ severity: 'success', summary: '성공', detail: '권한 매핑이 삭제되었습니다.', life: 3000 });
        await loadData();
      } catch (error) {
        console.error('Failed to delete mapping:', error);
        toast.add({ severity: 'error', summary: '오류', detail: '권한 매핑 삭제에 실패했습니다.', life: 3000 });
      }
    },
  });
};

const confirmDeleteAllForRole = (roleName: string) => {
  confirm.require({
    message: `"${roleName}" 역할의 모든 권한 매핑을 삭제하시겠습니까?`,
    header: '전체 권한 삭제',
    icon: 'pi pi-exclamation-triangle',
    rejectLabel: '취소',
    acceptLabel: '삭제',
    rejectClass: 'p-button-secondary p-button-outlined',
    acceptClass: 'p-button-danger',
    accept: async () => {
      try {
        await deleteRolePermissions(roleName);
        toast.add({ severity: 'success', summary: '성공', detail: '역할의 모든 권한이 삭제되었습니다.', life: 3000 });
        await loadData();
      } catch (error) {
        console.error('Failed to delete all mappings:', error);
        toast.add({ severity: 'error', summary: '오류', detail: '권한 삭제에 실패했습니다.', life: 3000 });
      }
    },
  });
};

const getActionSeverity = (action: Action) => {
  switch (action) {
    case 'READ': return 'info';
    case 'WRITE': return 'warn';
    case 'MANAGE': return 'danger';
    default: return 'secondary';
  }
};

// @ts-ignore - kept for future use
const _toggleAction = (action: Action) => {
  const idx = formData.value.actions.indexOf(action);
  if (idx >= 0) {
    formData.value.actions.splice(idx, 1);
  } else {
    formData.value.actions.push(action);
  }
};

onMounted(() => {
  loadData();
});
</script>

<template>
  <div class="mappings-view">
    <Toast />
    <ConfirmDialog />

    <header class="page-header">
      <div class="header-content">
        <h1><i class="pi pi-link"></i> 권한 매핑</h1>
        <p class="subtitle">역할과 리소스 간의 권한을 매핑합니다.</p>
      </div>
      <Button label="매핑 추가" icon="pi pi-plus" @click="openAddDialog" />
    </header>

    <Card>
      <template #content>
        <ProgressSpinner v-if="loading" class="loading-spinner" />

        <div v-else-if="mappings.length === 0" class="empty-state">
          <i class="pi pi-link"></i>
          <p>권한 매핑이 없습니다.</p>
          <Button label="첫 매핑 추가" icon="pi pi-plus" @click="openAddDialog" />
        </div>

        <div v-else class="role-groups">
          <Card v-for="(permissions, roleName) in groupedMappings" :key="roleName" class="role-card">
            <template #header>
              <div class="role-header">
                <div class="role-info">
                  <i class="pi pi-shield"></i>
                  <span class="role-name">{{ roleName }}</span>
                  <Tag severity="secondary" :value="`${permissions.length}개 리소스`" />
                </div>
                <Button
                  icon="pi pi-trash"
                  text
                  rounded
                  severity="danger"
                  v-tooltip="'전체 삭제'"
                  @click="confirmDeleteAllForRole(roleName as string)"
                />
              </div>
            </template>
            <template #content>
              <DataTable :value="permissions" dataKey="resource.id" size="small">
                <Column field="resource.name" header="리소스">
                  <template #body="{ data }">
                    <div class="resource-cell">
                      <i class="pi pi-box"></i>
                      <div>
                        <div class="resource-name">{{ data.resource.name }}</div>
                        <div class="resource-key">{{ data.resource.resourceKey }}</div>
                      </div>
                    </div>
                  </template>
                </Column>
                <Column field="resource.type" header="유형">
                  <template #body="{ data }">
                    <Tag severity="info" :value="data.resource.type" />
                  </template>
                </Column>
                <Column field="actions" header="액션">
                  <template #body="{ data }">
                    <div class="actions-cell">
                      <Tag
                        v-for="action in data.actions"
                        :key="action"
                        :severity="getActionSeverity(action)"
                        :value="action"
                        class="action-tag"
                      />
                    </div>
                  </template>
                </Column>
                <Column header="작업" style="width: 100px">
                  <template #body="{ data }">
                    <div class="action-buttons">
                      <Button icon="pi pi-pencil" text rounded severity="info" v-tooltip="'수정'" @click="openEditDialog(data)" />
                      <Button icon="pi pi-trash" text rounded severity="danger" v-tooltip="'삭제'" @click="confirmDeleteMapping(data)" />
                    </div>
                  </template>
                </Column>
              </DataTable>
            </template>
          </Card>
        </div>
      </template>
    </Card>

    <!-- Add/Edit Dialog -->
    <Dialog
      v-model:visible="dialogVisible"
      :header="dialogTitle"
      :style="{ width: '500px' }"
      modal
      :closable="!saving"
      :closeOnEscape="!saving"
    >
      <div class="dialog-content">
        <div class="form-field">
          <label for="roleName">역할 *</label>
          <Select
            id="roleName"
            v-model="formData.roleName"
            :options="availableRoles"
            optionLabel="label"
            optionValue="value"
            placeholder="역할 선택"
            class="w-full"
            :disabled="dialogMode === 'edit'"
          />
          <small v-if="dialogMode === 'edit'" class="field-hint">역할은 수정할 수 없습니다.</small>
        </div>

        <div class="form-field">
          <label for="resource">리소스 *</label>
          <Select
            id="resource"
            v-model="formData.resourceKey"
            :options="availableResources"
            optionLabel="label"
            optionValue="value"
            placeholder="리소스 선택"
            class="w-full"
            :disabled="dialogMode === 'edit'"
          />
          <small v-if="dialogMode === 'edit'" class="field-hint">리소스는 수정할 수 없습니다. 삭제 후 다시 추가해주세요.</small>
        </div>

        <div class="form-field">
          <label>액션 *</label>
          <div class="actions-selection">
            <div v-for="action in availableActions" :key="action" class="action-option">
              <Checkbox
                :inputId="`action-${action}`"
                :value="action"
                v-model="formData.actions"
                @change="() => {}"
              />
              <label :for="`action-${action}`" class="action-label">
                <Tag :severity="getActionSeverity(action)" :value="action" />
                <span class="action-desc">
                  {{ action === 'READ' ? '읽기' : action === 'WRITE' ? '쓰기' : '관리' }}
                </span>
              </label>
            </div>
          </div>
        </div>
      </div>

      <template #footer>
        <Button label="취소" severity="secondary" outlined @click="dialogVisible = false" :disabled="saving" />
        <Button :label="dialogMode === 'add' ? '추가' : '저장'" icon="pi pi-check" @click="saveMapping" :loading="saving" />
      </template>
    </Dialog>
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

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 1rem;
  padding: 3rem;
  color: var(--text-color-secondary);
}

.empty-state i {
  font-size: 3rem;
  opacity: 0.5;
}

.role-groups {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.role-card {
  border: 1px solid var(--surface-border);
}

.role-card :deep(.p-card-header) {
  padding: 1rem 1.25rem;
  border-bottom: 1px solid var(--surface-border);
  background: var(--surface-50);
}

.role-card :deep(.p-card-body) {
  padding: 0;
}

.role-card :deep(.p-card-content) {
  padding: 0;
}

.role-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.role-info {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.role-info i {
  color: var(--yellow-500);
  font-size: 1.25rem;
}

.role-name {
  font-weight: 600;
  font-size: 1rem;
  color: var(--text-color);
}

.resource-cell {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.resource-cell i {
  color: var(--primary-color);
}

.resource-name {
  font-weight: 500;
  color: var(--text-color);
}

.resource-key {
  font-size: 0.75rem;
  color: var(--text-color-secondary);
  font-family: monospace;
}

.actions-cell {
  display: flex;
  flex-wrap: wrap;
  gap: 0.25rem;
}

.action-tag {
  font-size: 0.7rem;
}

.action-buttons {
  display: flex;
  gap: 0.25rem;
}

/* Dialog styles */
.dialog-content {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.form-field {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.form-field label {
  font-weight: 600;
  color: var(--text-color);
  font-size: 0.875rem;
}

.field-hint {
  color: var(--text-color-secondary);
  font-size: 0.75rem;
}

.actions-selection {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.action-option {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.action-label {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  cursor: pointer;
}

.action-desc {
  color: var(--text-color-secondary);
  font-size: 0.875rem;
}

.w-full {
  width: 100%;
}
</style>
