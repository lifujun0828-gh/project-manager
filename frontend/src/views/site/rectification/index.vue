<template>
  <div class="rectification-container">
    <el-card shadow="never">
      <el-form :inline="true" :model="queryParams" size="small">
        <el-form-item label="安全问题">
          <el-select v-model="queryParams.issueId" placeholder="请选择" clearable filterable style="width: 220px">
            <el-option v-for="item in issueList" :key="item.id" :label="item.issueTitle" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择" clearable style="width: 140px">
            <el-option label="待整改" :value="0" />
            <el-option label="整改中" :value="1" />
            <el-option label="待复查" :value="2" />
            <el-option label="已完成" :value="3" />
            <el-option label="超时" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">搜索</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never" style="margin-top: 12px">
      <div class="table-operations">
        <el-button type="primary" size="small" @click="handleAdd">新增整改记录</el-button>
      </div>

      <el-table v-loading="loading" :data="tableData" row-key="id">
        <el-table-column prop="issueTitle" label="安全问题" min-width="160" show-overflow-tooltip />
        <el-table-column prop="rectificationContent" label="整改内容" min-width="180" show-overflow-tooltip>
          <template #default="{ row }">
            {{ row.rectificationContent ? row.rectificationContent.substring(0, 30) + (row.rectificationContent.length > 30 ? '...' : '') : '' }}
          </template>
        </el-table-column>
        <el-table-column prop="rectifierName" label="整改人" width="100" />
        <el-table-column prop="rectificationDate" label="整改日期" width="120" />
        <el-table-column prop="completedDate" label="完成日期" width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reviewerName" label="复查人" width="100" />
        <el-table-column prop="reviewOpinion" label="复查意见" min-width="140" show-overflow-tooltip>
          <template #default="{ row }">
            {{ row.reviewOpinion ? row.reviewOpinion.substring(0, 20) + (row.reviewOpinion.length > 20 ? '...' : '') : '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="260" fixed="right" align="center">
          <template #default="{ row }"><el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button v-if="row.status === 1" link type="warning" size="small" @click="handleSubmitReview(row)">提交复查</el-button>
            <el-button v-if="row.status === 2" link type="success" size="small" @click="handleOpenReview(row)">复查</el-button>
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
        <el-form-item label="安全问题" prop="issueId">
          <el-select v-model="form.issueId" placeholder="请选择安全问题" filterable style="width: 100%">
            <el-option v-for="item in issueList" :key="item.id" :label="item.issueTitle" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="整改内容" prop="rectificationContent">
          <el-input v-model="form.rectificationContent" type="textarea" :rows="4" placeholder="请输入整改内容" />
        </el-form-item>
        <el-form-item label="整改日期">
          <el-date-picker v-model="form.rectificationDate" type="date" placeholder="请选择" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="整改人">
          <el-input v-model="form.rectifierName" placeholder="整改人姓名" />
        </el-form-item>
        <el-form-item label="整改前照片">
          <el-input v-model="form.beforeImages" placeholder="图片URL，多个用英文逗号分隔" />
        </el-form-item>
        <el-form-item label="整改后照片">
          <el-input v-model="form.afterImages" placeholder="图片URL，多个用英文逗号分隔" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button size="small" @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" size="small" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="reviewVisible" title="复查" width="550px" :close-on-click-modal="false">
      <el-form ref="reviewFormRef" :model="reviewForm" :rules="reviewRules" label-width="90px" size="small">
        <el-form-item label="复查意见" prop="reviewOpinion">
          <el-input v-model="reviewForm.reviewOpinion" type="textarea" :rows="4" placeholder="请输入复查意见" />
        </el-form-item>
        <el-form-item label="复查结果" prop="reviewResult">
          <el-radio-group v-model="reviewForm.reviewResult">
            <el-radio label="pass">通过</el-radio>
            <el-radio label="fail">不通过</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="复查日期">
          <el-date-picker v-model="reviewForm.reviewDate" type="date" placeholder="请选择" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button size="small" @click="reviewVisible = false">取消</el-button>
        <el-button type="primary" size="small" :loading="reviewSubmitting" @click="handleReviewConfirm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import Pagination from '@/components/Pagination.vue'
import { getRectificationList, addRectification, updateRectification, reviewRectification, deleteRectification } from '@/api/site'
import { getIssueList } from '@/api/site'

const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增整改记录')
const formRef = ref(null)
const tableData = ref([])
const total = ref(0)
const issueList = ref([])
const reviewVisible = ref(false)
const reviewFormRef = ref(null)
const reviewSubmitting = ref(false)
const currentReviewId = ref(null)

const queryParams = reactive({
  page: 1,
  size: 10,
  issueId: null,
  status: null
})

const form = reactive({
  id: null,
  issueId: null,
  rectificationContent: '',
  rectificationDate: '',
  rectifierName: '',
  beforeImages: '',
  afterImages: ''
})

const reviewForm = reactive({
  reviewOpinion: '',
  reviewResult: 'pass',
  reviewDate: ''
})

const rules = {
  issueId: [{ required: true, message: '请选择安全问题', trigger: 'change' }],
  rectificationContent: [{ required: true, message: '请输入整改内容', trigger: 'blur' }]
}

const reviewRules = {
  reviewOpinion: [{ required: true, message: '请输入复查意见', trigger: 'blur' }],
  reviewResult: [{ required: true, message: '请选择复查结果', trigger: 'change' }]
}

function statusType(status) {
  const map = { 0: 'warning', 1: 'primary', 2: 'info', 3: 'success', 4: 'danger' }
  return map[status] || 'info'
}

function statusLabel(status) {
  const map = { 0: '待整改', 1: '整改中', 2: '待复查', 3: '已完成', 4: '超时' }
  return map[status] || '未知'
}

function loadIssueList() {
  getIssueList({ size: 999 }).then(res => {
    if (res.code === 200) {
      issueList.value = res.data.records || res.data.records || res.data || []
    }
  })
}

function loadTableData() {
  loading.value = true
  const params = { page: queryParams.page, size: queryParams.size }
  if (queryParams.issueId) params.issueId = queryParams.issueId
  if (queryParams.status !== null && queryParams.status !== '') params.status = queryParams.status
  getRectificationList(params).then(res => {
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
  queryParams.issueId = null
  queryParams.status = null
  handleQuery()
}

function handlePagination({ page, limit }) {
  queryParams.page = page
  queryParams.size = limit
  loadTableData()
}

function resetForm() {
  form.id = null
  form.issueId = null
  form.rectificationContent = ''
  form.rectificationDate = ''
  form.rectifierName = ''
  form.beforeImages = ''
  form.afterImages = ''
}

function handleAdd() {
  dialogTitle.value = '新增整改记录'
  resetForm()
  dialogVisible.value = true
}

function handleEdit(row) {
  dialogTitle.value = '编辑整改记录'
  form.id = row.id
  form.issueId = row.issueId
  form.rectificationContent = row.rectificationContent || ''
  form.rectificationDate = row.rectificationDate || ''
  form.rectifierName = row.rectifierName || ''
  form.beforeImages = row.beforeImages || ''
  form.afterImages = row.afterImages || ''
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
    if (data.beforeImages) {
      data.beforeImages = data.beforeImages.split(',').map(s => s.trim()).filter(Boolean).join(',')
    }
    if (data.afterImages) {
      data.afterImages = data.afterImages.split(',').map(s => s.trim()).filter(Boolean).join(',')
    }
    const apiCall = data.id ? updateRectification : addRectification
    const res = await apiCall(data)
    if (res.code === 200) {
      ElMessage.success(data.id ? '更新成功' : '新增成功')
      dialogVisible.value = false
      loadTableData()
    }
  } finally {
    submitting.value = false
  }
}

function handleDelete(row) {
  ElMessageBox.confirm('确认删除该整改记录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    deleteRectification(row.id).then(res => {
      if (res.code === 200) {
        ElMessage.success('删除成功')
        loadTableData()
      }
    })
  }).catch(() => {})
}

