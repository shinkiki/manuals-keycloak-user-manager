<script setup lang="ts">
import { ref, onMounted, computed } from 'vue';
import { useRoute } from 'vue-router';
import { useToast } from 'primevue/usetoast';

import Card from 'primevue/card';
import DataTable from 'primevue/datatable';
import Column from 'primevue/column';
import Button from 'primevue/button';
import InputText from 'primevue/inputtext';
import IconField from 'primevue/iconfield';
import InputIcon from 'primevue/inputicon';
import Tag from 'primevue/tag';
import ProgressSpinner from 'primevue/progressspinner';
import Dialog from 'primevue/dialog';
import Checkbox from 'primevue/checkbox';
import ConfirmDialog from 'primevue/confirmdialog';
import { useConfirm } from 'primevue/useconfirm';

import { fetchUsers, createUser, updateUser, deleteUser, type User, type UserRequest } from '@/services/realm';

const route = useRoute();
const toast = useToast();
const confirm = useConfirm();

const realmName = computed(() => route.params.realmName as string);

const loading = ref(true);
const users = ref<User[]>([]);
const searchQuery = ref('');
const dialogVisible = ref(false);
const dialogMode = ref<'create' | 'edit'>('create');
const saving = ref(false);

const formData = ref<UserRequest>({
  username: '',
  email: '',
  firstName: '',
  lastName: '',
  password: '',
  enabled: true,
});
const editingUserId = ref<string | null>(null);

const filteredUsers = computed(() => {
  if (!searchQuery.value) return users.value;
  const query = searchQuery.value.toLowerCase();
  return users.value.filter(
    (user) =>
      user.username.toLowerCase().includes(query) ||
      user.email?.toLowerCase().includes(query) ||
      user.firstName?.toLowerCase().includes(query) ||
      user.lastName?.toLowerCase().includes(query)
  );
});

const loadUsers = async () => {
  loading.value = true;
  try {
    users.value = await fetchUsers(realmName.value);
  } catch (error: any) {
    toast.add({
      severity: 'error',
      summary: '오류',
      detail: '사용자 목록을 불러오는데 실패했습니다.',
      life: 3000,
    });
  } finally {
    loading.value = false;
  }
};

const openCreateDialog = () => {
  dialogMode.value = 'create';
  formData.value = {
    username: '',
    email: '',
    firstName: '',
    lastName: '',
    password: '',
    enabled: true,
  };
  editingUserId.value = null;
  dialogVisible.value = true;
};

const openEditDialog = (user: User) => {
  dialogMode.value = 'edit';
  formData.value = {
    username: user.username,
    email: user.email || '',
    firstName: user.firstName || '',
    lastName: user.lastName || '',
    password: '',
    enabled: user.enabled,
  };
  editingUserId.value = user.id;
  dialogVisible.value = true;
};

