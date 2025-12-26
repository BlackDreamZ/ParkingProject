<template>
  <el-container class="app">
    <el-header class="app__header">
      <div class="app__brand">Parking Admin</div>

      <el-menu mode="horizontal" :default-active="activePath" class="app__menu">
        <el-menu-item index="/admin" @click="go('/admin')">Справочники</el-menu-item>
        <el-menu-item index="/bookings" @click="go('/bookings')">Бронирования</el-menu-item>
      </el-menu>
    </el-header>

    <el-main class="app__main">
      <router-view />
    </el-main>
  </el-container>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()

const activePath = computed(() => (route.path.startsWith('/bookings') ? '/bookings' : '/admin'))

function go(path: string) {
  router.push(path)
}
</script>

<style scoped>
.app {
  min-height: 100vh;
}

.app__header {
  display: flex;
  align-items: center;
  gap: 16px;
  border-bottom: 1px solid var(--el-border-color);
}

.app__brand {
  font-weight: 700;
  font-size: 18px;
  white-space: nowrap;
}

.app__menu {
  flex: 1;
  border-bottom: none;
}

.app__main {
  padding: 16px;
}
</style>
