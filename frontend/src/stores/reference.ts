import { defineStore } from 'pinia'
import { ref } from 'vue'
import http from '../api/http'

export const useReferenceStore = defineStore('reference', () => {
  const categories = ref<{ id: number; name: string }[]>([])
  const merchants = ref<{ id: number; businessName: string }[]>([])

  async function load() {
    if (categories.value.length) return
    const [c, m] = await Promise.all([http.get('/categories'), http.get('/merchants')])
    categories.value = c.data
    merchants.value = m.data
  }

  return { categories, merchants, load }
})