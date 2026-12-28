<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import Button from 'primevue/button'
import Dialog from 'primevue/dialog'
import InputText from 'primevue/inputtext'
import InputNumber from 'primevue/inputnumber'
import Message from 'primevue/message'
import ProgressBar from 'primevue/progressbar'
import Tag from 'primevue/tag'
import PageHeader from '../components/ui/PageHeader.vue'
import EmptyState from '../components/ui/EmptyState.vue'
import { useSplits, type Split } from '../composables/useSplits'
import { useReferenceStore } from '../stores/reference'
import { money, initials } from '../utils/format'

const reference = useReferenceStore()
const { created, owed, loading, error, load, create, pay } = useSplits()

const shareTotal = (s: Split) =>
    s.shares.reduce((sum, sh) => sum + sh.amount, 0)

const collectedPercent = (s: Split) => {
    const total = shareTotal(s)
    return total ? Math.round((s.collected / total) * 100) : 0
}

onMounted(() => {
    reference.load()
    load()
})


const open = ref(false)
const title = ref('')
const total = ref<number | null>(null)
const categoryId = ref<number | null>(null)
const emailInput = ref('')
const emails = ref<string[]>([])
const formError = ref('')
const saving = ref(false)

const eachPays = computed(() =>
    total.value ? Math.floor(total.value / (emails.value.length + 1)) : 0)

function addEmail() {
    const email = emailInput.value.trim().toLowerCase()
    if (!email) return
    if (emails.value.includes(email)) { formError.value = 'That email is already added'; return }
    formError.value = ''
    emails.value.push(email)
    emailInput.value = ''
}

function removeEmail(email: string) {
    emails.value = emails.value.filter(e => e !== email)
}

async function submit() {

    formError.value = ''
    
    if (!title.value.trim()) { formError.value = 'Enter a title'; return }
    if (!total.value || total.value <= 0) { formError.value = 'Enter the total amount'; return }
    if (!categoryId.value) { formError.value = 'Choose a category'; return }
    if (!emails.value.length) { formError.value = 'Add at least one friend'; return }

    saving.value = true
    
    try {
        await create({ title: title.value, totalAmount: total.value, categoryId: categoryId.value, emails: emails.value })
        open.value = false
        title.value = ''
        total.value = null
        categoryId.value = null
        emails.value = []
    } catch (e: any) {
        formError.value = e.response?.data?.message ?? 'Could not create the split'
    } finally {
        saving.value = false
    }
}


const payingId = ref<number | null>(null)
const payError = ref('')

async function payShare(shareId: number) {
    payError.value = ''
    payingId.value = shareId
    try {
        await pay(shareId)
    } catch (e: any) {
        payError.value = e.response?.status === 409
            ? (e.response?.data?.message ?? 'Insufficient balance')
            : 'Something went wrong, please try again'
    } finally {
        payingId.value = null
    }
}

const severity = (status: string) => (status === 'PAID' ? 'success' : 'warn')
</script>

