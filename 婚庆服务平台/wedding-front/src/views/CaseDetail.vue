<template>
  <div v-if="item" class="case-detail">
    <div class="gallery card">
      <div class="main-img">
        <img :src="gallery[currentImg] || item.cover" alt="案例图" />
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
    <div class="case-info card">
      <h1 class="title">{{ item.title }}</h1>
      <p class="desc">{{ item.description || '暂无描述' }}</p>
      <button class="btn btn-outline" @click="toggleCollect">
        {{ collected ? '♥ 已收藏' : '♡ 收藏案例' }}
      </button>
    </div>
  </div>
  <div v-else class="loading-tip">加载中...</div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getCaseDetail } from '../api/case'
import { isCollected, collect, uncollect } from '../api/collect'
import { showToast } from '../api/request'

const route = useRoute()
const item = ref(null)
const currentImg = ref(0)
const collected = ref(false)

const gallery = computed(() => {
  if (!item.value) return []
  try {
    const arr = JSON.parse(item.value.images || '[]')
    return Array.isArray(arr) ? arr : []
  } catch {
    return []
  }
})

async function load() {
  try {
    item.value = await getCaseDetail(route.params.id)
    if (localStorage.getItem('wedding_token')) {
      try {
        collected.value = await isCollected({ collectType: 2, targetId: item.value.id })
      } catch (e) {}
    }
  } catch (e) {}
}

async function toggleCollect() {
  if (!localStorage.getItem('wedding_token')) {
    showToast('请先登录', 'error')
    return
  }
  try {
    if (collected.value) {
      await uncollect({ collectType: 2, targetId: item.value.id })
      collected.value = false
      showToast('已取消收藏')
    } else {
      await collect({ collectType: 2, targetId: item.value.id })
      collected.value = true
      showToast('收藏成功', 'success')
    }
  } catch (e) {}
}

onMounted(load)
</script>

<style scoped>
.case-detail {
  max-width: 900px;
  margin: 0 auto;
}
.gallery {
  padding: 14px;
  margin-bottom: 20px;
}
.main-img {
  height: 420px;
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
  width: 80px;
  height: 60px;
  border-radius: 6px;
  cursor: pointer;
  opacity: 0.7;
  border: 2px solid transparent;
}
.thumb.active {
  opacity: 1;
  border-color: var(--primary);
}
.case-info {
  padding: 24px;
}
.title {
  font-size: 22px;
  margin-bottom: 14px;
}
.desc {
  font-size: 14px;
  color: var(--text-main);
  margin-bottom: 18px;
  white-space: pre-wrap;
  line-height: 1.8;
}
</style>
