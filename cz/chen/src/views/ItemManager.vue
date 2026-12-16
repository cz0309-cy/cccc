<template>
  <div class="mgr">
    <div class="mgr-head">
      <div>
        <span class="eyebrow">ADMIN CONSOLE / 管理员控制台</span>
        <h2>物资管理</h2>
      </div>
      <button class="mgr-add" type="button" @click="openCreate">+ 新增物资</button>
    </div>

    <div v-if="loading" class="mgr-state">加载中…</div>
    <div v-else-if="items.length === 0" class="mgr-state">暂无物资数据</div>
    <div v-else class="mgr-table-wrap">
      <table class="mgr-table">
        <thead>
          <tr>
            <th>ID</th><th>图标</th><th>名称</th><th>分类</th><th>稀有度</th>
            <th>价格</th><th>库存</th><th>热门</th><th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in items" :key="item.id">
            <td class="mono">{{ item.id }}</td>
            <td class="ico">{{ item.icon || '📦' }}</td>
            <td>{{ item.name }}</td>
            <td>{{ item.category }}</td>
            <td><span class="rarity" :class="'r-' + rarityKey(item.rarity)">{{ item.rarity }}</span></td>
            <td class="mono">₡ {{ formatPrice(item.price) }}</td>
            <td class="mono">{{ item.stock }}</td>
            <td>{{ item.hot === 1 ? '★' : '—' }}</td>
            <td class="ops">
              <button type="button" @click="openEdit(item)">编辑</button>
              <button type="button" class="danger" @click="confirmDelete(item)">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <div class="mgr-foot">共 {{ items.length }} 件物资 · 数据来自后端数据库</div>

    <!-- 新增/编辑弹窗 -->
    <div v-if="dialog" class="modal-mask" @click.self="closeDialog">
      <div class="modal">
        <div class="modal-head">
          <h3>{{ editingId ? '编辑物资' : '新增物资' }}</h3>
          <button type="button" class="modal-x" @click="closeDialog">✕</button>
        </div>
        <div class="modal-body">
          <div class="form-grid">
            <label>名称 <b>*</b>
              <input v-model="form.name" type="text" placeholder="物资名称">
            </label>
            <label>分类 <b>*</b>
              <select v-model="form.category">
                <option value="">请选择</option>
                <option v-for="c in categoryOptions" :key="c" :value="c">{{ c }}</option>
              </select>
            </label>
            <label>稀有度
              <select v-model="form.rarity">
                <option v-for="r in rarityOptions" :key="r" :value="r">{{ r }}</option>
              </select>
            </label>
            <label>图标(emoji)
              <input v-model="form.icon" type="text" placeholder="如 🔫" maxlength="8">
            </label>
            <label>价格 <b>*</b>
              <input v-model.number="form.price" type="number" min="0" placeholder="0">
            </label>
            <label>库存
              <input v-model.number="form.stock" type="number" min="0" placeholder="0">
            </label>
            <label class="full">描述
              <input v-model="form.description" type="text" placeholder="一句话描述">
            </label>
            <label class="hot-check">
              <input type="checkbox" v-model="form.hot"> 设为热门物资
            </label>
          </div>
          <p v-if="formErr" class="form-err">{{ formErr }}</p>
        </div>
        <div class="modal-foot">
          <button type="button" class="btn-cancel" @click="closeDialog">取消</button>
          <button type="button" class="btn-save" :disabled="saving" @click="save">
            {{ saving ? '保存中…' : '保存' }}
          </button>
        </div>
      </div>
    </div>

    <!-- 删除确认 -->
    <div v-if="deleteTarget" class="modal-mask" @click.self="deleteTarget = null">
      <div class="modal confirm">
        <div class="modal-head"><h3>确认删除</h3></div>
        <div class="modal-body">确定要删除物资「{{ deleteTarget.name }}」吗？此操作不可撤销。</div>
        <div class="modal-foot">
          <button type="button" class="btn-cancel" @click="deleteTarget = null">取消</button>
          <button type="button" class="btn-save danger" @click="doDelete">确认删除</button>
        </div>
      </div>
    </div>

    <div class="toast" :class="{ show: toastShow }">{{ toastMsg }}</div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import { fetchItems, fetchItem, createItem, updateItem, deleteItem, formatPrice } from '../api/catalog'

const emit = defineEmits(['close', 'changed'])

