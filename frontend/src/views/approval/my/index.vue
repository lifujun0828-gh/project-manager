<template>
  <div class="my-approval-container">
    <el-card shadow="never">
      <el-form :inline="true" :model="queryParams" size="small">
        <el-form-item label="业务类型">
          <el-select v-model="queryParams.businessType" placeholder="请选择" clearable style="width: 140px">
            <el-option v-for="bt in bizTypeOptions" :key="bt.value" :label="bt.label" :value="bt.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择" clearable style="width: 120px">
            <el-option label="审批中" :value="0" />
            <el-option label="已通过" :value="1" />
            <el-option label="已驳回" :value="2" />
            <el-option label="已撤销" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期范围">
          <el-date-picker
            v-model="queryParams.dateRange"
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
        <el-button type="primary" size="small" @click="handleAdd">新建申请</el-button>
      </div>

      <el-table v-loading="loading" :data="tableData" row-key="id">
        <el-table-column prop="title" label="申请标题" min-width="160" show-overflow-tooltip />
        <el-table-column prop="flowName" label="流程名称" min-width="140" show-overflow-tooltip />
        <el-table-column prop="businessType" label="业务类型" width="100">
          <template #default="{ row }">
            <el-tag :type="businessTypeTag(row.businessType)" size="small">{{ businessTypeLabel(row.businessType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="applyDate" label="申请日期" width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right" align="center">
          <template #default="{ row }"><el-button link type="primary" size="small" @click="handleDetail(row)">查看</el-button>
            <el-button v-if="row.status === 0" link type="warning" size="small" @click="handleCancel(row)">撤销</el-button>
            <el-button v-if="row.status === 3" link type="danger" size="small" @click="handleDelete(row)">删除</el-button>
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

    <el-dialog v-model="dialogVisible" title="新建申请" width="600px" :close-on-click-modal="false" @closed="handleDialogClosed">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px" size="small">
        <el-form-item label="审批流程" prop="flowId">
          <el-select v-model="form.flowId" placeholder="请选择审批流程" style="width: 100%" @change="handleFlowChange">
            <el-option v-for="item in flowList" :key="item.id" :label="item.flowName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="业务类型">
          <el-input v-model="form.businessType" placeholder="根据流程自动填充" disabled />
        </el-form-item>
        <el-form-item label="申请标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入申请标题" maxlength="200" />
        </el-form-item>
        <el-form-item label="申请内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="5" placeholder="请输入申请内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button size="small" @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" size="small" :loading="submitting" @click="handleSubmit">提交</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailVisible" title="申请详情" width="700px" :close-on-click-modal="false">
      <el-descriptions :column="2" border size="small">
        <el-descriptions-item label="申请标题">{{ detailData.title }}</el-descriptions-item>
        <el-descriptions-item label="流程名称">{{ detailData.flowName }}</el-descriptions-item>
        <el-descriptions-item label="业务类型">
          <el-tag :type="businessTypeTag(detailData.businessType)" size="small">{{ businessTypeLabel(detailData.businessType) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="statusTag(detailData.status)" size="small">{{ statusLabel(detailData.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="申请日期">{{ detailData.applyDate }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detailData.createTime }}</el-descriptions-item>
        <el-descriptions-item label="申请内容" :span="2">{{ detailData.content }}</el-descriptions-item>
        <el-descriptions-item v-if="detailData.approveComment" label="审批意见" :span="2">{{ detailData.approveComment }}</el-descriptions-item>
        <el-descriptions-item v-if="detailData.attachmentUrls" label="附件" :span="2">
          <template v-for="(url, idx) in (detailData.attachmentUrls || '').split(',').filter(Boolean)" :key="idx">
            <el-link :href="url" target="_blank" type="primary" style="margin-right: 12px">附件{{ idx + 1 }}</el-link>
          </template>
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
import { getMyApprovals, addApproval, deleteApproval, updateApproval, getFlowList } from '@/api/approval'

const bizTypeOptions = [
  { value: 'project', label: '项目立项' },
  { value: 'contract', label: '合同审批' },
  { value: 'purchase', label: '采购订单' },
  { value: 'expense', label: '费用支出' },
  { value: 'income', label: '收入确认' },
  { value: 'inbound', label: '入库' },
  { value: 'outbound', label: '出库' },
  { value: 'contract_payment', label: '合同付款' }
]

const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const detailVisible = ref(false)
const formRef = ref(null)
const tableData = ref([])
const total = ref(0)
const flowList = ref([])
const detailData = ref({})

const queryParams = reactive({
  page: 1,
  size: 10,
  businessType: '',
  status: null,
  dateRange: null
})

const form = reactive({
  flowId: null,
  businessType: '',
  title: '',
  content: ''
})

const rules = {
  flowId: [{ required: true, message: '请选择审批流程', trigger: 'change' }],
  title: [{ required: true, message: '请输入申请标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入申请内容', trigger: 'blur' }]
}

function businessTypeTag(type) {
  const map = { 'project': 'primary', 'contract': 'warning', 'purchase': 'success', 'expense': 'danger', 'income': 'warning', 'inbound': '', 'outbound': 'info', 'contract_payment': 'danger' }
  return map[type] || 'info'
}

function businessTypeLabel(type) {
  const map = { 'project': '项目立项', 'contract': '合同审批', 'purchase': '采购订单', 'expense': '费用支出', 'income': '收入确认', 'inbound': '入库', 'outbound': '出库', 'contract_payment': '合同付款' }
  return map[type] || type || ''
}

function statusTag(status) {
  const map = { 0: 'warning', 1: 'success', 2: 'danger', 3: 'info' }
  return map[status] || 'info'
}

function statusLabel(status) {
  const map = { 0: '审批中', 1: '已通过', 2: '已驳回', 3: '已撤销' }
  return map[status] || '未知'
}

function loadFlowList() {
  getFlowList({ status: 1, size: 999 }).then(res => {
    if (res.code === 200) {
      flowList.value = res.data.records || res.data.records || res.data || []
    }
  })
}

function loadTableData() {
  loading.value = true
  const params = { page: queryParams.page, size: queryParams.size }
  if (queryParams.businessType) params.businessType = queryParams.businessType
  if (queryParams.status !== null && queryParams.status !== '') params.status = queryParams.status
  if (queryParams.dateRange && queryParams.dateRange.length === 2) {
    params.startDate = queryParams.dateRange[0]
    params.endDate = queryParams.dateRange[1]
  }
  getMyApprovals(params).then(res => {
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
  queryParams.businessType = ''
  queryParams.status = null
  queryParams.dateRange = null
  handleQuery()
}

function handlePagination({ page, limit }) {
  queryParams.page = page
  queryParams.size = limit
  loadTableData()
}

function handleFlowChange(flowId) {
  const flow = flowList.value.find(item => item.id === flowId)
  form.businessType = flow ? flow.module : ''
}

function resetForm() {
  form.flowId = null
  form.businessType = ''
  form.title = ''
  form.content = ''
}

function handleAdd() {
  resetForm()
  loadFlowList()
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
    const res = await addApproval({ ...form })
    if (res.code === 200) {
      ElMessage.success('申请提交成功')
      dialogVisible.value = false
      loadTableData()
    }
  } finally {
    submitting.value = false
  }
}

function handleDetail(row) {
  detailData.value = row
  detailVisible.value = true
}

function handleCancel(row) {
  ElMessageBox.confirm('确认撤销该申请吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    updateApproval({ id: row.id, status: 3 }).then(res => {
      if (res.code === 200) {
        ElMessage.success('已撤销')
        loadTableData()
      }
    })
  }).catch(() => {})
}

function handleDelete(row) {
  ElMessageBox.confirm('确认删除该申请吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    deleteApproval(row.id).then(res => {
      if (res.code === 200) {
        ElMessage.success('删除成功')
        loadTableData()
      }
    })
  }).catch(() => {})
}

onMounted(() => {
  loadTableData()
})
</script>

<style scoped>
.my-approval-container {
  padding: 0;
}
.table-operations {
  margin-bottom: 12px;
}
</style>
