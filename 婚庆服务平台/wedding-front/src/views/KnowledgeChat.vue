<template>
  <div class="chat-page">
    <h2 class="page-title">💬 备婚问答</h2>
    <div class="chat-wrap card">
      <!-- 会话列表 -->
      <aside class="session-panel" :class="{ open: panelOpen }">
        <div class="panel-head">
          <button class="btn btn-sm btn-new" @click="newSession">＋ 新会话</button>
        </div>
        <div class="session-list">
          <div
            v-for="s in sessions"
            :key="s.id"
            class="session-item"
            :class="{ active: s.id === currentSessionId }"
            @click="selectSession(s.id)"
          >
            <div class="s-title">{{ s.title }}</div>
            <div class="s-meta">
              <span>{{ formatTime(s.updateTime) }}</span>
              <button class="s-del" title="删除会话" @click.stop="removeSession(s)">🗑</button>
            </div>
          </div>
          <div v-if="!sessions.length" class="panel-empty">暂无会话,点「新会话」开始</div>
        </div>
      </aside>

      <!-- 聊天区 -->
      <div class="chat-area">
        <div class="chat-list" ref="listRef">
          <div v-if="!messages.length" class="chat-empty">
            您好!我是备婚智能助手 🤝<br />
            您可以先打个招呼,或直接问我:<br />
            「你们店里有什么套餐?」「中式婚礼要准备什么?」「婚纱怎么选?」
          </div>
          <div v-for="(m, i) in messages" :key="i" class="msg-row" :class="m.role">
            <div class="msg-content">
              <div class="bubble" :class="{ streaming: m.streaming }">
                <span v-if="m.role === 'ai' && m.streaming && !m.content" class="cursor">▍</span>
                {{ m.content }}
                <span v-if="m.role === 'ai' && m.streaming && m.content" class="cursor">▍</span>
              </div>
              <!-- 套餐卡片 -->
              <div v-if="m.packages && m.packages.length" class="pkg-cards">
                <div
                  v-for="p in m.packages"
                  :key="p.packageId"
                  class="pkg-card"
                  @click="openPackage(p.packageId)"
                >
                  <img :src="p.cover || '/default-pkg.jpg'" alt="" loading="lazy" />
                  <div class="pkg-info">
                    <div class="pkg-name">{{ p.name }}</div>
                    <div class="pkg-meta">
                      <span class="pkg-price">¥{{ formatPrice(p.price) }}</span>
                      <span v-if="p.styleTag" class="pkg-tag">{{ p.styleTag }}</span>
                    </div>
                    <div class="pkg-sub">{{ p.minGuests }}~{{ p.maxGuests }}人</div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
        <div class="chat-input">
          <button class="btn btn-toggle" @click="panelOpen = !panelOpen" title="会话列表">☰</button>
          <input
            v-model="question"
            class="form-input"
            placeholder="输入问题(记得会话,可追问哦)"
            @keyup.enter="send"
          />
          <button class="btn" @click="send" :disabled="loading">{{ loading ? '生成中...' : '发送' }}</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, nextTick, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from '../api/request'

const router = useRouter()
const question = ref('')
const loading = ref(false)
const messages = ref([])
const listRef = ref(null)
const sessions = ref([])
const currentSessionId = ref(null)
const panelOpen = ref(false)

function api(path, options = {}) {
  const token = localStorage.getItem('wedding_token')
  return fetch(`/api${path}`, {
    ...options,
    headers: {
      'Content-Type': 'application/json',
      satoken: token || '',
      ...(options.headers || {})
    }
  })
}

async function apiJson(path, options = {}) {
  const resp = await api(path, options)
  const data = await resp.json()
  if (data.code !== 200) {
    throw new Error(data.msg || '操作失败')
  }
  return data.data
}

function formatTime(t) {
  if (!t) return ''
  return String(t).replace('T', ' ').slice(5, 16)
}

function formatPrice(v) {
  return Number(v || 0).toLocaleString('zh-CN')
}

function openPackage(id) {
  router.push(`/package/${id}`)
}

async function refreshSessions() {
  try {
    sessions.value = (await apiJson('/front/chat/session/list')) || []
  } catch (e) {
    showToast(e.message || '获取会话失败', 'error')
  }
}

async function createSession() {
  const data = await apiJson('/front/chat/session', { method: 'POST' })
  return data
}

