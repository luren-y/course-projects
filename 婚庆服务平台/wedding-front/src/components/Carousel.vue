<template>
  <div class="carousel" v-if="items.length">
    <div class="slides" :style="{ transform: `translateX(-${current * 100}%)` }">
      <div class="slide" v-for="(item, i) in items" :key="i">
        <a :href="linkUrl(item)" @click.prevent="goLink(item)">
          <img :src="item.imageUrl || item.cover" alt="banner" />
        </a>
      </div>
    </div>
    <button class="arrow left" @click="prev">‹</button>
    <button class="arrow right" @click="next">›</button>
    <div class="dots">
      <span
        v-for="(item, i) in items"
        :key="i"
        class="dot"
        :class="{ active: i === current }"
        @click="current = i"
      ></span>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'

const props = defineProps({ items: { type: Array, default: () => [] } })
const router = useRouter()
const current = ref(0)
let timer = null

function next() {
  current.value = (current.value + 1) % props.items.length
}
function prev() {
  current.value = (current.value - 1 + props.items.length) % props.items.length
}
function linkUrl(item) {
  if (item.linkType === 1 && item.targetId) return `/package/${item.targetId}`
  if (item.linkType === 2 && item.targetId) return `/case/${item.targetId}`
  return '#'
}
function goLink(item) {
  const url = linkUrl(item)
  if (url !== '#') router.push(url)
}

onMounted(() => {
  timer = setInterval(next, 4000)
})
onUnmounted(() => clearInterval(timer))
</script>

<style scoped>
.carousel {
  position: relative;
  border-radius: var(--radius);
  overflow: hidden;
  margin-bottom: 24px;
}
.slides {
  display: flex;
  transition: transform 0.5s ease;
}
.slide {
  min-width: 100%;
  height: 320px;
}
.slide img {
  width: 100%;
  height: 100%;
}
.arrow {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  background: rgba(255, 255, 255, 0.7);
  border: none;
  width: 36px;
  height: 36px;
  border-radius: 50%;
  font-size: 20px;
  cursor: pointer;
  color: var(--text-main);
}
.arrow.left { left: 12px; }
.arrow.right { right: 12px; }
.dots {
  position: absolute;
  bottom: 12px;
  left: 0;
  right: 0;
  display: flex;
  justify-content: center;
  gap: 8px;
}
.dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.6);
  cursor: pointer;
}
.dot.active {
  background: #fff;
  width: 18px;
  border-radius: 4px;
}
@media (max-width: 768px) {
  .slide { height: 180px; }
}
</style>
