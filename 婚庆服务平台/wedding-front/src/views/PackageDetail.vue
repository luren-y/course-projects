<template>
  <div v-if="pkg" class="pkg-page">
    <div class="detail-layout">
      <!-- 左:图集 -->
      <div class="gallery card">
        <div class="main-img">
          <img :src="gallery[currentImg] || pkg.cover" alt="套餐图" />
        </div>
        <div class="thumbs" v-if="gallery.length > 1">
          <img
            v-for="(g, i) in gallery"
            :key="i"
            :src="g"
            class="thumb"
            :class="{ active: i === currentImg }"
            @click="currentImg = i"
            loading="lazy"
          />
        </div>
      </div>

      <!-- 右:信息 -->
      <div class="info card">
        <h1 class="name">{{ pkg.name }}</h1>
        <div class="price-row">
          <span class="price">¥{{ formatPrice(pkg.price) }}</span>
          <span class="tag">{{ pkg.styleTag || '通用' }}</span>
        </div>
        <div class="meta-row">
          <span>👥 {{ pkg.minGuests }}~{{ pkg.maxGuests }}人</span>
          <span>🔥 热度 {{ pkg.hot || 0 }}</span>
          <span>👁 {{ pkg.viewCount || 0 }} 次浏览</span>
        </div>
        <div class="service">
          <h3>服务内容</h3>
          <p>{{ pkg.serviceContent || '暂无描述' }}</p>
        </div>
        <div class="actions">
          <button class="btn btn-outline" @click="toggleCollect">
            {{ collected ? '♥ 已收藏' : '♡ 收藏' }}
          </button>
          <button class="btn" @click="showBookModal = true">立即预约</button>
        </div>
      </div>
    </div>

    <!-- 用户评价 -->
    <section class="review-section card">
      <div class="review-head">
        <h2 class="review-title">💬 用户评价</h2>
        <div class="review-summary" v-if="stats.total > 0">
          <span class="stars-big">{{ starText(stats.avg) }}</span>
          <span class="avg-num">{{ stats.avg }}</span>
          <span class="count">({{ stats.total }} 条评价)</span>
        </div>
        <div class="review-summary" v-else>
          <span class="muted">暂无评价</span>
        </div>
      </div>

      <!-- 发表评价 -->
      <div class="review-form" v-if="loggedIn">
        <template v-if="checkState && checkState.canReview">
          <div class="rate-row">
            <span class="rate-label">我的评分:</span>
            <span
              v-for="n in 5"
              :key="n"
              class="star-select"
              :class="{ active: n <= reviewForm.rating }"
              @click="reviewForm.rating = n"
            >★</span>
          </div>
          <textarea
            v-model="reviewForm.content"
            class="form-textarea"
            placeholder="分享您的真实体验,帮助其他新人选择~"
            maxlength="500"
          ></textarea>
          <button class="btn" @click="submitReview" :disabled="submitting">
            {{ submitting ? '提交中...' : '发表评价' }}
          </button>
        </template>
        <p v-else-if="checkState && checkState.reviewed" class="review-tip">✅ 您已评价过该套餐,感谢您的分享~</p>
        <p v-else-if="checkState && !checkState.hasFinishedOrder" class="review-tip">
          🔒 完成该套餐的预约订单后可发表评价(在「我的预约」中查看订单进度)
        </p>
      </div>
      <p v-else class="review-tip">登录并完成该套餐的订单后,即可发表评价。</p>

      <!-- 评价列表 -->
      <div class="review-list">
        <div v-if="!reviews.length" class="empty">还没有评价,等您来写第一条~</div>
        <div v-for="r in reviews" :key="r.id" class="review-item">
          <div class="review-item-head">
            <span class="avatar-sm">👤 {{ (r.nickname || '匿名') }}</span>
            <span class="stars-sm">{{ starText(r.rating) }}</span>
            <span class="time">{{ formatTime(r.createTime) }}</span>
          </div>
          <p class="review-content">{{ r.content }}</p>
        </div>
        <div class="pagination" v-if="reviewTotal > reviewSize">
          <button class="page-btn" :disabled="reviewPage <= 1" @click="goReview(reviewPage - 1)">上一页</button>
          <button class="page-btn" :disabled="reviewPage * reviewSize >= reviewTotal" @click="goReview(reviewPage + 1)">下一页</button>
        </div>
      </div>
    </section>

    <!-- 预约弹窗 -->
    <div class="modal-mask" v-if="showBookModal" @click.self="showBookModal = false">
      <div class="modal-box">
        <h3 class="modal-title">预约「{{ pkg.name }}」</h3>
        <div class="form-group">
          <label>婚礼日期</label>
          <input v-model="bookForm.weddingDate" type="date" class="form-input" />
        </div>
        <div class="form-group">
          <label>宾客人数</label>
          <input v-model.number="bookForm.guestCount" type="number" min="1" class="form-input" placeholder="预计到场人数" />
        </div>
        <div class="form-group">
          <label>备注</label>
          <textarea v-model="bookForm.remark" class="form-textarea" placeholder="选填"></textarea>
        </div>
        <div class="modal-footer">
          <button class="btn btn-outline" @click="showBookModal = false">取消</button>
          <button class="btn" @click="submitBook" :disabled="booking">确认预约</button>
        </div>
      </div>
    </div>
  </div>
  <div v-else class="loading-tip">加载中...</div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getPackageDetail } from '../api/package'
