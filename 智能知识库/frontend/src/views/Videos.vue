<template>
  <div class="videos-page">
    <!-- 顶部导航 -->
    <div class="page-header">
      <div>
        <el-button text @click="$router.push('/knowledge')">
          <el-icon><ArrowLeft /></el-icon> 返回知识库
        </el-button>
        <h2 style="margin-top: 8px;">{{ kbName }}</h2>
        <p style="color: var(--text-tertiary); font-size: 14px;">上传和管理学习视频，在线观看</p>
        <div class="kb-tabs" style="margin-top: 12px;">
          <el-radio-group model-value="videos" size="small" @change="handleTabChange">
            <el-radio-button value="documents">
              <el-icon :size="14"><Document /></el-icon> 文档
            </el-radio-button>
            <el-radio-button value="videos">
              <el-icon :size="14"><VideoCamera /></el-icon> 视频
            </el-radio-button>
          </el-radio-group>
        </div>
      </div>
      <el-button type="danger" :icon="VideoCamera" @click="showUpload = true">
        上传视频
      </el-button>
    </div>

    <!-- 加载中 -->
    <div v-if="loading" style="text-align: center; padding: 80px 0;">
      <el-skeleton :rows="3" animated />
    </div>

    <!-- 视频网格 -->
    <div v-else-if="videos.length > 0" class="video-grid">
      <div v-for="v in videos" :key="v.id" class="video-card" @click="playVideo(v)">
        <div class="video-thumb">
          <div class="video-placeholder">
            <el-icon :size="48" color="#fff"><VideoCamera /></el-icon>
          </div>
          <div class="video-duration" v-if="v.duration">
            {{ formatDuration(v.duration) }}
          </div>
          <div class="video-play-icon">
            <el-icon :size="36" color="#fff"><VideoPlay /></el-icon>
          </div>
        </div>
        <div class="video-info">
          <h3 class="video-title">{{ v.title }}</h3>
          <p class="video-desc">{{ v.description || '暂无描述' }}</p>
          <div class="video-meta">
            <span>{{ formatFileSize(v.file_size) }}</span>
            <span>{{ formatDate(v.created_at) }}</span>
            <el-button text type="danger" size="small" @click.stop="handleDelete(v)">
              删除
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <el-empty v-else description="还没有视频，点击右上角上传" />

    <!-- 播放器对话框 -->
    <el-dialog v-model="showPlayer" :title="currentVideo?.title" width="800px" top="3vh" destroy-on-close>
      <div class="video-player-wrapper">
        <video
          ref="videoRef"
          :src="currentVideo?.streamUrl"
          controls
          class="video-player"
          style="width: 100%; border-radius: 8px;"
        >
          您的浏览器不支持视频播放
        </video>
      </div>
      <template #footer>
        <div class="player-footer">
          <span>{{ currentVideo?.description }}</span>
          <span v-if="currentVideo?.duration">
            时长: {{ formatDuration(currentVideo.duration) }}
          </span>
        </div>
      </template>
    </el-dialog>

    <!-- 上传对话框 -->
    <el-dialog v-model="showUpload" title="上传学习视频" width="520px" top="10vh">
      <el-form label-width="80px">
        <el-form-item label="知识库">
          <el-tag>{{ kbName }}</el-tag>
        </el-form-item>
        <el-form-item label="视频文件" required>
          <el-upload
            ref="uploadRef"
            :auto-upload="false"
            :limit="1"
            :on-change="handleFileChange"
            accept=".mp4,.webm,.avi,.mov,.mkv,.flv"
            drag
          >
            <el-icon class="el-icon--upload" :size="40"><VideoCamera /></el-icon>
            <div class="el-upload__text">
              拖拽视频到此处，或 <em>点击选择</em>
            </div>
            <template #tip>
              <div class="el-upload__tip">支持 mp4 / webm / avi / mov / mkv 格式</div>
            </template>
          </el-upload>
        </el-form-item>
        <el-form-item label="标题" required>
          <el-input v-model="uploadForm.title" :placeholder="selectedFile?.name?.replace(/\.[^.]+$/, '') || '视频标题'" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="uploadForm.description" type="textarea" :rows="2" placeholder="视频内容简介" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showUpload = false">取消</el-button>
        <el-button type="danger" @click="handleUpload" :loading="uploading">
          {{ uploading ? '上传中...' : '开始上传' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowLeft, VideoCamera, VideoPlay, Document } from '@element-plus/icons-vue'
import { knowledgeApi, videoApi, getVideoStreamUrl } from '../api/index.js'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const kbId = Number(route.params.id)

const handleTabChange = (tab) => {
  if (tab === 'documents') {
    router.push(`/knowledge/${kbId}/documents`)
  }
}

const kbName = ref('')
const videos = ref([])
const loading = ref(true)

// 播放器
const showPlayer = ref(false)
const currentVideo = ref(null)
const videoRef = ref(null)

// 上传
const showUpload = ref(false)
const uploading = ref(false)
const selectedFile = ref(null)
const uploadRef = ref(null)
const uploadForm = ref({ title: '', description: '' })

const formatDuration = (seconds) => {
  if (!seconds) return ''
  const m = Math.floor(seconds / 60)
  const s = seconds % 60
  return `${m}:${String(s).padStart(2, '0')}`
}

const formatFileSize = (bytes) => {
  if (!bytes) return ''
  if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(1)} KB`
  return `${(bytes / (1024 * 1024)).toFixed(1)} MB`
}

const formatDate = (d) => d ? new Date(d).toLocaleDateString('zh-CN') : ''

const loadData = async () => {
  loading.value = true
  try {
    const [kb, videoList] = await Promise.all([
      knowledgeApi.getBase(kbId),
      videoApi.getList(kbId)
    ])
    kbName.value = kb.name
    videos.value = videoList
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const playVideo = (video) => {
  currentVideo.value = {
    ...video,
    streamUrl: getVideoStreamUrl(video.id)
  }
  showPlayer.value = true
}

// 文件选择
const handleFileChange = (uploadFile) => {
  selectedFile.value = uploadFile.raw
  if (!uploadForm.value.title && uploadFile.name) {
    uploadForm.value.title = uploadFile.name.replace(/\.[^.]+$/, '')
  }
}

// 上传
const handleUpload = async () => {
  if (!selectedFile.value) {
    ElMessage.warning('请选择视频文件')
    return
  }
  if (!uploadForm.value.title.trim()) {
    ElMessage.warning('请输入视频标题')
    return
  }
  uploading.value = true
  try {
    const formData = new FormData()
    formData.append('knowledge_base_id', kbId)
    formData.append('file', selectedFile.value)
    formData.append('title', uploadForm.value.title)
    formData.append('description', uploadForm.value.description || '')
    await videoApi.upload(formData)
    ElMessage.success('上传成功！')
    showUpload.value = false
    uploadForm.value = { title: '', description: '' }
    selectedFile.value = null
    await loadData()
  } catch (e) {
    ElMessage.error(e.response?.data?.detail || '上传失败')
  } finally {
    uploading.value = false
  }
}

// 删除
const handleDelete = async (video) => {
  try {
    await ElMessageBox.confirm(`确定删除视频"${video.title}"吗？`, '确认')
    await videoApi.delete(video.id)
    ElMessage.success('已删除')
    await loadData()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

onMounted(loadData)
</script>

<style scoped>
.videos-page { max-width: 1100px; margin: 0 auto; }
.page-header {
  display: flex; justify-content: space-between; align-items: flex-start;
  margin-bottom: 28px;
}
.page-header h2 { font-size: 22px; }

.video-grid {
  display: grid; grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.video-card {
  border-radius: 12px; overflow: hidden;
  border: 1px solid var(--border-color, #e8e8e8);
  background: var(--card-bg, #fff);
  cursor: pointer; transition: all 0.3s;
}
.video-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 32px rgba(0,0,0,0.1);
}

.video-thumb {
  position: relative; height: 180px;
  background: linear-gradient(135deg, #0a0e1a, #141c2a);
  display: flex; align-items: center; justify-content: center;
  overflow: hidden;
}
.video-placeholder { opacity: 0.4; }
.video-play-icon {
  position: absolute; top: 50%; left: 50%; transform: translate(-50%, -50%);
  opacity: 0; transition: all 0.3s;
  background: rgba(0,0,0,0.5); border-radius: 50%;
  width: 60px; height: 60px;
  display: flex; align-items: center; justify-content: center;
}
.video-card:hover .video-play-icon { opacity: 1; }
.video-duration {
  position: absolute; right: 8px; bottom: 8px;
  background: rgba(0,0,0,0.7); color: #fff;
  padding: 2px 8px; border-radius: 4px; font-size: 12px;
}

.video-info { padding: 14px; }
.video-title { font-size: 15px; font-weight: 500; margin-bottom: 4px; }
.video-desc {
  font-size: 13px; color: var(--text-secondary, #888);
  overflow: hidden; text-overflow: ellipsis; white-space: nowrap;
  margin-bottom: 8px;
}
.video-meta {
  display: flex; justify-content: space-between; align-items: center;
  font-size: 12px; color: var(--text-tertiary);
}

.video-player-wrapper {
  background: #000; border-radius: 8px; overflow: hidden;
}
.player-footer {
  display: flex; justify-content: space-between; font-size: 13px; color: var(--text-tertiary);
}
</style>

@media (max-width: 768px) {
  .page-header { flex-direction: column !important; align-items: flex-start !important; gap: 12px !important; }
  .video-grid { grid-template-columns: 1fr !important; }
}
