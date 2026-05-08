<template>
  <div id="app-wrapper">
    <nav v-if="userId">
      <span class="brand">💬 社群媒體平台</span>
      <div class="nav-user">
        <div class="nav-avatar">{{ userName?.charAt(0)?.toUpperCase() }}</div>
        <span class="username">{{ userName }}</span>
      </div>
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
const userId   = ref(localStorage.getItem('userId'))
const userName = ref(localStorage.getItem('userName'))

onMounted(() => {
  window.addEventListener('storage', () => {
    userId.value   = localStorage.getItem('userId')
    userName.value = localStorage.getItem('userName')
  })
})

async function handleLogout() {
  await logout()
  localStorage.clear()
  userId.value = null
  router.push('/login')
}
</script>

<style>
* { box-sizing: border-box; margin: 0; padding: 0; }
body { font-family: 'Segoe UI', sans-serif; background: #f0f2f5; color: #333; }
nav {
  display: flex; align-items: center; gap: 16px;
  background: #1877f2; color: white; padding: 14px 28px;
  position: sticky; top: 0; z-index: 10;
  box-shadow: 0 2px 8px rgba(0,0,0,0.15);
}
.brand { font-size: 1.15rem; font-weight: bold; flex: 1; letter-spacing: 0.3px; }
.nav-user { display: flex; align-items: center; gap: 8px; }
.nav-avatar {
  width: 30px; height: 30px; border-radius: 50%; background: rgba(255,255,255,0.3);
  display: flex; align-items: center; justify-content: center; font-weight: bold; font-size: 0.85rem;
}
.username { font-size: 0.9rem; }
.btn-link {
  background: none; border: 1px solid rgba(255,255,255,0.6); color: white;
  padding: 5px 14px; border-radius: 16px; cursor: pointer; font-size: 0.88rem;
  transition: background 0.2s;
}
.btn-link:hover { background: rgba(255,255,255,0.2); }
</style>
