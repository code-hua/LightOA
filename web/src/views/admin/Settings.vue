<script setup lang="ts">
import { reactive } from 'vue'
import { ElMessage } from 'element-plus'

const settings = reactive({
  siteName: '简捷OA',
  siteDesc: '轻量级办公自动化系统',
  maxUploadSize: 10,
  sessionTimeout: 30,
  allowRegister: false,
  smtpHost: '',
  smtpPort: 465,
  smtpUser: '',
})

function handleSave() {
  ElMessage.success('系统设置已保存')
}
</script>

<template>
  <div class="page">
    <h2 class="page-title">系统设置</h2>

    <el-card shadow="never">
      <el-tabs>
        <el-tab-pane label="基本设置">
          <el-form :model="settings" label-width="120px" style="max-width: 500px; margin-top: 16px">
            <el-form-item label="系统名称">
              <el-input v-model="settings.siteName" />
            </el-form-item>
            <el-form-item label="系统描述">
              <el-input v-model="settings.siteDesc" type="textarea" :rows="2" />
            </el-form-item>
            <el-form-item label="允许注册">
              <el-switch v-model="settings.allowRegister" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSave">保存</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="安全设置">
          <el-form :model="settings" label-width="120px" style="max-width: 500px; margin-top: 16px">
            <el-form-item label="上传大小限制">
              <el-input-number v-model="settings.maxUploadSize" :min="1" :max="50" />
              <span style="margin-left: 8px; color: var(--text-secondary)">MB</span>
            </el-form-item>
            <el-form-item label="会话超时">
              <el-input-number v-model="settings.sessionTimeout" :min="5" :max="1440" />
              <span style="margin-left: 8px; color: var(--text-secondary)">分钟</span>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSave">保存</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="邮件设置">
          <el-form :model="settings" label-width="120px" style="max-width: 500px; margin-top: 16px">
            <el-form-item label="SMTP服务器">
              <el-input v-model="settings.smtpHost" placeholder="smtp.example.com" />
            </el-form-item>
            <el-form-item label="SMTP端口">
              <el-input-number v-model="settings.smtpPort" :min="1" :max="65535" />
            </el-form-item>
            <el-form-item label="发件邮箱">
              <el-input v-model="settings.smtpUser" placeholder="noreply@example.com" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSave">保存</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<style scoped>
.page-title { font-size: 20px; font-weight: 600; margin-bottom: 20px; }
</style>
