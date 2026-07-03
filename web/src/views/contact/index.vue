<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { getUserList, getDepartmentList } from '@/api/contact'
import type { User, Department } from '@/types'

const users = ref<User[]>([])
const departments = ref<Department[]>([])
const searchQuery = ref('')
const selectedDeptId = ref<number | null>(null)
const loading = ref(false)
const detailVisible = ref(false)
const selectedUser = ref<User | null>(null)

onMounted(async () => {
  loading.value = true
  try {
    const [userRes, deptRes] = await Promise.all([getUserList(), getDepartmentList()])
    users.value = userRes.data
    departments.value = deptRes.data
  } finally { loading.value = false }
})

const deptTree = computed(() => {
  const map = new Map<number, Department & { children: Department[] }>()
  departments.value.forEach(d => map.set(d.id, { ...d, children: [] }))
  const roots: (Department & { children: Department[] })[] = []
  departments.value.forEach(d => {
    const node = map.get(d.id)!
    if (d.parentId === null || d.parentId === 0) {
      roots.push(node)
    } else {
      map.get(d.parentId)?.children.push(node)
    }
  })
  return roots
})

const filteredUsers = computed(() => {
  let result = users.value
  if (selectedDeptId.value !== null) {
    result = result.filter(u => u.departmentId === selectedDeptId.value)
  }
  if (searchQuery.value) {
    const q = searchQuery.value.toLowerCase()
    result = result.filter(u =>
      u.name.toLowerCase().includes(q) ||
      u.departmentName.toLowerCase().includes(q) ||
      u.position.toLowerCase().includes(q)
    )
  }
  return result
})

const groupedUsers = computed(() => {
  const groups: Record<string, User[]> = {}
  filteredUsers.value.forEach(u => {
    if (!groups[u.departmentName]) groups[u.departmentName] = []
    groups[u.departmentName].push(u)
  })
  return groups
})

function showDetail(user: User) {
  selectedUser.value = user
  detailVisible.value = true
}

function copyEmail(email: string) {
  navigator.clipboard.writeText(email)
}

const roleMap: Record<string, string> = {
  admin: '系统管理员',
  manager: '部门主管',
  employee: '员工',
}
</script>

<template>
  <div class="page">
    <h2 class="page-title">通讯录</h2>

    <div class="contact-layout">
      <!-- 左侧部门树 -->
      <el-card shadow="never" class="dept-panel">
        <div class="dept-header">
          <el-input v-model="searchQuery" placeholder="搜索姓名/部门" clearable prefix-icon="Search" size="small" />
        </div>
        <el-tree
          :data="deptTree"
          :props="{ label: 'name', children: 'children' }"
          default-expand-all
          highlight-current
          node-key="id"
          @node-click="(data: Department) => selectedDeptId = data.id"
        >
          <template #default="{ data }">
            <span class="dept-node">
              <span>{{ data.name }}</span>
              <el-badge :value="users.filter(u => u.departmentId === data.id).length" :max="99" type="info" />
            </span>
          </template>
        </el-tree>
        <el-button text type="primary" size="small" style="margin-top: 8px" @click="selectedDeptId = null">显示全部</el-button>
      </el-card>

      <!-- 右侧人员列表 -->
      <div class="user-panel">
        <el-card shadow="never">
          <el-table :data="filteredUsers" v-loading="loading" stripe empty-text="暂无人员" @row-click="showDetail">
            <el-table-column label="姓名" width="140">
              <template #default="{ row }">
                <div class="user-name-cell">
                  <el-avatar :size="32" style="background: #409EFF; flex-shrink: 0">{{ row.name.charAt(0) }}</el-avatar>
                  <div>
                    <div class="user-name">{{ row.name }}</div>
                    <div class="user-position">{{ row.position }}</div>
                  </div>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="departmentName" label="部门" width="120" />
            <el-table-column prop="email" label="邮箱">
              <template #default="{ row }">
                <span>{{ row.email }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="phone" label="电话" width="140" />
            <el-table-column prop="role" label="角色" width="120">
              <template #default="{ row }">
                <el-tag size="small" :type="row.role === 'admin' ? 'danger' : row.role === 'manager' ? 'warning' : 'info'">
                  {{ roleMap[row.role] }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </div>
    </div>

    <!-- 人员详情弹窗 -->
    <el-dialog v-model="detailVisible" title="员工详情" width="420px">
      <div v-if="selectedUser" class="user-detail">
        <div class="detail-header">
          <el-avatar :size="56" style="background: #409EFF">{{ selectedUser.name.charAt(0) }}</el-avatar>
          <div>
            <h3>{{ selectedUser.name }}</h3>
            <p>{{ selectedUser.position }} · {{ selectedUser.departmentName }}</p>
          </div>
        </div>
        <el-descriptions :column="1" border size="small">
          <el-descriptions-item label="邮箱">{{ selectedUser.email }}</el-descriptions-item>
          <el-descriptions-item label="电话">{{ selectedUser.phone }}</el-descriptions-item>
          <el-descriptions-item label="角色">{{ roleMap[selectedUser.role] }}</el-descriptions-item>
        </el-descriptions>
        <div class="detail-actions">
          <el-button type="primary" size="small" @click="copyEmail(selectedUser.email)">复制邮箱</el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<style scoped>
.page-title { font-size: 20px; font-weight: 600; margin-bottom: 20px; }

.contact-layout {
  display: grid;
  grid-template-columns: 260px 1fr;
  gap: 16px;
}

.dept-panel { height: fit-content; }
.dept-header { margin-bottom: 12px; }
.dept-node { display: flex; align-items: center; justify-content: space-between; width: 100%; }

.user-name-cell { display: flex; align-items: center; gap: 10px; }
.user-name { font-weight: 500; color: var(--text-primary); }
.user-position { font-size: 12px; color: var(--text-secondary); }

.user-detail { padding: 0 8px; }
.detail-header { display: flex; align-items: center; gap: 16px; margin-bottom: 20px; }
.detail-header h3 { font-size: 18px; margin-bottom: 4px; }
.detail-header p { color: var(--text-secondary); font-size: 14px; }
.detail-actions { margin-top: 16px; text-align: right; }
</style>
