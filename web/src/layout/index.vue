<script setup lang="ts">
import { ref, computed, watch, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { logoutApi } from '@/api/auth'
import { getNotificationList } from '@/api/notification'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const collapsed = ref(false)
const activeMenu = ref('')
const unreadCount = ref(0)

async function fetchUnreadCount() {
  try {
    const res = await getNotificationList()
    unreadCount.value = res.data.filter((n: any) => !n.isRead).length
  } catch {}
}

onMounted(() => { fetchUnreadCount() })

watch(() => route.path, (p) => {
  activeMenu.value = p
  if (p.includes('/notification')) fetchUnreadCount()
})

watch(() => route.path, (p) => { activeMenu.value = p }, { immediate: true })

const menuItems = computed(() => {
  const items = [
    { path: '/dashboard', icon: 'Monitor', title: '工作台' },
    { path: '/approval', icon: 'Document', title: '审批管理', children: [
      { path: '/approval/apply', title: '发起审批' },
      { path: '/approval/my-apply', title: '我的申请' },
      { path: '/approval/my-approval', title: '我的审批', managerOnly: true },
    ]},
    { path: '/contact', icon: 'User', title: '通讯录' },
    { path: '/calendar', icon: 'Calendar', title: '日程管理' },
    { path: '/notification', icon: 'Bell', title: '通知公告' },
  ]
  if (userStore.isAdmin) {
    items.push({ path: '/admin', icon: 'Setting', title: '系统管理', children: [
      { path: '/admin/users', title: '用户管理' },
      { path: '/admin/departments', title: '部门管理' },
      { path: '/admin/logs', title: '操作日志' },
    ]})
  }
  return items
})

function handleLogout() {
  logoutApi().catch(() => {})
  userStore.logout()
  ElMessage.success('已退出登录')
  router.push('/login')
}

function isActive(item: any): boolean {
  if (item.children) {
    return item.children.some((c: any) => activeMenu.value.startsWith(c.path))
  }
  return activeMenu.value.startsWith(item.path)
}
</script>

<template>
  <div class="layout" :class="{ collapsed }">
    <!-- 侧边栏 -->
    <aside class="sidebar">
      <div class="sidebar-header" style="cursor: pointer" @click="router.push('/dashboard')">
        <span class="logo-icon">⚡</span>
        <span v-if="!collapsed" class="logo-text">LightOA</span>
      </div>

      <el-menu
        class="sidebar-nav"
        :default-active="activeMenu"
        :collapse="collapsed"
        :collapse-transition="false"
        background-color="transparent"
        text-color="rgba(255,255,255,0.65)"
        active-text-color="#fff"
      >
        <template v-for="item in menuItems" :key="item.path">
          <el-sub-menu v-if="item.children" :index="item.path">
            <template #title>
              <el-icon><component :is="item.icon" /></el-icon>
              <span>{{ item.title }}</span>
            </template>
            <el-menu-item
              v-for="child in item.children"
              :key="child.path"
              :index="child.path"
              @click="router.push(child.path)"
            >
              {{ child.title }}
            </el-menu-item>
          </el-sub-menu>

          <el-menu-item
            v-else
            :index="item.path"
            @click="router.push(item.path)"
          >
            <el-icon><component :is="item.icon" /></el-icon>
            <template #title>{{ item.title }}</template>
          </el-menu-item>
        </template>
      </el-menu>
    </aside>

    <!-- 右侧区域 -->
    <div class="main-area">
      <!-- 顶栏 -->
      <header class="header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="collapsed = !collapsed">
            <Fold v-if="!collapsed" />
            <Expand v-else />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/dashboard' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="route.meta.title">{{ route.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>

        <div class="header-right">
          <el-badge :value="unreadCount" :max="99" :hidden="unreadCount === 0" class="notify-badge">
            <el-icon size="20" class="header-icon" @click="router.push('/notification')"><Bell /></el-icon>
          </el-badge>

          <el-dropdown trigger="click" @command="(cmd: string) => cmd === 'logout' ? handleLogout() : router.push(cmd)">
            <div class="user-info">
              <el-avatar :size="32" style="background: #409EFF">
                {{ userStore.user?.name?.charAt(0) }}
              </el-avatar>
              <span class="username">{{ userStore.user?.name }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="/profile">个人设置</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <!-- 内容区 -->
      <main class="main-content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<style scoped>
.layout {
  display: flex;
  min-height: 100vh;
  background: var(--bg-color);
}

.sidebar {
  width: var(--sidebar-width);
  background: var(--sidebar-bg);
  transition: width 0.3s;
  display: flex;
  flex-direction: column;
  position: fixed;
  top: 0;
  left: 0;
  bottom: 0;
  z-index: 200;
  overflow-y: auto;
  overflow-x: hidden;
}

.collapsed .sidebar {
  width: var(--sidebar-collapsed-width);
}

.sidebar-header {
  height: var(--header-height);
  display: flex;
  align-items: center;
  padding: 0 16px;
  gap: 10px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.logo-icon {
  font-size: 22px;
  flex-shrink: 0;
}

.logo-text {
  font-size: 18px;
  font-weight: 700;
  color: white;
  white-space: nowrap;
}

.sidebar-nav {
  flex: 1;
  border-right: none !important;
}

.sidebar-nav:not(.el-menu--collapse) {
  width: var(--sidebar-width);
}

.sidebar-nav .el-menu-item,
.sidebar-nav .el-sub-menu__title {
  height: 44px;
  line-height: 44px;
}

.sidebar-nav .el-menu-item:hover,
.sidebar-nav .el-sub-menu__title:hover {
  background: var(--sidebar-hover) !important;
}

.sidebar-nav .el-menu-item.is-active {
  background: var(--sidebar-active) !important;
}

.sidebar-nav .el-sub-menu .el-menu-item {
  min-width: auto;
  padding-left: 52px !important;
  height: 40px;
  line-height: 40px;
  font-size: 13px;
}

.main-area {
  flex: 1;
  margin-left: var(--sidebar-width);
  transition: margin-left 0.3s;
  display: flex;
  flex-direction: column;
  min-height: 100vh;
}

.collapsed .main-area {
  margin-left: var(--sidebar-collapsed-width);
}

.header {
  height: var(--header-height);
  background: white;
  border-bottom: 1px solid var(--border-color);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.collapse-btn {
  font-size: 20px;
  cursor: pointer;
  color: var(--text-regular);
}

.collapse-btn:hover {
  color: var(--primary-color);
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.header-icon {
  cursor: pointer;
  color: var(--text-regular);
}

.header-icon:hover {
  color: var(--primary-color);
}

.notify-badge {
  line-height: 1;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 6px;
}

.user-info:hover {
  background: var(--bg-color);
}

.username {
  font-size: 14px;
  color: var(--text-primary);
}

.main-content {
  flex: 1;
  padding: 20px;
}
</style>
