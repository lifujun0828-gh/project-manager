<template>
  <div class="archive-container">
    <el-card shadow="never">
      <el-alert v-if="lowStockCount > 0" :title="`${lowStockCount} 种材料库存低于预警，请及时补货！`" type="warning" show-icon :closable="false" style="margin-bottom: 12px" />
      <el-form :inline="true" :model="queryParams" size="small">
        <el-form-item label="材料名称">
          <el-input v-model="queryParams.materialName" placeholder="请输入" clearable style="width: 160px" />
        </el-form-item>
        <el-form-item label="材料分类">
          <el-tree-select v-model="queryParams.categoryId" :data="categoryTree" :props="{ label: 'categoryName', value: 'id', children: 'children' }" check-strictly clearable placeholder="请选择" style="width: 170px" />
        </el-form-item>
        <el-form-item label="材料编码">
          <el-input v-model="queryParams.materialCode" placeholder="请输入" clearable style="width: 160px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">搜索</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never" style="margin-top: 12px">
      <div class="table-operations">
        <el-button type="primary" size="small" @click="handleAdd">新增材料</el-button>
        <el-button size="small" @click="handleExport">导出Excel</el-button>
      </div>

      <el-table v-loading="loading" :data="tableData" border row-key="id">
        <el-table-column prop="materialName" label="材料名称" min-width="150" show-overflow-tooltip>
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleViewDetail(row)">{{ row.materialName }}</el-button>
          </template>
        </el-table-column>
        <el-table-column prop="materialCode" label="材料编码" width="130" show-overflow-tooltip />
        <el-table-column label="所属分类" width="110" show-overflow-tooltip>
          <template #default="{ row }">{{ getCatName(row.categoryId) }}</template>
        </el-table-column>
        <el-table-column prop="specification" label="规格型号" width="120" show-overflow-tooltip />
        <el-table-column prop="unit" label="单位" width="70" align="center" />
        <el-table-column label="单价(元)" width="110" align="right">
          <template #default="{ row }">{{ (row.unitPrice || 0).toFixed(2) }}</template>
        </el-table-column>
        <el-table-column label="当前库存" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="row.currentStock <= row.warnQuantity ? 'danger' : 'success'" size="small">{{ row.currentStock }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="minStock" label="最低库存" width="90" align="center" />
        <el-table-column prop="warnQuantity" label="预警数量" width="90" align="center" />
        <el-table-column label="状态" width="70" align="center">
          <template #default="{ row }"><el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">{{ row.status === 1 ? '启用' : '停用' }}</el-tag></template>
        </el-table-column>
        <el-table-column label="操作" width="320" fixed="right" align="center">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleViewDetail(row)">详情</el-button>
            <el-button link type="primary" size="small" @click="handleInbound(row)">入库</el-button>
            <el-button link type="warning" size="small" @click="handleOutbound(row)">出库</el-button>
            <el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <Pagination :total="total" :page="queryParams.page" :limit="queryParams.size" @pagination="handlePagination" />
    </el-card>

    <!-- Add/Edit Dialog -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px" :close-on-click-modal="false" @closed="handleDialogClosed">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px" size="small">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="材料名称" prop="materialName">
              <el-input v-model="form.materialName" placeholder="请输入" maxlength="50" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="材料编码" prop="materialCode">
              <el-input v-model="form.materialCode" placeholder="请输入" maxlength="30" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="材料分类" prop="categoryId">
              <el-tree-select v-model="form.categoryId" :data="categoryTree" :props="{ label: 'categoryName', value: 'id', children: 'children' }" check-strictly clearable placeholder="请选择" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="规格型号">
              <el-input v-model="form.specification" placeholder="请输入" maxlength="50" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="单位">
              <el-select v-model="form.unit" placeholder="选择" clearable style="width:100%">
                <el-option v-for="u in units" :key="u" :label="u" :value="u" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="单价(元)">
              <el-input-number v-model="form.unitPrice" :min="0" :precision="2" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="当前库存">
              <el-input-number v-model="form.currentStock" :min="0" :precision="2" style="width:100%" :disabled="!!form.id" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="最低库存">
              <el-input-number v-model="form.minStock" :min="0" :precision="2" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="预警数量">
              <el-input-number v-model="form.warnQuantity" :min="0" :precision="2" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="状态">
              <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="启用" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="请输入备注" maxlength="200" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button size="small" @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" size="small" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- Detail Drawer -->
    <el-drawer v-model="detailVisible" :title="detailMaterial?.materialName || '材料详情'" size="700px" :close-on-click-modal="true">
      <template v-if="detailMaterial">
        <el-descriptions :column="2" border size="small" style="margin-bottom: 16px">
          <el-descriptions-item label="材料名称">{{ detailMaterial.materialName }}</el-descriptions-item>
          <el-descriptions-item label="材料编码">{{ detailMaterial.materialCode }}</el-descriptions-item>
          <el-descriptions-item label="所属分类">{{ getCatName(detailMaterial.categoryId) }}</el-descriptions-item>
          <el-descriptions-item label="规格型号">{{ detailMaterial.specification }}</el-descriptions-item>
          <el-descriptions-item label="单位">{{ detailMaterial.unit }}</el-descriptions-item>
          <el-descriptions-item label="单价">¥{{ (detailMaterial.unitPrice || 0).toFixed(2) }}</el-descriptions-item>
          <el-descriptions-item label="当前库存">
            <el-tag :type="detailMaterial.currentStock <= detailMaterial.warnQuantity ? 'danger' : 'success'">{{ detailMaterial.currentStock }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="最低/预警">{{ detailMaterial.minStock }} / {{ detailMaterial.warnQuantity }}</el-descriptions-item>
          <el-descriptions-item label="状态">{{ detailMaterial.status === 1 ? '启用' : '停用' }}</el-descriptions-item>
          <el-descriptions-item label="备注">{{ detailMaterial.remark || '-' }}</el-descriptions-item>
        </el-descriptions>

        <el-tabs v-model="activeTab" type="card">
          <el-tab-pane label="入库记录" name="inbound">
            <el-table :data="relatedInbound" size="small" max-height="260">
              <el-table-column prop="inboundNo" label="单号" width="130" />
              <el-table-column prop="quantity" label="数量" width="80" />
              <el-table-column prop="supplier" label="供应商" min-width="120" show-overflow-tooltip />
              <el-table-column prop="warehouse" label="仓库" width="90" />
              <el-table-column prop="inboundDate" label="日期" width="110" />
            </el-table>
          </el-tab-pane>
          <el-tab-pane label="出库记录" name="outbound">
            <el-table :data="relatedOutbound" size="small" max-height="260">
              <el-table-column prop="outboundNo" label="单号" width="130" />
              <el-table-column prop="quantity" label="数量" width="80" />
              <el-table-column prop="recipientName" label="领用人" width="90" />
              <el-table-column prop="usageField" label="用途" min-width="130" show-overflow-tooltip />
              <el-table-column prop="outboundDate" label="日期" width="110" />
            </el-table>
          </el-tab-pane>
          <el-tab-pane label="采购记录" name="purchase">
            <el-table :data="relatedPurchase" size="small" max-height="260">
              <el-table-column prop="orderNo" label="单号" width="130" />
              <el-table-column prop="quantity" label="数量" width="80" />
              <el-table-column prop="supplier" label="供应商" min-width="120" show-overflow-tooltip />
              <el-table-column prop="orderDate" label="日期" width="110" />
              <el-table-column label="状态" width="80">
                <template #default="{ row }">{{ getStatusLabel(row.status) }}</template>
              </el-table-column>
            </el-table>
          </el-tab-pane>
        </el-tabs>
      </template>
    </el-drawer>

    <!-- Inbound Dialog -->
    <el-dialog v-model="inboundVisible" title="快速入库" width="460px" :close-on-click-modal="false">
      <el-form ref="inboundFormRef" :model="inboundForm" :rules="inboundRules" label-width="90px" size="small">
        <el-form-item label="材料"><el-input :model-value="currentMaterial?.materialName" disabled /></el-form-item>
        <el-form-item label="入库数量" prop="quantity"><el-input-number v-model="inboundForm.quantity" :min="0.01" :precision="2" style="width:100%" /></el-form-item>
        <el-form-item label="单价"><el-input-number v-model="inboundForm.unitPrice" :min="0" :precision="2" style="width:100%" /></el-form-item>
        <el-form-item label="供应商">
          <el-select v-model="inboundForm.supplier" placeholder="选择供应商" filterable clearable style="width:100%">
            <el-option v-for="s in supplierList" :key="s.id" :label="s.supplierName" :value="s.supplierName" />
          </el-select>
        </el-form-item>
        <el-form-item label="仓库">
          <el-select v-model="inboundForm.warehouse" placeholder="选择仓库" filterable clearable style="width:100%">
            <el-option v-for="w in warehouseList" :key="w.id" :label="w.warehouseName" :value="w.warehouseName" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期" prop="inboundDate"><el-date-picker v-model="inboundForm.inboundDate" type="date" style="width:100%" value-format="YYYY-MM-DD" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="inboundForm.remark" type="textarea" :rows="2" maxlength="200" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button size="small" @click="inboundVisible = false">取消</el-button>
        <el-button type="primary" size="small" :loading="submitting" @click="handleInboundSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- Outbound Dialog -->
    <el-dialog v-model="outboundVisible" title="快速出库" width="460px" :close-on-click-modal="false">
      <el-form ref="outboundFormRef" :model="outboundForm" :rules="outboundRules" label-width="90px" size="small">
        <el-form-item label="材料"><el-input :model-value="currentMaterial?.materialName" disabled /></el-form-item>
        <el-form-item label="当前库存"><el-input :model-value="currentMaterial?.currentStock" disabled /></el-form-item>
        <el-form-item label="出库数量" prop="quantity"><el-input-number v-model="outboundForm.quantity" :min="0.01" :max="currentMaterial?.currentStock||0" :precision="2" style="width:100%" /></el-form-item>
        <el-form-item label="领用人" prop="recipientName"><el-input v-model="outboundForm.recipientName" maxlength="30" /></el-form-item>
        <el-form-item label="用途"><el-input v-model="outboundForm.usage" type="textarea" :rows="2" maxlength="200" /></el-form-item>
        <el-form-item label="日期" prop="outboundDate"><el-date-picker v-model="outboundForm.outboundDate" type="date" style="width:100%" value-format="YYYY-MM-DD" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="outboundForm.remark" type="textarea" :rows="2" maxlength="200" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button size="small" @click="outboundVisible = false">取消</el-button>
        <el-button type="primary" size="small" :loading="submitting" @click="handleOutboundSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import Pagination from '@/components/Pagination.vue'
import { getMaterialList, getMaterial, addMaterial, updateMaterial, deleteMaterial, getCategoryTree, addInbound, getInboundList, addOutbound, getOutboundList, getPurchaseOrderList } from '@/api/material'
import request from '@/utils/request'

const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const detailVisible = ref(false)
const inboundVisible = ref(false)
const outboundVisible = ref(false)
const dialogTitle = ref('新增材料')
const formRef = ref(null)
const inboundFormRef = ref(null)
const outboundFormRef = ref(null)
const tableData = ref([])
const total = ref(0)
const categoryTree = ref([])
const supplierList = ref([])
const warehouseList = ref([])
const currentMaterial = ref(null)
const detailMaterial = ref(null)
const activeTab = ref('inbound')
const relatedInbound = ref([])
const relatedOutbound = ref([])
const relatedPurchase = ref([])

const units = ['吨','千克','立方米','平方米','米','个','套','台','根','张','桶','袋']

const queryParams = reactive({ page: 1, size: 10, materialName: '', categoryId: null, materialCode: '' })
const form = reactive({ id: null, materialName: '', materialCode: '', categoryId: null, specification: '', unit: '', unitPrice: null, currentStock: 0, minStock: null, warnQuantity: null, status: 1, remark: '' })
const inboundForm = reactive({ materialId: null, quantity: null, unitPrice: null, supplier: '', warehouse: '', inboundDate: '', remark: '' })
const outboundForm = reactive({ materialId: null, quantity: null, recipientName: '', usage: '', outboundDate: '', remark: '' })

const rules = { materialName: [{ required: true, message: '请输入材料名称', trigger: 'blur' }], categoryId: [{ required: true, message: '请选择材料分类', trigger: 'change' }] }
const inboundRules = { quantity: [{ required: true, message: '请输入入库数量', trigger: 'blur' }], inboundDate: [{ required: true, message: '请选择入库日期', trigger: 'change' }] }
const outboundRules = { quantity: [{ required: true, message: '请输入出库数量', trigger: 'blur' }], recipientName: [{ required: true, message: '请输入领用人', trigger: 'blur' }], outboundDate: [{ required: true, message: '请选择出库日期', trigger: 'change' }] }

const lowStockCount = computed(() => tableData.value.filter(i => i.currentStock <= i.warnQuantity).length)

function getStatusLabel(s) { return ['待审批','已审批','已驳回','已完成'][s] || s }

function loadCategoryTree() { getCategoryTree().then(res => { if (res.code === 200) categoryTree.value = res.data || [] }) }

function findCatName(tree, id) {
  for (const node of tree) {
    if (node.id === id) return node.categoryName
    if (node.children) {
      const found = findCatName(node.children, id)
      if (found) return found
    }
  }
  return ''
}

function getCatName(id) {
  if (!id) return ''
  return findCatName(categoryTree.value, id) || id
}

async function loadTableData() {
  loading.value = true
  try {
    const params = { page: queryParams.page, size: queryParams.size }
    if (queryParams.materialName) params.materialName = queryParams.materialName
    if (queryParams.categoryId) params.categoryId = queryParams.categoryId
    if (queryParams.materialCode) params.materialCode = queryParams.materialCode
    const res = await getMaterialList(params)
    if (res.code === 200) { tableData.value = res.data.records || []; total.value = res.data.total || 0 }
  } finally { loading.value = false }
}

function handleQuery() { queryParams.page = 1; loadTableData() }
function resetQuery() { queryParams.materialName = ''; queryParams.categoryId = null; queryParams.materialCode = ''; handleQuery() }
function handlePagination({ page, limit }) { queryParams.page = page; queryParams.size = limit; loadTableData() }

function resetForm() { Object.assign(form, { id: null, materialName: '', materialCode: '', categoryId: null, specification: '', unit: '', unitPrice: null, currentStock: 0, minStock: null, warnQuantity: null, status: 1, remark: '' }) }
function handleAdd() { dialogTitle.value = '新增材料'; resetForm(); dialogVisible.value = true }

async function handleEdit(row) {
  dialogTitle.value = '编辑材料'
  const res = await getMaterial(row.id)
  if (res.code === 200) {
    const d = res.data
    Object.assign(form, { id: d.id, materialName: d.materialName||'', materialCode: d.materialCode||'', categoryId: d.categoryId||null, specification: d.specification||'', unit: d.unit||'', unitPrice: d.unitPrice||null, currentStock: d.currentStock||0, minStock: d.minStock||null, warnQuantity: d.warnQuantity||null, status: d.status??1, remark: d.remark||'' })
    dialogVisible.value = true
  }
}

function handleDialogClosed() { formRef.value?.resetFields() }

async function handleSubmit() {
  if (!formRef.value) return
  try { await formRef.value.validate() } catch { return }
  submitting.value = true
  try {
    const data = { ...form }
    const res = data.id ? await updateMaterial(data) : await addMaterial(data)
    if (res.code === 200) { ElMessage.success(data.id ? '更新成功' : '新增成功'); dialogVisible.value = false; loadTableData() }
  } finally { submitting.value = false }
}

function handleDelete(row) {
  ElMessageBox.confirm('确认删除该材料吗？', '提示', { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }).then(async () => {
    const res = await deleteMaterial(row.id)
    if (res.code === 200) { ElMessage.success('删除成功'); loadTableData() }
  }).catch(() => {})
}

async function handleViewDetail(row) {
  detailMaterial.value = row
  detailVisible.value = true
  activeTab.value = 'inbound'
  try {
    const [ir, or_, pr] = await Promise.all([
      getInboundList({ page: 1, size: 50, materialId: row.id }),
      getOutboundList({ page: 1, size: 50, materialId: row.id }),
      getPurchaseOrderList({ page: 1, size: 50, materialId: row.id })
    ])
    relatedInbound.value = ir.code === 200 ? (ir.data.records || []) : []
    relatedOutbound.value = or_.code === 200 ? (or_.data.records || []) : []
    relatedPurchase.value = pr.code === 200 ? (pr.data.records || []) : []
  } catch { relatedInbound.value = []; relatedOutbound.value = []; relatedPurchase.value = [] }
}

function handleInbound(row) {
  currentMaterial.value = row
  inboundForm.materialId = row.id; inboundForm.quantity = null; inboundForm.unitPrice = row.unitPrice || null
  inboundForm.supplier = ''; inboundForm.warehouse = ''; inboundForm.inboundDate = ''; inboundForm.remark = ''
  inboundVisible.value = true
}

async function handleInboundSubmit() {
  if (!inboundFormRef.value) return
  try { await inboundFormRef.value.validate() } catch { return }
  submitting.value = true
  try {
    const res = await addInbound({ ...inboundForm })
    if (res.code === 200) { ElMessage.success('入库成功'); inboundVisible.value = false; loadTableData() }
  } finally { submitting.value = false }
}

async function handleOutbound(row) {
  try {
    const res = await getMaterial(row.id)
    if (res.code === 200) currentMaterial.value = res.data
    else currentMaterial.value = row
  } catch { currentMaterial.value = row }
  outboundForm.materialId = row.id; outboundForm.quantity = null; outboundForm.recipientName = ''; outboundForm.usage = ''; outboundForm.outboundDate = ''; outboundForm.remark = ''
  outboundVisible.value = true
}

async function handleOutboundSubmit() {
  if (!outboundFormRef.value) return
  try { await outboundFormRef.value.validate() } catch { return }
  const qty = Number(outboundForm.quantity) || 0
  if (qty <= 0) { ElMessage.error('请输入有效的出库数量'); return }
  const stock = Number(currentMaterial.value?.currentStock) || 0
  if (qty > stock) { ElMessage.error(`出库数量(${qty})不能超过当前库存(${stock})`); return }
  submitting.value = true
  try {
    const res = await addOutbound({ ...outboundForm, quantity: qty, projectId: outboundForm.projectId || currentMaterial.value?.projectId || null })
    if (res.code === 200) { ElMessage.success('出库成功'); outboundVisible.value = false; loadTableData() }
  } finally { submitting.value = false }
}

function handleExport() {
  const headers = ['材料名称','材料编码','分类','规格','单位','单价','库存','最低库存','预警数量','状态']
  const rows = tableData.value.map(r => [r.materialName,r.materialCode,r.categoryName,r.specification,r.unit,r.unitPrice,r.currentStock,r.minStock,r.warnQuantity,r.status===1?'启用':'停用'])
  let csv = '\uFEFF' + headers.join(',') + '\n' + rows.map(r => r.map(c => '"' + (c ?? '') + '"').join(',')).join('\n')
  const blob = new Blob([csv], { type: 'text/csv;charset=utf-8' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a'); a.href = url; a.download = `材料档案_${new Date().toISOString().slice(0,10)}.csv`; a.click()
  URL.revokeObjectURL(url); ElMessage.success('导出成功')
}

onMounted(() => {
  loadCategoryTree(); loadTableData()
  request({ url: '/biz/supplier/list' }).then(r => { if (r.code === 200) supplierList.value = r.data || [] })
  request({ url: '/biz/warehouse/list' }).then(r => { if (r.code === 200) warehouseList.value = r.data || [] })
})
</script>

<style scoped>
.archive-container { padding: 0; }
.table-operations { margin-bottom: 12px; display: flex; gap: 8px; }
</style>
