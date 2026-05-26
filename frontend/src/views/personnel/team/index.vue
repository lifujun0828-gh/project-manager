<template>
  <div class="team-container">
    <el-card shadow="never">
      <el-form :inline="true" :model="queryParams" size="small">
        <el-form-item label="班组名称">
          <el-input v-model="queryParams.teamName" placeholder="请输入班组名称" clearable style="width: 160px" />
        </el-form-item>
        <el-form-item label="负责人">
          <el-input v-model="queryParams.leader" placeholder="请输入负责人" clearable style="width: 140px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">搜索</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never" style="margin-top: 12px">
      <div class="table-operations">
        <el-button type="primary" size="small" @click="handleAdd">新增班组</el-button>
        <el-button type="danger" size="small" :disabled="!selectedIds.length" @click="handleBatchDelete">批量删除</el-button>
      </div>

      <el-table v-loading="loading" :data="tableData" row-key="id" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="50" />
        <el-table-column prop="teamName" label="班组名称" min-width="140" show-overflow-tooltip />
        <el-table-column prop="leader" label="负责人" width="120" />
        <el-table-column prop="leaderPhone" label="联系电话" width="130" />
        <el-table-column prop="workerCount" label="人数" width="80" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" min-width="160" show-overflow-tooltip />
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px" :close-on-click-modal="false" @closed="handleDialogClosed">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px" size="small">
        <el-form-item label="班组名称" prop="teamName">
          <el-input v-model="form.teamName" placeholder="请输入班组名称" maxlength="50" />
        </el-form-item>
        <el-form-item label="负责人">
          <el-input v-model="form.leader" placeholder="请输入负责人姓名" maxlength="30" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="form.leaderPhone" placeholder="请输入联系电话" maxlength="11" />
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import Pagination from '@/components/Pagination.vue'
import { listTeam, getTeam, addTeam, updateTeam, deleteTeam } from '@/api/personnel'

const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增班组')
const formRef = ref(null)
const tableData = ref([])
const total = ref(0)
const selectedIds = ref([])

const queryParams = reactive({
  page: 1,
  size: 10,
  teamName: '',
  leader: ''
})

const form = reactive({
  id: null,
  teamName: '',
  leader: '',
  leaderPhone: '',
  status: 1,
  remark: ''
})

const rules = {
  teamName: [{ required: true, message: '请输入班组名称', trigger: 'blur' }]
}

function loadTableData() {
  loading.value = true
  const params = { page: queryParams.page, size: queryParams.size }
  if (queryParams.teamName) params.teamName = queryParams.teamName
  if (queryParams.leader) params.leader = queryParams.leader

  listTeam(params).then(res => {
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
  queryParams.teamName = ''
  queryParams.leader = ''
  handleQuery()
}

function handleSelectionChange(selection) {
  selectedIds.value = selection.map(i => i.id)
}

function handlePagination({ page, limit }) {
  queryParams.page = page
  queryParams.size = limit
  loadTableData()
}

function resetForm() {
  form.id = null
  form.teamName = ''
  form.leader = ''
  form.leaderPhone = ''
  form.status = 1
  form.remark = ''
}

function handleAdd() {
  dialogTitle.value = '新增班组'
  resetForm()
  dialogVisible.value = true
}

function handleEdit(row) {
  dialogTitle.value = '编辑班组'
  getTeam(row.id).then(res => {
    if (res.code === 200) {
      const data = res.data
      form.id = data.id
      form.teamName = data.teamName || ''
      form.leader = data.leader || ''
      form.leaderPhone = data.leaderPhone || ''
      form.status = data.status !== undefined ? data.status : 1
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
    if (data.id) {
      const res = await updateTeam(data)
      if (res.code === 200) {
        ElMessage.success('更新成功')
        dialogVisible.value = false
        loadTableData()
      }
    } else {
      const res = await addTeam(data)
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
  ElMessageBox.confirm('确认删除该班组吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    deleteTeam(row.id).then(res => {
      if (res.code === 200) {
        ElMessage.success('删除成功')
        loadTableData()
      }
    })
  }).catch(() => {})
}

function handleBatchDelete() {
  if (!selectedIds.value.length) return
  ElMessageBox.confirm(`确认删除选中的 ${selectedIds.value.length} 个班组吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    deleteTeam(selectedIds.value.join(',')).then(res => {
      if (res.code === 200) {
        ElMessage.success('删除成功')
        selectedIds.value = []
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
.team-container {
  padding: 0;
}
.table-operations {
  margin-bottom: 12px;
}
</style>
