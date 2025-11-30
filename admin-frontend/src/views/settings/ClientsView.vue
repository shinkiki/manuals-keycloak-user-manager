<script setup lang="ts">
import { ref, onMounted, computed, watch } from 'vue';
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
import Checkbox from 'primevue/checkbox';
import Chips from 'primevue/chips';
import ConfirmDialog from 'primevue/confirmdialog';
import Toast from 'primevue/toast';
import Textarea from 'primevue/textarea';

import { useRealmStore } from '@/stores/realm';
import type { Client, ClientRequest } from '@/services/realm';
import { fetchClients, createClient, updateClient, deleteClient } from '@/services/realm';

const realmStore = useRealmStore();
const confirm = useConfirm();
const toast = useToast();

const loading = ref(true);
const clients = ref<Client[]>([]);
const searchQuery = ref('');

// Dialog state
const dialogVisible = ref(false);
const dialogMode = ref<'add' | 'edit'>('add');
const selectedClient = ref<Client | null>(null);
const saving = ref(false);

// Form data
const formData = ref<ClientRequest>({
  clientId: '',
  name: '',
  description: '',
  enabled: true,
  publicClient: false,
  redirectUris: [],
  webOrigins: [],
});

const filteredClients = computed(() => {
  if (!searchQuery.value) return clients.value;
  const query = searchQuery.value.toLowerCase();
  return clients.value.filter(
    c => c.clientId.toLowerCase().includes(query) ||
         c.name?.toLowerCase().includes(query) ||
         c.description?.toLowerCase().includes(query)
  );
});

const dialogTitle = computed(() => dialogMode.value === 'add' ? '클라이언트 추가' : '클라이언트 수정');

const loadClients = async () => {
  if (!realmStore.selectedRealm) return;
  
  loading.value = true;
  try {
    clients.value = await fetchClients(realmStore.selectedRealm);
  } catch (error) {
    console.error('Failed to fetch clients:', error);
    toast.add({ severity: 'error', summary: '오류', detail: '클라이언트 목록을 불러오는데 실패했습니다.', life: 3000 });
  } finally {
    loading.value = false;
  }
};

const openAddDialog = () => {
  dialogMode.value = 'add';
  selectedClient.value = null;
  formData.value = {
    clientId: '',
    name: '',
    description: '',
    enabled: true,
    publicClient: false,
    redirectUris: [],
    webOrigins: [],
  };
  dialogVisible.value = true;
};

const openEditDialog = (client: Client) => {
  dialogMode.value = 'edit';
  selectedClient.value = client;
  formData.value = {
    clientId: client.clientId,
    name: client.name || '',
    description: client.description || '',
    enabled: client.enabled,
    publicClient: client.publicClient,
    redirectUris: client.redirectUris || [],
    webOrigins: client.webOrigins || [],
  };
  dialogVisible.value = true;
};

const saveClient = async () => {
  if (!realmStore.selectedRealm) return;

  if (!formData.value.clientId) {
    toast.add({ severity: 'warn', summary: '경고', detail: '클라이언트 ID는 필수 입력 항목입니다.', life: 3000 });
    return;
  }

  saving.value = true;
  try {
    if (dialogMode.value === 'add') {
      await createClient(realmStore.selectedRealm, formData.value);
      toast.add({ severity: 'success', summary: '성공', detail: '클라이언트가 추가되었습니다.', life: 3000 });
    } else if (selectedClient.value) {
      await updateClient(realmStore.selectedRealm, selectedClient.value.id, formData.value);
      toast.add({ severity: 'success', summary: '성공', detail: '클라이언트가 수정되었습니다.', life: 3000 });
    }

    dialogVisible.value = false;
    await loadClients();
  } catch (error: any) {
    console.error('Failed to save client:', error);
    const message = error.response?.data?.message || '클라이언트 저장에 실패했습니다.';
    toast.add({ severity: 'error', summary: '오류', detail: message, life: 3000 });
  } finally {
    saving.value = false;
  }
};

const confirmDeleteClient = (client: Client) => {
  confirm.require({
    message: `"${client.clientId}" 클라이언트를 삭제하시겠습니까?`,
    header: '클라이언트 삭제',
    icon: 'pi pi-exclamation-triangle',
    rejectLabel: '취소',
    acceptLabel: '삭제',
    rejectClass: 'p-button-secondary p-button-outlined',
    acceptClass: 'p-button-danger',
    accept: async () => {
      if (!realmStore.selectedRealm) return;
      
      try {
        await deleteClient(realmStore.selectedRealm, client.id);
        toast.add({ severity: 'success', summary: '성공', detail: '클라이언트가 삭제되었습니다.', life: 3000 });
        await loadClients();
      } catch (error) {
        console.error('Failed to delete client:', error);
        toast.add({ severity: 'error', summary: '오류', detail: '클라이언트 삭제에 실패했습니다.', life: 3000 });
      }
    },
  });
};

const getStatusSeverity = (enabled: boolean) => {
  return enabled ? 'success' : 'danger';
};

// Watch for realm changes
watch(() => realmStore.selectedRealm, () => {
  loadClients();
});

onMounted(() => {
  loadClients();
});
</script>

