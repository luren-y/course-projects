<template>
  <div>
    <h2 class="page-title">婚礼案例</h2>
    <div v-if="loading" class="loading-tip">加载中...</div>
    <div v-else-if="!list.length" class="empty-tip">暂无案例</div>
    <div v-else class="grid-4">
      <CaseCard v-for="c in list" :key="c.id" :item="c" @click="$router.push(`/case/${c.id}`)" />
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
import CaseCard from '../components/CaseCard.vue'
import { getCaseList } from '../api/case'

const list = ref([])
const page = ref(1)
const size = 12
const total = ref(0)
const loading = ref(false)
const pageCount = computed(() => Math.max(1, Math.ceil(total.value / size)))

async function fetchList() {
  loading.value = true
  try {
    const data = await getCaseList({ page: page.value, size })
    list.value = data.records || []
    total.value = data.total || 0
  } catch (e) {
  } finally {
    loading.value = false
  }
}

function go(n) {
  if (n < 1 || n > pageCount.value) return
  page.value = n
  fetchList()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

onMounted(fetchList)
</script>
