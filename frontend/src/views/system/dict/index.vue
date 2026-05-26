<template>
  <div class="dict-container">
    <el-row :gutter="8">
      <el-col :span="8">
        <el-card shadow="never" class="left-panel">
          <template #header>
            <div class="card-header">
              <span>字典类型</span>
              <el-button type="primary" size="small" @click="handleTypeAdd">新增</el-button>
            </div>
          </template>
          <el-form :inline="true" :model="typeQuery" size="small">
            <el-form-item>
              <el-input v-model="typeQuery.dictName" placeholder="字典名称" clearable style="width: 140px" />
            </el-form-item>
            <el-form-item>
              <el-button @click="loadTypeData">搜索</el-button>
            </el-form-item>
          </el-form>
          <el-table
            v-loading="typeLoading"
            :data="typeData"
            row-key="id"
            highlight-current-row
            size="small"
            @row-click="handleTypeClick"
          >
            <el-table-column prop="dictName" label="字典名称" show-overflow-tooltip />
            <el-table-column prop="dictCode" label="字典编码" show-overflow-tooltip />
            <el-table-column prop="status" label="状态" width="60">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
                  {{ row.status === 1 ? '正常' : '停用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="180" fixed="right" align="center">
              <template #default="{ row }"><el-button link type="primary" size="small" @click.stop="handleTypeEdit(row)">编辑</el-button>
                <el-button link type="danger" size="small" @click.stop="handleTypeDelete(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>

      <el-col :span="16">
        <el-card shadow="never" class="right-panel">
          <template #header>
            <div class="card-header">
              <span>字典数据 {{ currentType ? `[${currentType.dictName}]` : '' }}</span>
              <el-button type="primary" size="small" :disabled="!currentType" @click="handleDataAdd">新增</el-button>
            </div>
          </template>
          <div v-if="!currentType" class="empty-tip">请选择左侧字典类型</div>
          <template v-else>
            <el-table v-loading="dataLoading" :data="dataList" row-key="id" size="small">
              <el-table-column prop="dictLabel" label="字典标签" min-width="120" show-overflow-tooltip />
              <el-table-column prop="dictValue" label="字典键值" min-width="100" show-overflow-tooltip />
              <el-table-column prop="sortOrder" label="排序" width="70" />
              <el-table-column prop="cssClass" label="样式属性" width="100" show-overflow-tooltip />
              <el-table-column prop="isDefault" label="默认" width="70">
                <template #default="{ row }">
                  <el-tag :type="row.isDefault === 1 ? 'success' : 'info'" size="small">
                    {{ row.isDefault === 1 ? '是' : '否' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="70">
                <template #default="{ row }">
                  <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
                    {{ row.status === 1 ? '正常' : '停用' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="180" fixed="right" align="center">
                <template #default="{ row }"><el-button link type="primary" size="small" @click="handleDataEdit(row)">编辑</el-button>
                  <el-button link type="danger" size="small" @click="handleDataDelete(row)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </template>
        </el-card>
      </el-col>
    </el-row>

    <el-dialog
      v-model="typeDialogVisible"
      :title="typeDialogTitle"
      width="500px"
      :close-on-click-modal="false"
      @closed="handleTypeDialogClosed"
    >
      <el-form ref="typeFormRef" :model="typeForm" :rules="typeRules" label-width="80px" size="small">
        <el-form-item label="字典名称" prop="dictName">
          <el-input v-model="typeForm.dictName" placeholder="请输入字典名称" maxlength="30" />
        </el-form-item>
        <el-form-item label="字典编码" prop="dictCode">
          <el-input v-model="typeForm.dictCode" placeholder="请输入字典编码" maxlength="30" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-switch v-model="typeForm.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="typeForm.remark" type="textarea" :rows="3" placeholder="请输入备注" maxlength="200" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button size="small" @click="typeDialogVisible = false">取消</el-button>
        <el-button type="primary" size="small" :loading="submitting" @click="handleTypeSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="dataDialogVisible"
      :title="dataDialogTitle"
      width="550px"
      :close-on-click-modal="false"
      @closed="handleDataDialogClosed"
    >
      <el-form ref="dataFormRef" :model="dataForm" :rules="dataRules" label-width="80px" size="small">
        <el-form-item label="字典标签" prop="dictLabel">
          <el-input v-model="dataForm.dictLabel" placeholder="请输入字典标签" maxlength="30" />
        </el-form-item>
        <el-form-item label="字典键值" prop="dictValue">
          <el-input v-model="dataForm.dictValue" placeholder="请输入字典键值" maxlength="30" />
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="dataForm.sortOrder" :min="0" :max="999" />
        </el-form-item>
        <el-form-item label="样式属性" prop="cssClass">
          <el-input v-model="dataForm.cssClass" placeholder="请输入样式属性" maxlength="50" />
        </el-form-item>
        <el-form-item label="回显样式" prop="listClass">
          <el-input v-model="dataForm.listClass" placeholder="请输入回显样式" maxlength="50" />
        </el-form-item>
        <el-form-item label="是否默认" prop="isDefault">
          <el-switch v-model="dataForm.isDefault" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-switch v-model="dataForm.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="dataForm.remark" type="textarea" :rows="3" placeholder="请输入备注" maxlength="200" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button size="small" @click="dataDialogVisible = false">取消</el-button>
        <el-button type="primary" size="small" :loading="submitting" @click="handleDataSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  listDictType, getDictType, addDictType, updateDictType, deleteDictType,
  listDictData, getDictData, addDictData, updateDictData, deleteDictData
} from '@/api/system'

const submitting = ref(false)

const typeLoading = ref(false)
const typeData = ref([])
const currentType = ref(null)

const typeQuery = reactive({
  dictName: ''
})

const typeForm = reactive({
  id: null,
  dictName: '',
  dictCode: '',
  status: 1,
  remark: ''
})

const typeRules = {
  dictName: [{ required: true, message: '请输入字典名称', trigger: 'blur' }],
  dictCode: [{ required: true, message: '请输入字典编码', trigger: 'blur' }]
}

const typeDialogVisible = ref(false)
const typeDialogTitle = ref('新增字典类型')
const typeFormRef = ref(null)

const dataLoading = ref(false)
const dataList = ref([])

const dataForm = reactive({
  id: null,
  dictLabel: '',
  dictValue: '',
  sortOrder: 0,
  cssClass: '',
  listClass: '',
  isDefault: 0,
  status: 1,
  remark: ''
})

const dataRules = {
  dictLabel: [{ required: true, message: '请输入字典标签', trigger: 'blur' }],
  dictValue: [{ required: true, message: '请输入字典键值', trigger: 'blur' }]
}

const dataDialogVisible = ref(false)
const dataDialogTitle = ref('新增字典数据')
const dataFormRef = ref(null)

function loadTypeData() {
  typeLoading.value = true
  const params = {}
  if (typeQuery.dictName) params.dictName = typeQuery.dictName
  listDictType(params).then(res => {
    if (res.code === 200) {
      typeData.value = res.data.records || res.data || []
    }
  }).finally(() => { typeLoading.value = false })
}

function handleTypeClick(row) {
  currentType.value = row
  loadDataList(row.id)
}

function loadDataList(typeId) {
  dataLoading.value = true
  listDictData({ typeId }).then(res => {
    if (res.code === 200) {
      dataList.value = res.data || []
    }
  }).finally(() => { dataLoading.value = false })
}

function resetTypeForm() {
  typeForm.id = null
  typeForm.dictName = ''
  typeForm.dictCode = ''
  typeForm.status = 1
  typeForm.remark = ''
}

function handleTypeAdd() {
  typeDialogTitle.value = '新增字典类型'
  resetTypeForm()
  typeDialogVisible.value = true
}

async function handleTypeEdit(row) {
  typeDialogTitle.value = '编辑字典类型'
  const res = await getDictType(row.id)
  if (res.code === 200) {
    const data = res.data
    typeForm.id = data.id
    typeForm.dictName = data.dictName || ''
    typeForm.dictCode = data.dictCode || ''
    typeForm.status = data.status === undefined ? 1 : data.status
    typeForm.remark = data.remark || ''
    typeDialogVisible.value = true
  }
}

function handleTypeDialogClosed() {
  typeFormRef.value?.resetFields()
}

async function handleTypeSubmit() {
  if (!typeFormRef.value) return
  try { await typeFormRef.value.validate() } catch { return }
  submitting.value = true
  try {
    const data = { ...typeForm }
    const res = data.id ? await updateDictType(data) : await addDictType(data)
    if (res.code === 200) {
      ElMessage.success(data.id ? '更新成功' : '新增成功')
      typeDialogVisible.value = false
      loadTypeData()
    }
  } finally { submitting.value = false }
}

function handleTypeDelete(row) {
  ElMessageBox.confirm('确认删除该字典类型吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    deleteDictType(row.id).then(res => {
      if (res.code === 200) {
        ElMessage.success('删除成功')
        if (currentType.value?.id === row.id) { currentType.value = null; dataList.value = [] }
        loadTypeData()
      }
    })
  }).catch(() => {})
}

function resetDataForm() {
  dataForm.id = null
  dataForm.dictLabel = ''
  dataForm.dictValue = ''
  dataForm.sortOrder = 0
  dataForm.cssClass = ''
  dataForm.listClass = ''
  dataForm.isDefault = 0
  dataForm.status = 1
  dataForm.remark = ''
}

function handleDataAdd() {
  if (!currentType.value) return
  dataDialogTitle.value = '新增字典数据'
  resetDataForm()
  dataDialogVisible.value = true
}

async function handleDataEdit(row) {
  dataDialogTitle.value = '编辑字典数据'
  const res = await getDictData(row.id)
  if (res.code === 200) {
    const data = res.data
    dataForm.id = data.id
    dataForm.dictLabel = data.dictLabel || ''
    dataForm.dictValue = data.dictValue || ''
    dataForm.sortOrder = data.sortOrder || 0
    dataForm.cssClass = data.cssClass || ''
    dataForm.listClass = data.listClass || ''
    dataForm.isDefault = data.isDefault === undefined ? 0 : data.isDefault
    dataForm.status = data.status === undefined ? 1 : data.status
    dataForm.remark = data.remark || ''
    dataDialogVisible.value = true
  }
}

function handleDataDialogClosed() {
  dataFormRef.value?.resetFields()
}

async function handleDataSubmit() {
  if (!dataFormRef.value) return
  try { await dataFormRef.value.validate() } catch { return }
  submitting.value = true
  try {
    const data = { ...dataForm, dictTypeId: currentType.value.id }
    const res = data.id ? await updateDictData(data) : await addDictData(data)
    if (res.code === 200) {
      ElMessage.success(data.id ? '更新成功' : '新增成功')
      dataDialogVisible.value = false
      loadDataList(currentType.value.id)
    }
  } finally { submitting.value = false }
}

function handleDataDelete(row) {
  ElMessageBox.confirm('确认删除该字典数据吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    deleteDictData(row.id).then(res => {
      if (res.code === 200) {
        ElMessage.success('删除成功')
        loadDataList(currentType.value.id)
      }
    })
  }).catch(() => {})
}

onMounted(() => {
  loadTypeData()
})
</script>

<style scoped>
.dict-container {
  padding: 0;
}
.left-panel {
  min-height: 520px;
}
.right-panel {
  min-height: 520px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.empty-tip {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 300px;
  color: #909399;
  font-size: 14px;
}
</style>
