<template>
  <div class="pkg-card card" @click="$emit('click')">
    <div class="cover">
      <img :src="pkg.cover || '/default-pkg.jpg'" :alt="pkg.name" loading="lazy" />
      <span class="price">¥{{ formatPrice(pkg.price) }}</span>
    </div>
    <div class="info">
      <h3 class="name">{{ pkg.name }}</h3>
      <div class="tags">
        <span class="tag">{{ pkg.styleTag || '通用' }}</span>
        <span class="tag">{{ pkg.minGuests }}~{{ pkg.maxGuests }}人</span>
      </div>
      <div class="meta">
        <span>🔥 热度 {{ pkg.hot || 0 }}</span>
        <span>👁 {{ pkg.viewCount || 0 }}</span>
      </div>
    </div>
  </div>
</template>

<script setup>
defineProps({ pkg: { type: Object, required: true } })
defineEmits(['click'])

function formatPrice(v) {
  return Number(v || 0).toLocaleString('zh-CN')
}
</script>

<style scoped>
.pkg-card {
  cursor: pointer;
}
.cover {
  position: relative;
  height: 180px;
}
.cover img {
  width: 100%;
  height: 100%;
}
.price {
  position: absolute;
  left: 0;
  bottom: 0;
  background: rgba(216, 112, 147, 0.9);
  color: #fff;
  padding: 4px 12px;
  font-size: 14px;
  font-weight: 600;
  border-radius: 0 10px 0 0;
}
.info {
  padding: 12px;
}
.name {
  font-size: 15px;
  font-weight: 600;
  margin-bottom: 8px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.meta {
  margin-top: 10px;
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: var(--text-light);
}
</style>
