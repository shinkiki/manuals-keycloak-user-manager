<template>
  <section class="view-card">
    <header class="view-header">
      <div>
        <h1>권한 관리</h1>
        <p class="subtitle">역할, 리소스, 권한 매핑을 한 곳에서 구성하세요.</p>
      </div>
      <nav class="tab-nav">
        <button
          v-for="tab in tabs"
          :key="tab.id"
          :class="['tab-btn', { active: activeTab === tab.id }]"
          type="button"
          @click="setActiveTab(tab.id)"
        >
          {{ tab.label }}
        </button>
      </nav>
    </header>

    <div v-if="banner.message" :class="['banner', banner.type]">
      {{ banner.message }}
    </div>

    <section v-show="activeTab === 'roles'">
      <div class="section-header">
        <h2>Role 목록 (Keycloak)</h2>
        <button class="btn ghost" type="button" :disabled="loading.roles" @click="loadRoles">
          <span v-if="loading.roles">불러오는 중...</span>
          <span v-else>새로고침</span>
        </button>
      </div>
      <table class="data-table">
        <thead>
          <tr>
            <th>이름</th>
            <th>설명</th>
            <th>Composite</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="role in roles" :key="role.name">
            <td>{{ role.name }}</td>
            <td>{{ role.description || '-' }}</td>
            <td>
              <span class="pill" :class="role.composite ? 'success' : 'neutral'">
                {{ role.composite ? 'Yes' : 'No' }}
              </span>
            </td>
          </tr>
        </tbody>
      </table>
    </section>

    <section v-show="activeTab === 'resources'">
      <div class="section-header">
        <h2>리소스 관리</h2>
        <div class="actions">
          <button class="btn ghost" type="button" :disabled="loading.resources" @click="loadResources">
            {{ loading.resources ? '불러오는 중...' : '새로고침' }}
          </button>
        </div>
      </div>

      <div class="resource-grid">
        <form class="resource-form" @submit.prevent="saveResource">
          <label>
            Resource Key
            <input v-model.trim="resourceForm.resourceKey" type="text" required placeholder="api.reports.view" />
          </label>

          <label>
            이름
            <input v-model.trim="resourceForm.name" type="text" required placeholder="보고서 조회" />
          </label>

          <label>
            타입
            <select v-model="resourceForm.type">
              <option v-for="type in resourceTypes" :key="type" :value="type">{{ type }}</option>
            </select>
          </label>

          <label>
            설명
            <textarea v-model.trim="resourceForm.description" rows="3" placeholder="리소스 설명"></textarea>
          </label>

          <label>
            메타데이터 (JSON 또는 텍스트)
            <textarea v-model.trim="resourceForm.metadata" rows="3" placeholder='{"menu":"reports"}'></textarea>
          </label>

          <div class="form-actions">
            <button class="btn primary" type="submit" :disabled="loading.resources">
              {{ editingResourceId ? '수정 저장' : '리소스 추가' }}
            </button>
            <button class="btn ghost" type="button" @click="resetResourceForm">초기화</button>
          </div>
        </form>

        <div class="resource-table">
          <table class="data-table">
            <thead>
              <tr>
                <th>Key</th>
                <th>이름</th>
                <th>타입</th>
                <th>수정</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="res in resources" :key="res.id">
                <td>{{ res.resourceKey }}</td>
                <td>{{ res.name }}</td>
                <td><span class="pill neutral">{{ res.type }}</span></td>
                <td class="row-actions">
                  <button class="btn ghost" type="button" @click="startEdit(res)">편집</button>
                  <button class="btn danger ghost" type="button" @click="removeResource(res.id)">삭제</button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </section>

    <section v-show="activeTab === 'mapping'">
      <div class="section-header">
        <h2>Role ↔ Resource 매핑</h2>
        <div class="mapping-controls">
          <label>
            Role 선택
            <select v-model="selectedRole" @change="handleRoleChange">
              <option value="">Role 선택</option>
              <option v-for="role in roles" :key="role.name" :value="role.name">
                {{ role.name }}
              </option>
            </select>
          </label>
          <div class="actions">
            <button
              class="btn ghost"
              type="button"
              :disabled="!selectedRole || loading.mapping"
              @click="loadRolePermissions"
            >
              {{ loading.mapping ? '불러오는 중...' : '권한 새로고침' }}
            </button>
            <button
              class="btn primary"
              type="button"
              :disabled="!selectedRole || loading.mapping"
              @click="saveRolePermissions"
            >
              권한 저장
            </button>
          </div>
        </div>
      </div>

      <div v-if="!selectedRole" class="placeholder">
        Role을 선택하면 리소스별 권한을 설정할 수 있습니다.
      </div>

      <div v-else class="mapping-table">
        <table class="data-table">
          <thead>
            <tr>
              <th>리소스 Key</th>
              <th>이름</th>
              <th>타입</th>
              <th v-for="action in actions" :key="action">{{ action }}</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="res in resources" :key="res.id">
              <td>{{ res.resourceKey }}</td>
              <td>{{ res.name }}</td>
              <td><span class="pill neutral">{{ res.type }}</span></td>
              <td v-for="action in actions" :key="action">
                <label class="checkbox">
                  <input
                    type="checkbox"
                    :checked="isActionSelected(res.resourceKey, action)"
                    :disabled="loading.mapping"
                    @change="toggleAction(res.resourceKey, action)"
                  />
                  <span class="sr-only">{{ action }}</span>
                </label>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>
  </section>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref, watch } from 'vue';
