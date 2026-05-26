<template>
  <div class="notice-container">
    <el-card shadow="never">
      <el-form :inline="true" :model="queryParams" size="small">
        <el-form-item label="标题">
          <el-input v-model="queryParams.title" placeholder="请输入标题" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">搜索</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never" style="margin-top: 12px">
      <div class="table-operations">
        <el-button type="primary" size="small" @click="handleAdd">新增</el-button>
        <el-button type="danger" size="small" :disabled="!selectedIds.length" @click="handleBatchDelete">批量删除</el-button>
      </div>

      <el-table v-loading="loading" :data="tableData" row-key="id" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="50" />
        <el-table-column prop="title" label="标题" min-width="220" show-overflow-tooltip>
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleViewDetail(row)">{{ row.title }}</el-button>
          </template>
        </el-table-column>
        <el-table-column prop="noticeType" label="通知类型" width="90">
          <template #default="{ row }">
            <el-tag v-if="row.noticeType === '1' || row.noticeType === 1" size="small">通知</el-tag>
            <el-tag v-else type="warning" size="small">公告</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-tag v-if="row.status === 1" type="success" size="small">已发布</el-tag>
            <el-tag v-else type="info" size="small">草稿</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="publisherName" label="发布人" width="100" show-overflow-tooltip />
        <el-table-column prop="publishTime" label="发布时间" min-width="160" show-overflow-tooltip />
        <el-table-column prop="topFlag" label="置顶" width="70">
          <template #default="{ row }">
            <el-tag v-if="row.topFlag === 1" type="danger" size="small">置顶</el-tag>
            <el-tag v-else size="small">普通</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" min-width="160" show-overflow-tooltip />
        <el-table-column label="操作" width="200" fixed="right" align="center">
          <template #default="{ row }"><el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button v-if="row.status !== 1" link type="success" size="small" @click="handlePublish(row)">发布</el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <Pagination
        :total="total"
        :page="queryParams.page"
        :limit="queryParams.size"
        @pagination="handlePagination"
      />
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="700px"
      :close-on-click-modal="false"
      @closed="handleDialogClosed"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px" size="small">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入标题" maxlength="100" />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="10"
            placeholder="请输入内容"
            maxlength="5000"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="通知类型" prop="noticeType">
          <el-radio-group v-model="form.noticeType">
            <el-radio :value="1">通知</el-radio>
            <el-radio :value="2">公告</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="0">草稿</el-radio>
            <el-radio :value="1">已发布</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="置顶" prop="topFlag">
          <el-switch v-model="form.topFlag" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button size="small" @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" size="small" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailVisible" title="公告详情" width="700px" :close-on-click-modal="false">
      <el-descriptions :column="2" border size="small">
        <el-descriptions-item label="标题" :span="2">{{ detailData.title }}</el-descriptions-item>
        <el-descriptions-item label="通知类型">
          <el-tag v-if="detailData.noticeType === 1 || detailData.noticeType === '1'" size="small">通知</el-tag>
          <el-tag v-else type="warning" size="small">公告</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag v-if="detailData.status === 1" type="success" size="small">已发布</el-tag>
          <el-tag v-else type="info" size="small">草稿</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="发布人">{{ detailData.publisherName }}</el-descriptions-item>
        <el-descriptions-item label="发布时间">{{ detailData.publishTime }}</el-descriptions-item>
        <el-descriptions-item label="内容" :span="2">
          <div style="white-space: pre-wrap; line-height: 1.8; padding: 12px; background: #f5f7fa; border-radius: 4px; min-height: 100px;">{{ detailData.content }}</div>
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button size="small" @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import Pagination from '@/components/Pagination.vue'
import {
  listNotice, getNotice, addNotice, updateNotice, deleteNotice
} from '@/api/system'

const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const detailVisible = ref(false)
const dialogTitle = ref('新增通知')
const formRef = ref(null)
const tableData = ref([])
const total = ref(0)
const selectedIds = ref([])
const detailData = reactive({
  title: '',
  content: '',
  noticeType: 1,
  status: 0,
  publisherName: '',
  publishTime: ''
})

