<template>
<div class="container">
<el-card shadow="never">
  <el-form :inline="true" :model="qp" size="small">
    <el-form-item label="项目">
      <el-select v-model="qp.projectId" placeholder="选择项目" filterable clearable style="width:220px">
        <el-option v-for="p in projectList" :key="p.id" :label="p.name" :value="p.id"/>
      </el-select>
    </el-form-item>
    <el-form-item label="日期"><el-date-picker v-model="qp.logDate" type="date" value-format="YYYY-MM-DD" placeholder="选择日期" clearable style="width:160px"/></el-form-item>
    <el-form-item><el-button type="primary" @click="handleQuery">搜索</el-button><el-button @click="resetQuery">重置</el-button></el-form-item>
  </el-form>
</el-card>
<el-card shadow="never" style="margin-top:12px">
  <div class="tb-ops"><el-button type="primary" size="small" @click="handleAdd">新增</el-button></div>
  <el-table v-loading="loading" :data="tableData" border>
    <el-table-column prop="logDate" label="日志日期" width="110"/>
    <el-table-column label="项目名称" width="150"><template #default="{row}">{{ getProjectName(row.projectId) }}</template></el-table-column>
    <el-table-column prop="weather" label="天气" width="80"/>
    <el-table-column prop="temperature" label="温度" width="80"/>
    <el-table-column prop="content" label="施工内容" min-width="180" show-overflow-tooltip/>
    <el-table-column prop="workerCount" label="工人数" width="80"/>
    <el-table-column prop="equipmentUsed" label="使用设备" width="120" show-overflow-tooltip/>
    <el-table-column prop="reporter" label="记录人" width="90"/>
    <el-table-column label="操作" width="140" fixed="right" align="center">
      <template #default="{row}"><el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button><el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button></template>
    </el-table-column>
  </el-table>
  <Pagination :total="total" :page="qp.page" :limit="qp.size" @pagination="handlePagination"/>
</el-card>
<el-dialog v-model="visible" :title="title" width="600px"><el-form ref="fRef" :model="form" :rules="rules" label-width="100px" size="small">
  <el-form-item label="项目" prop="projectId">
    <el-select v-model="form.projectId" placeholder="选择项目" filterable style="width:100%">
      <el-option v-for="p in projectList" :key="p.id" :label="p.name" :value="p.id"/>
    </el-select>
  </el-form-item>
  <el-form-item label="日志日期" prop="logDate"><el-date-picker v-model="form.logDate" type="date" value-format="YYYY-MM-DD" style="width:100%"/></el-form-item>
  <el-form-item label="天气"><el-input v-model="form.weather"/></el-form-item>
  <el-form-item label="温度"><el-input v-model="form.temperature"/></el-form-item>
  <el-form-item label="施工内容" prop="content"><el-input v-model="form.content" type="textarea" :rows="3"/></el-form-item>
  <el-form-item label="工人数"><el-input v-model="form.workerCount"/></el-form-item>
  <el-form-item label="使用设备"><el-input v-model="form.equipmentUsed"/></el-form-item>
  <el-form-item label="记录人"><el-input v-model="form.reporter"/></el-form-item>
  <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" :rows="2"/></el-form-item>
</el-form><template #footer><el-button @click="visible=false">取消</el-button><el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button></template></el-dialog>
</div>
</template>
<script setup>
const apiList=(p)=>request({url:'/biz/construction-log/list',method:'get',params:p})
const apiSave=(d)=>request({url:'/biz/construction-log',method:'post',data:d})
const apiUpdate=(d)=>request({url:'/biz/construction-log',method:'put',data:d})
const apiDelete=(id)=>request({url:'/biz/construction-log/'+id,method:'delete'})
import {ref,reactive,onMounted} from 'vue';import {ElMessage,ElMessageBox} from 'element-plus';import Pagination from '@/components/Pagination.vue';import request from '@/utils/request'
const loading=ref(false),submitting=ref(false),visible=ref(false),title=ref('新增'),fRef=ref(null),tableData=ref([]),total=ref(0),projectList=ref([])
const qp=reactive({page:1,size:10,projectId:null,logDate:''})
const form=reactive({id:null,projectId:null,logDate:'',weather:'',temperature:'',content:'',workerCount:'',equipmentUsed:'',reporter:'',remark:''})
const rules={projectId:[{required:true,message:'请选择项目'}],logDate:[{required:true,message:'请选择日期'}],content:[{required:true,message:'请输入施工内容'}]}
function getProjectName(id){const p=projectList.value.find(v=>v.id===id);return p?p.name:'-'}
async function loadProjectList(){try{const r=await request({url:'/biz/project/list',method:'get',params:{page:1,size:999}});if(r.code===200){projectList.value=r.data.records||r.data||[]}}catch(e){}}
async function load(){loading.value=true;try{const params={page:qp.page,size:qp.size};if(qp.projectId)params.projectId=qp.projectId;if(qp.logDate)params.logDate=qp.logDate;const r=await apiList(params);if(r.code===200){tableData.value=r.data.records||[];total.value=r.data.total||0}}finally{loading.value=false}}
function handleQuery(){qp.page=1;load()}
function resetQuery(){qp.projectId=null;qp.logDate='';handleQuery()}
function handlePagination({page,limit}){qp.page=page;qp.size=limit;load()}
function handleAdd(){title.value='新增';Object.assign(form,{id:null,projectId:null,logDate:'',weather:'',temperature:'',content:'',workerCount:'',equipmentUsed:'',reporter:'',remark:''});visible.value=true}
function handleEdit(row){title.value='编辑';Object.assign(form,{...row});visible.value=true}
async function handleSubmit(){if(!fRef.value)return;try{await fRef.value.validate()}catch{return};submitting.value=true;try{const r=form.id?await apiUpdate({...form}):await apiSave({...form});if(r.code===200){ElMessage.success('保存成功');visible.value=false;load()}}finally{submitting.value=false}}
function handleDelete(row){ElMessageBox.confirm('确认删除?','提示',{type:'warning'}).then(async()=>{await apiDelete(row.id);load()}).catch(()=>{})}
onMounted(()=>{loadProjectList();load()})
</script>
<style scoped>.container{padding:0}.tb-ops{margin-bottom:12px}</style>
