<template>
  <div class="auth-wrap">
    <div class="auth-card">
      <div class="logo">💬</div>
      <h2>社群媒體平台</h2>
      <p class="subtitle">建立你的帳號</p>
      <p class="err" v-if="error">{{ error }}</p>
      <form @submit.prevent="handleRegister">
        <label>使用者名稱</label>
        <input v-model="form.userName" placeholder="請輸入名稱" required />

        <label>手機號碼</label>
        <input v-model="form.phone" placeholder="09xxxxxxxx" required />

        <label>Email（選填）</label>
        <input v-model="form.email" type="email" placeholder="your@email.com" />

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
.auth-wrap {
  min-height: 100vh; display: flex; justify-content: center; align-items: center;
  background: linear-gradient(135deg, #e3f0ff 0%, #f0f2f5 100%); padding: 24px 16px;
}
.auth-card {
  background: white; border-radius: 16px; padding: 40px 36px;
  width: 100%; max-width: 420px; box-shadow: 0 4px 24px rgba(0,0,0,0.1);
}
.logo { font-size: 2.5rem; text-align: center; margin-bottom: 8px; }
h2 { text-align: center; color: #1877f2; font-size: 1.4rem; margin-bottom: 4px; }
.subtitle { text-align: center; color: #888; font-size: 0.9rem; margin-bottom: 24px; }
label { display: block; margin: 14px 0 5px; font-size: 0.88rem; font-weight: 600; color: #444; }
input, textarea {
  width: 100%; padding: 11px 14px; border: 1px solid #e0e0e0;
  border-radius: 8px; font-size: 0.95rem; transition: border-color 0.2s;
}
input:focus, textarea:focus { outline: none; border-color: #1877f2; box-shadow: 0 0 0 3px rgba(24,119,242,0.1); }
textarea { height: 80px; resize: vertical; }
button {
  margin-top: 24px; width: 100%; padding: 13px;
  background: #1877f2; color: white; border: none;
  border-radius: 8px; font-size: 1rem; font-weight: 600; cursor: pointer;
  transition: background 0.2s;
}
button:hover:not(:disabled) { background: #1565c0; }
button:disabled { opacity: 0.55; cursor: not-allowed; }
.err { color: #e53935; margin-bottom: 8px; font-size: 0.88rem; background: #fdecea; padding: 8px 12px; border-radius: 6px; }
.switch { text-align: center; margin-top: 20px; font-size: 0.9rem; color: #666; }
.switch a { color: #1877f2; text-decoration: none; font-weight: 500; }
</style>
