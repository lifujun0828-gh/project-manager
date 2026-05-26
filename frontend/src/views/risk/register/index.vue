<template>
<div class="container">
<el-card shadow="never">
  <el-form :inline="true" :model="qp" size="small">
    <el-form-item label="风险名称"><el-input v-model="qp.riskName" placeholder="风险名称" clearable style="width:160px"/></el-form-item>
    <el-form-item label="风险类型">
      <el-select v-model="qp.riskType" placeholder="请选择" clearable style="width:140px">
        <el-option label="技术风险" value="技术风险"/><el-option label="管理风险" value="管理风险"/><el-option label="外部风险" value="外部风险"/><el-option label="安全风险" value="安全风险"/>
      </el-select>
    </el-form-item>
    <el-form-item><el-button type="primary" @click="handleQuery">搜索</el-button><el-button @click="resetQuery">重置</el-button></el-form-item>
  </el-form>
</el-card>
<el-card shadow="never" style="margin-top:12px">
  <div class="tb-ops"><el-button type="primary" size="small" @click="handleAdd">新增</el-button></div>
  <el-table v-loading="loading" :data="tableData" border>
    <el-table-column prop="riskName" label="风险名称" width="150"/>
    <el-table-column prop="riskType" label="风险类型" width="100"><template #default="{row}"><el-tag size="small">{{row.riskType||'-'}}</el-tag></template></el-table-column>
    <el-table-column prop="riskLevel" label="风险等级" width="80" align="center">
      <template #default="{row}"><el-tag :type="levelType(row.riskLevel)" size="small">{{row.riskLevel||'-'}}</el-tag></template>
    </el-table-column>
    <el-table-column prop="probability" label="发生概率" width="80" align="center">
      <template #default="{row}"><el-tag :type="probType(row.probability)" size="small">{{row.probability||'-'}}</el-tag></template>
    </el-table-column>
    <el-table-column prop="impact" label="影响描述" min-width="140" show-overflow-tooltip/>
    <el-table-column prop="status" label="状态" width="80" align="center">
      <template #default="{row}"><el-tag :type="statusType(row.status)" size="small">{{row.status||'-'}}</el-tag></template>
    </el-table-column>
    <el-table-column prop="owner" label="责任人" width="90"/>
    <el-table-column prop="identifiedDate" label="识别日期" width="110"/>
    <el-table-column label="操作" width="140" fixed="right" align="center">
      <template #default="{row}"><el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button><el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button></template>
    </el-table-column>
  </el-table>
  <Pagination :total="total" :page="qp.page" :limit="qp.size" @pagination="handlePagination"/>
</el-card>
<el-dialog v-model="visible" :title="title" width="600px"><el-form ref="fRef" :model="form" :rules="rules" label-width="100px" size="small">
  <el-form-item label="风险名称" prop="riskName"><el-input v-model="form.riskName"/></el-form-item>
  <el-form-item label="风险类型" prop="riskType">
    <el-select v-model="form.riskType" style="width:100%">
      <el-option label="技术风险" value="技术风险"/><el-option label="管理风险" value="管理风险"/><el-option label="外部风险" value="外部风险"/><el-option label="安全风险" value="安全风险"/>
    </el-select>
  </el-form-item>
  <el-form-item label="风险等级" prop="riskLevel">
    <el-select v-model="form.riskLevel" style="width:100%">
      <el-option label="高" value="高"/><el-option label="中" value="中"/><el-option label="低" value="低"/>
    </el-select>
  </el-form-item>
  <el-form-item label="发生概率" prop="probability">
    <el-select v-model="form.probability" style="width:100%">
      <el-option label="高" value="高"/><el-option label="中" value="中"/><el-option label="低" value="低"/>
    </el-select>
  </el-form-item>
  <el-form-item label="影响描述"><el-input v-model="form.impact" type="textarea" :rows="2"/></el-form-item>
  <el-form-item label="状态" prop="status">
    <el-select v-model="form.status" style="width:100%">
      <el-option label="识别" value="识别"/><el-option label="评估" value="评估"/><el-option label="应对" value="应对"/><el-option label="监控" value="监控"/><el-option label="关闭" value="关闭"/>
    </el-select>
  </el-form-item>
  <el-form-item label="责任人"><el-input v-model="form.owner"/></el-form-item>
  <el-form-item label="识别日期"><el-date-picker v-model="form.identifiedDate" type="date" value-format="YYYY-MM-DD" style="width:100%"/></el-form-item>
  <el-form-item label="应对措施"><el-input v-model="form.mitigationPlan" type="textarea" :rows="3"/></el-form-item>
