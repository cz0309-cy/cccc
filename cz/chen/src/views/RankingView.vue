<template>
  <div class="rank">
    <div class="rank-head">
      <div>
        <span class="eyebrow">HALL OF FAME / 暗区名人堂</span>
        <h2>物资排行榜</h2>
      </div>
      <div class="rank-tabs">
        <button type="button" :class="{ active: type === 'price' }" @click="switchType('price')">价格榜</button>
        <button type="button" :class="{ active: type === 'hot' }" @click="switchType('hot')">热度榜</button>
      </div>
    </div>

    <div v-if="loading" class="rank-state">正在加载榜单…</div>
    <template v-else-if="list.length">
      <!-- TOP 3 领奖台 -->
      <div class="podium">
        <div v-for="(item, idx) in podiumItems" :key="item.id" class="podium-slot"
             :class="'place-' + (idx + 1)">
          <div class="medal">{{ ['🥇','🥈','🥉'][idx] }}</div>
          <div class="podium-icon">{{ item.icon || '📦' }}</div>
          <div class="podium-name">{{ item.name }}</div>
          <div class="podium-value">{{ formatValue(item) }}</div>
        </div>
      </div>

      <!-- 完整榜单 -->
      <div class="rank-list">
        <div v-for="(item, idx) in list" :key="item.id" class="rank-row"
             :class="'r-' + rarityKey(item.rarity)">
          <span class="rank-no" :class="{ top: idx < 3 }">{{ String(idx + 1).padStart(2, '0') }}</span>
          <span class="rank-icon">{{ item.icon || '📦' }}</span>
          <div class="rank-info">
            <b>{{ item.name }}</b>
            <small>{{ item.category }} · {{ item.rarity }}</small>
          </div>
          <span class="rank-val">{{ formatValue(item) }}</span>
        </div>
      </div>
    </template>
    <div v-else class="rank-state">暂无排行数据</div>

    <p class="rank-foot">榜单基于后端物资库实时生成 · {{ type === 'price' ? '按参考价格降序' : '按热度与价格降序' }}</p>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import { fetchRanking, formatPrice } from '../api/catalog'

const type = ref('price')
const list = ref([])
const loading = ref(true)
const podiumItems = computed(() => list.value.slice(0, 3))

function rarityKey(rarity) {
  const map = { 普通: 'common', 精良: 'rare', 稀有: 'epic', 史诗: 'legendary', 传说: 'mythic' }
  return map[rarity] || 'common'
}
function formatValue(item) {
  return type.value === 'hot'
    ? (item.hot === 1 ? '🔥 热门' : '常规')
    : '₡ ' + formatPrice(item.price)
}
async function load() {
  loading.value = true
  const data = await fetchRanking(type.value, 10)
  list.value = data.list
  loading.value = false
}
function switchType(t) {
  if (type.value === t) return
  type.value = t
  load()
}
onMounted(load)
onBeforeUnmount(() => {})
</script>

<style scoped>
.rank{padding-top:6px}
.rank-head{display:flex;align-items:flex-end;justify-content:space-between;gap:20px;margin-bottom:24px;
  padding-bottom:18px;border-bottom:1px solid var(--line)}
.rank-head h2{font-size:22px;letter-spacing:3px;margin-top:8px}
.rank-tabs{display:flex;gap:8px}
.rank-tabs button{padding:9px 20px;background:rgba(255,255,255,.04);border:1px solid var(--line);
  color:var(--muted);font-family:inherit;font-size:12px;letter-spacing:1px;cursor:pointer;transition:.2s}
.rank-tabs button:hover{color:var(--txt)}
.rank-tabs button.active{color:#1b120a;background:linear-gradient(100deg,var(--accent),var(--accent2));
  border-color:transparent;font-weight:800}
.rank-state{padding:50px;text-align:center;color:var(--muted);border:1px dashed var(--line)}
/* 领奖台 */
.podium{display:grid;grid-template-columns:repeat(3,1fr);gap:14px;margin-bottom:28px;align-items:end}
.podium-slot{position:relative;text-align:center;padding:22px 12px 18px;
  background:linear-gradient(180deg,rgba(255,107,26,.08),rgba(18,22,25,.7));
  border:1px solid var(--line);transition:.2s}
.podium-slot.place-1{padding-top:34px;border-color:rgba(255,180,84,.5);
  background:linear-gradient(180deg,rgba(255,180,84,.14),rgba(18,22,25,.7))}
.podium-slot:hover{transform:translateY(-4px)}
.medal{position:absolute;top:8px;left:50%;transform:translateX(-50%);font-size:20px}
.podium-icon{font-size:40px;filter:drop-shadow(0 4px 12px rgba(0,0,0,.5))}
.podium-name{font-size:13px;font-weight:700;margin-top:10px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis}
.podium-value{font-size:12px;color:var(--accent2);font-weight:700;margin-top:6px}
.place-1 .podium-value{font-size:14px}
/* 榜单列表 */
.rank-list{border:1px solid var(--line);background:var(--panel)}
.rank-row{display:flex;align-items:center;gap:16px;padding:12px 18px;
  border-bottom:1px solid rgba(255,255,255,.05);transition:.15s}
.rank-row:last-child{border-bottom:0}
.rank-row:hover{background:rgba(255,107,26,.05)}
.rank-no{font-family:Consolas,Monaco,monospace;font-size:14px;color:var(--muted);width:28px;flex:none}
.rank-no.top{color:var(--accent2);font-weight:800}
.rank-icon{font-size:20px;width:28px;text-align:center;flex:none}
.rank-info{flex:1;min-width:0}
.rank-info b{display:block;font-size:13px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis}
.rank-info small{display:block;font-size:11px;color:var(--muted);margin-top:3px}
.rank-val{font-size:13px;color:var(--accent2);font-family:Consolas,Monaco,monospace;font-weight:700;flex:none}
.rank-foot{margin-top:16px;font-size:11px;color:var(--muted);letter-spacing:.5px}
@media(max-width:640px){.podium{grid-template-columns:1fr}.podium-slot{padding-top:40px!important}}
</style>
