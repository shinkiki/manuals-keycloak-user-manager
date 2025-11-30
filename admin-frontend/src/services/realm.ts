import apiClient from './api';
import type { RealmInfo } from '@/stores/realm';

export async function fetchRealms(): Promise<RealmInfo[]> {
  const response = await apiClient.get<RealmInfo[]>('/auth/realms');
  return response.data;
}
