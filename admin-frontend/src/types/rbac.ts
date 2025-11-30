export type Action = 'READ' | 'WRITE' | 'MANAGE';

export interface RoleSummary {
  name: string;
  description?: string | null;
  composite?: number | null;
}

export type ResourceType = 'API' | 'SCREEN' | 'FEATURE';

export interface ResourceDefinition {
  id: string;
  resourceKey: string;
  name: string;
  type: ResourceType;
  description?: string | null;
  metadata?: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface RolePermission {
  roleName: string;
  resource: ResourceDefinition;
  actions: Action[];
}

export interface RolePermissionAssignment {
  resourceKey: string;
  actions: Action[];
}

export interface RolePermissionUpdateRequest {
  roleName: string;
  assignments: RolePermissionAssignment[];
}
