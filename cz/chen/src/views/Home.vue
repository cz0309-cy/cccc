<template>
  <div class="page-home">
    <div class="bg"></div>
    <div class="deco ring ring-right"></div>
    <div class="deco ring ring-left"></div>
    <div class="deco word">OPERATION</div>

    <!-- 顶部导航栏 -->
    <header class="nav">
      <div class="brand">
        <svg viewBox="0 0 48 48" aria-hidden="true">
          <path d="M24 2 44 12v20L24 46 4 32V12Z" fill="none" stroke="#ff6b1a" stroke-width="2"/>
          <path d="M14 30 30 14M18 34l16-16" stroke="#ff6b1a" stroke-width="2.5" stroke-linecap="square"/>
          <path d="M4 12 24 22 44 12" fill="none" stroke="#ffb454" stroke-width="1.4" opacity=".7"/>
        </svg>
        <div><b>暗区突围</b><small>ARENA BREAKOUT</small></div>
      </div>

      <nav class="nav-links">
        <a v-for="n in navItems" :key="n.key" href="#"
           :class="{ active: activeNav === n.key }"
           @click.prevent="onNav(n.key)">{{ n.label }}</a>
      </nav>

      <div class="nav-user">
        <span class="status-dot" :class="{ demo: session.demo }"></span>
        <div class="nav-user-info">
          <b>{{ session.username }}</b>
          <small>{{ session.demo ? '演示模式' : '在线' }}</small>
        </div>
        <button class="logout" type="button" @click="logout">退出</button>
      </div>
    </header>

    <main class="home-main">
      <!-- 管理员：物资管理面板 -->
      <ItemManager v-if="activeNav === 'manage'" :key="manageKey" @close="activeNav = 'home'" @changed="reload" />
      <!-- 交易行 -->
      <TradeView v-else-if="activeNav === 'market'" />
      <!-- 排行榜 -->
      <RankingView v-else-if="activeNav === 'rank'" />

      <template v-else>
      <!-- 欢迎横幅 + 搜索栏 -->
      <section class="hero">
        <div class="hero-copy">
          <span class="eyebrow">TACTICAL SUPPLY DATABASE / 战术物资库</span>
          <h1>欢迎回来，<em>{{ session.username }}</em></h1>
          <p>{{ session.demo ? '后端未连接 · 当前展示本地演示数据' : '身份已验证 · 物资数据库已同步' }}</p>
        </div>
        <div class="hero-stats">
          <div><b>{{ stats.total }}</b><span>物资总数</span></div>
          <div><b>{{ stats.hot }}</b><span>热门物资</span></div>
          <div><b>{{ stats.categories }}</b><span>物资分类</span></div>
        </div>
      </section>

      <!-- 搜索栏 -->
      <section class="search-bar">
        <svg class="search-icon" viewBox="0 0 24 24" aria-hidden="true">
          <circle cx="10.5" cy="10.5" r="6.5"/><path d="m15.5 15.5 5 5"/>
        </svg>
        <input v-model="keyword" type="text" placeholder="搜索物资名称、描述或分类…"
               @keyup.enter="doSearch">
        <button v-if="keyword" class="clear-btn" type="button" @click="clearSearch" title="清除">✕</button>
        <button class="search-btn" type="button" @click="doSearch">搜索</button>
      </section>

      <!-- 分类筛选 + 热门开关 -->
      <section class="filter-row">
        <div class="chips">
          <button v-for="c in categories" :key="c" type="button" class="chip"
                  :class="{ active: activeCategory === c }"
                  @click="selectCategory(c)">{{ c }}</button>
        </div>
        <div class="filter-actions">
          <label class="hot-toggle">
            <input type="checkbox" v-model="onlyHot" @change="reload">
            <span></span> 只看热门
          </label>
          <div class="sort-row">
            <label>排序</label>
            <select v-model="sortBy" @change="reload">
              <option value="">综合推荐</option>
              <option value="price">价格</option>
              <option value="name">名称</option>
              <option value="hot">热度</option>
            </select>
            <button type="button" class="sort-dir" @click="toggleSortOrder" :title="sortOrder === 'desc' ? '当前降序' : '当前升序'">
              {{ sortOrder === 'asc' ? '↑' : '↓' }}
            </button>
          </div>
        </div>
      </section>

      <!-- 物资卡片网格 -->
      <section class="grid-section">
        <div class="section-head">
          <h2>{{ sectionTitle }}</h2>
          <span v-if="!loading">共 {{ result.total }} 件物资</span>
        </div>

        <div v-if="loading" class="state-box">正在加载物资数据…</div>

        <div v-else-if="result.list.length === 0" class="state-box">
          <p>没有找到匹配的物资</p>
          <button class="reset-btn" type="button" @click="resetFilters">重置筛选</button>
        </div>

        <div v-else class="item-grid">
          <article v-for="item in result.list" :key="item.id" class="item-card"
                   :class="'r-' + rarityKey(item.rarity)">
            <div v-if="item.hot === 1" class="hot-badge">HOT</div>
            <div class="item-icon">{{ item.icon || '📦' }}</div>
            <div class="item-rarity">{{ item.rarity }}</div>
            <h3>{{ item.name }}</h3>
            <p class="item-desc">{{ item.description }}</p>
            <div class="item-meta">
              <span class="price">₡ {{ formatPrice(item.price) }}</span>
              <span class="stock">库存 {{ item.stock }}</span>
            </div>
          </article>
        </div>
      </section>

      <!-- 分页 -->
      <section v-if="result.total > pageSize" class="pager">
        <button type="button" :disabled="page <= 1" @click="goPage(page - 1)">上一页</button>
        <span>{{ page }} / {{ totalPages }}</span>
        <button type="button" :disabled="page >= totalPages" @click="goPage(page + 1)">下一页</button>
      </section>
      </template>
    </main>

    <div class="legal">© 2026 暗区突围 · 本页面为演示作品　<span>16+</span></div>

    <div class="toast" :class="{ show: toastShow }">{{ toastMsg }}</div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { loadSession, clearSession } from '../api/auth'
