<template>
  <div class="attendance-container">
    <el-row :gutter="16">
      <el-col :span="8">
        <el-card shadow="hover" class="stat-card">
          <el-statistic title="总人数" :value="stats.totalWorkers" :value-style="blueStyle" />
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="stat-card">
          <el-statistic title="今日出勤" :value="stats.todayAttendance" :value-style="greenStyle" />
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="stat-card">
          <el-statistic title="出勤率" :value="stats.attendanceRate" suffix="%" :value-style="orangeStyle" />
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never" style="margin-top: 12px">
      <el-form :inline="true" :model="queryParams" size="small">
        <el-form-item label="项目">
          <el-select v-model="queryParams.projectId" placeholder="请选择项目" clearable style="width: 180px">
            <el-option v-for="p in projectList" :key="p.id" :label="p.name" :value="p.id" />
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
            <el-option label="出勤" :value="1" />
            <el-option label="请假" :value="2" />
            <el-option label="旷工" :value="3" />
            <el-option label="迟到" :value="4" />
            <el-option label="早退" :value="5" />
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
        <el-button type="primary" size="small" @click="handleAdd">新增考勤</el-button>
        <el-button type="success" size="small" @click="switchTab('schedule')">排班管理</el-button>
      </div>

      <template v-if="activeTab === 'attendance'">

      <el-table v-loading="loading" :data="tableData" row-key="id">
        <el-table-column label="工人姓名" width="100">
          <template #default="{ row }">{{ getWorkerName(row.workerId) }}</template>
        </el-table-column>
        <el-table-column label="项目名称" min-width="140" show-overflow-tooltip>
          <template #default="{ row }">{{ getProjName(row.projectId) }}</template>
        </el-table-column>
        <el-table-column prop="attendanceDate" label="考勤日期" width="110" align="center" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="attendanceStatusTag(row.status)" size="small">
              {{ attendanceStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="checkInTime" label="签到时间" width="100" align="center" />
        <el-table-column prop="checkOutTime" label="签退时间" width="100" align="center" />
        <el-table-column prop="workHours" label="工时(h)" width="80" align="center" />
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
      </template>

      <template v-if="activeTab === 'schedule'">
        <el-card shadow="never" style="margin-top:12px">
          <template #header>
            <div class="card-header"><span>排班管理</span><el-button type="primary" size="small" @click="handleAddSchedule">新增排班</el-button></div>
          </template>
          <el-form :inline="true" size="small">
            <el-form-item label="项目"><el-select v-model="scheProjectId" placeholder="选择项目" clearable style="width:180px" @change="loadSchedules"><el-option v-for="p in projectList" :key="p.id" :label="p.name" :value="p.id" /></el-select></el-form-item>
            <el-form-item label="日期"><el-date-picker v-model="scheDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" @change="loadSchedules" /></el-form-item>
          </el-form>
          <el-table :data="scheduleList" border size="small">
            <el-table-column label="工人" min-width="120"><template #default="{row}">{{ getWorkerName(row.workerId) }}</template></el-table-column>
            <el-table-column label="日期" width="110" prop="scheduleDate" />
            <el-table-column label="班次" width="100">
              <template #default="{row}"><el-tag :type="row.shiftType==='day'?'success':row.shiftType==='night'?'warning':'info'" size="small">{{ row.shiftType==='day'?'白班':row.shiftType==='night'?'夜班':'休息' }}</el-tag></template>
            </el-table-column>
            <el-table-column label="上班" width="90" prop="startTime" />
            <el-table-column label="下班" width="90" prop="endTime" />
            <el-table-column label="操作" width="150" align="center">
              <template #default="{row}">
                <el-button link type="primary" size="small" @click="genAttendance(row)">生成考勤</el-button>
                <el-button link type="danger" size="small" @click="delSchedule(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>

        <el-dialog v-model="scheVisible" title="新增排班" width="500px">
          <el-form ref="scheFormRef" :model="scheForm" label-width="80px" size="small">
            <el-form-item label="工人" prop="workerId"><el-select v-model="scheForm.workerId" filterable style="width:100%"><el-option v-for="w in workerList" :key="w.id" :label="w.workerName" :value="w.id" /></el-select></el-form-item>
            <el-form-item label="日期" prop="scheduleDate"><el-date-picker v-model="scheForm.scheduleDate" type="date" value-format="YYYY-MM-DD" style="width:100%" /></el-form-item>
            <el-form-item label="班次"><el-select v-model="scheForm.shiftType" style="width:100%"><el-option label="白班" value="day"/><el-option label="夜班" value="night"/><el-option label="休息" value="rest"/></el-select></el-form-item>
            <el-row :gutter="12"><el-col :span="12"><el-form-item label="上班"><el-time-picker v-model="scheForm.startTime" format="HH:mm" value-format="HH:mm" style="width:100%" /></el-form-item></el-col><el-col :span="12"><el-form-item label="下班"><el-time-picker v-model="scheForm.endTime" format="HH:mm" value-format="HH:mm" style="width:100%" /></el-form-item></el-col></el-row>
          </el-form>
          <template #footer><el-button size="small" @click="scheVisible=false">取消</el-button><el-button type="primary" size="small" @click="handleScheSubmit">确定</el-button></template>
        </el-dialog>
      </template>
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="550px"
      :close-on-click-modal="false"
      @closed="handleDialogClosed"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px" size="small">
        <el-form-item label="工人" prop="workerId">
          <el-select v-model="form.workerId" placeholder="请选择工人" style="width: 100%" filterable>
            <el-option v-for="w in workerList" :key="w.id" :label="w.workerName" :value="w.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="项目" prop="projectId">
          <el-select v-model="form.projectId" placeholder="请选择项目" style="width: 100%" filterable>
            <el-option v-for="p in projectList" :key="p.id" :label="p.name" :value="p.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="考勤日期" prop="attendanceDate">
          <el-date-picker v-model="form.attendanceDate" type="date" placeholder="请选择日期" format="YYYY-MM-DD" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="考勤状态" prop="status">
          <el-select v-model="form.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="出勤" :value="1" />
            <el-option label="请假" :value="2" />
            <el-option label="旷工" :value="3" />
            <el-option label="迟到" :value="4" />
            <el-option label="早退" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item label="签到时间" prop="checkInTime">
          <el-time-picker v-model="form.checkInTime" placeholder="请选择签到时间" format="HH:mm:ss" value-format="HH:mm:ss" style="width: 100%" @change="computeWorkHours" />
        </el-form-item>
        <el-form-item label="签退时间" prop="checkOutTime">
          <el-time-picker v-model="form.checkOutTime" placeholder="请选择签退时间" format="HH:mm:ss" value-format="HH:mm:ss" style="width: 100%" @change="computeWorkHours" />
        </el-form-item>
        <el-form-item label="工时">
          <el-input-number v-model="form.workHours" :min="0" :precision="1" style="width: 100%" readonly />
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
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import Pagination from '@/components/Pagination.vue'
import { listAttendance, addAttendance, updateAttendance, deleteAttendance, getAttendanceStats, listWorker } from '@/api/personnel'
import request from '@/utils/request'
import { listProject } from '@/api/project'

const loading = ref(false)
const submitting = ref(false)
const activeTab = ref('attendance')
const scheduleList = ref([])
const scheVisible = ref(false)
const scheProjectId = ref(null)
const scheDate = ref('')
const scheFormRef = ref(null)
const scheForm = reactive({ workerId: null, scheduleDate: '', shiftType: 'day', startTime: '', endTime: '', projectId: null })
const dialogVisible = ref(false)
const dialogTitle = ref('新增考勤')
const formRef = ref(null)
const tableData = ref([])
const total = ref(0)
const projectList = ref([])
const workerList = ref([])
const dateRange = ref([])

const stats = reactive({
  totalWorkers: 0,
  todayAttendance: 0,
  attendanceRate: 0
})

const blueStyle = { color: '#409eff', fontSize: '22px', fontWeight: 700 }
const greenStyle = { color: '#67c23a', fontSize: '22px', fontWeight: 700 }
const orangeStyle = { color: '#e6a23c', fontSize: '22px', fontWeight: 700 }

const queryParams = reactive({
  page: 1,
  size: 10,
  projectId: null,
  status: null,
  startDate: '',
  endDate: ''
})

const form = reactive({
  id: null,
  workerId: null,
  projectId: null,
  attendanceDate: '',
  status: 1,
  checkInTime: '',
  checkOutTime: '',
  workHours: 0,
  remark: ''
})

const rules = {
  workerId: [{ required: true, message: '请选择工人', trigger: 'change' }],
  projectId: [{ required: true, message: '请选择项目', trigger: 'change' }],
  attendanceDate: [{ required: true, message: '请选择考勤日期', trigger: 'change' }],
  status: [{ required: true, message: '请选择考勤状态', trigger: 'change' }]
}

function attendanceStatusTag(status) {
  const map = { 1: 'success', 2: 'warning', 3: 'danger', 4: 'warning', 5: 'info' }
  return map[status] || ''
}

function attendanceStatusLabel(status) {
  const map = { 1: '出勤', 2: '请假', 3: '旷工', 4: '迟到', 5: '早退' }
  return map[status] || '-'
}

function computeWorkHours() {
  if (form.checkInTime && form.checkOutTime) {
    const [h1, m1, s1] = form.checkInTime.split(':').map(Number)
    const [h2, m2, s2] = form.checkOutTime.split(':').map(Number)
    const diff = (h2 * 3600 + m2 * 60 + s2) - (h1 * 3600 + m1 * 60 + s1)
    form.workHours = Math.max(0, Math.round((diff / 3600) * 10) / 10)
  } else {
    form.workHours = 0
  }
}

function loadProjectList() {
  listProject({ page: 1, size: 999 }).then(res => {
    if (res.code === 200) {
      projectList.value = res.data.records || res.data || []
    }
  })
}

function loadWorkerList() {
  listWorker({ page: 1, size: 9999 }).then(res => {
    if (res.code === 200) {
      workerList.value = res.data.records || res.data || []
    }
  })
}

function loadStats() {
  getAttendanceStats({}).then(res => {
    if (res.code === 200 && res.data) {
      stats.totalWorkers = res.data.totalWorkers || 0
      stats.todayAttendance = res.data.todayAttendance || 0
      stats.attendanceRate = res.data.attendanceRate || 0
    }
  })
}

function loadTableData() {
  loading.value = true
  const params = { page: queryParams.page, size: queryParams.size }
  if (queryParams.projectId) params.projectId = queryParams.projectId
  if (queryParams.status !== null && queryParams.status !== '') params.status = queryParams.status
  if (queryParams.startDate) params.startDate = queryParams.startDate
  if (queryParams.endDate) params.endDate = queryParams.endDate

  listAttendance(params).then(res => {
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
  queryParams.status = null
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
  form.workerId = null
  form.projectId = null
  form.attendanceDate = ''
  form.status = 1
  form.checkInTime = ''
  form.checkOutTime = ''
  form.workHours = 0
  form.remark = ''
}

function handleAdd() {
  dialogTitle.value = '新增考勤'
  resetForm()
  dialogVisible.value = true
}

function handleEdit(row) {
  dialogTitle.value = '编辑考勤'
  form.id = row.id
  form.workerId = row.workerId || null
  form.projectId = row.projectId || null
  form.attendanceDate = row.attendanceDate || ''
  form.status = row.status !== undefined ? row.status : 1
  form.checkInTime = row.checkInTime || ''
  form.checkOutTime = row.checkOutTime || ''
  form.workHours = row.workHours || 0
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
      const res = await updateAttendance(data)
      if (res.code === 200) {
        ElMessage.success('更新成功')
        dialogVisible.value = false
        loadTableData()
        loadStats()
      }
    } else {
      const res = await addAttendance(data)
      if (res.code === 200) {
        ElMessage.success('新增成功')
        dialogVisible.value = false
        loadTableData()
        loadStats()
      }
    }
  } finally {
    submitting.value = false
  }
}

function handleDelete(row) {
  ElMessageBox.confirm('确认删除该考勤记录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    deleteAttendance(row.id).then(res => {
      if (res.code === 200) {
        ElMessage.success('删除成功')
        loadTableData()
        loadStats()
      }
    })
  }).catch(() => {})
}

