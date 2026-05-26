<template>
  <div class="progress-container">
    <el-card shadow="never">
      <el-form :inline="true" size="small">
        <el-form-item label="选择项目">
          <el-select v-model="selectedProjectId" placeholder="请选择项目" filterable clearable style="width:300px" @change="handleProjectChange">
            <el-option v-for="p in projectList" :key="p.id" :label="p.name" :value="p.id" />
          </el-select>
        </el-form-item>
      </el-form>
    </el-card>

    <template v-if="selectedProjectId">
      <el-card shadow="never" style="margin-top:12px">
        <template #header>
          <div class="card-header">
            <span>阶段规划列表</span>
            <el-button type="primary" size="small" @click="handleAddPhase">新增阶段</el-button>
          </div>
        </template>
        <el-table :data="sortedPhases" border size="small" row-key="id">
          <el-table-column label="顺序" width="100" align="center">
            <template #default="{ row, $index }">
              <el-button link size="small" :disabled="$index === 0" @click="movePhase(row, -1)"><el-icon><Top /></el-icon></el-button>
              <span style="margin:0 6px">{{ $index + 1 }}</span>
              <el-button link size="small" :disabled="$index === sortedPhases.length - 1" @click="movePhase(row, 1)"><el-icon><Bottom /></el-icon></el-button>
            </template>
          </el-table-column>
          <el-table-column prop="phaseName" label="阶段名称" min-width="120" />
          <el-table-column label="计划起止" min-width="180">
            <template #default="{ row }">{{ row.startDate || '-' }} ~ {{ row.endDate || '-' }}</template>
          </el-table-column>
          <el-table-column label="进度" width="200" align="center">
            <template #default="{ row }">
              <div style="display:flex;align-items:center;gap:8px">
                <el-slider v-model="row.progress" :min="0" :max="100" size="small" style="flex:1" :show-tooltip="false" @change="(val) => handleProgressChange(row, val)" />
                <span style="width:36px;text-align:right">{{ row.progress || 0 }}%</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="100" align="center">
            <template #default="{ row }">
              <el-select v-model="row.status" size="small" style="width:90px" @change="handleStatusChange(row, row.status)">
                <el-option label="未开始" :value="0" />
                <el-option label="进行中" :value="1" />
                <el-option label="已完成" :value="2" />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120" align="center" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" size="small" @click="handleEditPhase(row)">编辑</el-button>
              <el-button link type="danger" size="small" @click="handleDeletePhase(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>

      <el-card shadow="never" style="margin-top:12px">
        <template #header><span>阶段进度看板</span></template>
        <div class="steps-wrapper">
          <el-steps :active="activeStep" align-center finish-status="success" process-status="process">
            <el-step v-for="p in sortedPhases" :key="p.id" :title="p.phaseName" :description="(p.progress||0)+'%'" :status="p.status===2?'success':p.status===1?'process':'wait'" />
          </el-steps>
        </div>
      </el-card>

      <el-card shadow="never" style="margin-top:12px">
        <template #header><span>甘特图</span></template>
        <div class="gantt-wrapper">
          <div class="gantt-header">
            <span class="g-col-name">阶段</span>
            <span class="g-col-bar">时间跨度</span>
            <span class="g-col-prog">进度</span>
          </div>
          <div v-for="p in sortedPhases" :key="p.id" class="gantt-row">
            <span class="g-col-name">{{ p.phaseName }}</span>
            <span class="g-col-bar"><div class="gantt-bar" :style="ganttStyle(p)">{{ p.startDate }} ~ {{ p.endDate }}</div></span>
            <span class="g-col-prog">{{ p.progress || 0 }}%</span>
          </div>
        </div>
      </el-card>
    </template>

    <el-empty v-else description="请选择项目查看进度规划" :image-size="80" style="margin-top:40px" />

    <el-dialog v-model="phaseVisible" :title="phaseTitle" width="520px" :close-on-click-modal="false">
      <el-form ref="phaseFormRef" :model="phaseForm" :rules="phaseRules" label-width="80px" size="small">
        <el-form-item label="阶段名称" prop="phaseName">
          <el-input v-model="phaseForm.phaseName" placeholder="如：基础施工" maxlength="50" />
        </el-form-item>
        <el-row :gutter="12">
          <el-col :span="8">
            <el-form-item label="排序"><el-input-number v-model="phaseForm.phaseOrder" :min="1" :max="99" style="width:100%" /></el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="进度%"><el-input-number v-model="phaseForm.progress" :min="0" :max="100" style="width:100%" /></el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="状态">
              <el-select v-model="phaseForm.status" style="width:100%">
                <el-option label="未开始" :value="0" /><el-option label="进行中" :value="1" /><el-option label="已完成" :value="2" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="12">
          <el-col :span="12"><el-form-item label="开始"><el-date-picker v-model="phaseForm.startDate" type="date" placeholder="计划开始" style="width:100%" value-format="YYYY-MM-DD" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="结束"><el-date-picker v-model="phaseForm.endDate" type="date" placeholder="计划结束" style="width:100%" value-format="YYYY-MM-DD" /></el-form-item></el-col>
        </el-row>
        <el-form-item label="备注"><el-input v-model="phaseForm.remark" type="textarea" :rows="2" maxlength="200" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button size="small" @click="phaseVisible = false">取消</el-button>
        <el-button type="primary" size="small" :loading="submitting" @click="handlePhaseSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Top, Bottom } from '@element-plus/icons-vue'