<template>
    <PageHeader title="Split expenses" subtitle="Share a bill with friends and collect their part">
        <Button label="New split" icon="pi pi-plus" severity="contrast" @click="open = true" />
    </PageHeader>

    <Message v-if="error" severity="error" class="mb-4">{{ error }}</Message>
    <Message v-if="payError" severity="error" class="mb-4">{{ payError }}</Message>
    <p v-if="loading">Loading...</p>

    <div v-else class="grid grid-cols-1 gap-6 lg:grid-cols-2">
        <!-- me owe -->
        <div class="rounded-xl border border-gray-200 bg-white p-4">
            <h2 class="mb-3 font-medium">You owe</h2>
            <ul v-if="owed.length" class="divide-y divide-gray-100">
                <li v-for="o in owed" :key="o.shareId" class="flex items-center gap-3 py-3">
                    <div
                        class="flex h-9 w-9 shrink-0 items-center justify-center rounded-full bg-gray-100 text-xs font-medium text-gray-600">
                        {{ initials(o.creatorName) }}
                    </div>
                    <div class="min-w-0 flex-1">
                        <p class="truncate text-sm font-medium">{{ o.title }}</p>
                        <p class="text-xs text-gray-500">to {{ o.creatorName }} · {{ o.category }}</p>
                    </div>
                    <span class="text-sm font-medium tabular-nums">{{ money(o.amount) }}</span>
                    <Button v-if="o.status === 'PENDING'" label="Pay" size="small" severity="contrast"
                        :loading="payingId === o.shareId" @click="payShare(o.shareId)" />
                    <Tag v-else value="PAID" severity="success" />
                </li>
            </ul>
            <EmptyState v-else icon="pi pi-check-circle" title="Nothing to pay"
                text="Shares your friends add you to will show up here." />
        </div>

        <!-- me created -->
        <div class="rounded-xl border border-gray-200 bg-white p-4">
            <h2 class="mb-3 font-medium">Splits you created</h2>
            <div v-if="created.length" class="flex flex-col gap-4">
                <div v-for="s in created" :key="s.id" class="rounded-lg border border-gray-200 p-3">
                    <div class="flex items-center justify-between">
                        <p class="font-medium">{{ s.title }}</p>
                        <span class="text-sm tabular-nums">{{ money(s.totalAmount) }}</span>
                    </div>
                    <p class="mb-2 text-xs text-gray-500">{{ s.category }}</p>
                    <ProgressBar :value="collectedPercent(s)" :showValue="false"
                        style="height: 6px" />
                    <p class="mt-1 text-xs text-gray-500">
                        Collected {{ money(s.collected) }} of {{ money(shareTotal(s)) }}
                    </p>
                    <ul class="mt-2 flex flex-col gap-1">
                        <li v-for="sh in s.shares" :key="sh.id" class="flex items-center justify-between text-sm">
                            <span>{{ sh.userName }}</span>
                            <span class="flex items-center gap-2">
                                <span class="tabular-nums">{{ money(sh.amount) }}</span>
                                <Tag :value="sh.status" :severity="severity(sh.status)" />
                            </span>
                        </li>
                    </ul>
                </div>
            </div>
            <EmptyState v-else icon="pi pi-users" title="No splits yet"
                text="Create one when you pay a bill for a group." />
        </div>
    </div>


    <Dialog v-model:visible="open" modal header="New split" :style="{ width: '28rem' }">
        <div class="flex flex-col gap-3">
            <Message v-if="formError" severity="error">{{ formError }}</Message>
            <InputText v-model="title" placeholder="Title, for example Dinner" />
            <InputNumber v-model="total" placeholder="Total bill in ₹" :min="1" :max="1000000" :useGrouping="false"
                fluid />

            <div class="flex flex-wrap gap-2">
                <button v-for="c in reference.categories" :key="c.id" type="button"
                    class="rounded-full border px-3 py-1 text-sm"
                    :class="categoryId === c.id ? 'border-gray-900 bg-gray-900 text-white' : 'border-gray-300'"
                    @click="categoryId = c.id">
                    {{ c.name }}
                </button>
            </div>

            <div class="flex gap-2">
                <InputText v-model="emailInput" placeholder="Friend's email" class="flex-1" @keyup.enter="addEmail" />
                <Button label="Add" severity="secondary" @click="addEmail" />
            </div>
            <div class="flex flex-wrap gap-2">
                <span v-for="e in emails" :key="e"
                    class="flex items-center gap-1 rounded-full bg-gray-100 px-3 py-1 text-sm">
                    {{ e }}
                    <button type="button" @click="removeEmail(e)"><i class="pi pi-times text-xs"></i></button>
                </span>
            </div>

            <p v-if="emails.length && total" class="text-sm text-gray-500">
                Split between {{ emails.length + 1 }} people (including you). Each friend pays about {{ money(eachPays)
                }}.
            </p>
            <Button label="Create split" severity="contrast" :loading="saving" @click="submit" />
        </div>
    </Dialog>
</template>