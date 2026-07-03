<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getUserList, getDepartmentList } from '@/api/contact'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { User, Department } from '@/types'

const users = ref<User[]>([])
const departments = ref<Department[]>([])
const loading = ref(false)
const dialogVisible = ref(false)
const searchQuery = ref('')
const form = ref({
  id: undefined as number | undefined,
  name: '',
  username: '',
  email: '',
  phone: '',
  departmentId: undefined as number | undefined,
  position: '',
  role: 'employee' as string,
})

const roleMap: Record<string, string> = {
  admin: '系统管理员',
  manager: '部门主管',
  employee: '员工',
}

const filteredUsers = ref<User[]>([])

function filterUsers() {
  if (!searchQuery.value) { filteredUsers.value = users.value; return }
  const q = searchQuery.value.toLowerCase()
  filteredUsers.value = users.value.filter(u =>
    u.name.toLowerCase().includes(q) || u.departmentName.toLowerCase().includes(q)
  )
}

onMounted(async () => {
  loading.value = true
  try {
    const [userRes, deptRes] = await Promise.all([getUserList(), getDepartmentList()])
    users.value = userRes.data
    departments.value = deptRes.data
    filteredUsers.value = users.value
  } finally { loading.value = false }
})

function handleAdd() {
  form.value = { id: undefined, name: '', username: '', email: '', phone: '', departmentId: undefined, position: '', role: 'employee' }
  dialogVisible.value = true
}

function handleEdit(user: User) {
  form.value = { ...user }
  dialogVisible.value = true
}

function handleSave() {
  ElMessage.success('用户信息已保存')
  dialogVisible.value = false
}

async function handleDelete(user: User) {
  try {
    await ElMessageBox.confirm(`确定要删除用户 ${user.name} 吗？`, '确认')
    users.value = users.value.filter(u => u.id !== user.id)
    filterUsers()
    ElMessage.success('已删除')
  } catch {}
}
</script>

<template>
  <div class="page">
    <div class="page-header">
      <h2 class="page-title">用户管理</h2>
      <div class="header-actions">
        <el-input v-model="searchQuery" placeholder="搜索用户" clearable prefix-icon="Search" style="width: 200px" @input="filterUsers" />
        <el-button type="primary" @click="handleAdd">新增用户</el-button>
      </div>
    </div>

    <el-card shadow="never">
      <el-table :data="filteredUsers" v-loading="loading" stripe empty-text="暂无用户">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="departmentName" label="部门" width="100" />
        <el-table-column prop="position" label="职位" width="120" />
        <el-table-column prop="email" label="邮箱" />
        <el-table-column prop="role" label="角色" width="120">
          <template #default="{ row }">
            <el-tag :type="row.role === 'admin' ? 'danger' : row.role === 'manager' ? 'warning' : 'info'" size="small">
              {{ roleMap[row.role] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑用户' : '新增用户'" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="姓名"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="用户名"><el-input v-model="form.username" /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item>
        <el-form-item label="手机"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="部门">
          <el-select v-model="form.departmentId" placeholder="请选择" style="width: 100%">
            <el-option v-for="d in departments" :key="d.id" :label="d.name" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="职位"><el-input v-model="form.position" /></el-form-item>
        <el-form-item label="角色">
          <el-select v-model="form.role" style="width: 100%">
            <el-option label="员工" value="employee" />
            <el-option label="部门主管" value="manager" />
            <el-option label="系统管理员" value="admin" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.page-title { font-size: 20px; font-weight: 600; }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.header-actions { display: flex; gap: 12px; align-items: center; }
</style>
