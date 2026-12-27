import { defineStore } from "pinia";
import { ref } from "vue";
import http from "../api/http";



export const useWalletStore = defineStore('wallet', () => {
    const balance = ref<number | null>(null)

    async function loadBalance() {
        const { data } = await http.get('/wallet')
        balance.value = data.balance
    }


    async function addMoney(amount: number, key: string) {
        const { data } = await http.post('/wallet/add', { amount }, {
            headers: { 'Idempotency-Key': key },
        })
        balance.value = data.balance
    }

    async function transfer(payload: { receiverEmail: string; amount: number; categoryId: number }, key: string) {
        const { data } = await http.post('/transfers', payload, { headers: { 'Idempotency-Key': key } })
        balance.value = data.balance
    }

    async function pay(payload: { merchantId: number; amount: number; categoryId: number }, key: string) {
        const { data } = await http.post('/payments', payload, { headers: { 'Idempotency-Key': key } })
        balance.value = data.balance
    }

    return {
        balance,
        loadBalance,
        addMoney,
        transfer,
        pay

    }

})