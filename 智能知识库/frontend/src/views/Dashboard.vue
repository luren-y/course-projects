<template>
  <div class="dashboard">
    <!-- 欢迎区域 -->
    <div class="welcome-section">
      <div class="welcome-text">
        <h1>👋 欢迎回来{{ user ? '，' + (user.nickname || user.username) : '' }}</h1>
        <p>这是你的知识管理总览，AI 助手随时待命</p>
      </div>
      <div class="quick-actions">
        <el-button type="primary" :icon="Plus" @click="$router.push('/knowledge')">
          新建知识库
        </el-button>
        <el-button type="success" :icon="UploadFilled" @click="$router.push('/knowledge')">
          上传文档
        </el-button>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-grid">
      <el-card shadow="hover" class="stat-card" @click="$router.push('/knowledge')" style="cursor: pointer;">
        <div class="stat-icon" style="background: #e8f4fd;">
          <el-icon :size="28" color="#3b82f6"><Folder /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.total_knowledge_bases }}</div>
          <div class="stat-label">知识库</div>
        </div>
      </el-card>
      <el-card shadow="hover" class="stat-card" style="cursor: pointer;">
        <div class="stat-icon" style="background: #f0f9eb;">
          <el-icon :size="28" color="#67c23a"><Document /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.total_documents }}</div>
          <div class="stat-label">文档</div>
        </div>
      </el-card>
      <el-card shadow="hover" class="stat-card" style="cursor: pointer;">
        <div class="stat-icon" style="background: #fef0f0;">
          <el-icon :size="28" color="#f56c6c"><ChatDotRound /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.total_conversations }}</div>
          <div class="stat-label">AI 对话</div>
        </div>
      </el-card>
      <el-card shadow="hover" class="stat-card" style="cursor: pointer;">
        <div class="stat-icon" style="background: #fdf6ec;">
          <el-icon :size="28" color="#e6a23c"><Files /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.total_generated_files }}</div>
          <div class="stat-label">生成文件</div>
        </div>
      </el-card>
    </div>

    <!-- 主要内容区域 -->
    <div class="main-content">
      <!-- 最近文档 -->
      <el-card shadow="hover" class="section-card">
        <template #header>
          <div class="section-header">
            <span><el-icon><Document /></el-icon> 最近更新的文档</span>
            <el-button text type="primary" @click="$router.push('/knowledge')">查看全部</el-button>
          </div>
        </template>
        <div v-if="recentDocs.length === 0" class="empty-section">
          <el-empty description="还没有文档" :image-size="80" />
        </div>
        <div v-else class="recent-doc-list">
          <div v-for="doc in recentDocs" :key="doc.id" class="recent-doc-item" @click="viewDoc(doc)">
            <div class="doc-icon">
              <el-tag :type="doc.file_type === 'pdf' ? 'danger' : 'info'" size="small" effect="plain">
                {{ doc.file_type || 'md' }}
              </el-tag>
            </div>
            <div class="doc-info">
              <div class="doc-title">{{ doc.title }}</div>
              <div class="doc-meta">
                <span>{{ doc.summary ? doc.summary.slice(0, 60) + '...' : '暂无摘要' }}</span>
                <span style="color: var(--text-tertiary); font-size: 12px; margin-left: 12px;">{{ formatDate(doc.updated_at) }}</span>
              </div>
            </div>
          </div>
        </div>
      </el-card>

      <!-- 快捷入口 -->
      <el-card shadow="hover" class="section-card">
        <template #header>
          <div class="section-header">
            <span><el-icon><Lightning /></el-icon> 快捷操作</span>
          </div>
        </template>
        <div class="quick-grid">
          <div class="quick-item" @click="$router.push('/knowledge')">
            <el-icon :size="24" color="#3b82f6"><FolderOpened /></el-icon>
            <span>浏览知识库</span>
          </div>
          <div class="quick-item" @click="openAIChat">
            <el-icon :size="24" color="#67c23a"><ChatDotRound /></el-icon>
            <span>AI 助手对话</span>
          </div>
          <div class="quick-item" @click="$router.push('/knowledge')">
            <el-icon :size="24" color="#e6a23c"><UploadFilled /></el-icon>
            <span>上传文档</span>
          </div>
          <div class="quick-item" @click="$router.push('/profile')">
            <el-icon :size="24" color="#3b82f6"><User /></el-icon>
            <span>个人设置</span>
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Plus, UploadFilled, Folder, Document, ChatDotRound, Files, FolderOpened, Lightning, User } from '@element-plus/icons-vue'
import { systemApi, documentApi } from '../api/index.js'

