<script setup lang="ts">
import { watch } from 'vue'
import SidebarNav from '../components/SidebarNav.vue'
import { useAuthStore } from '../stores/auth'
import { useWalletStore } from '../stores/wallet'

const auth = useAuthStore()
const wallet = useWalletStore()

// load only when not manager
watch(
    () => auth.user,
    (user) => {
        if (user && user.role !== 'MANAGER') wallet.loadBalance().catch(() => { })
    },
    { immediate: true }
)
</script>

<template>
    <div class="min-h-screen flex">
        <aside class="w-64 shrink-0 border-r border-gray-200 bg-gray-50">
            <div class="sticky top-0 h-screen">
                <SidebarNav />
            </div>
        </aside>

        <main class="min-w-0 flex-1">
            <div class="mx-auto max-w-6xl p-4 md:p-8">
                <slot />
            </div>
        </main>
    </div>
</template>