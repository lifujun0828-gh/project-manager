<template>
<div class="container">
<el-card shadow="never">
  <el-form :inline="true" :model="qp" size="small">
    <el-form-item label="规范书编号"><el-input v-model="qp.specNo" placeholder="规范书编号" clearable style="width:160px"/></el-form-item>
    <el-form-item label="规范书名称"><el-input v-model="qp.specName" placeholder="规范书名称" clearable style="width:160px"/></el-form-item>
    <el-form-item><el-button type="primary" @click="handleQuery">搜索</el-button><el-button @click="resetQuery">重置</el-button></el-form-item>
  </el-form>
</el-card>
<el-card shadow="never" style="margin-top:12px">
  <div class="tb-ops"><el-button type="primary" size="small" @click="handleAdd">新增</el-button></div>
  <el-table v-loading="loading" :data="tableData" border>
    <el-table-column prop="specNo" label="规范书编号" width="130"/>
    <el-table-column prop="specName" label="规范书名称" min-width="160"/>
    <el-table-column prop="equipmentType" label="设备类型" width="110"><template #default="{row}"><el-tag size="small">{{row.equipmentType||'-'}}</el-tag></template></el-table-column>
    <el-table-column prop="preparedDate" label="编制日期" width="110"/>
    <el-table-column prop="approvedDate" label="批准日期" width="110"/>
    <el-table-column prop="status" label="状态" width="90" align="center">
      <template #default="{row}"><el-tag :type="statusType(row.status)" size="small">{{row.status||'-'}}</el-tag></template>
    </el-table-column>
    <el-table-column label="操作" width="140" fixed="right" align="center">
      <template #default="{row}"><el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button><el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button></template>
    </el-table-column>
  </el-table>
  <Pagination :total="total" :page="qp.page" :limit="qp.size" @pagination="handlePagination"/>
</el-card>
<el-dialog v-model="visible" :title="title" width="600px"><el-form ref="fRef" :model="form" :rules="rules" label-width="100px" size="small">
  <el-form-item label="规范书编号" prop="specNo"><el-input v-model="form.specNo"/></el-form-item>
  <el-form-item label="规范书名称" prop="specName"><el-input v-model="form.specName"/></el-form-item>
  <el-form-item label="设备类型" prop="equipmentType">
    <el-select v-model="form.equipmentType" style="width:100%">
      <el-option label="组件" value="组件"/><el-option label="逆变器" value="逆变器"/><el-option label="支架" value="支架"/><el-option label="箱变" value="箱变"/><el-option label="储能电池" value="储能电池"/><el-option label="PCS" value="PCS"/><el-option label="BMS" value="BMS"/><el-option label="EMS" value="EMS"/><el-option label="电缆" value="电缆"/>
    </el-select>
  </el-form-item>
  <el-form-item label="规范书内容"><el-input v-model="form.specContent" type="textarea" :rows="4"/></el-form-item>
  <el-form-item label="状态" prop="status">
    <el-select v-model="form.status" style="width:100%">
      <el-option label="编制中" value="编制中"/><el-option label="已批准" value="已批准"/><el-option label="已废止" value="已废止"/>
    </el-select>
  </el-form-item>
</el-form><template #footer><el-button @click="visible=false">取消</el-button><el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button></template></el-dialog>
</div>
</template>
<script setup>
const apiList=(p)=>request({url:'/biz/technical-spec/list',method:'get',params:p})
const apiSave=(d)=>request({url:'/biz/technical-spec',method:'post',data:d})
const apiUpdate=(d)=>request({url:'/biz/technical-spec',method:'put',data:d})
const apiDelete=(id)=>request({url:'/biz/technical-spec/'+id,method:'delete'})
import {ref,reactive,onMounted} from 'vue';import {ElMessage,ElMessageBox} from 'element-plus';import Pagination from '@/components/Pagination.vue';import request from '@/utils/request'
const loading=ref(false),submitting=ref(false),visible=ref(false),title=ref('新增'),fRef=ref(null),tableData=ref([]),total=ref(0)
const qp=reactive({page:1,size:10,specNo:'',specName:''})
const form=reactive({id:null,specNo:'',specName:'',equipmentType:'',specContent:'',status:'编制中'})
const rules={specNo:[{required:true,message:'请输入规范书编号'}],specName:[{required:true,message:'请输入规范书名称'}],equipmentType:[{required:true,message:'请选择设备类型'}],status:[{required:true,message:'请选择状态'}]}
function statusType(s){const m={'编制中':'info','已批准':'success','已废止':'danger'};return m[s]||'info'}
async function load(){loading.value=true;try{const params={page:qp.page,size:qp.size};if(qp.specNo)params.specNo=qp.specNo;if(qp.specName)params.specName=qp.specName;const r=await apiList(params);if(r.code===200){tableData.value=r.data.records||[];total.value=r.data.total||0}}finally{loading.value=false}}
function handleQuery(){qp.page=1;load()}
function resetQuery(){qp.specNo='';qp.specName='';handleQuery()}
function handlePagination({page,limit}){qp.page=page;qp.size=limit;load()}
function handleAdd(){title.value='新增';Object.assign(form,{id:null,specNo:'',specName:'',equipmentType:'',specContent:'',status:'编制中'});visible.value=true}
function handleEdit(row){title.value='编辑';Object.assign(form,{...row});visible.value=true}
async function handleSubmit(){if(!fRef.value)return;try{await fRef.value.validate()}catch{return};submitting.value=true;try{const r=form.id?await apiUpdate({...form}):await apiSave({...form});if(r.code===200){ElMessage.success('保存成功');visible.value=false;load()}}finally{submitting.value=false}}
function handleDelete(row){ElMessageBox.confirm('确认删除?','提示',{type:'warning'}).then(async()=>{await apiDelete(row.id);load()}).catch(()=>{})}
onMounted(()=>{load()})
</script>
<style scoped>.container{padding:0}.tb-ops{margin-bottom:12px}</style>
