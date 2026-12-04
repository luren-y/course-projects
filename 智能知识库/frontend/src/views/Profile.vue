<template>
  <div class="profile-page">
    <div class="page-title">
      <h2>个人设置</h2>
      <p style="color: var(--text-tertiary); font-size: 14px;">管理你的个人信息和安全设置</p>
    </div>

    <div class="profile-content">
      <!-- 头像 -->
      <el-card shadow="hover" class="profile-card">
        <template #header>
          <div class="card-title"><el-icon><PictureFilled /></el-icon> 头像设置</div>
        </template>
        <div class="avatar-section">
          <el-avatar :size="80" :src="avatarUrl" icon="UserFilled" class="profile-avatar" />
          <div class="avatar-actions">
            <el-button type="primary" size="small" @click="triggerUpload">
              <el-icon><Upload /></el-icon> 上传头像
            </el-button>
            <input
              ref="fileInputRef"
              type="file"
              accept="image/jpeg,image/png,image/gif,image/webp"
              style="display: none"
              @change="handleAvatarUpload"
            />
            <p style="font-size: 12px; color: var(--text-tertiary); margin-top: 4px;">支持 jpg/png/gif/webp</p>
          </div>
        </div>
      </el-card>

      <!-- 基本信息 -->
      <el-card shadow="hover" class="profile-card">
        <template #header>
          <div class="card-title"><el-icon><User /></el-icon> 基本信息</div>
        </template>
        <el-form :model="profileForm" label-width="80px">
          <el-form-item label="用户名">
            <el-input v-model="profileForm.username" disabled />
          </el-form-item>
          <el-form-item label="昵称">
            <el-input v-model="profileForm.nickname" placeholder="输入你的昵称" />
          </el-form-item>
          <el-form-item label="邮箱">
            <el-input v-model="profileForm.email" placeholder="输入邮箱地址" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="saving" @click="saveProfile">保存修改</el-button>
          </el-form-item>
        </el-form>
      </el-card>

      <!-- 修改密码 -->
      <el-card shadow="hover" class="profile-card">
        <template #header>
          <div class="card-title"><el-icon><Lock /></el-icon> 修改密码</div>
        </template>
        <el-form :model="passwordForm" label-width="100px">
          <el-form-item label="当前密码">
            <el-input v-model="passwordForm.old_password" type="password" show-password placeholder="输入当前密码" />
          </el-form-item>
          <el-form-item label="新密码">
            <el-input v-model="passwordForm.new_password" type="password" show-password placeholder="至少6位" />
          </el-form-item>
          <el-form-item label="确认新密码">
            <el-input v-model="passwordForm.confirm" type="password" show-password placeholder="再次输入新密码" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="changingPwd" @click="changePwd">修改密码</el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { User, Lock, Upload, PictureFilled } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { authApi, API_BASE } from '../api/index.js'

const saving = ref(false)
const changingPwd = ref(false)
const fileInputRef = ref(null)
const uploadingAvatar = ref(false)

const avatarUrl = computed(() => {
  const user = JSON.parse(localStorage.getItem('zhiyuan_user') || '{}')
  if (user.avatar) return `${API_BASE}${user.avatar}`
  return ''
})

const triggerUpload = () => fileInputRef.value?.click()

const handleAvatarUpload = async (e) => {
  const file = e.target.files?.[0]
  if (!file) return
  uploadingAvatar.value = true
  try {
    const formData = new FormData()
    formData.append('file', file)
    const result = await authApi.uploadAvatar(formData)
    localStorage.setItem('zhiyuan_user', JSON.stringify(result))
    ElMessage.success('头像已更新')
  } catch (e) {
    ElMessage.error(e.response?.data?.detail || '上传失败')
  } finally {
    uploadingAvatar.value = false
    e.target.value = ''
  }
}
const profileForm = ref({ username: '', nickname: '', email: '' })
const passwordForm = ref({ old_password: '', new_password: '', confirm: '' })

onMounted(() => {
  const user = JSON.parse(localStorage.getItem('zhiyuan_user') || '{}')
  profileForm.value = {
    username: user.username || '',
    nickname: user.nickname || '',
    email: user.email || ''
  }
})

const saveProfile = async () => {
  saving.value = true
  try {
    const result = await authApi.updateProfile({
      nickname: profileForm.value.nickname || null,
      email: profileForm.value.email || null
    })
    // 更新本地存储的用户信息
    localStorage.setItem('zhiyuan_user', JSON.stringify(result))
    window.dispatchEvent(new Event('user-updated'))
    ElMessage.success('个人信息已更新')
  } catch (e) {
    console.error(e)
  } finally {
    saving.value = false
  }
}

const changePwd = async () => {
  if (!passwordForm.value.old_password) {
    ElMessage.warning('请输入当前密码')
    return
  }
  if (passwordForm.value.new_password.length < 6) {
    ElMessage.warning('新密码至少6位')
    return
  }
  if (passwordForm.value.new_password !== passwordForm.value.confirm) {
    ElMessage.warning('两次密码输入不一致')
    return
  }
  changingPwd.value = true
  try {
    await authApi.changePassword({
      old_password: passwordForm.value.old_password,
      new_password: passwordForm.value.new_password
    })
    ElMessage.success('密码修改成功')
    passwordForm.value = { old_password: '', new_password: '', confirm: '' }
  } catch (e) {
    console.error(e)
  } finally {
    changingPwd.value = false
  }
}
</script>

<style scoped>
.profile-page { max-width: 700px; margin: 0 auto; }
.page-title { margin-bottom: 24px; }
.page-title h2 { font-size: 22px; margin-bottom: 4px; }
.profile-content { display: flex; flex-direction: column; gap: 20px; }
.profile-card { border-radius: 12px; }
.profile-card :deep(.el-card__header) {
  padding: 16px 20px; border-bottom: 1px solid var(--border-light);
}
.card-title {
  display: flex; align-items: center; gap: 8px; font-weight: 500; font-size: 15px;
}
.avatar-section {
  display: flex; align-items: center; gap: 24px; padding: 8px 0;
}
.profile-avatar {
  flex-shrink: 0; border: 3px solid var(--border-color); border-radius: 50%;
}
.avatar-actions { display: flex; flex-direction: column; gap: 4px; }
</style>
