<template>
  <div id="app-wrapper">
    <nav v-if="userId">
      <span class="brand">社群媒體平台</span>
      <span class="username">{{ userName }}</span>
      <button class="btn-link" @click="handleLogout">登出</button>
    </nav>
    <RouterView />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { logout } from './api/api'

const router = useRouter()
const userId   = ref(sessionStorage.getItem('userId'))
const userName = ref(sessionStorage.getItem('userName'))

onMounted(() => {
  window.addEventListener('storage', () => {
    userId.value   = sessionStorage.getItem('userId')
    userName.value = sessionStorage.getItem('userName')
  })
})

async function handleLogout() {
  await logout()
  sessionStorage.clear()
  userId.value = null
  router.push('/login')
}
</script>

<style>
* { box-sizing: border-box; margin: 0; padding: 0; }
body { font-family: 'Segoe UI', sans-serif; background: #f0f2f5; color: #333; }
nav {
  display: flex; align-items: center; gap: 16px;
  background: #1877f2; color: white; padding: 12px 24px;
  position: sticky; top: 0; z-index: 10;
}
.brand  { font-size: 1.2rem; font-weight: bold; flex: 1; }
.btn-link { background: none; border: 1px solid white; color: white;
            padding: 4px 12px; border-radius: 4px; cursor: pointer; }
.btn-link:hover { background: rgba(255,255,255,0.15); }
</style>
