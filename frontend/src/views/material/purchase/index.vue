<template>
  <div class="purchase-container">
    <el-card shadow="never">
      <el-form :inline="true" :model="queryParams" size="small">
        <el-form-item label="采购单号">
          <el-input v-model="queryParams.orderNo" placeholder="请输入采购单号" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item label="项目">
          <el-select v-model="queryParams.projectId" placeholder="请选择项目" clearable filterable style="width: 180px">
            <el-option v-for="p in projectList" :key="p.id" :label="p.name" :value="p.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择" clearable style="width: 120px">
            <el-option label="待审批" value="待审批" />
            <el-option label="已审批" value="已审批" />
            <el-option label="已驳回" value="已驳回" />
            <el-option label="已完成" value="已完成" />
          </el-select>
        </el-form-item>
        <el-form-item label="采购日期">
          <el-date-picker
            v-model="dateRange"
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
        <el-button type="primary" size="small" @click="handleAdd">新增采购</el-button>
      </div>

      <el-table v-loading="loading" :data="tableData" border>
        <el-table-column prop="orderNo" label="采购单号" min-width="150" show-overflow-tooltip />
        <el-table-column label="材料名称" min-width="140" show-overflow-tooltip>
          <template #default="{ row }">{{ getMatName(row.materialId) }}</template>
        </el-table-column>
        <el-table-column label="项目名称" min-width="140" show-overflow-tooltip >
          <template #default="{ row }">{{ getProjName(row.projectId) }}</template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量" width="100" align="center" />
        <el-table-column prop="unitPrice" label="单价(元)" width="120" align="right">
          <template #default="{ row }">
            {{ (row.unitPrice || 0).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 }) }}
          </template>
        </el-table-column>
        <el-table-column prop="totalAmount" label="总金额(元)" width="140" align="right">
          <template #default="{ row }">
            {{ (row.totalAmount || 0).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 }) }}
          </template>
        </el-table-column>
        <el-table-column prop="supplier" label="供应商" min-width="120" show-overflow-tooltip />
        <el-table-column prop="orderDate" label="采购日期" width="120" align="center" />
        <el-table-column prop="expectedDate" label="预计到货" width="120" align="center" />
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="purchaseStatusTag(row.status)" size="small">{{ purchaseStatusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="420" fixed="right" align="center">
          <template #default="{ row }">
            <el-button v-if="row.status==='待审批'||row.status===0" link type="primary" size="small" @click="handleSubmitWF(row)">提交</el-button>
            <el-button v-if="row.status===1" link type="warning" size="small" @click="handleRecall(row)">撤回</el-button>
            <el-button v-if="row.status==='待审批'||row.status===0" link type="success" size="small" @click="handleApprove(row)">审批</el-button>
            <el-button v-if="row.status==='待审批'||row.status===0" link type="danger" size="small" @click="handleReject(row)">驳回</el-button>
            <el-button link type="info" size="small" @click="handleViewFlow(row)">流程</el-button>
            <el-button link type="primary" size="small" :disabled="row.status===1||row.status===2||row.status==='已审批'" @click="handleEdit(row)">编辑</el-button>
            <el-button v-if="row.status==='已审批'||row.status===2" link type="success" size="small" @click="handleComplete(row)">完成</el-button>
            <el-button link type="danger" size="small" :disabled="row.status===1||row.status===2||row.status==='已审批'" @click="handleDelete(row)">删除</el-button>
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
      width="650px"
      :close-on-click-modal="false"
      @closed="handleDialogClosed"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" size="small">
        <el-form-item label="材料" prop="materialId">
          <el-select v-model="form.materialId" placeholder="请选择材料" clearable filterable style="width: 100%" :disabled="isView">
            <el-option v-for="m in materialList" :key="m.id" :label="m.materialName" :value="m.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="项目" prop="projectId">
          <el-select v-model="form.projectId" placeholder="请选择项目" clearable filterable style="width: 100%" :disabled="isView">
            <el-option v-for="p in projectList" :key="p.id" :label="p.name" :value="p.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="数量" prop="quantity">
          <el-input-number v-model="form.quantity" :min="0" :precision="2" style="width: 100%" :disabled="isView" />
        </el-form-item>
        <el-form-item label="单价(元)" prop="unitPrice">
          <el-input-number v-model="form.unitPrice" :min="0" :precision="2" style="width: 100%" :disabled="isView" />
        </el-form-item>
        <el-form-item label="总金额(元)" prop="totalAmount">
          <el-input-number v-model="form.totalAmount" :min="0" :precision="2" style="width: 100%" :disabled="isView" />
        </el-form-item>
        <el-form-item label="供应商" prop="supplier">
          <el-select v-model="form.supplier" placeholder="选择供应商" clearable filterable style="width:100%" :disabled="isView"><el-option v-for="s in supplierList" :key="s.id" :label="s.supplierName" :value="s.supplierName"/></el-select>
        </el-form-item>
        <el-form-item label="采购日期" prop="orderDate">
          <el-date-picker v-model="form.orderDate" type="date" placeholder="请选择" style="width: 100%" value-format="YYYY-MM-DD" :disabled="isView" />
        </el-form-item>
        <el-form-item label="预计到货" prop="expectedDate">
          <el-date-picker v-model="form.expectedDate" type="date" placeholder="请选择" style="width: 100%" value-format="YYYY-MM-DD" :disabled="isView" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="请输入备注" maxlength="200" :disabled="isView" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button size="small" @click="dialogVisible = false">取消</el-button>
        <el-button v-if="!isView" type="primary" size="small" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="flowVisible" title="审批流程" width="700px">
      <template v-if="flowData">
        <el-steps :active="flowData.currentNode||0" align-center finish-status="success" process-status="process">
          <el-step v-for="(n,i) in (flowData.nodes||[])" :key="i" :title="n.nodeName" :description="i<(flowData.currentNode||0)?'已完成':i===(flowData.currentNode||0)?'审批中':'待审批'"/>
        </el-steps>
        <el-descriptions :column="2" border size="small" style="margin-top:16px">
          <el-descriptions-item label="申请人">{{flowData.applicantName||'-'}}</el-descriptions-item>
          <el-descriptions-item label="当前审批人">{{flowData.approverName||'-'}}</el-descriptions-item>
          <el-descriptions-item label="申请时间">{{flowData.applyDate||'-'}}</el-descriptions-item>
          <el-descriptions-item label="审批意见">{{flowData.approveComment||'-'}}</el-descriptions-item>
          <el-descriptions-item label="在手时长">{{flowData.durationHours!=null?flowData.durationHours+'小时':'-'}}</el-descriptions-item>
          <el-descriptions-item label="审批状态">{{flowData.status===1?'已通过':flowData.status===2?'已驳回':flowData.status===3?'已撤销':'审批中'}}</el-descriptions-item>
        </el-descriptions>
        <el-divider>审批历史</el-divider>
        <el-timeline v-if="flowData.history&&flowData.history.length">
          <el-timeline-item v-for="h in flowData.history" :key="h.id" :timestamp="h.approveTime||h.applyDate" placement="top" :type="h.approveResult===1?'success':h.approveResult===2?'danger':'primary'">
            <p>{{h.applicantName}} 提交审批</p>
            <p v-if="h.approveComment">审批意见: {{h.approveComment}}</p>
            <p v-if="h.approverName">审批人: {{h.approverName}}</p>
          </el-timeline-item>
        </el-timeline>
      </template>
      <template #footer><el-button @click="flowVisible=false">关闭</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import Pagination from '@/components/Pagination.vue'
import request from '@/utils/request'
import {
  listPurchaseOrder, getPurchaseOrder, addPurchaseOrder, updatePurchaseOrder,
  deletePurchaseOrder, approvePurchaseOrder, listMaterial
} from '@/api/material'
import { listProject } from '@/api/project'
import { getDictLabel } from '@/utils/dict'

const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增采购')
const isView = ref(false)
const formRef = ref(null)
const tableData = ref([])
const total = ref(0)
const projectList = ref([])
const materialList = ref([])
const supplierList = ref([])
const dateRange = ref([])
const flowVisible = ref(false)
const flowData = ref(null)

const queryParams = reactive({
  page: 1,
  size: 10,
  orderNo: '',
  projectId: null,
  status: ''
})

const form = reactive({
  id: null,
  materialId: null,
  projectId: null,
  quantity: null,
  unitPrice: null,
  totalAmount: null,
  supplier: '',
  orderDate: '',
  expectedDate: '',
  remark: ''
})

const rules = {
  materialId: [{ required: true, message: '请选择材料', trigger: 'change' }],
  quantity: [{ required: true, message: '请输入数量', trigger: 'blur' }]
}

function purchaseStatusLabel(status) {
  const map = { 0: '待审批', 1: '已审批', 2: '已驳回', 3: '已完成' }
  return map[status] || status || '未知'
}

function purchaseStatusTag(status) {
  const map = { 0: 'warning', 1: 'success', 2: 'danger', 3: 'info' }
  return map[status] || 'info'
}

const statusTagType = (status) => {
  const map = { '待审批': 'warning', '已审批': 'success', '已驳回': 'danger', '已完成': 'info' }
  return map[status] || 'info'
}

watch([() => form.quantity, () => form.unitPrice], ([q, p]) => {
  if (q && p) {
    form.totalAmount = Math.round(q * p * 100) / 100
  }
})

function getProjName(id) { const p = projectList.value.find(i => i.id === id); return p ? p.name : '' }

function loadProjectList() {
  listProject({ page: 1, size: 9999 }).then(res => {
    if (res.code === 200) { projectList.value = res.data.records || res.data || [] }
  })
}

function loadMaterialList() {
  listMaterial({ page: 1, size: 9999 }).then(res => {
    if (res.code === 200) { materialList.value = res.data.records || res.data || [] }
  })
}

function getMatName(id) {
  if (!id) return ''
  const m = materialList.value.find(i => i.id === id)
  return m ? m.materialName : id
}

function loadTableData() {
  loading.value = true
  const params = { page: queryParams.page, size: queryParams.size }
  if (queryParams.orderNo) params.orderNo = queryParams.orderNo
  if (queryParams.projectId) params.projectId = queryParams.projectId
  if (queryParams.status) params.status = queryParams.status
  if (dateRange.value?.length === 2) {
    params.startDate = dateRange.value[0]
    params.endDate = dateRange.value[1]
  }
  params.page = queryParams.page
  params.size = queryParams.size

  listPurchaseOrder(params).then(res => {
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
  queryParams.orderNo = ''
  queryParams.projectId = null
  queryParams.status = ''
  dateRange.value = []
  handleQuery()
}

function handlePagination({ page, limit }) {
  queryParams.page = page
  queryParams.size = limit
  loadTableData()
}

function resetForm() {
  form.id = null
  form.materialId = null
  form.projectId = null
  form.quantity = null
  form.unitPrice = null
  form.totalAmount = null
  form.supplier = ''
  form.orderDate = ''
  form.expectedDate = ''
  form.remark = ''
}

function handleAdd() {
  dialogTitle.value = '新增采购'
  isView.value = false
  resetForm()
  dialogVisible.value = true
}

function handleEdit(row) {
  dialogTitle.value = '编辑采购'
  isView.value = false
  getPurchaseOrder(row.id).then(res => {
    if (res.code === 200) {
      const data = res.data
      form.id = data.id
      form.materialId = data.materialId || null
      form.projectId = data.projectId || null
      form.quantity = data.quantity || null
      form.unitPrice = data.unitPrice || null
      form.totalAmount = data.totalAmount || null
      form.supplier = data.supplier || ''
      form.orderDate = data.orderDate || ''
      form.expectedDate = data.expectedDate || ''
      form.remark = data.remark || ''
      dialogVisible.value = true
    }
  })
}

function handleView(row) {
  dialogTitle.value = '查看采购'
  isView.value = true
  getPurchaseOrder(row.id).then(res => {
    if (res.code === 200) {
      const data = res.data
      form.id = data.id
      form.materialId = data.materialId || null
      form.projectId = data.projectId || null
      form.quantity = data.quantity || null
      form.unitPrice = data.unitPrice || null
      form.totalAmount = data.totalAmount || null
      form.supplier = data.supplier || ''
      form.orderDate = data.orderDate || ''
      form.expectedDate = data.expectedDate || ''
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
    const apiCall = data.id ? updatePurchaseOrder : addPurchaseOrder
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
  ElMessageBox.confirm('确认删除该采购单吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    deletePurchaseOrder(row.id).then(res => {
      if (res.code === 200) {
        ElMessage.success('删除成功')
        loadTableData()
      }
    })
  }).catch(() => {})
}

function handleApprove(row) {
  ElMessageBox.prompt('请输入审批意见', '审批通过', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputPlaceholder: '审批意见(选填)'
  }).then(({ value }) => {
    const data = { comment: value || '' }
    approvePurchaseOrder(row.id, data).then(res => {
      if (res.code === 200) {
        ElMessage.success('审批通过')
        loadTableData()
      }
    })
  }).catch(() => {})
}

function handleReject(row) {
  ElMessageBox.prompt('请输入驳回原因', '驳回', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputPlaceholder: '驳回原因(必填)',
    inputValidator: (val) => {
      if (!val || !val.trim()) return '驳回原因不能为空'
      return true
    }
  }).then(({ value }) => {
    rejectPurchaseOrder(row.id).then(res => {
      if (res.code === 200) {
        ElMessage.success('已驳回')
        loadTableData()
      }
    })
  }).catch(() => {})
}

function handleComplete(row) {
  ElMessageBox.confirm('确认将该采购单标记为已完成吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  }).then(() => {
    updatePurchaseOrder({ id: row.id, status: '已完成' }).then(res => {
      if (res.code === 200) {
        ElMessage.success('已完成')
        loadTableData()
      }
    })
    }).catch(() => {})
}

async function handleSubmitWF(row){try{const r=await request({url:'/workflow/submit',method:'post',data:{docType:'purchase',docId:row.id}});if(r.code===200){ElMessage.success('已提交');loadTableData()}else{ElMessage.warning(r.message||'提交失败')}}catch(e){ElMessage.error('提交失败')}}
async function handleRecall(row){try{const r=await request({url:'/workflow/recall',method:'post',data:{docType:'purchase',docId:row.id}});if(r.code===200){ElMessage.success('已撤回');loadTableData()}else{ElMessage.warning(r.message||'撤回失败')}}catch(e){ElMessage.error('撤回失败')}}
async function handleViewFlow(row){try{const r=await request({url:'/workflow/progress/purchase/'+row.id});if(r.code===200){flowData.value=r.data;flowVisible.value=true}}catch(e){ElMessage.error('查询失败')}}

onMounted(() => {
  loadProjectList()
  loadMaterialList()
  loadTableData()
  request({url:'/biz/supplier/list'}).then(r=>{if(r.code===200)supplierList.value=r.data||[]})
})
</script>

<style scoped>
.purchase-container {
  padding: 0;
}
.table-operations {
  margin-bottom: 12px;
}
</style>
