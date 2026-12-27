<script setup lang="ts">
defineProps<{
  label: string
  value: string
  sub?: string
  icon?: string
  tone?: 'teal' | 'rose' | 'indigo'
}>()

const tones = {
  teal: 'bg-teal-50 text-teal-600',
  rose: 'bg-rose-50 text-rose-600',
  indigo: 'bg-indigo-50 text-indigo-600',
}
</script>

<template>
  <div class="overflow-hidden rounded-xl border border-gray-200 bg-white">
    <div class="border-b border-gray-200 bg-gray-50 px-4 py-2 text-sm text-gray-600">{{ label }}</div>
    <div class="flex items-center justify-between gap-3 px-4 py-4">
      <div>
        <p class="text-3xl font-semibold tabular-nums">{{ value }}</p>
        <p v-if="sub" class="mt-1 text-sm text-gray-500">{{ sub }}</p>
      </div>
      <div v-if="icon" :class="['flex h-10 w-10 items-center justify-center rounded-lg', tones[tone ?? 'teal']]">
        <i :class="icon"></i>
      </div>
    </div>
  </div>
</template>