import axios from 'axios'

/**
 * В dev используем Vite proxy: baseURL = '' и запросы на /api идут на backend.
 * В prod можно задать VITE_API_BASE_URL, например 'https://example.com'.
 */
export const http = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL ?? '',
  timeout: 15_000,
})

export type ApiError = {
  timestamp?: string
  status?: number
  error?: string
  message?: string
  path?: string
  validationErrors?: Record<string, string>
}

export function pickApiMessage(err: unknown): string {
  const anyErr = err as any
  const data: ApiError | undefined = anyErr?.response?.data
  if (data?.validationErrors && Object.keys(data.validationErrors).length > 0) {
    return Object.entries(data.validationErrors)
      .map(([k, v]) => `${k}: ${v}`)
      .join('\n')
  }
  return data?.message || anyErr?.message || 'Unknown error'
}