const queryParams = reactive({
  page: 1,
  size: 10,
  title: ''
})

const form = reactive({
  id: null,
  title: '',
  content: '',
  noticeType: 1,
  status: 0,
  topFlag: 0
})

const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }],
  noticeType: [{ required: true, message: '请选择通知类型', trigger: 'change' }]
}

function loadTableData() {
  loading.value = true
  const params = { page: queryParams.page, size: queryParams.size }
  if (queryParams.title) params.title = queryParams.title

  listNotice(params).then(res => {
    if (res.code === 200) {
      tableData.value = res.data.records || res.data || []
      total.value = res.data.total || 0
    }
  }).finally(() => { loading.value = false })
}

function handleQuery() {
  queryParams.page = 1
  loadTableData()
}

function resetQuery() {
  queryParams.title = ''
  handleQuery()
}

function handleSelectionChange(selection) {
  selectedIds.value = selection.map(i => i.id)
}

function handlePagination({ page, limit }) {
  queryParams.page = page
  queryParams.size = limit
  loadTableData()
}

function resetForm() {
  form.id = null
  form.title = ''
  form.content = ''
  form.noticeType = 1
  form.status = 0
  form.topFlag = 0
}

function handleAdd() {
  dialogTitle.value = '新增通知'
  resetForm()
  dialogVisible.value = true
}

function handleEdit(row) {
  dialogTitle.value = '编辑通知'
  getNotice(row.id).then(res => {
    if (res.code === 200) {
      const data = res.data
      form.id = data.id
      form.title = data.title || ''
      form.content = data.content || ''
      form.noticeType = data.noticeType || 1
      form.status = data.status === undefined ? 0 : data.status
      form.topFlag = data.topFlag === undefined ? 0 : data.topFlag
      dialogVisible.value = true
    }
  })
}

function handleDialogClosed() {
  formRef.value?.resetFields()
}

async function handleSubmit() {
  if (!formRef.value) return
  try { await formRef.value.validate() } catch { return }
  submitting.value = true
  try {
    const data = { ...form }
    if (data.id) {
      const res = await updateNotice(data)
      if (res.code === 200) {
        ElMessage.success('更新成功')
        dialogVisible.value = false
        loadTableData()
      }
    } else {
      const res = await addNotice(data)
      if (res.code === 200) {
        ElMessage.success('新增成功')
        dialogVisible.value = false
        loadTableData()
      }
    }
  } finally {
    submitting.value = false
  }
}

function handleDelete(row) {
  ElMessageBox.confirm('确认删除该通知吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    deleteNotice(row.id).then(res => {
      if (res.code === 200) {
        ElMessage.success('删除成功')
        loadTableData()
      }
    })
  }).catch(() => {})
}

function handleBatchDelete() {
  if (!selectedIds.value.length) return
  ElMessageBox.confirm(`确认删除选中的 ${selectedIds.value.length} 条通知吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    deleteNotice(selectedIds.value.join(',')).then(res => {
      if (res.code === 200) {
        ElMessage.success('删除成功')
        selectedIds.value = []
        loadTableData()
      }
    })
  }).catch(() => {})
}

function handlePublish(row) {
  ElMessageBox.confirm('确认发布该通知吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    updateNotice({ id: row.id, status: 1 }).then(res => {
      if (res.code === 200) {
        ElMessage.success('发布成功')
        loadTableData()
      }
    })
  }).catch(() => {})
}

function handleViewDetail(row) {
  detailData.title = row.title || ''
  detailData.content = row.content || ''
  detailData.noticeType = row.noticeType
  detailData.status = row.status
  detailData.publisherName = row.publisherName || ''
  detailData.publishTime = row.publishTime || ''
  detailVisible.value = true
}

onMounted(() => {
  loadTableData()
})
</script>

<style scoped>
.notice-container {
  padding: 0;
}
.table-operations {
  margin-bottom: 12px;
}
</style>
