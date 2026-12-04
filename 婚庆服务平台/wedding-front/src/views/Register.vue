<template>
  <div class="auth-page">
    <div class="auth-box card">
      <h2 class="auth-title">注册账号</h2>
      <form @submit.prevent="handleRegister">
        <div class="form-group">
          <label>用户名</label>
          <input v-model="form.username" class="form-input" placeholder="3-20位字符" />
        </div>
        <div class="form-group">
          <label>密码</label>
          <input v-model="form.password" type="password" class="form-input" placeholder="6-20位" />
        </div>
        <div class="form-group">
          <label>确认密码</label>
          <input v-model="form.confirmPassword" type="password" class="form-input" placeholder="再次输入密码" />
        </div>
        <div class="form-group">
          <label>昵称</label>
          <input v-model="form.nickname" class="form-input" placeholder="您的称呼" />
        </div>
        <div class="form-group">
          <label>密保问题1</label>
          <select v-model="form.question1" class="form-select">
            <option value="">请选择问题</option>
            <option>你母亲的姓氏是什么?</option>
            <option>你小学的名字是什么?</option>
            <option>你养的第一只宠物叫什么?</option>
            <option>你的出生城市是哪里?</option>
          </select>
        </div>
        <div class="form-group">
          <label>密保答案1</label>
          <input v-model="form.answer1" class="form-input" placeholder="答案" />
        </div>
        <div class="form-group">
          <label>密保问题2</label>
          <select v-model="form.question2" class="form-select">
            <option value="">请选择问题</option>
            <option>你母亲的姓氏是什么?</option>
            <option>你小学的名字是什么?</option>
            <option>你养的第一只宠物叫什么?</option>
            <option>你的出生城市是哪里?</option>
          </select>
        </div>
        <div class="form-group">
          <label>密保答案2</label>
          <input v-model="form.answer2" class="form-input" placeholder="答案" />
        </div>
        <button class="btn" type="submit" :disabled="loading">{{ loading ? '注册中...' : '注 册' }}</button>
      </form>
      <p class="auth-tip">已有账号?<router-link to="/login">去登录</router-link></p>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { register } from '../api/user'
import { showToast } from '../api/request'

const router = useRouter()
const loading = ref(false)
const form = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  nickname: '',
  question1: '',
  question2: '',
  answer1: '',
  answer2: ''
})

async function handleRegister() {
  const { username, password, confirmPassword, nickname, question1, question2, answer1, answer2 } = form
  if (username.length < 3 || username.length > 20) return showToast('用户名长度须为3-20位', 'error')
  if (password.length < 6 || password.length > 20) return showToast('密码长度须为6-20位', 'error')
  if (password !== confirmPassword) return showToast('两次密码不一致', 'error')
  if (!nickname) return showToast('请填写昵称', 'error')
  if (!question1 || !question2) return showToast('请选择密保问题', 'error')
  if (!answer1 || !answer2) return showToast('请填写密保答案', 'error')
  if (question1 === question2) return showToast('两个密保问题不能相同', 'error')

  loading.value = true
  try {
    await register({ username, password, nickname, question1, question2, answer1, answer2 })
    showToast('注册成功,请登录', 'success')
    router.push('/login')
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
  padding: 40px 16px;
}
.auth-box {
  width: 100%;
  max-width: 420px;
  padding: 30px 28px;
}
.auth-title {
  text-align: center;
  margin-bottom: 22px;
  color: var(--primary-dark);
}
.auth-tip {
  text-align: center;
  margin-top: 16px;
  font-size: 14px;
  color: var(--text-light);
}
.auth-tip a {
  color: var(--primary);
}
</style>
