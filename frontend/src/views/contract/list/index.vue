<template>
  <div class="contract-list-container">
    <el-card shadow="never">
      <el-form :inline="true" :model="queryParams" size="small">
        <el-form-item label="合同名称">
          <el-input v-model="queryParams.contractName" placeholder="请输入合同名称" clearable style="width: 160px" />
        </el-form-item>
        <el-form-item label="合同编号">
          <el-input v-model="queryParams.contractNo" placeholder="请输入合同编号" clearable style="width: 160px" />
        </el-form-item>
        <el-form-item label="合同类型">
          <el-select v-model="queryParams.contractType" placeholder="请选择" clearable style="width: 160px">
            <el-option label="EPC总包合同" value="EPC总包合同" />
            <el-option label="设备采购合同" value="设备采购合同" />
            <el-option label="施工分包合同" value="施工分包合同" />
            <el-option label="设计合同" value="设计合同" />
            <el-option label="监理合同" value="监理合同" />
            <el-option label="运维合同" value="运维合同" />
            <el-option label="劳务合同" value="劳务合同" />
          </el-select>
        </el-form-item>
        <el-form-item label="所属项目">
          <el-select v-model="queryParams.projectId" placeholder="请选择项目" clearable filterable style="width: 160px">
            <el-option v-for="p in projectList" :key="p.id" :label="p.name" :value="p.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择" clearable style="width: 120px">
            <el-option label="草稿" :value="0" />
            <el-option label="已签订" :value="1" />
            <el-option label="执行中" :value="2" />
            <el-option label="已到期" :value="3" />
            <el-option label="已终止" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="签订日期">
          <el-date-picker
            v-model="queryParams.signedDateRange"
            type="daterange"
            range-separator="-"
            start-placeholder="开始"
            end-placeholder="结束"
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
        <el-button type="primary" size="small" @click="handleAdd">新增合同</el-button>
      </div>

      <el-table v-loading="loading" :data="tableData" border>
        <el-table-column prop="contractNo" label="合同编号" min-width="150" show-overflow-tooltip />
        <el-table-column prop="contractName" label="合同名称" min-width="160" show-overflow-tooltip />
        <el-table-column prop="contractType" label="合同类型" width="100">
          <template #default="{ row }">
            <el-tag size="small">{{ getDictLabel('contract_type', row.contractType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="项目名称" min-width="140" show-overflow-tooltip >
          <template #default="{ row }">{{ getProjName(row.projectId) }}</template>
        </el-table-column>
        <el-table-column prop="partyA" label="甲方" min-width="120" show-overflow-tooltip />
        <el-table-column prop="partyB" label="乙方" min-width="120" show-overflow-tooltip />
        <el-table-column prop="contractAmount" label="合同金额(元)" width="140" align="right">
          <template #default="{ row }">
            {{ (row.contractAmount || 0).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 }) }}
          </template>
        </el-table-column>
        <el-table-column prop="signedDate" label="签订日期" width="110" align="center" />
        <el-table-column prop="startDate" label="开始日期" width="110" align="center" />
        <el-table-column prop="endDate" label="结束日期" width="110" align="center" />
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right" align="center">
          <template #default="{ row }"><el-button link type="primary" size="small" :disabled="row.status !== 0 && row.status !== '草稿'" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="primary" size="small" @click="handleShowPayments(row)">收付款</el-button>
            <el-button link type="danger" size="small" :disabled="row.status !== 0 && row.status !== '草稿'" @click="handleDelete(row)">删除</el-button>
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
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" size="small">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="合同编号" prop="contractNo">
              <el-input v-model="form.contractNo" placeholder="请输入合同编号" maxlength="50" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="合同名称" prop="contractName">
              <el-input v-model="form.contractName" placeholder="请输入合同名称" maxlength="100" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="所属项目" prop="projectId">
              <el-select v-model="form.projectId" placeholder="请选择项目" clearable filterable style="width: 100%">
                <el-option v-for="p in projectList" :key="p.id" :label="p.name" :value="p.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="合同类型" prop="contractType">
              <el-select v-model="form.contractType" placeholder="请选择合同类型" style="width: 100%">
                <el-option label="EPC总包合同" value="EPC总包合同" />
                <el-option label="设备采购合同" value="设备采购合同" />
                <el-option label="施工分包合同" value="施工分包合同" />
                <el-option label="设计合同" value="设计合同" />
                <el-option label="监理合同" value="监理合同" />
                <el-option label="运维合同" value="运维合同" />
                <el-option label="劳务合同" value="劳务合同" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="甲方" prop="partyA">
              <el-input v-model="form.partyA" placeholder="请输入甲方" maxlength="100" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="乙方" prop="partyB">
              <el-input v-model="form.partyB" placeholder="请输入乙方" maxlength="100" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="合同金额(元)" prop="contractAmount">
              <el-input-number v-model="form.contractAmount" :min="0" :precision="2" style="width: 100%" controls-position="right" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="签订日期" prop="signedDate">
              <el-date-picker v-model="form.signedDate" type="date" placeholder="请选择" style="width: 100%" value-format="YYYY-MM-DD" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="状态" prop="status">
              <el-select v-model="form.status" placeholder="请选择状态" style="width: 100%">
                <el-option label="草稿" :value="0" />
                <el-option label="已签订" :value="1" />
                <el-option label="执行中" :value="2" />
                <el-option label="已到期" :value="3" />
                <el-option label="已终止" :value="4" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="开始日期" prop="startDate">
              <el-date-picker v-model="form.startDate" type="date" placeholder="请选择" style="width: 100%" value-format="YYYY-MM-DD" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束日期" prop="endDate">
              <el-date-picker v-model="form.endDate" type="date" placeholder="请选择" style="width: 100%" value-format="YYYY-MM-DD" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="付款条款" prop="paymentTerms">
          <el-input v-model="form.paymentTerms" type="textarea" :rows="3" placeholder="请输入付款条款" maxlength="500" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="请输入备注" maxlength="200" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button size="small" @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" size="small" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="paymentDialogVisible"
      title="收付款记录"
      width="800px"
      :close-on-click-modal="false"
    >
      <div class="table-operations">
        <el-button type="primary" size="small" @click="handleAddPayment">新增收付款</el-button>
      </div>

      <el-table v-loading="paymentLoading" :data="paymentTableData" border size="small">
        <el-table-column prop="paymentNo" label="流水号" min-width="150" show-overflow-tooltip />
        <el-table-column prop="paymentType" label="类型" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.paymentType === 1 ? 'success' : 'danger'" size="small">{{ row.paymentType === 1 ? '收入' : '支出' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="amount" label="金额(元)" width="140" align="right">
          <template #default="{ row }">
            {{ (row.amount || 0).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 }) }}
          </template>
        </el-table-column>
        <el-table-column prop="paymentDate" label="日期" width="110" align="center" />
        <el-table-column prop="paymentMethod" label="支付方式" width="100" align="center">
          <template #default="{ row }">
            <el-tag size="small" type="info">{{ row.paymentMethod }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="payeeName" label="收支方" min-width="120" show-overflow-tooltip />
      </el-table>

      <template #footer>
        <el-button size="small" @click="paymentDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="paymentFormVisible"
      title="新增收付款"
      width="500px"
      :close-on-click-modal="false"
      append-to-body
    >
      <el-form ref="paymentFormRef" :model="paymentForm" :rules="paymentRules" label-width="100px" size="small">
        <el-form-item label="类型" prop="paymentType">
          <el-radio-group v-model="paymentForm.paymentType">
            <el-radio :value="1">收入</el-radio>
            <el-radio :value="2">支出</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="金额(元)" prop="amount">
          <el-input-number v-model="paymentForm.amount" :min="0" :precision="2" style="width: 100%" controls-position="right" />
        </el-form-item>
        <el-form-item label="日期" prop="paymentDate">
          <el-date-picker v-model="paymentForm.paymentDate" type="date" placeholder="请选择" style="width: 100%" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="支付方式" prop="paymentMethod">
          <el-select v-model="paymentForm.paymentMethod" placeholder="请选择" style="width: 100%">
            <el-option label="银行转账" value="银行转账" />
            <el-option label="现金" value="现金" />
            <el-option label="支票" value="支票" />
            <el-option label="支付宝" value="支付宝" />
            <el-option label="微信" value="微信" />
          </el-select>
        </el-form-item>
        <el-form-item label="收支方" prop="payeeName">
          <el-input v-model="paymentForm.payeeName" placeholder="请输入收支方" maxlength="100" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button size="small" @click="paymentFormVisible = false">取消</el-button>
        <el-button type="primary" size="small" :loading="paymentSubmitting" @click="handlePaymentSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import Pagination from '@/components/Pagination.vue'
import { getContractList, addContract, updateContract, deleteContract, getPaymentList, addPayment } from '@/api/contract'
import { getProjectList } from '@/api/project'
import { getDictLabel } from '@/utils/dict'

const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增合同')
const formRef = ref(null)
const tableData = ref([])
const total = ref(0)
const projectList = ref([])

const paymentDialogVisible = ref(false)
const paymentLoading = ref(false)
const paymentTableData = ref([])
const currentContractId = ref(null)

const paymentFormVisible = ref(false)
const paymentSubmitting = ref(false)
const paymentFormRef = ref(null)

const queryParams = reactive({
  page: 1,
  size: 10,
  contractName: '',
  contractNo: '',
  contractType: '',
  projectId: null,
  status: null,
  signedDateRange: null
})

const form = reactive({
  id: null,
  contractNo: '',
  contractName: '',
  projectId: null,
  contractType: '',
  partyA: '',
  partyB: '',
  contractAmount: null,
  signedDate: '',
  startDate: '',
  endDate: '',
  status: 0,
  paymentTerms: '',
  remark: ''
})

const paymentForm = reactive({
  contractId: null,
  paymentType: 1,
  amount: null,
  paymentDate: '',
  paymentMethod: '',
  payeeName: ''
})

const rules = {
  contractNo: [{ required: true, message: '请输入合同编号', trigger: 'blur' }],
  contractName: [{ required: true, message: '请输入合同名称', trigger: 'blur' }],
  contractType: [{ required: true, message: '请选择合同类型', trigger: 'change' }],
  partyA: [{ required: true, message: '请输入甲方', trigger: 'blur' }],
  partyB: [{ required: true, message: '请输入乙方', trigger: 'blur' }],
  contractAmount: [{ required: true, message: '请输入合同金额', trigger: 'blur' }]
}

const paymentRules = {
  paymentType: [{ required: true, message: '请选择类型', trigger: 'change' }],
  amount: [{ required: true, message: '请输入金额', trigger: 'blur' }]
}

function statusTagType(status) {
  const map = { 0: 'info', 1: 'primary', 2: 'success', 3: 'warning', 4: 'danger' }
  return map[status] || 'info'
}

function statusLabel(status) {
  const map = { 0: '草稿', 1: '已签订', 2: '执行中', 3: '已到期', 4: '已终止' }
  return map[status] || '未知'
}

function getProjName(id) { const p = projectList.value.find(i => i.id === id); return p ? p.name : '' }

function loadProjectList() {
  getProjectList({ page: 1, size: 9999 }).then(res => {
    if (res.code === 200) { projectList.value = res.data.records || res.data || [] }
  })
}

function loadTableData() {
  loading.value = true
  const params = { page: queryParams.page, size: queryParams.size }
  if (queryParams.contractName) params.contractName = queryParams.contractName
  if (queryParams.contractNo) params.contractNo = queryParams.contractNo
  if (queryParams.contractType) params.contractType = queryParams.contractType
  if (queryParams.projectId) params.projectId = queryParams.projectId
  if (queryParams.status !== null && queryParams.status !== '') params.status = queryParams.status
  if (queryParams.signedDateRange && queryParams.signedDateRange.length === 2) {
    params.startDate = queryParams.signedDateRange[0]
    params.endDate = queryParams.signedDateRange[1]
  }

  getContractList(params).then(res => {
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
  queryParams.contractName = ''
  queryParams.contractNo = ''
  queryParams.contractType = ''
  queryParams.projectId = null
  queryParams.status = null
  queryParams.signedDateRange = null
  handleQuery()
}

function handlePagination({ page, limit }) {
  queryParams.page = page
  queryParams.size = limit
  loadTableData()
}

function resetForm() {
  form.id = null
  form.contractNo = ''
  form.contractName = ''
  form.projectId = null
  form.contractType = ''
  form.partyA = ''
  form.partyB = ''
  form.contractAmount = null
  form.signedDate = ''
  form.startDate = ''
  form.endDate = ''
  form.status = 0
  form.paymentTerms = ''
  form.remark = ''
}

function resetPaymentForm() {
  paymentForm.contractId = null
  paymentForm.paymentType = 1
  paymentForm.amount = null
  paymentForm.paymentDate = ''
  paymentForm.paymentMethod = ''
  paymentForm.payeeName = ''
}

function handleAdd() {
  dialogTitle.value = '新增合同'
  resetForm()
  dialogVisible.value = true
}

function handleEdit(row) {
  dialogTitle.value = '编辑合同'
  getContract(row.id).then(res => {
    if (res.code === 200) {
      const data = res.data.records ? res.data.records[0] : (res.data || row)
      form.id = data.id
      form.contractNo = data.contractNo || ''
      form.contractName = data.contractName || ''
      form.projectId = data.projectId || null
      form.contractType = data.contractType || ''
      form.partyA = data.partyA || ''
      form.partyB = data.partyB || ''
      form.contractAmount = data.contractAmount || null
      form.signedDate = data.signedDate || ''
      form.startDate = data.startDate || ''
      form.endDate = data.endDate || ''
      form.status = data.status !== undefined ? data.status : 0
      form.paymentTerms = data.paymentTerms || ''
      form.remark = data.remark || ''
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
    const apiCall = data.id ? updateContract : addContract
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
  ElMessageBox.confirm('确认删除该合同吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    deleteContract(row.id).then(res => {
      if (res.code === 200) {
        ElMessage.success('删除成功')
        loadTableData()
      }
    })
  }).catch(() => {})
}

function handleShowPayments(row) {
  currentContractId.value = row.id
  paymentDialogVisible.value = true
  loadPaymentList()
}

function loadPaymentList() {
  if (!currentContractId.value) return
  paymentLoading.value = true
  getPaymentList({ contractId: currentContractId.value, page: 1, size: 9999 }).then(res => {
    if (res.code === 200) {
      paymentTableData.value = res.data.records || res.data || []
    }
  }).finally(() => { paymentLoading.value = false })
}

function handleAddPayment() {
  resetPaymentForm()
  paymentForm.contractId = currentContractId.value
  paymentFormVisible.value = true
}

async function handlePaymentSubmit() {
  if (!paymentFormRef.value) return
  try { await paymentFormRef.value.validate() } catch { return }
  paymentSubmitting.value = true
  try {
    const res = await addPayment({ ...paymentForm })
    if (res.code === 200) {
      ElMessage.success('新增成功')
      paymentFormVisible.value = false
      loadPaymentList()
    }
  } finally {
    paymentSubmitting.value = false
  }
}

onMounted(() => {
  loadProjectList()
  loadTableData()
})
</script>

<style scoped>
.contract-list-container {
  padding: 0;
}
.table-operations {
  margin-bottom: 12px;
}
</style>
