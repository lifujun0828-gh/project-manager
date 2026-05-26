<template>
  <div class="sidebar-wrapper" :class="{ collapsed: !appStore.sidebarOpened }">
    <div class="sidebar-logo">
      <router-link to="/dashboard">
        <div class="logo-icon-small">HT</div>
        <div v-show="appStore.sidebarOpened" class="logo-text">
          <div class="logo-title">海泰新能</div>
          <div class="logo-subtitle">工程项目管理</div>
        </div>
      </router-link>
    </div>
    <el-scrollbar>
      <el-menu
        :default-active="activeMenu"
        :collapse="!appStore.sidebarOpened"
        :collapse-transition="false"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#1890ff"
        mode="vertical"
        router
      >
        <SidebarItem
          v-for="route in menuRoutes"
          :key="route.meta?.fullPath || route.path"
          :item="route"
        />
      </el-menu>
    </el-scrollbar>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useAppStore } from '@/stores/app'
import { usePermissionStore } from '@/stores/permission'
import SidebarItem from './SidebarItem.vue'

const route = useRoute()
const appStore = useAppStore()
const permissionStore = usePermissionStore()

const menuRoutes = computed(() => {
  return permissionStore.routes.filter((r) => !r.hidden)
})

const activeMenu = computed(() => route.path)
</script>

<style scoped>
.sidebar-wrapper {
  width: 220px;
  height: 100%;
  background: #304156;
  transition: width 0.3s;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}
.sidebar-wrapper.collapsed {
  width: 64px;
}
.sidebar-logo {
  height: 60px;
  display: flex;
  align-items: center;
  overflow: hidden;
  padding: 0 16px;
}
.sidebar-logo a {
  display: flex;
  align-items: center;
  gap: 10px;
  text-decoration: none;
  width: 100%;
  overflow: hidden;
}
.logo-icon-small {
  width: 36px;
  height: 36px;
  line-height: 36px;
  text-align: center;
  font-size: 15px;
  font-weight: 800;
  color: #fff;
  background: rgba(24,144,255,0.3);
  border: 2px solid rgba(24,144,255,0.5);
  border-radius: 8px;
  flex-shrink: 0;
  letter-spacing: 1px;
}
.logo-text {
  overflow: hidden;
}
.logo-title {
  font-size: 15px;
  color: #fff;
  font-weight: 600;
  line-height: 1.2;
  white-space: nowrap;
}
.logo-subtitle {
  font-size: 11px;
  color: rgba(255,255,255,0.5);
  line-height: 1.2;
  white-space: nowrap;
}
.el-scrollbar {
  flex: 1;
}
.el-menu {
  border-right: none;
}
</style>
