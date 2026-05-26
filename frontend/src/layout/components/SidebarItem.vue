<template>
  <template v-if="item.children && item.children.length > 0">
    <el-sub-menu :index="navPath">
      <template #title>
        <el-icon v-if="item.meta?.icon"><component :is="item.meta.icon" /></el-icon>
        <span>{{ item.meta?.title || item.name }}</span>
      </template>
      <SidebarItem v-for="child in item.children" :key="child.meta?.fullPath || child.path" :item="child" />
    </el-sub-menu>
  </template>
  <template v-else>
    <el-menu-item :index="navPath">
      <el-icon v-if="item.meta?.icon"><component :is="item.meta.icon" /></el-icon>
      <template #title><span>{{ item.meta?.title || item.name }}</span></template>
    </el-menu-item>
  </template>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({ item: { type: Object, required: true } })

const navPath = computed(() => {
  if (props.item.meta?.fullPath) return props.item.meta.fullPath
  const p = props.item.path || ''
  return p.startsWith('/') ? p : '/' + p
})
</script>

<script>export default { name: 'SidebarItem' }</script>
