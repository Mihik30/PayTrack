<script setup lang="ts">
import { ref, computed } from 'vue'
import Button from 'primevue/button'
import Popover from 'primevue/popover'
import DatePicker from 'primevue/datepicker'

const from = defineModel<Date | null>('from')
const to = defineModel<Date | null>('to')
const emit = defineEmits<{ change: [] }>()

const pop = ref<InstanceType<typeof Popover>>()
const custom = ref<(Date | null)[] | null>(null)

const today = () => { const d = new Date(); d.setHours(0, 0, 0, 0); return d }
const addDays = (d: Date, n: number) => { const x = new Date(d); x.setDate(x.getDate() + n); return x }

const presets: { label: string; range: () => [Date | null, Date | null] }[] = [
    { label: 'Today', range: () => [today(), today()] },
    { label: 'Yesterday', range: () => [addDays(today(), -1), addDays(today(), -1)] },
    { label: 'This week', range: () => [addDays(today(), -((today().getDay() + 6) % 7)), today()] },
    { label: 'Last 7 days', range: () => [addDays(today(), -6), today()] },
    { label: 'Last 30 days', range: () => [addDays(today(), -29), today()] },
    { label: 'This month', range: () => [new Date(today().getFullYear(), today().getMonth(), 1), today()] },
    {
        label: 'Last month', range: () => [
            new Date(today().getFullYear(), today().getMonth() - 1, 1),
            new Date(today().getFullYear(), today().getMonth(), 0)]
    },
    { label: 'All time', range: () => [null, null] },
]

const short = (d: Date) => d.toLocaleDateString('en-IN', { day: 'numeric', month: 'short' })

const label = computed(() => {
    if (!from.value || !to.value) return 'All time'
    if (from.value.getTime() === to.value.getTime())
        return `${short(from.value)} ${to.value.getFullYear()}`
    return `${short(from.value)} – ${short(to.value)} ${to.value.getFullYear()}`
})

function choose(p: (typeof presets)[number]) {
    const [f, t] = p.range()
    from.value = f
    to.value = t
    pop.value?.hide()
    emit('change')
}

function pickCustom(value: Date | Date[] | (Date | null)[] | null | undefined) {
    if (Array.isArray(value) && value[0] && value[1]) {
        from.value = value[0]
        to.value = value[1]
        pop.value?.hide()
        emit('change')
    }
}

// the arrows move the whole range back or forward by its own length
function shift(direction: number) {
    if (!from.value || !to.value) return
    const days = Math.round((to.value.getTime() - from.value.getTime()) / 86400000) + 1
    from.value = addDays(from.value, direction * days)
    to.value = addDays(to.value, direction * days)
    emit('change')
}
</script>

<template>
    <div class="flex items-center gap-1">
        <Button icon="pi pi-chevron-left" text severity="secondary" size="small" @click="shift(-1)" />
        <Button :label="label" icon="pi pi-calendar" severity="secondary" outlined size="small"
            @click="pop?.toggle($event)" />
        <Button icon="pi pi-chevron-right" text severity="secondary" size="small" @click="shift(1)" />

        <Popover ref="pop">
            <div class="flex gap-4">
                <ul class="flex w-36 flex-col gap-1 text-sm">
                    <li v-for="p in presets" :key="p.label">
                        <button class="w-full rounded-md px-3 py-1.5 text-left hover:bg-gray-100" @click="choose(p)">
                            {{ p.label }}
                        </button>
                    </li>
                </ul>
                <DatePicker v-model="custom" selectionMode="range" inline @update:modelValue="pickCustom" />
            </div>
        </Popover>
    </div>
</template>
