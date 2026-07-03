<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { createApproval } from '@/api/approval'
import { getUserList } from '@/api/contact'
import { useUserStore } from '@/stores/user'
import type { ApprovalType } from '@/types'
import type { User } from '@/types'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const userList = ref<User[]>([])

const form = reactive({
  type: '' as ApprovalType | '',
  leaveType: '',
  startTime: '',
  endTime: '',
  reason: '',
  amount: undefined as number | undefined,
  category: '',
  detail: '',
  destination: '',
  approverId: null as number | null,
})

const approvalTypes = [
  { value: 'leave', label: '请假', icon: '🏖️' },
  { value: 'reimbursement', label: '报销', icon: '💰' },
  { value: 'travel', label: '出差', icon: '✈️' },
  { value: 'seal', label: '用印', icon: '🔏' },
]

const typeNames: Record<string, string> = {
  leave: '请假', reimbursement: '报销', travel: '出差', seal: '用印',
}

const leaveTypes = ['事假', '病假', '年假', '婚假', '产假', '其他']

const approverOptions = ref<User[]>([])

onMounted(async () => {
  try {
    const res = await getUserList()
    userList.value = res.data
    approverOptions.value = userList.value.filter(u => u.id !== userStore.user?.id)
    // 默认选中上次选择的审批人
    const lastId = localStorage.getItem('last_approver_id')
    if (lastId && approverOptions.value.some(u => u.id === Number(lastId))) {
      form.approverId = Number(lastId)
    }
  } catch {}
})

function fmtDate(d: any): string {
  if (!d) return ''
  const date = new Date(d)
  const pad = (n: number) => String(n).padStart(2, '0')
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}`
}

async function handleSubmit() {
  if (!form.type) { ElMessage.warning('请选择审批类型'); return }
  if (!form.approverId) { ElMessage.warning('请选择审批人'); return }
  if (!form.reason && !form.detail) { ElMessage.warning('请填写事由'); return }

  let content: Record<string, any> = {}
  if (form.type === 'leave') {
    content = { leaveType: form.leaveType, startTime: fmtDate(form.startTime), endTime: fmtDate(form.endTime), reason: form.reason }
  } else if (form.type === 'reimbursement') {
    content = { amount: form.amount, category: form.category, detail: form.detail }
  } else if (form.type === 'travel') {
    content = { destination: form.destination, startTime: fmtDate(form.startTime), endTime: fmtDate(form.endTime), reason: form.reason }
  } else {
    content = { reason: form.reason }
  }

  loading.value = true
  try {
    await createApproval({ type: form.type, typeName: typeNames[form.type], content, approverId: form.approverId, ccList: [] })
    localStorage.setItem('last_approver_id', String(form.approverId))
    ElMessage.success('审批单已提交')
    router.push('/approval/my-apply')
  } catch (e: any) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="page">
    <h2 class="page-title">发起审批</h2>

    <el-card shadow="never">
      <el-form label-width="100px" label-position="top">
        <el-form-item label="审批类型" required>
          <div class="type-grid">
            <div
              v-for="t in approvalTypes"
              :key="t.value"
              class="type-item"
              :class="{ active: form.type === t.value }"
              @click="form.type = t.value as ApprovalType"
            >
              <span class="type-icon">{{ t.icon }}</span>
              <span>{{ t.label }}</span>
            </div>
          </div>
        </el-form-item>

        <el-form-item label="审批人" required>
          <el-select v-model="form.approverId" placeholder="请选择审批人" style="width: 100%">
            <el-option
              v-for="u in approverOptions"
              :key="u.id"
              :label="`${u.name} - ${u.departmentName} ${u.position}`"
              :value="u.id"
            />
          </el-select>
        </el-form-item>

        <!-- 请假表单 -->
        <template v-if="form.type === 'leave'">
          <el-form-item label="请假类型">
            <el-select v-model="form.leaveType" placeholder="请选择" style="width: 100%">
              <el-option v-for="t in leaveTypes" :key="t" :label="t" :value="t" />
            </el-select>
          </el-form-item>
          <el-form-item label="开始时间">
            <el-date-picker v-model="form.startTime" type="datetime" placeholder="选择时间" style="width: 100%" />
          </el-form-item>
          <el-form-item label="结束时间">
            <el-date-picker v-model="form.endTime" type="datetime" placeholder="选择时间" style="width: 100%" />
          </el-form-item>
          <el-form-item label="请假事由">
            <el-input v-model="form.reason" type="textarea" :rows="3" placeholder="请输入请假事由" />
          </el-form-item>
        </template>

        <!-- 报销表单 -->
        <template v-if="form.type === 'reimbursement'">
          <el-form-item label="报销金额">
            <el-input-number v-model="form.amount" :min="0" :precision="2" style="width: 100%" />
          </el-form-item>
          <el-form-item label="报销类别">
            <el-select v-model="form.category" placeholder="请选择" style="width: 100%">
              <el-option label="差旅费" value="差旅费" />
              <el-option label="办公用品" value="办公用品" />
              <el-option label="招待费" value="招待费" />
              <el-option label="其他" value="其他" />
            </el-select>
          </el-form-item>
          <el-form-item label="报销明细">
            <el-input v-model="form.detail" type="textarea" :rows="3" placeholder="请填写报销明细" />
          </el-form-item>
        </template>

        <!-- 出差表单 -->
        <template v-if="form.type === 'travel'">
          <el-form-item label="出差目的地">
            <el-input v-model="form.destination" placeholder="请输入目的地" />
          </el-form-item>
          <el-form-item label="开始时间">
            <el-date-picker v-model="form.startTime" type="datetime" placeholder="选择时间" style="width: 100%" />
          </el-form-item>
          <el-form-item label="结束时间">
            <el-date-picker v-model="form.endTime" type="datetime" placeholder="选择时间" style="width: 100%" />
          </el-form-item>
          <el-form-item label="出差事由">
            <el-input v-model="form.reason" type="textarea" :rows="3" placeholder="请填写出差事由" />
          </el-form-item>
        </template>

        <!-- 用印表单 -->
        <template v-if="form.type === 'seal'">
          <el-form-item label="用印事由">
            <el-input v-model="form.reason" type="textarea" :rows="3" placeholder="请填写用印事由" />
          </el-form-item>
        </template>

        <el-form-item v-if="form.type">
          <el-button type="primary" :loading="loading" @click="handleSubmit">提交审批</el-button>
          <el-button @click="router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<style scoped>
.page-title { font-size: 20px; font-weight: 600; margin-bottom: 20px; }

.type-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
}

.type-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 16px;
  border: 2px solid var(--border-color);
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.2s;
}

.type-item:hover { border-color: var(--primary-color); }
.type-item.active { border-color: var(--primary-color); background: var(--primary-light); }
.type-icon { font-size: 28px; }
</style>
