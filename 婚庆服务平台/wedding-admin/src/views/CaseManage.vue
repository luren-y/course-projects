<template>
  <el-card shadow="never">
    <div class="toolbar">
      <el-input v-model="keyword" placeholder="搜索案例主题" clearable style="width: 220px" @keyup.enter="search" />
      <el-button type="primary" @click="search">搜索</el-button>
      <el-button type="success" @click="openDialog()">新增案例</el-button>
    </div>

    <el-table :data="list" stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column label="封面" width="90">
        <template #default="{ row }">
          <el-image v-if="row.cover" :src="row.cover" style="width: 56px; height: 40px" fit="cover" :preview-src-list="[row.cover]" />
        </template>
      </el-table-column>
      <el-table-column prop="title" label="主题" min-width="200" show-overflow-tooltip />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-switch :model-value="row.status === 1" @change="toggleStatus(row)" active-text="已发布" inactive-text="未发布" />
        </template>
      </el-table-column>
      <el-table-column label="创建时间" width="170">
        <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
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

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑案例' : '新增案例'" width="580px">
      <el-form label-width="90px">
        <el-form-item label="主题" required>
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="封面图">
          <el-upload
            :action="uploadAction"
            :headers="uploadHeaders"
            :show-file-list="false"
            :before-upload="beforeUpload"
            :on-success="onCoverSuccess"
          >
            <img v-if="form.cover" :src="form.cover" class="up-img" />
            <el-button v-else>上传封面</el-button>
          </el-upload>
        </el-form-item>
        <el-form-item label="图集">
          <el-upload
            :action="uploadAction"
            :headers="uploadHeaders"
            list-type="picture-card"
            :file-list="imageFileList"
            :before-upload="beforeUpload"
            :on-success="onImagesSuccess"
            :on-remove="onImagesRemove"
            :limit="6"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="5" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="发布" inactive-text="未发布" />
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
import { Plus } from '@element-plus/icons-vue'
import { getCaseList, addCase, updateCase, deleteCase, changeCaseStatus } from '../api/case'
import { uploadImageUrl } from '../api/upload'
import { formatTime } from '../utils/format'

const list = ref([])
const page = ref(1)
const size = 10
const total = ref(0)
const keyword = ref('')
const loading = ref(false)
const dialogVisible = ref(false)
const saving = ref(false)
const form = ref({})
const imageFileList = ref([])

const uploadAction = uploadImageUrl()
const uploadHeaders = { satoken: localStorage.getItem('admin_token') || '' }

function parseImages(images) {
  try {
    const arr = JSON.parse(images || '[]')
    return Array.isArray(arr) ? arr : []
  } catch {
    return []
  }
}

function toFileList(urls) {
  return urls.map((url, i) => ({ name: `img${i + 1}`, url }))
}

function openDialog(row) {
  if (row) {
    form.value = { ...row }
    imageFileList.value = toFileList(parseImages(row.images))
  } else {
    form.value = { title: '', cover: '', images: '', description: '', status: 1 }
    imageFileList.value = []
  }
  dialogVisible.value = true
}

function beforeUpload(file) {
  const okType = ['image/jpeg', 'image/png'].includes(file.type)
  if (!okType) ElMessage.error('仅支持 jpg/png 格式')
  if (file.size > 2 * 1024 * 1024) ElMessage.error('图片大小不能超过2MB')
  return okType && file.size <= 2 * 1024 * 1024
}

function onCoverSuccess(res) {
  if (res.code === 200) {
    form.value.cover = res.data
    ElMessage.success('封面上传成功')
  }
}

function onImagesSuccess(res, file) {
  if (res.code === 200) {
    imageFileList.value.push({ name: file.name, url: res.data })
  }
}

function onImagesRemove(file) {
  imageFileList.value = imageFileList.value.filter(f => f.url !== file.url)
}

async function fetchList() {
  loading.value = true
  try {
    const data = await getCaseList({ page: page.value, size, keyword: keyword.value || undefined })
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

async function save() {
  if (!form.value.title) return ElMessage.warning('请输入案例主题')
  form.value.images = JSON.stringify(imageFileList.value.map(f => f.url))
  saving.value = true
  try {
    if (form.value.id) {
      await updateCase(form.value)
    } else {
      await addCase(form.value)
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
    await changeCaseStatus(row.id, next)
    row.status = next
    ElMessage.success(next === 1 ? '已发布' : '已取消发布')
  } catch (e) {}
}

async function remove(row) {
  await ElMessageBox.confirm(`确定删除案例「${row.title}」吗?`, '提示', { type: 'warning' })
  try {
    await deleteCase(row.id)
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
.up-img {
  width: 120px;
  height: 80px;
  border-radius: 6px;
  object-fit: cover;
}
</style>
