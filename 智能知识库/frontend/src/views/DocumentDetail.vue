<template>
  <div class="doc-detail-page" v-loading="loading">
    <!-- 面包屑导航 -->
    <div class="breadcrumb">
      <el-button text @click="$router.push('/knowledge')">
        <el-icon><FolderOpened /></el-icon> 知识库
      </el-button>
      <el-icon><ArrowRight /></el-icon>
      <el-button text @click="$router.push(`/knowledge/${kbId}/documents`)">
        {{ kbName }}
      </el-button>
      <el-icon><ArrowRight /></el-icon>
      <span class="current-doc">{{ doc?.title }}</span>
    </div>

    <!-- 文档内容区域 -->
    <div class="doc-content-wrapper" v-if="doc">
      <!-- 主内容 -->
      <div class="doc-main">
        <div class="doc-title-section">
          <h1>{{ doc.title }}</h1>
          <div class="doc-actions">
            <el-button text :icon="EditPen" @click="editing = !editing">
              {{ editing ? '取消编辑' : '编辑' }}
            </el-button>
            <el-dropdown trigger="click" @command="handleAICommand">
              <el-button text :icon="MagicStick">
                AI 处理 <el-icon><ArrowDown /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="summarize"><el-icon :size="14"><MagicStick /></el-icon> 全文摘要</el-dropdown-item>
                  <el-dropdown-item command="paragraph-summary"><el-icon :size="14"><MagicStick /></el-icon> 段落摘要与重点提取</el-dropdown-item>
                  <el-dropdown-item command="chapter-split"><el-icon :size="14"><Files /></el-icon> 智能分章节与知识卡片</el-dropdown-item>
                  <el-dropdown-item command="ai-mindmap"><el-icon :size="14"><Share /></el-icon> 生成思维导图</el-dropdown-item>
                  <el-dropdown-item divided command="polish"><el-icon :size="14"><EditPen /></el-icon> 内容润色</el-dropdown-item>
                  <el-dropdown-item command="rewrite"><el-icon :size="14"><EditPen /></el-icon> 内容改写</el-dropdown-item>
                  <el-dropdown-item command="expand"><el-icon :size="14"><Plus /></el-icon> 内容扩写</el-dropdown-item>
                  <el-dropdown-item command="simplify"><el-icon :size="14"><Minus /></el-icon> 内容精简</el-dropdown-item>
                  <el-dropdown-item divided command="correct"><el-icon :size="14"><Select /></el-icon> 自动纠错</el-dropdown-item>
                  <el-dropdown-item command="extract-knowledge"><el-icon :size="14"><Collection /></el-icon> 知识点抽取</el-dropdown-item>
                  <el-dropdown-item divided command="translate-en"><el-icon :size="14"><ChatDotRound /></el-icon> 翻译成英文</el-dropdown-item>
                  <el-dropdown-item command="translate-ja"><el-icon :size="14"><ChatDotRound /></el-icon> 翻译成日文</el-dropdown-item>
                  <el-dropdown-item command="translate-ko"><el-icon :size="14"><ChatDotRound /></el-icon> 翻译成韩文</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
            <el-button text :icon="Download" @click="exportDoc">
              导出
            </el-button>
            <el-button text type="danger" :icon="Delete" @click="handleDelete">
              删除
            </el-button>
          </div>
        </div>

        <!-- 编辑模式 -->
        <div v-if="editing" class="edit-area">
          <el-input
            v-model="editContent"
            type="textarea"
            :rows="20"
            style="font-family: monospace; font-size: 14px;"
          />
          <div style="margin-top: 12px; display: flex; gap: 8px;">
            <el-button type="primary" :loading="saving" @click="saveEdit">保存</el-button>
            <el-button @click="editing = false; editContent = doc.content">取消</el-button>
          </div>
        </div>

        <!-- 查看模式：Markdown 渲染 -->
        <div v-else class="rendered-content">
          <div v-if="isMarkdown" class="markdown-body" v-html="renderMarkdown(doc.content)"></div>
          <pre v-else class="plain-text">{{ doc.content || '暂无内容' }}</pre>
        </div>
      </div>

      <!-- 侧边信息栏 -->
      <div class="doc-sidebar">
        <el-card shadow="never" class="info-card">
          <template #header><span>文档信息</span></template>
          <div class="info-item">
            <span class="info-label">类型</span>
            <el-tag size="small" :type="getTagType(doc.file_type)">{{ doc.file_type || 'text' }}</el-tag>
          </div>
          <div class="info-item" v-if="doc.file_size">
            <span class="info-label">大小</span>
            <span class="info-value">{{ (doc.file_size / 1024).toFixed(1) }} KB</span>
          </div>
          <div class="info-item">
            <span class="info-label">状态</span>
            <el-tag size="small" :type="doc.status === 'published' ? 'success' : 'info'">
              {{ doc.status === 'published' ? '已发布' : '草稿' }}
            </el-tag>
          </div>
          <div class="info-item">
            <span class="info-label">创建</span>
            <span class="info-value">{{ formatDateTime(doc.created_at) }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">更新</span>
            <span class="info-value">{{ formatDateTime(doc.updated_at) }}</span>
          </div>
        </el-card>

        <el-card shadow="never" class="info-card" v-if="doc.tags?.length">
          <template #header><span>标签</span></template>
          <div style="display: flex; flex-wrap: wrap; gap: 6px;">
            <el-tag
              v-for="tag in doc.tags" :key="tag.id" size="small"
              :color="tag.color" style="color: #fff; border: none;"
            >{{ tag.name }}</el-tag>
          </div>
        </el-card>

        <!-- AI 摘要 -->
        <el-card shadow="never" class="info-card">
          <template #header>
            <div style="display: flex; justify-content: space-between; align-items: center;">
              <span><el-icon :size="16"><MagicStick /></el-icon> AI 摘要</span>
              <el-button text size="small" :loading="summarizing" @click="generateSummary">
                {{ doc.summary ? '重新生成' : '生成摘要' }}
              </el-button>
            </div>
          </template>
          <div v-if="summarizing" style="text-align: center; padding: 20px; color: var(--text-tertiary); font-size: 13px;">
            <el-icon class="is-loading"><Loading /></el-icon> AI 思考中...
          </div>
          <div v-else-if="doc.summary" style="font-size: 13px; line-height: 1.6; color: var(--text-secondary);">
            {{ doc.summary }}
          </div>
          <div v-else style="text-align: center; padding: 20px; color: var(--text-tertiary); font-size: 13px;">
            点击按钮生成 AI 摘要
          </div>
        </el-card>
      </div>
    </div>

    <!-- AI 处理结果对话框 -->
    <el-dialog v-model="showAIResult" :title="aiResultTitle" width="700px" top="5vh" destroy-on-close>
      <div v-if="aiLoading" style="text-align: center; padding: 40px;">
        <el-icon class="is-loading" :size="32"><Loading /></el-icon>
        <p style="margin-top: 12px; color: var(--text-tertiary);">AI 处理中，请稍候...</p>
      </div>
      <div v-else style="white-space: pre-wrap; font-size: 14px; line-height: 1.8; max-height: 60vh; overflow-y: auto;">
        {{ aiResult }}
      </div>
      <template #footer>
        <el-button @click="showAIResult = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 空状态 -->
    <el-empty v-if="!loading && !doc" description="文档不存在" />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  FolderOpened, ArrowRight, EditPen, MagicStick, Delete, Download, Loading,
  ArrowDown, Plus, Minus, Select, Collection, Files, Share, ChatDotRound
} from '@element-plus/icons-vue'
import { documentApi, knowledgeApi } from '../api/index.js'
import { ElMessage, ElMessageBox } from 'element-plus'
import { marked } from 'marked'

