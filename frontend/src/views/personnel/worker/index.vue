<template>
  <div class="worker-container">
    <el-card shadow="never">
      <el-form :inline="true" :model="queryParams" size="small">
        <el-form-item label="姓名">
          <el-input v-model="queryParams.workerName" placeholder="请输入姓名" clearable style="width: 140px" />
        </el-form-item>
        <el-form-item label="工种">
          <el-select v-model="queryParams.workType" placeholder="请选择工种" clearable style="width: 140px">
            <el-option label="木工" value="木工" />
            <el-option label="钢筋工" value="钢筋工" />
            <el-option label="混凝土工" value="混凝土工" />
            <el-option label="电工" value="电工" />
            <el-option label="焊工" value="焊工" />
            <el-option label="架子工" value="架子工" />
            <el-option label="普工" value="普工" />
          </el-select>
        </el-form-item>
        <el-form-item label="班组">
          <el-select v-model="queryParams.teamId" placeholder="请选择班组" clearable style="width: 160px">
            <el-option v-for="t in teamList" :key="t.id" :label="t.teamName" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="项目">
          <el-select v-model="queryParams.projectId" placeholder="请选择项目" clearable style="width: 160px">
            <el-option v-for="p in projectList" :key="p.id" :label="p.name" :value="p.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择" clearable style="width: 110px">
            <el-option label="在岗" :value="1" />
            <el-option label="离岗" :value="0" />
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
        <el-button type="primary" size="small" @click="handleAdd">新增工人</el-button>
      </div>

      <el-table v-loading="loading" :data="tableData" row-key="id">
        <el-table-column prop="workerName" label="姓名" width="100" />
        <el-table-column prop="phone" label="手机号" width="130" show-overflow-tooltip />
        <el-table-column prop="idCard" label="身份证号" width="150">
          <template #default="{ row }">
            {{ maskIdCard(row.idCard) }}
          </template>
        </el-table-column>
        <el-table-column prop="workType" label="工种" width="100">
          <template #default="{ row }">
            <el-tag size="small">{{ getDictLabel('work_type', row.workType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="level" label="等级" width="90">
          <template #default="{ row }">
            <el-tag :type="levelTag(row.level)" size="small">{{ row.level || '-' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="所属班组" min-width="120" show-overflow-tooltip>
          <template #default="{ row }">{{ getTeamName(row.teamId) }}</template>
        </el-table-column>
        <el-table-column label="所属项目" min-width="140" show-overflow-tooltip>
          <template #default="{ row }">{{ getProjName(row.projectId) }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '在岗' : '离岗' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="entryDate" label="入场日期" width="110" align="center" />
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
        <el-form-item label="姓名" prop="workerName">
          <el-input v-model="form.workerName" placeholder="请输入姓名" maxlength="30" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" maxlength="11" />
        </el-form-item>
        <el-form-item label="身份证号" prop="idCard">
          <el-input v-model="form.idCard" placeholder="请输入身份证号" maxlength="18" />
        </el-form-item>
        <el-form-item label="工种" prop="workType">
          <el-select v-model="form.workType" placeholder="请选择工种" style="width: 100%">
            <el-option label="木工" value="木工" />
            <el-option label="钢筋工" value="钢筋工" />
            <el-option label="混凝土工" value="混凝土工" />
            <el-option label="电工" value="电工" />
            <el-option label="焊工" value="焊工" />
            <el-option label="架子工" value="架子工" />
            <el-option label="普工" value="普工" />
          </el-select>
        </el-form-item>
        <el-form-item label="等级" prop="level">
          <el-select v-model="form.level" placeholder="请选择等级" style="width: 100%">
            <el-option label="初级" value="初级" />
            <el-option label="中级" value="中级" />
            <el-option label="高级" value="高级" />
            <el-option label="技师" value="技师" />
          </el-select>
        </el-form-item>
        <el-form-item label="班组" prop="teamId">
          <el-select v-model="form.teamId" placeholder="请选择班组" style="width: 100%" filterable>
            <el-option v-for="t in teamList" :key="t.id" :label="t.teamName" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="项目" prop="projectId">
          <el-select v-model="form.projectId" placeholder="请选择项目" style="width: 100%" filterable>
            <el-option v-for="p in projectList" :key="p.id" :label="p.name" :value="p.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="在岗" inactive-text="离岗" />
        </el-form-item>
        <el-form-item label="入场日期" prop="entryDate">
          <el-date-picker v-model="form.entryDate" type="date" placeholder="请选择入场日期" format="YYYY-MM-DD" value-format="YYYY-MM-DD" style="width: 100%" />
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
import { listWorker, addWorker, updateWorker, deleteWorker } from '@/api/personnel'
import { listProject } from '@/api/project'
import { listTeam } from '@/api/personnel'
import { getDictLabel } from '@/utils/dict'

const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增工人')
const formRef = ref(null)
const tableData = ref([])
const total = ref(0)
const projectList = ref([])
const teamList = ref([])

const queryParams = reactive({
  page: 1,
  size: 10,
  workerName: '',
  workType: '',
  teamId: null,
  projectId: null,
  status: null
})

const form = reactive({
  id: null,
  workerName: '',
  phone: '',
  idCard: '',
  workType: '',
  level: '',
  teamId: null,
  projectId: null,
  status: 1,
  entryDate: '',
  remark: ''
})

const rules = {
  workerName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  workType: [{ required: true, message: '请选择工种', trigger: 'change' }]
}

function levelTag(level) {
  const map = { '初级': 'info', '中级': 'warning', '高级': 'success', '技师': 'danger' }
  return map[level] || ''
}

function maskIdCard(idCard) {
  if (!idCard) return '-'
  if (idCard.length <= 4) return idCard
  return '****' + idCard.slice(-4)
}

function loadProjectList() {
  listProject({ page: 1, size: 999 }).then(res => {
    if (res.code === 200) {
      projectList.value = res.data.records || res.data || []
    }
  })
}

function loadTeamList() {
  listTeam({ page: 1, size: 999 }).then(res => {
    if (res.code === 200) {
      teamList.value = res.data.records || res.data || []
    }
  })
}

function loadTableData() {
  loading.value = true
  const params = { page: queryParams.page, size: queryParams.size }
  if (queryParams.workerName) params.workerName = queryParams.workerName
  if (queryParams.workType) params.workType = queryParams.workType
  if (queryParams.teamId) params.teamId = queryParams.teamId
  if (queryParams.projectId) params.projectId = queryParams.projectId
  if (queryParams.status !== null && queryParams.status !== '') params.status = queryParams.status

  listWorker(params).then(res => {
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
  queryParams.workerName = ''
  queryParams.workType = ''
  queryParams.teamId = null
  queryParams.projectId = null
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
  form.workerName = ''
  form.phone = ''
  form.idCard = ''
  form.workType = ''
  form.level = ''
  form.teamId = null
  form.projectId = null
  form.status = 1
  form.entryDate = ''
  form.remark = ''
}

function handleAdd() {
  dialogTitle.value = '新增工人'
  resetForm()
  dialogVisible.value = true
}

function handleEdit(row) {
  dialogTitle.value = '编辑工人'
  form.id = row.id
  form.workerName = row.workerName || ''
  form.phone = row.phone || ''
  form.idCard = row.idCard || ''
  form.workType = row.workType || ''
  form.level = row.level || ''
  form.teamId = row.teamId || null
  form.projectId = row.projectId || null
  form.status = row.status !== undefined ? row.status : 1
  form.entryDate = row.entryDate || ''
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
      const res = await updateWorker(data)
      if (res.code === 200) {
        ElMessage.success('更新成功')
        dialogVisible.value = false
        loadTableData()
      }
    } else {
      const res = await addWorker(data)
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
  ElMessageBox.confirm('确认删除该工人信息吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    deleteWorker(row.id).then(res => {
      if (res.code === 200) {
        ElMessage.success('删除成功')
        loadTableData()
      }
    })
  }).catch(() => {})
}

function getTeamName(id) { const t = teamList.value.find(i => i.id === id); return t ? t.teamName : '' }
function getProjName(id) { const p = projectList.value.find(i => i.id === id); return p ? p.name : '' }

onMounted(() => {
  loadProjectList()
  loadTeamList()
  loadTableData()
})
</script>

<style scoped>
.worker-container {
  padding: 0;
}
.table-operations {
  margin-bottom: 12px;
}
</style>
