<script setup lang="ts">
import { ref, onMounted, computed } from 'vue';
import { useConfirm } from 'primevue/useconfirm';
import { useToast } from 'primevue/usetoast';

import Card from 'primevue/card';
import DataTable from 'primevue/datatable';
import Column from 'primevue/column';
import Button from 'primevue/button';
import InputText from 'primevue/inputtext';
import Tag from 'primevue/tag';
import ProgressSpinner from 'primevue/progressspinner';
import Dialog from 'primevue/dialog';
import Select from 'primevue/select';
import Textarea from 'primevue/textarea';
import ConfirmDialog from 'primevue/confirmdialog';
import Toast from 'primevue/toast';

import type { ResourceDefinition, ResourceType } from '@/types/rbac';
import { fetchResources, createResource, updateResource, deleteResource } from '@/services/permissions';

const confirm = useConfirm();
const toast = useToast();

const loading = ref(true);
const resources = ref<ResourceDefinition[]>([]);
const searchQuery = ref('');

// Dialog state
const dialogVisible = ref(false);
const dialogMode = ref<'add' | 'edit'>('add');
const selectedResource = ref<ResourceDefinition | null>(null);
const saving = ref(false);

// Form data
const formData = ref({
  resourceKey: '',
  name: '',
  type: 'API' as ResourceType,
  description: '',
  metadata: '',
});

const resourceTypes = [
  { label: 'API', value: 'API' },
  { label: 'SCREEN', value: 'SCREEN' },
  { label: 'FEATURE', value: 'FEATURE' },
];

const filteredResources = computed(() => {
  if (!searchQuery.value) return resources.value;
  const query = searchQuery.value.toLowerCase();
  return resources.value.filter(
    r => r.resourceKey.toLowerCase().includes(query) ||
         r.name.toLowerCase().includes(query) ||
         (r.description && r.description.toLowerCase().includes(query))
  );
});

const dialogTitle = computed(() => dialogMode.value === 'add' ? '리소스 추가' : '리소스 수정');

const loadResources = async () => {
  loading.value = true;
  try {
    resources.value = await fetchResources();
  } catch (error) {
    console.error('Failed to fetch resources:', error);
    toast.add({ severity: 'error', summary: '오류', detail: '리소스 목록을 불러오는데 실패했습니다.', life: 3000 });
  } finally {
    loading.value = false;
  }
};

const openAddDialog = () => {
  dialogMode.value = 'add';
  selectedResource.value = null;
  formData.value = {
    resourceKey: '',
    name: '',
    type: 'API',
    description: '',
    metadata: '',
  };
  dialogVisible.value = true;
};

const openEditDialog = (resource: ResourceDefinition) => {
  dialogMode.value = 'edit';
  selectedResource.value = resource;
  formData.value = {
    resourceKey: resource.resourceKey,
    name: resource.name,
    type: resource.type,
    description: resource.description || '',
    metadata: resource.metadata || '',
  };
  dialogVisible.value = true;
};

const saveResource = async () => {
  if (!formData.value.resourceKey || !formData.value.name) {
    toast.add({ severity: 'warn', summary: '경고', detail: '리소스 키와 이름은 필수 입력 항목입니다.', life: 3000 });
    return;
  }

  saving.value = true;
  try {
    const payload = {
      resourceKey: formData.value.resourceKey,
      name: formData.value.name,
      type: formData.value.type,
      description: formData.value.description || null,
      metadata: formData.value.metadata || null,
    };

    if (dialogMode.value === 'add') {
      await createResource(payload);
      toast.add({ severity: 'success', summary: '성공', detail: '리소스가 추가되었습니다.', life: 3000 });
    } else if (selectedResource.value) {
      await updateResource(selectedResource.value.id, payload);
      toast.add({ severity: 'success', summary: '성공', detail: '리소스가 수정되었습니다.', life: 3000 });
    }

    dialogVisible.value = false;
    await loadResources();
  } catch (error: any) {
    console.error('Failed to save resource:', error);
    const message = error.response?.data?.message || '리소스 저장에 실패했습니다.';
    toast.add({ severity: 'error', summary: '오류', detail: message, life: 3000 });
  } finally {
    saving.value = false;
  }
};

const confirmDeleteResource = (resource: ResourceDefinition) => {
  confirm.require({
    message: `"${resource.name}" 리소스를 삭제하시겠습니까? 관련된 권한 매핑도 함께 삭제됩니다.`,
    header: '리소스 삭제',
    icon: 'pi pi-exclamation-triangle',
    rejectLabel: '취소',
    acceptLabel: '삭제',
    rejectClass: 'p-button-secondary p-button-outlined',
    acceptClass: 'p-button-danger',
    accept: async () => {
      try {
        await deleteResource(resource.id);
        toast.add({ severity: 'success', summary: '성공', detail: '리소스가 삭제되었습니다.', life: 3000 });
        await loadResources();
      } catch (error) {
        console.error('Failed to delete resource:', error);
        toast.add({ severity: 'error', summary: '오류', detail: '리소스 삭제에 실패했습니다.', life: 3000 });
      }
    },
  });
};

