<template>
  <div class="operlog-container">
    <el-card shadow="never">
      <el-form :inline="true" :model="queryParams" size="small">
        <el-form-item label="操作人员">
          <el-input v-model="queryParams.operatorName" placeholder="请输入操作人员" clearable style="width: 150px" />
        </el-form-item>
        <el-form-item label="操作类型">
          <el-select v-model="queryParams.module" placeholder="请选择" clearable style="width: 130px">
            <el-option label="新增" value="INSERT" />
            <el-option label="修改" value="UPDATE" />
            <el-option label="删除" value="DELETE" />
            <el-option label="查询" value="SELECT" />
            <el-option label="导出" value="EXPORT" />
            <el-option label="导入" value="IMPORT" />
            <el-option label="其他" value="OTHER" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择" clearable style="width: 120px">
            <el-option label="成功" :value="1" />
            <el-option label="失败" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="操作时间">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="-"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width: 240px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">搜索</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never" style="margin-top: 12px">
      <div class="table-operations">
        <el-button type="danger" size="small" :disabled="!selectedIds.length" @click="handleBatchDelete">批量删除</el-button>
        <el-button size="small" @click="handleClean">清空日志</el-button>
        <el-button size="small" @click="handleExport">导出</el-button>
      </div>

      <el-table
        v-loading="loading"
        :data="tableData"
        row-key="id"
        @selection-change="handleSelectionChange"
        @row-click="handleRowClick"
        highlight-current-row
      >
        <el-table-column type="selection" width="50" />
        <el-table-column prop="module" label="模块" min-width="100" show-overflow-tooltip />
        <el-table-column prop="operationType" label="操作类型" width="100">
          <template #default="{ row }">
            <el-tag
              v-if="row.operationType === 'INSERT'"
              type="primary"
              size="small"
            >新增</el-tag>
            <el-tag
              v-else-if="row.operationType === 'UPDATE'"
              type="success"
              size="small"
            >修改</el-tag>
            <el-tag
              v-else-if="row.operationType === 'DELETE'"
              type="danger"
              size="small"
            >删除</el-tag>
            <el-tag
              v-else-if="row.operationType === 'SELECT'"
              type="info"
              size="small"
            >查询</el-tag>
            <el-tag
              v-else-if="row.operationType === 'EXPORT'"
              type="warning"
              size="small"
            >导出</el-tag>
            <el-tag
              v-else
              size="small"
            >{{ row.operationType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="method" label="请求方法" width="80" />
        <el-table-column prop="requestUrl" label="请求地址" min-width="180" show-overflow-tooltip />
        <el-table-column prop="operatorName" label="操作人员" min-width="100" show-overflow-tooltip />
        <el-table-column prop="operationTime" label="操作时间" min-width="160" show-overflow-tooltip />
        <el-table-column prop="costTime" label="耗时(ms)" width="90">
          <template #default="{ row }">
            <span v-if="row.costTime !== undefined">{{ row.costTime }}ms</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right" align="center">
          <template #default="{ row }"><el-button link type="primary" size="small" @click.stop="handleDetail(row)">查看</el-button>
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
      v-model="detailVisible"
      title="操作详情"
      width="700px"
      :close-on-click-modal="false"
    >
      <el-descriptions :column="2" border size="small">
        <el-descriptions-item label="模块">{{ detail.module }}</el-descriptions-item>
        <el-descriptions-item label="操作类型">
          <el-tag size="small">{{ detail.operationType }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="请求方法">{{ detail.method }}</el-descriptions-item>
        <el-descriptions-item label="请求地址">{{ detail.requestUrl }}</el-descriptions-item>
        <el-descriptions-item label="操作人员">{{ detail.operatorName }}</el-descriptions-item>
        <el-descriptions-item label="操作IP">{{ detail.operIp }}</el-descriptions-item>
        <el-descriptions-item label="操作时间">{{ detail.operationTime }}</el-descriptions-item>
        <el-descriptions-item label="耗时">{{ detail.costTime }}ms</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="detail.status === 1 ? 'success' : 'danger'" size="small">
            {{ detail.status === 1 ? '成功' : '失败' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="错误信息" :span="2">{{ detail.errorMsg || '-' }}</el-descriptions-item>
        <el-descriptions-item label="请求参数" :span="2">
          <pre class="json-block">{{ formatJson(detail.requestParams) }}</pre>
        </el-descriptions-item>
        <el-descriptions-item label="响应结果" :span="2">
          <pre class="json-block">{{ formatJson(detail.responseResult) }}</pre>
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
  listOperLog, exportOperLog, deleteOperLog, cleanOperLog
} from '@/api/system'

const loading = ref(false)
const detailVisible = ref(false)
const tableData = ref([])
const total = ref(0)
const selectedIds = ref([])
const dateRange = ref([])

const detail = reactive({
  module: '',
  operationType: '',
  method: '',
  requestUrl: '',
  operatorName: '',
  operIp: '',
  operationTime: '',
  costTime: null,
  status: null,
  errorMsg: '',
  requestParams: '',
  responseResult: ''
})

const queryParams = reactive({
  page: 1,
  size: 10,
  operatorName: '',
  operationType: '',
  status: null
})

function formatJson(str) {
  if (!str) return '-'
  try {
    const obj = typeof str === 'string' ? JSON.parse(str) : str
    return JSON.stringify(obj, null, 2)
  } catch {
    return str
  }
}

function loadTableData() {
  loading.value = true
  const params = { page: queryParams.page, size: queryParams.size }
  if (queryParams.operatorName) params.operatorName = queryParams.operatorName
  if (queryParams.module) params.module = queryParams.module
  if (queryParams.status !== null && queryParams.status !== '') params.status = queryParams.status
  if (dateRange.value && dateRange.value.length === 2) {
    params.startDate = dateRange.value[0]
    params.endDate = dateRange.value[1]
  }

  listOperLog(params).then(res => {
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
  queryParams.operatorName = ''
  queryParams.module = ''
  queryParams.status = null
  dateRange.value = []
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

function handleRowClick(row) {
  handleDetail(row)
}

function handleDetail(row) {
  Object.assign(detail, {
    module: row.module || '',
    operationType: row.operationType || '',
    method: row.method || '',
    requestUrl: row.requestUrl || '',
    operatorName: row.operatorName || '',
    operIp: row.operIp || '',
    operationTime: row.operationTime || '',
    costTime: row.costTime,
    status: row.status,
    errorMsg: row.errorMsg || '',
    requestParams: row.requestParams || '',
    responseResult: row.responseResult || ''
  })
  detailVisible.value = true
}

function handleDelete(row) {
  ElMessageBox.confirm('确认删除该日志吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    deleteOperLog(row.id).then(res => {
      if (res.code === 200) {
        ElMessage.success('删除成功')
        loadTableData()
      }
    })
  }).catch(() => {})
}

function handleBatchDelete() {
  if (!selectedIds.value.length) return
  ElMessageBox.confirm(`确认删除选中的 ${selectedIds.value.length} 条日志吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    deleteOperLog(selectedIds.value.join(',')).then(res => {
      if (res.code === 200) {
        ElMessage.success('删除成功')
        selectedIds.value = []
        loadTableData()
      }
    })
  }).catch(() => {})
}

function handleClean() {
  ElMessageBox.confirm('确认清空所有操作日志吗？此操作不可恢复。', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    cleanOperLog().then(res => {
      if (res.code === 200) {
        ElMessage.success('清空成功')
        loadTableData()
      }
    })
  }).catch(() => {})
}

async function handleExport() {
  try {
    const params = {}
    if (queryParams.operatorName) params.operatorName = queryParams.operatorName
    if (queryParams.module) params.module = queryParams.module
    if (dateRange.value && dateRange.value.length === 2) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    }
    const res = await exportOperLog(params)
    const blob = new Blob([res], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `操作日志_${new Date().toISOString().slice(0, 10)}.xlsx`
    link.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch {
    ElMessage.error('导出失败')
  }
}

onMounted(() => {
  loadTableData()
})
</script>

<style scoped>
.operlog-container {
  padding: 0;
}
.table-operations {
  margin-bottom: 12px;
}
.json-block {
  margin: 0;
  padding: 8px 12px;
  background: #f5f7fa;
  border-radius: 4px;
  font-size: 12px;
  font-family: Consolas, Monaco, monospace;
  white-space: pre-wrap;
  word-break: break-all;
  max-height: 200px;
  overflow-y: auto;
}
</style>
