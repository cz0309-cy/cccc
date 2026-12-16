// 首页物资库接口封装
// 开发环境下 /api 由 Vite 代理到后端；后端不可用时返回本地演示数据降级

const TIMEOUT = 4000

async function http(path) {
  const controller = new AbortController()
  const timer = setTimeout(() => controller.abort(), TIMEOUT)
  try {
    const res = await fetch(`/api/items${path}`, { signal: controller.signal })
    const text = await res.text()
    let data = {}
    try { data = text ? JSON.parse(text) : {} } catch { data = { message: text } }
    if (!res.ok) throw new Error(data.message || `请求失败 (${res.status})`)
    return data
  } finally {
    clearTimeout(timer)
  }
}

// 本地演示数据（后端未启动时使用），字段与后端 GameItem 对齐
const FALLBACK_ITEMS = [
  { id: 1, name: 'M4A1突击步枪', category: '武器', rarity: '史诗', icon: '🔫', price: 152000, stock: 34, description: '全能型突击步枪，稳定性与杀伤力均衡，暗区常青树', hot: 1 },
  { id: 6, name: '6B43重型防弹衣', category: '防具', rarity: '史诗', icon: '🦺', price: 128000, stock: 19, description: '六级重型护甲，防护面积大，扛得住连续射击', hot: 1 },
  { id: 10, name: '7.62×39mm BT弹', category: '弹药', rarity: '史诗', icon: '🎯', price: 890, stock: 999, description: '高穿透弹药，破甲能力强，专治重甲目标', hot: 1 },
  { id: 14, name: '金条', category: '收藏品', rarity: '传说', icon: '🏆', price: 680000, stock: 3, description: '高价值收藏品，暗区硬通货，极其稀有', hot: 1 },
  { id: 8, name: '军用急救包', category: '医疗', rarity: '稀有', icon: '🩹', price: 12000, stock: 200, description: '恢复大量生命值，战地急救必备物资', hot: 1 },
  { id: 3, name: 'SVD狙击步枪', category: '武器', rarity: '传说', icon: '🎯', price: 320000, stock: 8, description: '半自动狙击步枪，远距离一击致命，稀世珍品', hot: 0 },
  { id: 13, name: '战术消音器', category: '配件', rarity: '史诗', icon: '🔧', price: 34000, stock: 22, description: '降低开火噪音与枪口焰，隐蔽作战利器', hot: 0 },
  { id: 7, name: 'Altyn战术头盔', category: '防具', rarity: '稀有', icon: '🪖', price: 45000, stock: 60, description: '全包裹头盔，面罩可有效抵挡破片与流弹', hot: 0 }
]

function fallbackList({ keyword = '', category = '', hot = 0 } = {}) {
  let list = FALLBACK_ITEMS.slice()
  if (hot === 1) list = list.filter(i => i.hot === 1)
  if (category && category !== '全部') list = list.filter(i => i.category === category)
  if (keyword) {
    const k = keyword.toLowerCase()
    list = list.filter(i =>
      (i.name + i.description + i.category).toLowerCase().includes(k))
  }
  return { list, total: list.length, page: 1, size: list.length, demo: true }
}

export async function fetchItems({ keyword = '', category = '', hot = 0, page = 1, size = 12, sortBy = '', sortOrder = '' } = {}) {
  try {
    const params = new URLSearchParams({ page: String(page), size: String(size) })
    if (keyword) params.set('keyword', keyword)
    if (category && category !== '全部') params.set('category', category)
    if (hot === 1) params.set('hot', '1')
    if (sortBy) params.set('sortBy', sortBy)
    if (sortOrder) params.set('sortOrder', sortOrder)
    const data = await http(`?${params.toString()}`)
    return { ...data.data, demo: false }
  } catch {
    // 本地降级也按 sortBy 简单排序
    let fallback = fallbackList({ keyword, category, hot })
    if (sortBy === 'price') {
      fallback.list.sort((a, b) => sortOrder === 'asc' ? a.price - b.price : b.price - a.price)
    } else if (sortBy === 'name') {
      fallback.list.sort((a, b) => sortOrder === 'asc' ? a.name.localeCompare(b.name) : b.name.localeCompare(a.name))
    }
    return fallback
  }
}

export async function fetchHot(limit = 6) {
  try {
    const data = await http(`/hot?limit=${limit}`)
    return { list: data.data || [], demo: false }
  } catch {
    return { list: FALLBACK_ITEMS.filter(i => i.hot === 1).slice(0, limit), demo: true }
  }
}

export async function fetchCategories() {
  try {
    const data = await http('/categories')
    return { categories: (data.data && data.data.categories) || ['全部'], demo: false }
  } catch {
    return { categories: ['全部', '武器', '防具', '医疗', '弹药', '配件', '收藏品'], demo: true }
  }
}

export function formatPrice(value) {
  return Number(value || 0).toLocaleString('zh-CN')
}

// ===== 管理接口（需管理员 JWT）=====
function authHeaders() {
  let token = ''
  try {
    const session = JSON.parse(localStorage.getItem('dzb_session') || '{}')
    token = session.token || ''
  } catch { /* ignore */ }
  return { 'Content-Type': 'application/json', 'Authorization': `Bearer ${token}` }
}

async function manageHttp(path, { method = 'GET', payload = null } = {}) {
  const options = { method, headers: authHeaders() }
  if (payload !== null) options.body = JSON.stringify(payload)
  const res = await fetch(`/api/items/manage${path}`, options)
  const text = await res.text()
  let data = {}
  try { data = text ? JSON.parse(text) : {} } catch { data = { message: text } }
  if (!res.ok) throw new Error(data.message || `请求失败 (${res.status})`)
  return data.data
}

export function fetchItem(id) { return manageHttp(`/${id}`) }
export function createItem(payload) { return manageHttp('', { method: 'POST', payload }) }
export function updateItem(id, payload) { return manageHttp(`/${id}`, { method: 'PUT', payload }) }
export function deleteItem(id) { return manageHttp(`/${id}`, { method: 'DELETE' }) }

// ===== 交易行接口（需登录 JWT，任意角色）=====
async function tradeHttp(path, { method = 'GET', payload = null } = {}) {
  const options = { method, headers: authHeaders() }
  if (payload !== null) options.body = JSON.stringify(payload)
  const res = await fetch(`/api/trade${path}`, options)
  const text = await res.text()
  let data = {}
  try { data = text ? JSON.parse(text) : {} } catch { data = { message: text } }
  if (!res.ok) throw new Error(data.message || `请求失败 (${res.status})`)
  return data.data
}

export function buyItem(itemId, quantity = 1) {
  return tradeHttp('/buy', { method: 'POST', payload: { itemId, quantity } })
}
export function fetchOrders(limit = 50) { return tradeHttp(`/orders?limit=${limit}`) }

// 排行榜（公开接口，带本地降级）
export async function fetchRanking(sortBy = 'price', limit = 10) {
  try {
    const data = await http(`/ranking?sortBy=${sortBy}&limit=${limit}`)
    return { list: data.data || [], demo: false }
  } catch {
    const list = FALLBACK_ITEMS.slice().sort((a, b) =>
      sortBy === 'hot' ? b.hot - a.hot || b.price - a.price : b.price - a.price).slice(0, limit)
    return { list, demo: true }
  }
}
