<template>
  <div class="budget-container">
    <el-card shadow="never">
      <el-form :inline="true" :model="queryParams" size="small">
        <el-form-item label="项目">
          <el-select v-model="queryParams.projectId" placeholder="请选择项目" clearable style="width: 200px" @change="handleProjectChange">
            <el-option v-for="p in projectList" :key="p.id" :label="p.name" :value="p.id" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">搜索</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-row v-if="queryParams.projectId" :gutter="16" style="margin-top: 12px">
      <el-col :span="8">
        <el-card shadow="hover" class="summary-card">
          <div class="summary-label">预算总额</div>
          <div class="summary-value summary-blue">{{ formatAmount(budgetSummary.totalBudget) }}</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="summary-card">
          <div class="summary-label">实际支出</div>
          <div class="summary-value summary-orange">{{ formatAmount(budgetSummary.totalActual) }}</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="summary-card">
          <div class="summary-label">差额</div>
          <div class="summary-value" :class="budgetSummary.totalVariance >= 0 ? 'summary-green' : 'summary-red'">
            {{ formatAmount(Math.abs(budgetSummary.totalVariance)) }}
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never" style="margin-top: 12px">
      <div class="table-operations">
        <el-button type="primary" size="small" @click="handleAdd">新增预算</el-button>
      </div>

      <el-table v-loading="loading" :data="tableData" row-key="id">
        <el-table-column label="项目名称" min-width="140" show-overflow-tooltip >
          <template #default="{ row }">{{ getProjName(row.projectId) }}</template>
        </el-table-column>
        <el-table-column prop="budgetType" label="预算类型" width="100">
          <template #default="{ row }">
            <el-tag :type="budgetTypeTag(row.budgetType)" size="small">{{ row.budgetType || '-' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="budgetAmount" label="预算金额" width="140" align="right">
          <template #default="{ row }">{{ formatAmount(row.budgetAmount) }}</template>
        </el-table-column>
        <el-table-column prop="actualAmount" label="实际金额" width="140" align="right">
          <template #default="{ row }">{{ formatAmount(row.actualAmount) }}</template>
        </el-table-column>
        <el-table-column label="差额" width="140" align="right">
          <template #default="{ row }">
            <span :style="{ color: (row.budgetAmount || 0) - (row.actualAmount || 0) >= 0 ? '#67c23a' : '#f56c6c', fontWeight: 'bold' }">
              {{ formatAmount((row.budgetAmount || 0) - (row.actualAmount || 0)) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="budgetYear" label="预算年度" width="100" align="center" />
        <el-table-column prop="createTime" label="创建时间" min-width="160" show-overflow-tooltip />
                <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }"><el-tag :type="row.status===1?'success':'danger'" size="small">{{ row.status===1?'正常':'停用' }}</el-tag></template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right" align="center">
          <template #default="{ row }"><el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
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
        <el-form-item label="预算类型" prop="budgetType">
          <el-select v-model="form.budgetType" placeholder="请选择预算类型" style="width: 100%">
            <el-option label="人工费" value="人工费" />
            <el-option label="材料费" value="材料费" />
            <el-option label="设备费" value="设备费" />
            <el-option label="管理费" value="管理费" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="预算金额" prop="budgetAmount">
          <el-input-number v-model="form.budgetAmount" :min="0" :precision="2" placeholder="请输入预算金额" style="width: 100%" />
        </el-form-item>
        <el-form-item label="预算年度" prop="budgetYear">
          <el-input-number v-model="form.budgetYear" :min="2020" :max="2099" placeholder="请输入预算年度" style="width: 100%" />
        </el-form-item>
        <el-form-item label="实际金额" prop="actualAmount">
          <el-input-number v-model="form.actualAmount" :min="0" :precision="2" placeholder="请输入实际金额" style="width: 100%" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="请输入备注" />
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
import { listBudget, addBudget, updateBudget, deleteBudget, getBudgetStats } from '@/api/finance'
import { listProject } from '@/api/project'

const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增预算')
const formRef = ref(null)
const tableData = ref([])
const total = ref(0)
const projectList = ref([])

const budgetSummary = reactive({
  totalBudget: 0,
  totalActual: 0,
  totalVariance: 0
})

const queryParams = reactive({
  page: 1,
  size: 10,
  projectId: null
})

const form = reactive({
  id: null,
  projectId: null,
  budgetType: '',
  budgetAmount: null,
  budgetYear: new Date().getFullYear(),
  actualAmount: 0,
  remark: ''
})

const rules = {
  projectId: [{ required: true, message: '请选择项目', trigger: 'change' }],
  budgetType: [{ required: true, message: '请选择预算类型', trigger: 'change' }],
  budgetAmount: [{ required: true, message: '请输入预算金额', trigger: 'blur' }]
}

function budgetTypeTag(type) {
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

function loadBudgetSummary() {
  if (!queryParams.projectId) {
    budgetSummary.totalBudget = 0
    budgetSummary.totalActual = 0
    budgetSummary.totalVariance = 0
    return
  }
  getBudgetStats({ projectId: queryParams.projectId }).then(res => {
    if (res.code === 200 && res.data) {
      const d = res.data
      budgetSummary.totalBudget = d.totalBudget || 0
      budgetSummary.totalActual = d.totalActual || 0
      budgetSummary.totalVariance = (d.totalBudget || 0) - (d.totalActual || 0)
    }
  })
}

function loadTableData() {
  loading.value = true
  const params = { page: queryParams.page, size: queryParams.size }
  if (queryParams.projectId) params.projectId = queryParams.projectId

  listBudget(params).then(res => {
    if (res.code === 200) {
      tableData.value = res.data.records || res.data || []
      total.value = res.data.total || 0
    }
  }).finally(() => { loading.value = false })
}

function handleProjectChange() {
  queryParams.page = 1
  loadBudgetSummary()
  loadTableData()
}

function handleQuery() {
  queryParams.page = 1
  loadBudgetSummary()
  loadTableData()
}

function resetQuery() {
  queryParams.projectId = null
  budgetSummary.totalBudget = 0
  budgetSummary.totalActual = 0
  budgetSummary.totalVariance = 0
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
  form.budgetType = ''
  form.budgetAmount = null
  form.budgetYear = new Date().getFullYear()
  form.actualAmount = 0
  form.remark = ''
}

function handleAdd() {
  dialogTitle.value = '新增预算'
  resetForm()
  dialogVisible.value = true
}

function handleEdit(row) {
  dialogTitle.value = '编辑预算'
  form.id = row.id
  form.projectId = row.projectId || null
  form.budgetType = row.budgetType || ''
  form.budgetAmount = row.budgetAmount || null
  form.budgetYear = row.budgetYear || new Date().getFullYear()
  form.actualAmount = row.actualAmount || 0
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
    data.variance = (data.budgetAmount || 0) - (data.actualAmount || 0)
    if (data.id) {
      const res = await updateBudget(data)
      if (res.code === 200) {
        ElMessage.success('更新成功')
        dialogVisible.value = false
        loadTableData()
        loadBudgetSummary()
      }
    } else {
      const res = await addBudget(data)
      if (res.code === 200) {
        ElMessage.success('新增成功')
        dialogVisible.value = false
        loadTableData()
        loadBudgetSummary()
      }
    }
  } finally {
    submitting.value = false
  }
}

function handleDelete(row) {
  ElMessageBox.confirm('确认删除该预算记录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    deleteBudget(row.id).then(res => {
      if (res.code === 200) {
        ElMessage.success('删除成功')
        loadTableData()
        loadBudgetSummary()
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
.budget-container {
  padding: 0;
}
.table-operations {
  margin-bottom: 12px;
}
.summary-card {
  text-align: center;
}
.summary-label {
  font-size: 13px;
  color: #909399;
  margin-bottom: 8px;
}
.summary-value {
  font-size: 24px;
  font-weight: 700;
}
.summary-blue { color: #409eff; }
.summary-orange { color: #e6a23c; }
.summary-green { color: #67c23a; }
.summary-red { color: #f56c6c; }
</style>