const getTypeSeverity = (type: ResourceType) => {
  switch (type) {
    case 'API': return 'info';
    case 'SCREEN': return 'success';
    case 'FEATURE': return 'warn';
    default: return 'secondary';
  }
};

const formatDate = (dateString: string) => {
  if (!dateString) return '-';
  return new Date(dateString).toLocaleString('ko-KR', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
  });
};

onMounted(() => {
  loadResources();
});
</script>

<template>
  <div class="resources-view">
    <Toast />
    <ConfirmDialog />
    
    <header class="page-header">
      <div class="header-content">
        <h1><i class="pi pi-box"></i> 리소스 정의</h1>
        <p class="subtitle">보호할 리소스를 정의합니다.</p>
      </div>
      <Button label="리소스 추가" icon="pi pi-plus" @click="openAddDialog" />
    </header>

    <Card>
      <template #content>
        <div class="table-toolbar">
          <span class="p-input-icon-left">
            <i class="pi pi-search" />
            <InputText v-model="searchQuery" placeholder="리소스 검색..." class="search-input" />
          </span>
        </div>

        <ProgressSpinner v-if="loading" class="loading-spinner" />

        <DataTable
          v-else
          :value="filteredResources"
          :paginator="true"
          :rows="10"
          :rowsPerPageOptions="[10, 20, 50]"
          dataKey="id"
          responsiveLayout="scroll"
          stripedRows
          :emptyMessage="'리소스가 없습니다.'"
        >
          <Column field="resourceKey" header="리소스 키" sortable>
            <template #body="{ data }">
              <div class="resource-cell">
                <i class="pi pi-box resource-icon"></i>
                <span class="resource-key">{{ data.resourceKey }}</span>
              </div>
            </template>
          </Column>
          <Column field="name" header="이름" sortable />
          <Column field="type" header="유형" sortable>
            <template #body="{ data }">
              <Tag :severity="getTypeSeverity(data.type)" :value="data.type" />
            </template>
          </Column>
          <Column field="description" header="설명">
            <template #body="{ data }">
              <span class="description-text">{{ data.description || '-' }}</span>
            </template>
          </Column>
          <Column field="createdAt" header="생성일" sortable>
            <template #body="{ data }">
              <span class="date-text">{{ formatDate(data.createdAt) }}</span>
            </template>
          </Column>
          <Column header="작업" style="width: 120px">
            <template #body="{ data }">
              <div class="action-buttons">
                <Button icon="pi pi-pencil" text rounded severity="info" v-tooltip="'수정'" @click="openEditDialog(data)" />
                <Button icon="pi pi-trash" text rounded severity="danger" v-tooltip="'삭제'" @click="confirmDeleteResource(data)" />
              </div>
            </template>
          </Column>
        </DataTable>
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
          <label for="resourceKey">리소스 키 *</label>
          <InputText
            id="resourceKey"
            v-model="formData.resourceKey"
            placeholder="예: user-management"
            class="w-full"
            :disabled="dialogMode === 'edit'"
          />
          <small v-if="dialogMode === 'edit'" class="field-hint">리소스 키는 수정할 수 없습니다.</small>
        </div>

        <div class="form-field">
          <label for="name">이름 *</label>
          <InputText
            id="name"
            v-model="formData.name"
            placeholder="예: 사용자 관리"
            class="w-full"
          />
        </div>

        <div class="form-field">
          <label for="type">유형 *</label>
          <Select
            id="type"
            v-model="formData.type"
            :options="resourceTypes"
            optionLabel="label"
            optionValue="value"
            placeholder="유형 선택"
            class="w-full"
          />
        </div>

        <div class="form-field">
          <label for="description">설명</label>
          <Textarea
            id="description"
            v-model="formData.description"
            placeholder="리소스에 대한 설명"
            rows="3"
            class="w-full"
          />
        </div>

        <div class="form-field">
          <label for="metadata">메타데이터 (JSON)</label>
          <Textarea
            id="metadata"
            v-model="formData.metadata"
            placeholder='예: {"endpoint": "/api/users"}'
            rows="3"
            class="w-full"
          />
        </div>
      </div>

      <template #footer>
        <Button label="취소" severity="secondary" outlined @click="dialogVisible = false" :disabled="saving" />
        <Button :label="dialogMode === 'add' ? '추가' : '저장'" icon="pi pi-check" @click="saveResource" :loading="saving" />
      </template>
    </Dialog>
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

.p-input-icon-left {
  position: relative;
}

.p-input-icon-left > i {
  position: absolute;
  left: 0.75rem;
  top: 50%;
  transform: translateY(-50%);
  color: var(--text-color-secondary);
}

.p-input-icon-left > .search-input {
  padding-left: 2.5rem;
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

.resource-key {
  font-weight: 600;
  font-family: monospace;
  color: var(--text-color);
}

.description-text {
  color: var(--text-color-secondary);
  font-size: 0.875rem;
}

.date-text {
  color: var(--text-color-secondary);
  font-size: 0.875rem;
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

.w-full {
  width: 100%;
}
</style>
