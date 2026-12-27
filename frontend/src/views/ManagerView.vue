<script setup lang="ts">
import { computed, onMounted } from 'vue'
import Chart from 'primevue/chart'
import Select from 'primevue/select'
import Button from 'primevue/button'
import Message from 'primevue/message'
import PageHeader from '../components/ui/PageHeader.vue'
import EmptyState from '../components/ui/EmptyState.vue'
import DateRangeFilter from '../components/ui/DateRangeFilter.vue'
import { useBankAnalytics } from '../composables/useBankAnalytics'
import { money } from '../utils/format'

const { filters, data, loading, error, load, reset } = useBankAnalytics()

const types = [
    { label: 'Transfer', value: 'TRANSFER' },
    { label: 'Payment', value: 'PAYMENT' },
]
const colors = { incoming: '#14b8a6', outgoing: '#f43f5e', within: '#6366f1' }

onMounted(load)

const monthLabel = (m: string) =>
    new Date(m + '-01').toLocaleDateString('en-IN', { month: 'short', year: '2-digit' })
const isEmpty = computed(() => !!data.value && data.value.transactionCount === 0)

const cards = computed(() => !data.value ? [] : [
    { label: 'Incoming', t: data.value.incoming, color: colors.incoming, icon: 'pi pi-arrow-down-left' },
    { label: 'Outgoing', t: data.value.outgoing, color: colors.outgoing, icon: 'pi pi-arrow-up-right' },
    { label: 'Within the bank', t: data.value.within, color: colors.within, icon: 'pi pi-arrow-right-arrow-left' },
])

const trendData = computed(() => ({
    labels: data.value?.monthlyTrend.map(m => monthLabel(m.month)) ?? [],
    datasets: [
        { label: 'Incoming', backgroundColor: colors.incoming, data: data.value?.monthlyTrend.map(m => m.incoming) ?? [], borderRadius: 4 },
        { label: 'Outgoing', backgroundColor: colors.outgoing, data: data.value?.monthlyTrend.map(m => m.outgoing) ?? [], borderRadius: 4 },
        { label: 'Within', backgroundColor: colors.within, data: data.value?.monthlyTrend.map(m => m.within) ?? [], borderRadius: 4 },
    ],
}))


const trendOptions = {
    maintainAspectRatio: false,
    plugins: { legend: { position: 'bottom' as const, labels: { usePointStyle: true, boxWidth: 8 } } },
    scales: {
        x: { stacked: true, grid: { display: false } },
        y: { stacked: true, grid: { color: '#eef0f3' }, beginAtZero: true },
    },
}



</script>

<template>
    <PageHeader title="Bank dashboard" :subtitle="data ? data.bankName : ''">
        <DateRangeFilter v-model:from="filters.from" v-model:to="filters.to" @change="load" />
        <Select v-model="filters.type" :options="types" optionLabel="label" optionValue="value" placeholder="Any type"
            showClear size="small" class="w-36" @change="load" />
        <Button label="Reset" size="small" severity="secondary" text @click="reset" />
    </PageHeader>

    <Message v-if="error" severity="error" class="mb-4">{{ error }}</Message>

    <div v-if="loading && !data" class="grid gap-4 lg:grid-cols-3">
        <div class="h-72 animate-pulse rounded-xl bg-gray-100"></div>
        <div class="h-72 animate-pulse rounded-xl bg-gray-100 lg:col-span-2"></div>
    </div>

    <div v-if="data" class="grid grid-cols-1 gap-4 lg:grid-cols-3">
        <div class="rounded-xl border border-gray-200 bg-white p-5">
            <p class="text-sm text-gray-500">Total money moved</p>
            <p class="mt-1 text-4xl font-semibold tabular-nums">{{ money(data.totalMoved) }}</p>
            <p class="mt-1 text-sm text-gray-500">{{ data.transactionCount }} transactions</p>
            <div class="mt-6 border-t border-gray-100 pt-4 text-sm text-gray-600">
                Added money is not counted. Only transfers and payments that involve this bank are included.
            </div>
        </div>

        
        <div class="rounded-xl border border-gray-200 bg-white p-4 lg:col-span-2">
            <EmptyState v-if="isEmpty" icon="pi pi-chart-bar" title="No transactions found"
                text="Try a different date range or clear the filters." />
            <div v-else class="flex flex-col gap-4 md:flex-row">
                <div class="flex shrink-0 flex-col gap-3 md:w-48">
                    <div v-for="c in cards" :key="c.label" class="rounded-lg border border-gray-200 p-3">
                        <div class="flex items-center gap-2 text-sm text-gray-500">
                            <span class="flex h-6 w-6 items-center justify-center rounded-full text-white"
                                :style="{ background: c.color }">
                                <i :class="c.icon" class="text-xs"></i>
                            </span>
                            {{ c.label }}
                        </div>
                        <p class="mt-1 text-xl font-semibold tabular-nums">{{ money(c.t.total) }}</p>
                        <p class="text-xs text-gray-500">{{ c.t.count }} transactions</p>
                    </div>
                </div>
                <Chart type="bar" :data="trendData" :options="trendOptions" class="h-72 min-w-0 flex-1" />
            </div>
        </div>
    </div>
</template>