<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getDepartmentList } from '@/api/contact'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { Department } from '@/types'

const departments = ref<Department[]>([])
const loading = ref(false)
const dialogVisible = ref(false)
const form = ref({ name: '', parentId: null as number | null })

onMounted(async () => {
  loading.value = true
  try {
    const res = await getDepartmentList()
    departments.value = res.data
  } finally { loading.value = false }
})

function handleAdd() {
  form.value = { name: '', parentId: null }
  dialogVisible.value = true
}

function handleEdit(dept: Department) {
  form.value = { name: dept.name, parentId: dept.parentId }
  dialogVisible.value = true
}

function handleSave() {
  ElMessage.success('部门信息已保存')
  dialogVisible.value = false
}

async function handleDelete(dept: Department) {
  try {
    await ElMessageBox.confirm(`确定要删除部门 ${dept.name} 吗？`, '确认')
    departments.value = departments.value.filter(d => d.id !== dept.id)
    ElMessage.success('已删除')
  } catch {}
}
</script>

<template>
  <div class="page">
    <div class="page-header">
      <h2 class="page-title">部门管理</h2>
      <el-button type="primary" @click="handleAdd">新增部门</el-button>
    </div>

    <el-card shadow="never">
      <el-table :data="departments" v-loading="loading" stripe row-key="id" default-expand-all empty-text="暂无部门">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="部门名称" />
        <el-table-column prop="parentId" label="上级部门">
          <template #default="{ row }">
            {{ row.parentId !== null ? departments.find(d => d.id === row.parentId)?.name || '-' : '无' }}
          </template>
        </el-table-column>
        <el-table-column prop="managerId" label="部门主管">
          <template #default="{ row }">
            {{ row.managerId ? 'ID: ' + row.managerId : '未设置' }}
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

    <el-dialog v-model="dialogVisible" title="编辑部门" width="420px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="部门名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="上级部门">
          <el-select v-model="form.parentId" placeholder="无" clearable style="width: 100%">
            <el-option v-for="d in departments" :key="d.id" :label="d.name" :value="d.id" />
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
</style>
