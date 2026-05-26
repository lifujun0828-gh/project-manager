<template>
  <div class="navbar">
    <div class="navbar-left">
      <el-icon class="hamburger" @click="toggleSidebar" :size="22">
        <Fold v-if="appStore.sidebarOpened" />
        <Expand v-else />
      </el-icon>
      <el-breadcrumb separator="/">
        <el-breadcrumb-item v-for="item in breadcrumbs" :key="item.path" :to="item.path">
          <el-icon v-if="item.meta.icon" style="margin-right: 4px; vertical-align: middle">
            <component :is="item.meta.icon" />
          </el-icon>
          <span>{{ item.meta.title }}</span>
        </el-breadcrumb-item>
      </el-breadcrumb>
    </div>
    <div class="navbar-right">
      <el-dropdown trigger="click" @command="handleCommand">
        <div class="user-info">
          <el-avatar :size="32" :src="userStore.avatar" />
          <span class="user-name">{{ userStore.userName }}</span>
          <el-icon><ArrowDown /></el-icon>
        </div>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="profile">
              <el-icon><User /></el-icon> 个人中心
            </el-dropdown-item>
            <el-dropdown-item command="password">
              <el-icon><Lock /></el-icon> 修改密码
            </el-dropdown-item>
            <el-dropdown-item divided command="logout">
              <el-icon><SwitchButton /></el-icon> 退出登录
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { useAppStore } from '@/stores/app'
import { useUserStore } from '@/stores/user'
import { usePermissionStore } from '@/stores/permission'

const route = useRoute()
const router = useRouter()
const appStore = useAppStore()
const userStore = useUserStore()
const permissionStore = usePermissionStore()

function toggleSidebar() {
  appStore.toggleSidebar()
}

function findRouteByFullPath(routes, fullPath) {
  for (const r of routes) {
    if (r.meta?.fullPath === fullPath) return r
    if (r.children) {
      const found = findRouteByFullPath(r.children, fullPath)
      if (found) return found
    }
  }
  return null
}

const breadcrumbs = computed(() => {
  const crumbs = [{ path: '/dashboard', meta: { title: '首页', icon: 'HomeFilled' } }]

  const path = route.path
  if (path === '/dashboard' || path === '/') return crumbs

  const segments = path.split('/').filter(Boolean)
  let current = ''
  for (const seg of segments) {
    current += '/' + seg
    const found = findRouteByFullPath(permissionStore.routes, current)
    if (found) {
      crumbs.push({ path: current, meta: { title: found.meta.title, icon: found.meta.icon } })
    }
  }

  return crumbs
})

function handleCommand(command) {
  if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      userStore.logout().then(() => {
        router.push('/login')
      })
    })
  } else if (command === 'password') {
    router.push('/profile/password')
  } else if (command === 'profile') {
    router.push('/profile')
  }
}
</script>

<style scoped>
.navbar {
  height: 50px;
  background: #fff;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 16px;
  z-index: 10;
  flex-shrink: 0;
}
.navbar-left {
  display: flex;
  align-items: center;
  gap: 16px;
}
.hamburger {
  cursor: pointer;
  padding: 4px;
  border-radius: 4px;
}
.hamburger:hover {
  background: #f0f2f5;
}
.navbar-right {
  display: flex;
  align-items: center;
}
.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 4px;
}
.user-info:hover {
  background: #f0f2f5;
}
.user-name {
  font-size: 14px;
  color: #303133;
}
</style>
