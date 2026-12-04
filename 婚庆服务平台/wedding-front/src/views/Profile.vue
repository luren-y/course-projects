<template>
  <div class="profile-page">
    <h2 class="page-title">个人中心</h2>
    <div v-if="info" class="profile-card card">
      <div class="avatar">👤</div>
      <div class="base-info">
        <p class="username">{{ info.username }}</p>
        <p class="muted">注册时间:{{ formatTime(info.createTime) }}</p>
      </div>
    </div>

    <div class="card panel">
      <h3>修改昵称</h3>
      <div class="form-row">
        <input v-model="nickname" class="form-input" placeholder="新昵称" style="flex:1;" />
        <button class="btn" @click="saveNickname">保存</button>
      </div>
    </div>

    <div class="card panel">
      <h3>修改密码</h3>
      <div class="form-group">
        <label>原密码</label>
        <input v-model="pwdForm.oldPassword" type="password" class="form-input" />
      </div>
      <div class="form-group">
        <label>新密码</label>
        <input v-model="pwdForm.newPassword" type="password" class="form-input" placeholder="6-20位" />
      </div>
      <div class="form-group">
        <label>确认新密码</label>
        <input v-model="pwdForm.confirmPassword" type="password" class="form-input" />
      </div>
      <button class="btn" @click="savePassword">修改密码</button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getInfo, updateProfile, changePassword } from '../api/user'
import { useUserStore } from '../stores/user'
import { showToast } from '../api/request'

const router = useRouter()
const userStore = useUserStore()
const info = ref(null)
const nickname = ref('')
const pwdForm = ref({ oldPassword: '', newPassword: '', confirmPassword: '' })

function formatTime(t) {
  return t ? String(t).replace('T', ' ').slice(0, 16) : '-'
}

onMounted(async () => {
  info.value = await userStore.fetchInfo()
  if (info.value) nickname.value = info.value.nickname
})

async function saveNickname() {
  if (!nickname.value) return showToast('请输入昵称', 'error')
  try {
    await updateProfile({ nickname: nickname.value })
    info.value.nickname = nickname.value
    showToast('昵称已更新', 'success')
  } catch (e) {}
}

async function savePassword() {
  const { oldPassword, newPassword, confirmPassword } = pwdForm.value
  if (!oldPassword) return showToast('请输入原密码', 'error')
  if (newPassword.length < 6 || newPassword.length > 20) return showToast('新密码长度须为6-20位', 'error')
  if (newPassword !== confirmPassword) return showToast('两次密码不一致', 'error')
  try {
    await changePassword({ oldPassword, newPassword })
    showToast('密码已修改,请重新登录', 'success')
    userStore.logout()
    router.push('/login')
  } catch (e) {}
}
</script>

<style scoped>
.profile-page {
  max-width: 560px;
  margin: 0 auto;
}
.profile-card {
  display: flex;
  align-items: center;
  gap: 18px;
  padding: 22px;
  margin-bottom: 18px;
}
.avatar {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  background: var(--primary-light);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 30px;
}
.username {
  font-size: 18px;
  font-weight: 600;
}
.muted {
  font-size: 13px;
  color: var(--text-light);
}
.panel {
  padding: 22px;
  margin-bottom: 18px;
}
.panel h3 {
  margin-bottom: 14px;
  font-size: 16px;
  color: var(--primary-dark);
}
.form-row {
  display: flex;
  gap: 10px;
}
</style>
