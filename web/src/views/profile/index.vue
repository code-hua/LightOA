<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useUserStore } from '@/stores/user'
import { changePassword } from '@/api/contact'
import { ElMessage } from 'element-plus'
import FaceRegister from '@/components/FaceRegister.vue'

const userStore = useUserStore()
const activeTab = ref('profile')

const profileForm = reactive({
  name: userStore.user?.name || '',
  email: userStore.user?.email || '',
  phone: userStore.user?.phone || '',
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: '',
})

const passwordRules = {
  oldPassword: [{ required: true, message: '请输入当前密码', trigger: 'blur' }],
  newPassword: [{ required: true, message: '请输入新密码', trigger: 'blur' }, { min: 6, message: '密码至少6位', trigger: 'blur' }],
  confirmPassword: [{
    validator: (_rule: any, value: string, callback: any) => {
      if (value !== passwordForm.newPassword) callback(new Error('两次密码不一致'))
      else callback()
    },
    trigger: 'blur',
  }],
}

const notifSettings = reactive({
  emailNotify: true,
  systemNotify: true,
  approvalNotify: true,
})

const passwordFormRef = ref()

function handleSaveProfile() {
  ElMessage.success('个人信息已保存')
}

async function handleChangePassword() {
  const valid = await passwordFormRef.value?.validate().catch(() => false)
  if (!valid) return
  try {
    await changePassword(passwordForm.oldPassword, passwordForm.newPassword)
    ElMessage.success('密码修改成功')
    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmPassword = ''
  } catch (e: any) {
    ElMessage.error(e.message)
  }
}

function handleSaveNotif() {
  ElMessage.success('通知设置已保存')
}
</script>

<template>
  <div class="page">
    <h2 class="page-title">个人设置</h2>

    <el-card shadow="never">
      <el-tabs v-model="activeTab" tab-position="left" style="height: 520px">
        <!-- 个人信息 -->
        <el-tab-pane label="个人信息" name="profile">
          <div class="tab-content">
            <div class="avatar-section">
              <el-avatar :size="72" style="background: #409EFF; font-size: 28px">
                {{ userStore.user?.name?.charAt(0) }}
              </el-avatar>
              <div>
                <h3>{{ userStore.user?.name }}</h3>
                <p>{{ userStore.user?.position }} · {{ userStore.user?.departmentName }}</p>
              </div>
            </div>

            <el-form :model="profileForm" label-width="80px" style="max-width: 400px; margin-top: 24px">
              <el-form-item label="姓名">
                <el-input v-model="profileForm.name" />
              </el-form-item>
              <el-form-item label="邮箱">
                <el-input v-model="profileForm.email" />
              </el-form-item>
              <el-form-item label="手机">
                <el-input v-model="profileForm.phone" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="handleSaveProfile">保存</el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-tab-pane>

        <!-- 修改密码 -->
        <el-tab-pane label="修改密码" name="password">
          <div class="tab-content">
            <el-form ref="passwordFormRef" :model="passwordForm" :rules="passwordRules" label-width="100px" style="max-width: 400px">
              <el-form-item label="当前密码" prop="oldPassword">
                <el-input v-model="passwordForm.oldPassword" type="password" show-password />
              </el-form-item>
              <el-form-item label="新密码" prop="newPassword">
                <el-input v-model="passwordForm.newPassword" type="password" show-password />
              </el-form-item>
              <el-form-item label="确认密码" prop="confirmPassword">
                <el-input v-model="passwordForm.confirmPassword" type="password" show-password />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="handleChangePassword">修改密码</el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-tab-pane>

        <!-- 人脸注册 -->
        <el-tab-pane label="人脸识别" name="face">
          <div class="tab-content">
            <FaceRegister />
          </div>
        </el-tab-pane>

        <!-- 通知设置 -->
        <el-tab-pane label="通知设置" name="notification">
          <div class="tab-content">
            <h3 style="margin-bottom: 20px">消息通知偏好</h3>
            <el-form label-width="140px" style="max-width: 400px">
              <el-form-item label="邮件通知">
                <el-switch v-model="notifSettings.emailNotify" />
              </el-form-item>
              <el-form-item label="系统通知">
                <el-switch v-model="notifSettings.systemNotify" />
              </el-form-item>
              <el-form-item label="审批通知">
                <el-switch v-model="notifSettings.approvalNotify" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="handleSaveNotif">保存设置</el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<style scoped>
.page-title { font-size: 20px; font-weight: 600; margin-bottom: 20px; }
.tab-content { padding: 0 20px; }
.avatar-section { display: flex; align-items: center; gap: 16px; }
.avatar-section h3 { font-size: 18px; margin-bottom: 4px; }
.avatar-section p { color: var(--text-secondary); font-size: 14px; }
</style>
