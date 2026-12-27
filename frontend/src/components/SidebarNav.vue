<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { useWalletStore } from '../stores/wallet'
import { money, initials } from '../utils/format'

const emit = defineEmits<{ navigate: [] }>()

const auth = useAuthStore()
const wallet = useWalletStore()
const route = useRoute()
const router = useRouter()

const links = computed(() => {
    switch (auth.user?.role) {
        case 'USER':
            return [
                { to: '/dashboard', label: 'Dashboard', icon: 'pi pi-home' },
                { to: '/pay', label: 'Send or pay', icon: 'pi pi-send' },
                { to: '/transactions', label: 'Transactions', icon: 'pi pi-list' },
                { to: '/expenses', label: 'Expenses', icon: 'pi pi-chart-pie' },
                { to: '/split', label: 'Split Expenses', icon: 'pi pi-user' },
            ]
        case 'MERCHANT':
            return [
                { to: '/dashboard', label: 'Dashboard', icon: 'pi pi-home' },
                { to: '/merchant', label: 'Received payments', icon: 'pi pi-inbox' },
                { to: '/sales', label: 'Sales Analytics', icon: 'pi pi-chart-line' },
            ]
        case 'MANAGER':
            return [{ to: '/manager', label: 'Bank dashboard', icon: 'pi pi-chart-bar' }]
        default:
            return []
    }
})

function logout() {
    auth.logout()
    router.push('/login')
}
</script>

<template>
    <div class="flex h-full flex-col gap-6 p-4">
        <div class="flex items-center gap-2 px-2 text-lg font-semibold">
            <span class="flex h-8 w-8 items-center justify-center rounded-lg bg-teal-600 text-white">
                <i class="pi pi-wallet"></i>
            </span>
            Digital Wallet
        </div>

        <div v-if="auth.user?.role !== 'MANAGER'" class="rounded-xl border border-gray-200 bg-white p-3">
            <p class="text-xs text-gray-500">Balance</p>
            <p class="text-xl font-semibold tabular-nums">
                {{ wallet.balance === null ? '...' : money(wallet.balance) }}
            </p>
        </div>

        <nav class="flex flex-col gap-1">
            <RouterLink v-for="l in links" :key="l.to" :to="l.to" @click="emit('navigate')"
                class="flex items-center gap-3 rounded-lg border px-3 py-2 text-sm" :class="route.path === l.to
                    ? 'border-gray-200 bg-white font-medium text-gray-900 shadow-sm'
                    : 'border-transparent text-gray-600 hover:bg-white'">
                <i :class="l.icon"></i>{{ l.label }}
            </RouterLink>
        </nav>

        <div class="mt-auto flex items-center gap-3 border-t border-gray-200 pt-4">
            <div
                class="flex h-9 w-9 items-center justify-center rounded-full bg-teal-100 text-sm font-medium text-teal-700">
                {{ initials(auth.user?.name ?? '') }}
            </div>
            <div class="min-w-0 flex-1">
                <p class="truncate text-sm font-medium">{{ auth.user?.name }}</p>
                <p class="text-xs text-gray-500">{{ auth.user?.role }}</p>
            </div>
            <button class="text-gray-500 hover:text-gray-900" title="Logout" @click="logout">
                <i class="pi pi-sign-out"></i>
            </button>
        </div>
    </div>
</template>