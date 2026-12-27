import { ref } from 'vue'
import http from '../api/http'
import { useFilters } from './useFilters'

export interface ExpenseSummary {

    totalSpent: number
    transactionCount: number
    byCategory: { category: string; total: number; count: number }[]
    monthlyTrend: { month: string; total: number }[]

}

export function useExpenseAnalytics() {

    const { filters, toParams, clear } = useFilters()
    const data = ref<ExpenseSummary | null>(null)
    const loading = ref(false)
    const error = ref('')
    let latest = 0

    async function load() {

        const id = ++latest
        loading.value = true
        error.value = ''

        try {

            const res = await http.get('/analytics/expenses', { params: toParams() })
            if (id !== latest) return
            data.value = res.data

        } catch (e: any) {

            if (id !== latest) return
            error.value = e.response?.status === 400
                ? 'Check your filters: the minimum or the date range is invalid'
                : 'Could not load analytics'

        } finally {
            
            if (id === latest) loading.value = false
        }
    }

    function reset() {
        clear()
        load()
    }

    return { filters,
        data, 
        loading, 
        error, 
        load, 
        reset 
    }
}