<template>
  <div class="clients-view">
    <Toast />
    <ConfirmDialog />

    <header class="page-header">
      <div class="header-content">
        <h1><i class="pi pi-desktop"></i> 클라이언트 관리</h1>
        <p class="subtitle">OAuth/OIDC 클라이언트를 관리합니다.</p>
      </div>
      <Button label="클라이언트 추가" icon="pi pi-plus" @click="openAddDialog" />
    </header>

    <Card>
      <template #content>
        <div class="table-toolbar">
          <span class="p-input-icon-left">
            <i class="pi pi-search" />
            <InputText v-model="searchQuery" placeholder="클라이언트 검색..." class="search-input" />
          </span>
        </div>

        <ProgressSpinner v-if="loading" class="loading-spinner" />

        <DataTable
          v-else
          :value="filteredClients"
          :paginator="true"
          :rows="10"
          :rowsPerPageOptions="[10, 20, 50]"
          dataKey="id"
          responsiveLayout="scroll"
          stripedRows
          :emptyMessage="'클라이언트가 없습니다.'"
        >
          <Column field="clientId" header="클라이언트 ID" sortable>
            <template #body="{ data }">
              <div class="client-cell">
                <i class="pi pi-desktop"></i>
                <span class="client-id">{{ data.clientId }}</span>
              </div>
            </template>
          </Column>
          <Column field="name" header="이름" sortable />
          <Column field="protocol" header="프로토콜">
            <template #body="{ data }">
              <Tag severity="info" :value="data.protocol || 'openid-connect'" />
            </template>
          </Column>
          <Column field="publicClient" header="유형" sortable>
            <template #body="{ data }">
              <Tag :severity="data.publicClient ? 'warn' : 'secondary'" :value="data.publicClient ? 'Public' : 'Confidential'" />
            </template>
          </Column>
          <Column field="enabled" header="상태" sortable>
            <template #body="{ data }">
              <Tag :severity="getStatusSeverity(data.enabled)" :value="data.enabled ? '활성' : '비활성'" />
            </template>
          </Column>
          <Column header="작업" style="width: 120px">
            <template #body="{ data }">
              <div class="action-buttons">
                <Button icon="pi pi-pencil" text rounded severity="info" v-tooltip="'수정'" @click="openEditDialog(data)" />
                <Button icon="pi pi-trash" text rounded severity="danger" v-tooltip="'삭제'" @click="confirmDeleteClient(data)" />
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
      :style="{ width: '600px' }"
      modal
      :closable="!saving"
      :closeOnEscape="!saving"
    >
      <div class="dialog-content">
        <div class="form-row">
          <div class="form-field">
            <label for="clientId">클라이언트 ID *</label>
            <InputText
              id="clientId"
              v-model="formData.clientId"
              placeholder="예: my-web-app"
              class="w-full"
              :disabled="dialogMode === 'edit'"
            />
            <small v-if="dialogMode === 'edit'" class="field-hint">클라이언트 ID는 수정할 수 없습니다.</small>
          </div>

          <div class="form-field">
            <label for="name">이름</label>
            <InputText
              id="name"
              v-model="formData.name"
              placeholder="예: My Web Application"
              class="w-full"
            />
          </div>
        </div>

        <div class="form-field">
          <label for="description">설명</label>
          <Textarea
            id="description"
            v-model="formData.description"
            placeholder="클라이언트에 대한 설명"
            rows="2"
            class="w-full"
          />
        </div>

        <div class="form-row checkbox-row">
          <div class="form-field checkbox-field">
            <Checkbox inputId="enabled" v-model="formData.enabled" :binary="true" />
            <label for="enabled">활성화</label>
          </div>

          <div class="form-field checkbox-field">
            <Checkbox inputId="publicClient" v-model="formData.publicClient" :binary="true" />
            <label for="publicClient">Public Client</label>
          </div>
        </div>

        <div class="form-field">
          <label for="redirectUris">Redirect URIs</label>
          <Chips
            id="redirectUris"
            v-model="formData.redirectUris"
            placeholder="Enter를 눌러 추가"
            class="w-full"
          />
          <small class="field-hint">유효한 리다이렉트 URI를 입력하세요. (예: http://localhost:3000/*)</small>
        </div>

        <div class="form-field">
          <label for="webOrigins">Web Origins</label>
          <Chips
            id="webOrigins"
            v-model="formData.webOrigins"
            placeholder="Enter를 눌러 추가"
            class="w-full"
          />
          <small class="field-hint">CORS 허용 출처를 입력하세요. (예: http://localhost:3000)</small>
        </div>
      </div>

      <template #footer>
        <Button label="취소" severity="secondary" outlined @click="dialogVisible = false" :disabled="saving" />
        <Button :label="dialogMode === 'add' ? '추가' : '저장'" icon="pi pi-check" @click="saveClient" :loading="saving" />
      </template>
    </Dialog>
  </div>
</template>

<style scoped>
.clients-view {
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
  color: var(--cyan-500);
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

.client-cell {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.client-cell i {
  color: var(--cyan-500);
}

.client-id {
  font-weight: 600;
  color: var(--text-color);
  font-family: monospace;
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

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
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

.checkbox-row {
  grid-template-columns: auto auto 1fr;
}

.checkbox-field {
  flex-direction: row;
  align-items: center;
  gap: 0.5rem;
}

.checkbox-field label {
  font-weight: 500;
}

.w-full {
  width: 100%;
}
</style>
