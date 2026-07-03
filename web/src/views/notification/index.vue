<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getNotificationList, markNotificationRead, createNotification } from '@/api/notification'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import type { Notification } from '@/types'

const router = useRouter()
const userStore = useUserStore()
const notifications = ref<Notification[]>([])
const loading = ref(false)
const activeTab = ref('all')

const dialogVisible = ref(false)
const form = ref({ title: '', content: '', type: 'system' })
const formRules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }],
}
const formRef = ref()

const typeMap: Record<string, { label: string; color: string; bg: string }> = {
  system: { label: '系统公告', color: '#409EFF', bg: '#ECF5FF' },
  department: { label: '部门通知', color: '#E6A23C', bg: '#FDF6EC' },
}

const filteredList = computed(() => {
  if (activeTab.value === 'all') return notifications.value
  if (activeTab.value === 'unread') return notifications.value.filter(n => !n.isRead)
  return notifications.value.filter(n => n.type === activeTab.value)
})

const unreadCount = computed(() => notifications.value.filter(n => !n.isRead).length)

onMounted(async () => {
  loading.value = true
  try {
    const res = await getNotificationList()
    notifications.value = res.data
  } finally { loading.value = false }
})

async function handleClick(n: Notification) {
  if (!n.isRead) {
    await markNotificationRead(n.id).catch(() => {})
    n.isRead = true
  }
  router.push(`/notification/${n.id}`)
}

function openPublish() {
  form.value = { title: '', content: '', type: 'system' }
  dialogVisible.value = true
}

async function handlePublish() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  try {
    const res = await createNotification(form.value)
    notifications.value.unshift(res.data)
    dialogVisible.value = false
    ElMessage.success('发布成功')
  } catch (e: any) {
    ElMessage.error(e.message)
  }
}
</script>

<template>
  <div class="page">
    <div class="page-header">
      <h2 class="page-title">通知公告</h2>
      <el-button v-if="userStore.isAdmin || userStore.isManager" type="primary" @click="openPublish">发布公告</el-button>
    </div>

    <el-card shadow="never">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="全部" name="all" />
        <el-tab-pane name="unread">
          <template #label>
            未读 <el-badge :value="unreadCount" :max="99" type="danger" style="margin-left: 4px" />
          </template>
        </el-tab-pane>
        <el-tab-pane label="系统公告" name="system" />
        <el-tab-pane label="部门通知" name="department" />
      </el-tabs>

      <div v-loading="loading">
        <div v-if="filteredList.length === 0" class="empty-state">暂无通知</div>
        <div
          v-for="n in filteredList"
          :key="n.id"
          class="notif-item"
          :class="{ unread: !n.isRead }"
          @click="handleClick(n)"
        >
          <div class="notif-dot" v-if="!n.isRead"></div>
          <div class="notif-dot" v-else style="background: #dcdfe6"></div>
          <div class="notif-body">
            <div class="notif-header">
              <el-tag size="small" :color="typeMap[n.type]?.bg" :style="{ color: typeMap[n.type]?.color, border: 'none' }">
                {{ typeMap[n.type]?.label }}
              </el-tag>
              <span class="notif-title">{{ n.title }}</span>
            </div>
            <div class="notif-meta">
              <span>{{ n.publisherName }}</span>
              <span>·</span>
              <span>{{ n.createTime }}</span>
            </div>
          </div>
          <el-icon class="notif-arrow"><ArrowRight /></el-icon>
        </div>
      </div>
    </el-card>

    <!-- 发布公告弹窗 -->
    <el-dialog v-model="dialogVisible" title="发布公告" width="560px">
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="80px">
        <el-form-item label="公告类型" prop="type">
          <el-radio-group v-model="form.type">
            <el-radio value="system">系统公告</el-radio>
            <el-radio value="department">部门通知</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入公告标题" />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="6" placeholder="请输入公告内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handlePublish">发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.page-title { font-size: 20px; font-weight: 600; }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }

.notif-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px 12px;
  border-bottom: 1px solid #f5f7fa;
  cursor: pointer;
  transition: background 0.15s;
}

.notif-item:hover { background: #f9fafc; }
.notif-item.unread { background: #f0f7ff; }

.notif-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #F56C6C;
  flex-shrink: 0;
}

.notif-body { flex: 1; }
.notif-header { display: flex; align-items: center; gap: 8px; margin-bottom: 4px; }
.notif-title { font-size: 15px; font-weight: 500; color: var(--text-primary); }
.notif-meta { font-size: 12px; color: var(--text-secondary); display: flex; gap: 6px; }
.notif-arrow { color: var(--text-placeholder); }
.empty-state { text-align: center; color: var(--text-secondary); padding: 40px 0; }
</style>
