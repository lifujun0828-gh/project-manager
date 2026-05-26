<template>
  <div class="income-container">
    <el-card shadow="never">
      <el-form :inline="true" :model="queryParams" size="small">
        <el-form-item label="项目">
          <el-select v-model="queryParams.projectId" placeholder="请选择项目" clearable style="width: 200px">
            <el-option v-for="p in projectList" :key="p.id" :label="p.name" :value="p.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="收入类型">
          <el-select v-model="queryParams.incomeType" placeholder="请选择" clearable style="width: 140px">
            <el-option label="工程款" value="工程款" />
            <el-option label="预付款" value="预付款" />
            <el-option label="质保金" value="质保金" />
            <el-option label="其他收入" value="其他收入" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            format="YYYY-MM-DD"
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
        <el-button type="primary" size="small" @click="handleAdd">新增收入</el-button>
      </div>

      <el-table v-loading="loading" :data="tableData" row-key="id">
        <el-table-column prop="incomeNo" label="收入编号" width="140" show-overflow-tooltip />
        <el-table-column label="项目名称" min-width="140" show-overflow-tooltip >
          <template #default="{ row }">{{ getProjName(row.projectId) }}</template>
        </el-table-column>
        <el-table-column prop="incomeType" label="收入类型" width="100">
          <template #default="{ row }">
            <el-tag size="small">{{ getDictLabel('income_type', row.incomeType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="amount" label="金额" width="140" align="right">
          <template #default="{ row }">{{ formatAmount(row.amount) }}</template>
        </el-table-column>
        <el-table-column prop="incomeDate" label="收入日期" width="110" align="center" />
        <el-table-column prop="payer" label="付款方" width="140" show-overflow-tooltip />
        <el-table-column prop="description" label="描述" min-width="140" show-overflow-tooltip>
          <template #default="{ row }">
            {{ truncateText(row.description, 20) }}
          </template>
        </el-table-column>
        <el-table-column prop="operatorName" label="操作人" width="100" />
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '已审核' : '待审核' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right" align="center">
          <template #default="{ row }"><el-button link type="primary" size="small" :disabled="row.status === 1" @click="handleSubmitToWorkflow(row)">提交</el-button><el-button link type="primary" size="small" :disabled="row.status === 1" @click="handleEdit(row)">编辑</el-button><el-button link type="success" size="small" :disabled="row.status === 1" @click="handleAudit(row)">审核</el-button>
            <el-button link type="danger" size="small" :disabled="row.status === 1" @click="handleDelete(row)">删除</el-button>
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
      width="550px"
      :close-on-click-modal="false"
      @closed="handleDialogClosed"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px" size="small">
        <el-form-item label="项目" prop="projectId">
          <el-select v-model="form.projectId" placeholder="请选择项目" style="width: 100%" filterable>
            <el-option v-for="p in projectList" :key="p.id" :label="p.name" :value="p.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="收入类型" prop="incomeType">
          <el-select v-model="form.incomeType" placeholder="请选择收入类型" style="width: 100%">
            <el-option label="工程款" value="工程款" />
            <el-option label="预付款" value="预付款" />
            <el-option label="质保金" value="质保金" />
            <el-option label="其他收入" value="其他收入" />
          </el-select>
        </el-form-item>
        <el-form-item label="金额" prop="amount">
          <el-input-number v-model="form.amount" :min="0" :precision="2" placeholder="请输入金额" style="width: 100%" />
        </el-form-item>
        <el-form-item label="收入日期" prop="incomeDate">
          <el-date-picker v-model="form.incomeDate" type="date" placeholder="请选择日期" format="YYYY-MM-DD" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="付款方" prop="payer">
          <el-input v-model="form.payer" placeholder="请输入付款方" maxlength="50" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入描述" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="已审核" inactive-text="待审核" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="请输入备注" />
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
import request from '@/utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'
import Pagination from '@/components/Pagination.vue'
import { listIncome, addIncome, updateIncome, deleteIncome } from '@/api/finance'
import { listProject } from '@/api/project'
import { getDictLabel } from '@/utils/dict'

const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增收入')
const formRef = ref(null)
const tableData = ref([])
const total = ref(0)
const projectList = ref([])
const dateRange = ref([])

const queryParams = reactive({
  page: 1,
  size: 10,
  projectId: null,
  incomeType: '',
  startDate: '',
  endDate: ''
})

const form = reactive({
  id: null,
  projectId: null,
  incomeType: '',
  amount: null,
  incomeDate: '',
  payer: '',
  description: '',
  status: 0,
  remark: ''
})

const rules = {
  projectId: [{ required: true, message: '请选择项目', trigger: 'change' }],
  incomeType: [{ required: true, message: '请选择收入类型', trigger: 'change' }],
  amount: [{ required: true, message: '请输入金额', trigger: 'blur' }],
  incomeDate: [{ required: true, message: '请选择收入日期', trigger: 'change' }],
  payer: [{ required: true, message: '请输入付款方', trigger: 'blur' }]
}

function incomeTypeTag(type) {
  const map = { '工程款': 'primary', '预付款': 'success', '质保金': 'warning', '其他收入': 'info' }
  return map[type] || ''
}

function formatAmount(val) {
  if (val === null || val === undefined || val === '') return '¥0.00'
  return '¥' + Number(val).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

function truncateText(text, maxLen) {
  if (!text) return '-'
  return text.length > maxLen ? text.substring(0, maxLen) + '...' : text
}

function getProjName(id) { const p = projectList.value.find(i => i.id === id); return p ? p.name : '' }

function loadProjectList() {
  listProject({ page: 1, size: 999 }).then(res => {
    if (res.code === 200) {
      projectList.value = res.data.records || res.data || []
    }
  })
}

function loadTableData() {
  loading.value = true
  const params = { page: queryParams.page, size: queryParams.size }
  if (queryParams.projectId) params.projectId = queryParams.projectId
  if (queryParams.incomeType) params.incomeType = queryParams.incomeType
  if (queryParams.startDate) params.startDate = queryParams.startDate
  if (queryParams.endDate) params.endDate = queryParams.endDate

  listIncome(params).then(res => {
    if (res.code === 200) {
      tableData.value = res.data.records || res.data || []
      total.value = res.data.total || 0
    }
  }).finally(() => { loading.value = false })
}

function handleQuery() {
  queryParams.page = 1
  if (dateRange.value && dateRange.value.length === 2) {
    queryParams.startDate = dateRange.value[0]
    queryParams.endDate = dateRange.value[1]
  } else {
    queryParams.startDate = ''
    queryParams.endDate = ''
  }
  loadTableData()
}

function resetQuery() {
  queryParams.projectId = null
  queryParams.incomeType = ''
  dateRange.value = []
  queryParams.startDate = ''
  queryParams.endDate = ''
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
  form.incomeType = ''
  form.amount = null
  form.incomeDate = ''
  form.payer = ''
  form.description = ''
  form.status = 0
  form.remark = ''
}

function handleAdd() {
  dialogTitle.value = '新增收入'
  resetForm()
  dialogVisible.value = true
}

function handleEdit(row) {
  dialogTitle.value = '编辑收入'
  form.id = row.id
  form.projectId = row.projectId || null
  form.incomeType = row.incomeType || ''
  form.amount = row.amount || null
  form.incomeDate = row.incomeDate || ''
  form.payer = row.payer || ''
  form.description = row.description || ''
  form.status = row.status !== undefined ? row.status : 0
  form.remark = row.remark || ''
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
    if (data.id) {
      const res = await updateIncome(data)
      if (res.code === 200) {
        ElMessage.success('更新成功')
        dialogVisible.value = false
        loadTableData()
      }
    } else {
      const res = await addIncome(data)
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
  ElMessageBox.confirm('确认删除该收入记录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    deleteIncome(row.id).then(res => {
      if (res.code === 200) {
        ElMessage.success('删除成功')
        loadTableData()
      }
    })
  }).catch(() => {})
}

async function handleSubmitToWorkflow(row) { ElMessage.info("提交中...");
  try {
    const res = await request({url: '/workflow/submit', method: 'post', data: {docType: 'income', docId: row.id}})
    if (res.code === 200) {
      ElMessage.success(res.data.message || '已提交')
      loadTableData()
    }
  } catch (e) { console.error('Submit error:', e); 
    ElMessage.error('提交失败，请重试')
  }
}

async function handleAudit(row){await request({url:'/biz/income/audit/'+row.id,method:'put'});ElMessage.success('审核通过');loadTableData()}
onMounted(() => {
  loadProjectList()
  loadTableData()
})
</script>

<style scoped>
.income-container {
  padding: 0;
}
.table-operations {
  margin-bottom: 12px;
}
</style>
