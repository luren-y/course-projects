<template>
  <div class="knowledge-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div>
        <h2>知识库</h2>
        <p style="color: var(--text-tertiary); font-size: 14px; margin-top: 4px;">
          管理你的知识资产，AI 助手随时为你服务
        </p>
      </div>
      <div class="header-actions">
        <el-tooltip content="刷新" placement="top">
          <el-button :icon="Refresh" circle @click="loadData" :loading="loading" />
        </el-tooltip>
        <el-button type="primary" :icon="Plus" @click="showCreateDialog = true">
          新建知识库
        </el-button>
      </div>
    </div>

    <div v-if="loading" class="skeleton-grid">
      <el-skeleton :rows="3" animated />
    </div>

    <!-- 知识库卡片 -->
    <div v-else-if="knowledgeBases.length > 0" class="kb-grid">
      <el-card
        v-for="kb in knowledgeBases"
        :key="kb.id"
        class="kb-card"
        shadow="hover"
        @click="$router.push(`/knowledge/${kb.id}/documents`)"
      >
        <div class="kb-card-header">
          <div class="kb-icon" :style="{ background: kbIcons[kb.icon] || '#e8f4fd' }">
            <el-icon :size="28" :color="kbIconColors[kb.icon] || '#3b82f6'"><FolderOpened /></el-icon>
          </div>
          <el-dropdown @command="(cmd) => handleCmd(cmd, kb)" trigger="click">
            <el-button text :icon="MoreFilled" class="kb-more-btn" @click.stop />
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="rename">重命名</el-dropdown-item>
                <el-dropdown-item command="delete" divided><span style="color: #f56c6c;">删除</span></el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
        <h3 class="kb-name">{{ kb.name }}</h3>
        <p class="kb-desc">{{ kb.description || '暂无描述' }}</p>
        <div class="kb-footer">
          <div class="kb-stat">
            <el-icon :size="14"><Document /></el-icon>
            <span>{{ kb.doc_count || 0 }} 篇文档</span>
          </div>
          <span class="kb-time">{{ formatDate(kb.updated_at) }}</span>
        </div>
      </el-card>
    </div>

    <el-empty v-else description="还没有知识库，点击右上角创建" />

    <!-- 创建对话框 -->
    <el-dialog v-model="showCreateDialog" title="新建知识库" width="480px" top="25vh">
      <el-form :model="createForm" label-width="60px">
        <el-form-item label="名称" required>
          <el-input v-model="createForm.name" placeholder="知识库名称" maxlength="50" show-word-limit />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="createForm.description" type="textarea" :rows="3" placeholder="简要描述用途" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="handleCreate" :loading="creating">创建</el-button>
      </template>
    </el-dialog>

    <!-- 重命名对话框 -->
    <el-dialog v-model="showRenameDialog" title="重命名" width="400px" top="30vh">
      <el-form :model="renameForm" label-width="60px">
        <el-form-item label="名称" required>
          <el-input v-model="renameForm.name" placeholder="新名称" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showRenameDialog = false">取消</el-button>
        <el-button type="primary" @click="handleRename">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Plus, Refresh, FolderOpened, Document, MoreFilled } from '@element-plus/icons-vue'
import { knowledgeApi } from '../api/index.js'
import { ElMessage, ElMessageBox } from 'element-plus'

const knowledgeBases = ref([])
const loading = ref(true)
const showCreateDialog = ref(false)
const creating = ref(false)
const createForm = ref({ name: '', description: '' })
const showRenameDialog = ref(false)
const renameForm = ref({ id: null, name: '' })

const kbIcons = { 'folder': '#f0f9eb', 'document': '#e8f4fd', 'reading': '#fef0f0' }
const kbIconColors = { 'folder': '#67c23a', 'document': '#3b82f6', 'reading': '#f56c6c' }

const formatDate = (d) => d ? new Date(d).toLocaleDateString('zh-CN') : ''

const loadData = async () => {
  loading.value = true
  try { knowledgeBases.value = await knowledgeApi.getBases() }
  catch (e) { console.error(e) }
  finally { loading.value = false }
}

const handleCreate = async () => {
  if (!createForm.value.name.trim()) { ElMessage.warning('请输入名称'); return }
  creating.value = true
  try {
    await knowledgeApi.createBase(createForm.value)
    ElMessage.success('创建成功')
    showCreateDialog.value = false
    createForm.value = { name: '', description: '' }
    await loadData()
  } catch (e) { console.error(e) }
  finally { creating.value = false }
}

const handleCmd = (cmd, kb) => {
  if (cmd === 'rename') { renameForm.value = { id: kb.id, name: kb.name }; showRenameDialog.value = true }
  else if (cmd === 'delete') handleDelete(kb)
}

const handleRename = async () => {
  if (!renameForm.value.name.trim()) return
  try {
    await knowledgeApi.updateBase(renameForm.value.id, { name: renameForm.value.name })
    ElMessage.success('已重命名'); showRenameDialog.value = false; await loadData()
  } catch (e) { console.error(e) }
}

const handleDelete = async (kb) => {
  try {
    await ElMessageBox.confirm(`确定删除"${kb.name}"吗？`, '确认', { type: 'warning' })
    await knowledgeApi.deleteBase(kb.id)
    ElMessage.success('已删除'); await loadData()
  } catch (e) { if (e !== 'cancel') console.error(e) }
}

onMounted(loadData)
</script>

<style scoped>
.knowledge-page { max-width: 1100px; margin: 0 auto; }
.page-header {
  display: flex; justify-content: space-between; align-items: flex-start;
  margin-bottom: 28px;
}
.page-header h2 { font-size: 22px; }
.header-actions { display: flex; gap: 8px; }
.skeleton-grid { padding: 40px 0; }

.kb-grid {
  display: grid; grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}
.kb-card {
  border-radius: 12px; cursor: pointer; transition: all 0.3s;
  border: 1px solid var(--border-color, #f0f0f0);
  background: var(--card-bg, #fff);
}
.kb-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 32px rgba(0,0,0,0.08);
  border-color: #3b82f6;
}
.kb-card :deep(.el-card__body) { padding: 20px; display: flex; flex-direction: column; }

.kb-card-header {
  display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 14px;
}
.kb-icon {
  width: 48px; height: 48px; border-radius: 12px;
  display: flex; align-items: center; justify-content: center;
}
.kb-more-btn { color: #bbb; }
.kb-more-btn:hover { color: #666; }

.kb-name { font-size: 17px; margin-bottom: 6px; color: var(--text-primary); }
.kb-desc {
  font-size: 13px; color: var(--text-secondary); line-height: 1.5;
  flex: 1; margin-bottom: 16px;
  display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden;
}
.kb-footer {
  display: flex; justify-content: space-between; align-items: center;
  padding-top: 12px; border-top: 1px solid var(--border-light);
}
.kb-stat { display: flex; align-items: center; gap: 4px; font-size: 13px; color: var(--text-tertiary); }
.kb-time { font-size: 12px; color: var(--text-tertiary); }
</style>

@media (max-width: 768px) {
  .page-header { flex-direction: column !important; align-items: flex-start !important; gap: 12px !important; }
  .header-actions { width: 100%; }
  .header-actions .el-button { flex: 1; }
  .kb-grid { grid-template-columns: 1fr !important; }
}
