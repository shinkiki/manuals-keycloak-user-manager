<script setup lang="ts">
import { ref, onMounted, computed } from 'vue';
import { useRoute } from 'vue-router';
import { useToast } from 'primevue/usetoast';

import Card from 'primevue/card';
import DataTable from 'primevue/datatable';
import Column from 'primevue/column';
import Button from 'primevue/button';
import InputText from 'primevue/inputtext';
import Textarea from 'primevue/textarea';
import IconField from 'primevue/iconfield';
import InputIcon from 'primevue/inputicon';
import Tag from 'primevue/tag';
import ProgressSpinner from 'primevue/progressspinner';
import Dialog from 'primevue/dialog';
import ConfirmDialog from 'primevue/confirmdialog';
import { useConfirm } from 'primevue/useconfirm';

import { fetchRoles, createRole, updateRole, deleteRole, type Role, type RoleRequest } from '@/services/realm';

const route = useRoute();
const toast = useToast();
const confirm = useConfirm();

const realmName = computed(() => route.params.realmName as string);

const loading = ref(true);
const roles = ref<Role[]>([]);
const searchQuery = ref('');
const dialogVisible = ref(false);
const dialogMode = ref<'create' | 'edit'>('create');
const saving = ref(false);

const formData = ref<RoleRequest>({
  name: '',
  description: '',
});
const editingRoleName = ref<string | null>(null);

const filteredRoles = computed(() => {
  if (!searchQuery.value) return roles.value;
  const query = searchQuery.value.toLowerCase();
  return roles.value.filter(
    (role) =>
      role.name.toLowerCase().includes(query) ||
      role.description?.toLowerCase().includes(query)
  );
});

const loadRoles = async () => {
  loading.value = true;
  try {
    roles.value = await fetchRoles(realmName.value);
  } catch (error: any) {
    toast.add({
      severity: 'error',
      summary: '오류',
      detail: '역할 목록을 불러오는데 실패했습니다.',
      life: 3000,
    });
    console.error('Failed to load roles:', error);
  } finally {
    loading.value = false;
  }
};

const openCreateDialog = () => {
  dialogMode.value = 'create';
  formData.value = {
    name: '',
    description: '',
  };
  editingRoleName.value = null;
  dialogVisible.value = true;
};

const openEditDialog = (role: Role) => {
  dialogMode.value = 'edit';
  formData.value = {
    name: role.name,
    description: role.description || '',
  };
  editingRoleName.value = role.name;
  dialogVisible.value = true;
};

const saveRole = async () => {
  saving.value = true;
  try {
    if (dialogMode.value === 'create') {
      await createRole(realmName.value, formData.value);
      toast.add({
        severity: 'success',
        summary: '성공',
        detail: '역할이 생성되었습니다.',
        life: 3000,
      });
    } else {
      await updateRole(realmName.value, editingRoleName.value!, formData.value);
      toast.add({
        severity: 'success',
        summary: '성공',
        detail: '역할이 수정되었습니다.',
        life: 3000,
      });
    }
    dialogVisible.value = false;
    await loadRoles();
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

const confirmDelete = (role: Role) => {
  confirm.require({
    message: `'${role.name}' 역할을 삭제하시겠습니까?`,
    header: '삭제 확인',
    icon: 'pi pi-exclamation-triangle',
    rejectClass: 'p-button-secondary p-button-outlined',
    rejectLabel: '취소',
    acceptLabel: '삭제',
    acceptClass: 'p-button-danger',
    accept: async () => {
      try {
        await deleteRole(realmName.value, role.name);
        toast.add({
          severity: 'success',
          summary: '성공',
          detail: '역할이 삭제되었습니다.',
          life: 3000,
        });
        await loadRoles();
      } catch (error: any) {
        toast.add({
          severity: 'error',
          summary: '오류',
          detail: '삭제에 실패했습니다.',
          life: 3000,
        });
        console.error('Failed to delete role:', error);
      }
    },
  });
};

onMounted(() => {
  loadRoles();
});
</script>

<template>
  <div class="roles-view">
    <ConfirmDialog />
    
    <header class="page-header">
      <div class="header-content">
        <h1><i class="pi pi-shield"></i> 역할 관리</h1>
        <p class="subtitle">
          <Tag severity="info" :value="realmName" /> 렐름의 역할을 관리합니다.
        </p>
      </div>
      <Button label="역할 추가" icon="pi pi-plus" @click="openCreateDialog" />
    </header>

    <Card>
      <template #content>
        <div class="table-toolbar">
          <IconField>
            <InputIcon class="pi pi-search" />
            <InputText v-model="searchQuery" placeholder="역할 검색..." class="search-input" />
          </IconField>
          <Button icon="pi pi-refresh" text rounded aria-label="새로고침" @click="loadRoles" :loading="loading" />
        </div>

        <ProgressSpinner v-if="loading" class="loading-spinner" />

        <DataTable
          v-else
          :value="filteredRoles"
          :paginator="true"
          :rows="10"
          :rowsPerPageOptions="[10, 25, 50]"
          dataKey="name"
          responsiveLayout="scroll"
          class="roles-table"
          stripedRows
        >
          <template #empty>
            <div class="empty-message">역할이 없습니다.</div>
          </template>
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
              <Tag :severity="data.composite > 0 ? 'warning' : 'secondary'" :value="data.composite > 0 ? '복합' : '단일'" />
            </template>
          </Column>
          <Column header="작업" style="width: 150px">
            <template #body="{ data }">
              <div class="action-buttons">
                <Button icon="pi pi-pencil" text rounded severity="info" v-tooltip="'수정'" @click="openEditDialog(data)" />
                <Button icon="pi pi-trash" text rounded severity="danger" v-tooltip="'삭제'" @click="confirmDelete(data)" />
              </div>
            </template>
          </Column>
        </DataTable>
      </template>
    </Card>

    <!-- Create/Edit Dialog -->
    <Dialog
      v-model:visible="dialogVisible"
      :header="dialogMode === 'create' ? '역할 추가' : '역할 수정'"
      :style="{ width: '500px' }"
      :modal="true"
    >
      <div class="form-field">
        <label for="name">역할명 *</label>
        <InputText
          id="name"
          v-model="formData.name"
          :disabled="dialogMode === 'edit'"
          class="w-full"
          placeholder="역할명을 입력하세요"
        />
      </div>

      <div class="form-field">
        <label for="description">설명</label>
        <Textarea id="description" v-model="formData.description" class="w-full" rows="3" placeholder="역할 설명을 입력하세요" />
      </div>

      <template #footer>
        <Button label="취소" severity="secondary" text @click="dialogVisible = false" />
        <Button
          :label="dialogMode === 'create' ? '생성' : '저장'"
          icon="pi pi-check"
          @click="saveRole"
          :loading="saving"
          :disabled="!formData.name"
        />
      </template>
    </Dialog>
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

.empty-message {
  text-align: center;
  padding: 2rem;
  color: var(--text-color-secondary);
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
</style>