import { listProject, getProjectPhases, addPhase, updatePhase, deletePhase } from '@/api/project'

const projectList = ref([])
const selectedProjectId = ref(null)
const phases = ref([])
const submitting = ref(false)
const phaseVisible = ref(false)
const phaseTitle = ref('新增阶段')
const phaseFormRef = ref(null)

const phaseForm = reactive({ id: null, projectId: null, phaseName: '', phaseOrder: 1, startDate: '', endDate: '', progress: 0, status: 0, remark: '' })
const phaseRules = { phaseName: [{ required: true, message: '请输入阶段名称', trigger: 'blur' }] }

const sortedPhases = computed(() => [...phases.value].sort((a, b) => (a.phaseOrder || 0) - (b.phaseOrder || 0)))

const activeStep = computed(() => sortedPhases.value.filter(p => p.status === 2).length)
const totalDays = computed(() => {
  if (!sortedPhases.value.length) return 365
  const starts = sortedPhases.value.map(p => p.startDate ? new Date(p.startDate).getTime() : Infinity).filter(v => v !== Infinity)
  const ends = sortedPhases.value.map(p => p.endDate ? new Date(p.endDate).getTime() : -Infinity).filter(v => v !== -Infinity)
  const min = Math.min(...starts)
  const max = Math.max(...ends)
  return (max - min) / 86400000 || 365
})

function ganttStyle(p) {
  if (!p.startDate || !p.endDate || !totalDays.value) return { width: '0%', marginLeft: '0%' }
  const minAll = Math.min(...sortedPhases.value.map(x => x.startDate ? new Date(x.startDate).getTime() : Infinity).filter(v => v !== Infinity))
  const maxAll = Math.max(...sortedPhases.value.map(x => x.endDate ? new Date(x.endDate).getTime() : -Infinity).filter(v => v !== -Infinity))
  const range = maxAll - minAll || 1
  const start = new Date(p.startDate).getTime()
  const end = new Date(p.endDate).getTime()
  const left = ((start - minAll) / range) * 100
  const width = ((end - start) / range) * 100
  const color = p.status === 2 ? '#67c23a' : p.status === 1 ? '#1890ff' : '#c0c4cc'
  return { width: Math.max(width, 4) + '%', marginLeft: Math.max(left, 0) + '%', backgroundColor: color }
}

async function loadProjectList() {
  const res = await listProject({ page: 1, size: 999 })
  if (res.code === 200) projectList.value = res.data.records || res.data || []
}

