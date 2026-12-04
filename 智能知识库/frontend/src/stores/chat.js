import { defineStore } from 'pinia'
import { ref } from 'vue'
import { conversationApi, agentApi } from '../api/index.js'

export const useChatStore = defineStore('chat', () => {
  const conversations = ref([])
  const currentConvId = ref(null)
  const messages = ref([])
  const generatedFiles = ref([])
  const sending = ref(false)

  async function loadConversations() {
    try {
      conversations.value = await conversationApi.getList()
      if (conversations.value.length > 0 && !currentConvId.value) {
        currentConvId.value = conversations.value[0].id
        await loadMessages()
      }
    } catch (e) {
      console.error(e)
    }
  }

  async function loadMessages() {
    if (!currentConvId.value) return
    try {
      messages.value = await conversationApi.getMessages(currentConvId.value)
      generatedFiles.value = await conversationApi.getFiles(currentConvId.value)
    } catch (e) {
      console.error(e)
    }
  }

  async function newConversation() {
    try {
      const conv = await conversationApi.create({ title: '新对话' })
      currentConvId.value = conv.id
      messages.value = []
      generatedFiles.value = []
      await loadConversations()
      return conv
    } catch (e) {
      console.error(e)
    }
  }

  async function sendMessage(text) {
    if (!text.trim() || sending.value) return
    if (!currentConvId.value) {
      const conv = await newConversation()
      if (!conv) return
    }

    sending.value = true
    try {
      messages.value.push({
        id: Date.now(),
        role: 'user',
        content: text,
        created_at: new Date().toISOString()
      })

      const result = await agentApi.chat({
        conversation_id: currentConvId.value,
        message: text
      })

      messages.value.push({
        id: Date.now() + 1,
        role: 'assistant',
        content: result.reply,
        created_at: new Date().toISOString()
      })

      generatedFiles.value = await conversationApi.getFiles(currentConvId.value)
      return result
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

  return {
    conversations,
    currentConvId,
    messages,
    generatedFiles,
    sending,
    loadConversations,
    loadMessages,
    newConversation,
    sendMessage
  }
})
