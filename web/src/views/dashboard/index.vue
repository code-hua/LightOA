<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { getApprovalList } from '@/api/approval'
import { getNotificationList } from '@/api/notification'
import { getCalendarList } from '@/api/calendar'
import type { ApprovalForm, Notification, CalendarEvent } from '@/types'

const router = useRouter()
const userStore = useUserStore()

const pendingApprovals = ref<ApprovalForm[]>([])
const unreadNotifications = ref<Notification[]>([])
const todayEvents = ref<CalendarEvent[]>([])
const recentApprovals = ref<ApprovalForm[]>([])

const greeting = computed(() => {
  const h = new Date().getHours()
  if (h < 12) return '上午好'
  if (h < 18) return '下午好'
  return '晚上好'
})

onMounted(async () => {
  try {
    const [approvalRes, notifRes, calRes] = await Promise.all([
      getApprovalList(),
      getNotificationList(),
      getCalendarList(),
    ])
    pendingApprovals.value = approvalRes.data.filter((a: ApprovalForm) => a.status === 'pending')
    unreadNotifications.value = notifRes.data.filter((n: Notification) => !n.isRead)
    recentApprovals.value = approvalRes.data.slice(0, 5)
    todayEvents.value = calRes.data
  } catch {}
})

const approvalTypes: Record<string, { label: string; color: string; bg: string }> = {
  leave: { label: '请假', color: '#409EFF', bg: '#ECF5FF' },
  reimbursement: { label: '报销', color: '#67C23A', bg: '#F0F9EB' },
  travel: { label: '出差', color: '#E6A23C', bg: '#FDF6EC' },
  seal: { label: '用印', color: '#F56C6C', bg: '#FEF0F0' },
}

const statusMap: Record<string, { label: string; color: string }> = {
  pending: { label: '待审批', color: '#E6A23C' },
  approved: { label: '已通过', color: '#67C23A' },
  rejected: { label: '已驳回', color: '#F56C6C' },
}
</script>

