<template>
  <el-card shadow="never">
    <div class="toolbar">
      <el-button type="success" @click="openDialog()">新增轮播图</el-button>
    </div>

    <el-table :data="list" stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column label="图片" width="140">
        <template #default="{ row }">
          <el-image :src="row.imageUrl" style="width: 100px; height: 56px" fit="cover" :preview-src-list="[row.imageUrl]" />
        </template>
      </el-table-column>
      <el-table-column label="链接类型" width="110">
        <template #default="{ row }">{{ linkTypeText(row.linkType) }}</template>
      </el-table-column>
      <el-table-column prop="targetId" label="目标ID" width="90" />
      <el-table-column prop="sort" label="排序" width="80" />
      <el-table-column label="状态" width="100">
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

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑轮播图' : '新增轮播图'" width="480px">
      <el-form label-width="80px">
        <el-form-item label="图片" required>
          <el-upload
            :action="uploadAction"
            :headers="uploadHeaders"
            :show-file-list="false"
            :before-upload="beforeUpload"
            :on-success="onSuccess"
          >
            <img v-if="form.imageUrl" :src="form.imageUrl" class="up-img" />
            <el-button v-else>上传图片</el-button>
          </el-upload>
        </el-form-item>
        <el-form-item label="链接类型">
          <el-select v-model="form.linkType" style="width: 100%">
            <el-option :value="0" label="无链接" />
            <el-option :value="1" label="链接套餐" />
            <el-option :value="2" label="链接案例" />
          </el-select>
        </el-form-item>
        <el-form-item label="目标ID">
          <el-input-number v-model="form.targetId" :min="0" :disabled="form.linkType === 0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" />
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
import { getBannerList, addBanner, updateBanner, deleteBanner, changeBannerStatus } from '../api/banner'
import { uploadImageUrl } from '../api/upload'

const list = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const saving = ref(false)
const form = ref({})

const uploadAction = uploadImageUrl()
const uploadHeaders = { satoken: localStorage.getItem('admin_token') || '' }

function linkTypeText(t) {
  return { 0: '无链接', 1: '链接套餐', 2: '链接案例' }[t] || '-'
}

async function fetchList() {
  loading.value = true
  try {
    list.value = (await getBannerList()) || []
  } catch (e) {
  } finally {
    loading.value = false
  }
}

function openDialog(row) {
  form.value = row ? { ...row } : { imageUrl: '', linkType: 0, targetId: 0, sort: 0, status: 1 }
  dialogVisible.value = true
}

function beforeUpload(file) {
  const okType = ['image/jpeg', 'image/png'].includes(file.type)
  if (!okType) ElMessage.error('仅支持 jpg/png 格式')
  if (file.size > 2 * 1024 * 1024) ElMessage.error('图片大小不能超过2MB')
  return okType && file.size <= 2 * 1024 * 1024
}

function onSuccess(res) {
  if (res.code === 200) {
    form.value.imageUrl = res.data
    ElMessage.success('上传成功')
  }
}

async function save() {
  if (!form.value.imageUrl) return ElMessage.warning('请上传图片')
  saving.value = true
  try {
    if (form.value.id) {
      await updateBanner(form.value)
    } else {
      await addBanner(form.value)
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
    await changeBannerStatus(row.id, next)
    row.status = next
    ElMessage.success(next === 1 ? '已上架' : '已下架')
  } catch (e) {}
}

async function remove(row) {
  await ElMessageBox.confirm('确定删除该轮播图吗?', '提示', { type: 'warning' })
  try {
    await deleteBanner(row.id)
    ElMessage.success('已删除')
    fetchList()
  } catch (e) {}
}

onMounted(fetchList)
</script>

<style scoped>
.toolbar {
  margin-bottom: 14px;
}
.up-img {
  width: 160px;
  height: 90px;
  border-radius: 6px;
  object-fit: cover;
}
</style>
