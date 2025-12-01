import apiClient from './api';
import type { RealmInfo } from '@/stores/realm';

export async function fetchRealms(): Promise<RealmInfo[]> {
  const response = await apiClient.get<RealmInfo[]>('/auth/realms');
  return response.data;
}

// ==================== Users ====================
export interface User {
  id: string;
  username: string;
  email: string;
  firstName: string;
  lastName: string;
  enabled: boolean;
  createdTimestamp?: number;
}

export interface UserRequest {
  username: string;
  email: string;
  firstName: string;
  lastName: string;
  password?: string;
  enabled: boolean;
}

export async function fetchUsers(realmName: string): Promise<User[]> {
  const response = await apiClient.get<User[]>(`/auth/realms/${realmName}/users`);
  return response.data;
}

export async function createUser(realmName: string, data: UserRequest): Promise<User> {
  const response = await apiClient.post<User>(`/auth/realms/${realmName}/users`, data);
  return response.data;
}

export async function updateUser(realmName: string, userId: string, data: UserRequest): Promise<User> {
  const response = await apiClient.put<User>(`/auth/realms/${realmName}/users/${userId}`, data);
  return response.data;
}

export async function deleteUser(realmName: string, userId: string): Promise<void> {
  await apiClient.delete(`/auth/realms/${realmName}/users/${userId}`);
}

// ==================== Roles ====================
export interface Role {
  name: string;
  description: string;
  composite: number;
}

export interface RoleRequest {
  name: string;
  description: string;
}

export async function fetchRoles(realmName: string): Promise<Role[]> {
  const response = await apiClient.get<Role[]>(`/auth/realms/${realmName}/roles`);
  return response.data;
}

export async function createRole(realmName: string, data: RoleRequest): Promise<Role> {
  const response = await apiClient.post<Role>(`/auth/realms/${realmName}/roles`, data);
  return response.data;
}

export async function updateRole(realmName: string, roleName: string, data: RoleRequest): Promise<Role> {
  const response = await apiClient.put<Role>(`/auth/realms/${realmName}/roles/${roleName}`, data);
  return response.data;
}

export async function deleteRole(realmName: string, roleName: string): Promise<void> {
  await apiClient.delete(`/auth/realms/${realmName}/roles/${roleName}`);
}

// ==================== Groups ====================
export interface Group {
  id: string;
  name: string;
  path: string;
  subGroups: Group[];
}

export interface GroupRequest {
  name: string;
}

export async function fetchGroups(realmName: string): Promise<Group[]> {
  const response = await apiClient.get<Group[]>(`/auth/realms/${realmName}/groups`);
  return response.data;
}

export async function createGroup(realmName: string, data: GroupRequest): Promise<Group> {
  const response = await apiClient.post<Group>(`/auth/realms/${realmName}/groups`, data);
  return response.data;
}

export async function updateGroup(realmName: string, groupId: string, data: GroupRequest): Promise<Group> {
  const response = await apiClient.put<Group>(`/auth/realms/${realmName}/groups/${groupId}`, data);
  return response.data;
}

export async function deleteGroup(realmName: string, groupId: string): Promise<void> {
  await apiClient.delete(`/auth/realms/${realmName}/groups/${groupId}`);
}

export async function fetchGroupMembers(realmName: string, groupId: string): Promise<User[]> {
  const response = await apiClient.get<User[]>(`/auth/realms/${realmName}/groups/${groupId}/members`);
  return response.data;
}

// ==================== Clients ====================
export interface Client {
  id: string;
  clientId: string;
  name: string;
  description: string;
  protocol: string;
  enabled: boolean;
  publicClient: boolean;
  redirectUris: string[];
  webOrigins: string[];
}

export interface ClientRequest {
  clientId: string;
  name: string;
  description: string;
  enabled: boolean;
  publicClient: boolean;
  redirectUris: string[];
  webOrigins: string[];
}

export async function fetchClients(realmName: string): Promise<Client[]> {
  const response = await apiClient.get<Client[]>(`/auth/realms/${realmName}/clients`);
  return response.data;
}

export async function createClient(realmName: string, data: ClientRequest): Promise<Client> {
  const response = await apiClient.post<Client>(`/auth/realms/${realmName}/clients`, data);
  return response.data;
}

export async function updateClient(realmName: string, id: string, data: ClientRequest): Promise<Client> {
  const response = await apiClient.put<Client>(`/auth/realms/${realmName}/clients/${id}`, data);
  return response.data;
}

export async function deleteClient(realmName: string, id: string): Promise<void> {
  await apiClient.delete(`/auth/realms/${realmName}/clients/${id}`);
}

// ==================== User Role Mappings ====================
export async function fetchUserRealmRoles(realmName: string, userId: string): Promise<Role[]> {
  const response = await apiClient.get<Role[]>(`/auth/realms/${realmName}/users/${userId}/role-mappings/realm`);
  return response.data;
}

export async function fetchAvailableRealmRolesForUser(realmName: string, userId: string): Promise<Role[]> {
  const response = await apiClient.get<Role[]>(`/auth/realms/${realmName}/users/${userId}/role-mappings/realm/available`);
  return response.data;
}

export async function addRealmRolesToUser(realmName: string, userId: string, roleNames: string[]): Promise<void> {
  await apiClient.post(`/auth/realms/${realmName}/users/${userId}/role-mappings/realm`, roleNames);
}

export async function removeRealmRolesFromUser(realmName: string, userId: string, roleNames: string[]): Promise<void> {
  await apiClient.delete(`/auth/realms/${realmName}/users/${userId}/role-mappings/realm`, { data: roleNames });
}

// ==================== User Group Membership ====================
export async function fetchUserGroups(realmName: string, userId: string): Promise<Group[]> {
  const response = await apiClient.get<Group[]>(`/auth/realms/${realmName}/users/${userId}/groups`);
  return response.data;
}

export async function addUserToGroup(realmName: string, userId: string, groupId: string): Promise<void> {
  await apiClient.put(`/auth/realms/${realmName}/users/${userId}/groups/${groupId}`);
}

export async function removeUserFromGroup(realmName: string, userId: string, groupId: string): Promise<void> {
  await apiClient.delete(`/auth/realms/${realmName}/users/${userId}/groups/${groupId}`);
}

// ==================== Group Role Mappings ====================
export async function fetchGroupRealmRoles(realmName: string, groupId: string): Promise<Role[]> {
  const response = await apiClient.get<Role[]>(`/auth/realms/${realmName}/groups/${groupId}/role-mappings/realm`);
  return response.data;
}

export async function fetchAvailableRealmRolesForGroup(realmName: string, groupId: string): Promise<Role[]> {
  const response = await apiClient.get<Role[]>(`/auth/realms/${realmName}/groups/${groupId}/role-mappings/realm/available`);
  return response.data;
}

export async function addRealmRolesToGroup(realmName: string, groupId: string, roleNames: string[]): Promise<void> {
  await apiClient.post(`/auth/realms/${realmName}/groups/${groupId}/role-mappings/realm`, roleNames);
}

export async function removeRealmRolesFromGroup(realmName: string, groupId: string, roleNames: string[]): Promise<void> {
  await apiClient.delete(`/auth/realms/${realmName}/groups/${groupId}/role-mappings/realm`, { data: roleNames });
}
