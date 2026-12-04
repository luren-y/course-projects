<template>
  <div class="case-card card" @click="$emit('click')">
    <div class="cover">
      <img :src="item.cover || '/default-case.jpg'" :alt="item.title" loading="lazy" />
    </div>
    <div class="info">
      <h3 class="title">{{ item.title }}</h3>
    </div>
  </div>
</template>

<script setup>
defineProps({ item: { type: Object, required: true } })
defineEmits(['click'])
</script>

<style scoped>
.case-card {
  cursor: pointer;
}
.cover {
  height: 200px;
}
.cover img {
  width: 100%;
  height: 100%;
}
.info {
  padding: 12px;
}
.title {
  font-size: 15px;
  font-weight: 600;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
</style>
