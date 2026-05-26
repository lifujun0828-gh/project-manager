<template>
  <div class="flow-container">
    <el-card shadow="never">
      <el-form :inline="true" :model="queryParams" size="small">
        <el-form-item label="流程名称">
          <el-input v-model="queryParams.flowName" placeholder="请输入流程名称" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">搜索</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never" style="margin-top: 12px">
      <div class="table-operations">
        <el-button type="primary" size="small" @click="handleAdd">新增流程</el-button>
      </div>

      <el-table v-loading="loading" :data="tableData" row-key="id">
        <el-table-column prop="flowName" label="流程名称" min-width="140" show-overflow-tooltip />
        <el-table-column prop="flowCode" label="流程编码" width="140" show-overflow-tooltip />
        <el-table-column prop="module" label="模块" width="100">
          <template #default="{ row }">
            <el-tag :type="moduleType(row.module)" size="small">{{ getDictLabel('business_type', row.module) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="160" show-overflow-tooltip />
        <el-table-column prop="createTime" label="创建时间" min-width="160" show-overflow-tooltip />
        <el-table-column label="操作" width="260" fixed="right" align="center">
          <template #default="{ row }"><el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="success" size="small" @click="openNodeDialog(row)">节点管理</el-button>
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="550px" :close-on-click-modal="false" @closed="handleDialogClosed">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px" size="small">
        <el-form-item label="流程名称" prop="flowName">
          <el-input v-model="form.flowName" placeholder="请输入流程名称" maxlength="100" />
        </el-form-item>
        <el-form-item label="流程编码" prop="flowCode">
          <el-input v-model="form.flowCode" placeholder="请输入流程编码" maxlength="50" />
        </el-form-item>
        <el-form-item label="所属模块" prop="module">
          <el-select v-model="form.module" placeholder="请选择模块" style="width: 100%">
            <el-option v-for="bt in bizTypeOptions" :key="bt.value" :label="bt.label" :value="bt.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="启用" inactive-text="停用" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="请输入备注" maxlength="200" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button size="small" @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" size="small" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="nodeDialogVisible" :title="'节点配置 - ' + currentNodeFlow?.flowName" width="700px" :close-on-click-modal="false">
      <div style="margin-bottom:12px">
        <el-button type="primary" size="small" @click="handleAddNode">新增节点</el-button>
      </div>
      <el-table :data="nodeList" border size="small" row-key="id">
        <el-table-column prop="nodeOrder" label="顺序" width="60" align="center" />
        <el-table-column prop="nodeName" label="节点名称" min-width="140" />
        <el-table-column label="审批角色" width="120">
          <template #default="{ row }">{{ getRoleName(row.approverRoleId) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="120" align="center">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleEditNode(row)">编辑</el-button>
            <el-button link type="danger" size="small" @click="handleDeleteNode(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="nodeList.length === 0" description="暂无节点，请添加" :image-size="60" />
      <template #footer>
        <el-button size="small" @click="nodeDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="nodeFormVisible" :title="nodeFormTitle" width="500px" :close-on-click-modal="false">
      <el-form ref="nodeFormRef" :model="nodeForm" :rules="nodeRules" label-width="90px" size="small">
        <el-form-item label="节点名称" prop="nodeName">
          <el-input v-model="nodeForm.nodeName" placeholder="如：项目经理审批" maxlength="50" />
        </el-form-item>
        <el-form-item label="排序号" prop="nodeOrder">
          <el-input-number v-model="nodeForm.nodeOrder" :min="1" :max="99" />
        </el-form-item>
        <el-form-item label="审批角色" prop="approverRoleId">
          <el-select v-model="nodeForm.approverRoleId" placeholder="请选择审批角色" style="width:100%">
            <el-option v-for="r in roleList" :key="r.id" :label="r.roleName" :value="r.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button size="small" @click="nodeFormVisible = false">取消</el-button>
        <el-button type="primary" size="small" :loading="submitting" @click="handleNodeSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import Pagination from '@/components/Pagination.vue'
import { getFlowList, addFlow, updateFlow, deleteFlow, getFlowNodes, addFlowNode, updateFlowNode, deleteFlowNode } from '@/api/approval'
import { getDictLabel, getDictOptions } from '@/utils/dict'
import { listRole } from '@/api/system'

const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增流程')
const formRef = ref(null)
const tableData = ref([])
const total = ref(0)

const nodeDialogVisible = ref(false)
const nodeFormVisible = ref(false)
const nodeFormTitle = ref('新增节点')
const nodeFormRef = ref(null)
const currentNodeFlow = ref(null)
const nodeList = ref([])

const bizTypeOptions = ref([])
const roleList = ref([])

const queryParams = reactive({
  page: 1,
  size: 10,
  flowName: ''
})

const form = reactive({
  id: null,
  flowName: '',
  flowCode: '',
  module: '',
  status: 1,
  remark: ''
})

const rules = {
  flowName: [{ required: true, message: '请输入流程名称', trigger: 'blur' }],
  flowCode: [{ required: true, message: '请输入流程编码', trigger: 'blur' }],
  module: [{ required: true, message: '请选择模块', trigger: 'change' }]
}

const nodeForm = reactive({
  id: null,
  flowId: null,
  nodeName: '',
  nodeOrder: 1,
  approverRoleId: null
})

const nodeRules = {
  nodeName: [{ required: true, message: '请输入节点名称', trigger: 'blur' }],
  nodeOrder: [{ required: true, message: '请输入排序号', trigger: 'blur' }]
}

function moduleType(module) {
  const map = { '立项': 'primary', '进度': 'success', '采购': 'warning', '请假': 'info', '合同': 'danger' }
  return map[module] || 'info'
}

function loadTableData() {
  loading.value = true
  const params = { page: queryParams.page, size: queryParams.size }
  if (queryParams.flowName) params.flowName = queryParams.flowName
  getFlowList(params).then(res => {
    if (res.code === 200) {
      const data = res.data
      if (Array.isArray(data)) {
        tableData.value = data
        total.value = data.length
      } else {
        tableData.value = data.records || data || []
        total.value = data.total || 0
      }
    }
  }).finally(() => { loading.value = false })
}

function handleQuery() {
  queryParams.page = 1
  loadTableData()
}

function resetQuery() {
  queryParams.flowName = ''
  handleQuery()
}

function handlePagination({ page, limit }) {
  queryParams.page = page
  queryParams.size = limit
  loadTableData()
}

function resetForm() {
  form.id = null
  form.flowName = ''
  form.flowCode = ''
  form.module = ''
  form.status = 1
  form.remark = ''
}

function handleAdd() {
  dialogTitle.value = '新增流程'
  resetForm()
  dialogVisible.value = true
}

function handleEdit(row) {
  dialogTitle.value = '编辑流程'
  form.id = row.id
  form.flowName = row.flowName || ''
  form.flowCode = row.flowCode || ''
  form.module = row.module || ''
  form.status = row.status === undefined ? 1 : row.status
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
    const apiCall = data.id ? updateFlow : addFlow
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
  ElMessageBox.confirm('确认删除该流程吗？删除将同时清除所有节点配置。', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    deleteFlow(row.id).then(res => {
      if (res.code === 200) {
        ElMessage.success('删除成功')
        loadTableData()
      }
    })
  }).catch(() => {})
}

async function openNodeDialog(row) {
  currentNodeFlow.value = row
  try {
    const res = await getFlowNodes(row.id)
    nodeList.value = res.code === 200 ? (res.data || []) : []
  } catch { nodeList.value = [] }
  nodeDialogVisible.value = true
}

function handleAddNode() {
  nodeFormTitle.value = '新增节点'
  nodeForm.id = null
  nodeForm.flowId = currentNodeFlow.value.id
  nodeForm.nodeName = ''
  nodeForm.nodeOrder = nodeList.value.length + 1
  nodeForm.approverRoleId = null
  nodeFormVisible.value = true
}

function handleEditNode(row) {
  nodeFormTitle.value = '编辑节点'
  nodeForm.id = row.id
  nodeForm.flowId = row.flowId
  nodeForm.nodeName = row.nodeName || ''
  nodeForm.nodeOrder = row.nodeOrder || 1
  nodeForm.approverRoleId = row.approverRoleId || null
  nodeFormVisible.value = true
}

function getRoleName(roleId) {
  if (!roleId) return '未指定'
  const r = roleList.value.find(i => i.id === roleId)
  return r ? r.roleName : roleId
}

async function handleNodeSubmit() {
  if (!nodeFormRef.value) return
  try { await nodeFormRef.value.validate() } catch { return }
  submitting.value = true
  try {
    const data = { ...nodeForm }
    const res = data.id ? await updateFlowNode(data) : await addFlowNode(data)
    if (res.code === 200) {
      ElMessage.success(data.id ? '更新成功' : '新增成功')
      nodeFormVisible.value = false
      openNodeDialog(currentNodeFlow.value)
    }
  } finally { submitting.value = false }
}

function handleDeleteNode(row) {
  ElMessageBox.confirm('确认删除该节点吗？', '提示', { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }).then(async () => {
    const res = await deleteFlowNode(row.id)
    if (res.code === 200) { ElMessage.success('删除成功'); openNodeDialog(currentNodeFlow.value) }
  }).catch(() => {})
}

onMounted(() => {
  bizTypeOptions.value = getDictOptions('business_type')
  listRole({}).then(res => { if (res.code === 200) roleList.value = Array.isArray(res.data) ? res.data : (res.data.records || []) })
  loadTableData()
})
</script>

<style scoped>
.flow-container {
  padding: 0;
}
.table-operations {
  margin-bottom: 12px;
}
</style>