async function newSession() {
  loading.value = true
  try {
    const s = await createSession()
    currentSessionId.value = s.sessionId
    messages.value = []
    await refreshSessions()
    panelOpen.value = false
    scrollBottom()
  } catch (e) {
    showToast('新建会话失败', 'error')
  } finally {
    loading.value = false
  }
}

async function loadMessages(sessionId) {
  loading.value = true
  try {
    const list = (await apiJson(`/front/chat/session/${sessionId}/messages`)) || []
    messages.value = list.map(m => ({
      role: m.role === 0 ? 'user' : 'ai',
      content: m.content,
      packages: parsePackages(m.packages)
    }))
    scrollBottom()
  } catch (e) {
    showToast('加载消息失败', 'error')
  } finally {
    loading.value = false
  }
}

// 解析消息中的套餐卡片JSON(历史恢复)
function parsePackages(str) {
  if (!str) return []
  try {
    const arr = JSON.parse(str)
    return Array.isArray(arr) ? arr : []
  } catch (e) {
    return []
  }
}

async function selectSession(id) {
  if (id === currentSessionId.value) return
  currentSessionId.value = id
  await loadMessages(id)
  panelOpen.value = false
}

async function removeSession(s) {
  if (!confirm(`确定删除会话「${s.title}」吗?`)) return
  try {
    await apiJson(`/front/chat/session/${s.id}`, { method: 'DELETE' })
    sessions.value = sessions.value.filter(x => x.id !== s.id)
    if (currentSessionId.value === s.id) {
      currentSessionId.value = null
      messages.value = []
      if (sessions.value.length) {
        await selectSession(sessions.value[0].id)
      } else {
        await newSession()
      }
    }
    showToast('会话已删除')
  } catch (e) {
    showToast('删除失败', 'error')
  }
}

async function send() {
  const q = question.value.trim()
  if (!q) return showToast('请输入问题', 'error')
  if (loading.value) return

  if (!currentSessionId.value) {
    try {
      const s = await createSession()
      currentSessionId.value = s.sessionId
      await refreshSessions()
    } catch (e) {
      return showToast('会话创建失败', 'error')
    }
  }

  messages.value.push({ role: 'user', content: q })
  question.value = ''
  loading.value = true
  const aiMsg = ref({ role: 'ai', content: '', streaming: true, packages: [] })
  messages.value.push(aiMsg.value)
  scrollBottom()

  try {
    const resp = await api('/front/ai/chat/stream', {
      method: 'POST',
      body: JSON.stringify({ question: q, sessionId: currentSessionId.value })
    })
    const contentType = resp.headers.get('Content-Type') || ''
    if (contentType.includes('application/json')) {
      let msg = '回答失败,请稍后再试'
      try {
        const data = await resp.json()
        msg = data.msg || msg
      } catch (e) { /* ignore */ }
      throw new Error(msg)
    }
    if (!resp.ok || !resp.body) throw new Error('回答失败,请稍后再试')

    // 解析 NDJSON 流:{type:text|packages|end}
    const reader = resp.body.getReader()
    const decoder = new TextDecoder('utf-8')
    let buffer = ''
    for (;;) {
      const { done, value } = await reader.read()
      if (done) break
      buffer += decoder.decode(value, { stream: true })
      let nl = buffer.indexOf('\n')
      while (nl !== -1) {
        const line = buffer.slice(0, nl).trim()
        buffer = buffer.slice(nl + 1)
        if (line) {
          let ev
          try {
            ev = JSON.parse(line)
          } catch (e) {
            ev = null
          }
          if (ev) {
            if (ev.type === 'text') {
              aiMsg.value.content += ev.v || ''
              scrollBottom()
            } else if (ev.type === 'packages') {
              aiMsg.value.packages = Array.isArray(ev.v) ? ev.v : []
              scrollBottom()
            }
          }
        }
        nl = buffer.indexOf('\n')
      }
    }
    if (!aiMsg.value.content) {
      aiMsg.value.content = '抱歉,暂时没有回答,请换个问题试试~'
    }
    await refreshSessions()
  } catch (e) {
    aiMsg.value.content = e.message || '抱歉,回答出错了,请稍后再试。'
  } finally {
    aiMsg.value.streaming = false
    loading.value = false
    scrollBottom()
  }
}

function scrollBottom() {
  nextTick(() => {
    if (listRef.value) listRef.value.scrollTop = listRef.value.scrollHeight
  })
}

