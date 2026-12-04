<template>
  <div>
    <h2 class="page-title">我的预约</h2>
    <div v-if="loading" class="loading-tip">加载中...</div>
    <div v-else-if="!list.length" class="empty-tip">暂无预约记录,去挑选心仪的套餐吧</div>
    <div v-else>
      <div v-for="b in list" :key="b.id" class="book-item card">
        <div class="book-head">
          <span class="book-no">{{ b.bookNo }}</span>
          <span class="status-tag" :class="statusClass(b.status)">{{ statusText(b.status) }}</span>
        </div>
        <div class="book-body">
          <p class="pkg-name">
            {{ b.packageName || '套餐已删除' }}
            <span v-if="b.packageOffShelf" class="off-shelf">该套餐已下架</span>
          </p>
          <p class="muted">婚礼日期:{{ b.weddingDate }} | 宾客:{{ b.guestCount }}人</p>
          <p v-if="b.remark" class="muted">备注:{{ b.remark }}</p>
          <p class="muted">提交时间:{{ formatTime(b.createTime) }}</p>
        </div>
        <div class="book-foot" v-if="b.status === 0">
          <button class="btn btn-outline btn-sm" @click="cancelBook(b)">取消预约</button>
        </div>
      </div>
      <div class="pagination" v-if="total > size">
        <button class="page-btn" :disabled="page <= 1" @click="go(page - 1)">上一页</button>
        <button v-for="n in pageCount" :key="n" class="page-btn" :class="{ active: n === page }" @click="go(n)">{{ n }}</button>
        <button class="page-btn" :disabled="page >= pageCount" @click="go(page + 1)">下一页</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getMyBooks, cancelBook as cancelBookApi } from '../api/book'
import { showToast } from '../api/request'

const list = ref([])
const page = ref(1)
const size = 10
const total = ref(0)
const loading = ref(false)
const pageCount = computed(() => Math.max(1, Math.ceil(total.value / size)))

function statusText(s) {
  return { 0: '待处理', 1: '已联系', 2: '已完成', 3: '已取消' }[s] || '未知'
}
function statusClass(s) {
  return { 0: 'status-pending', 1: 'status-contacted', 2: 'status-finished', 3: 'status-canceled' }[s] || ''
}
function formatTime(t) {
  return t ? String(t).replace('T', ' ').slice(0, 16) : '-'
}

async function fetchList() {
  loading.value = true
  try {
    const data = await getMyBooks({ page: page.value, size })
    list.value = data.records || []
    total.value = data.total || 0
  } catch (e) {
  } finally {
    loading.value = false
  }
}

async function cancelBook(b) {
  if (!confirm(`确定取消预约「${b.packageName}」吗?`)) return
  try {
    await cancelBookApi(b.id)
    showToast('已取消预约', 'success')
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
.book-item {
  padding: 16px 20px;
  margin-bottom: 14px;
}
.book-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}
.book-no {
  font-size: 13px;
  color: var(--text-light);
  font-family: monospace;
}
.book-body .pkg-name {
  font-size: 16px;
  font-weight: 600;
}
.off-shelf {
  display: inline-block;
  font-size: 11px;
  color: #f57f17;
  background: #fff8e1;
  padding: 1px 8px;
  border-radius: 8px;
  margin-left: 8px;
  font-weight: normal;
}
.muted {
  font-size: 13px;
  color: var(--text-light);
  margin-top: 4px;
}
.book-foot {
  margin-top: 10px;
  text-align: right;
}
.btn-sm {
  padding: 6px 16px;
  font-size: 13px;
}
</style>
