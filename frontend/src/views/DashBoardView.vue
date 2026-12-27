<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import Button from 'primevue/button'
import Dialog from 'primevue/dialog'
import InputNumber from 'primevue/inputnumber'
import Message from 'primevue/message'
import Chart from 'primevue/chart'
import PageHeader from '../components/ui/PageHeader.vue'
import StatCard from '../components/ui/StatCard.vue'
import ChartCard from '../components/ui/ChartCard.vue'
import EmptyState from '../components/ui/EmptyState.vue'
import http from '../api/http'
import { useAuthStore } from '../stores/auth'
import { useWalletStore } from '../stores/wallet'
import { money, signedMoney, dateTime, initials } from '../utils/format'
import type { TransactionRow } from '../composables/useTransaction.ts'

const auth = useAuthStore()
const wallet = useWalletStore()

const isUser = computed(() => auth.user?.role === 'USER')
const firstName = computed(() => auth.user?.name?.split(' ')[0] ?? '')
const historyLink = computed(() => (isUser.value ? '/transactions' : '/merchant'))


const recent = ref<TransactionRow[]>([])
const trend = ref<{ month: string; total: number }[]>([])
const totalSpent = ref(0)
const receivedCount = ref(0)
const loading = ref(true)
const error = ref('')

async function loadAll() {

  error.value = ''

  try {

    const calls: Promise<any>[] = [
      wallet.loadBalance(),
      http.get('/transactions', { params: { size: 5 } }),
    ]

    if (isUser.value) calls.push(http.get('/analytics/expenses'))
    else calls.push(http.get('/transactions', { params: { type: 'PAYMENT', size: 1 } }))

    const [, tx, extra] = await Promise.all(calls)
    recent.value = tx.data.content
    
    if (isUser.value) {
      trend.value = extra.data.monthlyTrend
      totalSpent.value = extra.data.totalSpent
    } else {
      receivedCount.value = extra.data.totalElements
    }
  } catch {
    error.value = 'Could not load your dashboard'
  } finally {
    loading.value = false
  }

}

onMounted(loadAll)


const thisMonth = new Date().toLocaleDateString('en-CA').slice(0, 7) 
const spentThisMonth = computed(() => trend.value.find(m => m.month === thisMonth)?.total ?? 0)

// chatss
const monthLabel = (m: string) =>
  new Date(m + '-01').toLocaleDateString('en-IN', { month: 'short', year: '2-digit' })

const chartData = computed(() => ({

  labels: trend.value.map(m => monthLabel(m.month)),
  datasets: [{
    data: trend.value.map(m => m.total),
    backgroundColor: '#14b8a6',
    borderRadius: 6,
    barPercentage: 0.5,
  }],

}))

const chartOptions = {

  maintainAspectRatio: false,
  plugins: { legend: { display: false } },
  scales: {
    x: { grid: { display: false } },
    y: { grid: { color: '#eef0f3' }, beginAtZero: true },
  }

}

// adding money
const dialogOpen = ref(false)
const amount = ref<number | null>(null)
const addError = ref('')
const adding = ref(false)
let key = crypto.randomUUID() 

async function addMoney() {
  addError.value = ''
  if (!amount.value || amount.value <= 0) {
    addError.value = 'Enter an amount greater than 0'
    return
  }
  adding.value = true
  try {
    await wallet.addMoney(amount.value, key)
    amount.value = null
    key = crypto.randomUUID()
    dialogOpen.value = false
    await loadAll() 
  } catch (e: any) {
    addError.value = e.response?.status === 400
      ? 'Amount must be between 1 and 10,00,000'
      : 'Something went wrong, please try again'
  } finally {
    adding.value = false
  }
}
</script>

<template>
  <PageHeader :title="`Welcome back, ${firstName}`" subtitle="Here is a quick look at your wallet">
    <Button v-if="isUser" label="Add money" icon="pi pi-plus" severity="contrast" @click="dialogOpen = true" />
    <RouterLink v-if="isUser" to="/pay">
      <Button label="Send or pay" icon="pi pi-send" severity="secondary" outlined />
    </RouterLink>
  </PageHeader>

  <Message v-if="error" severity="error" class="mb-4">{{ error }}</Message>

  
  <div v-if="loading" class="grid grid-cols-1 gap-4 sm:grid-cols-3">
    <div v-for="n in 3" :key="n" class="h-28 animate-pulse rounded-xl bg-gray-100"></div>
  </div>

  <template v-else>
   
    <div class="grid grid-cols-1 gap-4 sm:grid-cols-3">
      <StatCard label="Wallet balance" :value="money(wallet.balance ?? 0)" icon="pi pi-wallet" tone="teal" />
      <template v-if="isUser">
        <StatCard label="Spent this month" :value="money(spentThisMonth)" icon="pi pi-arrow-up-right" tone="rose" />
        <StatCard label="Total spent" :value="money(totalSpent)" icon="pi pi-chart-line" tone="indigo" />
      </template>
      <StatCard v-else label="Payments received" :value="String(receivedCount)" icon="pi pi-inbox" tone="indigo" />
    </div>

    <div class="mt-4 grid grid-cols-1 gap-4 lg:grid-cols-3">

      <ChartCard v-if="isUser" title="Monthly spending" class="lg:col-span-2">
        <Chart v-if="trend.length" type="bar" :data="chartData" :options="chartOptions" class="h-64" />
        <EmptyState v-else icon="pi pi-chart-bar" title="No spending yet"
          text="Send or pay someone and your spending will show up here." />
      </ChartCard>

      
      <ChartCard title="Recent activity" :class="isUser ? '' : 'lg:col-span-3'">
        <template #actions>
          <RouterLink :to="historyLink" class="text-sm text-teal-600 hover:underline">View all</RouterLink>
        </template>
        <ul v-if="recent.length" class="divide-y divide-gray-100">
          <li v-for="t in recent" :key="t.id" class="flex items-center gap-3 py-3">
            <div
              class="flex h-9 w-9 shrink-0 items-center justify-center rounded-full bg-gray-100 text-xs font-medium text-gray-600">
              {{ initials(t.counterparty) }}
            </div>
            <div class="min-w-0 flex-1">
              <p class="truncate text-sm font-medium">{{ t.counterparty }}</p>
              <p class="text-xs text-gray-500">
                {{ dateTime(t.createdAt) }}<span v-if="t.category"> · {{ t.category }}</span>
              </p>
            </div>
            <span class="text-sm font-medium tabular-nums"
              :class="t.direction === 'IN' ? 'text-emerald-600' : 'text-rose-600'">
              {{ signedMoney(t.amount, t.direction) }}
            </span>
          </li>
        </ul>
        <EmptyState v-else icon="pi pi-list" title="No transactions yet"
          text="Your latest payments and transfers will appear here." />
      </ChartCard>
    </div>
  </template>

  
  <Dialog v-model:visible="dialogOpen" modal header="Add money" :style="{ width: '24rem' }">
    <div class="flex flex-col gap-3">
      <Message v-if="addError" severity="error">{{ addError }}</Message>
      <InputNumber v-model="amount" placeholder="Amount in ₹" :min="1" :max="1000000" :useGrouping="false" fluid
        @keyup.enter="addMoney" />
      <Button label="Add money" severity="contrast" :loading="adding" @click="addMoney" />
    </div>
  </Dialog>
</template>