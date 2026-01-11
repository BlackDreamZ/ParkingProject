import { http } from './http'
import type { PageResponse } from './types'

export type ParkingSpotDto = {
  id: number
  code: string
  address: string
  isActive: boolean
  note: string | null
  createdAt: string
}

export type UpsertParkingSpotRequest = {
  code: string
  address: string
  isActive: boolean
  note?: string | null
}

export async function fetchSpots(params: {
  query?: string
  active?: boolean
  page: number
  size: number
  sort?: string
}): Promise<PageResponse<ParkingSpotDto>> {
  const { data } = await http.get<PageResponse<ParkingSpotDto>>('/api/spots', { params })
  return data
}

export async function createSpot(body: UpsertParkingSpotRequest): Promise<ParkingSpotDto> {
  const { data } = await http.post<ParkingSpotDto>('/api/spots', body)
  return data
}

export async function updateSpot(id: number, body: UpsertParkingSpotRequest): Promise<ParkingSpotDto> {
  const { data } = await http.put<ParkingSpotDto>(`/api/spots/${id}`, body)
  return data
}

export async function deleteSpot(id: number): Promise<void> {
  await http.delete(`/api/spots/${id}`)
}
