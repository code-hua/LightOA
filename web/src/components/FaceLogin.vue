<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { loginFaceApi } from '@/api/auth'

const router = useRouter()
const userStore = useUserStore()

const videoRef = ref<HTMLVideoElement>()
const canvasRef = ref<HTMLCanvasElement>()
const loading = ref(false)
const modelsLoaded = ref(false)
const cameraActive = ref(false)
const cameraStarting = ref(false)

let faceapi: any = null

onMounted(async () => {
  await loadModels()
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

async function handleFaceLogin() {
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
    const res = await loginFaceApi(embedding)
    const { user: backendUser, score } = res.data as any
    const { token, nickname, ...rest } = backendUser
    const user = { ...rest, name: nickname, token }
    
    localStorage.setItem('sso_token', token)
    localStorage.setItem('sso_user', JSON.stringify(user))
    userStore.setUser(user)
    
    stopCamera()
    ElMessage.success('登录成功')
    router.push('/dashboard')
  } catch (e: any) {
    ElMessage.error(e.message || '人脸识别失败')
    stopCamera()
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="face-login-container">
    <div class="face-header">
      <h3>人脸识别登录</h3>
      <p class="subtitle">请正对摄像头完成身份验证</p>
    </div>
    
    <div class="camera-container">
      <video ref="videoRef" autoplay muted playsinline v-show="cameraActive"></video>
      <canvas ref="canvasRef" style="display: none;"></canvas>
      <div v-if="!cameraActive" class="camera-placeholder">
        <div class="camera-icon">📷</div>
        <p>点击下方按钮启动摄像头</p>
      </div>
    </div>
    
    <div class="action-buttons">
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
        @click="handleFaceLogin"
        style="width: 100%"
      >
        人脸识别登录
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
    
    <div class="face-hint">
      <p>首次使用请先在个人中心注册人脸</p>
    </div>
  </div>
</template>

<style scoped>
.face-login-container {
  padding: 20px 0;
}

.face-header {
  text-align: center;
  margin-bottom: 20px;
}

.face-header h3 {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 8px;
}

.face-header .subtitle {
  color: #909399;
  font-size: 14px;
}

.camera-container {
  width: 100%;
  aspect-ratio: 4/3;
  max-height: 280px;
  background: #f5f7fa;
  border-radius: 8px;
  overflow: hidden;
  margin-bottom: 20px;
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
  font-size: 48px;
  margin-bottom: 12px;
}

.action-buttons {
  margin-bottom: 16px;
}

.face-hint {
  text-align: center;
  color: #909399;
  font-size: 12px;
}
</style>
