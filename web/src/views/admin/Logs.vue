<script setup lang="ts">
import { ref, computed } from 'vue'

interface LogEntry {
  id: number
  username: string
  action: string
  module: string
  detail: string
  ip: string
  createTime: string
}

const allLogs: LogEntry[] = [
  { id: 1, username: 'admin', action: '登录系统', module: '认证', detail: '管理员登录', ip: '192.168.1.100', createTime: '2026-07-03 08:30:00' },
  { id: 2, username: 'zhangsan', action: '审批通过', module: '审批', detail: '同意李四的请假申请', ip: '192.168.1.101', createTime: '2026-07-02 14:20:00' },
  { id: 3, username: 'admin', action: '新增用户', module: '用户管理', detail: '创建用户 sunqi', ip: '192.168.1.100', createTime: '2026-07-01 10:00:00' },
  { id: 4, username: 'lisi', action: '提交审批', module: '审批', detail: '发起请假申请', ip: '192.168.1.102', createTime: '2026-07-01 09:00:00' },
  { id: 5, username: 'admin', action: '发布公告', module: '通知', detail: '发布暑假放假通知', ip: '192.168.1.100', createTime: '2026-07-01 08:00:00' },
]

const searchQuery = ref('')

const filteredLogs = computed(() => {
  if (!searchQuery.value) return allLogs
  const q = searchQuery.value.toLowerCase()
  return allLogs.filter(l =>
    l.username.includes(q) || l.action.includes(q) || l.module.includes(q)
  )
})
</script>

<template>
  <div class="page">
    <div class="page-header">
      <h2 class="page-title">操作日志</h2>
      <el-input v-model="searchQuery" placeholder="搜索日志" clearable prefix-icon="Search" style="width: 240px" />
    </div>

    <el-card shadow="never">
      <el-table :data="filteredLogs" stripe empty-text="暂无日志">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="username" label="用户" width="100" />
        <el-table-column prop="action" label="操作" width="120" />
        <el-table-column prop="module" label="模块" width="100" />
        <el-table-column prop="detail" label="详情" show-overflow-tooltip />
        <el-table-column prop="ip" label="IP" width="140" />
        <el-table-column prop="createTime" label="时间" width="170" />
      </el-table>
    </el-card>
  </div>
</template>

<style scoped>
.page-title { font-size: 20px; font-weight: 600; }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
</style>
