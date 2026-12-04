<template>
  <el-card shadow="never">
    <div class="toolbar">
      <el-button @click="refresh" :icon="Refresh">刷新</el-button>
    </div>

    <el-table :data="list" stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="username" label="管理员" width="130" />
      <el-table-column prop="operation" label="操作描述" min-width="120" />
      <el-table-column prop="method" label="请求方法" min-width="220" show-overflow-tooltip />
      <el-table-column prop="ip" label="IP" width="150" />
      <el-table-column label="时间" width="170">
        <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
      </el-table-column>
    </el-table>

    <el-pagination
      class="pager"
      layout="total, prev, pager, next"
      :total="total"
      :page-size="size"
      :current-page="page"
      @current-change="go"
    />
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Refresh } from '@element-plus/icons-vue'
import { getLogList } from '../api/log'
import { formatTime } from '../utils/format'

const list = ref([])
const page = ref(1)
const size = 10
const total = ref(0)
const loading = ref(false)

async function fetchList() {
  loading.value = true
  try {
    const data = await getLogList({ page: page.value, size })
    list.value = data.records || []
    total.value = data.total || 0
  } catch (e) {
  } finally {
    loading.value = false
  }
}

function refresh() {
  page.value = 1
  fetchList()
}

function go(p) {
  page.value = p
  fetchList()
}

onMounted(fetchList)
</script>

<style scoped>
.toolbar {
  margin-bottom: 14px;
}
.pager {
  margin-top: 16px;
  justify-content: flex-end;
}
</style>
