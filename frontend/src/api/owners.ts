import { http } from './http'
import type { PageResponse } from './types'

export type OwnerDto = {
  id: number
  fullName: string
  phone: string | null
  createdAt: string
}

export type UpsertOwnerRequest = {
  fullName: string
  phone?: string | null
}

export async function fetchOwners(params: {
  query?: string
  page: number
  size: number
  sort?: string
}): Promise<PageResponse<OwnerDto>> {
  const { data } = await http.get<PageResponse<OwnerDto>>('/api/owners', { params })
  return data
}

export async function createOwner(body: UpsertOwnerRequest): Promise<OwnerDto> {
  const { data } = await http.post<OwnerDto>('/api/owners', body)
  return data
}

export async function updateOwner(id: number, body: UpsertOwnerRequest): Promise<OwnerDto> {
  const { data } = await http.put<OwnerDto>(`/api/owners/${id}`, body)
  return data
}

export async function deleteOwner(id: number): Promise<void> {
  await http.delete(`/api/owners/${id}`)
}
