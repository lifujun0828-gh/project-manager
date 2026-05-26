<template>
  <div class="org-container">
    <el-card shadow="never">
      <div class="table-operations">
        <el-button type="primary" size="small" @click="handleAdd">新增组织</el-button>
      </div>
      <el-table v-loading="loading" :data="tableData" border size="small" row-key="id">
        <el-table-column prop="orgName" label="组织名称" min-width="150" show-overflow-tooltip />
        <el-table-column prop="orgCode" label="组织编码" width="120" />
        <el-table-column prop="leader" label="负责人" width="100" />
        <el-table-column prop="phone" label="联系电话" width="130" />
        <el-table-column prop="address" label="地址" min-width="180" show-overflow-tooltip />
        <el-table-column prop="sortOrder" label="排序" width="70" align="center" />
        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }"><el-tag :type="row.status===1?'success':'danger'" size="small">{{ row.status===1?'正常':'停用' }}</el-tag></template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right" align="center">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="550px" :close-on-click-modal="false">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px" size="small">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="组织名称" prop="orgName"><el-input v-model="form.orgName" maxlength="50" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="组织编码" prop="orgCode"><el-input v-model="form.orgCode" maxlength="30" /></el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="负责人"><el-input v-model="form.leader" maxlength="30" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话"><el-input v-model="form.phone" maxlength="20" /></el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="地址"><el-input v-model="form.address" maxlength="200" /></el-form-item>
        <el-row :gutter="16">
          <el-col :span="12"><el-form-item label="排序"><el-input-number v-model="form.sortOrder" :min="0" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="状态"><el-switch v-model="form.status" :active-value="1" :inactive-value="0" /></el-form-item></el-col>
        </el-row>
        <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" :rows="2" maxlength="200" /></el-form-item>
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
import { getOrgList, getOrg, addOrg, updateOrg, deleteOrg } from '@/api/system'

const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增组织')
const formRef = ref(null)
const tableData = ref([])

const form = reactive({ id: null, orgName: '', orgCode: '', leader: '', phone: '', address: '', sortOrder: 0, status: 1, remark: '' })
const rules = { orgName: [{ required: true, message: '请输入组织名称', trigger: 'blur' }] }

async function loadData() {
  loading.value = true
  try {
    const res = await getOrgList()
    if (res.code === 200) tableData.value = res.data || []
  } finally { loading.value = false }
}

function handleAdd() { dialogTitle.value = '新增组织'; Object.assign(form, { id: null, orgName: '', orgCode: '', leader: '', phone: '', address: '', sortOrder: 0, status: 1, remark: '' }); dialogVisible.value = true }

async function handleEdit(row) {
  dialogTitle.value = '编辑组织'
  const res = await getOrg(row.id)
  if (res.code === 200) { const d = res.data; Object.assign(form, { id: d.id, orgName: d.orgName||'', orgCode: d.orgCode||'', leader: d.leader||'', phone: d.phone||'', address: d.address||'', sortOrder: d.sortOrder||0, status: d.status??1, remark: d.remark||'' }); dialogVisible.value = true }
}

async function handleSubmit() {
  if (!formRef.value) return
  try { await formRef.value.validate() } catch { return }
  submitting.value = true
  try {
    const data = { ...form }
    const res = data.id ? await updateOrg(data) : await addOrg(data)
    if (res.code === 200) { ElMessage.success(data.id ? '更新成功' : '新增成功'); dialogVisible.value = false; loadData() }
  } finally { submitting.value = false }
}

function handleDelete(row) {
  ElMessageBox.confirm('确认删除该组织吗？', '提示', { type: 'warning' }).then(async () => { await deleteOrg(row.id); loadData() }).catch(() => {})
}

onMounted(() => { loadData() })
</script>

<style scoped>
.org-container { padding: 0; }
.table-operations { margin-bottom: 12px; }
</style>
