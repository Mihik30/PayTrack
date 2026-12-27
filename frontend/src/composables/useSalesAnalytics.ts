import { ref } from 'vue'
import http from '../api/http'
import { useFilters } from './useFilters'

export interface SalesSummary {

    totalReceived: number
    paymentCount: number
    averagePayment: number
    uniquePayers: number
    monthlyTrend: { month: string; total: number }[]
    byCategory: { category: string; total: number; count: number }[]
    topPayers: { name: string; total: number; count: number }[]

}

export function useSalesAnalytics() {

    const { filters, toParams, clear } = useFilters()
    const data = ref<SalesSummary | null>(null)
    const loading = ref(false)
    const error = ref('')

    let latest = 0

    async function load() {

        const id = ++latest
        loading.value = true
        error.value = ''

        try {

            const { from, to } = toParams()
            const res = await http.get('/analytics/received', { params: { from, to } })
            if (id !== latest) return
            data.value = res.data

        } catch {

            if (id !== latest) return
            error.value = 'Could not load sales analytics'

        } finally {

            if (id === latest) loading.value = false
        }
    }

    function reset() {
        clear()
        load()
    }

    return {

        filters, 
        data, 
        loading, 
        error, 
        load, 
        reset

    }

}