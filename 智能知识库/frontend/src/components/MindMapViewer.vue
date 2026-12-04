<template>
  <div class="mindmap-wrapper">
    <div class="mindmap-header">
      <el-icon :size="18" color="#3b82f6"><Share /></el-icon>
      <span>思维导图</span>
      <el-button text size="small" @click="toggleFullscreen" style="margin-left: auto;">
        <el-icon>{{ fullscreen ? 'Minimize' : 'FullScreen' }}</el-icon>
      </el-button>
    </div>
    <div class="mindmap-container" :class="{ fullscreen }">
      <div ref="markmapRef" class="mindmap-svg"></div>
    </div>
    <div class="mindmap-footer" v-if="markdown">
      <el-button text size="small" :icon="Download" @click="exportAsText">
        导出为文本
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch, nextTick } from 'vue'
import { Share, Download } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const props = defineProps({
  markdown: { type: String, default: '' },
  title: { type: String, default: '思维导图' }
})

const markmapRef = ref(null)
const fullscreen = ref(false)
let svg = null
let mindmap = null

const toggleFullscreen = () => {
  fullscreen.value = !fullscreen.value
  nextTick(() => renderMindMap())
}

const exportAsText = () => {
  if (!props.markdown) return
  const blob = new Blob([props.markdown], { type: 'text/markdown' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = `${props.title}.md`
  a.click()
  URL.revokeObjectURL(url)
  ElMessage.success('已导出')
}

const renderMindMap = async () => {
  if (!markmapRef.value || !props.markdown) return

  try {
    const { Transformer } = await import('markmap-lib')
    const { Markmap } = await import('markmap-view')

    const transformer = new Transformer()
    const { root } = transformer.transform(props.markdown)

    // 清除旧的 SVG 内容
    markmapRef.value.innerHTML = ''

    // 创建新的 SVG
    const svgEl = document.createElementNS('http://www.w3.org/2000/svg', 'svg')
    svgEl.setAttribute('width', '100%')
    svgEl.setAttribute('height', '100%')
    markmapRef.value.appendChild(svgEl)

    Markmap.create(svgEl, {
      colorFreezeLevel: 2,
      duration: 500,
      maxWidth: 300,
      nodeMinHeight: 24,
      spacingVertical: 8,
      spacingHorizontal: 40,
      zoom: true,
      pan: true
    }, root)
  } catch (e) {
    console.error('MindMap render error:', e)
  }
}

watch(() => props.markdown, () => {
  nextTick(() => renderMindMap())
})

onMounted(() => {
  nextTick(() => renderMindMap())
})
</script>

<style scoped>
.mindmap-wrapper {
  border: 1px solid var(--border-color, #e8e8e8);
  border-radius: 12px;
  overflow: hidden;
  margin: 8px 0;
  background: var(--card-bg, #fff);
}
.mindmap-header {
  display: flex; align-items: center; gap: 6px;
  padding: 8px 14px; font-size: 13px; font-weight: 500;
  border-bottom: 1px solid var(--border-color, #e8e8e8);
  background: var(--bg-tertiary, #fafafa);
}
.mindmap-container {
  height: 360px; overflow: hidden; position: relative;
  transition: all 0.3s;
}
.mindmap-container.fullscreen {
  height: 500px;
}
.mindmap-svg {
  width: 100%; height: 100%;
}
.mindmap-footer {
  padding: 6px 14px;
  border-top: 1px solid var(--border-color, #e8e8e8);
  display: flex; justify-content: flex-end;
}
:deep(.markmap-foreign) {
  font-size: 13px !important;
}
</style>
