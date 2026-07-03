<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getApprovalList } from '@/api/approval'
import { useUserStore } from '@/stores/user'
import type { ApprovalForm } from '@/types'

const router = useRouter()
const userStore = useUserStore()
const list = ref<ApprovalForm[]>([])
const loading = ref(false)
const activeTab = ref('all')

const statusMap: Record<string, { label: string; color: string; type: string }> = {
  pending: { label: '待审批', color: '#E6A23C', type: 'warning' },
  approved: { label: '已通过', color: '#67C23A', type: 'success' },
  rejected: { label: '已驳回', color: '#F56C6C', type: 'danger' },
}

const typeNames: Record<string, string> = {
  leave: '请假', reimbursement: '报销', travel: '出差', seal: '用印',
}

const filteredList = ref<ApprovalForm[]>([])

function filterList() {
  if (activeTab.value === 'all') filteredList.value = list.value
  else filteredList.value = list.value.filter(a => a.status === activeTab.value)
}

onMounted(async () => {
  loading.value = true
  try {
    const res = await getApprovalList('apply')
    list.value = res.data
    filterList()
  } finally { loading.value = false }
})

function handleTabChange() { filterList() }
</script>

<template>
  <div class="page">
    <div class="page-header">
      <h2 class="page-title">我的申请</h2>
      <el-button type="primary" @click="router.push('/approval/apply')">发起审批</el-button>
    </div>

    <el-card shadow="never">
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="全部" name="all" />
        <el-tab-pane label="待审批" name="pending" />
        <el-tab-pane label="已通过" name="approved" />
        <el-tab-pane label="已驳回" name="rejected" />
      </el-tabs>

      <el-table :data="filteredList" v-loading="loading" stripe empty-text="暂无审批记录">
        <el-table-column prop="typeName" label="类型" width="100">
          <template #default="{ row }">
            <el-tag size="small">{{ row.typeName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="内容摘要" show-overflow-tooltip>
          <template #default="{ row }">
            <template v-if="row.content">
              <span v-if="row.type === 'leave'">{{ row.content.leaveType }} · {{ row.content.reason }}</span>
              <span v-else-if="row.type === 'reimbursement'">¥{{ row.content.amount }} · {{ row.content.category }}</span>
              <span v-else-if="row.type === 'travel'">{{ row.content.destination }} · {{ row.content.reason }}</span>
              <span v-else>{{ row.content.reason }}</span>
            </template>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="approverName" label="审批人" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="(statusMap[row.status]?.type as any)" size="small">
              {{ statusMap[row.status]?.label }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="approvalComment" label="审批意见" show-overflow-tooltip>
          <template #default="{ row }">
            {{ row.approvalComment || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="提交时间" width="180" show-overflow-tooltip />
      </el-table>
    </el-card>
  </div>
</template>

<style scoped>
.page-title { font-size: 20px; font-weight: 600; }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
</style>
