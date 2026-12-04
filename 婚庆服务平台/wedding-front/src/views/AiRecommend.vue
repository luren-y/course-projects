<template>
  <div class="ai-page">
    <h2 class="page-title">🤖 AI 智能套餐推荐</h2>

    <!-- 表单 -->
    <div class="form-card card">
      <div class="form-group">
        <label>预算(元)</label>
        <input v-model.number="form.budget" type="number" min="1" class="form-input" placeholder="如 30000" />
      </div>
      <div class="form-group">
        <label>婚礼风格</label>
        <select v-model="form.style" class="form-select">
          <option value="">不限制</option>
          <option>中式</option>
          <option>西式</option>
          <option>户外</option>
          <option>教堂</option>
          <option>草坪</option>
        </select>
      </div>
      <div class="form-group">
        <label>宾客人数</label>
        <input v-model.number="form.guestCount" type="number" min="1" class="form-input" placeholder="如 200" />
      </div>
      <button class="btn" @click="doRecommend" :disabled="loading">
        {{ loading ? 'AI 思考中...' : '🎯 开始智能推荐' }}
      </button>
    </div>

    <!-- 降级提示 -->
    <div v-if="result && result.fallback" class="fallback-tip">
      ⚠️ AI 服务暂不可用,已为您切换到智能规则推荐
    </div>

    <!-- 结果 -->
    <div v-if="loading" class="loading-tip">AI 正在为您匹配最合适的套餐...</div>
    <div v-else-if="result && !result.items.length" class="empty-tip">
      暂无匹配的套餐,请调整预算或人数后重试
    </div>
    <div v-else-if="result" class="result-list">
      <div v-for="(item, i) in result.items" :key="item.packageId" class="result-item card" @click="$router.push(`/package/${item.packageId}`)">
        <div class="rank">Top{{ i + 1 }}</div>
        <img :src="item.cover" class="item-cover" alt="" loading="lazy" />
        <div class="item-info">
          <h3>{{ item.name }}</h3>
          <div class="score-row">
            <span class="score-label">匹配度</span>
            <div class="score-bar">
              <div class="score-fill" :style="{ width: item.matchScore + '%' }"></div>
            </div>
            <span class="score-num">{{ item.matchScore }}%</span>
          </div>
          <p class="reason">💡 {{ item.reason }}</p>
          <p class="price">¥{{ formatPrice(item.price) }}</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { aiRecommend } from '../api/ai'
import { showToast } from '../api/request'

const form = reactive({ budget: null, style: '', guestCount: null })
const loading = ref(false)
const result = ref(null)

function formatPrice(v) {
  return Number(v || 0).toLocaleString('zh-CN')
}

async function doRecommend() {
  if (!form.budget || form.budget < 1) return showToast('请填写预算', 'error')
  if (!form.guestCount || form.guestCount < 1) return showToast('请填写宾客人数', 'error')
  loading.value = true
  result.value = null
  try {
    result.value = await aiRecommend({
      budget: form.budget,
      style: form.style || undefined,
      guestCount: form.guestCount
    })
  } catch (e) {
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.ai-page {
  max-width: 760px;
  margin: 0 auto;
}
.form-card {
  padding: 24px;
  margin-bottom: 20px;
}
.fallback-tip {
  background: #fff8e1;
  color: #f57f17;
  padding: 10px 16px;
  border-radius: 10px;
  font-size: 13px;
  margin-bottom: 16px;
}
.result-item {
  display: flex;
  gap: 16px;
  padding: 16px;
  margin-bottom: 14px;
  cursor: pointer;
  position: relative;
}
.rank {
  position: absolute;
  top: 12px;
  left: 12px;
  background: var(--primary);
  color: #fff;
  border-radius: 8px;
  padding: 2px 10px;
  font-size: 12px;
  z-index: 1;
}
.item-cover {
  width: 130px;
  height: 100px;
  border-radius: 8px;
  flex-shrink: 0;
}
.item-info {
  flex: 1;
}
.item-info h3 {
  font-size: 16px;
  margin-bottom: 8px;
}
.score-row {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
}
.score-label {
  font-size: 12px;
  color: var(--text-light);
}
.score-bar {
  flex: 1;
  height: 8px;
  background: #f3e0e8;
  border-radius: 4px;
  overflow: hidden;
}
.score-fill {
  height: 100%;
  background: linear-gradient(90deg, var(--primary), var(--primary-dark));
  border-radius: 4px;
  transition: width 0.6s;
}
.score-num {
  font-size: 13px;
  font-weight: 600;
  color: var(--primary-dark);
  width: 42px;
}
.reason {
  font-size: 13px;
  color: var(--text-light);
}
.price {
  margin-top: 6px;
  font-size: 16px;
  font-weight: 700;
  color: var(--primary-dark);
}
</style>