const router = useRouter()
const user = ref(JSON.parse(localStorage.getItem('zhiyuan_user') || 'null'))
const stats = ref({ total_knowledge_bases: 0, total_documents: 0, total_conversations: 0, total_generated_files: 0 })
const recentDocs = ref([])
const loading = ref(true)

const formatDate = (d) => d ? new Date(d).toLocaleDateString('zh-CN') : ''

const viewDoc = (doc) => {
  if (doc.knowledge_base_id) {
    router.push(`/knowledge/${doc.knowledge_base_id}/documents/${doc.id}`)
  } else {
    router.push('/knowledge')
  }
}

const openAIChat = () => {
  // 触发 AI 助手面板
  window.dispatchEvent(new CustomEvent('toggle-ai-chat'))
}

onMounted(async () => {
  try {
    const [statsData, docsData] = await Promise.all([
      systemApi.getStats(),
      systemApi.getRecentDocs(6)
    ])
    stats.value = statsData
    recentDocs.value = docsData
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.dashboard { max-width: 1100px; margin: 0 auto; }

.welcome-section {
  display: flex; justify-content: space-between; align-items: center;
  margin-bottom: 28px; flex-wrap: wrap; gap: 16px;
}
.welcome-text h1 { font-size: 24px; font-weight: 600; margin-bottom: 4px; }
.welcome-text p { color: var(--text-tertiary); font-size: 14px; }
.quick-actions { display: flex; gap: 8px; }

.stats-grid {
  display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 16px; margin-bottom: 28px;
}
.stat-card {
  border-radius: 12px; transition: all 0.3s;
  border: none;
}
.stat-card:hover { transform: translateY(-2px); box-shadow: 0 8px 24px rgba(0,0,0,0.08); }
.stat-card :deep(.el-card__body) {
  display: flex; align-items: center; gap: 16px; padding: 20px;
}
.stat-icon {
  width: 52px; height: 52px; border-radius: 12px;
  display: flex; align-items: center; justify-content: center;
}
.stat-value { font-size: 28px; font-weight: bold; color: var(--text-primary); }
.stat-label { font-size: 13px; color: var(--text-tertiary); margin-top: 2px; }

.main-content {
  display: grid; grid-template-columns: 1fr 320px; gap: 20px;
}
@media (max-width: 900px) {
  .main-content { grid-template-columns: 1fr; }
}

.section-card { border-radius: 12px; height: fit-content; }
.section-card :deep(.el-card__header) {
  padding: 16px 20px; border-bottom: 1px solid var(--border-light);
}
.section-header {
  display: flex; justify-content: space-between; align-items: center;
  font-weight: 500; font-size: 15px;
}

.recent-doc-list { display: flex; flex-direction: column; gap: 4px; }
.recent-doc-item {
  display: flex; align-items: center; gap: 12px; padding: 10px 8px;
  border-radius: 8px; cursor: pointer; transition: background 0.2s;
}
.recent-doc-item:hover { background: #f5f7fa; }
.doc-info { flex: 1; overflow: hidden; }
.doc-title { font-weight: 500; font-size: 14px; margin-bottom: 2px; }
.doc-meta { font-size: 12px; color: #666; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }

.empty-section { padding: 20px 0; }

.quick-grid {
  display: grid; grid-template-columns: 1fr 1fr; gap: 12px;
}
.quick-item {
  display: flex; flex-direction: column; align-items: center; gap: 8px;
  padding: 20px; border-radius: 12px; cursor: pointer; transition: all 0.2s;
  background: var(--bg-tertiary);
}
.quick-item:hover { background: #f0f5ff; transform: translateY(-2px); }
.quick-item span { font-size: 13px; color: var(--text-secondary); }
</style>

@media (max-width: 768px) {
  .stats-grid { grid-template-columns: 1fr 1fr !important; }
  .main-content { grid-template-columns: 1fr !important; }
  .welcome-section { flex-direction: column !important; align-items: flex-start !important; }
  .quick-actions { width: 100%; }
  .quick-actions .el-button { flex: 1; }
  .welcome-text h1 { font-size: 20px !important; }
}