const saveUser = async () => {
  saving.value = true;
  try {
    if (dialogMode.value === 'create') {
      await createUser(realmName.value, formData.value);
      toast.add({
        severity: 'success',
        summary: '성공',
        detail: '사용자가 생성되었습니다.',
        life: 3000,
      });
    } else {
      await updateUser(realmName.value, editingUserId.value!, formData.value);
      toast.add({
        severity: 'success',
        summary: '성공',
        detail: '사용자 정보가 수정되었습니다.',
        life: 3000,
      });
    }
    dialogVisible.value = false;
    await loadUsers();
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

const confirmDelete = (user: User) => {
  confirm.require({
    message: `'${user.username}' 사용자를 삭제하시겠습니까?`,
    header: '삭제 확인',
    icon: 'pi pi-exclamation-triangle',
    rejectClass: 'p-button-secondary p-button-outlined',
    rejectLabel: '취소',
    acceptLabel: '삭제',
    acceptClass: 'p-button-danger',
    accept: async () => {
      try {
        await deleteUser(realmName.value, user.id);
        toast.add({
          severity: 'success',
          summary: '성공',
          detail: '사용자가 삭제되었습니다.',
          life: 3000,
        });
        await loadUsers();
      } catch (error: any) {
        toast.add({
          severity: 'error',
          summary: '오류',
          detail: '삭제에 실패했습니다.',
          life: 3000,
        });
      }
    },
  });
};

const getSeverity = (enabled: boolean) => {
  return enabled ? 'success' : 'danger';
};

onMounted(() => {
  loadUsers();
});
</script>

<template>
  <div class="users-view">
    <ConfirmDialog />
    
    <header class="page-header">
      <div class="header-content">
        <h1><i class="pi pi-users"></i> 사용자 관리</h1>
        <p class="subtitle">
          <Tag severity="info" :value="realmName" /> 렐름의 사용자를 관리합니다.
        </p>
      </div>
      <Button label="사용자 추가" icon="pi pi-plus" @click="openCreateDialog" />
    </header>

    <Card>
      <template #content>
        <div class="table-toolbar">
          <IconField>
            <InputIcon class="pi pi-search" />
            <InputText v-model="searchQuery" placeholder="사용자 검색..." class="search-input" />
          </IconField>
          <Button icon="pi pi-refresh" text rounded aria-label="새로고침" @click="loadUsers" :loading="loading" />
        </div>

        <ProgressSpinner v-if="loading" class="loading-spinner" />

        <DataTable
          v-else
          :value="filteredUsers"
          :paginator="true"
          :rows="10"
          :rowsPerPageOptions="[10, 25, 50]"
          dataKey="id"
          responsiveLayout="scroll"
          class="users-table"
          stripedRows
        >
          <template #empty>
            <div class="empty-message">사용자가 없습니다.</div>
          </template>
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
      :header="dialogMode === 'create' ? '사용자 추가' : '사용자 수정'"
      :style="{ width: '500px' }"
      :modal="true"
      class="user-dialog"
    >
      <div class="form-field">
        <label for="username">사용자명 *</label>
        <InputText
          id="username"
          v-model="formData.username"
          :disabled="dialogMode === 'edit'"
          class="w-full"
          placeholder="사용자명을 입력하세요"
        />
      </div>

      <div class="form-field">
        <label for="email">이메일</label>
        <InputText id="email" v-model="formData.email" class="w-full" placeholder="이메일을 입력하세요" />
      </div>

      <div class="form-row">
        <div class="form-field">
          <label for="firstName">이름</label>
          <InputText id="firstName" v-model="formData.firstName" class="w-full" placeholder="이름" />
        </div>
        <div class="form-field">
          <label for="lastName">성</label>
          <InputText id="lastName" v-model="formData.lastName" class="w-full" placeholder="성" />
        </div>
      </div>

      <div class="form-field">
        <label for="password">{{ dialogMode === 'create' ? '비밀번호 *' : '새 비밀번호' }}</label>
        <InputText
          id="password"
          v-model="formData.password"
          type="password"
          class="w-full"
          :placeholder="dialogMode === 'create' ? '비밀번호를 입력하세요' : '변경시에만 입력하세요'"
        />
      </div>

      <div class="form-field checkbox-field">
        <Checkbox id="enabled" v-model="formData.enabled" :binary="true" />
        <label for="enabled">활성화</label>
      </div>

      <template #footer>
        <Button label="취소" severity="secondary" text @click="dialogVisible = false" />
        <Button
          :label="dialogMode === 'create' ? '생성' : '저장'"
          icon="pi pi-check"
          @click="saveUser"
          :loading="saving"
          :disabled="!formData.username || (dialogMode === 'create' && !formData.password)"
        />
      </template>
    </Dialog>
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

.empty-message {
  text-align: center;
  padding: 2rem;
  color: var(--text-color-secondary);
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

.form-field {
  margin-bottom: 1rem;
}

.form-field label {
  display: block;
  margin-bottom: 0.5rem;
  font-weight: 500;
  color: var(--text-color);
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1rem;
}

.checkbox-field {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.checkbox-field label {
  margin-bottom: 0;
}

.w-full {
  width: 100%;
}
</style>
