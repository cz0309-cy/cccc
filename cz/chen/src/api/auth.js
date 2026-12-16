// 认证接口封装
// 开发环境下 /api 由 Vite 代理到后端（默认 http://localhost:8081）
// 后端未启动时页面会自动降级为演示模式

const TIMEOUT = 4000

async function http(path, { method = 'POST', payload = null } = {}) {
  const controller = new AbortController()
  const timer = setTimeout(() => controller.abort(), TIMEOUT)
  try {
    const options = { method, signal: controller.signal, headers: {} }
    if (payload !== null) {
      options.headers['Content-Type'] = 'application/json'
      options.body = JSON.stringify(payload)
    }
    const res = await fetch(`/api/auth/${path}`, options)
    const text = await res.text()
    let data = {}
    try { data = text ? JSON.parse(text) : {} } catch { data = { message: text } }
    if (!res.ok) {
      const err = new Error(data.message || data.msg || `请求失败 (${res.status})`)
      err.status = res.status
      err.payload = data
      throw err
    }
    return data
  } finally {
    clearTimeout(timer)
  }
}

export function login(data) { return http('login', { payload: data }) }
export function register(data) { return http('register', { payload: data }) }
export function getCaptcha() { return http('captcha', { method: 'GET' }) }

// 后端连不上 / 超时 / 5xx 时视为不可用，交由页面降级为演示模式
export function isBackendUnavailable(err) {
  if (!err) return true
  if (err.name === 'AbortError' || err instanceof TypeError) return true
  return typeof err.status === 'number' && err.status >= 500
}

export function saveRememberedAccount(username) {
  if (username) localStorage.setItem('dzb_remembered', username)
  else localStorage.removeItem('dzb_remembered')
}
export function loadRememberedAccount() {
  return localStorage.getItem('dzb_remembered') || ''
}

// 登录会话（演示用，未做 JWT 校验）
const SESSION_KEY = 'dzb_session'
export function saveSession(username, token, demo = false, role = 'USER') {
  localStorage.setItem(SESSION_KEY, JSON.stringify({
    username, token, demo, role, loginAt: Date.now()
  }))
}
export function loadSession() {
  try {
    return JSON.parse(localStorage.getItem(SESSION_KEY) || '') || null
  } catch {
    return null
  }
}
export function clearSession() {
  localStorage.removeItem(SESSION_KEY)
}
