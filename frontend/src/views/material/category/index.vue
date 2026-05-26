<template>
  <div class="category-container">
    <el-card shadow="never">
      <div class="table-operations">
        <el-button type="primary" size="small" @click="handleAdd(null)">新增根节点</el-button>
        <el-button size="small" @click="toggleExpandAll">
          {{ expandAll ? '折叠全部' : '展开全部' }}
        </el-button>
      </div>
    </el-card>

    <el-card shadow="never" style="margin-top: 12px">
      <el-table
        v-loading="loading"
        :data="tableData"
        row-key="id"
        :tree-props="{ children: 'children' }"
        :default-expand-all="expandAll"
        border
      >
        <el-table-column prop="categoryName" label="分类名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="sortOrder" label="排序" width="80" align="center" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '正常' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="140" show-overflow-tooltip />
        <el-table-column prop="createTime" label="创建时间" min-width="160" show-overflow-tooltip />
        <el-table-column label="操作" width="220" fixed="right" align="center">
          <template #default="{ row }"><el-button link type="primary" size="small" @click="handleAdd(row)">新增子级</el-button>
            <el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="550px"
      :close-on-click-modal="false"
      @closed="handleDialogClosed"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" size="small">
        <el-form-item label="上级分类" prop="parentId">
          <el-tree-select
            v-model="form.parentId"
            :data="categoryTree"
            :props="{ label: 'categoryName', value: 'id', children: 'children' }"
            check-strictly
            clearable
            placeholder="不选则为根节点"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="分类名称" prop="categoryName">
          <el-input v-model="form.categoryName" placeholder="请输入分类名称" maxlength="50" />
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="form.sortOrder" :min="0" :max="999" style="width: 100%" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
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
import {
  listCategory, getCategory, addCategory, updateCategory, deleteCategory, getCategoryTree
} from '@/api/material'

const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增分类')
const formRef = ref(null)
const tableData = ref([])
const categoryTree = ref([])
const expandAll = ref(false)

const form = reactive({
  id: null,
  parentId: null,
  categoryName: '',
  sortOrder: 0,
  status: 1,
  remark: ''
})

const rules = {
  categoryName: [{ required: true, message: '请输入分类名称', trigger: 'blur' }],
  sortOrder: [{ required: true, message: '请输入排序', trigger: 'blur' }]
}

function loadCategoryTree() {
  getCategoryTree().then(res => {
    if (res.code === 200) { categoryTree.value = res.data || [] }
  })
}

function loadTableData() {
  loading.value = true
  listCategory().then(res => {
    if (res.code === 200) {
      tableData.value = res.data.records || res.data || []
    }
  }).finally(() => { loading.value = false })
}

function buildTreeLabel(tree) {
  return (tree || []).map(item => ({
    ...item,
    label: item.categoryName || item.label,
    children: item.children ? buildTreeLabel(item.children) : undefined
  }))
}

function toggleExpandAll() {
  expandAll.value = !expandAll.value
}

function resetForm() {
  form.id = null
  form.parentId = null
  form.categoryName = ''
  form.sortOrder = 0
  form.status = 1
  form.remark = ''
}

function handleAdd(parentRow) {
  dialogTitle.value = parentRow ? '新增子分类' : '新增根分类'
  resetForm()
  if (parentRow) {
    form.parentId = parentRow.id
  }
  dialogVisible.value = true
}

function handleEdit(row) {
  dialogTitle.value = '编辑分类'
  getCategory(row.id).then(res => {
    if (res.code === 200) {
      const data = res.data
      form.id = data.id
      form.parentId = data.parentId || null
      form.categoryName = data.categoryName || ''
      form.sortOrder = data.sortOrder || 0
      form.status = data.status === undefined ? 1 : data.status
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
    const apiCall = data.id ? updateCategory : addCategory
    const res = await apiCall(data)
    if (res.code === 200) {
      ElMessage.success(data.id ? '更新成功' : '新增成功')
      dialogVisible.value = false
      loadCategoryTree()
      loadTableData()
    }
  } finally {
    submitting.value = false
  }
}

function handleDelete(row) {
  ElMessageBox.confirm('确认删除该分类吗？若存在子分类将一并删除。', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    deleteCategory(row.id).then(res => {
      if (res.code === 200) {
        ElMessage.success('删除成功')
        loadCategoryTree()
        loadTableData()
      }
    })
  }).catch(() => {})
}

onMounted(() => {
  loadCategoryTree()
  loadTableData()
})
</script>

<style scoped>
.category-container {
  padding: 0;
}
.table-operations {
  margin-bottom: 0;
}
</style>