const route = useRoute()
const router = useRouter()
const kbId = Number(route.params.kbId)
const docId = Number(route.params.docId)

const doc = ref(null)
const kbName = ref('')
const loading = ref(true)
const editing = ref(false)
const editContent = ref('')
const saving = ref(false)
const indexing = ref(false)
const summarizing = ref(false)

const isMarkdown = computed(() => {
  if (!doc.value) return true
  const ft = doc.value.file_type
  return !ft || ft === 'md' || ft === 'txt' || ft === 'text'
})

const getTagType = (ft) => {
  if (!ft || ft === 'md' || ft === 'txt') return 'info'
  if (ft === 'pdf') return 'danger'
  if (ft === 'docx') return 'success'
  return 'info'
}

const renderMarkdown = (text) => {
  if (!text) return ''
  try { return marked.parse(text, { breaks: true, gfm: true }) }
  catch { return text }
}

const formatDateTime = (d) => d ? new Date(d).toLocaleString('zh-CN') : ''

const showAIResult = ref(false)
const aiResultTitle = ref('')
const aiResult = ref('')
const aiLoading = ref(false)
const aiActionType = ref('')
const aiRawResult = ref(null)

// AI 处理命令
const handleAICommand = async (cmd) => {
  if (!doc.value) return
  aiLoading.value = true
  showAIResult.value = true
  aiResult.value = ''

  const actionMap = {
    'summarize': { title: '全文摘要', endpoint: 'summarize', method: 'post' },
    'paragraph-summary': { title: '段落摘要与重点提取', endpoint: 'paragraph-summary', method: 'post' },
    'chapter-split': { title: '智能分章节与知识卡片', endpoint: 'chapter-split', method: 'post' },
    'ai-mindmap': { title: '思维导图', endpoint: 'ai-mindmap', method: 'post' },
    'polish': { title: '内容润色', endpoint: 'polish', method: 'post' },
    'rewrite': { title: '内容改写', endpoint: 'rewrite', method: 'post' },
    'expand': { title: '内容扩写', endpoint: 'expand', method: 'post' },
    'simplify': { title: '内容精简', endpoint: 'simplify', method: 'post' },
    'correct': { title: '自动纠错', endpoint: 'correct', method: 'post' },
    'extract-knowledge': { title: '知识点抽取', endpoint: 'extract-knowledge', method: 'post' },
    'translate-en': { title: '翻译成英文', endpoint: 'translate', method: 'post' },
    'translate-ja': { title: '翻译成日文', endpoint: 'translate', method: 'post' },
    'translate-ko': { title: '翻译成韩文', endpoint: 'translate', method: 'post' },
  }

  const action = actionMap[cmd]
  if (!action) return

  aiActionType.value = cmd
  aiResultTitle.value = action.title

  try {
    let url = `/api/knowledge/documents/${doc.value.id}/${action.endpoint}`
    const params = {}
    if (cmd.startsWith('translate-')) {
      params.target_lang = cmd.split('-')[1]
    }

    const response = await fetch(url + '?' + new URLSearchParams(params), {
      method: action.method.toUpperCase(),
      headers: {
        'Authorization': `Bearer ${localStorage.getItem('zhiyuan_token')}`,
        'Content-Type': 'application/json'
      }
    })
    const data = await response.json()
    aiRawResult.value = data

    if (data.result) {
      aiResult.value = data.result
    } else if (data.summary) {
      aiResult.value = data.summary
    } else {
      aiResult.value = JSON.stringify(data, null, 2)
    }
  } catch (e) {
    console.error(e)
    aiResult.value = '处理出错：' + (e.message || '未知错误')
  } finally {
    aiLoading.value = false
  }
}

