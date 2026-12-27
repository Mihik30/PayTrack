import axios from "axios";

const http = axios.create({ baseURL: '/api' })

http.interceptors.request.use((config) => {
    const token = localStorage.getItem('token')
    if (token) config.headers.Authorization = `Bearer ${token}`
    return config
})

http.interceptors.response.use(
    (res) => res,
    (error) => {
        const url: string = error.config?.url ?? ''
        if (error.response?.status === 401 && !url.startsWith('/auth/')) {
            localStorage.removeItem('token')
            if (location.pathname !== '/login') location.href = '/login'
        }
        return Promise.reject(error)
    }
)

export default http