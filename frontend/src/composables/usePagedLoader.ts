import { ref } from 'vue'
import type { PageResponse } from '@/api/types'

export function usePagedLoader<T, P extends Record<string, any>>(
  fetcher: (params: P & { page: number; size: number; sort?: string }) => Promise<PageResponse<T>>,
  initial: { page?: number; size?: number; sort?: string } = {},
) {
  const items = ref<T[]>([])
  const loading = ref(false)
  const page = ref(initial.page ?? 0)
  const size = ref(initial.size ?? 10)
  const sort = ref<string | undefined>(initial.sort)

  const totalItems = ref(0)
  const totalPages = ref(0)

  async function load(params: Partial<P> & Partial<{ page: number; size: number; sort: string }>) {
    loading.value = true
    try {
      const p = params.page ?? page.value
      const s = params.size ?? size.value
      const so = params.sort ?? sort.value
      const resp = await fetcher({ ...(params as any), page: p, size: s, sort: so })
      items.value = resp.items
      page.value = resp.page
      size.value = resp.size
      totalItems.value = resp.totalItems
      totalPages.value = resp.totalPages
    } finally {
      loading.value = false
    }
  }

  return { items, loading, page, size, sort, totalItems, totalPages, load }
}
