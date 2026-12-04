<template>
  <div>
    <h2 class="page-title">我的收藏</h2>
    <div class="tabs">
      <button class="tab" :class="{ active: tab === 1 }" @click="switchTab(1)">套餐收藏</button>
      <button class="tab" :class="{ active: tab === 2 }" @click="switchTab(2)">案例收藏</button>
    </div>

    <div v-if="loading" class="loading-tip">加载中...</div>
    <div v-else-if="!list.length" class="empty-tip">暂无收藏内容</div>
    <div v-else class="collect-grid">
      <!-- 套餐收藏 -->
      <div v-for="c in list" :key="c.id" class="collect-item card">
        <img :src="c.targetCover || '/default-pkg.jpg'" alt="" loading="lazy" @click="goDetail(c)" />
        <div class="c-info" @click="goDetail(c)">
          <h3>{{ c.targetName }}</h3>
          <p v-if="tab === 1" class="price">¥{{ formatPrice(c.targetPrice) }}</p>
          <p v-if="c.targetStatus === 0" class="offline">{{ tab === 1 ? '套餐已下架' : '案例未发布' }}</p>
        </div>
        <button class="btn btn-outline btn-sm" @click="removeCollect(c)">取消收藏</button>
      </div>
    </div>

    <div class="pagination" v-if="total > size">
      <button class="page-btn" :disabled="page <= 1" @click="go(page - 1)">上一页</button>
      <button v-for="n in pageCount" :key="n" class="page-btn" :class="{ active: n === page }" @click="go(n)">{{ n }}</button>
      <button class="page-btn" :disabled="page >= pageCount" @click="go(page + 1)">下一页</button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getMyCollects, uncollect } from '../api/collect'
import { showToast } from '../api/request'

const router = useRouter()
const tab = ref(1)
const list = ref([])
const page = ref(1)
const size = 10
const total = ref(0)
const loading = ref(false)
const pageCount = computed(() => Math.max(1, Math.ceil(total.value / size)))

function formatPrice(v) {
  return Number(v || 0).toLocaleString('zh-CN')
}

async function fetchList() {
  loading.value = true
  try {
    const data = await getMyCollects({ collectType: tab.value, page: page.value, size })
    list.value = data.records || []
    total.value = data.total || 0
  } catch (e) {
  } finally {
    loading.value = false
  }
}

function switchTab(t) {
  tab.value = t
  page.value = 1
  fetchList()
}

function goDetail(c) {
  if (tab.value === 1) router.push(`/package/${c.targetId}`)
  else router.push(`/case/${c.targetId}`)
}

async function removeCollect(c) {
  if (!confirm('确定取消收藏吗?')) return
  try {
    await uncollect({ collectType: tab.value, targetId: c.targetId })
    showToast('已取消收藏')
    fetchList()
  } catch (e) {}
}

function go(n) {
  if (n < 1 || n > pageCount.value) return
  page.value = n
  fetchList()
}

onMounted(fetchList)
</script>

<style scoped>
.tabs {
  display: flex;
  gap: 10px;
  margin-bottom: 18px;
}
.tab {
  padding: 8px 22px;
  border: 1px solid #e5d3dc;
  border-radius: 20px;
  background: #fff;
  cursor: pointer;
  font-size: 14px;
  color: var(--text-main);
}
.tab.active {
  background: var(--primary);
  color: #fff;
  border-color: var(--primary);
}
.collect-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 16px;
}
.collect-item {
  padding: 12px;
  display: flex;
  flex-direction: column;
}
.collect-item img {
  width: 100%;
  height: 140px;
  border-radius: 8px;
  cursor: pointer;
}
.c-info {
  flex: 1;
  padding: 10px 2px;
  cursor: pointer;
}
.c-info h3 {
  font-size: 14px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.price {
  font-size: 15px;
  font-weight: 700;
  color: var(--primary-dark);
  margin-top: 4px;
}
.offline {
  font-size: 12px;
  color: #f57f17;
  margin-top: 4px;
}
.btn-sm {
  padding: 6px 14px;
  font-size: 13px;
}
</style>
