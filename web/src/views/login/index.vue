<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { loginApi } from '@/api/auth'
import FaceLogin from '@/components/FaceLogin.vue'

const router = useRouter()
const userStore = useUserStore()

const form = reactive({ username: '', password: '' })
const loading = ref(false)
const formRef = ref()
const loginMode = ref<'password' | 'face'>('password')

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
}

async function handleLogin() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    const res = await loginApi(form.username, form.password)
    const { token, nickname, ...rest } = res.data as any
    const user = { ...rest, name: nickname }
    localStorage.setItem('sso_token', token)
    localStorage.setItem('sso_user', JSON.stringify(user))
    userStore.setUser(user)
    ElMessage.success('登录成功')
    router.push('/dashboard')
  } catch (e: any) {
    ElMessage.error(e.message || '登录失败')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login-page">
    <div class="login-left">
      <div class="brand">
        <h1>LightOA</h1>
        <p>轻量级办公自动化系统</p>
      </div>
      <div class="features">
        <div class="feature-item">
          <div class="feature-icon">📋</div>
          <div>
            <h3>智能审批</h3>
            <p>在线发起、审批各类申请</p>
          </div>
        </div>
        <div class="feature-item">
          <div class="feature-icon">📅</div>
          <div>
            <h3>日程管理</h3>
            <p>高效安排工作与日程</p>
          </div>
        </div>
        <div class="feature-item">
          <div class="feature-icon">👥</div>
          <div>
            <h3>团队协作</h3>
            <p>通讯录、公告一站通</p>
          </div>
        </div>
      </div>
    </div>

    <div class="login-right">
      <div class="login-box">
        <div class="login-tabs">
          <div 
            class="tab-item" 
            :class="{ active: loginMode === 'password' }"
            @click="loginMode = 'password'"
          >
            密码登录
          </div>
          <div 
            class="tab-item" 
            :class="{ active: loginMode === 'face' }"
            @click="loginMode = 'face'"
          >
            人脸识别
          </div>
        </div>

        <template v-if="loginMode === 'password'">
          <h2>登录</h2>
          <p class="subtitle">请输入账号密码登录系统</p>

          <el-form ref="formRef" :model="form" :rules="rules" @keyup.enter="handleLogin">
            <el-form-item prop="username">
              <el-input v-model="form.username" placeholder="用户名" size="large" prefix-icon="User" />
            </el-form-item>
            <el-form-item prop="password">
              <el-input v-model="form.password" type="password" placeholder="密码" size="large" prefix-icon="Lock" show-password />
            </el-form-item>
            <el-button type="primary" size="large" :loading="loading" style="width: 100%" @click="handleLogin">
              登 录
            </el-button>
          </el-form>

          <div class="demo-accounts">
            <p>测试账号：</p>
            <el-tag size="small" @click="form.username = 'admin'; form.password = '123qwe'">管理员 admin</el-tag>
            <el-tag size="small" type="success" @click="form.username = 'zhangsan'; form.password = '123456'">主管 zhangsan</el-tag>
            <el-tag size="small" type="info" @click="form.username = 'lisi'; form.password = '123456'">员工 lisi</el-tag>
          </div>
        </template>

        <template v-else>
          <FaceLogin />
        </template>
      </div>
    </div>
  </div>
</template>

<style scoped>
.login-page {
  display: flex;
  min-height: 100vh;
}

.login-left {
  flex: 1;
  background: linear-gradient(135deg, #409EFF 0%, #1d1e4b 100%);
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: 60px 80px;
  color: white;
}

.brand h1 {
  font-size: 42px;
  font-weight: 700;
  margin-bottom: 8px;
}

.brand p {
  font-size: 18px;
  opacity: 0.85;
  margin-bottom: 60px;
}

.features {
  display: flex;
  flex-direction: column;
  gap: 32px;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 16px;
}

.feature-icon {
  font-size: 28px;
  width: 56px;
  height: 56px;
  background: rgba(255, 255, 255, 0.15);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.feature-item h3 {
  font-size: 16px;
  margin-bottom: 4px;
}

.feature-item p {
  font-size: 14px;
  opacity: 0.75;
}

.login-right {
  width: 480px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: white;
}

.login-box {
  width: 340px;
}

.login-tabs {
  display: flex;
  margin-bottom: 24px;
  border-bottom: 1px solid #ebeef5;
}

.tab-item {
  flex: 1;
  text-align: center;
  padding: 12px 0;
  cursor: pointer;
  color: #909399;
  font-size: 14px;
  transition: all 0.3s;
}

.tab-item.active {
  color: #409EFF;
  border-bottom: 2px solid #409EFF;
}

.login-box h2 {
  font-size: 28px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 8px;
}

.subtitle {
  color: #909399;
  margin-bottom: 36px;
}

.demo-accounts {
  margin-top: 24px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

.demo-accounts p {
  font-size: 12px;
  color: #909399;
  margin-bottom: 8px;
}

.demo-accounts .el-tag {
  cursor: pointer;
  margin-right: 8px;
  margin-bottom: 4px;
}

@media (max-width: 768px) {
  .login-left { display: none; }
  .login-right { width: 100%; }
}
</style>
