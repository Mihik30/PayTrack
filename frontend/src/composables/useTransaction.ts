import { ref, reactive } from 'vue'
import http from '../api/http'

export interface TransactionRow {

  id: number
  type: 'ADD_MONEY' | 'TRANSFER' | 'PAYMENT'
  direction: 'IN' | 'OUT'
  counterparty: string
  category: string | null
  amount: number
  createdAt: string

}

const fmt = (d: Date) => d.toLocaleDateString('en-CA') // YYYY-MM-DD in local time

export function useTransactions() {
  
  const rows = ref<TransactionRow[]>([])
  const total = ref(0)
  const page = ref(0)
  const size = ref(10)
  const loading = ref(false)
  const error = ref('')

  const filters = reactive({
    from: null as Date | null,
    to: null as Date | null,
    type: null as string | null,
    categoryId: null as number | null,
    minAmount: null as number | null,
    maxAmount: null as number | null,
  })

  let latest = 0 // ignore responses that arrive out of order

  async function load() {

    const id = ++latest
    loading.value = true
    error.value = ''

    try {

      const params = { page: page.value, size: size.value, ...filterParams() }

      const { data } = await http.get('/transactions', { params })
      if (id !== latest) return
      rows.value = data.content
      total.value = data.totalElements

    } catch (e: any) {

      if (id !== latest) return

      error.value = e.response?.status === 400
        ? 'Check your filters: the minimum or the date range is invalid'
        : 'Could not load transactions'

    } finally {

      if (id === latest) loading.value = false
    }
  }

  function onPage(e: { page: number; rows: number }) {
    page.value = e.page
    size.value = e.rows
    load()
  }

  function apply() {
    page.value = 0
    load()
  }

  function reset() {
    filters.from = null
    filters.to = null
    filters.type = null
    filters.categoryId = null
    filters.minAmount = null
    filters.maxAmount = null
    apply()
  }

  function filterParams() {

    const p: Record<string, string | number> = {}
    
    if (filters.from) p.from = fmt(filters.from)
    if (filters.to) p.to = fmt(filters.to)
    if (filters.type) p.type = filters.type
    if (filters.categoryId) p.categoryId = filters.categoryId
    if (filters.minAmount != null) p.minAmount = filters.minAmount
    if (filters.maxAmount != null) p.maxAmount = filters.maxAmount

    return p
  }

  const exporting = ref(false)

  async function exportCsv() {

    exporting.value = true
    
    try {
    
      const res = await http.get('/transactions/export', { params: filterParams(), responseType: 'blob' })
      const url = URL.createObjectURL(res.data)
      const link = document.createElement('a')
      link.href = url
      link.download = 'transactions.csv'
      link.click()
      URL.revokeObjectURL(url)
    
    } catch {
      error.value = 'Could not export the transactions'
    } finally {
      exporting.value = false
    }
  }

  return {
    rows, total, page, size, loading, error, filters,
    load, apply, reset, onPage, exportCsv, exporting
  }
}