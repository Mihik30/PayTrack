import { reactive } from 'vue'

const fmt = (d: Date) => d.toLocaleDateString('en-CA')

export function useFilters() {

    const filters = reactive({

        from: null as Date | null,
        to: null as Date | null,
        type: null as string | null,
        categoryId: null as number | null,
        minAmount: null as number | null,
        maxAmount: null as number | null,

    })

    function toParams() {

        const p: Record<string, string | number> = {}

        if (filters.from) p.from = fmt(filters.from)
        if (filters.to) p.to = fmt(filters.to)
        if (filters.type) p.type = filters.type
        if (filters.categoryId) p.categoryId = filters.categoryId
        if (filters.minAmount != null) p.minAmount = filters.minAmount
        if (filters.maxAmount != null) p.maxAmount = filters.maxAmount

        return p
    }

    function clear() {

        filters.from = null
        filters.to = null
        filters.type = null
        filters.categoryId = null
        filters.minAmount = null
        filters.maxAmount = null
        
    }

    return { filters, toParams, clear }
}