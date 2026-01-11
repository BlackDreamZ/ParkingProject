import { http } from './http'
import type { PageResponse } from './types'

export type CarDto = {
  id: number
  plate: string
  model: string | null
  ownerId: number
  ownerFullName: string
  createdAt: string
}

export type UpsertCarRequest = {
  plate: string
  model?: string | null
  ownerId: number
}

export async function fetchCars(params: {
  plate?: string
  owner?: string
  page: number
  size: number
  sort?: string
}): Promise<PageResponse<CarDto>> {
  const { data } = await http.get<PageResponse<CarDto>>('/api/cars', { params })
  return data
}

export async function createCar(body: UpsertCarRequest): Promise<CarDto> {
  const { data } = await http.post<CarDto>('/api/cars', body)
  return data
}

export async function updateCar(id: number, body: UpsertCarRequest): Promise<CarDto> {
  const { data } = await http.put<CarDto>(`/api/cars/${id}`, body)
  return data
}

export async function deleteCar(id: number): Promise<void> {
  await http.delete(`/api/cars/${id}`)
}
