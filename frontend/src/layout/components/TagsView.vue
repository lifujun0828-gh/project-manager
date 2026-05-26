<template>
  <div class="tags-view">
    <el-scrollbar>
      <div class="tags-wrapper">
        <el-tag
          v-for="tag in visitedViews"
          :key="tag.path"
          :closable="!isAffix(tag)"
          :effect="isActive(tag) ? 'dark' : 'plain'"
          :type="isActive(tag) ? '' : 'info'"
          class="tag-item"
          @click="navigateTo(tag)"
          @close="closeTag(tag)"
        >
          {{ tag.title }}
        </el-tag>
      </div>
    </el-scrollbar>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()
const visitedViews = ref([])
const affixTags = ref([{ path: '/dashboard', title: '首页' }])

function initTags() {
  affixTags.value.forEach((tag) => {
    if (!visitedViews.value.find((v) => v.path === tag.path)) {
      visitedViews.value.push(tag)
    }
  })
}

function addView() {
  const title = route.meta?.title || route.name
  const path = route.path
  if (!title || path === '/') return
  if (!visitedViews.value.find((v) => v.path === path)) {
    visitedViews.value.push({ path, title, fullPath: route.fullPath, name: route.name })
  }
}

function isActive(tag) {
  return tag.path === route.path
}

function isAffix(tag) {
  return affixTags.value.some((a) => a.path === tag.path)
}

function navigateTo(tag) {
  router.push(tag.fullPath || tag.path)
}

function closeTag(tag) {
  const index = visitedViews.value.findIndex((v) => v.path === tag.path)
  if (index === -1) return
  visitedViews.value.splice(index, 1)
  if (isActive(tag)) {
    const nextView = visitedViews.value[index] || visitedViews.value[index - 1]
    if (nextView) {
      router.push(nextView.fullPath || nextView.path)
    }
  }
}

initTags()

watch(
  () => route.fullPath,
  () => {
    addView()
  },
  { immediate: true }
)
</script>

<style scoped>
.tags-view {
  height: 34px;
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
  flex-shrink: 0;
}
.tags-wrapper {
  display: flex;
  align-items: center;
  padding: 4px 8px;
  gap: 4px;
  white-space: nowrap;
}
.tag-item {
  cursor: pointer;
  flex-shrink: 0;
}
</style>
