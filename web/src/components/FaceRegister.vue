<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { registerFaceApi, getFaceStatusApi } from '@/api/auth'

const videoRef = ref<HTMLVideoElement>()
const canvasRef = ref<HTMLCanvasElement>()
const loading = ref(false)
const modelsLoaded = ref(false)
const cameraActive = ref(false)
const cameraStarting = ref(false)
const hasFace = ref(false)
const currentUser = ref<any>(null)

let faceapi: any = null

onMounted(async () => {
  const saved = localStorage.getItem('sso_user')
  if (saved) {
    try {
      currentUser.value = JSON.parse(saved)
    } catch {}
  }
  await loadModels()
  if (currentUser.value?.username) {
    await checkFaceStatus()
  }
})

async function loadModels() {
  try {
    const faceapiModule = await import('face-api.js')
    faceapi = faceapiModule.default || faceapiModule
    
    const MODEL_URL = '/models'
    await Promise.all([
      faceapi.nets.tinyFaceDetector.loadFromUri(MODEL_URL),
      faceapi.nets.faceLandmark68Net.loadFromUri(MODEL_URL),
      faceapi.nets.faceRecognitionNet.loadFromUri(MODEL_URL)
    ])
    
    modelsLoaded.value = true
  } catch (error) {
    console.error('Failed to load face-api models:', error)
  }
}

async function checkFaceStatus() {
  if (!currentUser.value?.username) {
    return
  }
  try {
    const res = await getFaceStatusApi(currentUser.value.username)
    hasFace.value = res.data.hasFace
  } catch (error) {
    console.error('Failed to check face status:', error)
  }
}

async function startCamera(): Promise<boolean> {
  cameraStarting.value = true
  try {
    const stream = await navigator.mediaDevices.getUserMedia({ 
      video: { width: 640, height: 480 } 
    })
    if (videoRef.value) {
      videoRef.value.srcObject = stream
      cameraActive.value = true
      await new Promise<void>((resolve) => {
        videoRef.value!.onloadedmetadata = () => {
          videoRef.value!.play()
          resolve()
        }
      })
      cameraStarting.value = false
      return true
    }
    cameraStarting.value = false
    return false
  } catch (error) {
    cameraStarting.value = false
    ElMessage.error('无法访问摄像头')
    return false
  }
}

function stopCamera() {
  if (videoRef.value && videoRef.value.srcObject) {
    const stream = videoRef.value.srcObject as MediaStream
    stream.getTracks().forEach(track => track.stop())
    videoRef.value.srcObject = null
    cameraActive.value = false
  }
}

async function detectFace() {
  if (!videoRef.value || !canvasRef.value || !faceapi) return null
  
  const video = videoRef.value
  const canvas = canvasRef.value
  canvas.width = video.videoWidth
  canvas.height = video.videoHeight
  
  const ctx = canvas.getContext('2d')
  if (ctx) {
    ctx.drawImage(video, 0, 0, canvas.width, canvas.height)
  }
  
  const detection = await faceapi
    .detectSingleFace(video, new faceapi.TinyFaceDetectorOptions())
    .withFaceLandmarks()
    .withFaceDescriptor()
  
  return detection
}

async function handleFaceRegister() {
  if (!currentUser.value?.username) {
    ElMessage.error('用户信息不存在，请重新登录')
    return
  }
  
  if (!modelsLoaded.value) {
    ElMessage.warning('模型尚未加载完成')
    return
  }
  
  loading.value = true
  
  const started = await startCamera()
  if (!started) {
    loading.value = false
    return
  }
  
  await new Promise(r => setTimeout(r, 800))
  
  const detection = await detectFace()
  if (!detection) {
    ElMessage.error('未检测到人脸，请正对摄像头')
    stopCamera()
    loading.value = false
    return
  }
  
  const embedding = Array.from(detection.descriptor) as number[]
  
  try {
    await registerFaceApi(currentUser.value.username, embedding)
    stopCamera()
    ElMessage.success('人脸注册成功')
    hasFace.value = true
  } catch (e: any) {
    ElMessage.error(e.message || '人脸注册失败')
    stopCamera()
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="face-register-container">
    <div class="face-status">
      <div class="status-icon" :class="{ registered: hasFace }">
        {{ hasFace ? '✅' : '⚠️' }}
      </div>
      <div class="status-info">
        <h4>人脸识别状态</h4>
        <p>{{ hasFace ? '已注册人脸，可使用人脸登录' : '未注册人脸' }}</p>
      </div>
    </div>
    
    <div class="camera-section">
      <div class="camera-container">
        <video ref="videoRef" autoplay muted playsinline v-show="cameraActive"></video>
        <canvas ref="canvasRef" style="display: none;"></canvas>
        <div v-if="!cameraActive" class="camera-placeholder">
          <div class="camera-icon">📷</div>
          <p>点击下方按钮启动摄像头</p>
        </div>
      </div>
    </div>
    
    <div class="action-section">
      <el-button 
        v-if="!cameraActive" 
        type="primary" 
        size="large" 
        @click="startCamera"
        :disabled="!modelsLoaded || cameraStarting"
        :loading="cameraStarting"
        style="width: 100%"
      >
        {{ cameraStarting ? '正在启动摄像头...' : '启动摄像头' }}
      </el-button>
      
      <el-button 
        v-else 
        type="success" 
        size="large" 
        :loading="loading"
        @click="handleFaceRegister"
        style="width: 100%"
      >
        {{ hasFace ? '重新注册人脸' : '注册人脸' }}
      </el-button>
      
      <el-button 
        v-if="cameraActive" 
        size="large" 
        @click="stopCamera"
        style="width: 100%; margin-top: 10px"
      >
        关闭摄像头
      </el-button>
    </div>
    
    <div class="face-tips">
      <h5>注册提示：</h5>
      <ul>
        <li>请确保光线充足，面部清晰可见</li>
        <li>请正对摄像头，保持自然表情</li>
        <li>注册后可使用人脸快速登录系统</li>
      </ul>
    </div>
  </div>
</template>

<style scoped>
.face-register-container {
  padding: 16px;
}

.face-status {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 6px;
  margin-bottom: 16px;
}

.status-icon {
  font-size: 24px;
}

.status-icon.registered {
  color: #67c23a;
}

.status-info h4 {
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 2px;
}

.status-info p {
  color: #909399;
  font-size: 12px;
}

.camera-section {
  margin-bottom: 16px;
}

.camera-container {
  width: 100%;
  aspect-ratio: 4/3;
  max-height: 320px;
  background: #f5f7fa;
  border-radius: 6px;
  overflow: hidden;
  position: relative;
}

.camera-container video {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.camera-placeholder {
  position: absolute;
  inset: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #909399;
}

.camera-icon {
  font-size: 36px;
  margin-bottom: 8px;
}

.action-section {
  margin-bottom: 16px;
}

.face-tips {
  padding: 12px;
  background: #fdf6ec;
  border-radius: 6px;
  border: 1px solid #faecd8;
}

.face-tips h5 {
  font-size: 13px;
  font-weight: 600;
  color: #e6a23c;
  margin-bottom: 6px;
}

.face-tips ul {
  margin: 0;
  padding-left: 16px;
}

.face-tips li {
  color: #909399;
  font-size: 12px;
  line-height: 1.6;
}
</style>
