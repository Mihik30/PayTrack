<script setup lang="ts">
import { computed, onMounted } from 'vue'
import Chart from 'primevue/chart'
import Button from 'primevue/button'
import Message from 'primevue/message'
import PageHeader from '../components/ui/PageHeader.vue'
import StatCard from '../components/ui/StatCard.vue'
import ChartCard from '../components/ui/ChartCard.vue'
import EmptyState from '../components/ui/EmptyState.vue'
import DateRangeFilter from '../components/ui/DateRangeFilter.vue'
import { useSalesAnalytics } from '../composables/useSalesAnalytics'
import { money, initials } from '../utils/format'

const { filters, data, loading, error, load, reset } = useSalesAnalytics()

const categoryColors: Record<string, string> = {
    Food: '#f97316', Travel: '#0ea5e9', Shopping: '#8b5cf6',
    Bills: '#64748b', Entertainment: '#ec4899', Other: '#94a3b8',
}
const colorFor = (name: string) => categoryColors[name] ?? '#94a3b8'

onMounted(load)

const monthLabel = (m: string) =>
    new Date(m + '-01').toLocaleDateString('en-IN', { month: 'short', year: '2-digit' })

const isEmpty = computed(() => !!data.value && data.value.paymentCount === 0)

const topCategory = computed(() => data.value?.byCategory[0]?.category ?? '-')

const share = (n: number) =>
    data.value?.totalReceived ? Math.round((n / data.value.totalReceived) * 100) : 0

    const topShare = (n: number) => {
    const best = data.value?.topPayers[0]?.total ?? 0
    return best ? Math.round((n / best) * 100) : 0
}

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
            backgroundColor: totals.map(t => (t === max ? '#0d9488' : '#99f6e4')),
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
    <PageHeader title="Sales analytics" subtitle="Who pays you, and how your income moves">
        <DateRangeFilter v-model:from="filters.from" v-model:to="filters.to" @change="load" />
        <Button label="Reset" size="small" severity="secondary" text @click="reset" />
    </PageHeader>

    <Message v-if="error" severity="error" class="mb-4">{{ error }}</Message>
    <div v-if="loading && !data" class="grid grid-cols-2 gap-4 lg:grid-cols-4">
        <div v-for="n in 4" :key="n" class="h-28 animate-pulse rounded-xl bg-gray-100"></div>
    </div>

    <template v-if="data">
        <div class="grid grid-cols-2 gap-4 lg:grid-cols-4">
            <StatCard label="Total received" :value="money(data.totalReceived)" icon="pi pi-wallet" tone="teal" />
            <StatCard label="Payments" :value="String(data.paymentCount)" icon="pi pi-list" tone="indigo" />
            <StatCard label="Average payment" :value="money(data.averagePayment)" icon="pi pi-chart-line"
                tone="indigo" />
            <StatCard label="Customers" :value="String(data.uniquePayers)" icon="pi pi-users" tone="rose" />
        </div>

        <EmptyState v-if="isEmpty" class="mt-4" icon="pi pi-chart-bar" title="No payments found"
            text="Try a different date range." />

        <div v-else class="mt-4 grid grid-cols-1 gap-4 lg:grid-cols-2">
            <ChartCard title="Monthly income">
                <Chart type="bar" :data="barData" :options="barOptions" class="h-64" />
            </ChartCard>

            <ChartCard title="What customers paid for">
                <div class="flex flex-col items-center gap-4 sm:flex-row">
                    <div class="relative h-48 w-48 shrink-0">
                        <Chart type="doughnut" :data="donutData" :options="donutOptions" class="h-48 w-48" />
                        <div class="pointer-events-none absolute inset-0 flex flex-col items-center justify-center">
                            <span class="text-xs text-gray-500">Top category</span>
                            <span class="font-semibold">{{ topCategory }}</span>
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

            <ChartCard title="Top customers" class="lg:col-span-2">
                <ul class="divide-y divide-gray-100">
                    <li v-for="p in data.topPayers" :key="p.name" class="flex items-center gap-3 py-3">
                        <div
                            class="flex h-9 w-9 shrink-0 items-center justify-center rounded-full bg-gray-100 text-xs font-medium text-gray-600">
                            {{ initials(p.name) }}
                        </div>
                        <div class="min-w-0 flex-1">
                            <p class="truncate text-sm font-medium">{{ p.name }}</p>
                            <div class="mt-1 h-1.5 w-full rounded-full bg-gray-100">
                                <div class="h-1.5 rounded-full bg-teal-500" :style="{ width: topShare(p.total) + '%' }">
                                </div>
                            </div>
                        </div>
                        <div class="text-right">
                            <p class="text-sm font-medium tabular-nums">{{ money(p.total) }}</p>
                            <p class="text-xs text-gray-500">{{ p.count }} payments</p>
                        </div>
                    </li>
                </ul>
            </ChartCard>
        </div>
    </template>
</template>