import { isCollected, collect, uncollect } from '../api/collect'
import { submitBook as submitBookApi } from '../api/book'
import { getReviews, getReviewStats, checkReview, submitReview as submitReviewApi } from '../api/review'
import { showToast } from '../api/request'

const route = useRoute()
const pkg = ref(null)
const currentImg = ref(0)
const collected = ref(false)
const showBookModal = ref(false)
const booking = ref(false)

const loggedIn = computed(() => !!localStorage.getItem('wedding_token'))

// 评价数据
const reviews = ref([])
const stats = ref({ avg: 0, total: 0 })
const checkState = ref(null)
const reviewForm = ref({ rating: 5, content: '' })
const submitting = ref(false)
const reviewPage = ref(1)
const reviewSize = 10
const reviewTotal = ref(0)

const gallery = computed(() => {
  if (!pkg.value) return []
  try {
    const arr = JSON.parse(pkg.value.images || '[]')
    return Array.isArray(arr) ? arr : []
  } catch {
    return []
  }
})

function formatPrice(v) {
  return Number(v || 0).toLocaleString('zh-CN')
}

function starText(score) {
  const n = Math.round(Number(score || 0))
  return '★★★★★'.slice(0, n) + '☆☆☆☆☆'.slice(0, 5 - n)
}

function formatTime(t) {
  return t ? String(t).replace('T', ' ').slice(0, 16) : '-'
}

const bookForm = ref({
  weddingDate: '',
  guestCount: null,
  remark: ''
})

async function load() {
  try {
    pkg.value = await getPackageDetail(route.params.id)
    const id = pkg.value.id
    await loadReviews(id)
    await loadStats(id)
    if (loggedIn.value) {
      try { collected.value = await isCollected({ collectType: 1, targetId: id }) } catch (e) {}
      try { checkState.value = await checkReview(id) } catch (e) {}
    }
  } catch (e) {}
}

async function loadReviews(id, page = 1) {
  try {
    const data = await getReviews(id, { page, size: reviewSize })
    reviews.value = data.records || []
    reviewTotal.value = data.total || 0
    reviewPage.value = page
  } catch (e) {}
}

async function loadStats(id) {
  try {
    stats.value = await getReviewStats(id)
  } catch (e) {}
}

function goReview(p) {
  if (p < 1) return
  loadReviews(pkg.value.id, p)
}

async function submitReview() {
  const content = reviewForm.value.content.trim()
  if (!content) return showToast('请填写评价内容', 'error')
  submitting.value = true
  try {
    await submitReviewApi({
      packageId: pkg.value.id,
      rating: reviewForm.value.rating,
      content
    })
    showToast('评价发表成功,感谢您的分享!', 'success')
    reviewForm.value.content = ''
    reviewForm.value.rating = 5
    checkState.value = null
    await loadStats(pkg.value.id)
    await loadReviews(pkg.value.id, 1)
    try { checkState.value = await checkReview(pkg.value.id) } catch (e) {}
  } catch (e) {
    /* toast 已提示 */
  } finally {
    submitting.value = false
  }
}

