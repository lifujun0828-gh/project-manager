<template>
  <div class="container">
    <el-card shadow="never">
      <div class="tb-ops"><el-button type="primary" size="small" @click="handleAdd">新增仓库</el-button></div>
      <el-table v-loading="loading" :data="tableData" border size="small">
        <el-table-column prop="warehouseName" label="仓库名称" min-width="140" />
        <el-table-column prop="warehouseCode" label="编码" width="100" />
        <el-table-column prop="address" label="地址" min-width="160" show-overflow-tooltip />
        <el-table-column prop="manager" label="负责人" width="90" />
        <el-table-column prop="phone" label="电话" width="130" />
        <el-table-column prop="capacity" label="库容" width="90" />
        <el-table-column label="状态" width="70" align="center">
          <template #default="{row}"><el-tag :type="row.status===1?'success':'danger'" size="small">{{row.status===1?'正常':'停用'}}</el-tag></template>
        </el-table-column>
        <el-table-column label="操作" width="140" align="center">
          <template #default="{row}"><el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button><el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button></template>
        </el-table-column>
      </el-table>
    </el-card>
    <el-dialog v-model="visible" :title="title" width="500px" :close-on-click-modal="false">
      <el-form ref="fRef" :model="form" :rules="rules" label-width="80px" size="small">
        <el-row :gutter="16"><el-col :span="12"><el-form-item label="名称" prop="warehouseName"><el-input v-model="form.warehouseName" maxlength="50"/></el-form-item></el-col><el-col :span="12"><el-form-item label="编码"><el-input v-model="form.warehouseCode" maxlength="30"/></el-form-item></el-col></el-row>
        <el-form-item label="地址"><el-input v-model="form.address" maxlength="200"/></el-form-item>
        <el-row :gutter="16"><el-col :span="12"><el-form-item label="负责人"><el-input v-model="form.manager" maxlength="30"/></el-form-item></el-col><el-col :span="12"><el-form-item label="电话"><el-input v-model="form.phone" maxlength="20"/></el-form-item></el-col></el-row>
        <el-row :gutter="16"><el-col :span="12"><el-form-item label="库容"><el-input v-model="form.capacity" maxlength="30"/></el-form-item></el-col><el-col :span="12"><el-form-item label="状态"><el-switch v-model="form.status" :active-value="1" :inactive-value="0"/></el-form-item></el-col></el-row>
        <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" :rows="2" maxlength="200"/></el-form-item>
      </el-form>
      <template #footer><el-button size="small" @click="visible=false">取消</el-button><el-button type="primary" size="small" :loading="submitting" @click="handleSubmit">确定</el-button></template>
    </el-dialog>
  </div>
</template>
<script setup>
import {ref,reactive,onMounted} from 'vue';import {ElMessage,ElMessageBox} from 'element-plus';import request from '@/utils/request'
const loading=ref(false),submitting=ref(false),visible=ref(false),title=ref('新增'),fRef=ref(null),tableData=ref([])
const form=reactive({id:null,warehouseName:'',warehouseCode:'',address:'',manager:'',phone:'',capacity:'',status:1,remark:''})
const rules={warehouseName:[{required:true,message:'请输入名称',trigger:'blur'}]}
async function load(){loading.value=true;try{const r=await request({url:'/biz/warehouse/list'});if(r.code===200)tableData.value=r.data||[]}finally{loading.value=false}}
function handleAdd(){title.value='新增';Object.assign(form,{id:null,warehouseName:'',warehouseCode:'',address:'',manager:'',phone:'',capacity:'',status:1,remark:''});visible.value=true}
function handleEdit(row){title.value='编辑';Object.assign(form,{...row});visible.value=true}
async function handleSubmit(){if(!fRef.value)return;try{await fRef.value.validate()}catch{return};submitting.value=true;try{const r=form.id?await request({url:'/biz/warehouse',method:'put',data:{...form}}):await request({url:'/biz/warehouse',method:'post',data:{...form}});if(r.code===200){ElMessage.success(form.id?'更新成功':'新增成功');visible.value=false;load()}}finally{submitting.value=false}}
function handleDelete(row){ElMessageBox.confirm('确认删除?','提示',{type:'warning'}).then(async()=>{await request({url:'/biz/warehouse/'+row.id,method:'delete'});load()}).catch(()=>{})}
onMounted(()=>load())
</script>
<style scoped>.container{padding:0}.tb-ops{margin-bottom:12px}</style>
