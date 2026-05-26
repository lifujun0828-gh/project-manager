<template>
<div class="container">
<el-card shadow="never">
  <el-form :inline="true" :model="qp" size="small">
    <el-form-item label="项目">
      <el-select v-model="qp.projectId" placeholder="选择项目" filterable clearable style="width:220px">
        <el-option v-for="p in projectList" :key="p.id" :label="p.name" :value="p.id"/>
      </el-select>
    </el-form-item>
    <el-form-item><el-button type="primary" @click="handleQuery">搜索</el-button><el-button @click="resetQuery">重置</el-button></el-form-item>
  </el-form>
</el-card>
<el-card shadow="never" style="margin-top:12px">
  <div class="tb-ops"><el-button type="primary" size="small" @click="handleAdd">新增</el-button></div>
  <el-table v-loading="loading" :data="tableData" border>
    <el-table-column prop="approvalType" label="证照类型" width="130">
      <template #default="{row}"><el-tag size="small">{{row.approvalType||'-'}}</el-tag></template>
    </el-table-column>
    <el-table-column prop="approvalNo" label="证照编号" width="150"/>
    <el-table-column prop="approvalDate" label="审批日期" width="110"/>
    <el-table-column prop="expiryDate" label="到期日期" width="110">
      <template #default="{row}">
        <span :style="{color: (row.expiryDate&&new Date(row.expiryDate)<new Date()&&row.status!==1)?'red':''}">{{ row.expiryDate||'-' }}</span>
      </template>
    </el-table-column>
    <el-table-column prop="issuingAuthority" label="颁发机关" width="140"/>
    <el-table-column prop="status" label="状态" width="80" align="center">
      <template #default="{row}"><el-tag :type="row.status===1?'success':'warning'" size="small">{{row.status===1?'有效':'过期'}}</el-tag></template>
    </el-table-column>
    <el-table-column prop="attachmentUrls" label="附件" min-width="150">
      <template #default="{row}"><a v-if="row.attachmentUrls" :href="row.attachmentUrls" target="_blank" style="color:#409eff">查看</a><span v-else>-</span></template>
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
  <el-form-item label="证照类型" prop="approvalType">
    <el-select v-model="form.approvalType" style="width:100%">
      <el-option label="发改委备案" value="发改委备案"/><el-option label="环评批复" value="环评批复"/><el-option label="土地预审" value="土地预审"/><el-option label="电网接入意见" value="电网接入意见"/><el-option label="水保方案" value="水保方案"/>
    </el-select>
  </el-form-item>
  <el-form-item label="证照编号" prop="approvalNo"><el-input v-model="form.approvalNo"/></el-form-item>
  <el-form-item label="审批日期" prop="approvalDate"><el-date-picker v-model="form.approvalDate" type="date" value-format="YYYY-MM-DD" style="width:100%"/></el-form-item>
  <el-form-item label="到期日期" prop="expiryDate"><el-date-picker v-model="form.expiryDate" type="date" value-format="YYYY-MM-DD" style="width:100%"/></el-form-item>
  <el-form-item label="颁发机关"><el-input v-model="form.issuingAuthority"/></el-form-item>
  <el-form-item label="有效状态"><el-switch v-model="form.status" :active-value="1" :inactive-value="0"/></el-form-item>
  <el-form-item label="附件地址"><el-input v-model="form.attachmentUrls"/></el-form-item>
</el-form><template #footer><el-button @click="visible=false">取消</el-button><el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button></template></el-dialog>
</div>
</template>
<script setup>
const apiList=(p)=>request({url:'/biz/project-approval/list',method:'get',params:p})
const apiSave=(d)=>request({url:'/biz/project-approval',method:'post',data:d})
const apiUpdate=(d)=>request({url:'/biz/project-approval',method:'put',data:d})
const apiDelete=(id)=>request({url:'/biz/project-approval/'+id,method:'delete'})
import {ref,reactive,onMounted} from 'vue';import {ElMessage,ElMessageBox} from 'element-plus';import Pagination from '@/components/Pagination.vue';import request from '@/utils/request'
const loading=ref(false),submitting=ref(false),visible=ref(false),title=ref('新增'),fRef=ref(null),tableData=ref([]),total=ref(0),projectList=ref([])
const qp=reactive({page:1,size:10,projectId:null})
const form=reactive({id:null,projectId:null,approvalType:'',approvalNo:'',approvalDate:'',expiryDate:'',issuingAuthority:'',status:1,attachmentUrls:''})
const rules={approvalType:[{required:true,message:'请选择证照类型'}],approvalNo:[{required:true,message:'请输入证照编号'}],projectId:[{required:true,message:'请选择项目'}]}
async function loadProjectList(){try{const r=await request({url:'/biz/project/list',method:'get',params:{page:1,size:999}});if(r.code===200){projectList.value=r.data.records||r.data||[]}}catch(e){}}
async function load(){loading.value=true;try{const params={page:qp.page,size:qp.size};if(qp.projectId)params.projectId=qp.projectId;const r=await apiList(params);if(r.code===200){tableData.value=r.data.records||[];total.value=r.data.total||0}}finally{loading.value=false}}
function handleQuery(){qp.page=1;load()}
function resetQuery(){qp.projectId=null;handleQuery()}
function handlePagination({page,limit}){qp.page=page;qp.size=limit;load()}
function handleAdd(){title.value='新增';Object.assign(form,{id:null,projectId:null,approvalType:'',approvalNo:'',approvalDate:'',expiryDate:'',issuingAuthority:'',status:1,attachmentUrls:''});visible.value=true}
function handleEdit(row){title.value='编辑';Object.assign(form,{...row});visible.value=true}
async function handleSubmit(){if(!fRef.value)return;try{await fRef.value.validate()}catch{return};submitting.value=true;try{const r=form.id?await apiUpdate({...form}):await apiSave({...form});if(r.code===200){ElMessage.success('保存成功');visible.value=false;load()}}finally{submitting.value=false}}
function handleDelete(row){ElMessageBox.confirm('确认删除?','提示',{type:'warning'}).then(async()=>{await apiDelete(row.id);load()}).catch(()=>{})}
onMounted(()=>{loadProjectList();load()})
</script>
<style scoped>.container{padding:0}.tb-ops{margin-bottom:12px}</style>