import type { Action, ResourceDefinition, ResourceType, RolePermission, RoleSummary } from '@/types/rbac';
import {
  createResource,
  deleteResource,
  fetchResources,
  fetchRolePermissions,
  fetchRoles,
  updateResource,
  updateRolePermissions,
} from '@/services/permissions';

const tabs = [
  { id: 'roles', label: 'Role 목록' },
  { id: 'resources', label: '리소스 관리' },
  { id: 'mapping', label: 'Role-Resource 매핑' },
] as const;

const resourceTypes: ResourceType[] = ['API', 'SCREEN', 'FEATURE'];
const actions: Action[] = ['READ', 'WRITE', 'MANAGE'];

const activeTab = ref<(typeof tabs)[number]['id']>('roles');
const roles = ref<RoleSummary[]>([]);
const resources = ref<ResourceDefinition[]>([]);
const loading = reactive({ roles: false, resources: false, mapping: false });
const banner = reactive({ message: '', type: 'info' as 'info' | 'success' | 'error' });

const resourceForm = reactive({
  resourceKey: '',
  name: '',
  type: resourceTypes[0],
  description: '',
  metadata: '',
});
const editingResourceId = ref<string | null>(null);

const selectedRole = ref('');
const roleAssignments = reactive<Record<string, Action[]>>({});

const setActiveTab = (tabId: (typeof tabs)[number]['id']) => {
  activeTab.value = tabId;
};

const showBanner = (message: string, type: 'info' | 'success' | 'error' = 'info') => {
  banner.message = message;
  banner.type = type;
  if (message) {
    setTimeout(() => {
      banner.message = '';
    }, 5000);
  }
};

const loadRoles = async () => {
  loading.roles = true;
  try {
    roles.value = await fetchRoles();
  } catch (error) {
    console.error(error);
    showBanner('Role 목록을 불러오지 못했습니다.', 'error');
  } finally {
    loading.roles = false;
  }
};

const loadResources = async () => {
  loading.resources = true;
  try {
    resources.value = await fetchResources();
  } catch (error) {
    console.error(error);
    showBanner('리소스를 불러오지 못했습니다.', 'error');
  } finally {
    loading.resources = false;
  }
};

