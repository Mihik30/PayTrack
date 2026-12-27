import { ref } from 'vue'
import http from '../api/http'
import { useWalletStore } from '../stores/wallet'

export interface Share {

    id: number; userName: string;
    userEmail: string; amount: number;
    status: 'PENDING' | 'PAID'

}


export interface Split {

    id: number; title: string; totalAmount: number; category: string
    createdAt: string | null; collected: number; shares: Share[]
}

export interface Owed {

    shareId: number; title: string; creatorName: string; category: string
    amount: number; status: 'PENDING' | 'PAID'; createdAt: string
}

export function useSplits() {

    const wallet = useWalletStore()
    const created = ref<Split[]>([])
    const owed = ref<Owed[]>([])
    const loading = ref(true)
    const error = ref('')
    const keys: Record<number, string> = {} 

    async function load() {

        error.value = ''

        try {

            const { data } = await http.get('/splits')
            created.value = data.created
            owed.value = data.owed

        } catch {
            error.value = 'Could not load your splits'
        } finally {
            loading.value = false
        }
    }

    async function create(payload: { title: string; totalAmount: number; categoryId: number; emails: string[] }) {
        await http.post('/splits', payload)
        await load()
    }

    async function pay(shareId: number) {
        
        keys[shareId] ??= crypto.randomUUID()
        await http.post(`/splits/shares/${shareId}/pay`, null, { headers: { 'Idempotency-Key': keys[shareId] } })
        delete keys[shareId]
        await Promise.all([load(), wallet.loadBalance()])
    }

    return { created, owed, loading, error, load, create, pay }
}