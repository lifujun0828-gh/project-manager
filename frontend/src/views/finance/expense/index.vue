<template>
  <div class="expense-container">
    <el-card shadow="never">
      <el-form :inline="true" :model="queryParams" size="small">
        <el-form-item label="项目">
          <el-select v-model="queryParams.projectId" placeholder="请选择项目" clearable style="width: 180px">
            <el-option v-for="p in projectList" :key="p.id" :label="p.name" :value="p.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="queryParams.expenseType" placeholder="请选择" clearable style="width: 120px">
            <el-option label="人工费" value="人工费" />
            <el-option label="材料费" value="材料费" />
            <el-option label="设备费" value="设备费" />
            <el-option label="管理费" value="管理费" />
            <el-option label="其他" value="其他" />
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
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择" clearable style="width: 120px">
            <el-option label="待审核" value="待审核" />
            <el-option label="已审核" value="已审核" />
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
        <el-button type="primary" size="small" @click="handleAdd">新增支出</el-button>
      </div>

      <el-table v-loading="loading" :data="tableData" row-key="id">
        <el-table-column prop="expenseNo" label="支出编号" width="140" show-overflow-tooltip />
        <el-table-column label="项目名称" min-width="140" show-overflow-tooltip >
          <template #default="{ row }">{{ getProjName(row.projectId) }}</template>
        </el-table-column>
        <el-table-column prop="expenseType" label="类型" width="100">
          <template #default="{ row }">
            <el-tag size="small">{{ getDictLabel('expense_type', row.expenseType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="amount" label="金额" width="140" align="right">
          <template #default="{ row }">{{ formatAmount(row.amount) }}</template>
        </el-table-column>
        <el-table-column prop="expenseDate" label="支出日期" width="110" align="center" />
        <el-table-column prop="payee" label="收款方" width="120" show-overflow-tooltip />
        <el-table-column prop="description" label="描述" min-width="140" show-overflow-tooltip />
        <el-table-column prop="operatorName" label="操作人" width="100" />
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === '已审核' ? 'success' : 'warning'" size="small">
              {{ row.status || '-' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right" align="center">
          <template #default="{ row }"><el-button link type="primary" size="small" :disabled="row.status === 1 || row.status === '已审核'" @click="handleSubmitToWorkflow(row)">提交</el-button><el-button link type="primary" size="small" :disabled="row.status === 1 || row.status === '已审核'" @click="handleEdit(row)">编辑</el-button><el-button link type="success" size="small" :disabled="row.status === 1 || row.status === '已审核'" @click="handleAudit(row)">审核</el-button>
            <el-button link type="danger" size="small" :disabled="row.status === 1 || row.status === '已审核'" @click="handleDelete(row)">删除</el-button>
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
        <el-form-item label="支出类型" prop="expenseType">
          <el-select v-model="form.expenseType" placeholder="请选择类型" style="width: 100%">
            <el-option label="人工费" value="人工费" />
            <el-option label="材料费" value="材料费" />
            <el-option label="设备费" value="设备费" />
            <el-option label="管理费" value="管理费" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="金额" prop="amount">
          <el-input-number v-model="form.amount" :min="0" :precision="2" placeholder="请输入金额" style="width: 100%" />
        </el-form-item>
        <el-form-item label="支出日期" prop="expenseDate">
          <el-date-picker v-model="form.expenseDate" type="date" placeholder="请选择日期" format="YYYY-MM-DD" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="收款方" prop="payee">
          <el-input v-model="form.payee" placeholder="请输入收款方" maxlength="50" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入描述" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-switch v-model="form.status" active-value="已审核" inactive-value="待审核" active-text="已审核" inactive-text="待审核" />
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
import { listExpense, addExpense, updateExpense, deleteExpense } from '@/api/finance'
import { listProject } from '@/api/project'
import { getDictLabel } from '@/utils/dict'

const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增支出')
const formRef = ref(null)
const tableData = ref([])
const total = ref(0)
const projectList = ref([])
const dateRange = ref([])

const queryParams = reactive({
  page: 1,
  size: 10,
  projectId: null,
  expenseType: '',
  status: '',
  startDate: '',
  endDate: ''
})

const form = reactive({
  id: null,
  projectId: null,
  expenseType: '',
  amount: null,
  expenseDate: '',
  payee: '',
  description: '',
  status: '待审核',
  remark: ''
})

const rules = {
  projectId: [{ required: true, message: '请选择项目', trigger: 'change' }],
  expenseType: [{ required: true, message: '请选择支出类型', trigger: 'change' }],
  amount: [{ required: true, message: '请输入金额', trigger: 'blur' }],
  expenseDate: [{ required: true, message: '请选择支出日期', trigger: 'change' }],
  payee: [{ required: true, message: '请输入收款方', trigger: 'blur' }]
}

function expenseTypeTag(type) {
  const map = { '人工费': 'primary', '材料费': 'success', '设备费': 'warning', '管理费': 'info', '其他': '' }
  return map[type] || ''
}

function formatAmount(val) {
  if (val === null || val === undefined || val === '') return '¥0.00'
  return '¥' + Number(val).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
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
  if (queryParams.expenseType) params.expenseType = queryParams.expenseType
  if (queryParams.status) params.status = queryParams.status
  if (queryParams.startDate) params.startDate = queryParams.startDate
  if (queryParams.endDate) params.endDate = queryParams.endDate

  listExpense(params).then(res => {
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
  queryParams.expenseType = ''
  queryParams.status = ''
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
  form.expenseType = ''
  form.amount = null
  form.expenseDate = ''
  form.payee = ''
  form.description = ''
  form.status = '待审核'
  form.remark = ''
}

function handleAdd() {
  dialogTitle.value = '新增支出'
  resetForm()
  dialogVisible.value = true
}

function handleEdit(row) {
  dialogTitle.value = '编辑支出'
  form.id = row.id
  form.projectId = row.projectId || null
  form.expenseType = row.expenseType || ''
  form.amount = row.amount || null
  form.expenseDate = row.expenseDate || ''
  form.payee = row.payee || ''
  form.description = row.description || ''
  form.status = row.status || '待审核'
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
      const res = await updateExpense(data)
      if (res.code === 200) {
        ElMessage.success('更新成功')
        dialogVisible.value = false
        loadTableData()
      }
    } else {
      const res = await addExpense(data)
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

function handleApprove(row) {
  ElMessageBox.confirm('确认审核通过该笔支出吗？', '审核确认', {
    confirmButtonText: '审核通过',
    cancelButtonText: '取消',
    type: 'info'
  }).then(() => {
    updateExpense({ id: row.id, status: '已审核' }).then(res => {
      if (res.code === 200) {
        ElMessage.success('审核通过')
        loadTableData()
      }
    })
  }).catch(() => {})
}

function handleDelete(row) {
  ElMessageBox.confirm('确认删除该支出记录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    deleteExpense(row.id).then(res => {
      if (res.code === 200) {
        ElMessage.success('删除成功')
        loadTableData()
      }
    })
  }).catch(() => {})
}

async function handleSubmitToWorkflow(row) { ElMessage.info("提交中...");
  try {
    const res = await request({url: '/workflow/submit', method: 'post', data: {docType: 'expense', docId: row.id}})
    if (res.code === 200) {
      ElMessage.success(res.data.message || '已提交')
      loadTableData()
    }
  } catch (e) { console.error('Submit error:', e); 
    ElMessage.error('提交失败，请重试')
  }
}

async function handleAudit(row){await request({url:'/biz/expense/audit/'+row.id,method:'put'});ElMessage.success('审核通过');loadTableData()}
onMounted(() => {
  loadProjectList()
  loadTableData()
})
</script>

<style scoped>
.expense-container {
  padding: 0;
}
.table-operations {
  margin-bottom: 12px;
}
</style>