</el-form><template #footer><el-button @click="visible=false">取消</el-button><el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button></template></el-dialog>
</div>
</template>
<script setup>
const apiList=(p)=>request({url:'/biz/risk-register/list',method:'get',params:p})
const apiSave=(d)=>request({url:'/biz/risk-register',method:'post',data:d})
const apiUpdate=(d)=>request({url:'/biz/risk-register',method:'put',data:d})
const apiDelete=(id)=>request({url:'/biz/risk-register/'+id,method:'delete'})
import {ref,reactive,onMounted} from 'vue';import {ElMessage,ElMessageBox} from 'element-plus';import Pagination from '@/components/Pagination.vue';import request from '@/utils/request'
const loading=ref(false),submitting=ref(false),visible=ref(false),title=ref('新增'),fRef=ref(null),tableData=ref([]),total=ref(0)
const qp=reactive({page:1,size:10,riskName:'',riskType:''})
const form=reactive({id:null,riskName:'',riskType:'',riskLevel:'中',probability:'中',impact:'',status:'识别',owner:'',identifiedDate:'',mitigationPlan:''})
const rules={riskName:[{required:true,message:'请输入风险名称'}],riskType:[{required:true,message:'请选择风险类型'}],riskLevel:[{required:true,message:'请选择风险等级'}],probability:[{required:true,message:'请选择发生概率'}],status:[{required:true,message:'请选择状态'}]}
function levelType(l){const m={'高':'danger','中':'warning','低':'success'};return m[l]||'info'}
function probType(p){const m={'高':'danger','中':'warning','低':'success'};return m[p]||'info'}
function statusType(s){const m={'识别':'info','评估':'warning','应对':'primary','监控':'primary','关闭':'success'};return m[s]||'info'}
async function load(){loading.value=true;try{const params={page:qp.page,size:qp.size};if(qp.riskName)params.riskName=qp.riskName;if(qp.riskType)params.riskType=qp.riskType;const r=await apiList(params);if(r.code===200){tableData.value=r.data.records||[];total.value=r.data.total||0}}finally{loading.value=false}}
function handleQuery(){qp.page=1;load()}
function resetQuery(){qp.riskName='';qp.riskType='';handleQuery()}
function handlePagination({page,limit}){qp.page=page;qp.size=limit;load()}
function handleAdd(){title.value='新增';Object.assign(form,{id:null,riskName:'',riskType:'',riskLevel:'中',probability:'中',impact:'',status:'识别',owner:'',identifiedDate:'',mitigationPlan:''});visible.value=true}
function handleEdit(row){title.value='编辑';Object.assign(form,{...row});visible.value=true}
async function handleSubmit(){if(!fRef.value)return;try{await fRef.value.validate()}catch{return};submitting.value=true;try{const r=form.id?await apiUpdate({...form}):await apiSave({...form});if(r.code===200){ElMessage.success('保存成功');visible.value=false;load()}}finally{submitting.value=false}}
function handleDelete(row){ElMessageBox.confirm('确认删除?','提示',{type:'warning'}).then(async()=>{await apiDelete(row.id);load()}).catch(()=>{})}
onMounted(()=>{load()})
</script>
<style scoped>.container{padding:0}.tb-ops{margin-bottom:12px}</style>
