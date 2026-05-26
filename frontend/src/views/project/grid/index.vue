<template>
<div class="container">
<el-card shadow="never">
  <el-form :inline="true" :model="qp" size="small">
    <el-form-item label="项目">
      <el-select v-model="qp.projectId" placeholder="选择项目" filterable clearable style="width:220px">
        <el-option v-for="p in projectList" :key="p.id" :label="p.name" :value="p.id"/>
      </el-select>
    </el-form-item>
    <el-form-item label="接入类型">
      <el-select v-model="qp.connectionType" placeholder="请选择" clearable style="width:140px">
        <el-option label="专线接入" value="专线接入"/><el-option label="T接" value="T接"/><el-option label="环网柜" value="环网柜"/>
      </el-select>
    </el-form-item>
    <el-form-item><el-button type="primary" @click="handleQuery">搜索</el-button><el-button @click="resetQuery">重置</el-button></el-form-item>
  </el-form>
</el-card>
<el-card shadow="never" style="margin-top:12px">
  <div class="tb-ops"><el-button type="primary" size="small" @click="handleAdd">新增</el-button></div>
  <el-table v-loading="loading" :data="tableData" border>
    <el-table-column prop="connectionType" label="接入类型" width="100"><template #default="{row}"><el-tag size="small">{{row.connectionType||'-'}}</el-tag></template></el-table-column>
    <el-table-column prop="voltageLevel" label="电压等级" width="90"/>
    <el-table-column prop="substationName" label="变电站名称" width="140"/>
    <el-table-column prop="accessCapacity" label="接入容量" width="100"/>
    <el-table-column prop="gridCompany" label="电网公司" width="140"/>
    <el-table-column prop="accessAgreementDate" label="接入协议日期" width="120"/>
    <el-table-column prop="gridConnectionDate" label="并网日期" width="110"/>
    <el-table-column prop="status" label="进度" width="180">
      <template #default="{row}"><el-steps :active="row.status||0" align-center finish-status="success"><el-step title="未申请"/><el-step title="已受理"/><el-step title="方案批复"/><el-step title="协议签订"/><el-step title="已并网"/></el-steps></template>
    </el-table-column>
    <el-table-column label="操作" width="140" fixed="right" align="center">
      <template #default="{row}"><el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button><el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button></template>
    </el-table-column>
  </el-table>
  <Pagination :total="total" :page="qp.page" :limit="qp.size" @pagination="handlePagination"/>
</el-card>
<el-dialog v-model="visible" :title="title" width="550px"><el-form ref="fRef" :model="form" :rules="rules" label-width="100px" size="small">
  <el-form-item label="项目" prop="projectId">
    <el-select v-model="form.projectId" placeholder="选择项目" filterable style="width:100%">
      <el-option v-for="p in projectList" :key="p.id" :label="p.name" :value="p.id"/>
    </el-select>
  </el-form-item>
  <el-form-item label="接入类型" prop="connectionType">
    <el-select v-model="form.connectionType" style="width:100%">
      <el-option label="专线接入" value="专线接入"/><el-option label="T接" value="T接"/><el-option label="环网柜" value="环网柜"/>
    </el-select>
  </el-form-item>
  <el-form-item label="电压等级" prop="voltageLevel">
    <el-select v-model="form.voltageLevel" style="width:100%">
      <el-option label="10kV" value="10kV"/><el-option label="35kV" value="35kV"/><el-option label="110kV" value="110kV"/><el-option label="220kV" value="220kV"/>
    </el-select>
  </el-form-item>
  <el-form-item label="变电站"><el-input v-model="form.substationName"/></el-form-item>
  <el-form-item label="接入容量"><el-input v-model="form.accessCapacity"/></el-form-item>
  <el-form-item label="电网公司"><el-input v-model="form.gridCompany"/></el-form-item>
  <el-form-item label="协议日期"><el-date-picker v-model="form.accessAgreementDate" type="date" value-format="YYYY-MM-DD" style="width:100%"/></el-form-item>
  <el-form-item label="并网日期"><el-date-picker v-model="form.gridConnectionDate" type="date" value-format="YYYY-MM-DD" style="width:100%"/></el-form-item>
  <el-form-item label="状态">
    <el-select v-model="form.status" style="width:100%">
      <el-option label="0-未申请" :value="0"/><el-option label="1-已受理" :value="1"/><el-option label="2-方案批复" :value="2"/><el-option label="3-协议签订" :value="3"/><el-option label="4-已并网" :value="4"/>
    </el-select>
  </el-form-item>
</el-form><template #footer><el-button @click="visible=false">取消</el-button><el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button></template></el-dialog>
</div>
</template>
<script setup>
const apiList=(p)=>request({url:'/biz/grid-connection/list',method:'get',params:p})
const apiSave=(d)=>request({url:'/biz/grid-connection',method:'post',data:d})
const apiUpdate=(d)=>request({url:'/biz/grid-connection',method:'put',data:d})
const apiDelete=(id)=>request({url:'/biz/grid-connection/'+id,method:'delete'})
import {ref,reactive,onMounted} from 'vue';import {ElMessage,ElMessageBox} from 'element-plus';import Pagination from '@/components/Pagination.vue';import request from '@/utils/request'
const loading=ref(false),submitting=ref(false),visible=ref(false),title=ref('新增'),fRef=ref(null),tableData=ref([]),total=ref(0),projectList=ref([])
const qp=reactive({page:1,size:10,projectId:null,connectionType:''})
const form=reactive({id:null,projectId:null,connectionType:'',voltageLevel:'',substationName:'',accessCapacity:'',gridCompany:'',accessAgreementDate:'',gridConnectionDate:'',status:0})
const rules={projectId:[{required:true,message:'请选择项目'}],connectionType:[{required:true,message:'请选择接入类型'}],voltageLevel:[{required:true,message:'请选择电压等级'}]}
async function loadProjectList(){try{const r=await request({url:'/biz/project/list',method:'get',params:{page:1,size:999}});if(r.code===200){projectList.value=r.data.records||r.data||[]}}catch(e){}}
async function load(){loading.value=true;try{const params={page:qp.page,size:qp.size};if(qp.projectId)params.projectId=qp.projectId;if(qp.connectionType)params.connectionType=qp.connectionType;const r=await apiList(params);if(r.code===200){tableData.value=r.data.records||[];total.value=r.data.total||0}}finally{loading.value=false}}
function handleQuery(){qp.page=1;load()}
function resetQuery(){qp.projectId=null;qp.connectionType='';handleQuery()}
function handlePagination({page,limit}){qp.page=page;qp.size=limit;load()}
function handleAdd(){title.value='新增';Object.assign(form,{id:null,projectId:null,connectionType:'',voltageLevel:'',substationName:'',accessCapacity:'',gridCompany:'',accessAgreementDate:'',gridConnectionDate:'',status:0});visible.value=true}
function handleEdit(row){title.value='编辑';Object.assign(form,{...row});visible.value=true}
async function handleSubmit(){if(!fRef.value)return;try{await fRef.value.validate()}catch{return};submitting.value=true;try{const r=form.id?await apiUpdate({...form}):await apiSave({...form});if(r.code===200){ElMessage.success('保存成功');visible.value=false;load()}}finally{submitting.value=false}}
function handleDelete(row){ElMessageBox.confirm('确认删除?','提示',{type:'warning'}).then(async()=>{await apiDelete(row.id);load()}).catch(()=>{})}
onMounted(()=>{loadProjectList();load()})
</script>
<style scoped>.container{padding:0}.tb-ops{margin-bottom:12px}</style>
