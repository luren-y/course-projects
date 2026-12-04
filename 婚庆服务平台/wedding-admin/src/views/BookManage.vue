<template>
  <el-card shadow="never">
    <div class="toolbar">
      <el-select v-model="statusFilter" placeholder="全部状态" clearable style="width: 140px" @change="search">
        <el-option v-for="(label, val) in statusMap" :key="val" :label="label" :value="Number(val)" />
      </el-select>
      <el-input v-model="keyword" placeholder="搜索订单号" clearable style="width: 200px" @keyup.enter="search" />
      <el-button type="primary" @click="search">搜索</el-button>
    </div>

    <el-table :data="list" stripe v-loading="loading">
      <el-table-column prop="bookNo" label="订单号" width="190" />
      <el-table-column prop="username" label="用户名" width="120" />
      <el-table-column prop="packageName" label="套餐" min-width="170" show-overflow-tooltip>
        <template #default="{ row }">
          {{ row.packageName }}
          <el-tag v-if="row.packageOffShelf" size="small" type="warning" style="margin-left:4px">已下架</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="weddingDate" label="婚礼日期" width="110" />
      <el-table-column prop="guestCount" label="人数" width="70" />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)">{{ statusMap[row.status] || '未知' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="210">
        <template #default="{ row }">
          <el-button size="small" @click="showDetail(row)">详情</el-button>
          <el-dropdown v-if="canAdvance(row)" @command="v => changeStatus(row, v)">
            <el-button size="small" type="primary">推进状态<el-icon class="el-icon--right"><ArrowDown /></el-icon></el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item v-if="row.status === 0" command="1">→ 已联系</el-dropdown-item>
                <el-dropdown-item v-if="row.status === 0 || row.status === 1" command="2">→ 已完成</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          <el-button size="small" type="danger" @click="remove(row)">删除</el-button>
        </template>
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

    <!-- 订单详情弹窗 -->
    <el-dialog v-model="detailVisible" title="订单详情" width="520px">
      <el-descriptions :column="1" border v-if="detail">
        <el-descriptions-item label="订单号">{{ detail.bookNo }}</el-descriptions-item>
        <el-descriptions-item label="用户">{{ detail.username }}</el-descriptions-item>
        <el-descriptions-item label="套餐">
          {{ detail.packageName }}
          <el-tag v-if="detail.packageOffShelf" size="small" type="warning">该套餐已下架</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="婚礼日期">{{ detail.weddingDate }}</el-descriptions-item>
        <el-descriptions-item label="宾客人数">{{ detail.guestCount }} 人</el-descriptions-item>
        <el-descriptions-item label="备注">{{ detail.remark || '-' }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="statusType(detail.status)">{{ statusMap[detail.status] || '未知' }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="提交时间">{{ formatTime(detail.createTime) }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowDown } from '@element-plus/icons-vue'
import { getBookList, getBookDetail, changeBookStatus, deleteBook } from '../api/book'
import { formatTime } from '../utils/format'

const statusMap = { 0: '待处理', 1: '已联系', 2: '已完成', 3: '已取消' }
const list = ref([])
const page = ref(1)
const size = 10
const total = ref(0)
const statusFilter = ref(null)
const keyword = ref('')
const loading = ref(false)
const detailVisible = ref(false)
const detail = ref(null)

function statusType(s) {
  return { 0: 'info', 1: 'primary', 2: 'success', 3: 'danger' }[s] || 'info'
}

function canAdvance(row) {
  return row.status === 0 || row.status === 1
}

async function fetchList() {
  loading.value = true
  try {
    const data = await getBookList({
      page: page.value,
      size,
      status: statusFilter.value ?? undefined,
      keyword: keyword.value || undefined
    })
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

function go(p) {
  page.value = p
  fetchList()
}

async function showDetail(row) {
  try {
    detail.value = await getBookDetail(row.id)
    detailVisible.value = true
  } catch (e) {}
}

async function changeStatus(row, status) {
  try {
    await changeBookStatus(row.id, Number(status))
    ElMessage.success('状态已更新')
    fetchList()
  } catch (e) {}
}

async function remove(row) {
  await ElMessageBox.confirm(`确定删除订单 ${row.bookNo} 吗?`, '提示', { type: 'warning' })
  try {
    await deleteBook(row.id)
    ElMessage.success('已删除')
    fetchList()
  } catch (e) {}
}

onMounted(fetchList)
</script>

<style scoped>
.toolbar {
  margin-bottom: 14px;
  display: flex;
  gap: 10px;
}
.pager {
  margin-top: 16px;
  justify-content: flex-end;
}
</style>
