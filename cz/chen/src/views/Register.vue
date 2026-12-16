<template>
  <div class="page-register">
    <div class="bg"></div>
    <div class="deco ring ring-left"></div>
    <div class="deco cross cross-right"></div>
    <div class="deco word">RECRUIT</div>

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
      <div class="card-head"><h1>注册账号</h1><span>REGISTER / 02</span></div>

      <form @submit.prevent="submit" novalidate>
        <div class="field" :class="{ 'has-err': errors.account }">
          <label for="account">账号</label>
          <div class="input-wrap">
            <svg viewBox="0 0 24 24"><circle cx="12" cy="8" r="3.6"/><path d="M4.5 20c.7-4 3.7-6 7.5-6s6.8 2 7.5 6"/></svg>
            <input id="account" v-model="account" type="text" placeholder="请输入账号"
                   autocomplete="username" @input="clearErr('account')">
          </div>
          <div class="err" v-if="errors.account">{{ errors.account }}</div>
        </div>

        <div class="field" :class="{ 'has-err': errors.password }">
          <label for="regPassword">密码</label>
          <div class="input-wrap">
            <svg viewBox="0 0 24 24"><rect x="4.5" y="10" width="15" height="10" rx="1.2"/><path d="M8 10V7a4 4 0 0 1 8 0v3"/></svg>
            <input id="regPassword" v-model="password" :type="showPassword ? 'text' : 'password'"
                   placeholder="6-20 位字母或数字" autocomplete="new-password" @input="clearErr('password')">
            <button class="eye" type="button" :class="{ active: showPassword }" :aria-label="showPassword ? '隐藏密码' : '显示密码'" @click="showPassword = !showPassword">
              <svg viewBox="0 0 24 24"><path d="M2.5 12S6 6.5 12 6.5 21.5 12 21.5 12 18 17.5 12 17.5 2.5 12 2.5 12Z"/><circle cx="12" cy="12" r="2.6"/></svg>
            </button>
          </div>
          <div class="err" v-if="errors.password">{{ errors.password }}</div>
        </div>

        <div class="field" :class="{ 'has-err': errors.confirm }">
          <label for="confirmPassword">确认密码</label>
          <div class="input-wrap">
            <svg viewBox="0 0 24 24"><rect x="4.5" y="10" width="15" height="10" rx="1.2"/><path d="M8 10V7a4 4 0 0 1 8 0v3"/></svg>
            <input id="confirmPassword" v-model="confirm" :type="showConfirm ? 'text' : 'password'"
                   placeholder="再次输入密码" autocomplete="new-password" @input="clearErr('confirm')">
            <button class="eye" type="button" :class="{ active: showConfirm }" :aria-label="showConfirm ? '隐藏密码' : '显示密码'" @click="showConfirm = !showConfirm">
              <svg viewBox="0 0 24 24"><path d="M2.5 12S6 6.5 12 6.5 21.5 12 21.5 12 18 17.5 12 17.5 2.5 12 2.5 12Z"/><circle cx="12" cy="12" r="2.6"/></svg>
            </button>
          </div>
          <div class="err" v-if="errors.confirm">{{ errors.confirm }}</div>
        </div>

        <div class="field" :class="{ 'has-err': errors.code }">
          <label for="code">验证码</label>
          <div class="input-wrap">
            <svg viewBox="0 0 24 24"><rect x="3" y="5" width="18" height="14" rx="2"/><path d="M8 10v4M12 10v4M16 10v4"/></svg>
            <input id="code" v-model="code" type="text" placeholder="请输入右侧图片验证码"
                   maxlength="5" autocomplete="off" @input="clearErr('code')">
            <img class="captcha-img" :src="captchaSrc" alt="点击刷新验证码" title="点击刷新" @click="refreshCaptcha">
          </div>
          <div class="err" v-if="errors.code">{{ errors.code }}</div>
        </div>

        <div class="agree-row">
          <input type="checkbox" id="agree" class="check" v-model="agree" @change="agreeErr = ''">
          <span>我已阅读并同意 <a href="#">《用户协议》</a> 与 <a href="#">《隐私政策》</a>，并确认已满 16 周岁。</span>
        </div>
        <div class="agree-err" v-if="agreeErr">{{ agreeErr }}</div>

        <button class="btn" type="submit" :disabled="loading">{{ loading ? '注册中…' : '注 册' }}</button>
      </form>

      <p class="foot">已有账号？<router-link to="/login">返回登录</router-link></p>
    </main>

    <div class="legal">© 2026 暗区突围 · 本页面为演示作品　<span>16+</span></div>
    <div class="toast" :class="{ show: toastShow }">{{ toastMsg }}</div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { register, getCaptcha, isBackendUnavailable } from '../api/auth'

const router = useRouter()
const account = ref('')
const password = ref('')
const confirm = ref('')
const code = ref('')
const agree = ref(false)
const showPassword = ref(false)
const showConfirm = ref(false)
const errors = ref({})
const agreeErr = ref('')
const loading = ref(false)
const toastMsg = ref('')
const toastShow = ref(false)
const captchaSrc = ref('')
const captchaAnswer = ref('')
const captchaId = ref('')
const useBackendCaptcha = ref(false)
let toastTimer = null

