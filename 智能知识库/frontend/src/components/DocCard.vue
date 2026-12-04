<template>
  <el-card class="doc-card" shadow="hover">
    <div class="doc-card-content" @click="goToDetail">
      <div class="doc-type-badge">
        <el-tag :type="tagType" size="small" effect="plain">
          {{ doc.file_type || 'md' }}
        </el-tag>
      </div>
      <h3 class="doc-title">{{ doc.title }}</h3>
      <p class="doc-summary">{{ doc.summary || '暂无摘要' }}</p>
      <div class="doc-tags" v-if="doc.tags?.length">
        <el-tag v-for="tag in doc.tags" :key="tag.id" size="small"
          :color="tag.color" style="color: #fff; border: none; margin-right: 4px;">
          {{ tag.name }}
        </el-tag>
      </div>
      <div class="doc-meta">
        <span style="font-size: 12px; color: var(--text-tertiary);">
          <el-icon :size="12"><Calendar /></el-icon> {{ formatDate(doc.updated_at) }}
        </span>
        <el-tag size="small" :type="doc.status === 'published' ? 'success' : 'info'">
          {{ doc.status === 'published' ? '已发布' : '草稿' }}
        </el-tag>
      </div>
    </div>
    <div class="doc-actions">
      <el-button text type="primary" size="small" @click="goToDetail">
        <el-icon><View /></el-icon> 查看
      </el-button>
      <el-button text type="primary" size="small" @click="$emit('index', doc)" :icon="MagicStick">
        索引RAG
      </el-button>
      <el-button text type="danger" size="small" @click="$emit('delete', doc)" :icon="Delete">
        删除
      </el-button>
    </div>
  </el-card>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { Calendar, View, MagicStick, Delete } from '@element-plus/icons-vue'

const props = defineProps({ doc: { type: Object, required: true } })
defineEmits(['view', 'index', 'delete'])
const router = useRouter()

const tagType = computed(() => {
  const ft = props.doc.file_type
  if (!ft || ft === 'md' || ft === 'txt') return 'info'
  if (ft === 'pdf') return 'danger'
  if (ft === 'docx') return 'success'
  return 'info'
})

const formatDate = (d) => d ? new Date(d).toLocaleDateString('zh-CN') : ''

const goToDetail = () => {
  const kbId = props.doc.knowledge_base_id
  if (kbId) {
    router.push(`/knowledge/${kbId}/documents/${props.doc.id}`)
  }
}
</script>

<style scoped>
.doc-card {
  display: flex; flex-direction: column; border-radius: 12px;
  transition: all 0.3s; border: 1px solid var(--border-color);
}
.doc-card:hover { border-color: #3b82f6; box-shadow: 0 8px 24px rgba(0,0,0,0.06); }
.doc-card-content {
  flex: 1; cursor: pointer; padding: 16px; min-height: 160px;
}
.doc-type-badge { margin-bottom: 8px; }
.doc-title { font-size: 16px; margin-bottom: 8px; font-weight: 500; color: var(--text-primary); }
.doc-summary {
  font-size: 13px; color: var(--text-secondary); line-height: 1.5;
  display: -webkit-box; -webkit-line-clamp: 3; -webkit-box-orient: vertical; overflow: hidden;
  margin-bottom: 12px;
}
.doc-tags { margin-bottom: 8px; }
.doc-meta { display: flex; justify-content: space-between; align-items: center; }
.doc-actions {
  border-top: 1px solid var(--border-light);
  padding: 8px 12px; display: flex; gap: 4px;
}
</style>
