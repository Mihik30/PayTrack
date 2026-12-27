<script setup lang="ts">
import { computed, onMounted } from 'vue'
import Chart from 'primevue/chart'
import Select from 'primevue/select'
import InputNumber from 'primevue/inputnumber'
import Button from 'primevue/button'
import Message from 'primevue/message'
import PageHeader from '../components/ui/PageHeader.vue'
import StatCard from '../components/ui/StatCard.vue'
import ChartCard from '../components/ui/ChartCard.vue'
import EmptyState from '../components/ui/EmptyState.vue'
// import { DatePicker } from 'primevue'
import DateRangeFilter from '../components/ui/DateRangeFilter.vue'
import { useExpenseAnalytics } from '../composables/useExpenseAnalytics'
import { useReferenceStore } from '../stores/reference'
import { money } from '../utils/format'

const reference = useReferenceStore()
const { filters, data, loading, error, load, reset } = useExpenseAnalytics()

const types = [
    { label: 'Transfer', value: 'TRANSFER' },
    { label: 'Payment', value: 'PAYMENT' },
]
const categoryColors: Record<string, string> = {
    Food: '#f97316', Travel: '#0ea5e9', Shopping: '#8b5cf6',
    Bills: '#64748b', Entertainment: '#ec4899', Other: '#94a3b8',
}
const colorFor = (name: string) => categoryColors[name] ?? '#94a3b8'

onMounted(() => {
    reference.load()
    load()
})

const monthLabel = (m: string) =>
    new Date(m + '-01').toLocaleDateString('en-IN', { month: 'short', year: '2-digit' })

const isEmpty = computed(() => !!data.value && data.value.transactionCount === 0)

const topCategory = computed(() => data.value?.byCategory[0]?.category ?? '-')

const average = computed(() =>
    data.value && data.value.transactionCount
        ? Math.round(data.value.totalSpent / data.value.transactionCount) : 0)

        const share = (n: number) =>
    data.value?.totalSpent ? Math.round((n / data.value.totalSpent) * 100) : 0

    const donutData = computed(() => ({
    labels: data.value?.byCategory.map(c => c.category) ?? [],
    datasets: [{
        data: data.value?.byCategory.map(c => c.total) ?? [],
        backgroundColor: data.value?.byCategory.map(c => colorFor(c.category)) ?? [],
        borderWidth: 0,
    }],
}))


const donutOptions = { maintainAspectRatio: false, cutout: '70%', plugins: { legend: { display: false } } }

const barData = computed(() => {
    const totals = data.value?.monthlyTrend.map(m => m.total) ?? []
    const max = Math.max(0, ...totals)
    return {
        labels: data.value?.monthlyTrend.map(m => monthLabel(m.month)) ?? [],
        datasets: [{
            data: totals,
            backgroundColor: totals.map(t => (t === max ? '#0d9488' : '#99f6e4')), // highest month darker greenn
            borderRadius: 6,
            barPercentage: 0.5,
        }],
    }
})


const barOptions = {
    maintainAspectRatio: false,
    plugins: { legend: { display: false } },
    scales: { x: { grid: { display: false } }, y: { grid: { color: '#eef0f3' }, beginAtZero: true } },
}


</script>



<template>

    <PageHeader title="Expenses" subtitle="See where your money goes" />

    <div class="mb-4 flex flex-wrap items-center gap-3 rounded-xl border border-gray-200 bg-white p-4">
        <DateRangeFilter v-model:from="filters.from" v-model:to="filters.to" @change="load" />
        <Select v-model="filters.type" :options="types" optionLabel="label" optionValue="value" placeholder="Any type"
            showClear size="small" class="w-40" />
        <Select v-model="filters.categoryId" :options="reference.categories" optionLabel="name" optionValue="id"
            placeholder="Any category" showClear size="small" class="w-44" />
        <InputNumber v-model="filters.minAmount" placeholder="Min ₹" :min="0" :useGrouping="false" size="small"
            class="" />
        <InputNumber v-model="filters.maxAmount" placeholder="Max ₹" :min="0" :useGrouping="false" size="small"
            class="" />
        <div class="ml-auto flex gap-2">
            <Button label="Apply" size="small" severity="contrast" @click="load" />
            <Button label="Reset" size="small" severity="secondary" text @click="reset" />
        </div>
    </div>

    <Message v-if="error" severity="error" class="mb-4">{{ error }}</Message>

    <div v-if="loading && !data" class="grid grid-cols-2 gap-4 lg:grid-cols-4">
        <div v-for="n in 4" :key="n" class="h-28 animate-pulse rounded-xl bg-gray-100"></div>
    </div>

    <template v-if="data">
        <div class="grid grid-cols-2 gap-4 lg:grid-cols-4">
            <StatCard label="Total spent" :value="money(data.totalSpent)" icon="pi pi-wallet" tone="rose" />
            <StatCard label="Payments made" :value="String(data.transactionCount)" icon="pi pi-list" tone="indigo" />
            <StatCard label="Top category" :value="topCategory" icon="pi pi-star" tone="teal" />
            <StatCard label="Average payment" :value="money(average)" icon="pi pi-chart-line" tone="indigo" />
        </div>

        <div class="mt-4 grid grid-cols-1 gap-4 lg:grid-cols-2">
            <ChartCard title="By category">
                <EmptyState v-if="isEmpty" icon="pi pi-chart-pie" title="No spending found"
                    text="Try a different date range or clear the filters." />
                <div v-else class="flex flex-col items-center gap-4 sm:flex-row">
                    <div class="relative h-56 w-56 shrink-0">
                        <Chart type="doughnut" :data="donutData" :options="donutOptions" class="h-56 w-56" />
                        <div class="pointer-events-none absolute inset-0 flex flex-col items-center justify-center">
                            <span class="text-xs text-gray-500">Top category</span>
                            <span class="text-lg font-semibold">{{ topCategory }}</span>
                        </div>
                    </div>
                    <table class="w-full text-sm">
                        <tbody>
                            <tr v-for="c in data.byCategory" :key="c.category"
                                class="border-b border-gray-100 last:border-0">
                                <td class="py-2">
                                    <span class="mr-2 inline-block h-2.5 w-2.5 rounded-full"
                                        :style="{ background: colorFor(c.category) }"></span>{{ c.category }}
                                </td>
                                <td class="py-2 text-right text-gray-500">{{ share(c.total) }}%</td>
                                <td class="py-2 text-right font-medium tabular-nums">{{ money(c.total) }}</td>
                            </tr>
                        </tbody>
                    </table>
                </div>
            </ChartCard>

            <ChartCard title="Monthly spending">
                <EmptyState v-if="isEmpty" icon="pi pi-chart-bar" title="No spending found" />
                <Chart v-else type="bar" :data="barData" :options="barOptions" class="h-64" />
            </ChartCard>
        </div>
    </template>
    
</template>