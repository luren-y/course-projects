<template>
  <!-- 浮动按钮 -->
  <el-button
    v-if="!visible"
    class="chat-float-btn"
    type="primary"
    circle
    :icon="ChatDotRound"
    size="large"
    @click="visible = true"
  />

  <!-- 聊天面板 -->
  <transition name="slide">
    <div v-if="visible" class="chat-panel">
      <!-- ===== 面板头部 ===== -->
      <div class="chat-header">
        <div class="chat-header-title">
          <el-icon :size="20" color="#3b82f6"><ChatDotRound /></el-icon>
          <span>AI 助手</span>
        </div>
        <div class="chat-header-actions">
          <el-tooltip content="新建对话" placement="bottom">
            <el-button text :icon="Plus" @click="newConversation" />
          </el-tooltip>
          <el-tooltip content="清空当前聊天" placement="bottom">
            <el-button text :icon="Delete" @click="clearHistory" :disabled="!currentConvId" />
          </el-tooltip>
          <el-tooltip content="关闭" placement="bottom">
            <el-button text :icon="Close" @click="visible = false" />
          </el-tooltip>
        </div>
      </div>

      <!-- ===== 对话选择器（含重命名按钮） ===== -->
      <div class="chat-conv-selector" v-if="conversations.length > 0">
        <div style="display: flex; gap: 4px; align-items: center;">
          <el-select
            v-model="currentConvId"
            placeholder="选择对话"
            size="small"
            style="flex: 1;"
            @change="loadMessages"
          >
            <el-option
              v-for="conv in conversations"
              :key="conv.id"
              :label="conv.title"
              :value="conv.id"
            />
          </el-select>
          <el-tooltip content="重命名当前对话" placement="top">
            <el-button text :icon="EditPen" size="small" @click="startRename" :disabled="!currentConvId" style="font-size: 14px;" />
          </el-tooltip>
          <el-tooltip content="删除当前对话" placement="top">
            <el-button text type="danger" :icon="Delete" size="small" @click="handleDeleteConv" :disabled="!currentConvId" style="font-size: 14px;" />
          </el-tooltip>
        </div>
      </div>

      <!-- ===== 重命名对话框 ===== -->
      <el-dialog v-model="showRenameDialog" title="重命名对话" width="360px" top="30vh" :close-on-click-modal="true">
        <el-input v-model="renameTitle" placeholder="输入新名称" maxlength="50" show-word-limit @keyup.enter="confirmRename" />
        <template #footer>
          <el-button @click="showRenameDialog = false">取消</el-button>
          <el-button type="primary" @click="confirmRename">确定</el-button>
        </template>
      </el-dialog>

      <!-- ===== 消息列表 ===== -->
      <div class="chat-messages" ref="messagesRef">
        <div v-if="messages.length === 0" class="chat-empty">
          <el-icon :size="48" color="#ddd"><ChatDotRound /></el-icon>
          <p>我是知源 AI 助手</p>
          <p style="font-size: 12px; color: var(--text-tertiary); margin-top: 4px;">
            我可以帮你生成PPT、Word文档，搜索知识库
          </p>
          <el-button type="primary" link @click="showSuggestions = !showSuggestions">
            看看我能做什么？
          </el-button>
          <div v-if="showSuggestions" class="suggestions" style="margin-top: 12px; text-align: left;">
            <el-tag
              v-for="s in suggestions"
              :key="s"
              closable
              style="margin: 4px; cursor: pointer;"
              @click="inputText = s; showSuggestions = false"
            >
              {{ s }}
            </el-tag>
          </div>
        </div>

        <div
          v-for="msg in messages"
          :key="msg.id"
          :class="['msg-item', msg.role === 'user' ? 'msg-user' : 'msg-assistant']"
        >
          <div class="msg-avatar">
            <el-avatar v-if="msg.role === 'user' && userAvatar" :size="32" :src="userAvatar" />
            <el-avatar v-else-if="msg.role === 'user'" :size="32" icon="UserFilled" style="background: #3b82f6; color: #fff;" />
            <el-avatar v-else :size="32" :icon="ChatDotRound" style="background: linear-gradient(135deg, #3b82f6, #1d4ed8); color: #fff;" />
          </div>
          <div class="msg-bubble">
            <template v-if="msg.role === 'assistant' && hasMindMap(msg.content)">
              <div class="msg-content" v-html="renderMarkdown(getMindMapText(msg.content).before)"></div>
              <MindMapViewer
                :markdown="getMindMapText(msg.content).markdown"
                :title="getMindMapTitle(msg.content)"
              />
              <div class="msg-content" v-html="renderMarkdown(getMindMapText(msg.content).after)"></div>
            </template>
            <template v-else>
              <div class="msg-content" v-html="renderMarkdown(msg.content)"></div>
            </template>
            <div class="msg-time">{{ formatTime(msg.created_at) }}</div>
          </div>
        </div>

        <!-- 加载中 -->
        <div v-if="sending" class="msg-item msg-assistant">
          <div class="msg-avatar">
            <el-avatar :size="32" :icon="ChatDotRound" style="background: linear-gradient(135deg, #3b82f6, #1d4ed8); color: #fff;" />
          </div>
          <div class="msg-bubble">
            <el-icon class="is-loading"><Loading /></el-icon> AI 思考中...
          </div>
        </div>
      </div>

      <!-- ===== 生成的文件 ===== -->
      <div v-if="generatedFiles.length > 0" class="chat-files">
        <div class="chat-files-title">
          <el-icon><Files /></el-icon> 生成的文件
        </div>
        <div v-for="file in generatedFiles" :key="file.id" class="chat-file-item">
          <el-icon
            :color="file.file_type === 'pptx' ? '#e8454a' : file.file_type === 'xlsx' ? '#1a8c3e' : '#2b8c5e'"
            :size="20"
          >
            <Files />
          </el-icon>
          <el-tooltip :content="file.file_name" placement="top">
            <span class="chat-file-name">{{ file.file_name }}</span>
          </el-tooltip>
          <el-button
            text
            type="primary"
            size="small"
            :loading="downloadingId === file.id"
            :icon="Download"
            @click="downloadFile(file)"
          >
            下载
          </el-button>
        </div>
      </div>

      <!-- ===== 底部输入 ===== -->
      <div class="chat-input-area">
        <el-input
          v-model="inputText"
          type="textarea"
          :rows="2"
          placeholder="输入需求... 如：帮我生成一份AI发展PPT"
          :disabled="sending"
          @keydown.enter.prevent="sendMessage"
        />
        <div style="display: flex; gap: 8px; margin-top: 8px;">
          <el-tooltip content="上传图片识别文字" placement="top">
            <el-button :icon="Picture" :disabled="sending" @click="triggerImageUpload" style="font-size: 18px;" />
          </el-tooltip>
          <input ref="imageInputRef" type="file" accept="image/png,image/jpeg,image/bmp,image/tiff,image/webp" style="display:none" @change="handleImageUpload" />
          <el-button
            type="primary"
            :icon="Promotion"
            :loading="sending"
            @click="sendMessage"
            style="flex: 1;"
          >
            {{ sending ? '生成中...' : '发送' }}
          </el-button>
        </div>
      </div>
    </div>
  </transition>