const items = ref([])
const loading = ref(true)
const saving = ref(false)
const dialog = ref(false)
const editingId = ref(null)
const deleteTarget = ref(null)
const formErr = ref('')
const categoryOptions = ['武器', '防具', '医疗', '弹药', '配件', '收藏品']
const rarityOptions = ['普通', '精良', '稀有', '史诗', '传说']

const emptyForm = () => ({
  name: '', category: '', rarity: '普通', icon: '',
  price: 0, stock: 0, description: '', hot: false
})
const form = ref(emptyForm())

const toastMsg = ref('')
const toastShow = ref(false)
let toastTimer = null

function notify(msg) {
  toastMsg.value = msg
  toastShow.value = true
  clearTimeout(toastTimer)
  toastTimer = setTimeout(() => { toastShow.value = false }, 2200)
}

function rarityKey(rarity) {
  const map = { 普通: 'common', 精良: 'rare', 稀有: 'epic', 史诗: 'legendary', 传说: 'mythic' }
  return map[rarity] || 'common'
}

async function loadItems() {
  loading.value = true
  const data = await fetchItems({ page: 1, size: 60 })
  items.value = data.list || []
  loading.value = false
}

function openCreate() {
  editingId.value = null
  form.value = emptyForm()
  formErr.value = ''
  dialog.value = true
}

async function openEdit(item) {
  editingId.value = item.id
  const full = await fetchItem(item.id).catch(() => item)
  form.value = {
    name: full.name, category: full.category, rarity: full.rarity || '普通',
    icon: full.icon || '', price: full.price, stock: full.stock || 0,
    description: full.description || '', hot: full.hot === 1
  }
  formErr.value = ''
  dialog.value = true
}

function closeDialog() {
  dialog.value = false
  editingId.value = null
}

function validate() {
  const f = form.value
  if (!f.name || !f.name.trim()) return '请输入物资名称'
  if (!f.category) return '请选择分类'
  if (f.price === '' || f.price == null || f.price < 0) return '价格必须为非负数'
  return ''
}

async function save() {
  const err = validate()
  if (err) { formErr.value = err; return }
  saving.value = true
  formErr.value = ''
  const payload = {
    name: form.value.name.trim(),
    category: form.value.category,
    rarity: form.value.rarity,
    icon: form.value.icon || '📦',
    price: Number(form.value.price),
    stock: Number(form.value.stock) || 0,
    description: form.value.description || '',
    hot: form.value.hot ? 1 : 0
  }
  try {
    if (editingId.value) {
      await updateItem(editingId.value, payload)
      notify('物资已更新')
    } else {
      await createItem(payload)
      notify('物资已新增')
    }
    closeDialog()
    await loadItems()
    emit('changed')
  } catch (e) {
    formErr.value = e.message || '保存失败，请检查管理员权限'
  } finally {
    saving.value = false
  }
}

function confirmDelete(item) {
  deleteTarget.value = item
}

async function doDelete() {
  const target = deleteTarget.value
  if (!target) return
  try {
    await deleteItem(target.id)
    notify('物资已删除')
    deleteTarget.value = null
    await loadItems()
    emit('changed')
  } catch (e) {
    notify(e.message || '删除失败')
    deleteTarget.value = null
  }
}

onMounted(loadItems)
onBeforeUnmount(() => clearTimeout(toastTimer))
</script>

<style scoped>
.mgr{padding-top:6px}
.mgr-head{display:flex;align-items:flex-end;justify-content:space-between;gap:20px;margin-bottom:22px;
  padding-bottom:18px;border-bottom:1px solid var(--line)}
.mgr-head h2{font-size:22px;letter-spacing:3px;margin-top:8px}
.mgr-add{padding:11px 22px;border:0;cursor:pointer;font-family:inherit;font-size:13px;font-weight:800;
  letter-spacing:1px;color:#1b120a;background:linear-gradient(100deg,var(--accent),var(--accent2));
  clip-path:polygon(0 0,calc(100% - 10px) 0,100% 10px,100% 100%,10px 100%,0 calc(100% - 10px));transition:.2s}
