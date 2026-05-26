<template>
  <div class="layout-wrapper">
    <Sidebar :key="sidebarKey" />
    <div class="main-container" :class="{ collapsed: !appStore.sidebarOpened }">
      <Navbar />
      <TagsView />
      <div class="app-main">
        <router-view v-slot="{ Component, route }">
          <transition name="fade-transform" mode="out-in">
            <keep-alive>
              <component :is="Component" :key="route.fullPath" />
            </keep-alive>
          </transition>
        </router-view>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import { useAppStore } from '@/stores/app'
import { usePermissionStore } from '@/stores/permission'
import Sidebar from './components/Sidebar.vue'
import Navbar from './components/Navbar.vue'
import TagsView from './components/TagsView.vue'

const appStore = useAppStore()
const permissionStore = usePermissionStore()
const sidebarKey = ref(0)

watch(() => permissionStore.routes.length, (len) => {
  if (len > 0) {
    sidebarKey.value++
  }
}, { immediate: false })
</script>

<style scoped>
.layout-wrapper {
  display: flex;
  height: 100%;
  overflow: hidden;
}
.main-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  transition: margin-left 0.3s;
}
.app-main {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
  background: #f0f2f5;
}
.fade-transform-enter-active,
.fade-transform-leave-active {
  transition: all 0.3s ease;
}
.fade-transform-enter-from {
  opacity: 0;
  transform: translateX(-20px);
}
.fade-transform-leave-to {
  opacity: 0;
  transform: translateX(20px);
}
</style>
