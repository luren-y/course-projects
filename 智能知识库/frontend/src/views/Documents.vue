<template>
  <div class="documents-page">
    <!-- 顶部导航 -->
    <div class="page-header">
      <div>
        <el-button text @click="$router.push('/knowledge')">
          <el-icon><ArrowLeft /></el-icon> 返回知识库
        </el-button>
        <h2 style="margin-top: 8px;">{{ knowledgeBase?.name || '加载中...' }}</h2>
        <p v-if="knowledgeBase?.description" style="color: var(--text-tertiary); font-size: 14px;">
          {{ knowledgeBase.description }}
        </p>
        <!-- 文档/视频 切换标签 -->
        <div class="kb-tabs" style="margin-top: 12px;">
          <el-radio-group v-model="activeTab" size="small" @change="handleTabChange">
            <el-radio-button value="documents">
              <el-icon :size="14"><Document /></el-icon> 文档
            </el-radio-button>
            <el-radio-button value="videos">
              <el-icon :size="14"><VideoCamera /></el-icon> 视频
            </el-radio-button>
          </el-radio-group>
        </div>
      </div>
      <div class="header-actions">
        <el-input
          v-model="searchQuery"
          placeholder="搜索当前知识库..."
          :prefix-icon="Search"
          size="small"
          clearable
          style="width: 200px;"
          @input="filterDocs"
          @clear="filterDocs"
        />
        <el-button type="success" @click="showUploadDialog = true">
          <el-icon><Upload /></el-icon>上传文件
        </el-button>
        <el-button type="primary" @click="showCreateDialog = true">
          <el-icon><Plus /></el-icon>新建文档
        </el-button>
      </div>
    </div>

    <!-- 加载中 -->
    <div v-if="loading" style="text-align: center; padding: 80px 0;">
      <el-skeleton :rows="4" animated />
    </div>

    <!-- 文档列表 -->
    <div v-else-if="documents.length > 0" class="doc-grid">
      <DocCard
        v-for="doc in documents"
        :key="doc.id"
        :doc="doc"
        @index="indexDoc"
        @delete="handleDelete"
      />
    </div>

    <el-empty v-else description="该知识库还没有文档，点击上方按钮上传或新建" />

    <!-- 上传文件对话框 -->
    <el-dialog v-model="showUploadDialog" title="上传文件" width="520px" top="15vh">
      <el-form label-width="80px">
        <el-form-item label="知识库" required>
          <el-tag>{{ knowledgeBase?.name }}</el-tag>
        </el-form-item>
        <el-form-item label="选择文件" required>
          <el-upload
            ref="uploadRef"
            :auto-upload="false"
            :show-file-list="true"
            :limit="1"
            :on-change="handleFileChange"
            accept=".txt,.md,.pdf,.docx,.doc"
            drag
          >
            <el-icon class="el-icon--upload" :size="40"><UploadFilled /></el-icon>
            <div class="el-upload__text">
              拖拽文件到此处，或 <em>点击选择</em>
            </div>
            <template #tip>
              <div class="el-upload__tip">
                支持 txt / md / pdf / docx 格式
              </div>
            </template>
          </el-upload>
        </el-form-item>
        <el-form-item label="标题">
          <el-input v-model="uploadForm.title" :placeholder="selectedFile ? selectedFile.name.replace(/\.[^.]+$/, '') : '默认使用文件名'" />
        </el-form-item>
        <el-form-item label="标签">
          <el-select v-model="uploadForm.tag_ids" multiple placeholder="选择标签" style="width: 100%;">
            <el-option v-for="tag in tags" :key="tag.id" :label="tag.name" :value="tag.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showUploadDialog = false">取消</el-button>
        <el-button type="success" @click="handleUpload" :loading="uploading">
          {{ uploading ? '上传中...' : '开始上传' }}
        </el-button>
      </template>
    </el-dialog>

    <!-- 新建文档对话框（原有） -->
    <el-dialog v-model="showCreateDialog" title="新建文档" width="600px" top="10vh">
      <el-form :model="createForm" label-width="80px">
        <el-form-item label="标题" required>
          <el-input v-model="createForm.title" placeholder="文档标题" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input
            v-model="createForm.content"
            type="textarea"
            :rows="10"
            placeholder="文档内容（支持 Markdown 格式）"
          />
        </el-form-item>
        <el-form-item label="标签">
          <el-select v-model="createForm.tag_ids" multiple placeholder="选择标签" style="width: 100%;">
            <el-option v-for="tag in tags" :key="tag.id" :label="tag.name" :value="tag.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="createForm.status">
            <el-radio value="draft">草稿</el-radio>
            <el-radio value="published">发布</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="handleCreate" :loading="creating">创建</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowLeft, Plus, Upload, Search, Document, VideoCamera } from '@element-plus/icons-vue'