.mgr-add:hover{filter:brightness(1.12)}
.mgr-state{padding:50px;text-align:center;color:var(--muted);border:1px dashed var(--line)}
.mgr-table-wrap{overflow-x:auto;border:1px solid var(--line);background:var(--panel)}
.mgr-table{width:100%;border-collapse:collapse;font-size:12px;min-width:760px}
.mgr-table th{text-align:left;padding:12px 14px;color:var(--muted);font-weight:600;letter-spacing:1px;
  background:rgba(255,255,255,.03);border-bottom:1px solid var(--line);white-space:nowrap}
.mgr-table td{padding:11px 14px;border-bottom:1px solid rgba(255,255,255,.05);white-space:nowrap}
.mgr-table tbody tr:hover{background:rgba(255,107,26,.05)}
.mgr-table tbody tr:last-child td{border-bottom:0}
.mgr-table .mono{font-family:Consolas,Monaco,monospace;color:var(--accent2)}
.mgr-table .ico{font-size:18px}
.rarity{display:inline-block;padding:2px 9px;border:1px solid currentColor;font-size:11px}
.r-common{color:#9aa3a8}.r-rare{color:#4aa3ff}.r-epic{color:#b06bff}
.r-legendary{color:#ffab2e}.r-mythic{color:#ff5b3d}
.ops{display:flex;gap:8px}
.ops button{padding:5px 12px;background:rgba(255,255,255,.05);border:1px solid var(--line);
  color:var(--txt);font-family:inherit;font-size:11px;cursor:pointer;transition:.2s}
.ops button:hover{border-color:var(--accent);color:var(--accent2)}
.ops button.danger:hover{border-color:var(--err);color:var(--err)}
.mgr-foot{margin-top:14px;font-size:11px;color:var(--muted);letter-spacing:.5px}

/* 弹窗 */
.modal-mask{position:fixed;inset:0;z-index:80;background:rgba(0,0,0,.72);backdrop-filter:blur(4px);
  display:flex;align-items:center;justify-content:center;padding:20px}
.modal{width:min(560px,96vw);background:#121619;border:1px solid rgba(255,107,26,.3);
  clip-path:polygon(0 0,calc(100% - 18px) 0,100% 18px,100% 100%,18px 100%,0 calc(100% - 18px));
  box-shadow:0 30px 90px rgba(0,0,0,.7);max-height:92vh;overflow-y:auto}
.modal.confirm{width:min(420px,96vw)}
.modal-head{display:flex;align-items:center;justify-content:space-between;padding:18px 24px;
  border-bottom:1px solid var(--line)}
.modal-head h3{font-size:16px;letter-spacing:2px}
.modal-x{background:none;border:0;color:var(--muted);font-size:16px;cursor:pointer}
.modal-x:hover{color:var(--txt)}
.modal-body{padding:22px 24px}
.form-grid{display:grid;grid-template-columns:1fr 1fr;gap:14px}
.form-grid label{display:flex;flex-direction:column;gap:6px;font-size:12px;color:var(--muted)}
.form-grid label.full{grid-column:1 / -1}
.form-grid label b{color:var(--accent);display:inline}
.form-grid input,.form-grid select{background:rgba(255,255,255,.04);border:1px solid var(--line);
  color:var(--txt);font-family:inherit;font-size:13px;padding:10px 12px;outline:0;transition:.2s}
.form-grid input:focus,.form-grid select:focus{border-color:var(--accent)}
.form-grid select option{background:#15191c}
.form-grid .hot-check{flex-direction:row;align-items:center;gap:8px;grid-column:1 / -1;cursor:pointer}
.form-grid .hot-check input{width:15px;height:15px;accent-color:var(--accent)}
.form-err{color:var(--err);font-size:12px;margin-top:14px}
.modal-foot{display:flex;justify-content:flex-end;gap:12px;padding:16px 24px;border-top:1px solid var(--line)}
.modal-foot button{padding:10px 24px;font-family:inherit;font-size:13px;cursor:pointer;transition:.2s}
.btn-cancel{background:rgba(255,255,255,.05);border:1px solid var(--line);color:var(--muted)}
.btn-cancel:hover{color:var(--txt)}
.btn-save{background:linear-gradient(100deg,var(--accent),var(--accent2));border:0;color:#1b120a;font-weight:800}
.btn-save:hover:not(:disabled){filter:brightness(1.12)}
.btn-save:disabled{opacity:.6;cursor:wait}
.btn-save.danger{background:var(--err);color:#fff}
@media(max-width:640px){.form-grid{grid-template-columns:1fr}}
</style>