onMounted(async () => {
  loading.value = true
  try {
    await refreshSessions()
    if (sessions.value.length) {
      currentSessionId.value = sessions.value[0].id
      await loadMessages(currentSessionId.value)
    } else {
      await newSession()
    }
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.chat-page {
  max-width: 1080px;
  margin: 0 auto;
}
.chat-wrap {
  display: flex;
  height: 66vh;
  min-height: 500px;
  overflow: hidden;
}
/* 会话栏 */
.session-panel {
  width: 230px;
  flex-shrink: 0;
  border-right: 1px solid #f3e0e8;
  display: flex;
  flex-direction: column;
  background: #fdf6f9;
}
.panel-head {
  padding: 12px;
  border-bottom: 1px solid #f3e0e8;
}
.btn-new {
  width: 100%;
  padding: 8px;
}
.session-list {
  flex: 1;
  overflow-y: auto;
  padding: 8px;
}
.session-item {
  padding: 10px 12px;
  border-radius: 10px;
  cursor: pointer;
  margin-bottom: 4px;
  transition: background 0.2s;
}
.session-item:hover {
  background: #fbeaf1;
}
.session-item.active {
  background: #f6d7e4;
}
.s-title {
  font-size: 14px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.s-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 11px;
  color: var(--text-light);
  margin-top: 2px;
}
.s-del {
  background: none;
  border: none;
  cursor: pointer;
  font-size: 12px;
  opacity: 0.5;
}
.s-del:hover {
  opacity: 1;
}
.panel-empty {
  padding: 20px 8px;
  text-align: center;
  font-size: 12px;
  color: var(--text-light);
}
/* 聊天区 */
.chat-area {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
}
.chat-list {
  flex: 1;
  overflow-y: auto;
  padding: 18px 20px;
}
.chat-empty {
  text-align: center;
  color: var(--text-light);
  font-size: 14px;
  line-height: 2;
  padding: 40px 0;
}
.msg-row {
  display: flex;
  margin-bottom: 16px;
}
.msg-row.user {
  justify-content: flex-end;
}
.msg-content {
  max-width: 84%;
}
.bubble {
  padding: 10px 16px;
  border-radius: 14px;
  font-size: 14px;
  line-height: 1.7;
  white-space: pre-wrap;
  word-break: break-word;
  display: inline-block;
}
.user .bubble {
  background: var(--primary);
  color: #fff;
  border-bottom-right-radius: 4px;
}
.ai .bubble {
  background: #f5eef2;
  color: var(--text-main);
  border-bottom-left-radius: 4px;
}
.bubble.streaming {
  border-right: 2px solid var(--primary);
}
.cursor {
  color: var(--primary);
  animation: blink 0.8s infinite;
}
@keyframes blink {
  0%, 100% { opacity: 1; }
  50% { opacity: 0; }
}
/* 套餐卡片 */
.pkg-cards {
  display: flex;
  gap: 12px;
  margin-top: 10px;
  overflow-x: auto;
  padding-bottom: 4px;
}
.pkg-card {
  flex: 0 0 200px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 10px rgba(216, 112, 147, 0.15);
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
}
.pkg-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 6px 16px rgba(216, 112, 147, 0.25);
}
.pkg-card img {
  width: 100%;
  height: 100px;
  object-fit: cover;
}
.pkg-info {
  padding: 8px 10px 10px;
}
.pkg-name {
  font-size: 13px;
  font-weight: 600;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.pkg-meta {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-top: 4px;
}
.pkg-price {
  color: var(--primary-dark);
  font-weight: 700;
  font-size: 14px;
}
.pkg-tag {
  font-size: 11px;
  background: var(--primary-light);
  color: var(--primary-dark);
  border-radius: 8px;
  padding: 0 6px;
}
.pkg-sub {
  margin-top: 2px;
  font-size: 11px;
  color: var(--text-light);
}
.chat-input {
  display: flex;
  gap: 10px;
  padding: 14px;
  border-top: 1px solid #f3e0e8;
}
.chat-input .form-input {
  flex: 1;
}
.btn-toggle {
  padding: 9px 14px;
  font-size: 15px;
}
@media (max-width: 768px) {
  .session-panel {
    display: none;
    position: absolute;
    left: 0;
    top: 0;
    bottom: 0;
    width: 70%;
    max-width: 230px;
    z-index: 50;
    box-shadow: 2px 0 12px rgba(0, 0, 0, 0.15);
  }
  .session-panel.open {
    display: flex;
  }
  .chat-wrap {
    position: relative;
  }
}
</style>
