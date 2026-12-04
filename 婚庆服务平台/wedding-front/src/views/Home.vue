<template>
  <div>
    <!-- 轮播图 -->
    <Carousel :items="banners" />

    <!-- 热门套餐 -->
    <section class="section">
      <div class="section-head">
        <h2 class="section-title">🔥 热门套餐</h2>
        <router-link to="/package" class="more">查看更多 →</router-link>
      </div>
      <div class="grid-3">
        <PackageCard v-for="p in hotPackages" :key="p.id" :pkg="p" @click="$router.push(`/package/${p.id}`)" />
      </div>
    </section>

    <!-- 精选案例 -->
    <section class="section">
      <div class="section-head">
        <h2 class="section-title">✨ 精选案例</h2>
        <router-link to="/case" class="more">查看更多 →</router-link>
      </div>
      <div class="grid-4">
        <CaseCard v-for="c in cases" :key="c.id" :item="c" @click="$router.push(`/case/${c.id}`)" />
      </div>
    </section>

    <!-- 快捷入口 -->
    <section class="section quick-section">
      <div class="quick-card card" @click="$router.push('/ai/recommend')">
        <div class="quick-icon">🤖</div>
        <h3>AI 智能推荐</h3>
        <p>输入预算与风格,AI为您挑选最合适的婚庆套餐</p>
      </div>
      <div class="quick-card card" @click="$router.push('/knowledge/chat')">
        <div class="quick-icon">💬</div>
        <h3>备婚问答</h3>
        <p>备婚难题,智能问答助手为您解答</p>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import Carousel from '../components/Carousel.vue'
import PackageCard from '../components/PackageCard.vue'
import CaseCard from '../components/CaseCard.vue'
import { getBanners } from '../api/banner'
import { getHotPackages } from '../api/package'
import { getCaseList } from '../api/case'

const banners = ref([])
const hotPackages = ref([])
const cases = ref([])

onMounted(async () => {
  try { banners.value = (await getBanners()) || [] } catch (e) {}
  try { hotPackages.value = (await getHotPackages()) || [] } catch (e) {}
  try { cases.value = ((await getCaseList({ page: 1, size: 4 }))?.records) || [] } catch (e) {}
})
</script>

<style scoped>
.section {
  margin-bottom: 32px;
}
.section-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}
.section-title {
  font-size: 20px;
  color: var(--text-main);
}
.more {
  color: var(--primary);
  font-size: 14px;
}
.quick-section {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 18px;
}
.quick-card {
  padding: 26px;
  text-align: center;
  cursor: pointer;
}
.quick-icon {
  font-size: 36px;
  margin-bottom: 10px;
}
.quick-card h3 {
  margin-bottom: 8px;
  color: var(--primary-dark);
}
.quick-card p {
  font-size: 13px;
  color: var(--text-light);
}
@media (max-width: 768px) {
  .quick-section {
    grid-template-columns: 1fr;
  }
}
</style>
