import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import http from '../api/http';

export type Role = 'USER' | 'MERCHANT' | 'MANAGER'
interface Me { name: string; role: Role }

export const useAuthStore = defineStore('auth', () => {

    const token = ref<string | null>(localStorage.getItem('token'))
    const user = ref<Me | null>(null)
    const isLoggedIn = computed(() => !!token.value)

    async function login(email: string, password: string) {

        const { data } = await http.post('/auth/login', { email, password })
        token.value = data.token

        localStorage.setItem('token', data.token)

        user.value = { name: data.name, role: data.role }
    }


    async function register(payload: {

        name: string; email: string; password: string; role: Role; bankId: number; businessName?: string
    }) {

        await http.post('/auth/register', payload)

    }

    async function loadMe() {

        if (!token.value) return
        try {

            const { data } = await http.get('/me')
            user.value = { name: data.name, role: data.role }

        } catch (e: any) {
            
            if (e.response?.status === 401) logout()
        }
    }

    function logout() {
        token.value = null
        user.value = null
        localStorage.removeItem('token')
    }

    return { token, user, isLoggedIn, login, register, loadMe, logout }

})