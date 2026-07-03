<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getNotificationList } from '@/api/notification'
import type { Notification } from '@/types'

const route = useRoute()
const router = useRouter()
const notification = ref<Notification | null>(null)
const loading = ref(false)

onMounted(async () => {
  loading.value = true
  try {
    const res = await getNotificationList()
    const id = Number(route.params.id)
    notification.value = res.data.find((n: Notification) => n.id === id) || null
  } finally { loading.value = false }
})

const typeMap: Record<string, { label: string; color: string; bg: string }> = {
  system: { label: '系统公告', color: '#409EFF', bg: '#ECF5FF' },
  department: { label: '部门通知', color: '#E6A23C', bg: '#FDF6EC' },
}
</script>

<template>
  <div class="page" v-loading="loading">
    <el-page-header @back="router.push('/notification')" title="返回列表" :content="notification?.title || '通知详情'" />

    <el-card shadow="never" style="margin-top: 20px" v-if="notification">
      <div class="detail-header">
        <el-tag size="small" :color="typeMap[notification.type]?.bg" :style="{ color: typeMap[notification.type]?.color, border: 'none' }">
          {{ typeMap[notification.type]?.label }}
        </el-tag>
        <h2>{{ notification.title }}</h2>
        <div class="meta">
          <span>发布者：{{ notification.publisherName }}</span>
          <span>·</span>
          <span>{{ notification.createTime }}</span>
        </div>
      </div>
      <el-divider />
      <div class="detail-content">{{ notification.content }}</div>
    </el-card>

    <el-empty v-if="!loading && !notification" description="通知不存在" />
  </div>
</template>

<style scoped>
.detail-header { text-align: center; }
.detail-header h2 { font-size: 22px; font-weight: 600; margin: 12px 0 8px; }
.meta { font-size: 13px; color: var(--text-secondary); display: flex; justify-content: center; gap: 8px; }
.detail-content { font-size: 15px; line-height: 1.8; color: var(--text-regular); white-space: pre-wrap; }
</style>
