<script setup lang="ts">
defineProps<{ title: string }>()
</script>

<template>
    <div class="rounded-xl border border-gray-200 bg-white p-4">
        <div class="mb-3 flex items-center justify-between">
            <h2 class="font-medium">{{ title }}</h2>
            <slot name="actions" />
        </div>
        <slot />
    </div>
</template>