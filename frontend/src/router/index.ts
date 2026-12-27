import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const router = createRouter({

    history: createWebHistory(),
    
    routes: [
        { path: '/', redirect: '/dashboard' },
        { 
            path: '/login', component: () => import('../views/LoginView.vue'), 
            meta: { guestOnly: true } 
        },
        { 
            path: '/register', component: () => import('../views/RegisterView.vue'), 
            meta: { guestOnly: true } 

        },
        { 
            path: '/dashboard', component: () => import('../views/DashBoardView.vue'), 
            meta: { requiresAuth: true } 
        
        },
        { 
            path: '/pay', component: () => import('../views/PayView.vue'), 
            meta: { requiresAuth: true }

        },
        { 
            path: '/transactions', component: () => import('../views/TransactionView.vue'), 
            meta: { requiresAuth: true }
            
        },
        {
            path: '/expenses', component: () => import('../views/ExpensesView.vue'),
            meta: { requiresAuth: true, roles: ['USER'] }
        },
        {
            path: '/merchant', component: () => import('../views/TransactionView.vue'),
            props: { title: 'Received payments', presetType: 'PAYMENT' },
            meta: { requiresAuth: true, roles: ['MERCHANT'] }
        },
        {
            path: '/manager', component: () => import('../views/ManagerView.vue'),
            meta: { requiresAuth: true, roles: ['MANAGER'] }
        },
        {
            path: '/split', component: () => import('../views/SplitView.vue'),
            meta: { requiresAuth: true, roles: ['USER'] }
        },
        {
            path: '/sales', component: () => import('../views/SalesView.vue'),
            meta: { requiresAuth: true, roles: ['MERCHANT'] }
        },
    ],
})

router.beforeEach(async (to) => {

    const auth = useAuthStore()
    
    if (auth.token && !auth.user) await auth.loadMe()
    if (to.meta.requiresAuth && !auth.isLoggedIn) return '/login'
    if (auth.user?.role === 'MANAGER' && to.path === '/dashboard') return '/manager'
    if (to.meta.guestOnly && auth.isLoggedIn) return '/dashboard'
})

export default router