function handleSubmitReview(row) {
  ElMessageBox.confirm('确认提交复查吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    updateRectification({ id: row.id, status: 2 }).then(res => {
      if (res.code === 200) {
        ElMessage.success('已提交复查')
        loadTableData()
      }
    })
  }).catch(() => {})
}

function handleOpenReview(row) {
  currentReviewId.value = row.id
  reviewForm.reviewOpinion = ''
  reviewForm.reviewResult = 'pass'
  reviewForm.reviewDate = ''
  reviewVisible.value = true
}

async function handleReviewConfirm() {
  if (!reviewFormRef.value) return
  try { await reviewFormRef.value.validate() } catch { return }
  reviewSubmitting.value = true
  try {
    const result = reviewForm.reviewResult === 'pass' ? 3 : 4
    const res = await reviewRectification(currentReviewId.value, {
      reviewOpinion: reviewForm.reviewOpinion,
      result: result,
      reviewDate: reviewForm.reviewDate
    })
    if (res.code === 200) {
      ElMessage.success('复查完成')
      reviewVisible.value = false
      loadTableData()
    }
  } finally {
    reviewSubmitting.value = false
  }
}

onMounted(() => {
  loadIssueList()
  loadTableData()
})
</script>

<style scoped>
.rectification-container {
  padding: 0;
}
.table-operations {
  margin-bottom: 12px;
}
</style>
