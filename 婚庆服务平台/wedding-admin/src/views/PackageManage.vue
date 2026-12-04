<template>
  <el-card shadow="never">
    <div class="toolbar">
      <el-input v-model="keyword" placeholder="搜索套餐名称" clearable style="width: 220px" @keyup.enter="search" />
      <el-button type="primary" @click="search">搜索</el-button>
      <el-button type="success" @click="openDialog()">新增套餐</el-button>
    </div>

    <el-table :data="list" stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column label="封面" width="90">
        <template #default="{ row }">
          <el-image v-if="row.cover" :src="row.cover" style="width: 56px; height: 40px" fit="cover" :preview-src-list="[row.cover]" />
        </template>
      </el-table-column>
      <el-table-column prop="name" label="名称" min-width="160" show-overflow-tooltip />
      <el-table-column label="价格" width="100">
        <template #default="{ row }">¥{{ formatPrice(row.price) }}</template>
      </el-table-column>
      <el-table-column prop="styleTag" label="风格" width="90" />
      <el-table-column label="人数区间" width="110">
        <template #default="{ row }">{{ row.minGuests }}~{{ row.maxGuests }}</template>
      </el-table-column>
      <el-table-column prop="hot" label="热度" width="80" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-switch :model-value="row.status === 1" @change="toggleStatus(row)" active-text="上架" inactive-text="下架" />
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
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑套餐' : '新增套餐'" width="600px" top="6vh">
      <el-form label-width="90px">
        <el-form-item label="套餐名称" required>
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="价格(元)" required>
          <el-input-number v-model="form.price" :min="1" :precision="2" />
        </el-form-item>
        <el-form-item label="人数区间" required>
          <el-input-number v-model="form.minGuests" :min="1" /> ~
          <el-input-number v-model="form.maxGuests" :min="1" />
        </el-form-item>
        <el-form-item label="风格标签">
          <el-select v-model="form.styleTag" placeholder="选择风格" clearable>
            <el-option v-for="s in styles" :key="s" :label="s" :value="s" />
          </el-select>
        </el-form-item>
        <el-form-item label="服务内容">
          <el-input v-model="form.serviceContent" type="textarea" :rows="4" />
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
            :limit="5"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="上架" inactive-text="下架" />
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
import { getPackageList, addPackage, updatePackage, deletePackage, changePackageStatus } from '../api/package'
import { uploadImageUrl } from '../api/upload'
import { formatPrice } from '../utils/format'

const styles = ['中式', '西式', '户外', '教堂', '草坪']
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
    form.value = { ...row, images: row.images }
    imageFileList.value = toFileList(parseImages(row.images))
  } else {
    form.value = { name: '', price: 1, minGuests: 1, maxGuests: 10, styleTag: '', serviceContent: '', cover: '', images: '', status: 1 }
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

function go(p) {
  page.value = p
  fetchList()
}

async function save() {
  if (!form.value.name) return ElMessage.warning('请输入套餐名称')
  if (!form.value.price || form.value.price <= 0) return ElMessage.warning('请输入正确价格')
  form.value.images = JSON.stringify(imageFileList.value.map(f => f.url))
  saving.value = true
  try {
    if (form.value.id) {
      await updatePackage(form.value)
    } else {
      await addPackage(form.value)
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
    await changePackageStatus(row.id, next)
    row.status = next
    ElMessage.success(next === 1 ? '已上架' : '已下架')
  } catch (e) {}
}

async function remove(row) {
  await ElMessageBox.confirm(`确定删除套餐「${row.name}」吗?`, '提示', { type: 'warning' })
  try {
    await deletePackage(row.id)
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
