<template>
  <div>
    <div class="list-head">
      <h2 class="page-title">婚庆套餐</h2>
      <div class="search-box">
        <input v-model="keyword" class="form-input" placeholder="搜索套餐名称..." @keyup.enter="search" />
        <button class="btn btn-outline" @click="search">搜索</button>
      </div>
    </div>

    <div v-if="loading" class="loading-tip">加载中...</div>
    <div v-else-if="!list.length" class="empty-tip">暂无套餐</div>
    <div v-else class="grid-3">
      <PackageCard v-for="p in list" :key="p.id" :pkg="p" @click="$router.push(`/package/${p.id}`)" />
    </div>

    <div class="pagination" v-if="total > size">
      <button class="page-btn" :disabled="page <= 1" @click="go(page - 1)">上一页</button>
      <button
        v-for="n in pageCount"
        :key="n"
        class="page-btn"
        :class="{ active: n === page }"
        @click="go(n)"
      >{{ n }}</button>
      <button class="page-btn" :disabled="page >= pageCount" @click="go(page + 1)">下一页</button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import PackageCard from '../components/PackageCard.vue'
import { getPackageList } from '../api/package'

const list = ref([])
const page = ref(1)
const size = 12
const total = ref(0)
const keyword = ref('')
const loading = ref(false)

const pageCount = computed(() => Math.max(1, Math.ceil(total.value / size)))

async function fetchList() {
  loading.value = true
  try {
    const data = await getPackageList({ page: page.value, size, keyword: keyword.value || undefined })
    list.value = data.records || []
    total.value = data.total || 0
  } catch (e) {
  } finally {
    loading.value = false
  }
}

function search() {
  page.value = 1
  fetchList()
}

function go(n) {
  if (n < 1 || n > pageCount.value) return
  page.value = n
  fetchList()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

onMounted(fetchList)
</script>

<style scoped>
.list-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 18px;
  flex-wrap: wrap;
  gap: 12px;
}
.search-box {
  display: flex;
  gap: 8px;
  width: 320px;
  max-width: 100%;
}
.search-box .form-input {
  flex: 1;
}
</style>
