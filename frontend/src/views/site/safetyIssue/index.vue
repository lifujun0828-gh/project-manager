<template>
  <div class="safety-issue-container">
    <el-row :gutter="12" style="margin-bottom: 12px">
      <el-col :span="6">
        <el-card shadow="never" class="stat-card">
          <div class="stat-value">{{ stats.pending || 0 }}</div>
          <div class="stat-label">待处理</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="never" class="stat-card">
          <div class="stat-value">{{ stats.rectifying || 0 }}</div>
          <div class="stat-label">整改中</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="never" class="stat-card">
          <div class="stat-value">{{ stats.rectified || 0 }}</div>
          <div class="stat-label">已整改</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="never" class="stat-card">
          <div class="stat-value">{{ stats.closed || 0 }}</div>
          <div class="stat-label">已关闭</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never">
      <el-form :inline="true" :model="queryParams" size="small">
        <el-form-item label="所属项目">
          <el-select v-model="queryParams.projectId" placeholder="请选择" clearable style="width: 180px" @change="loadIssueStats">
            <el-option v-for="item in projectList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="问题级别">
          <el-select v-model="queryParams.issueLevel" placeholder="请选择" clearable style="width: 120px">
            <el-option label="高" value="高" />
            <el-option label="中" value="中" />
            <el-option label="低" value="低" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择" clearable style="width: 120px">
            <el-option label="待处理" :value="0" />
            <el-option label="整改中" :value="1" />
            <el-option label="已整改" :value="2" />
            <el-option label="已关闭" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="报告日期">
          <el-date-picker
            v-model="queryParams.reportDateRange"
            type="daterange"
            range-separator="至"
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
        <el-button type="primary" size="small" @click="handleAdd">新增安全问题</el-button>
      </div>

      <el-table v-loading="loading" :data="tableData" row-key="id">
        <el-table-column prop="issueTitle" label="问题标题" min-width="160" show-overflow-tooltip />
        <el-table-column label="所属项目" min-width="140" show-overflow-tooltip >
          <template #default="{ row }">{{ getProjName(row.projectId) }}</template>
        </el-table-column>
        <el-table-column prop="issueLevel" label="问题级别" width="100">
          <template #default="{ row }">
            <el-tag :type="levelType(row.issueLevel)" size="small">{{ row.issueLevel || '未知' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="问题描述" min-width="160" show-overflow-tooltip>
          <template #default="{ row }">
            {{ row.description ? row.description.substring(0, 25) + (row.description.length > 25 ? '...' : '') : '' }}
          </template>
        </el-table-column>
        <el-table-column prop="reporterName" label="报告人" width="100" />
        <el-table-column prop="reportDate" label="报告日期" width="110" />
        <el-table-column prop="deadline" label="整改期限" width="120">
          <template #default="{ row }">
            <el-tag v-if="row.deadline" :type="isOverdue(row.deadline) ? 'danger' : ''" size="small">
              {{ row.deadline }}
            </el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="assignedToName" label="责任人" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="260" fixed="right" align="center">
          <template #default="{ row }"><el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button v-if="row.status === 0" link type="warning" size="small" @click="handleStartRectify(row)">整改</el-button>
            <el-button v-if="row.status !== 3" link type="success" size="small" @click="handleClose(row)">关闭</el-button>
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="650px" :close-on-click-modal="false" @closed="handleDialogClosed">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px" size="small">
        <el-form-item label="所属项目" prop="projectId">
          <el-select v-model="form.projectId" placeholder="请选择项目" style="width: 100%">
            <el-option v-for="item in projectList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="问题标题" prop="issueTitle">
          <el-input v-model="form.issueTitle" placeholder="请输入问题标题" maxlength="200" />
        </el-form-item>
        <el-form-item label="问题级别" prop="issueLevel">
          <el-radio-group v-model="form.issueLevel">
            <el-radio label="高">高</el-radio>
            <el-radio label="中">中</el-radio>
            <el-radio label="低">低</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="问题描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请输入问题描述" />
        </el-form-item>
        <el-form-item label="现场照片">
          <el-input v-model="form.imageUrls" placeholder="图片URL，多个用英文逗号分隔" />
        </el-form-item>
        <el-form-item label="整改期限" prop="deadline">
          <el-date-picker v-model="form.deadline" type="date" placeholder="请选择整改期限" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="责任人">
          <el-input v-model="form.assignedToName" placeholder="请输入责任人姓名" />
        </el-form-item>
        <el-form-item label="报告日期" prop="reportDate">
          <el-date-picker v-model="form.reportDate" type="date" placeholder="请选择报告日期" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button size="small" @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" size="small" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import Pagination from '@/components/Pagination.vue'
import { getIssueList, addIssue, updateIssue, deleteIssue, closeIssue, getIssueStats } from '@/api/site'
import { getProjectList } from '@/api/project'

const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增安全问题')
const formRef = ref(null)
const tableData = ref([])
const total = ref(0)
const projectList = ref([])
const stats = reactive({ pending: 0, rectifying: 0, rectified: 0, closed: 0 })

const queryParams = reactive({
  page: 1,
  size: 10,
  projectId: null,
  issueLevel: '',
  status: null,
  reportDateRange: null
})

const form = reactive({
  id: null,
  projectId: null,
  issueTitle: '',
  issueLevel: '中',
  description: '',
  imageUrls: '',
  deadline: '',
  assignedToName: '',
  reportDate: ''
})

const rules = {
  projectId: [{ required: true, message: '请选择所属项目', trigger: 'change' }],
  issueTitle: [{ required: true, message: '请输入问题标题', trigger: 'blur' }],
  issueLevel: [{ required: true, message: '请选择问题级别', trigger: 'change' }],
  description: [{ required: true, message: '请输入问题描述', trigger: 'blur' }],
  deadline: [{ required: true, message: '请选择整改期限', trigger: 'change' }]
}

function levelType(level) {
  const map = { '高': 'danger', '中': 'warning', '低': 'info' }
  return map[level] || 'info'
}

function statusType(status) {
  const map = { 0: 'warning', 1: 'primary', 2: 'success', 3: 'info' }
  return map[status] || 'info'
}

function statusLabel(status) {
  const map = { 0: '待处理', 1: '整改中', 2: '已整改', 3: '已关闭' }
  return map[status] || '未知'
}

function isOverdue(deadline) {
  if (!deadline) return false
  return new Date(deadline) < new Date(new Date().toISOString().slice(0, 10))
}

function getProjName(id) { const p = projectList.value.find(i => i.id === id); return p ? p.name : '' }

function loadProjectList() {
  getProjectList({ size: 999 }).then(res => {
    if (res.code === 200) {
      projectList.value = res.data.records || res.data.records || res.data || []
    }
  })
}

function loadIssueStats() {
  if (!queryParams.projectId) {
    stats.pending = 0
    stats.rectifying = 0
    stats.rectified = 0
    stats.closed = 0
    return
  }
  getIssueStats(queryParams.projectId).then(res => {
    if (res.code === 200) {
      stats.pending = res.data.pending || 0
      stats.rectifying = res.data.rectifying || 0
      stats.rectified = res.data.rectified || 0
      stats.closed = res.data.closed || 0
    }
  }).catch(() => {})
}

function loadTableData() {
  loading.value = true
  const params = { page: queryParams.page, size: queryParams.size }
  if (queryParams.projectId) params.projectId = queryParams.projectId
  if (queryParams.issueLevel) params.issueLevel = queryParams.issueLevel
  if (queryParams.status !== null && queryParams.status !== '') params.status = queryParams.status
  if (queryParams.reportDateRange && queryParams.reportDateRange.length === 2) {
    params.startDate = queryParams.reportDateRange[0]
    params.endDate = queryParams.reportDateRange[1]
  }
  getIssueList(params).then(res => {
    if (res.code === 200) {
      tableData.value = res.data.records
      total.value = res.data.total
    }
  }).finally(() => { loading.value = false })
}

function handleQuery() {
  queryParams.page = 1
  loadTableData()
}

function resetQuery() {
  queryParams.projectId = null
  queryParams.issueLevel = ''
  queryParams.status = null
  queryParams.reportDateRange = null
  stats.pending = 0
  stats.rectifying = 0
  stats.rectified = 0
  stats.closed = 0
  handleQuery()
}

function handlePagination({ page, limit }) {
  queryParams.page = page
  queryParams.size = limit
  loadTableData()
}

function resetForm() {
  form.id = null
  form.projectId = null
  form.issueTitle = ''
  form.issueLevel = '中'
  form.description = ''
  form.imageUrls = ''
  form.deadline = ''
  form.assignedToName = ''
  form.reportDate = ''
}

function handleAdd() {
  dialogTitle.value = '新增安全问题'
  resetForm()
  dialogVisible.value = true
}

function handleEdit(row) {
  dialogTitle.value = '编辑安全问题'
  form.id = row.id
  form.projectId = row.projectId
  form.issueTitle = row.issueTitle || ''
  form.issueLevel = row.issueLevel || '中'
  form.description = row.description || ''
  form.imageUrls = row.imageUrls || ''
  form.deadline = row.deadline || ''
  form.assignedToName = row.assignedToName || ''
  form.reportDate = row.reportDate || ''
  dialogVisible.value = true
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
    if (data.imageUrls) {
      data.imageUrls = data.imageUrls.split(',').map(s => s.trim()).filter(Boolean).join(',')
    }
    const apiCall = data.id ? updateIssue : addIssue
    const res = await apiCall(data)
    if (res.code === 200) {
      ElMessage.success(data.id ? '更新成功' : '新增成功')
      dialogVisible.value = false
      loadTableData()
      loadIssueStats()
    }
  } finally {
    submitting.value = false
  }
}

function handleDelete(row) {
  ElMessageBox.confirm('确认删除该安全问题吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    deleteIssue(row.id).then(res => {
      if (res.code === 200) {
        ElMessage.success('删除成功')
        loadTableData()
        loadIssueStats()
      }
    })
  }).catch(() => {})
}

function handleStartRectify(row) {
  ElMessageBox.confirm('确认开始整改该问题吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    updateIssue({ id: row.id, status: 1 }).then(res => {
      if (res.code === 200) {
        ElMessage.success('已开始整改')
        loadTableData()
        loadIssueStats()
      }
    })
  }).catch(() => {})
}

function handleClose(row) {
  ElMessageBox.confirm('确认关闭该问题吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    closeIssue(row.id).then(res => {
      if (res.code === 200) {
        ElMessage.success('已关闭')
        loadTableData()
        loadIssueStats()
      }
    })
  }).catch(() => {})
}

onMounted(() => {
  loadProjectList()
  loadTableData()
})
</script>

<style scoped>
.safety-issue-container {
  padding: 0;
}
.table-operations {
  margin-bottom: 12px;
}
.stat-card {
  text-align: center;
}
.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #303133;
}
.stat-label {
  font-size: 13px;
  color: #909399;
  margin-top: 4px;
}
</style>