const saveResource = async () => {
  loading.resources = true;
  try {
    const payload = { ...resourceForm };
    if (editingResourceId.value) {
      await updateResource(editingResourceId.value, payload);
      showBanner('리소스를 수정했습니다.', 'success');
    } else {
      await createResource(payload);
      showBanner('리소스를 추가했습니다.', 'success');
    }
    await loadResources();
    resetResourceForm();
  } catch (error) {
    console.error(error);
    showBanner('리소스를 저장하지 못했습니다.', 'error');
  } finally {
    loading.resources = false;
  }
};

const resetResourceForm = () => {
  resourceForm.resourceKey = '';
  resourceForm.name = '';
  resourceForm.type = resourceTypes[0];
  resourceForm.description = '';
  resourceForm.metadata = '';
  editingResourceId.value = null;
};

const startEdit = (resource: ResourceDefinition) => {
  editingResourceId.value = resource.id;
  resourceForm.resourceKey = resource.resourceKey;
  resourceForm.name = resource.name;
  resourceForm.type = resource.type;
  resourceForm.description = resource.description || '';
  resourceForm.metadata = resource.metadata || '';
  setActiveTab('resources');
};

const removeResource = async (id: string) => {
  const confirmed = globalThis.confirm('리소스를 삭제하면 해당 권한 매핑도 제거됩니다. 계속하시겠습니까?');
  if (!confirmed) {
    return;
  }
  loading.resources = true;
  try {
    await deleteResource(id);
    showBanner('리소스를 삭제했습니다.', 'success');
    await loadResources();
    if (editingResourceId.value === id) {
      resetResourceForm();
    }
  } catch (error) {
    console.error(error);
    showBanner('리소스를 삭제하지 못했습니다.', 'error');
  } finally {
    loading.resources = false;
  }
};

const hydrateAssignments = (permissions: RolePermission[]) => {
  for (const key of Object.keys(roleAssignments)) {
    delete roleAssignments[key];
  }
  for (const perm of permissions) {
    roleAssignments[perm.resource.resourceKey] = [...perm.actions];
  }
};

const loadRolePermissions = async () => {
  if (!selectedRole.value) {
    return;
  }
  loading.mapping = true;
  try {
    const permissions = await fetchRolePermissions(selectedRole.value);
    hydrateAssignments(permissions);
  } catch (error) {
    console.error(error);
    showBanner('Role 권한을 불러오지 못했습니다.', 'error');
  } finally {
    loading.mapping = false;
  }
};

const handleRoleChange = () => {
  hydrateAssignments([]);
  if (selectedRole.value) {
    loadRolePermissions();
  }
};

const isActionSelected = (resourceKey: string, action: Action) => {
  return roleAssignments[resourceKey]?.includes(action) ?? false;
};

const toggleAction = (resourceKey: string, action: Action) => {
  const current = roleAssignments[resourceKey] ?? [];
  if (current.includes(action)) {
    roleAssignments[resourceKey] = current.filter((item) => item !== action);
  } else {
    roleAssignments[resourceKey] = [...current, action];
  }
};

const saveRolePermissions = async () => {
  if (!selectedRole.value) {
    return;
  }
  loading.mapping = true;
  try {
    const assignments = Object.entries(roleAssignments)
      .filter(([, actionsList]) => actionsList.length > 0)
      .map(([resourceKey, actionsList]) => ({ resourceKey, actions: actionsList }));

    await updateRolePermissions(selectedRole.value, {
      roleName: selectedRole.value,
      assignments,
    });
    showBanner('Role 권한을 저장했습니다.', 'success');
  } catch (error) {
    console.error(error);
    showBanner('Role 권한을 저장하지 못했습니다.', 'error');
  } finally {
    loading.mapping = false;
  }
};

onMounted(() => {
  loadRoles();
  loadResources();
});

watch(
  () => resources.value,
  () => {
    if (selectedRole.value) {
      loadRolePermissions();
    }
  },
);
</script>

<style scoped>
.view-card {
  background: var(--surface);
  padding: 2.5rem;
  border-radius: 1.25rem;
  box-shadow: 0 10px 40px rgba(15, 23, 42, 0.12);
  display: flex;
  flex-direction: column;
  gap: 2rem;
}

