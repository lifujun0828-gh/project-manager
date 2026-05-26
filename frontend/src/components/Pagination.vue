<template>
  <div class="pagination-container">
    <el-pagination
      v-model:current-page="currentPage"
      v-model:page-size="currentPageSize"
      :total="total"
      :page-sizes="pageSizes"
      :layout="layout"
      :background="background"
      @current-change="handleCurrentChange"
      @size-change="handleSizeChange"
    />
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'

const props = defineProps({
  total: { type: Number, default: 0 },
  page: { type: Number, default: 1 },
  limit: { type: Number, default: 10 },
  pageSizes: { type: Array, default: () => [10, 20, 50, 100] },
  layout: { type: String, default: 'total, sizes, prev, pager, next, jumper' },
  background: { type: Boolean, default: true }
})

const emit = defineEmits(['pagination'])

const currentPage = ref(props.page)
const currentPageSize = ref(props.limit)

watch(
  () => props.page,
  (val) => {
    currentPage.value = val
  }
)

watch(
  () => props.limit,
  (val) => {
    currentPageSize.value = val
  }
)

function handleCurrentChange(page) {
  emit('pagination', { page, limit: currentPageSize.value })
}

function handleSizeChange(limit) {
  currentPage.value = 1
  emit('pagination', { page: 1, limit })
}
</script>

<style scoped>
.pagination-container {
  display: flex;
  justify-content: flex-end;
  padding: 8px 0;
}
</style>
