<template>
  <div class="dept-container">
    <el-card shadow="never">
      <div class="table-operations">
        <el-button type="primary" size="small" @click="handleAdd(null)">新增根部门</el-button>
        <el-button size="small" @click="expandAll">展开全部</el-button>
        <el-button size="small" @click="collapseAll">折叠全部</el-button>
      </div>

      <el-table
        ref="tableRef"
        v-loading="loading"
        :data="tableData"
        row-key="id"
        :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
        :default-expand-all="isExpandAll"
      >
        <el-table-column prop="deptName" label="部门名称" min-width="180" show-overflow-tooltip />
        <el-table-column label="所属组织" width="120"><template #default="{ row }">{{ getOrgName(row.orgId) }}</template></el-table-column>
        <el-table-column prop="leader" label="负责人" min-width="100" show-overflow-tooltip />
        <el-table-column prop="phone" label="联系电话" min-width="120" />
        <el-table-column prop="sortOrder" label="排序" width="70" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '正常' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" min-width="160" show-overflow-tooltip />
        <el-table-column label="操作" width="260" fixed="right" align="center">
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
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px" size="small">
        <el-form-item label="上级部门" prop="parentId">
          <el-tree-select
            v-model="form.parentId"
            :data="deptTreeSelect"
            :props="{ label: 'deptName', value: 'id', children: 'children' }"
            check-strictly
            clearable
            placeholder="请选择上级部门（不选则为根部门）"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="所属组织" prop="orgId">
          <el-select v-model="form.orgId" placeholder="请选择组织" clearable style="width:100%">
            <el-option v-for="o in orgList" :key="o.id" :label="o.orgName" :value="o.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="部门名称" prop="deptName">
          <el-input v-model="form.deptName" placeholder="请输入部门名称" maxlength="30" />
        </el-form-item>
        <el-form-item label="负责人" prop="leader">
          <el-input v-model="form.leader" placeholder="请输入负责人" maxlength="20" />
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入联系电话" maxlength="20" />
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="form.sortOrder" :min="0" :max="999" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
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
  listDept, getDept, addDept, updateDept, deleteDept, getDeptTree
} from '@/api/system'
import { getOrgList } from '@/api/system'

const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增部门')
const formRef = ref(null)
const tableRef = ref(null)
const tableData = ref([])
const isExpandAll = ref(true)
const deptTreeSelect = ref([])
const orgList = ref([])

const form = reactive({
  id: null,
  parentId: null,
  orgId: null,
  deptName: '',
  leader: '',
  phone: '',
  sortOrder: 0,
  status: 1
})

const rules = {
  deptName: [{ required: true, message: '请输入部门名称', trigger: 'blur' }]
}

function buildTree(list, parentId) {
  const tree = []
  for (const item of list) {
    if (item.parentId === parentId || (parentId === undefined && !item.parentId)) {
      const children = buildTree(list, item.id)
      const node = { ...item }
      if (children.length) node.children = children
      tree.push(node)
    }
  }
  return tree
}

function loadDeptTreeSelect() {
  getDeptTree().then(res => {
    if (res.code === 200) { deptTreeSelect.value = res.data || [] }
  })
}

function loadTableData() {
  loading.value = true
  listDept().then(res => {
    if (res.code === 200) {
      const list = res.data.records || res.data || []
      tableData.value = buildTree(list, 0)
    }
  }).finally(() => { loading.value = false })
}

function expandAll() {
  isExpandAll.value = true
}

function collapseAll() {
  isExpandAll.value = false
}

function resetForm() {
  form.id = null
  form.parentId = null
  form.orgId = null
  form.deptName = ''
  form.leader = ''
  form.phone = ''
  form.sortOrder = 0
  form.status = 1
}

function handleAdd(parentRow) {
  dialogTitle.value = parentRow ? `新增子部门（父：${parentRow.deptName}）` : '新增根部门'
  resetForm()
  if (parentRow) {
    form.parentId = parentRow.id
  }
  dialogVisible.value = true
}

function handleEdit(row) {
  dialogTitle.value = '编辑部门'
  getDept(row.id).then(res => {
    if (res.code === 200) {
      const data = res.data
      form.id = data.id
      form.parentId = data.parentId || null
      form.orgId = data.orgId || null
      form.deptName = data.deptName || ''
      form.leader = data.leader || ''
      form.phone = data.phone || ''
      form.sortOrder = data.sortOrder || 0
      form.status = data.status === undefined ? 1 : data.status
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
      const res = await updateDept(data)
      if (res.code === 200) {
        ElMessage.success('更新成功')
        dialogVisible.value = false
        loadTableData()
      }
    } else {
      const res = await addDept(data)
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
  ElMessageBox.confirm('确认删除该部门吗？删除后子部门也会被删除。', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    deleteDept(row.id).then(res => {
      if (res.code === 200) {
        ElMessage.success('删除成功')
        loadTableData()
      }
    })
  }).catch(() => {})
}

function getOrgName(id) { const o = orgList.value.find(i => i.id === id); return o ? o.orgName : '' }

async function loadOrgList() {
  const res = await getOrgList()
  if (res.code === 200) orgList.value = res.data || []
}

onMounted(() => {
  loadOrgList()
  loadDeptTreeSelect()
  loadTableData()
})
</script>

<style scoped>
.dept-container {
  padding: 0;
}
.table-operations {
  margin-bottom: 12px;
}
</style>