</template>

<script setup>
import { ref, computed, onMounted, nextTick, watch } from 'vue'
import {
  ChatDotRound, Close, Plus, Delete, UserFilled, Loading,
  Promotion, Files, Download, EditPen, Picture
} from '@element-plus/icons-vue'
import { marked } from 'marked'
import { conversationApi, agentApi, API_BASE } from '../api/index.js'
import { ElMessage, ElMessageBox } from 'element-plus'
import MindMapViewer from './MindMapViewer.vue'

const visible = ref(false)
const inputText = ref('')
const sending = ref(false)
const conversations = ref([])
const currentConvId = ref(null)
const messages = ref([])
const generatedFiles = ref([])
const messagesRef = ref(null)
const downloadingId = ref(null)
const showSuggestions = ref(false)
const userAvatar = computed(() => {
  const u = JSON.parse(localStorage.getItem('zhiyuan_user') || '{}')
  return u.avatar ? `${window.location.protocol}//${window.location.hostname}:${window.location.port}${u.avatar}` : ''
})
const showRenameDialog = ref(false)
const renameTitle = ref('')
const renameConvId = ref(null)
const imageInputRef = ref(null)
const uploadingImage = ref(false)

const suggestions = [
  '帮我生成一份AI发展报告PPT',
  '帮我生成一份Python学习的思维导图',
  '搜索一下知识库里关于Python的内容'
]