async function handleProjectChange() {
  if (!selectedProjectId.value) { phases.value = []; return }
  await loadPhases()
}

async function loadPhases() {
  if (!selectedProjectId.value) return
  const res = await getProjectPhases(selectedProjectId.value)
  if (res.code === 200) phases.value = res.data || []
}

function handleAddPhase() {
  phaseTitle.value = '新增阶段'
  phaseForm.id = null; phaseForm.projectId = selectedProjectId.value
  phaseForm.phaseName = ''; phaseForm.phaseOrder = sortedPhases.value.length + 1
  phaseForm.startDate = ''; phaseForm.endDate = ''; phaseForm.progress = 0; phaseForm.status = 0; phaseForm.remark = ''
  phaseVisible.value = true
}

function handleEditPhase(row) {
  phaseTitle.value = '编辑阶段'
  Object.assign(phaseForm, {
    id: row.id, projectId: row.projectId, phaseName: row.phaseName || '',
    phaseOrder: row.phaseOrder || 1, startDate: row.startDate || '', endDate: row.endDate || '',
    progress: row.progress || 0, status: row.status ?? 0, remark: row.remark || ''
  })
  phaseVisible.value = true
}

async function handlePhaseSubmit() {
  if (!phaseFormRef.value) return
  try { await phaseFormRef.value.validate() } catch { return }
  submitting.value = true
  try {
    const data = { ...phaseForm }
    const res = data.id ? await updatePhase(data) : await addPhase(data)
    if (res.code === 200) { ElMessage.success(data.id ? '更新成功' : '新增成功'); phaseVisible.value = false; await loadPhases() }
  } finally { submitting.value = false }
}

function handleDeletePhase(row) {
  ElMessageBox.confirm('确认删除该阶段吗？', '提示', { type: 'warning' }).then(async () => {
    await deletePhase(row.id); await loadPhases()
  }).catch(() => {})
}

async function handleProgressChange(row, val) {
  await updatePhase({ id: row.id, projectId: row.projectId, phaseName: row.phaseName, phaseOrder: row.phaseOrder, startDate: row.startDate, endDate: row.endDate, progress: val, status: row.status })
}

async function handleStatusChange(row, val) {
  await updatePhase({ id: row.id, projectId: row.projectId, phaseName: row.phaseName, phaseOrder: row.phaseOrder, startDate: row.startDate, endDate: row.endDate, progress: row.progress, status: val })
}

async function movePhase(row, direction) {
  const list = [...sortedPhases.value]
  const idx = list.findIndex(p => p.id === row.id)
  if (idx < 0) return
  const target = idx + direction
  if (target < 0 || target >= list.length) return
  const tmp = list[idx].phaseOrder
  list[idx].phaseOrder = list[target].phaseOrder
  list[target].phaseOrder = tmp
  await Promise.all([
    updatePhase({ ...list[idx], phaseName: list[idx].phaseName }),
    updatePhase({ ...list[target], phaseName: list[target].phaseName })
  ])
  await loadPhases()
}

onMounted(() => { loadProjectList() })
</script>

<style scoped>
.progress-container { padding: 0; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.steps-wrapper { padding: 20px 0; overflow-x: auto; }
.gantt-wrapper { font-size: 13px; }
.gantt-header, .gantt-row { display: flex; align-items: center; padding: 6px 0; border-bottom: 1px solid #ebeef5; }
.gantt-header { font-weight: 600; color: #606266; background: #f5f7fa; padding: 8px 12px; }
.gantt-row { padding: 5px 12px; }
.g-col-name { width: 100px; flex-shrink: 0; }
.g-col-bar { flex: 1; height: 28px; position: relative; margin: 0 10px; }
.g-col-prog { width: 48px; flex-shrink: 0; text-align: right; }
.gantt-bar { height: 28px; line-height: 28px; border-radius: 4px; color: #fff; font-size: 12px; text-align: center; overflow: hidden; white-space: nowrap; padding: 0 6px; }
</style>