async function toggleCollect() {
  if (!localStorage.getItem('wedding_token')) {
    showToast('请先登录', 'error')
    return
  }
  try {
    if (collected.value) {
      await uncollect({ collectType: 1, targetId: pkg.value.id })
      collected.value = false
      showToast('已取消收藏')
    } else {
      await collect({ collectType: 1, targetId: pkg.value.id })
      collected.value = true
      showToast('收藏成功', 'success')
    }
  } catch (e) {}
}

async function submitBook() {
  if (!localStorage.getItem('wedding_token')) {
    showToast('请先登录', 'error')
    return
  }
  if (!bookForm.value.weddingDate) return showToast('请选择婚礼日期', 'error')
  if (!bookForm.value.guestCount || bookForm.value.guestCount < 1) return showToast('请填写宾客人数', 'error')
  booking.value = true
  try {
    await submitBookApi({
      packageId: pkg.value.id,
      weddingDate: bookForm.value.weddingDate,
      guestCount: bookForm.value.guestCount,
      remark: bookForm.value.remark
    })
    showToast('预约提交成功!', 'success')
    showBookModal.value = false
  } catch (e) {
  } finally {
    booking.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.pkg-page {
  max-width: 1080px;
  margin: 0 auto;
}
.detail-layout {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 22px;
  margin-bottom: 22px;
}
.gallery {
  padding: 14px;
}
.main-img {
  height: 340px;
  border-radius: 10px;
  overflow: hidden;
}
.main-img img {
  width: 100%;
  height: 100%;
}
.thumbs {
  display: flex;
  gap: 8px;
  margin-top: 10px;
}
.thumb {
  width: 70px;
  height: 52px;
  border-radius: 6px;
  cursor: pointer;
  opacity: 0.7;
  border: 2px solid transparent;
}
.thumb.active {
  opacity: 1;
  border-color: var(--primary);
}
.info {
  padding: 24px;
}
.name {
  font-size: 22px;
  margin-bottom: 14px;
}
.price-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}
.price {
  font-size: 26px;
  font-weight: 700;
  color: var(--primary-dark);
}
.meta-row {
  display: flex;
  gap: 18px;
  font-size: 13px;
  color: var(--text-light);
  margin-bottom: 18px;
  flex-wrap: wrap;
}
.service h3 {
  font-size: 16px;
  margin-bottom: 8px;
  color: var(--primary-dark);
}
.service p {
  font-size: 14px;
  color: var(--text-main);
  white-space: pre-wrap;
}
.actions {
  display: flex;
  gap: 12px;
  margin-top: 22px;
}
/* 评价区 */
.review-section {
  padding: 20px 24px;
  margin-bottom: 22px;
}
.review-head {
  display: flex;
  align-items: baseline;
  gap: 14px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}
.review-title {
  font-size: 18px;
  color: var(--primary-dark);
}
.stars-big {
  color: #f5a623;
  font-size: 16px;
  letter-spacing: 2px;
}
.avg-num {
  font-size: 18px;
  font-weight: 700;
  color: var(--primary-dark);
}
.count {
  font-size: 12px;
  color: var(--text-light);
}
.muted {
  color: var(--text-light);
  font-size: 13px;
}
.review-form {
  background: #fdf6f9;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 18px;
}
.rate-row {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 10px;
}
.rate-label {
  font-size: 14px;
}
.star-select {
  font-size: 24px;
  color: #ddd;
  cursor: pointer;
  transition: color 0.15s;
  line-height: 1;
}
.star-select.active {
  color: #f5a623;
}
.review-tip {
  background: #fdf6f9;
  color: var(--text-light);
  font-size: 13px;
  padding: 10px 14px;
  border-radius: 10px;
  margin-bottom: 16px;
}
.review-item {
  border-bottom: 1px dashed #f3e0e8;
  padding: 12px 2px;
}
.review-item:last-child {
  border-bottom: none;
}
.review-item-head {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 6px;
}
.avatar-sm {
  font-size: 14px;
  font-weight: 600;
}
.stars-sm {
  color: #f5a623;
  font-size: 13px;
  letter-spacing: 1px;
}
.time {
  margin-left: auto;
  font-size: 12px;
  color: var(--text-light);
}
.review-content {
  font-size: 14px;
  color: var(--text-main);
  line-height: 1.7;
}
.empty {
  text-align: center;
  color: var(--text-light);
  font-size: 13px;
  padding: 20px 0;
}
</style>