// 思维导图解析
const hasMindMap = (content) => {
  return content && content.includes('[MINDMAP]') && content.includes('[/MINDMAP]')
}

const getMindMapText = (content) => {
  const match = content.match(/\[MINDMAP\]\n?([\s\S]*?)\n?\[\/MINDMAP\]/)
  if (!match) return { before: content, markdown: '', after: '' }
  const parts = content.split('[MINDMAP]')
  const before = parts[0]
  const after = parts[1]?.split('[/MINDMAP]')[1] || ''
  return { before, markdown: match[1], after }
}

const getMindMapTitle = (content) => {
  const text = getMindMapText(content).markdown
  const firstLine = text.trim().split('\n')[0]
  return firstLine.replace(/^#\s+/, '') || '思维导图'
}

// 渲染 Markdown
const renderMarkdown = (text) => {
  if (!text) return ''
  try {
    return marked.parse(text, { breaks: true, gfm: true })
  } catch {
    return text
  }
}

// 格式化时间
const formatTime = (dateStr) => {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  return `${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`
}

// 加载对话列表
const loadConversations = async () => {
  try {
    conversations.value = await conversationApi.getList()
    if (conversations.value.length > 0 && !currentConvId.value) {
      currentConvId.value = conversations.value[0].id
      await loadMessages()
    } else if (conversations.value.length === 0) {
      await newConversation()
    }
  } catch (e) {
    console.error(e)
  }
}

// 加载消息
const loadMessages = async () => {
  if (!currentConvId.value) return
  try {
    messages.value = await conversationApi.getMessages(currentConvId.value)
    generatedFiles.value = await conversationApi.getFiles(currentConvId.value)
    scrollToBottom()
  } catch (e) {
    console.error(e)
  }
}

// 新建对话
const newConversation = async () => {
  try {
    const conv = await conversationApi.create({ title: '新对话' })
    currentConvId.value = conv.id
    messages.value = []
    generatedFiles.value = []
    await loadConversations()
    ElMessage.success('已创建新对话')
  } catch (e) {
    console.error(e)
  }
}

// 清空聊天记录
const clearHistory = async () => {
  if (!currentConvId.value) return
  try {
    await ElMessageBox.confirm('确定清空当前聊天的所有记录吗？', '确认清空', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await conversationApi.clearMessages(currentConvId.value)
    messages.value = []
    generatedFiles.value = []
    ElMessage.success('已清空聊天记录')
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

// 开始重命名
const startRename = () => {
  if (!currentConvId.value) return
  const conv = conversations.value.find(c => c.id === currentConvId.value)
  renameTitle.value = conv ? conv.title : ''
  renameConvId.value = currentConvId.value
  showRenameDialog.value = true
}

// 确认重命名
const confirmRename = async () => {
  if (!renameTitle.value.trim() || !renameConvId.value) return
  try {
    await conversationApi.update(renameConvId.value, { title: renameTitle.value.trim() })
    ElMessage.success('已重命名')
    showRenameDialog.value = false
    await loadConversations()
  } catch (e) {
    console.error(e)
  }
}

// 删除当前对话
const handleDeleteConv = async () => {
  if (!currentConvId.value) return
  try {
    await ElMessageBox.confirm('确定删除当前对话及其所有消息吗？', '确认删除', { type: 'warning' })
    const deletedId = currentConvId.value
    await conversationApi.delete(deletedId)
    ElMessage.success('已删除')
    // 切换到其他对话或新建
    const remaining = conversations.value.filter(c => c.id !== deletedId)
    if (remaining.length > 0) {
      currentConvId.value = remaining[0].id
      await loadMessages()
    } else {
      await newConversation()
    }
    await loadConversations()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

// 从消息内容自动生成对话标题（截取前20字）
const autoTitle = (msg) => {
  if (!msg) return '新对话'
  const clean = msg.replace(/[\\n\\r]+/g, ' ').trim()
  return clean.length > 20 ? clean.slice(0, 20) + '...' : clean
}

// 触发图片上传
const triggerImageUpload = () => {
  imageInputRef.value?.click()
}

// 处理图片上传
const handleImageUpload = async (e) => {
  const file = e.target.files?.[0]
  if (!file) return

  // 校验文件类型
  const validTypes = ['image/png', 'image/jpeg', 'image/bmp', 'image/tiff', 'image/webp']
  if (!validTypes.includes(file.type)) {
    ElMessage.warning('仅支持 PNG/JPG/BMP/TIFF/WEBP 格式的图片')
    return
  }

  // 校验文件大小（最大 10MB）
  if (file.size > 10 * 1024 * 1024) {
    ElMessage.warning('图片不能超过 10MB')
    return
  }

  uploadingImage.value = true
  try {
    const formData = new FormData()
    formData.append('file', file)

    const response = await fetch(`${API_BASE}/api/agent/upload-image`, {
      method: 'POST',
      headers: { Authorization: `Bearer ${localStorage.getItem('zhiyuan_token')}` },
      body: formData
    })

    if (!response.ok) {
      const err = await response.json()
      throw new Error(err.detail || '上传失败')
    }

    const result = await response.json()
    const imagePath = result.path
    ElMessage.success('图片已上传，正在识别...')

    // 自动填入识别指令并发送
    inputText.value = `帮我识别这张图片中的文字 ${imagePath}`
    // 重置文件输入
    e.target.value = ''
    // 自动发送
    await sendMessage()
  } catch (err) {
    console.error('Image upload failed:', err)
    ElMessage.error(err.message || '图片上传失败')
  } finally {
    uploadingImage.value = false
  }
}

// 发送消息
const sendMessage = async () => {
  if (!inputText.value.trim() || sending.value) return
  if (!currentConvId.value) {
    await newConversation()
    if (!currentConvId.value) return
  }

  const userMsg = inputText.value
  inputText.value = ''
  sending.value = true

  try {
    // 添加用户消息到本地
    messages.value.push({
      id: Date.now(),
      role: 'user',
      content: userMsg,
      created_at: new Date().toISOString()
    })
    scrollToBottom()

    // 调用 Agent 接口
    const result = await agentApi.chat({
      conversation_id: currentConvId.value,
      message: userMsg
    })

        // 如果是第一条消息，自动将对话标题设为消息内容的前20字
    const conv = conversations.value.find(c => c.id === currentConvId.value)
    if (conv && conv.title === '新对话') {
      const newTitle = autoTitle(userMsg)
      if (newTitle !== '新对话') {
        try {
          await conversationApi.update(currentConvId.value, { title: newTitle })
          conv.title = newTitle
        } catch (e) { /* 静默失败 */ }
      }
    }

    // 添加助手回复
    messages.value.push({
      id: Date.now() + 1,
      role: 'assistant',
      content: result.reply,
      created_at: new Date().toISOString()
    })

    // 刷新文件列表
    generatedFiles.value = await conversationApi.getFiles(currentConvId.value)

    scrollToBottom()
  } catch (e) {
    console.error(e)
    messages.value.push({
      id: Date.now() + 2,
      role: 'assistant',
      content: '抱歉，处理请求时出错，请稍后重试。',
      created_at: new Date().toISOString()
    })
  } finally {
    sending.value = false
  }
}

// 下载文件（使用 blob + createObjectURL，解决跨域下载问题）
const downloadFile = async (file) => {
  downloadingId.value = file.id
  try {
    const token = localStorage.getItem('zhiyuan_token')
    const response = await fetch(`${API_BASE}/api/agent/files/${file.id}/download`, {
      headers: { Authorization: `Bearer ${token}` }
    })
    if (!response.ok) throw new Error('下载失败')
    const blob = await response.blob()
    const url = URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = file.file_name
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    // 释放 blob URL
    setTimeout(() => URL.revokeObjectURL(url), 1000)
    ElMessage.success(`正在下载: ${file.file_name}`)
  } catch (e) {
    console.error('Download failed:', e)
    ElMessage.error('下载失败，请重试')
  } finally {
    downloadingId.value = null
  }
}

// 滚动到底部
const scrollToBottom = async () => {
  await nextTick()
  if (messagesRef.value) {
    messagesRef.value.scrollTop = messagesRef.value.scrollHeight
  }
}

// 监听当前对话切换
watch(currentConvId, () => {
  if (currentConvId.value) {
    loadMessages()
  }
})

// 监听来自 Dashboard 等处的打开事件
onMounted(() => {
  loadConversations()
  window.addEventListener('toggle-ai-chat', () => {
    visible.value = true
  })
})
</script>

<style scoped>
.chat-float-btn {
  position: fixed;
  bottom: 24px;
  right: 24px;
  z-index: 1000;
  width: 56px;
  height: 56px;
  font-size: 24px;
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.4);
}

.chat-panel {
  position: fixed;
  top: 0;
  right: 0;
  width: 400px;
  height: 100vh;
  background: var(--bg-secondary);
  box-shadow: -4px 0 20px rgba(0, 0, 0, 0.1);
  z-index: 999;
  display: flex;
  flex-direction: column;
}

.chat-header {
  padding: 16px;
  border-bottom: 1px solid var(--border-color);
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.chat-header-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: bold;
}
.chat-header-actions { display: flex; gap: 4px; }

.chat-conv-selector {
  padding: 8px 16px;
  border-bottom: 1px solid var(--border-color);
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
}
.chat-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: var(--text-tertiary);
  padding: 20px;
}

.msg-item {
  display: flex;
  gap: 8px;
  margin-bottom: 16px;
}
.msg-user { flex-direction: row-reverse; }
.msg-avatar { flex-shrink: 0; }
.msg-bubble {
  max-width: 78%;
  padding: 10px 14px;
  border-radius: 12px;
  font-size: 14px;
  line-height: 1.6;
  word-break: break-word;
}
.msg-user .msg-bubble {
  background: #3b82f6;
  color: #fff;
  border-bottom-right-radius: 4px;
}
.msg-assistant .msg-bubble {
  background: var(--bg-tertiary);
  color: var(--text-primary);
  border-bottom-left-radius: 4px;
}
.msg-content :deep(p) { margin: 4px 0; }
.msg-content :deep(h1) { font-size: 16px; margin: 8px 0; }
.msg-content :deep(h2) { font-size: 15px; margin: 8px 0; }
.msg-content :deep(h3) { font-size: 14px; margin: 6px 0; }
.msg-content :deep(ul), .msg-content :deep(ol) { padding-left: 20px; }
.msg-content :deep(code) {
  background: rgba(0,0,0,0.06);
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 12px;
}
.msg-content :deep(pre) {
  background: var(--bg-tertiary);
  padding: 12px;
  border-radius: 8px;
  overflow-x: auto;
  font-size: 12px;
}
.msg-time {
  font-size: 11px;
  color: var(--text-tertiary);
  margin-top: 4px;
  text-align: right;
}

.chat-files {
  border-top: 1px solid var(--border-color);
  padding: 12px 16px;
  max-height: 150px;
  overflow-y: auto;
}
.chat-files-title {
  font-size: 13px;
  color: var(--text-secondary);
  margin-bottom: 8px;
  display: flex;
  align-items: center;
  gap: 4px;
}
.chat-file-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 0;
  border-bottom: 1px solid var(--border-light);
}
.chat-file-item:last-child { border-bottom: none; }
.chat-file-name {
  flex: 1;
  font-size: 13px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.chat-input-area {
  padding: 12px 16px;
  border-top: 1px solid var(--border-color);
}

.slide-enter-active,
.slide-leave-active {
  transition: transform 0.3s ease;
}
.slide-enter-from,
.slide-leave-to {
  transform: translateX(100%);
}
</style>