<template>
  <div class="dashboard">
    <!-- 欢迎横幅 -->
    <div class="welcome-banner">
      <div>
        <h2>{{ greeting }}，{{ userStore.user?.name }}</h2>
        <p>欢迎使用 LightOA 智能办公系统</p>
      </div>
      <el-button type="primary" @click="router.push('/approval/apply')">发起审批</el-button>
    </div>

    <!-- 统计卡片 -->
    <div class="stat-cards">
      <div class="stat-card" @click="router.push('/approval/my-approval')">
        <div class="stat-icon" style="background: #ECF5FF; color: #409EFF">📋</div>
        <div class="stat-info">
          <div class="stat-value">{{ pendingApprovals.length }}</div>
          <div class="stat-label">待审批</div>
        </div>
      </div>
      <div class="stat-card" @click="router.push('/notification')">
        <div class="stat-icon" style="background: #FEF0F0; color: #F56C6C">🔔</div>
        <div class="stat-info">
          <div class="stat-value">{{ unreadNotifications.length }}</div>
          <div class="stat-label">未读通知</div>
        </div>
      </div>
      <div class="stat-card" @click="router.push('/calendar')">
        <div class="stat-icon" style="background: #F0F9EB; color: #67C23A">📅</div>
        <div class="stat-info">
          <div class="stat-value">{{ todayEvents.length }}</div>
          <div class="stat-label">日程安排</div>
        </div>
      </div>
      <div class="stat-card" @click="router.push('/contact')">
        <div class="stat-icon" style="background: #FDF6EC; color: #E6A23C">👥</div>
        <div class="stat-info">
          <div class="stat-value">6</div>
          <div class="stat-label">团队成员</div>
        </div>
      </div>
    </div>

    <div class="content-grid">
      <!-- 最近审批 -->
      <div class="panel">
        <div class="panel-header">
          <h3>最近审批</h3>
          <el-button text type="primary" @click="router.push('/approval/my-apply')">查看全部</el-button>
        </div>
        <div class="panel-body">
          <el-table :data="recentApprovals" size="small" stripe>
            <el-table-column prop="typeName" label="类型" width="80">
              <template #default="{ row }">
                <el-tag size="small" :color="approvalTypes[row.type]?.bg" :style="{ color: approvalTypes[row.type]?.color, border: 'none' }">
                  {{ approvalTypes[row.type]?.label }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="applicantName" label="申请人" width="80" />
            <el-table-column prop="status" label="状态">
              <template #default="{ row }">
                <span :style="{ color: statusMap[row.status]?.color }">{{ statusMap[row.status]?.label }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="时间" width="140" />
          </el-table>
        </div>
      </div>

      <!-- 通知公告 -->
      <div class="panel">
        <div class="panel-header">
          <h3>通知公告</h3>
          <el-button text type="primary" @click="router.push('/notification')">查看全部</el-button>
        </div>
        <div class="panel-body">
          <div v-if="unreadNotifications.length === 0" class="empty-state">暂无未读通知</div>
          <div v-for="n in unreadNotifications" :key="n.id" class="notif-item" @click="router.push(`/notification/${n.id}`)">
            <div class="notif-dot"></div>
            <div class="notif-content">
              <div class="notif-title">{{ n.title }}</div>
              <div class="notif-time">{{ n.createTime }}</div>
            </div>
          </div>
        </div>
      </div>

      <!-- 快捷入口 -->
      <div class="panel">
        <div class="panel-header"><h3>快捷入口</h3></div>
        <div class="panel-body shortcuts">
          <div class="shortcut-item" @click="router.push('/approval/apply')">
            <span class="shortcut-icon">📝</span>
            <span>发起审批</span>
          </div>
          <div class="shortcut-item" @click="router.push('/calendar')">
            <span class="shortcut-icon">📅</span>
            <span>写日程</span>
          </div>
          <div class="shortcut-item" @click="router.push('/contact')">
            <span class="shortcut-icon">📇</span>
            <span>通讯录</span>
          </div>
          <div class="shortcut-item" @click="router.push('/notification')">
            <span class="shortcut-icon">📢</span>
            <span>通知公告</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.dashboard {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.welcome-banner {
  background: linear-gradient(135deg, #409EFF 0%, #1d1e4b 100%);
  border-radius: 12px;
  padding: 28px 32px;
  color: white;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.welcome-banner h2 { font-size: 22px; margin-bottom: 6px; }
.welcome-banner p { opacity: 0.8; font-size: 14px; }

.stat-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.stat-card {
  background: white;
  border-radius: 10px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  cursor: pointer;
  transition: box-shadow 0.2s;
}

.stat-card:hover { box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08); }

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
}

.stat-value { font-size: 24px; font-weight: 700; color: var(--text-primary); }
.stat-label { font-size: 13px; color: var(--text-secondary); margin-top: 2px; }

.content-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
}

.content-grid .panel:last-child {
  grid-column: 1 / -1;
}

.panel {
  background: white;
  border-radius: 10px;
  overflow: hidden;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid var(--border-color);
}

.panel-header h3 { font-size: 15px; font-weight: 600; }

.panel-body { padding: 16px 20px; }

.notif-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 0;
  border-bottom: 1px solid #f5f7fa;
  cursor: pointer;
}

.notif-item:hover .notif-title { color: var(--primary-color); }
.notif-dot { width: 8px; height: 8px; border-radius: 50%; background: #F56C6C; flex-shrink: 0; }
.notif-title { font-size: 14px; color: var(--text-primary); }
.notif-time { font-size: 12px; color: var(--text-secondary); margin-top: 2px; }

.empty-state { text-align: center; color: var(--text-secondary); padding: 20px 0; }

.shortcuts {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
}

.shortcut-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 16px;
  border-radius: 8px;
  cursor: pointer;
  transition: background 0.2s;
}

.shortcut-item:hover { background: var(--bg-color); }
.shortcut-icon { font-size: 28px; }
.shortcut-item span:last-child { font-size: 13px; color: var(--text-regular); }
</style>
