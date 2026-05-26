<template>
  <div class="user-container">
    <el-card shadow="never">
      <el-form :inline="true" :model="queryParams" size="small">
        <el-form-item label="用户名"><el-input v-model="queryParams.username" placeholder="请输入" clearable style="width:140px" /></el-form-item>
        <el-form-item label="姓名"><el-input v-model="queryParams.realName" placeholder="请输入" clearable style="width:140px" /></el-form-item>
        <el-form-item label="组织">
          <el-select v-model="queryParams.orgId" placeholder="请选择" clearable style="width:150px" @change="onOrgFilterChange">
            <el-option v-for="o in orgList" :key="o.id" :label="o.orgName" :value="o.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="部门">
          <el-tree-select v-model="queryParams.deptId" :data="filteredDeptTree" :props="{ label:'deptName', value:'id', children:'children' }" check-strictly clearable placeholder="请选择" style="width:160px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择" clearable style="width:100px">
            <el-option label="正常" :value="1" /><el-option label="停用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">搜索</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never" style="margin-top:12px">
      <div class="table-operations">
        <el-button type="primary" size="small" @click="handleAdd">新增用户</el-button>
        <el-button type="danger" size="small" :disabled="!selectedIds.length" @click="handleBatchDelete">批量删除</el-button>
        <el-button size="small" @click="handleExport">导出</el-button>
      </div>

      <el-table v-loading="loading" :data="tableData" row-key="id" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="50" />
        <el-table-column prop="username" label="用户名" width="110" />
        <el-table-column prop="realName" label="姓名" width="90" />
        <el-table-column label="组织" width="130" show-overflow-tooltip>
          <template #default="{ row }">{{ getOrgName(row.orgId) }}</template>
        </el-table-column>
        <el-table-column label="部门" width="110" show-overflow-tooltip>
          <template #default="{ row }">{{ getDeptName(row.deptId) }}</template>
        </el-table-column>
        <el-table-column prop="email" label="邮箱" min-width="150" show-overflow-tooltip />
        <el-table-column prop="phone" label="手机号" width="120" />
        <el-table-column prop="status" label="状态" width="70" align="center">
          <template #default="{ row }"><el-tag :type="row.status===1?'success':'danger'" size="small">{{ row.status===1?'正常':'停用' }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="280" fixed="right" align="center">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="primary" size="small" @click="openRoleDialog(row)">分配角色</el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <Pagination :total="total" :page="queryParams.page" :limit="queryParams.size" @pagination="handlePagination" />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px" :close-on-click-modal="false" @closed="handleDialogClosed">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px" size="small">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="用户名" prop="username"><el-input v-model="form.username" maxlength="30" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="姓名" prop="realName"><el-input v-model="form.realName" maxlength="20" /></el-form-item>
          </el-col>
        </el-row>
        <el-form-item v-if="!form.id" label="密码" prop="password">
          <el-input v-model="form.password" type="password" show-password maxlength="30" />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="邮箱"><el-input v-model="form.email" maxlength="50" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="手机号"><el-input v-model="form.phone" maxlength="11" /></el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="组织">
              <el-select v-model="form.orgId" placeholder="请选择" clearable style="width:100%">
                <el-option v-for="o in orgList" :key="o.id" :label="o.orgName" :value="o.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="部门">
              <el-tree-select v-model="form.deptId" :data="deptTree" :props="{ label:'deptName', value:'id', children:'children' }" check-strictly clearable placeholder="请选择" style="width:100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="性别">
              <el-radio-group v-model="form.gender"><el-radio :value="1">男</el-radio><el-radio :value="0">女</el-radio></el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态"><el-switch v-model="form.status" :active-value="1" :inactive-value="0" /></el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button size="small" @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" size="small" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="roleDialogVisible" title="分配角色" width="500px" :close-on-click-modal="false">
      <el-checkbox-group v-model="selectedRoleIds">
        <el-checkbox v-for="role in allRoles" :key="role.id" :label="role.id">{{ role.roleName }}</el-checkbox>
      </el-checkbox-group>
      <template #footer>
        <el-button size="small" @click="roleDialogVisible = false">取消</el-button>
        <el-button type="primary" size="small" :loading="submitting" @click="handleRoleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import Pagination from '@/components/Pagination.vue'
import { listUser, getUser, addUser, updateUser, deleteUser, exportUser, getDeptTree, assignRoles, listRole, getUserRoleIds } from '@/api/system'
import { getOrgList } from '@/api/system'

const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const roleDialogVisible = ref(false)
const dialogTitle = ref('新增用户')
const formRef = ref(null)
const tableData = ref([])
const total = ref(0)
const selectedIds = ref([])
const deptTree = ref([])
const orgList = ref([])
const allRoles = ref([])
const currentUser = ref(null)
const selectedRoleIds = ref([])

const queryParams = reactive({ page:1, size:10, username:'', realName:'', status:null, deptId:null, orgId:null })

const form = reactive({ id:null, username:'', realName:'', password:'', email:'', phone:'', gender:1, deptId:null, orgId:null, status:1 })

const rules = {
  username:[{ required:true, message:'请输入用户名', trigger:'blur' }],
  realName:[{ required:true, message:'请输入姓名', trigger:'blur' }],
  password:[{ required:true, message:'请输入密码', trigger:'blur' }]
}

const filteredDeptTree = ref([])

