<script setup lang="ts">
defineProps<{ icon?: string; title: string; text?: string }>()
</script>

<template>
    <div class="flex flex-col items-center gap-2 py-10 text-center">
        <div class="flex h-12 w-12 items-center justify-center rounded-full bg-gray-100 text-gray-500">
            <i :class="icon ?? 'pi pi-inbox'" class="text-xl"></i>
        </div>
        <p class="font-medium">{{ title }}</p>
        <p v-if="text" class="text-sm text-gray-500">{{ text }}</p>
        <slot />
    </div>
</template>