import { documentApi, tagApi, knowledgeApi, uploadApi } from '../api/index.js'
import { ElMessage, ElMessageBox } from 'element-plus'
import DocCard from '../components/DocCard.vue'

const route = useRoute()
const router = useRouter()
const kbId = Number(route.params.id)

const knowledgeBase = ref(null)
const documents = ref([])
const tags = ref([])
const loading = ref(true)
const searchQuery = ref('')
const allDocuments = ref([])
const activeTab = ref('documents')

const handleTabChange = (tab) => {
  if (tab === 'videos') {
    router.push(`/knowledge/${kbId}/videos`)
  }
}

// 上传对话框
const showUploadDialog = ref(false)
const uploading = ref(false)
const selectedFile = ref(null)
const uploadRef = ref(null)
const uploadForm = ref({
  title: '',
  tag_ids: []
})

// 新建文档对话框
const showCreateDialog = ref(false)
const creating = ref(false)
const createForm = ref({
  knowledge_base_id: kbId,
  title: '',
  content: '',
  status: 'draft',
  tag_ids: []
})

const loadData = async () => {
  loading.value = true
  try {
    const [kbData, docList, tagList] = await Promise.all([
      knowledgeApi.getBase(kbId),
      documentApi.getList({ knowledge_base_id: kbId }),
      tagApi.getList()
    ])
    knowledgeBase.value = kbData
    allDocuments.value = docList
    documents.value = docList
    tags.value = tagList
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

// 搜索筛选
const filterDocs = () => {
  const q = searchQuery.value.toLowerCase().trim()
  if (!q) {
    documents.value = allDocuments.value
    return
  }
  documents.value = allDocuments.value.filter(d =>
    d.title.toLowerCase().includes(q) ||
    (d.summary && d.summary.toLowerCase().includes(q))
  )
}

// 文件选择
const handleFileChange = (uploadFile) => {
  selectedFile.value = uploadFile.raw
  // 自动填充标题
  if (!uploadForm.value.title && uploadFile.name) {
    uploadForm.value.title = uploadFile.name.replace(/\.[^.]+$/, '')
  }
}

// 上传文件
const handleUpload = async () => {
  if (!selectedFile.value) {
    ElMessage.warning('请选择要上传的文件')
    return
  }
  uploading.value = true
  try {
    const formData = new FormData()
    formData.append('knowledge_base_id', kbId)
    formData.append('file', selectedFile.value)
    formData.append('title', uploadForm.value.title || selectedFile.value.name.replace(/\.[^.]+$/, ''))
    if (uploadForm.value.tag_ids.length > 0) {
      formData.append('tag_ids', JSON.stringify(uploadForm.value.tag_ids))
    }
    await uploadApi.uploadDocument(formData)
    ElMessage.success('上传成功！文件内容已提取并保存到知识库')
    showUploadDialog.value = false
    uploadForm.value = { title: '', tag_ids: [] }
    selectedFile.value = null
    await loadData()
  } catch (e) {
    console.error(e)
    ElMessage.error(e.response?.data?.detail || '上传失败')
  } finally {
    uploading.value = false
  }
}

// 新建文档
const handleCreate = async () => {
  if (!createForm.value.title.trim()) {
    ElMessage.warning('请输入文档标题')
    return
  }
  creating.value = true
  try {
    createForm.value.knowledge_base_id = kbId
    await documentApi.create(createForm.value)
    ElMessage.success('创建成功')
    showCreateDialog.value = false
    createForm.value = { knowledge_base_id: kbId, title: '', content: '', status: 'draft', tag_ids: [] }
    await loadData()
  } catch (e) {
    console.error(e)
  } finally {
    creating.value = false
  }
}

// 索引到 RAG
const indexDoc = async (doc) => {
  try {
    await documentApi.indexForRag(doc.id)
    ElMessage.success(`"${doc.title}" 已索引到知识库，AI 助手可以检索了`)
  } catch (e) {
    console.error(e)
  }
}

// 删除文档
const handleDelete = async (doc) => {
  try {
    await ElMessageBox.confirm(`确定删除文档"${doc.title}"吗？`, '确认删除')
    await documentApi.delete(doc.id)
    ElMessage.success('删除成功')
    await loadData()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

onMounted(loadData)
</script>

<style scoped>
.documents-page { max-width: 1200px; margin: 0 auto; }
.page-header {
  display: flex; justify-content: space-between; align-items: flex-start;
  margin-bottom: 24px;
}
.header-actions { display: flex; gap: 8px; }
.doc-grid {
  display: grid; grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}
</style>

@media (max-width: 768px) {
  .page-header { flex-direction: column !important; align-items: flex-start !important; gap: 12px !important; }
  .header-actions { width: 100%; flex-wrap: wrap !important; }
  .doc-grid { grid-template-columns: 1fr !important; }
}
