import { createRouter, createWebHistory } from 'vue-router'
import AdminPage from '@/pages/AdminPage.vue'
import BookingsPage from '@/pages/BookingsPage.vue'

export const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', redirect: '/admin' },
    { path: '/admin', component: AdminPage },
    { path: '/bookings', component: BookingsPage },
    { path: '/:pathMatch(.*)*', redirect: '/admin' },
  ],
})
