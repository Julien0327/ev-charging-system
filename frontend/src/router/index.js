import { createRouter, createWebHistory } from 'vue-router'
import AppLayout from '../components/AppLayout.vue'
import { getCurrentUser } from '../utils/auth'
import DashboardView from '../views/DashboardView.vue'
import LoginView from '../views/LoginView.vue'
import OrdersView from '../views/OrdersView.vue'
import PilesView from '../views/PilesView.vue'
import StationsView from '../views/StationsView.vue'

const routes = [
  {
    path: '/login',
    name: 'login',
    component: LoginView,
    meta: { public: true }
  },
  {
    path: '/',
    component: AppLayout,
    children: [
      {
        path: '',
        redirect: '/dashboard'
      },
      {
        path: 'dashboard',
        name: 'dashboard',
        component: DashboardView,
        meta: { title: '系统首页' }
      },
      {
        path: 'stations',
        name: 'stations',
        component: StationsView,
        meta: { title: '充电站管理' }
      },
      {
        path: 'piles',
        name: 'piles',
        component: PilesView,
        meta: { title: '充电桩管理' }
      },
      {
        path: 'orders',
        name: 'orders',
        component: OrdersView,
        meta: { title: '充电订单' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to) => {
  const loggedIn = getCurrentUser()
  if (!to.meta.public && !loggedIn) {
    return { name: 'login' }
  }
  if (to.name === 'login' && loggedIn) {
    return { name: 'dashboard' }
  }
  return true
})

export default router