onMounted(async () => {
  try {
    const [docData, kbData] = await Promise.all([
      documentApi.getDetail(docId),
      knowledgeApi.getBase(kbId)
    ])
    doc.value = docData
    editContent.value = docData.content || ''
    kbName.value = kbData.name
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
})

const saveEdit = async () => {
  saving.value = true
  try {
    await documentApi.update(docId, { content: editContent.value })
    ElMessage.success('已保存')
    doc.value.content = editContent.value
    editing.value = false
  } catch (e) { console.error(e) }
  finally { saving.value = false }
}

const indexDoc = async () => {
  indexing.value = true
  try {
    await documentApi.indexForRag(docId)
    ElMessage.success('已索引到 RAG 知识库')
  } catch (e) { console.error(e) }
  finally { indexing.value = false }
}

const generateSummary = async () => {
  summarizing.value = true
  try {
    const result = await documentApi.summarize(docId)
    doc.value.summary = result.summary
    ElMessage.success('摘要已生成')
  } catch (e) {
    console.error(e)
  } finally {
    summarizing.value = false
  }
}

const exportDoc = async () => {
  try {
    const response = await documentApi.export(docId)
    const blob = new Blob([response.data], { type: 'text/markdown' })
    const url = URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `${doc.value.title}.md`
    link.click()
    URL.revokeObjectURL(url)
  } catch (e) {
    console.error(e)
    ElMessage.error('导出失败')
  }
}

const handleDelete = async () => {
  try {
    await ElMessageBox.confirm('确定删除此文档吗？', '确认')
    await documentApi.delete(docId)
    ElMessage.success('已删除')
    router.push(`/knowledge/${kbId}/documents`)
  } catch (e) { if (e !== 'cancel') console.error(e) }
}
</script>

<style scoped>
.doc-detail-page { max-width: 1100px; margin: 0 auto; }

.breadcrumb {
  display: flex; align-items: center; gap: 4px; margin-bottom: 20px;
  font-size: 13px; color: var(--text-tertiary); flex-wrap: wrap;
}
.current-doc { color: var(--text-primary); font-weight: 500; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; max-width: 300px; }

.doc-content-wrapper { display: flex; gap: 24px; align-items: flex-start; }
.doc-main { flex: 1; min-width: 0; }
.doc-sidebar { width: 260px; flex-shrink: 0; display: flex; flex-direction: column; gap: 16px; }
@media (max-width: 900px) {
  .doc-content-wrapper { flex-direction: column; }
  .doc-sidebar { width: 100%; }
}

.doc-title-section {
  display: flex; justify-content: space-between; align-items: flex-start;
  margin-bottom: 20px; flex-wrap: wrap; gap: 12px;
}
.doc-title-section h1 { font-size: 24px; font-weight: 600; margin: 0; }
.doc-actions { display: flex; gap: 4px; flex-shrink: 0; }

.edit-area { background: var(--bg-secondary); border-radius: 12px; padding: 16px; border: 1px solid var(--border-color); }

.rendered-content {
  background: var(--bg-secondary); border-radius: 12px; padding: 32px;
  border: 1px solid var(--border-color); min-height: 400px;
}
.markdown-body { font-size: 15px; line-height: 1.8; color: var(--text-primary); }
.markdown-body :deep(h1) { font-size: 26px; margin: 20px 0 12px; border-bottom: 2px solid var(--border-light); padding-bottom: 8px; }
.markdown-body :deep(h2) { font-size: 22px; margin: 18px 0 8px; }
.markdown-body :deep(h3) { font-size: 18px; margin: 14px 0 6px; }
.markdown-body :deep(p) { margin: 10px 0; }
.markdown-body :deep(ul), .markdown-body :deep(ol) { padding-left: 24px; }
.markdown-body :deep(li) { margin: 4px 0; }
.markdown-body :deep(code) {
  background: var(--bg-tertiary); padding: 2px 8px; border-radius: 4px; font-size: 13px;
}
.markdown-body :deep(pre) {
  background: #1e1e2e; color: #cdd6f4; padding: 20px; border-radius: 10px;
  overflow-x: auto; font-size: 13px; line-height: 1.6; margin: 16px 0;
}
.markdown-body :deep(pre code) { background: none; padding: 0; color: inherit; }
.markdown-body :deep(blockquote) {
  border-left: 4px solid #3b82f6; padding: 8px 16px; margin: 12px 0;
  background: var(--bg-tertiary); color: var(--text-secondary); border-radius: 0 8px 8px 0;
}
.markdown-body :deep(table) {
  border-collapse: collapse; width: 100%; margin: 16px 0;
}
.markdown-body :deep(th), .markdown-body :deep(td) {
  border: 1px solid var(--border-color); padding: 8px 12px; text-align: left;
}
.markdown-body :deep(th) { background: #f5f7fa; font-weight: 500; }
.plain-text { white-space: pre-wrap; font-family: inherit; font-size: 14px; line-height: 1.8; }

.info-card { border-radius: 12px; }
.info-card :deep(.el-card__header) {
  padding: 12px 16px; border-bottom: 1px solid var(--border-light); font-size: 14px; font-weight: 500;
}
.info-item {
  display: flex; justify-content: space-between; align-items: center;
  padding: 6px 0; font-size: 13px;
}
.info-label { color: var(--text-tertiary); }
.info-value { color: var(--text-primary); }
</style>
