<template>
  <div class="trade">
    <div class="trade-head">
      <div>
        <span class="eyebrow">BLACK MARKET / 暗区交易行</span>
        <h2>物资交易行</h2>
      </div>
      <div class="wallet">
        <span>买家账号</span><b>{{ buyer }}</b>
      </div>
    </div>

    <div class="trade-layout">
      <!-- 在售物资 -->
      <section class="market">
        <div class="section-head">
          <h3>在售物资</h3>
          <span>点击购买，扣除对应库存</span>
        </div>
        <div class="goods-grid">
          <article v-for="item in goods" :key="item.id" class="goods-card">
            <div class="goods-icon">{{ item.icon || '📦' }}</div>
            <div class="goods-name">{{ item.name }}</div>
            <div class="goods-meta">{{ item.category }} · {{ item.rarity }}</div>
            <div class="goods-price">₡ {{ formatPrice(item.price) }}</div>
            <div class="goods-stock">库存 {{ item.stock }}</div>
            <button type="button" class="buy-btn" :disabled="item.stock < 1 || buying === item.id"
                    @click="buy(item)">
              {{ buying === item.id ? '购买中…' : (item.stock < 1 ? '已售罄' : '购买') }}
            </button>
          </article>
        </div>
      </section>

      <!-- 我的订单 -->
      <aside class="orders">
        <div class="section-head">
          <h3>我的订单</h3>
        </div>
        <div v-if="orders.length === 0" class="order-empty">暂无购买记录</div>
        <div v-else class="order-list">
          <div v-for="order in orders" :key="order.id" class="order-item">
            <div class="order-top">
              <b>{{ order.itemName }}</b>
              <span class="order-total">₡ {{ formatPrice(order.totalPrice) }}</span>
            </div>
            <div class="order-bottom">
              <span>×{{ order.quantity }}</span>
              <span class="order-no">{{ order.orderNo }}</span>
            </div>
            <div class="order-time">{{ formatTime(order.createTime) }}</div>
          </div>
        </div>
      </aside>
    </div>

    <div class="toast" :class="{ show: toastShow }">{{ toastMsg }}</div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import { loadSession } from '../api/auth'
import { fetchItems, buyItem, fetchOrders, formatPrice } from '../api/catalog'

const session = loadSession() || { username: '玩家' }
const buyer = session.username
const goods = ref([])
const orders = ref([])
const buying = ref(null)
const toastMsg = ref('')
const toastShow = ref(false)
let toastTimer = null

function notify(msg) {
  toastMsg.value = msg
  toastShow.value = true
  clearTimeout(toastTimer)
  toastTimer = setTimeout(() => { toastShow.value = false }, 2200)
}
function formatTime(t) {
  if (!t) return ''
  return new Date(t).toLocaleString('zh-CN', { month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' })
}
async function loadGoods() {
  const data = await fetchItems({ page: 1, size: 12 })
  goods.value = data.list
}
async function loadOrders() {
  try {
    orders.value = await fetchOrders(50)
  } catch (e) {
    notify(e.message || '订单加载失败')
  }
}
async function buy(item) {
  buying.value = item.id
  try {
    const order = await buyItem(item.id, 1)
    notify(`购买成功：${order.itemName}`)
    await Promise.all([loadGoods(), loadOrders()])
  } catch (e) {
    notify(e.message || '购买失败，请重试')
  } finally {
    buying.value = null
  }
}
onMounted(() => { loadGoods(); loadOrders() })
onBeforeUnmount(() => clearTimeout(toastTimer))
</script>

<style scoped>
.trade{padding-top:6px}
.trade-head{display:flex;align-items:flex-end;justify-content:space-between;gap:20px;margin-bottom:24px;
  padding-bottom:18px;border-bottom:1px solid var(--line)}
.trade-head h2{font-size:22px;letter-spacing:3px;margin-top:8px}
.wallet{text-align:right;font-size:12px;color:var(--muted)}
.wallet b{display:block;color:var(--accent2);font-size:15px;margin-top:4px}
.trade-layout{display:grid;grid-template-columns:1fr 300px;gap:24px;align-items:start}
.section-head{display:flex;align-items:baseline;justify-content:space-between;margin-bottom:14px;gap:10px}
.section-head h3{font-size:15px;letter-spacing:2px;padding-left:12px;position:relative}
.section-head h3::before{content:"";position:absolute;left:0;top:3px;bottom:3px;width:3px;background:var(--accent)}
.section-head span{font-size:11px;color:var(--muted)}
.goods-grid{display:grid;grid-template-columns:repeat(auto-fill,minmax(150px,1fr));gap:12px}
.goods-card{padding:18px 12px 14px;text-align:center;background:var(--panel);border:1px solid var(--line);
  clip-path:polygon(0 0,calc(100% - 10px) 0,100% 10px,100% 100%,10px 100%,0 calc(100% - 10px));transition:.2s}
.goods-card:hover{border-color:rgba(255,107,26,.5);transform:translateY(-2px)}
.goods-icon{font-size:30px}
.goods-name{font-size:12px;font-weight:700;margin-top:8px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis}
.goods-meta{font-size:10px;color:var(--muted);margin-top:4px}
.goods-price{font-size:14px;color:var(--accent2);font-weight:800;margin-top:10px;font-family:Consolas,monospace}
.goods-stock{font-size:10px;color:var(--muted);margin-top:3px}
.buy-btn{width:100%;margin-top:12px;padding:8px;border:0;cursor:pointer;font-family:inherit;font-size:12px;
  font-weight:800;letter-spacing:1px;color:#1b120a;background:linear-gradient(100deg,var(--accent),var(--accent2));
  clip-path:polygon(0 0,calc(100% - 8px) 0,100% 8px,100% 100%,8px 100%,0 calc(100% - 8px));transition:.2s}
.buy-btn:hover:not(:disabled){filter:brightness(1.12)}
.buy-btn:disabled{opacity:.45;cursor:not-allowed;background:#555}
.orders{background:var(--panel);border:1px solid var(--line);padding:16px;position:sticky;top:96px}
.order-empty{padding:30px 0;text-align:center;color:var(--muted);font-size:12px}
.order-list{max-height:560px;overflow-y:auto}
.order-item{padding:12px 0;border-bottom:1px solid rgba(255,255,255,.06)}
.order-item:last-child{border-bottom:0}
.order-top{display:flex;justify-content:space-between;gap:8px;font-size:12px}
.order-top b{white-space:nowrap;overflow:hidden;text-overflow:ellipsis}
.order-total{color:var(--accent2);font-family:Consolas,monospace;flex:none}
.order-bottom{display:flex;justify-content:space-between;margin-top:6px;font-size:11px;color:var(--muted)}
.order-no{font-family:Consolas,monospace;font-size:10px}
.order-time{font-size:10px;color:#5c6367;margin-top:4px}
@media(max-width:900px){.trade-layout{grid-template-columns:1fr}.orders{position:static}}
</style>
