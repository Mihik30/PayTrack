<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import InputText from 'primevue/inputtext'
import InputNumber from 'primevue/inputnumber'
import Select from 'primevue/select'
import Button from 'primevue/button'
import Message from 'primevue/message'
import PageHeader from '../components/ui/PageHeader.vue'
import { useWalletStore } from '../stores/wallet'
import { useReferenceStore } from '../stores/reference'
import { money } from '../utils/format'

const wallet = useWalletStore()
const reference = useReferenceStore()

const modes = [
  { label: 'Send to user', value: 'TRANSFER' },
  { label: 'Pay merchant', value: 'PAYMENT' },
]
const quick = [100, 500, 1000, 5000]

const mode = ref<'TRANSFER' | 'PAYMENT'>('TRANSFER')
const receiverEmail = ref('')
const merchantId = ref<number | null>(null)
const amount = ref<number | null>(null)
const categoryId = ref<number | null>(null)
const error = ref('')
const loading = ref(false)
const done = ref<{ amount: number; to: string } | null>(null)

let key = crypto.randomUUID() 

onMounted(async () => {
  try {
    await Promise.all([reference.load(), wallet.loadBalance()])
  } catch {
    error.value = 'Could not load data'
  }
})

const merchantName = computed(
  () => reference.merchants.find(m => m.id === merchantId.value)?.businessName ?? ''
)

async function submit() {

  error.value = ''
  const amt = amount.value
  const cat = categoryId.value

  if (!amt || amt <= 0) { error.value = 'Enter an amount greater than 0'; return }
  if (!cat) { error.value = 'Choose a category'; return }
  if (mode.value === 'TRANSFER' && !receiverEmail.value.trim()) { error.value = 'Enter the receiver email'; return }
  if (mode.value === 'PAYMENT' && !merchantId.value) { error.value = 'Choose a merchant'; return }

  loading.value = true


  try {

    if (mode.value === 'TRANSFER') {
    
      await wallet.transfer({ receiverEmail: receiverEmail.value.trim(), amount: amt, categoryId: cat }, key)
    
    } else {
    
      await wallet.pay({ merchantId: merchantId.value!, amount: amt, categoryId: cat }, key)
    
    }
    
    done.value = { amount: amt, to: mode.value === 'TRANSFER' ? receiverEmail.value.trim() : merchantName.value }
    key = crypto.randomUUID()
  
  } catch (e: any) {
    
    const s = e.response?.status
    error.value = s === 409 ? 'Insufficient balance'
      : s === 404 ? 'Receiver or merchant not found'
        : s === 403 ? 'Only users can send or pay'
          : s === 400 ? 'Check the details: you cannot send to yourself, and transfers go to users only'
            : 'Something went wrong, please try again'

  } finally {
    loading.value = false
  }
}

function again() {
  done.value = null
  amount.value = null
  receiverEmail.value = ''
  merchantId.value = null
  categoryId.value = null
}
</script>

<template>
  <PageHeader title="Send or pay" :subtitle="`Available balance: ${money(wallet.balance ?? 0)}`" />

  <div class="mx-auto max-w-lg">
    
    <div v-if="done" class="rounded-xl border border-gray-200 p-8 text-center">
      <div class="mx-auto mb-4 flex h-14 w-14 items-center justify-center rounded-full bg-emerald-50 text-emerald-600">
        <i class="pi pi-check text-2xl"></i>
      </div>
      <p class="text-3xl font-semibold tabular-nums">{{ money(done.amount) }}</p>
      <p class="mt-1 text-gray-500">sent to {{ done.to }}</p>
      <p class="mt-4 text-sm text-gray-500">New balance {{ money(wallet.balance ?? 0) }}</p>
      <div class="mt-6 flex justify-center gap-2">
        <Button label="Send another" severity="contrast" @click="again" />
        <RouterLink to="/transactions"><Button label="View history" severity="secondary" outlined /></RouterLink>
      </div>
    </div>

    
    <div v-else class="flex flex-col gap-4 rounded-xl border border-gray-200 p-6">
      <div class="grid grid-cols-2 gap-1 rounded-lg bg-gray-100 p-1">
        <button v-for="m in modes" :key="m.value" type="button" class="rounded-md py-2 text-sm font-medium"
          :class="mode === m.value ? 'bg-white shadow-sm' : 'text-gray-500'"
          @click="mode = m.value as 'TRANSFER' | 'PAYMENT'">{{ m.label }}</button>
      </div>

      <Message v-if="error" severity="error">{{ error }}</Message>

      <InputText v-if="mode === 'TRANSFER'" v-model="receiverEmail" placeholder="Receiver email" />
      <Select v-else v-model="merchantId" :options="reference.merchants" optionLabel="businessName" optionValue="id"
        placeholder="Choose a merchant" />

      <div>
        <InputNumber v-model="amount" prefix="₹ " placeholder="₹ 0" :min="1" :max="1000000" :useGrouping="false"
          inputClass="text-2xl font-semibold" fluid />
        <div class="mt-2 flex gap-2">
          <button v-for="q in quick" :key="q" type="button"
            class="rounded-full border border-gray-300 px-3 py-1 text-sm hover:bg-gray-50" @click="amount = q">₹{{ q
            }}</button>
        </div>
      </div>

      <div>
        <p class="mb-2 text-sm font-medium">Category</p>
        <div class="flex flex-wrap gap-2">
          <button v-for="c in reference.categories" :key="c.id" type="button"
            class="rounded-full border px-3 py-1 text-sm"
            :class="categoryId === c.id ? 'border-gray-900 bg-gray-900 text-white' : 'border-gray-300'"
            @click="categoryId = c.id">{{ c.name }}</button>
        </div>
      </div>

      <Button :label="mode === 'TRANSFER' ? 'Send money' : 'Pay'" severity="contrast" :loading="loading"
        @click="submit" />
    </div>
  </div>
</template>