import { fetchItems, fetchCategories, formatPrice } from '../api/catalog'
import ItemManager from './ItemManager.vue'
import TradeView from './TradeView.vue'
import RankingView from './RankingView.vue'

const router = useRouter()
const session = loadSession() || { username: '玩家', token: '', demo: true, loginAt: Date.now() }
const isAdmin = computed(() => session.role === 'ADMIN')

const navItems = computed(() => {
  const base = [
    { key: 'home', label: '作战大厅' },
    { key: 'supply', label: '物资库' },
    { key: 'market', label: '交易行' },
    { key: 'rank', label: '排行榜' }
  ]
  if (isAdmin.value) base.push({ key: 'manage', label: '物资管理' })
  return base
})
const activeNav = ref('home')
const manageKey = ref(0) // 用于强制刷新管理面板

const keyword = ref('')
const activeCategory = ref('全部')
const onlyHot = ref(false)
const sortBy = ref('')
const sortOrder = ref('desc')
const categories = ref(['全部'])
const result = ref({ list: [], total: 0, page: 1, size: 12 })
const loading = ref(true)
const page = ref(1)
const pageSize = 12

const stats = ref({ total: 0, hot: 0, categories: 0 })
const toastMsg = ref('')
const toastShow = ref(false)
let toastTimer = null

const totalPages = computed(() => Math.max(1, Math.ceil(result.value.total / pageSize)))
const sectionTitle = computed(() => {
  if (keyword.value) return `搜索结果：“${keyword.value}”`
  if (activeCategory.value !== '全部') return `${activeCategory.value} · 物资列表`
  if (onlyHot.value) return '热门物资推荐'
  return '暗区物资库'
})

function rarityKey(rarity) {
  const map = { 普通: 'common', 精良: 'rare', 稀有: 'epic', 史诗: 'legendary', 传说: 'mythic' }
  return map[rarity] || 'common'
}

function notify(msg) {
  toastMsg.value = msg
  toastShow.value = true
  clearTimeout(toastTimer)
  toastTimer = setTimeout(() => { toastShow.value = false }, 2200)
}

async function reload() {
  loading.value = true
  page.value = 1
  const data = await fetchItems({
    keyword: keyword.value,
    category: activeCategory.value,
    hot: onlyHot.value ? 1 : 0,
    page: page.value,
    size: pageSize,
    sortBy: sortBy.value,
    sortOrder: sortOrder.value
  })
  result.value = data
  if (data.demo && !session.demo) session.demo = true
  loading.value = false
}

async function goPage(p) {
  if (p < 1 || p > totalPages.value) return
  page.value = p
  loading.value = true
  const data = await fetchItems({
    keyword: keyword.value,
    category: activeCategory.value,
    hot: onlyHot.value ? 1 : 0,
    page: p,
    size: pageSize,
    sortBy: sortBy.value,
    sortOrder: sortOrder.value
  })
  result.value = data
  loading.value = false
}

function toggleSortOrder() {
  sortOrder.value = sortOrder.value === 'asc' ? 'desc' : 'asc'
  reload()
}

function doSearch() {
  reload()
  notify(keyword.value ? `已搜索：${keyword.value}` : '已显示全部物资')
}

function clearSearch() {
  keyword.value = ''
  reload()
}

function selectCategory(c) {
  activeCategory.value = c
  reload()
}

function resetFilters() {
  keyword.value = ''
  activeCategory.value = '全部'
  onlyHot.value = false
  sortBy.value = ''
  sortOrder.value = 'desc'
  reload()
}

function onNav(key) {
  activeNav.value = key
  if (key === 'home') {
    resetFilters()
  } else if (key === 'manage') {
    manageKey.value++ // 重新挂载管理面板以刷新数据
  } else if (key === 'market' || key === 'rank') {
    // 交易行 / 排行榜视图由组件自行加载数据
  } else {
    reload()
  }
}

function logout() {
  clearSession()
  router.push('/login')
}

async function init() {
  const [cats] = await Promise.all([fetchCategories()])
  categories.value = cats.categories
  const [all, hot] = await Promise.all([
    fetchItems({ page: 1, size: 60 }),
    fetchItems({ hot: 1, page: 1, size: 60 })
  ])
  stats.value = {
    total: all.total || all.list.length,
    hot: hot.total || hot.list.length,
    categories: Math.max(0, cats.categories.length - 1)
  }
  await reload()
}

onMounted(init)
onBeforeUnmount(() => clearTimeout(toastTimer))
</script>
