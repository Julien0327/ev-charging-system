<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { clearCurrentUser } from '../utils/auth'
import { getCurrentUser } from '../utils/auth'

const route = useRoute()
const router = useRouter()
const currentUser = getCurrentUser()

const menus = computed(() => {
  if (currentUser?.role === 'carOwner') {
    return [
      { label: '系统首页', path: '/dashboard' },
      { label: '充电订单', path: '/orders' }
    ]
  }

  return [
    { label: '系统首页', path: '/dashboard' },
    { label: '充电站管理', path: '/stations' },
    { label: '充电桩管理', path: '/piles' }
  ]
})

const pageTitle = computed(() => route.meta.title ?? '新能源汽车充电系统')

function logout() {
  clearCurrentUser()
  router.push('/login')
}
</script>

<template>
  <div class="layout-shell">
    <aside class="sidebar">
      <div class="brand">
        <div class="brand-mark">EV</div>
        <div>
          <h1>EV Charging System</h1>
          <p>新能源汽车充电系统</p>
        </div>
      </div>

      <nav class="menu">
        <router-link
          v-for="item in menus"
          :key="item.path"
          :to="item.path"
          class="menu-link"
        >
          {{ item.label }}
        </router-link>
      </nav>
    </aside>

    <div class="main-area">
      <header class="topbar">
        <div>
          <h2>{{ pageTitle }}</h2>
          <p>{{ currentUser?.role === 'carOwner' ? '当前登录身份：车主' : '当前登录身份：运营商' }}</p>
        </div>
        <button class="ghost-button" @click="logout">退出登录</button>
      </header>

      <main class="page-content">
        <router-view />
      </main>
    </div>
  </div>
</template>
