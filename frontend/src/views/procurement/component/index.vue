<template>
<div class="container">
<el-card shadow="never">
  <el-form :inline="true" :model="qp" size="small">
    <el-form-item label="组件类型"><el-input v-model="qp.componentType" placeholder="组件类型" clearable style="width:160px"/></el-form-item>
    <el-form-item label="制造商"><el-input v-model="qp.manufacturer" placeholder="制造商" clearable style="width:160px"/></el-form-item>
    <el-form-item><el-button type="primary" @click="handleQuery">搜索</el-button><el-button @click="resetQuery">重置</el-button></el-form-item>
  </el-form>
</el-card>
<el-card shadow="never" style="margin-top:12px">
  <div class="tb-ops"><el-button type="primary" size="small" @click="handleAdd">新增</el-button></div>
  <el-table v-loading="loading" :data="tableData" border>
    <el-table-column prop="componentType" label="组件类型" width="110"/>
    <el-table-column prop="manufacturer" label="制造商" width="120"/>
    <el-table-column prop="model" label="型号" width="110"/>
    <el-table-column prop="powerRating" label="额定功率" width="90"/>
    <el-table-column prop="quantity" label="数量" width="70"/>
    <el-table-column prop="serialStart" label="序列号起" width="130"/>
    <el-table-column prop="serialEnd" label="序列号止" width="130"/>
    <el-table-column prop="storageLocation" label="存放位置" width="110"/>
    <el-table-column prop="status" label="状态" width="90" align="center">
      <template #default="{row}"><el-tag :type="statusType(row.status)" size="small">{{row.status||'-'}}</el-tag></template>
    </el-table-column>
    <el-table-column label="操作" width="140" fixed="right" align="center">
      <template #default="{row}"><el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button><el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button></template>
    </el-table-column>
  </el-table>
  <Pagination :total="total" :page="qp.page" :limit="qp.size" @pagination="handlePagination"/>
</el-card>
<el-dialog v-model="visible" :title="title" width="550px"><el-form ref="fRef" :model="form" :rules="rules" label-width="100px" size="small">
  <el-form-item label="组件类型" prop="componentType"><el-input v-model="form.componentType"/></el-form-item>
  <el-form-item label="制造商"><el-input v-model="form.manufacturer"/></el-form-item>
  <el-form-item label="型号"><el-input v-model="form.model"/></el-form-item>
  <el-form-item label="额定功率"><el-input v-model="form.powerRating"/></el-form-item>
  <el-form-item label="数量"><el-input v-model="form.quantity"/></el-form-item>
  <el-form-item label="序列号起"><el-input v-model="form.serialStart"/></el-form-item>
  <el-form-item label="序列号止"><el-input v-model="form.serialEnd"/></el-form-item>
  <el-form-item label="存放位置"><el-input v-model="form.storageLocation"/></el-form-item>
  <el-form-item label="状态" prop="status">
    <el-select v-model="form.status" style="width:100%">
      <el-option label="在库" value="在库"/><el-option label="已安装" value="已安装"/><el-option label="已退库" value="已退库"/>
    </el-select>
  </el-form-item>
</el-form><template #footer><el-button @click="visible=false">取消</el-button><el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button></template></el-dialog>
</div>
</template>
<script setup>
const apiList=(p)=>request({url:'/biz/component-register/list',method:'get',params:p})
const apiSave=(d)=>request({url:'/biz/component-register',method:'post',data:d})
const apiUpdate=(d)=>request({url:'/biz/component-register',method:'put',data:d})
const apiDelete=(id)=>request({url:'/biz/component-register/'+id,method:'delete'})
import {ref,reactive,onMounted} from 'vue';import {ElMessage,ElMessageBox} from 'element-plus';import Pagination from '@/components/Pagination.vue';import request from '@/utils/request'
const loading=ref(false),submitting=ref(false),visible=ref(false),title=ref('新增'),fRef=ref(null),tableData=ref([]),total=ref(0)
const qp=reactive({page:1,size:10,componentType:'',manufacturer:''})
const form=reactive({id:null,componentType:'',manufacturer:'',model:'',powerRating:'',quantity:'',serialStart:'',serialEnd:'',storageLocation:'',status:'在库'})
const rules={componentType:[{required:true,message:'请输入组件类型'}],status:[{required:true,message:'请选择状态'}]}
function statusType(s){const m={'在库':'success','已安装':'warning','已退库':'danger'};return m[s]||'info'}
async function load(){loading.value=true;try{const params={page:qp.page,size:qp.size};if(qp.componentType)params.componentType=qp.componentType;if(qp.manufacturer)params.manufacturer=qp.manufacturer;const r=await apiList(params);if(r.code===200){tableData.value=r.data.records||[];total.value=r.data.total||0}}finally{loading.value=false}}
function handleQuery(){qp.page=1;load()}
function resetQuery(){qp.componentType='';qp.manufacturer='';handleQuery()}
function handlePagination({page,limit}){qp.page=page;qp.size=limit;load()}
function handleAdd(){title.value='新增';Object.assign(form,{id:null,componentType:'',manufacturer:'',model:'',powerRating:'',quantity:'',serialStart:'',serialEnd:'',storageLocation:'',status:'在库'});visible.value=true}
function handleEdit(row){title.value='编辑';Object.assign(form,{...row});visible.value=true}
async function handleSubmit(){if(!fRef.value)return;try{await fRef.value.validate()}catch{return};submitting.value=true;try{const r=form.id?await apiUpdate({...form}):await apiSave({...form});if(r.code===200){ElMessage.success('保存成功');visible.value=false;load()}}finally{submitting.value=false}}
function handleDelete(row){ElMessageBox.confirm('确认删除?','提示',{type:'warning'}).then(async()=>{await apiDelete(row.id);load()}).catch(()=>{})}
onMounted(()=>{load()})
</script>
<style scoped>.container{padding:0}.tb-ops{margin-bottom:12px}</style>
