<template>
  <div class="auth-wrap">
    <div class="auth-card">
      <h2>登入</h2>
      <p class="err" v-if="error">{{ error }}</p>

      <!-- Step 1：帳號密碼 -->
      <form v-if="step === 1" @submit.prevent="handleLogin">
        <label>手機號碼</label>
        <input v-model="form.phone" placeholder="09xxxxxxxx" required />

        <label>密碼</label>
        <input v-model="form.password" type="password" placeholder="請輸入密碼" required />

        <button type="submit" :disabled="loading">{{ loading ? '驗證中...' : '下一步' }}</button>
      </form>

      <!-- Step 2：OTP 驗證碼 -->
      <form v-if="step === 2" @submit.prevent="handleVerifyOtp">
        <div class="otp-hint">
          <span>✉️</span>
          <p>驗證碼已寄至你的 Gmail，請在 5 分鐘內輸入</p>
        </div>

        <label>驗證碼</label>
        <input v-model="otpCode" placeholder="請輸入 6 位數驗證碼"
               maxlength="6" autocomplete="one-time-code" required />

        <button type="submit" :disabled="loading">{{ loading ? '驗證中...' : '確認登入' }}</button>
        <button type="button" class="btn-back" @click="step = 1; error = ''">← 重新輸入帳密</button>
      </form>

      <p class="switch" v-if="step === 1">
        還沒有帳號？<RouterLink to="/register">立即註冊</RouterLink>
      </p>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { login, verifyOtp } from '../api/api'

const router  = useRouter()
const step    = ref(1)
const loading = ref(false)
const error   = ref('')
const otpCode = ref('')
const form    = ref({ phone: '', password: '' })

async function handleLogin() {
  error.value = ''
  loading.value = true
  try {
    const res = await login(form.value)
    if (res.data.code === 202) {
      step.value = 2   // 進入 OTP 步驟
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

async function handleVerifyOtp() {
  error.value = ''
  loading.value = true
  try {
    const res = await verifyOtp({ phone: form.value.phone, otp: otpCode.value })
    if (res.data.code === 200) {
      sessionStorage.setItem('userId',   res.data.data.userId)
      sessionStorage.setItem('userName', res.data.data.userName)
      window.dispatchEvent(new Event('storage'))
      router.push('/')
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
input {
  width: 100%; padding: 10px; border: 1px solid #ddd;
  border-radius: 6px; font-size: 0.95rem;
}
button[type="submit"] {
  margin-top: 20px; width: 100%; padding: 12px;
  background: #1877f2; color: white; border: none;
  border-radius: 6px; font-size: 1rem; cursor: pointer;
}
button[type="submit"]:hover:not(:disabled) { background: #1565c0; }
button[type="submit"]:disabled { opacity: 0.6; cursor: not-allowed; }
.btn-back {
  margin-top: 10px; width: 100%; padding: 10px;
  background: none; border: 1px solid #ddd; border-radius: 6px;
  color: #555; cursor: pointer; font-size: 0.9rem;
}
.btn-back:hover { background: #f5f5f5; }
.otp-hint {
  display: flex; align-items: flex-start; gap: 10px;
  background: #e8f4fd; border-radius: 6px; padding: 12px; margin-bottom: 8px;
}
.otp-hint span { font-size: 1.5rem; }
.otp-hint p { color: #1565c0; font-size: 0.9rem; line-height: 1.5; }
.err { color: #e53935; margin-bottom: 12px; font-size: 0.9rem; }
.switch { text-align: center; margin-top: 16px; font-size: 0.9rem; }
.switch a { color: #1877f2; text-decoration: none; }
</style>
