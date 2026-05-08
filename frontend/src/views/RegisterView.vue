<template>
  <div class="auth-wrap">
    <div class="auth-card">
      <h2>註冊帳號</h2>
      <p class="err" v-if="error">{{ error }}</p>
      <form @submit.prevent="handleRegister">
        <label>使用者名稱</label>
        <input v-model="form.userName" placeholder="請輸入名稱" required />

        <label>手機號碼</label>
        <input v-model="form.phone" placeholder="09xxxxxxxx" required />

        <label>Email</label>
        <input v-model="form.email" type="email" placeholder="your@email.com" required />

        <label>密碼</label>
        <input v-model="form.password" type="password" placeholder="至少 8 個字元" required />

        <label>自我介紹（選填）</label>
        <textarea v-model="form.biography" placeholder="介紹一下自己..."></textarea>

        <button type="submit" :disabled="loading">{{ loading ? '處理中...' : '註冊' }}</button>
      </form>
      <p class="switch">已有帳號？<RouterLink to="/login">立即登入</RouterLink></p>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { register } from '../api/api'

const router = useRouter()
const loading = ref(false)
const error   = ref('')
const form    = ref({ userName: '', phone: '', email: '', password: '', biography: '' })

async function handleRegister() {
  error.value = ''
  loading.value = true
  try {
    const res = await register(form.value)
    if (res.data.code === 200) {
      router.push('/login')
    } else {
      error.value = res.data.message
    }
  } catch (e) {
    const status = e.response?.status ?? 'Network'
    const msg    = e.response?.data?.message || e.response?.data?.error || e.message
    console.error(`[${status}]`, msg, e)
    error.value  = msg || '發生未知錯誤，請稍後再試'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-wrap { display: flex; justify-content: center; padding: 60px 16px; }
.auth-card {
  background: white; border-radius: 8px; padding: 32px;
  width: 100%; max-width: 420px; box-shadow: 0 2px 12px rgba(0,0,0,0.1);
}
h2 { margin-bottom: 20px; color: #1877f2; }
label { display: block; margin: 12px 0 4px; font-size: 0.9rem; font-weight: 500; }
input, textarea {
  width: 100%; padding: 10px; border: 1px solid #ddd;
  border-radius: 6px; font-size: 0.95rem;
}
textarea { height: 80px; resize: vertical; }
button {
  margin-top: 20px; width: 100%; padding: 12px;
  background: #1877f2; color: white; border: none;
  border-radius: 6px; font-size: 1rem; cursor: pointer;
}
button:hover:not(:disabled) { background: #1565c0; }
button:disabled { opacity: 0.6; cursor: not-allowed; }
.err { color: #e53935; margin-bottom: 12px; font-size: 0.9rem; }
.switch { text-align: center; margin-top: 16px; font-size: 0.9rem; }
.switch a { color: #1877f2; text-decoration: none; }
</style>
