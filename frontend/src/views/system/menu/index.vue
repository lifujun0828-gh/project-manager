<template>
  <div class="menu-container">
    <el-card shadow="never">
      <el-form :inline="true" :model="queryParams" size="small">
        <el-form-item label="菜单名称">
          <el-input v-model="queryParams.menuName" placeholder="请输入菜单名称" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">搜索</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never" style="margin-top: 12px">
      <div class="table-operations">
        <el-button type="primary" size="small" @click="handleAdd(null)">新增根菜单</el-button>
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
        <el-table-column prop="menuName" label="菜单名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="icon" label="图标" width="80">
          <template #default="{ row }">
            <el-icon v-if="row.icon"><component :is="row.icon" /></el-icon>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="path" label="路由地址" min-width="140" show-overflow-tooltip />
        <el-table-column prop="component" label="组件路径" min-width="160" show-overflow-tooltip />
        <el-table-column prop="menuType" label="菜单类型" width="90">
          <template #default="{ row }">
            <el-tag v-if="row.menuType === 'DIR'" size="small">目录</el-tag>
            <el-tag v-else-if="row.menuType === 'MENU'" type="success" size="small">菜单</el-tag>
            <el-tag v-else-if="row.menuType === 'BTN'" type="warning" size="small">按钮</el-tag>
            <el-tag v-else size="small">-</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="perms" label="权限标识" min-width="140" show-overflow-tooltip />
        <el-table-column prop="sortOrder" label="排序" width="70" />
        <el-table-column prop="visible" label="可见" width="70">
          <template #default="{ row }">
            <el-switch :model-value="row.visible === 1" disabled size="small" />
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="70">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '正常' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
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
      width="600px"
      :close-on-click-modal="false"
      @closed="handleDialogClosed"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px" size="small">
        <el-form-item label="上级菜单" prop="parentId">
          <el-tree-select
            v-model="form.parentId"
            :data="menuTreeSelect"
            :props="{ label: 'menuName', value: 'id', children: 'children' }"
            check-strictly
            clearable
            placeholder="请选择上级菜单（不选则为根菜单）"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="菜单类型" prop="menuType">
          <el-radio-group v-model="form.menuType">
            <el-radio label="DIR">目录</el-radio>
            <el-radio label="MENU">菜单</el-radio>
            <el-radio label="BTN">按钮</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="菜单名称" prop="menuName">
          <el-input v-model="form.menuName" placeholder="请输入菜单名称" maxlength="30" />
        </el-form-item>
        <el-form-item v-if="form.menuType !== 'BTN'" label="路由地址" prop="path">
          <el-input v-model="form.path" placeholder="请输入路由地址" maxlength="200" />
        </el-form-item>
        <el-form-item v-if="form.menuType === 'MENU'" label="组件路径" prop="component">
          <el-input v-model="form.component" placeholder="请输入组件路径" maxlength="200" />
        </el-form-item>
        <el-form-item label="菜单图标" prop="icon">
          <el-input v-model="form.icon" placeholder="请输入图标名称" maxlength="50">
            <template #append>
              <el-icon v-if="form.icon" :size="16"><component :is="form.icon" /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="权限标识" prop="perms">
          <el-input v-model="form.perms" placeholder="请输入权限标识" maxlength="100" />
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="form.sortOrder" :min="0" :max="999" />
        </el-form-item>
        <el-form-item label="可见" prop="visible">
          <el-switch v-model="form.visible" :active-value="1" :inactive-value="0" />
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
import Pagination from '@/components/Pagination.vue'
import {
  listMenu, getMenuTree, getMenu, addMenu, updateMenu, deleteMenu
} from '@/api/system'

const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增菜单')
const formRef = ref(null)
const tableRef = ref(null)
const tableData = ref([])
const isExpandAll = ref(true)
const menuTreeSelect = ref([])

const queryParams = reactive({
  menuName: ''
})

const form = reactive({
  id: null,
  parentId: null,
  menuName: '',
  menuType: 'MENU',
  path: '',
  component: '',
  icon: '',
  perms: '',
  sortOrder: 0,
  visible: 1,
  status: 1
})

const rules = {
  menuName: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }],
  menuType: [{ required: true, message: '请选择菜单类型', trigger: 'change' }]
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

function loadMenuTreeSelect() {
  getMenuTree().then(res => {
    if (res.code === 200) { menuTreeSelect.value = res.data || [] }
  })
}

function loadTableData() {
  loading.value = true
  const params = {}
  if (queryParams.menuName) params.menuName = queryParams.menuName

  listMenu(params).then(res => {
    if (res.code === 200) {
      const list = res.data.records || res.data || []
      tableData.value = buildTree(list, 0)
    }
  }).finally(() => { loading.value = false })
}

function handleQuery() {
  loadTableData()
}

function resetQuery() {
  queryParams.menuName = ''
  loadTableData()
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
  form.menuName = ''
  form.menuType = 'MENU'
  form.path = ''
  form.component = ''
  form.icon = ''
  form.perms = ''
  form.sortOrder = 0
  form.visible = 1
  form.status = 1
}

function handleAdd(parentRow) {
  dialogTitle.value = parentRow ? `新增子菜单（父：${parentRow.menuName}）` : '新增根菜单'
  resetForm()
  if (parentRow) {
    form.parentId = parentRow.id
  }
  dialogVisible.value = true
}

function handleEdit(row) {
  dialogTitle.value = '编辑菜单'
  getMenu(row.id).then(res => {
    if (res.code === 200) {
      const data = res.data
      form.id = data.id
      form.parentId = data.parentId || null
      form.menuName = data.menuName || ''
      form.menuType = data.menuType || 'MENU'
      form.path = data.path || ''
      form.component = data.component || ''
      form.icon = data.icon || ''
      form.perms = data.perms || ''
      form.sortOrder = data.sortOrder || 0
      form.visible = data.visible === undefined ? 1 : data.visible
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
      const res = await updateMenu(data)
      if (res.code === 200) {
        ElMessage.success('更新成功')
        dialogVisible.value = false
        loadTableData()
      }
    } else {
      const res = await addMenu(data)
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
  ElMessageBox.confirm('确认删除该菜单吗？删除后子菜单也会被删除。', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    deleteMenu(row.id).then(res => {
      if (res.code === 200) {
        ElMessage.success('删除成功')
        loadTableData()
      }
    })
  }).catch(() => {})
}

onMounted(() => {
  loadMenuTreeSelect()
  loadTableData()
})
</script>

<style scoped>
.menu-container {
  padding: 0;
}
.table-operations {
  margin-bottom: 12px;
}
</style>