const CODE_CHARS = 'ABCDEFGHJKLMNPQRSTUVWXYZ23456789'

// 优先从后端获取图片验证码；后端未启动时降级为本地 canvas 生成
async function refreshCaptcha() {
  try {
    const res = await getCaptcha()
    if (res.code !== 0 || !res.data?.img || !res.data?.uuid) throw new Error('验证码接口返回异常')
    captchaSrc.value = res.data.img
    captchaId.value = res.data.uuid
    useBackendCaptcha.value = true
  } catch (e) {
    useBackendCaptcha.value = false
    captchaId.value = ''
    drawLocalCaptcha()
  }
}

// 本地降级验证码（canvas 转 PNG）
function drawLocalCaptcha() {
  let answer = ''
  for (let i = 0; i < 5; i++) answer += CODE_CHARS[Math.floor(Math.random() * CODE_CHARS.length)]
  captchaAnswer.value = answer

  const canvas = document.createElement('canvas')
  canvas.width = 118
  canvas.height = 38
  const ctx = canvas.getContext('2d')

  ctx.fillStyle = '#15191c'
  ctx.fillRect(0, 0, canvas.width, canvas.height)

  ctx.strokeStyle = 'rgba(255,255,255,.05)'
  ctx.lineWidth = 1
  for (let x = 0; x < canvas.width; x += 12) {
    ctx.beginPath(); ctx.moveTo(x, 0); ctx.lineTo(x, canvas.height); ctx.stroke()
  }
  for (let y = 0; y < canvas.height; y += 12) {
    ctx.beginPath(); ctx.moveTo(0, y); ctx.lineTo(canvas.width, y); ctx.stroke()
  }

  const palette = ['#ff6b1a', '#ffb454', '#e9ecea', '#b9c0c4']
  ctx.globalAlpha = .28
  for (let i = 0; i < 4; i++) {
    ctx.strokeStyle = palette[Math.floor(Math.random() * palette.length)]
    ctx.beginPath()
    ctx.moveTo(Math.random() * canvas.width, Math.random() * canvas.height)
    ctx.lineTo(Math.random() * canvas.width, Math.random() * canvas.height)
    ctx.stroke()
  }
  ctx.globalAlpha = 1

  ctx.font = 'bold 21px "Microsoft YaHei", Arial'
  ctx.textBaseline = 'middle'
  for (let i = 0; i < answer.length; i++) {
    ctx.save()
    ctx.translate(13 + i * 21, canvas.height / 2 + (Math.random() * 6 - 3))
    ctx.rotate((Math.random() * 30 - 15) * Math.PI / 180)
    ctx.fillStyle = palette[Math.floor(Math.random() * palette.length)]
    ctx.fillText(answer[i], 0, 0)
    ctx.restore()
  }

  ctx.fillStyle = 'rgba(255,255,255,.18)'
  for (let i = 0; i < 20; i++) {
    ctx.fillRect(Math.random() * canvas.width, Math.random() * canvas.height, 1.5, 1.5)
  }

  captchaSrc.value = canvas.toDataURL('image/png')
}

function notify(msg) {
  toastMsg.value = msg
  toastShow.value = true
  clearTimeout(toastTimer)
  toastTimer = setTimeout(() => { toastShow.value = false }, 2600)
}
function clearErr(key) { delete errors.value[key]; agreeErr.value = '' }

async function submit() {
  errors.value = {}
  agreeErr.value = ''
  const name = account.value.trim()
  if (!name) errors.value.account = '请输入账号'
  else if (name.length < 2 || name.length > 20) errors.value.account = '账号需为 2-20 个字符'
  if (password.value.length < 6 || password.value.length > 20) errors.value.password = '密码需为 6-20 位'
  if (confirm.value !== password.value) errors.value.confirm = '两次输入的密码不一致'
  if (!code.value.trim()) errors.value.code = '请输入验证码'
  else if (!useBackendCaptcha.value && code.value.trim().toUpperCase() !== captchaAnswer.value.toUpperCase()) {
    errors.value.code = '验证码不正确'
    code.value = ''
    refreshCaptcha()
  }
  if (!agree.value) agreeErr.value = '请先阅读并同意用户协议'
  if (Object.keys(errors.value).length || agreeErr.value) return

  loading.value = true
  try {
    const payload = {
      username: name,
      password: password.value,
      code: code.value.trim()
    }
    if (useBackendCaptcha.value) payload.captchaId = captchaId.value
    await register(payload)
    notify('注册成功，即将跳转登录页')
  } catch (e) {
    if (isBackendUnavailable(e)) {
      notify('演示模式：后端未连接，注册校验已跳过')
    } else {
      notify(e.message || '注册失败，请稍后重试')
      loading.value = false
      if (String(e.message).includes('验证码')) {
        code.value = ''
        refreshCaptcha()
      }
      return
    }
  }
  setTimeout(() => router.push('/login'), 1500)
}

onMounted(refreshCaptcha)
onBeforeUnmount(() => clearTimeout(toastTimer))
</script>
