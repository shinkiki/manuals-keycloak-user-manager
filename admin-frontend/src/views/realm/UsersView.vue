<script setup lang="ts">
import { ref, onMounted, computed, watch } from 'vue';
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
import Tabs from 'primevue/tabs';
import TabList from 'primevue/tablist';
import Tab from 'primevue/tab';
import TabPanels from 'primevue/tabpanels';
import TabPanel from 'primevue/tabpanel';
import Listbox from 'primevue/listbox';

import {
  fetchUsers,
  createUser,
  updateUser,
  deleteUser,
  fetchUserRealmRoles,
  fetchAvailableRealmRolesForUser,
  addRealmRolesToUser,
  removeRealmRolesFromUser,
  fetchUserGroups,
  addUserToGroup,
  removeUserFromGroup,
  fetchGroups,
  type User,
  type UserRequest,
  type Role,
  type Group,
} from '@/services/realm';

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

// 역할/그룹 탭 관련 상태
const activeTab = ref('0');
const rolesLoading = ref(false);
const groupsLoading = ref(false);

// 역할 관련 상태
const assignedRoles = ref<Role[]>([]);
const availableRoles = ref<Role[]>([]);
const selectedAssignedRoles = ref<Role[]>([]);
const selectedAvailableRoles = ref<Role[]>([]);

// 그룹 관련 상태
const userGroups = ref<Group[]>([]);
const allGroups = ref<Group[]>([]);
const selectedUserGroups = ref<Group[]>([]);
const selectedAvailableGroups = ref<Group[]>([]);
const availableGroups = computed(() => {
  const userGroupIds = new Set(userGroups.value.map(g => g.id));
  return allGroups.value.filter(g => !userGroupIds.has(g.id));
});

// 역할 로드
const loadUserRoles = async () => {
  if (!editingUserId.value) return;
  rolesLoading.value = true;
  try {
    const [assigned, available] = await Promise.all([
      fetchUserRealmRoles(realmName.value, editingUserId.value),
      fetchAvailableRealmRolesForUser(realmName.value, editingUserId.value),
    ]);
    assignedRoles.value = assigned;
    availableRoles.value = available;
    selectedAssignedRoles.value = [];
    selectedAvailableRoles.value = [];
  } catch (error: any) {
    toast.add({
      severity: 'error',
      summary: '오류',
      detail: '역할 정보를 불러오는데 실패했습니다.',
      life: 3000,
    });
  } finally {
    rolesLoading.value = false;
  }
};

// 역할 추가
const addRolesToUser = async () => {
  if (!editingUserId.value || selectedAvailableRoles.value.length === 0) return;
  try {
    const roleNames = selectedAvailableRoles.value.map(r => r.name);
    await addRealmRolesToUser(realmName.value, editingUserId.value, roleNames);
    toast.add({
      severity: 'success',
      summary: '성공',
      detail: '역할이 추가되었습니다.',
      life: 3000,
    });
    await loadUserRoles();
  } catch (error: any) {
    toast.add({
      severity: 'error',
      summary: '오류',
      detail: '역할 추가에 실패했습니다.',
      life: 3000,
    });
  }
};

// 역할 제거
const removeRolesFromUser = async () => {
  if (!editingUserId.value || selectedAssignedRoles.value.length === 0) return;
  try {
    const roleNames = selectedAssignedRoles.value.map(r => r.name);
    await removeRealmRolesFromUser(realmName.value, editingUserId.value, roleNames);
    toast.add({
      severity: 'success',
      summary: '성공',
      detail: '역할이 제거되었습니다.',
      life: 3000,
    });
    await loadUserRoles();
  } catch (error: any) {
    toast.add({
      severity: 'error',
      summary: '오류',
      detail: '역할 제거에 실패했습니다.',
      life: 3000,
    });
  }
};

// 그룹 로드
const loadUserGroups = async () => {
  if (!editingUserId.value) return;
  groupsLoading.value = true;
  try {
    const [groups, all] = await Promise.all([
      fetchUserGroups(realmName.value, editingUserId.value),
      fetchGroups(realmName.value),
    ]);
    userGroups.value = groups;
    allGroups.value = all;
    selectedUserGroups.value = [];
    selectedAvailableGroups.value = [];
  } catch (error: any) {
    toast.add({
      severity: 'error',
      summary: '오류',
      detail: '그룹 정보를 불러오는데 실패했습니다.',
      life: 3000,
    });
  } finally {
    groupsLoading.value = false;
  }
};

