<script setup lang="ts">
import { onMounted } from 'vue'
import DataTable from 'primevue/datatable'
import Column from 'primevue/column'
import Select from 'primevue/select'
import InputNumber from 'primevue/inputnumber'
import Tag from 'primevue/tag'
import Button from 'primevue/button'
import Message from 'primevue/message'
import PageHeader from '../components/ui/PageHeader.vue'
import DateRangeFilter from '../components/ui/DateRangeFilter.vue'
import EmptyState from '../components/ui/EmptyState.vue'
import { useTransactions } from '../composables/useTransaction.ts'
import { useReferenceStore } from '../stores/reference'
import { signedMoney, dateTime, initials } from '../utils/format'

const props = defineProps<{ title?: string; presetType?: string }>()

const reference = useReferenceStore()
const { rows, total, page, size, loading, error, filters, load, apply, reset, onPage, exportCsv, exporting } = useTransactions()

const types = [
  { label: 'Added money', value: 'ADD_MONEY' },
  { label: 'Transfer', value: 'TRANSFER' },
  { label: 'Payment', value: 'PAYMENT' },
]

const typeLabel: Record<string, string> = {
  ADD_MONEY: 'Added money',
  TRANSFER: 'Transfer',
  PAYMENT: 'Payment'

}

const typeSeverity: Record<string, 'info' | 'success' | 'secondary'> = {
  ADD_MONEY: 'secondary', TRANSFER: 'info', PAYMENT: 'success',
}

onMounted(() => {
  reference.load()
  if (props.presetType) filters.type = props.presetType
  load()
})




</script>

<template>
  <PageHeader :title="title ?? 'Transactions'" subtitle="Every top-up, transfer and payment">
    <Button label="Export CSV" icon="pi pi-download" severity="secondary" outlined :loading="exporting"
      @click="exportCsv" />
  </PageHeader>

  <div class="mb-4 flex flex-wrap items-center gap-3 rounded-xl border border-gray-200 bg-white p-4">
    <DateRangeFilter v-model:from="filters.from" v-model:to="filters.to" @change="apply" />
    <Select v-if="!presetType" v-model="filters.type" :options="types" optionLabel="label" optionValue="value"
      placeholder="Any type" showClear size="small" class="w-40" />
    <Select v-model="filters.categoryId" :options="reference.categories" optionLabel="name" optionValue="id"
      placeholder="Any category" showClear size="small" class="w-44" />
    <InputNumber v-model="filters.minAmount" placeholder="Min ₹" :min="0" :useGrouping="false" size="small" class="" />
    <InputNumber v-model="filters.maxAmount" placeholder="Max ₹" :min="0" :useGrouping="false" size="small" class="" />
    <div class="ml-auto flex gap-2">
      <Button label="Apply" size="small" severity="contrast" @click="apply" />
      <Button label="Reset" size="small" severity="secondary" text @click="reset" />
    </div>
  </div>

  <Message v-if="error" severity="error" class="mb-4">{{ error }}</Message>

  <div class="overflow-hidden rounded-xl border border-gray-200 bg-white">
    <DataTable :value="rows" :loading="loading" lazy paginator :rows="size" :first="page * size" :totalRecords="total"
      :rowsPerPageOptions="[10, 20, 50]" @page="onPage" scrollable>
      <template #empty>
        <EmptyState title="No transactions found" text="Try a different date range or clear the filters." />
      </template>

      <Column header="Details">
        <template #body="{ data }">
          <div class="flex items-center gap-3">
            <div
              class="flex h-9 w-9 shrink-0 items-center justify-center rounded-full bg-gray-100 text-xs font-medium text-gray-600">
              {{ initials(data.counterparty) }}
            </div>
            <div>
              <p class="text-sm font-medium">{{ data.counterparty }}</p>
              <p class="text-xs text-gray-500">{{ data.category ?? 'No category' }}</p>
            </div>
          </div>
        </template>
      </Column>
      <Column header="Type">
        <template #body="{ data }">
          <Tag :value="typeLabel[data.type]" :severity="typeSeverity[data.type]" />
        </template>
      </Column>
      <Column header="Date">
        <template #body="{ data }"><span class="text-sm text-gray-600">{{ dateTime(data.createdAt) }}</span></template>
      </Column>
      <Column header="Amount" class="text-right">
        <template #body="{ data }">
          <span class="font-medium tabular-nums"
            :class="data.direction === 'IN' ? 'text-emerald-600' : 'text-rose-600'">
            {{ signedMoney(data.amount, data.direction) }}
          </span>
        </template>
      </Column>
    </DataTable>
  </div>
</template>