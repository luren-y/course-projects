<template>
  <el-card shadow="never">
    <div class="toolbar">
      <el-input v-model="keyword" placeholder="搜索问题关键词" clearable style="width: 240px" @keyup.enter="search" />
      <el-button type="primary" @click="search">搜索</el-button>
      <el-button type="success" @click="openDialog()">新增条目</el-button>
    </div>

    <el-table :data="list" stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="keyword" label="关键词" width="180" />
      <el-table-column prop="question" label="问题" min-width="200" show-overflow-tooltip />
      <el-table-column prop="answer" label="答案" min-width="240" show-overflow-tooltip />
      <el-table-column label="状态" width="110">
        <template #default="{ row }">
          <el-switch :model-value="row.status === 1" @change="toggleStatus(row)" />
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150">
        <template #default="{ row }">
          <el-button size="small" @click="openDialog(row)">编辑</el-button>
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

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑条目' : '新增条目'" width="520px">
      <el-form label-width="80px">
        <el-form-item label="关键词" required>
          <el-input v-model="form.keyword" placeholder="多个关键词用逗号分隔,如:婚礼流程,当天流程" />
        </el-form-item>
        <el-form-item label="问题" required>
          <el-input v-model="form.question" placeholder="标准问题" />
        </el-form-item>
        <el-form-item label="答案" required>
          <el-input v-model="form.answer" type="textarea" :rows="5" placeholder="答案内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getKnowledgeList, addKnowledge, updateKnowledge, deleteKnowledge, changeKnowledgeStatus } from '../api/knowledge'

const list = ref([])
const page = ref(1)
const size = 10
const total = ref(0)
const keyword = ref('')
const loading = ref(false)
const dialogVisible = ref(false)
const saving = ref(false)
const form = ref({})

async function fetchList() {
  loading.value = true
  try {
    const data = await getKnowledgeList({ page: page.value, size, keyword: keyword.value || undefined })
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

function openDialog(row) {
  form.value = row ? { ...row } : { keyword: '', question: '', answer: '', status: 1 }
  dialogVisible.value = true
}

async function save() {
  if (!form.value.keyword || !form.value.question || !form.value.answer) {
    ElMessage.warning('请填写完整信息')
    return
  }
  saving.value = true
  try {
    if (form.value.id) {
      await updateKnowledge(form.value)
    } else {
      await addKnowledge(form.value)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    fetchList()
  } catch (e) {
  } finally {
    saving.value = false
  }
}

async function toggleStatus(row) {
  const next = row.status === 1 ? 0 : 1
  try {
    await changeKnowledgeStatus(row.id, next)
    row.status = next
    ElMessage.success(next === 1 ? '已启用' : '已禁用')
  } catch (e) {}
}

async function remove(row) {
  await ElMessageBox.confirm(`确定删除「${row.question}」吗?`, '提示', { type: 'warning' })
  try {
    await deleteKnowledge(row.id)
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