.view-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  flex-wrap: wrap;
  gap: 1rem;
}

.subtitle {
  color: #6b7280;
  margin-top: 0.25rem;
}

.tab-nav {
  display: flex;
  gap: 0.5rem;
}

.tab-btn {
  border: none;
  background: transparent;
  padding: 0.75rem 1.5rem;
  border-radius: 999px;
  font-weight: 600;
  cursor: pointer;
  color: #6b7280;
  transition: all 0.2s ease;
}

.tab-btn.active {
  background: #111827;
  color: #fff;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 1rem;
}

.actions {
  display: flex;
  gap: 0.75rem;
}

.data-table {
  width: 100%;
  border-collapse: collapse;
  border-spacing: 0;
}

.data-table th,
.data-table td {
  padding: 0.85rem 1rem;
  border-bottom: 1px solid #e5e7eb;
  text-align: left;
}

.data-table th {
  font-size: 0.85rem;
  text-transform: uppercase;
  letter-spacing: 0.05em;
  color: #6b7280;
}

.pill {
  display: inline-flex;
  align-items: center;
  padding: 0.15rem 0.75rem;
  border-radius: 999px;
  font-size: 0.75rem;
  font-weight: 600;
}

.pill.neutral {
  background: #f3f4f6;
  color: #4b5563;
}

.pill.success {
  background: #d1fae5;
  color: #065f46;
}

.resource-grid {
  display: grid;
  grid-template-columns: minmax(280px, 360px) 1fr;
  gap: 2rem;
}

.resource-form {
  display: flex;
  flex-direction: column;
  gap: 1rem;
  padding: 1.5rem;
  border: 1px solid #e5e7eb;
  border-radius: 1rem;
  background: #f9fafb;
}

.resource-form label {
  display: flex;
  flex-direction: column;
  gap: 0.35rem;
  font-size: 0.9rem;
  font-weight: 500;
}

.resource-form input,
.resource-form select,
.resource-form textarea {
  border: 1px solid #d1d5db;
  border-radius: 0.75rem;
  padding: 0.75rem 1rem;
  font-size: 0.95rem;
}

.form-actions {
  display: flex;
  gap: 0.75rem;
}

.row-actions {
  display: flex;
  gap: 0.5rem;
}

.btn {
  border: none;
  border-radius: 999px;
  padding: 0.65rem 1.5rem;
  font-weight: 600;
  cursor: pointer;
  transition: transform 0.1s ease;
}

.btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn.primary {
  background: #111827;
  color: #fff;
}

.btn.ghost {
  background: transparent;
  border: 1px solid #d1d5db;
  color: #111827;
}

.btn.danger {
  color: #b91c1c;
  border-color: #fecaca;
}

.btn:hover:not(:disabled) {
  transform: translateY(-1px);
}

.mapping-controls {
  display: flex;
  align-items: flex-end;
  gap: 1.5rem;
  flex-wrap: wrap;
}

.mapping-controls label {
  display: flex;
  flex-direction: column;
  gap: 0.35rem;
  font-weight: 500;
}

.mapping-table {
  overflow-x: auto;
}

.checkbox {
  display: inline-flex;
  align-items: center;
  justify-content: center;
}

.placeholder {
  padding: 1rem;
  border: 1px dashed #d1d5db;
  border-radius: 1rem;
  color: #6b7280;
  text-align: center;
}

.banner {
  padding: 0.85rem 1.25rem;
  border-radius: 0.85rem;
  font-weight: 500;
}

.banner.info {
  background: #eef2ff;
  color: #3730a3;
}

.banner.success {
  background: #ecfdf5;
  color: #065f46;
}

.banner.error {
  background: #fef2f2;
  color: #b91c1c;
}

@media (max-width: 1024px) {
  .resource-grid {
    grid-template-columns: 1fr;
  }
}
</style>
