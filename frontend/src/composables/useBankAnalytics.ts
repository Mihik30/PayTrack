import { ref } from 'vue'
import http from '../api/http'
import { useFilters } from './useFilters'

interface Totals { 

    total: number 
    count: number 
}

export interface BankSummary {

    bankName: string
    incoming: Totals
    outgoing: Totals
    within: Totals
    totalMoved: number
    transactionCount: number

    monthlyTrend: { month: string; incoming: number; outgoing: number; within: number }[]
    
}

export function useBankAnalytics() {

    const { filters, toParams, clear } = useFilters()
    const data = ref<BankSummary | null>(null)
    const loading = ref(false)
    const error = ref('')
    let latest = 0

    async function load() {

        const id = ++latest
        loading.value = true
        error.value = ''

        try {

            const res = await http.get('/analytics/bank', { params: toParams() })
            if (id !== latest) return
            data.value = res.data

        } catch (e: any) {

            if (id !== latest) return
            error.value = e.response?.status === 400
            ? 'Check your filters: the date range is invalid'
            : 'Could not load the bank dashboard'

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