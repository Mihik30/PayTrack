<script setup lang="ts">
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import Button from 'primevue/button'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const router = useRouter()

const links = computed(() => {
    switch (auth.user?.role) {
        case 'USER':
            return [
                { to: '/dashboard', label: 'Dashboard' },
                { to: '/pay', label: 'Send or pay' },
                { to: '/transactions', label: 'Transactions' },
                { to: '/expenses', label: 'Expenses' },
            ]
        case 'MERCHANT':
            return [
                { to: '/dashboard', label: 'Dashboard' },
                { to: '/merchant', label: 'Received payments' },
            ]
        case 'MANAGER':
            return [{ to: '/manager', label: 'Bank dashboard' }]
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
    <nav class="flex flex-wrap items-center gap-2 px-6 py-3 border-b border-gray-300">
        <span class="font-semibold mr-4">Digital Wallet</span>
        <RouterLink v-for="l in links" :key="l.to" :to="l.to" class="px-3 py-1 rounded-md hover:bg-gray-100"
            active-class="bg-gray-200 font-medium">
            {{ l.label }}
        </RouterLink>
        <span class="ml-auto text-sm opacity-70">{{ auth.user?.name }}</span>
        <Button label="Logout" severity="secondary" size="small" @click="logout" />
    </nav>
</template>