function switchTab(tab) { activeTab.value = tab; if (tab === 'schedule') loadSchedules() }

async function loadSchedules() {
  const p = {}
  if (scheProjectId.value) p.projectId = scheProjectId.value
  if (scheDate.value) p.date = scheDate.value
  try {
    const res = await request({ url: '/biz/schedule/list', method: 'get', params: p })
    scheduleList.value = res.code === 200 ? (res.data || []) : []
  } catch { scheduleList.value = [] }
}

function handleAddSchedule() { scheForm.workerId = null; scheForm.scheduleDate = scheDate.value || ''; scheForm.shiftType = 'day'; scheForm.startTime = ''; scheForm.endTime = ''; scheForm.projectId = scheProjectId.value; scheVisible.value = true }

async function handleScheSubmit() {
  const data = { ...scheForm }
  if (scheProjectId.value) data.projectId = scheProjectId.value
  const res = await request({ url: '/biz/schedule', method: 'post', data })
  if (res.code === 200) { ElMessage.success('新增成功'); scheVisible.value = false; loadSchedules() }
}

async function delSchedule(row) {
  await ElMessageBox.confirm('确认删除?', '提示', { type: 'warning' })
  await request({ url: '/biz/schedule/' + row.id, method: 'delete' })
  loadSchedules()
}

async function genAttendance(row) { const res = await request({ url: '/biz/schedule/generateAttendance', method: 'post', data: row }); if (res.code === 200) ElMessage.success('考勤已生成') }

function getWorkerName(id) { const w = workerList.value.find(i => i.id === id); return w ? w.workerName : '' }
function getProjName(id) { const p = projectList.value.find(i => i.id === id); return p ? p.name : '' }

onMounted(() => {
  loadProjectList()
  loadWorkerList()
  loadStats()
  loadTableData()
})
</script>

<style scoped>
.attendance-container {
  padding: 0;
}
.stat-card {
  text-align: center;
}
.table-operations {
  margin-bottom: 12px;
}
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>