// 그룹에 사용자 추가
const addToGroup = async () => {
  if (!editingUserId.value || selectedAvailableGroups.value.length === 0) return;
  try {
    for (const group of selectedAvailableGroups.value) {
      await addUserToGroup(realmName.value, editingUserId.value, group.id);
    }
    toast.add({
      severity: 'success',
      summary: '성공',
      detail: '그룹에 추가되었습니다.',
      life: 3000,
    });
    await loadUserGroups();
  } catch (error: any) {
    toast.add({
      severity: 'error',
      summary: '오류',
      detail: '그룹 추가에 실패했습니다.',
      life: 3000,
    });
  }
};

// 그룹에서 사용자 제거
const removeFromGroup = async () => {
  if (!editingUserId.value || selectedUserGroups.value.length === 0) return;
  try {
    for (const group of selectedUserGroups.value) {
      await removeUserFromGroup(realmName.value, editingUserId.value, group.id);
    }
    toast.add({
      severity: 'success',
      summary: '성공',
      detail: '그룹에서 제거되었습니다.',
      life: 3000,
    });
    await loadUserGroups();
  } catch (error: any) {
    toast.add({
      severity: 'error',
      summary: '오류',
      detail: '그룹 제거에 실패했습니다.',
      life: 3000,
    });
  }
};

