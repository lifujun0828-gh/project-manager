<template>
  <div class="project-list-container">
    <el-card shadow="never">
      <el-form :inline="true" :model="queryParams" size="small">
        <el-form-item label="项目名称">
          <el-input v-model="queryParams.name" placeholder="请输入项目名称" clearable style="width: 160px" />
        </el-form-item>
        <el-form-item label="项目编号">
          <el-input v-model="queryParams.code" placeholder="请输入项目编号" clearable style="width: 140px" />
        </el-form-item>
        <el-form-item label="项目类型">
          <el-select v-model="queryParams.type" placeholder="请选择" clearable style="width: 140px">
            <el-option label="建筑工程" value="建筑工程" />
            <el-option label="市政工程" value="市政工程" />
            <el-option label="装修工程" value="装修工程" />
            <el-option label="桥梁工程" value="桥梁工程" />
            <el-option label="水利工程" value="水利工程" />
          </el-select>
        </el-form-item>
        <el-form-item label="项目状态">
          <el-select v-model="queryParams.status" placeholder="请选择" clearable style="width: 120px">
            <el-option label="待开工" value="0" />
            <el-option label="进行中" value="1" />
            <el-option label="已完工" value="2" />
            <el-option label="已归档" value="3" />
            <el-option label="已停用" value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="负责人">
          <el-input v-model="queryParams.managerName" placeholder="请输入负责人" clearable style="width: 140px" />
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
        <el-button type="primary" size="small" @click="handleAdd">新增项目</el-button>
        <el-button size="small" @click="handleExport">导出Excel</el-button>
      </div>

      <el-table v-loading="loading" :data="tableData" row-key="id">
        <el-table-column prop="name" label="项目名称" min-width="160" show-overflow-tooltip>
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleDetail(row)">{{ row.name }}</el-button>
          </template>
        </el-table-column>
        <el-table-column prop="code" label="项目编号" min-width="120" show-overflow-tooltip />
        <el-table-column prop="type" label="项目类型" width="100">
          <template #default="{ row }">
            <el-tag size="small">{{ getDictLabel('project_type', row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="priority" label="优先级" width="80">
          <template #default="{ row }">
            <el-tag size="small">{{ getDictLabel('priority', row.priority) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="address" label="项目地址" min-width="140" show-overflow-tooltip>
          <template #default="{ row }">
            {{ row.address ? row.address.substring(0, 12) + (row.address.length > 12 ? '...' : '') : '' }}
          </template>
        </el-table-column>
        <el-table-column prop="builderUnit" label="建设单位" min-width="140" show-overflow-tooltip />
        <el-table-column prop="managerName" label="负责人" width="100" />
        <el-table-column prop="budgetAmount" label="预算金额" width="120">
          <template #default="{ row }">
            {{ row.budgetAmount ? row.budgetAmount.toLocaleString() + ' 元' : '' }}
          </template>
        </el-table-column>
        <el-table-column prop="startDate" label="开始日期" width="110" />
        <el-table-column prop="endDate" label="结束日期" width="110" />
        <el-table-column prop="status" label="项目状态" width="90">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">{{ getDictLabel('project_status', row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="审批状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag v-if="!row.workflowStatus||row.workflowStatus==='draft'" type="info" size="small">草稿</el-tag>
            <el-tag v-else-if="row.workflowStatus==='submitted'" type="warning" size="small">待审批</el-tag>
            <el-tag v-else-if="row.workflowStatus==='in_review'" size="small">审批中</el-tag>
            <el-tag v-else-if="row.workflowStatus==='approved'" type="success" size="small">已通过</el-tag>
            <el-tag v-else-if="row.workflowStatus==='rejected'" type="danger" size="small">已驳回</el-tag>
            <el-tag v-else size="small">{{ row.workflowStatus }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" min-width="160" show-overflow-tooltip />
        <el-table-column label="操作" width="340" fixed="right" align="center">
          <template #default="{ row }">
            <el-button v-if="isDraft(row)" link type="primary" size="small" @click="handleSubmitWF(row)">提交审批</el-button>
            <el-button v-if="row.workflowStatus==='submitted'||row.workflowStatus==='in_review'" :disabled="row.workflowStatus==='in_review'" link type="warning" size="small" @click="handleRecall(row)">撤回</el-button>
            <el-button link type="info" size="small" @click="handleViewFlow(row)">流程</el-button>
            <el-button v-if="row.workflowStatus!=='approved'" :disabled="!isDraft(row)" link type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button v-if="row.workflowStatus==='approved'" link type="warning" size="small" @click="handleArchive(row)">归档</el-button>
            <el-button v-if="row.workflowStatus==='approved'" link type="warning" size="small" @click="handleDisable(row)">停用</el-button>
            <el-button v-if="row.workflowStatus!=='approved'" :disabled="!isDraft(row)" link type="danger" size="small" @click="handleDelete(row)">删除</el-button>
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="700px" :close-on-click-modal="false" @closed="handleDialogClosed">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px" size="small">
        <el-divider content-position="left">基本信息</el-divider>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="项目名称" prop="name">
              <el-input v-model="form.name" placeholder="请输入项目名称" maxlength="100" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="项目编号" prop="code">
              <el-input v-model="form.code" placeholder="请输入项目编号" maxlength="50" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="项目类型" prop="type">
              <el-select v-model="form.type" placeholder="请选择项目类型" style="width: 100%">
                <el-option label="建筑工程" value="建筑工程" />
                <el-option label="市政工程" value="市政工程" />
                <el-option label="装修工程" value="装修工程" />
                <el-option label="桥梁工程" value="桥梁工程" />
                <el-option label="水利工程" value="水利工程" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="优先级" prop="priority">
              <el-radio-group v-model="form.priority">
                <el-radio label="high">高</el-radio>
                <el-radio label="medium">中</el-radio>
                <el-radio label="low">低</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="项目地址" prop="address">
              <el-input v-model="form.address" type="textarea" :rows="2" placeholder="请输入项目地址" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="项目描述" prop="description">
              <el-input v-model="form.description" type="textarea" :rows="2" placeholder="请输入项目描述" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">组织信息</el-divider>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="建设单位">
              <el-input v-model="form.builderUnit" placeholder="请输入建设单位" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="承包单位">
              <el-input v-model="form.contractorUnit" placeholder="请输入承包单位" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="负责人">
              <el-input v-model="form.managerName" placeholder="请输入负责人姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话">
              <el-input v-model="form.managerPhone" placeholder="请输入联系电话" maxlength="11" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">进度安排</el-divider>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="预算金额">
              <el-input-number v-model="form.budgetAmount" :min="0" :precision="2" :step="1000" placeholder="请输入预算金额" style="width: 100%" controls-position="right" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="开始日期">
              <el-date-picker v-model="form.startDate" type="date" placeholder="请选择开始日期" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="结束日期">
              <el-date-picker v-model="form.endDate" type="date" placeholder="请选择结束日期" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">状态信息</el-divider>
        <el-form-item label="项目状态" prop="status">
          <el-select v-model="form.status" placeholder="请选择项目状态" :disabled="form.status === 3 || form.status === 4" style="width: 200px">
            <el-option label="待开工" :value="0" />
            <el-option label="进行中" :value="1" />
            <el-option label="已完工" :value="2" />
            <el-option label="已归档" :value="3" />
            <el-option label="已停用" :value="4" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button size="small" @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" size="small" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailVisible" title="项目详情" width="700px" :close-on-click-modal="false">
      <el-descriptions :column="2" border size="small">
        <el-descriptions-item label="项目名称">{{ detailData.name }}</el-descriptions-item>
        <el-descriptions-item label="项目编号">{{ detailData.code }}</el-descriptions-item>
        <el-descriptions-item label="项目类型">
          <el-tag size="small">{{ getDictLabel('project_type', detailData.type) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="优先级">
          <el-tag size="small">{{ getDictLabel('priority', detailData.priority) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="项目地址">{{ detailData.address }}</el-descriptions-item>
        <el-descriptions-item label="项目状态">
          <el-tag :type="statusType(detailData.status)" size="small">{{ getDictLabel('project_status', detailData.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="建设单位">{{ detailData.builderUnit }}</el-descriptions-item>
        <el-descriptions-item label="承包单位">{{ detailData.contractorUnit }}</el-descriptions-item>
        <el-descriptions-item label="负责人">{{ detailData.managerName }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ detailData.managerPhone }}</el-descriptions-item>
        <el-descriptions-item label="预算金额">{{ detailData.budgetAmount ? detailData.budgetAmount.toLocaleString() + ' 元' : '' }}</el-descriptions-item>
        <el-descriptions-item label="开始日期">{{ detailData.startDate }}</el-descriptions-item>
        <el-descriptions-item label="结束日期">{{ detailData.endDate }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detailData.createTime }}</el-descriptions-item>
        <el-descriptions-item label="项目描述" :span="2">{{ detailData.description }}</el-descriptions-item>
      </el-descriptions>
      <el-divider content-position="left">附件列表</el-divider>
      <el-empty v-if="!detailData.attachments || !detailData.attachments.length" description="暂无附件" :image-size="60" />
      <div v-else class="attachment-list">
        <div v-for="(file, idx) in detailData.attachments" :key="idx" class="attachment-item">
          <el-icon><Document /></el-icon>
          <span>{{ file.fileName || file.name }}</span>
        </div>
      </div>
      <template #footer>
        <el-button size="small" @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="flowVisible" title="审批流程" width="700px">
      <template v-if="flowData">
        <el-steps :active="flowData.currentNode||0" align-center finish-status="success" process-status="process">
          <el-step v-for="(n,i) in (flowData.nodes||[])" :key="i" :title="n.nodeName"/>
        </el-steps>
        <el-descriptions :column="2" border size="small" style="margin-top:16px">
          <el-descriptions-item label="审批人">{{flowData.approverName||'-'}}</el-descriptions-item>
          <el-descriptions-item label="意见">{{flowData.approveComment||'-'}}</el-descriptions-item>
        </el-descriptions>
      </template>
      <template #footer><el-button @click="flowVisible=false">关闭</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Document } from '@element-plus/icons-vue'
import Pagination from '@/components/Pagination.vue'
import request from '@/utils/request'
import { getDictLabel } from '@/utils/dict'
import {
  listProject, getProject, addProject, updateProject, deleteProject,
  archiveProject, disableProject, exportProject
} from '@/api/project'

const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const detailVisible = ref(false)
const dialogTitle = ref('新增项目')
const formRef = ref(null)
const tableData = ref([])
const total = ref(0)
const selectedIds = ref([])
const detailData = ref({})

const queryParams = reactive({
  page: 1,
  size: 10,
  name: '',
  code: '',
  type: '',
  status: null,
  managerName: '',
  dateRange: null
})

const form = reactive({
  id: null,
  name: '',
  code: '',
  type: '',
  priority: 'medium',
  address: '',
  description: '',
  builderUnit: '',
  contractorUnit: '',
  managerName: '',
  managerPhone: '',
  budgetAmount: null,
  startDate: '',
  endDate: '',
  status: 0
})

const rules = {
  name: [{ required: true, message: '请输入项目名称', trigger: 'blur' }],
  code: [{ required: true, message: '请输入项目编号', trigger: 'blur' }],
  type: [{ required: true, message: '请选择项目类型', trigger: 'change' }]
}

function statusType(status) {
  const map = { 0: 'info', 1: 'primary', 2: 'success', 3: 'default', 4: 'danger' }
  return map[status] || 'info'
}

function statusLabel(status) {
  const map = { 0: '待开工', 1: '进行中', 2: '已完工', 3: '已归档', 4: '已停用' }
  return map[status] || '未知'
}

function priorityColor(priority) {
  const map = { high: '#f56c6c', medium: '#e6a23c', low: '#67c23a' }
  return map[priority] || '#909399'
}

function isDraft(row) { return !row.workflowStatus || row.workflowStatus==='draft' || row.workflowStatus==='rejected' }

function priorityLabel(priority) {
  const map = { high: '高', medium: '中', low: '低' }
  return map[priority] || '未知'
}

function loadTableData() {
  loading.value = true
  const params = { page: queryParams.page, size: queryParams.size }
  if (queryParams.name) params.name = queryParams.name
  if (queryParams.code) params.code = queryParams.code
  if (queryParams.type) params.type = queryParams.type
  if (queryParams.status !== null && queryParams.status !== '') params.status = queryParams.status
  if (queryParams.managerName) params.managerName = queryParams.managerName
  if (queryParams.dateRange && queryParams.dateRange.length === 2) {
    params.startDate = queryParams.dateRange[0]
    params.endDate = queryParams.dateRange[1]
  }

  listProject(params).then(res => {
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
  queryParams.name = ''
  queryParams.code = ''
  queryParams.type = ''
  queryParams.status = null
  queryParams.managerName = ''
  queryParams.dateRange = null
  handleQuery()
}

function handlePagination({ page, limit }) {
  queryParams.page = page
  queryParams.size = limit
  loadTableData()
}

function handleDetail(row) {
  getProject(row.id).then(res => {
    if (res.code === 200) {
      detailData.value = res.data
      detailVisible.value = true
    }
  })
}

const flowVisible=ref(false),flowData=ref(null)

async function handleArchive(row){await request({url:'/biz/project/archive/'+row.id,method:'put'});ElMessage.success('已归档');loadTableData()}
async function handleDisable(row){await request({url:'/biz/project/disable/'+row.id,method:'put'});ElMessage.success('已停用');loadTableData()}
async function handleSubmitWF(row){try{const r=await request({url:'/workflow/submit',method:'post',data:{docType:'project',docId:row.id}});if(r.code===200){ElMessage.success('已提交');loadTableData()}else{ElMessage.warning(r.message||'提交失败')}}catch(e){ElMessage.error('提交失败')}}
async function handleRecall(row){try{const r=await request({url:'/workflow/recall',method:'post',data:{docType:'project',docId:row.id}});if(r.code===200){ElMessage.success('已撤回');loadTableData()}else{ElMessage.warning(r.message||'撤回失败')}}catch(e){ElMessage.error('撤回失败')}}
async function handleViewFlow(row){try{const r=await request({url:'/workflow/progress/project/'+row.id});if(r.code===200){flowData.value=r.data;flowVisible.value=true}}catch(e){ElMessage.error('查询失败')}}

function handleEdit(row) { dialogTitle.value='编辑项目'; getProject(row.id).then(res=>{ if(res.code===200){ Object.assign(form,res.data); dialogVisible.value=true }}) }
function handleDelete(row) { ElMessageBox.confirm('确认删除?','提示',{type:'warning'}).then(async()=>{ await deleteProject(row.id); loadTableData() }).catch(()=>{}) }
function handleAdd() { dialogTitle.value='新增项目'; resetForm(); dialogVisible.value=true }
function resetForm() { Object.assign(form,{id:null,name:'',code:'',type:'',priority:'medium',address:'',description:'',builderUnit:'',contractorUnit:'',managerName:'',managerPhone:'',budgetAmount:null,startDate:'',endDate:'',status:0}) }
async function handleSubmit() { if(!formRef.value)return;try{await formRef.value.validate()}catch{return};submitting.value=true;try{const data={...form};const r=data.id?await updateProject(data):await addProject(data);if(r.code===200){ElMessage.success('保存成功');dialogVisible.value=false;loadTableData()}}finally{submitting.value=false} }
function handleDialogClosed() { formRef.value?.resetFields() }
async function handleExport() { try{const res=await exportProject(queryParams);const blob=new Blob([res],{type:'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'});const url=URL.createObjectURL(blob);const a=document.createElement('a');a.href=url;a.download=`项目列表_${new Date().toISOString().slice(0,10)}.xlsx`;a.click();URL.revokeObjectURL(url);ElMessage.success('导出成功')}catch{ElMessage.error('导出失败')} }

onMounted(() => {
  loadTableData()
})
</script>

<style scoped>
.project-list-container {
  padding: 0;
}
.table-operations {
  margin-bottom: 12px;
}
.attachment-list {
  padding: 0 12px;
}
.attachment-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 0;
  border-bottom: 1px solid #ebeef5;
  font-size: 13px;
  color: #606266;
}
</style>
