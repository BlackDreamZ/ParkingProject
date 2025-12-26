import { http } from './http'
import type { PageResponse } from './types'

export type BookingDto = {
  id: number
  spotId: number
  spotCode: string
  spotAddress: string
  carId: number
  plate: string
  ownerId: number
  ownerFullName: string
  startTs: string
  endTs: string | null
  active: boolean
  paid: boolean
}

export type CreateBookingRequest = {
  spotId: number
  carId: number
}

export async function fetchBookings(params: {
  plate?: string
  owner?: string
  active?: boolean
  paid?: boolean
  page: number
  size: number
  sort?: string
}): Promise<PageResponse<BookingDto>> {
  const { data } = await http.get<PageResponse<BookingDto>>('/api/bookings', { params })
  return data
}

export async function createBooking(body: CreateBookingRequest): Promise<BookingDto> {
  const { data } = await http.post<BookingDto>('/api/bookings', body)
  return data
}

export async function releaseBooking(id: number): Promise<BookingDto> {
  const { data } = await http.post<BookingDto>(`/api/bookings/${id}/release`)
  return data
}

export async function setBookingPaid(id: number, paid: boolean): Promise<BookingDto> {
  const { data } = await http.post<BookingDto>(`/api/bookings/${id}/pay`, { paid })
  return data
}
