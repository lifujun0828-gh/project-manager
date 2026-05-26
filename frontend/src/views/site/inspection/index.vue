<template>
  <div class="inspection-container">
    <el-card shadow="never">
      <el-form :inline="true" :model="queryParams" size="small">
        <el-form-item label="所属项目">
          <el-select v-model="queryParams.projectId" placeholder="请选择" clearable style="width: 180px">
            <el-option v-for="item in projectList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="巡检人员">
          <el-input v-model="queryParams.inspectorName" placeholder="请输入" clearable style="width: 140px" />
        </el-form-item>
        <el-form-item label="巡检日期">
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
        <el-form-item label="巡检结果">
          <el-select v-model="queryParams.result" placeholder="请选择" clearable style="width: 120px">
            <el-option label="正常" value="正常" />
            <el-option label="有问题" value="有问题" />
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
        <el-button type="primary" size="small" @click="handleAdd">新增巡检</el-button>
      </div>

      <el-table v-loading="loading" :data="tableData" row-key="id">
        <el-table-column label="所属项目" min-width="140" show-overflow-tooltip >
          <template #default="{ row }">{{ getProjName(row.projectId) }}</template>
        </el-table-column>
        <el-table-column prop="inspectorName" label="巡检人员" width="100" />
        <el-table-column prop="inspectDate" label="巡检日期" width="120" />
        <el-table-column prop="location" label="巡检位置" min-width="140" show-overflow-tooltip />
        <el-table-column prop="content" label="内容" min-width="180" show-overflow-tooltip>
          <template #default="{ row }">
            {{ row.content ? row.content.substring(0, 30) + (row.content.length > 30 ? '...' : '') : '' }}
          </template>
        </el-table-column>
        <el-table-column prop="result" label="巡检结果" width="100">
          <template #default="{ row }">
            <el-tag :type="row.result === '正常' ? 'success' : 'danger'" size="small">
              {{ row.result || '未知' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="现场照片" width="100">
          <template #default="{ row }">
            <el-button v-if="row.imageUrls" link type="primary" size="small" @click="handlePreviewImages(row)">查看</el-button>
            <span v-else>-</span>
          </template>
        </el-table-column>
                <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }"><el-tag :type="row.status===0?'success':'danger'" size="small">{{ row.status===0?'正常':'有问题' }}</el-tag></template>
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px" :close-on-click-modal="false" @closed="handleDialogClosed">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px" size="small">
        <el-form-item label="所属项目" prop="projectId">
          <el-select v-model="form.projectId" placeholder="请选择项目" style="width: 100%">
            <el-option v-for="item in projectList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="巡检位置" prop="location">
          <el-input v-model="form.location" placeholder="请输入巡检位置" />
        </el-form-item>
        <el-form-item label="巡检内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="3" placeholder="请输入巡检内容" />
        </el-form-item>
        <el-form-item label="巡检结果" prop="result">
          <el-radio-group v-model="form.result">
            <el-radio label="正常">正常</el-radio>
            <el-radio label="有问题">有问题</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="现场照片">
          <el-input v-model="form.imageUrls" placeholder="图片URL，多个用英文逗号分隔" />
        </el-form-item>
        <el-form-item label="巡检日期" prop="inspectDate">
          <el-date-picker v-model="form.inspectDate" type="date" placeholder="请选择" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button size="small" @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" size="small" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="imageVisible" title="现场照片" width="700px" :close-on-click-modal="false">
      <div v-if="imageList.length" class="image-preview-wrap">
        <el-image v-for="(url, idx) in imageList" :key="idx" :src="url" :preview-src-list="imageList" :initial-index="idx" fit="cover" style="width: 200px; height: 160px; margin: 6px" />
      </div>
      <el-empty v-else description="暂无照片" :image-size="80" />
      <template #footer>
        <el-button size="small" @click="imageVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import Pagination from '@/components/Pagination.vue'
import { getInspectionList, addInspection, updateInspection, deleteInspection } from '@/api/site'
import { getProjectList } from '@/api/project'

const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增巡检')
const formRef = ref(null)
const tableData = ref([])
const total = ref(0)
const projectList = ref([])
const imageVisible = ref(false)
const imageList = ref([])

const queryParams = reactive({
  page: 1,
  size: 10,
  projectId: null,
  inspectorName: '',
  dateRange: null,
  result: ''
})

const form = reactive({
  id: null,
  projectId: null,
  location: '',
  content: '',
  result: '正常',
  imageUrls: '',
  inspectDate: ''
})

const rules = {
  projectId: [{ required: true, message: '请选择所属项目', trigger: 'change' }],
  location: [{ required: true, message: '请输入巡检位置', trigger: 'blur' }]
}

function getProjName(id) { const p = projectList.value.find(i => i.id === id); return p ? p.name : '' }

function loadProjectList() {
  getProjectList({ size: 999 }).then(res => {
    if (res.code === 200) {
      projectList.value = res.data.records || res.data.records || res.data || []
    }
  })
}

function loadTableData() {
  loading.value = true
  const params = { page: queryParams.page, size: queryParams.size }
  if (queryParams.projectId) params.projectId = queryParams.projectId
  if (queryParams.inspectorName) params.inspectorName = queryParams.inspectorName
  if (queryParams.result) params.result = queryParams.result
  if (queryParams.dateRange && queryParams.dateRange.length === 2) {
    params.startDate = queryParams.dateRange[0]
    params.endDate = queryParams.dateRange[1]
  }
  getInspectionList(params).then(res => {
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
  queryParams.projectId = null
  queryParams.inspectorName = ''
  queryParams.dateRange = null
  queryParams.result = ''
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
  form.location = ''
  form.content = ''
  form.result = '正常'
  form.imageUrls = ''
  form.inspectDate = ''
}

function handleAdd() {
  dialogTitle.value = '新增巡检'
  resetForm()
  dialogVisible.value = true
}

function handleEdit(row) {
  dialogTitle.value = '编辑巡检'
  form.id = row.id
  form.projectId = row.projectId
  form.location = row.location || ''
  form.content = row.content || ''
  form.result = row.result || '正常'
  form.imageUrls = row.imageUrls || ''
  form.inspectDate = row.inspectDate || ''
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
    if (data.imageUrls) {
      data.imageUrls = data.imageUrls.split(',').map(s => s.trim()).filter(Boolean).join(',')
    }
    const apiCall = data.id ? updateInspection : addInspection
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
  ElMessageBox.confirm('确认删除该巡检记录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    deleteInspection(row.id).then(res => {
      if (res.code === 200) {
        ElMessage.success('删除成功')
        loadTableData()
      }
    })
  }).catch(() => {})
}

function handlePreviewImages(row) {
  if (row.imageUrls) {
    imageList.value = row.imageUrls.split(',').map(s => s.trim()).filter(Boolean)
    imageVisible.value = true
  }
}

onMounted(() => {
  loadProjectList()
  loadTableData()
})
</script>

<style scoped>
.inspection-container {
  padding: 0;
}
.table-operations {
  margin-bottom: 12px;
}
.image-preview-wrap {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
}
</style>
