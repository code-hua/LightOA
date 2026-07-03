<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getApprovalList, approveApproval } from '@/api/approval'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { ApprovalForm } from '@/types'

const userStore = useUserStore()
const list = ref<ApprovalForm[]>([])
const loading = ref(false)
const activeTab = ref('pending')
const dialogVisible = ref(false)
const currentApproval = ref<ApprovalForm | null>(null)
const approvalComment = ref('')
const approvalAction = ref<'approved' | 'rejected'>('approved')

const statusMap: Record<string, { label: string; type: string }> = {
  pending: { label: '待审批', type: 'warning' },
  approved: { label: '已通过', type: 'success' },
  rejected: { label: '已驳回', type: 'danger' },
}

const filteredList = ref<ApprovalForm[]>([])

function filterList() {
  let result = list.value
  if (activeTab.value !== 'all') {
    result = result.filter(a => a.status === activeTab.value)
  }
  filteredList.value = result
}

onMounted(async () => {
  loading.value = true
  try {
    const res = await getApprovalList('approve')
    list.value = res.data
    filterList()
  } finally { loading.value = false }
})

function openApproveDialog(approval: ApprovalForm, action: 'approved' | 'rejected') {
  currentApproval.value = approval
  approvalAction.value = action
  approvalComment.value = ''
  dialogVisible.value = true
}

async function confirmApproval() {
  if (!currentApproval.value) return
  try {
    await approveApproval(currentApproval.value.id, approvalAction.value, approvalComment.value)
    ElMessage.success(approvalAction.value === 'approved' ? '已同意' : '已驳回')
    dialogVisible.value = false
    // refresh
    const res = await getApprovalList('approve')
    list.value = res.data
    filterList()
  } catch (e: any) {
    ElMessage.error(e.message)
  }
}
</script>

<template>
  <div class="page">
    <h2 class="page-title">我的审批</h2>

    <el-card shadow="never">
      <el-tabs v-model="activeTab" @tab-change="filterList">
        <el-tab-pane label="待审批" name="pending" />
        <el-tab-pane label="已通过" name="approved" />
        <el-tab-pane label="已驳回" name="rejected" />
        <el-tab-pane label="全部" name="all" />
      </el-tabs>

      <el-table :data="filteredList" v-loading="loading" stripe empty-text="暂无审批记录">
        <el-table-column prop="applicantName" label="申请人" width="100" />
        <el-table-column prop="departmentName" label="部门" width="100" />
        <el-table-column prop="typeName" label="类型" width="100">
          <template #default="{ row }">
            <el-tag size="small">{{ row.typeName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="内容摘要" show-overflow-tooltip>
          <template #default="{ row }">
            <template v-if="row.content">
              <span v-if="row.type === 'leave'">{{ row.content.leaveType }} · {{ row.content.startTime }} ~ {{ row.content.endTime }} · {{ row.content.reason }}</span>
              <span v-else-if="row.type === 'reimbursement'">¥{{ row.content.amount }} · {{ row.content.detail }}</span>
              <span v-else-if="row.type === 'travel'">{{ row.content.destination }} · {{ row.content.startTime }} ~ {{ row.content.endTime }}</span>
              <span v-else>{{ row.content.reason }}</span>
            </template>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="(statusMap[row.status]?.type as any)" size="small">{{ statusMap[row.status]?.label }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="提交时间" width="180" show-overflow-tooltip />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <template v-if="row.status === 'pending'">
              <el-button type="primary" link size="small" @click="openApproveDialog(row, 'approved')">同意</el-button>
              <el-button type="danger" link size="small" @click="openApproveDialog(row, 'rejected')">驳回</el-button>
            </template>
            <span v-else class="comment-text">{{ row.approvalComment || '-' }}</span>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 审批弹窗 -->
    <el-dialog v-model="dialogVisible" :title="approvalAction === 'approved' ? '同意审批' : '驳回审批'" width="480px">
      <div v-if="currentApproval" class="approval-detail">
        <p><strong>申请人：</strong>{{ currentApproval.applicantName }}</p>
        <p><strong>类型：</strong>{{ currentApproval.typeName }}</p>
        <p><strong>时间：</strong>{{ currentApproval.createTime }}</p>
      </div>
      <el-form label-position="top">
        <el-form-item label="审批意见">
          <el-input v-model="approvalComment" type="textarea" :rows="3" :placeholder="approvalAction === 'approved' ? '同意（可选填写意见）' : '请填写驳回原因'" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button :type="approvalAction === 'approved' ? 'primary' : 'danger'" @click="confirmApproval">
          {{ approvalAction === 'approved' ? '确认同意' : '确认驳回' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.page-title { font-size: 20px; font-weight: 600; margin-bottom: 20px; }
.approval-detail p { margin-bottom: 8px; font-size: 14px; }
.comment-text { color: var(--text-secondary); font-size: 13px; }
</style>
