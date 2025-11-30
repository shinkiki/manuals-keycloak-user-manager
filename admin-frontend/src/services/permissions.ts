import apiClient from './api';
import type {
  ResourceDefinition,
  RolePermission,
  RolePermissionUpdateRequest,
  RoleSummary,
} from '@/types/rbac';

export const fetchRoles = async (): Promise<RoleSummary[]> => {
  const { data } = await apiClient.get<RoleSummary[]>('/auth/roles');
  return data;
};

export const fetchResources = async (): Promise<ResourceDefinition[]> => {
  const { data } = await apiClient.get<ResourceDefinition[]>('/auth/resources');
  return data;
};

export const createResource = async (payload: Partial<ResourceDefinition>) => {
  const { data } = await apiClient.post<ResourceDefinition>('/auth/resources', payload);
  return data;
};

export const updateResource = async (id: string, payload: Partial<ResourceDefinition>) => {
  const { data } = await apiClient.put<ResourceDefinition>(`/auth/resources/${id}`, payload);
  return data;
};

export const deleteResource = async (id: string) => {
  await apiClient.delete(`/auth/resources/${id}`);
};

export const fetchAllRolePermissions = async (): Promise<RolePermission[]> => {
  const { data } = await apiClient.get<RolePermission[]>('/auth/role-permissions');
  return data;
};

export const fetchRolePermissions = async (roleName: string): Promise<RolePermission[]> => {
  const { data } = await apiClient.get<RolePermission[]>(`/auth/role-permissions/${roleName}`);
  return data;
};

export const updateRolePermissions = async (
  roleName: string,
  payload: RolePermissionUpdateRequest,
): Promise<RolePermission[]> => {
  const { data } = await apiClient.put<RolePermission[]>(`/auth/role-permissions/${roleName}`, payload);
  return data;
};

export const deleteRolePermissions = async (roleName: string): Promise<void> => {
  await apiClient.delete(`/auth/role-permissions/${roleName}`);
};
