<template>
<div class="container">
<el-card shadow="never">
  <el-form :inline="true" :model="qp" size="small">
    <el-form-item label="工作票编号"><el-input v-model="qp.ticketNo" placeholder="工作票编号" clearable style="width:160px"/></el-form-item>
    <el-form-item label="工作票类型">
      <el-select v-model="qp.ticketType" placeholder="请选择" clearable style="width:160px">
        <el-option label="电气第一种" value="电气第一种"/><el-option label="电气第二种" value="电气第二种"/><el-option label="动火工作票" value="动火工作票"/><el-option label="高处作业票" value="高处作业票"/><el-option label="有限空间作业票" value="有限空间作业票"/>
      </el-select>
    </el-form-item>
    <el-form-item><el-button type="primary" @click="handleQuery">搜索</el-button><el-button @click="resetQuery">重置</el-button></el-form-item>
  </el-form>
</el-card>
<el-card shadow="never" style="margin-top:12px">
  <div class="tb-ops"><el-button type="primary" size="small" @click="handleAdd">新增</el-button></div>
  <el-table v-loading="loading" :data="tableData" border>
    <el-table-column prop="ticketNo" label="工作票编号" width="130"/>
    <el-table-column prop="ticketType" label="工作票类型" width="120"><template #default="{row}"><el-tag size="small">{{row.ticketType||'-'}}</el-tag></template></el-table-column>
    <el-table-column prop="workContent" label="工作内容" min-width="160" show-overflow-tooltip/>
    <el-table-column prop="applicant" label="申请人" width="90"/>
    <el-table-column prop="applyDate" label="申请日期" width="110"/>
    <el-table-column prop="plannedStartDate" label="计划开始" width="100"/>
    <el-table-column prop="plannedEndDate" label="计划结束" width="100"/>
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
  <el-form-item label="工作票编号" prop="ticketNo"><el-input v-model="form.ticketNo"/></el-form-item>
  <el-form-item label="工作票类型" prop="ticketType">
    <el-select v-model="form.ticketType" style="width:100%">
      <el-option label="电气第一种" value="电气第一种"/><el-option label="电气第二种" value="电气第二种"/><el-option label="动火工作票" value="动火工作票"/><el-option label="高处作业票" value="高处作业票"/><el-option label="有限空间作业票" value="有限空间作业票"/>
    </el-select>
  </el-form-item>
  <el-form-item label="工作内容" prop="workContent"><el-input v-model="form.workContent" type="textarea" :rows="3"/></el-form-item>
  <el-form-item label="申请人"><el-input v-model="form.applicant"/></el-form-item>
  <el-form-item label="申请日期"><el-date-picker v-model="form.applyDate" type="date" value-format="YYYY-MM-DD" style="width:100%"/></el-form-item>
  <el-form-item label="计划开始"><el-date-picker v-model="form.plannedStartDate" type="date" value-format="YYYY-MM-DD" style="width:100%"/></el-form-item>
  <el-form-item label="计划结束"><el-date-picker v-model="form.plannedEndDate" type="date" value-format="YYYY-MM-DD" style="width:100%"/></el-form-item>
  <el-form-item label="状态" prop="status">
    <el-select v-model="form.status" style="width:100%">
      <el-option label="草稿" value="草稿"/><el-option label="已签发" value="已签发"/><el-option label="执行中" value="执行中"/><el-option label="已完成" value="已完成"/><el-option label="已终结" value="已终结"/>
    </el-select>
  </el-form-item>
  <el-form-item label="审批人"><el-input v-model="form.approver"/></el-form-item>
  <el-form-item label="签发日期"><el-date-picker v-model="form.approveDate" type="date" value-format="YYYY-MM-DD" style="width:100%"/></el-form-item>
  <el-form-item label="安全措施"><el-input v-model="form.safetyMeasures" type="textarea" :rows="3"/></el-form-item>
</el-form><template #footer><el-button @click="visible=false">取消</el-button><el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button></template></el-dialog>
</div>
</template>
<script setup>
const apiList=(p)=>request({url:'/biz/work-ticket/list',method:'get',params:p})
const apiSave=(d)=>request({url:'/biz/work-ticket',method:'post',data:d})
const apiUpdate=(d)=>request({url:'/biz/work-ticket',method:'put',data:d})
const apiDelete=(id)=>request({url:'/biz/work-ticket/'+id,method:'delete'})
import {ref,reactive,onMounted} from 'vue';import {ElMessage,ElMessageBox} from 'element-plus';import Pagination from '@/components/Pagination.vue';import request from '@/utils/request'
const loading=ref(false),submitting=ref(false),visible=ref(false),title=ref('新增'),fRef=ref(null),tableData=ref([]),total=ref(0)
const qp=reactive({page:1,size:10,ticketNo:'',ticketType:''})
const form=reactive({id:null,ticketNo:'',ticketType:'',workContent:'',applicant:'',applyDate:'',plannedStartDate:'',plannedEndDate:'',status:'草稿',approver:'',approveDate:'',safetyMeasures:''})
const rules={ticketNo:[{required:true,message:'请输入工作票编号'}],ticketType:[{required:true,message:'请选择工作票类型'}],workContent:[{required:true,message:'请输入工作内容'}],status:[{required:true,message:'请选择状态'}]}
function statusType(s){const m={'草稿':'info','已签发':'warning','执行中':'primary','已完成':'success','已终结':'success'};return m[s]||'info'}
async function load(){loading.value=true;try{const params={page:qp.page,size:qp.size};if(qp.ticketNo)params.ticketNo=qp.ticketNo;if(qp.ticketType)params.ticketType=qp.ticketType;const r=await apiList(params);if(r.code===200){tableData.value=r.data.records||[];total.value=r.data.total||0}}finally{loading.value=false}}
function handleQuery(){qp.page=1;load()}
function resetQuery(){qp.ticketNo='';qp.ticketType='';handleQuery()}
function handlePagination({page,limit}){qp.page=page;qp.size=limit;load()}
function handleAdd(){title.value='新增';Object.assign(form,{id:null,ticketNo:'',ticketType:'',workContent:'',applicant:'',applyDate:'',plannedStartDate:'',plannedEndDate:'',status:'草稿',approver:'',approveDate:'',safetyMeasures:''});visible.value=true}
function handleEdit(row){title.value='编辑';Object.assign(form,{...row});visible.value=true}
async function handleSubmit(){if(!fRef.value)return;try{await fRef.value.validate()}catch{return};submitting.value=true;try{const r=form.id?await apiUpdate({...form}):await apiSave({...form});if(r.code===200){ElMessage.success('保存成功');visible.value=false;load()}}finally{submitting.value=false}}
function handleDelete(row){ElMessageBox.confirm('确认删除?','提示',{type:'warning'}).then(async()=>{await apiDelete(row.id);load()}).catch(()=>{})}
onMounted(()=>{load()})
</script>
<style scoped>.container{padding:0}.tb-ops{margin-bottom:12px}</style>
