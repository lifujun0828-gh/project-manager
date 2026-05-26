<template>
<div class="container">
<el-card shadow="never">
  <el-form :inline="true" :model="qp" size="small">
    <el-form-item label="项目">
      <el-select v-model="qp.projectId" placeholder="选择项目" filterable clearable style="width:220px">
        <el-option v-for="p in projectList" :key="p.id" :label="p.name" :value="p.id"/>
      </el-select>
    </el-form-item>
    <el-form-item label="变更编号"><el-input v-model="qp.changeNo" placeholder="变更编号" clearable style="width:160px"/></el-form-item>
    <el-form-item><el-button type="primary" @click="handleQuery">搜索</el-button><el-button @click="resetQuery">重置</el-button></el-form-item>
  </el-form>
</el-card>
<el-card shadow="never" style="margin-top:12px">
  <div class="tb-ops"><el-button type="primary" size="small" @click="handleAdd">新增</el-button></div>
  <el-table v-loading="loading" :data="tableData" border>
    <el-table-column prop="changeNo" label="变更编号" width="130"/>
    <el-table-column label="项目" width="150"><template #default="{row}">{{ getProjectName(row.projectId) }}</template></el-table-column>
    <el-table-column prop="changeType" label="变更类型" width="100"><template #default="{row}"><el-tag size="small">{{row.changeType||'-'}}</el-tag></template></el-table-column>
    <el-table-column prop="changeReason" label="变更原因" min-width="160" show-overflow-tooltip/>
    <el-table-column prop="applicant" label="申请人" width="90"/>
    <el-table-column prop="applyDate" label="申请日期" width="110"/>
    <el-table-column prop="status" label="状态" width="90" align="center">
      <template #default="{row}"><el-tag :type="statusType(row.status)" size="small">{{row.status||'-'}}</el-tag></template>
    </el-table-column>
    <el-table-column prop="approvedAmount" label="批准金额" width="110"/>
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
  <el-form-item label="变更编号" prop="changeNo"><el-input v-model="form.changeNo"/></el-form-item>
  <el-form-item label="变更类型" prop="changeType">
    <el-select v-model="form.changeType" style="width:100%">
      <el-option label="设计变更" value="设计变更"/><el-option label="施工变更" value="施工变更"/><el-option label="设备变更" value="设备变更"/><el-option label="范围变更" value="范围变更"/>
    </el-select>
  </el-form-item>
  <el-form-item label="变更原因"><el-input v-model="form.changeReason" type="textarea" :rows="3"/></el-form-item>
  <el-form-item label="变更详情"><el-input v-model="form.changeDetail" type="textarea" :rows="3"/></el-form-item>
  <el-form-item label="申请人"><el-input v-model="form.applicant"/></el-form-item>
  <el-form-item label="申请日期"><el-date-picker v-model="form.applyDate" type="date" value-format="YYYY-MM-DD" style="width:100%"/></el-form-item>
  <el-form-item label="状态" prop="status">
    <el-select v-model="form.status" style="width:100%">
      <el-option label="申请" value="申请"/><el-option label="审批中" value="审批中"/><el-option label="已批准" value="已批准"/><el-option label="已驳回" value="已驳回"/>
    </el-select>
  </el-form-item>
  <el-form-item label="批准金额"><el-input v-model="form.approvedAmount"/></el-form-item>
  <el-form-item label="审批人"><el-input v-model="form.approver"/></el-form-item>
  <el-form-item label="审批日期"><el-date-picker v-model="form.approveDate" type="date" value-format="YYYY-MM-DD" style="width:100%"/></el-form-item>
</el-form><template #footer><el-button @click="visible=false">取消</el-button><el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button></template></el-dialog>
</div>
</template>
<script setup>
const apiList=(p)=>request({url:'/biz/change-order/list',method:'get',params:p})
const apiSave=(d)=>request({url:'/biz/change-order',method:'post',data:d})
const apiUpdate=(d)=>request({url:'/biz/change-order',method:'put',data:d})
const apiDelete=(id)=>request({url:'/biz/change-order/'+id,method:'delete'})
import {ref,reactive,onMounted} from 'vue';import {ElMessage,ElMessageBox} from 'element-plus';import Pagination from '@/components/Pagination.vue';import request from '@/utils/request'
const loading=ref(false),submitting=ref(false),visible=ref(false),title=ref('新增'),fRef=ref(null),tableData=ref([]),total=ref(0),projectList=ref([])
const qp=reactive({page:1,size:10,projectId:null,changeNo:''})
const form=reactive({id:null,projectId:null,changeNo:'',changeType:'',changeReason:'',changeDetail:'',applicant:'',applyDate:'',status:'申请',approvedAmount:'',approver:'',approveDate:''})
const rules={projectId:[{required:true,message:'请选择项目'}],changeNo:[{required:true,message:'请输入变更编号'}],changeType:[{required:true,message:'请选择变更类型'}],status:[{required:true,message:'请选择状态'}]}
function statusType(s){const m={'申请':'info','审批中':'warning','已批准':'success','已驳回':'danger'};return m[s]||'info'}
function getProjectName(id){const p=projectList.value.find(v=>v.id===id);return p?p.name:'-'}
async function loadProjectList(){try{const r=await request({url:'/biz/project/list',method:'get',params:{page:1,size:999}});if(r.code===200){projectList.value=r.data.records||r.data||[]}}catch(e){}}
async function load(){loading.value=true;try{const params={page:qp.page,size:qp.size};if(qp.projectId)params.projectId=qp.projectId;if(qp.changeNo)params.changeNo=qp.changeNo;const r=await apiList(params);if(r.code===200){tableData.value=r.data.records||[];total.value=r.data.total||0}}finally{loading.value=false}}
function handleQuery(){qp.page=1;load()}
function resetQuery(){qp.projectId=null;qp.changeNo='';handleQuery()}
function handlePagination({page,limit}){qp.page=page;qp.size=limit;load()}
function handleAdd(){title.value='新增';Object.assign(form,{id:null,projectId:null,changeNo:'',changeType:'',changeReason:'',changeDetail:'',applicant:'',applyDate:'',status:'申请',approvedAmount:'',approver:'',approveDate:''});visible.value=true}
function handleEdit(row){title.value='编辑';Object.assign(form,{...row});visible.value=true}
async function handleSubmit(){if(!fRef.value)return;try{await fRef.value.validate()}catch{return};submitting.value=true;try{const r=form.id?await apiUpdate({...form}):await apiSave({...form});if(r.code===200){ElMessage.success('保存成功');visible.value=false;load()}}finally{submitting.value=false}}
function handleDelete(row){ElMessageBox.confirm('确认删除?','提示',{type:'warning'}).then(async()=>{await apiDelete(row.id);load()}).catch(()=>{})}
onMounted(()=>{loadProjectList();load()})
</script>
<style scoped>.container{padding:0}.tb-ops{margin-bottom:12px}</style>
