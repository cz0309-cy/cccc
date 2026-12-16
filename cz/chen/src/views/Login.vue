<template>
  <div class="page-login">
    <div class="bg"></div>
    <div class="deco ring ring-right"></div>
    <div class="deco cross cross-left"></div>
    <div class="deco word">DARK ZONE</div>

    <header class="brand">
      <svg viewBox="0 0 48 48" aria-hidden="true">
        <path d="M24 2 44 12v20L24 46 4 32V12Z" fill="none" stroke="#ff6b1a" stroke-width="2"/>
        <path d="M14 30 30 14M18 34l16-16" stroke="#ff6b1a" stroke-width="2.5" stroke-linecap="square"/>
        <path d="M4 12 24 22 44 12" fill="none" stroke="#ffb454" stroke-width="1.4" opacity=".7"/>
      </svg>
      <div><b>暗区突围</b><small>ARENA BREAKOUT</small></div>
    </header>
    <nav class="top-links">
      <a href="#">官方网站</a><a href="#">客服支持</a><a href="#">用户协议</a>
    </nav>

    <main class="card">
      <div class="card-head"><h1>账号登录</h1><span>LOGIN / 01</span></div>
      <p class="sub">进入暗区，活着带出来。</p>

      <form @submit.prevent="submit" novalidate>
        <div class="field" :class="{ 'has-err': errors.username }">
          <label for="username">账号 / 手机号</label>
          <div class="input-wrap">
            <svg viewBox="0 0 24 24"><circle cx="12" cy="8" r="3.6"/><path d="M4.5 20c.7-4 3.7-6 7.5-6s6.8 2 7.5 6"/></svg>
            <input id="username" v-model="username" type="text" placeholder="请输入账号或手机号"
                   autocomplete="username" @input="clearErr('username')">
          </div>
          <div class="err" v-if="errors.username">{{ errors.username }}</div>
        </div>

        <div class="field" :class="{ 'has-err': errors.password }">
          <label for="password">登录密码</label>
          <div class="input-wrap">
            <svg viewBox="0 0 24 24"><rect x="4.5" y="10" width="15" height="10" rx="1.2"/><path d="M8 10V7a4 4 0 0 1 8 0v3"/></svg>
            <input id="password" v-model="password" :type="showPassword ? 'text' : 'password'"
                   placeholder="请输入密码" autocomplete="current-password" @input="clearErr('password')">
            <button class="eye" type="button" :class="{ active: showPassword }" :aria-label="showPassword ? '隐藏密码' : '显示密码'" @click="showPassword = !showPassword">
              <svg viewBox="0 0 24 24"><path d="M2.5 12S6 6.5 12 6.5 21.5 12 21.5 12 18 17.5 12 17.5 2.5 12 2.5 12Z"/><circle cx="12" cy="12" r="2.6"/></svg>
            </button>
          </div>
          <div class="err" v-if="errors.password">{{ errors.password }}</div>
        </div>

        <div class="row">
          <label class="check-tab"><input type="checkbox" v-model="remember">记住账号</label>
          <a href="#">忘记密码？</a>
        </div>

        <button class="btn" type="submit" :disabled="loading">{{ loading ? '登录中…' : '登 录' }}</button>
      </form>

      <div class="divider">其他登录方式</div>
      <div class="socials">
        <button type="button">QQ 登录</button>
        <button type="button">微信登录</button>
      </div>

      <p class="foot">还没有账号？<router-link to="/register">立即注册</router-link></p>
    </main>

    <div class="legal">© 2026 暗区突围 · 本页面为演示作品　<span>16+</span></div>
    <div class="toast" :class="{ show: toastShow }">{{ toastMsg }}</div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { login, isBackendUnavailable, saveRememberedAccount, loadRememberedAccount, saveSession } from '../api/auth'

const router = useRouter()

const username = ref('')
const password = ref('')
const remember = ref(true)
const showPassword = ref(false)
const errors = ref({})
const loading = ref(false)
const toastMsg = ref('')
const toastShow = ref(false)
let toastTimer = null

function notify(msg) {
  toastMsg.value = msg
  toastShow.value = true
  clearTimeout(toastTimer)
  toastTimer = setTimeout(() => { toastShow.value = false }, 2600)
}
function clearErr(key) { delete errors.value[key] }

async function submit() {
  errors.value = {}
  const name = username.value.trim()
  if (!name) errors.value.username = '请输入账号或手机号'
  if (!password.value) errors.value.password = '请输入密码'
  else if (password.value.length < 6) errors.value.password = '密码至少 6 位'
  if (Object.keys(errors.value).length) return

  loading.value = true
  try {
    const res = await login({ username: name, password: password.value })
    saveRememberedAccount(remember.value ? name : '')
    saveSession(name, res.data?.token || '', false, res.data?.role || 'USER')
    notify('登录成功，正在进入作战大厅')
    setTimeout(() => router.push('/home'), 600)
  } catch (e) {
    if (isBackendUnavailable(e)) {
      saveRememberedAccount(remember.value ? name : '')
      saveSession(name, 'demo-token', true)
      notify('演示模式：已进入作战大厅')
      setTimeout(() => router.push('/home'), 600)
    } else {
      notify(e.message || '登录失败，请稍后重试')
    }
  } finally {
    loading.value = false
  }
}

onMounted(() => { username.value = loadRememberedAccount() })
onBeforeUnmount(() => clearTimeout(toastTimer))
</script>