function onOrgFilterChange() {
  if (!queryParams.orgId) { filteredDeptTree.value = deptTree.value; return }
  const filter = (nodes) => {
    const r = []
    for (const n of nodes) {
      if (n.orgId === queryParams.orgId) { r.push({...n}); continue }
      if (n.children) { const c = filter(n.children); if (c.length) r.push({...n, children:c}) }
    }
    return r
  }
  filteredDeptTree.value = filter(deptTree.value)
}

function findName(tree, id, field) {
  for (const n of tree) {
    if (n.id === id) return n[field]
    if (n.children) { const f = findName(n.children, id, field); if (f) return f }
  }
  return ''
}

function getDeptName(id) { return id ? findName(deptTree.value, id, 'deptName') || id : '' }
function getOrgName(id) { const o = orgList.value.find(i => i.id === id); return o ? o.orgName : '' }

async function loadDeptTree() { const res = await getDeptTree(); if (res.code===200) { deptTree.value = res.data||[]; filteredDeptTree.value = res.data||[] } }
async function loadOrgList() { const res = await getOrgList(); if (res.code===200) orgList.value = res.data||[] }
async function loadAllRoles() { const res = await listRole({}); if (res.code===200) allRoles.value = Array.isArray(res.data)?res.data:(res.data.records||[]) }

async function loadTableData() {
  loading.value = true
  try {
    const p = { page:queryParams.page, size:queryParams.size }
    if (queryParams.username) p.username = queryParams.username
    if (queryParams.realName) p.realName = queryParams.realName
    if (queryParams.status !== null && queryParams.status !== '') p.status = queryParams.status
    if (queryParams.deptId) p.deptId = queryParams.deptId
    if (queryParams.orgId) p.orgId = queryParams.orgId
    const res = await listUser(p)
    if (res.code===200) { tableData.value = res.data.records||[]; total.value = res.data.total||0 }
  } finally { loading.value = false }
}

function handleQuery() { queryParams.page = 1; loadTableData() }
function resetQuery() { queryParams.username=''; queryParams.realName=''; queryParams.status=null; queryParams.deptId=null; queryParams.orgId=null; filteredDeptTree.value = deptTree.value; handleQuery() }
function handleSelectionChange(s) { selectedIds.value = s.map(i=>i.id) }
function handlePagination({page,limit}) { queryParams.page=page; queryParams.size=limit; loadTableData() }

function resetForm() { Object.assign(form, { id:null, username:'', realName:'', password:'', email:'', phone:'', gender:1, deptId:null, orgId:null, status:1 }) }

function handleAdd() { dialogTitle.value='新增用户'; resetForm(); dialogVisible.value=true }

async function handleEdit(row) {
  dialogTitle.value='编辑用户'; dialogVisible.value=true
  const res = await getUser(row.id)
  if (res.code===200) { const d=res.data; Object.assign(form, { id:d.id, username:d.username||'', realName:d.realName||'', password:'', email:d.email||'', phone:d.phone||'', gender:d.gender??1, deptId:d.deptId||null, orgId:d.orgId||null, status:d.status??1 }) }
}

function handleDialogClosed() { formRef.value?.resetFields() }

async function handleSubmit() {
  if (!formRef.value) return
  try { await formRef.value.validate() } catch { return }
  submitting.value = true
  try {
    const res = form.id ? await updateUser({...form}) : await addUser({...form})
    if (res.code===200) { ElMessage.success(form.id?'更新成功':'新增成功'); dialogVisible.value=false; loadTableData() }
  } finally { submitting.value = false }
}

function handleDelete(row) {
  ElMessageBox.confirm('确认删除该用户吗？','提示',{ type:'warning' }).then(async ()=>{ await deleteUser(row.id); loadTableData() }).catch(()=>{})
}

function handleBatchDelete() {
  if (!selectedIds.value.length) return
  ElMessageBox.confirm(`确认删除${selectedIds.value.length}个用户吗？`,'提示',{ type:'warning' }).then(async ()=>{
    await deleteUser(selectedIds.value.join(',')); selectedIds.value=[]; loadTableData()
  }).catch(()=>{})
}

async function handleExport() {
  try {
    const res = await exportUser(queryParams)
    const blob = new Blob([res],{ type:'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url=URL.createObjectURL(blob); const a=document.createElement('a')
    a.href=url; a.download=`用户列表_${new Date().toISOString().slice(0,10)}.xlsx`; a.click(); URL.revokeObjectURL(url)
  } catch { ElMessage.error('导出失败') }
}

async function openRoleDialog(row) {
  currentUser.value = row
  try {
    const res = await getUserRoleIds(row.id)
    if (res.code===200) selectedRoleIds.value = res.data.roleIds||[]
  } catch { selectedRoleIds.value = [] }
  roleDialogVisible.value = true
}

async function handleRoleSubmit() {
  submitting.value = true
  try {
    const res = await assignRoles({ userId:currentUser.value.id, roleIds:selectedRoleIds.value })
    if (res.code===200) { ElMessage.success('角色分配成功'); roleDialogVisible.value=false; loadTableData() }
  } finally { submitting.value = false }
}

onMounted(() => { loadDeptTree(); loadOrgList(); loadAllRoles(); loadTableData() })
</script>

<style scoped>
.user-container { padding:0; }
.table-operations { margin-bottom:12px; display:flex; gap:8px; }
</style>
