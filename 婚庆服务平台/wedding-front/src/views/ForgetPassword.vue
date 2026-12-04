<template>
  <div class="auth-page">
    <div class="auth-box card">
      <h2 class="auth-title">找回密码</h2>

      <!-- 步骤1:输入用户名 -->
      <template v-if="step === 1">
        <div class="form-group">
          <label>用户名</label>
          <input v-model="username" class="form-input" placeholder="请输入注册用户名" />
        </div>
        <button class="btn" @click="loadQuestions" :disabled="loading">{{ loading ? '查询中...' : '下一步' }}</button>
      </template>

      <!-- 步骤2:回答密保问题 -->
      <template v-else-if="step === 2">
        <p class="step-tip">请回答以下密保问题:</p>
        <div class="form-group">
          <label>{{ questions[0] }}</label>
          <input v-model="answer1" class="form-input" placeholder="答案1" />
        </div>
        <div class="form-group">
          <label>{{ questions[1] }}</label>
          <input v-model="answer2" class="form-input" placeholder="答案2" />
        </div>
        <div class="form-group">
          <label>新密码</label>
          <input v-model="newPassword" type="password" class="form-input" placeholder="6-20位新密码" />
        </div>
        <button class="btn" @click="resetPassword" :disabled="loading">{{ loading ? '提交中...' : '重置密码' }}</button>
        <p class="auth-tip"><a href="javascript:;" @click="step = 1">返回</a></p>
      </template>

      <template v-else>
        <p class="step-tip success">✅ 密码重置成功,请使用新密码登录</p>
        <router-link to="/login" class="btn" style="text-align:center;display:block;">去登录</router-link>
      </template>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { getSecurityQuestions, forgetPassword } from '../api/user'
import { showToast } from '../api/request'

const step = ref(1)
const loading = ref(false)
const username = ref('')
const questions = ref([])
const answer1 = ref('')
const answer2 = ref('')
const newPassword = ref('')

async function loadQuestions() {
  if (!username.value) return showToast('请输入用户名', 'error')
  loading.value = true
  try {
    questions.value = await getSecurityQuestions(username.value)
    step.value = 2
  } catch (e) {
    /* toast已提示 */
  } finally {
    loading.value = false
  }
}

async function resetPassword() {
  if (!answer1.value || !answer2.value) return showToast('请填写密保答案', 'error')
  if (newPassword.value.length < 6 || newPassword.value.length > 20) return showToast('新密码长度须为6-20位', 'error')
  loading.value = true
  try {
    await forgetPassword({
      username: username.value,
      answer1: answer1.value,
      answer2: answer2.value,
      newPassword: newPassword.value
    })
    step.value = 3
  } catch (e) {
    /* toast已提示 */
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-page {
  display: flex;
  justify-content: center;
  padding: 60px 16px;
}
.auth-box {
  width: 100%;
  max-width: 400px;
  padding: 30px 28px;
}
.auth-title {
  text-align: center;
  margin-bottom: 22px;
  color: var(--primary-dark);
}
.step-tip {
  margin-bottom: 14px;
  font-size: 14px;
  color: var(--text-light);
}
.step-tip.success {
  text-align: center;
  color: #388e3c;
  font-size: 16px;
  margin: 20px 0;
}
.auth-tip {
  text-align: center;
  margin-top: 14px;
  font-size: 14px;
}
.auth-tip a {
  color: var(--primary);
}
</style>