// 탭 변경 시 데이터 로드
watch(activeTab, (newTab) => {
  if (dialogMode.value === 'edit' && editingUserId.value) {
    if (newTab === '1') {
      loadUserRoles();
    } else if (newTab === '2') {
      loadUserGroups();
    }
  }
});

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
      :style="{ width: dialogMode === 'edit' ? '700px' : '500px' }"
      :modal="true"
      class="user-dialog"
      @hide="activeTab = '0'"
    >
      <!-- 생성 모드: 기본 폼만 표시 -->
      <template v-if="dialogMode === 'create'">
        <div class="form-field">
          <label for="username">사용자명 *</label>
          <InputText
            id="username"
            v-model="formData.username"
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
          <label for="password">비밀번호 *</label>
          <InputText
            id="password"
            v-model="formData.password"
            type="password"
            class="w-full"
            placeholder="비밀번호를 입력하세요"
          />
        </div>

        <div class="form-field checkbox-field">
          <Checkbox id="enabled" v-model="formData.enabled" :binary="true" />
          <label for="enabled">활성화</label>
        </div>
      </template>

      <!-- 편집 모드: 탭으로 기본정보/역할/그룹 표시 -->
      <template v-else>
        <Tabs v-model:value="activeTab">
          <TabList>
            <Tab value="0"><i class="pi pi-user"></i> 기본 정보</Tab>
            <Tab value="1"><i class="pi pi-key"></i> 역할</Tab>
            <Tab value="2"><i class="pi pi-users"></i> 그룹</Tab>
          </TabList>
          <TabPanels>
            <!-- 기본 정보 탭 -->
            <TabPanel value="0">
              <div class="tab-content">
                <div class="form-field">
                  <label for="username-edit">사용자명</label>
                  <InputText
                    id="username-edit"
                    v-model="formData.username"
                    :disabled="true"
                    class="w-full"
                  />
                </div>

                <div class="form-field">
                  <label for="email-edit">이메일</label>
                  <InputText id="email-edit" v-model="formData.email" class="w-full" placeholder="이메일을 입력하세요" />
                </div>

                <div class="form-row">
                  <div class="form-field">
                    <label for="firstName-edit">이름</label>
                    <InputText id="firstName-edit" v-model="formData.firstName" class="w-full" placeholder="이름" />
                  </div>
                  <div class="form-field">
                    <label for="lastName-edit">성</label>
                    <InputText id="lastName-edit" v-model="formData.lastName" class="w-full" placeholder="성" />
                  </div>
                </div>

                <div class="form-field">
                  <label for="password-edit">새 비밀번호</label>
                  <InputText
                    id="password-edit"
                    v-model="formData.password"
                    type="password"
                    class="w-full"
                    placeholder="변경시에만 입력하세요"
                  />
                </div>

                <div class="form-field checkbox-field">
                  <Checkbox id="enabled-edit" v-model="formData.enabled" :binary="true" />
                  <label for="enabled-edit">활성화</label>
                </div>
              </div>
            </TabPanel>

            <!-- 역할 탭 -->
            <TabPanel value="1">
              <div class="tab-content">
                <ProgressSpinner v-if="rolesLoading" class="loading-spinner-small" />
                <div v-else class="role-mapping-container">
                  <div class="role-list">
                    <h4>할당 가능한 역할</h4>
                    <Listbox
                      v-model="selectedAvailableRoles"
                      :options="availableRoles"
                      optionLabel="name"
                      :multiple="true"
                      :metaKeySelection="false"
                      class="role-listbox"
                      emptyMessage="할당 가능한 역할이 없습니다."
                    />
                  </div>
                  <div class="role-actions">
                    <Button
                      icon="pi pi-angle-right"
                      @click="addRolesToUser"
                      :disabled="selectedAvailableRoles.length === 0"
                      v-tooltip.top="'역할 추가'"
                    />
                    <Button
                      icon="pi pi-angle-left"
                      @click="removeRolesFromUser"
                      :disabled="selectedAssignedRoles.length === 0"
                      v-tooltip.top="'역할 제거'"
                    />
                  </div>
                  <div class="role-list">
                    <h4>할당된 역할</h4>
                    <Listbox
                      v-model="selectedAssignedRoles"
                      :options="assignedRoles"
                      optionLabel="name"
                      :multiple="true"
                      :metaKeySelection="false"
                      class="role-listbox"
                      emptyMessage="할당된 역할이 없습니다."
                    />
                  </div>
                </div>
              </div>
            </TabPanel>

            <!-- 그룹 탭 -->
            <TabPanel value="2">
              <div class="tab-content">
                <ProgressSpinner v-if="groupsLoading" class="loading-spinner-small" />
                <div v-else class="role-mapping-container">
                  <div class="role-list">
                    <h4>가입 가능한 그룹</h4>
                    <Listbox
                      v-model="selectedAvailableGroups"
                      :options="availableGroups"
                      optionLabel="name"
                      :multiple="true"
                      :metaKeySelection="false"
                      class="role-listbox"
                      emptyMessage="가입 가능한 그룹이 없습니다."
                    />
                  </div>
                  <div class="role-actions">
                    <Button
                      icon="pi pi-angle-right"
                      @click="addToGroup"
                      :disabled="selectedAvailableGroups.length === 0"
                      v-tooltip.top="'그룹에 추가'"
                    />
                    <Button
                      icon="pi pi-angle-left"
                      @click="removeFromGroup"
                      :disabled="selectedUserGroups.length === 0"
                      v-tooltip.top="'그룹에서 제거'"
                    />
                  </div>
                  <div class="role-list">
                    <h4>소속 그룹</h4>
                    <Listbox
                      v-model="selectedUserGroups"
                      :options="userGroups"
                      optionLabel="name"
                      :multiple="true"
                      :metaKeySelection="false"
                      class="role-listbox"
                      emptyMessage="소속된 그룹이 없습니다."
                    />
                  </div>
                </div>
              </div>
            </TabPanel>
          </TabPanels>
        </Tabs>
      </template>

      <template #footer>
        <Button label="취소" severity="secondary" text @click="dialogVisible = false" />
        <Button
          v-if="dialogMode === 'create'"
          label="생성"
          icon="pi pi-check"
          @click="saveUser"
          :loading="saving"
          :disabled="!formData.username || !formData.password"
        />
        <Button
          v-else-if="activeTab === '0'"
          label="저장"
          icon="pi pi-check"
          @click="saveUser"
          :loading="saving"
          :disabled="!formData.username"
        />
        <Button
          v-else
          label="닫기"
          icon="pi pi-times"
          @click="dialogVisible = false"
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

/* 탭 관련 스타일 */
.tab-content {
  padding: 1rem 0;
  min-height: 300px;
}

.loading-spinner-small {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 200px;
}

/* 역할/그룹 매핑 컨테이너 */
.role-mapping-container {
  display: flex;
  gap: 1rem;
  align-items: stretch;
}

.role-list {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.role-list h4 {
  margin: 0 0 0.5rem;
  font-size: 0.9rem;
  font-weight: 600;
  color: var(--text-color);
}

.role-listbox {
  flex: 1;
  min-height: 250px;
  max-height: 250px;
  overflow-y: auto;
}

.role-actions {
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 0.5rem;
  padding: 0 0.5rem;
}

:deep(.p-tabs) {
  margin: -1rem;
}

:deep(.p-tablist) {
  border-bottom: 1px solid var(--surface-border);
}

:deep(.p-tab) {
  padding: 0.75rem 1rem;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

:deep(.p-tabpanels) {
  padding: 0 1rem;
}
</style>
