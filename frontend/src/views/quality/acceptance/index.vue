<template>
<div class="container">
<el-card shadow="never">
  <el-form :inline="true" :model="qp" size="small">
    <el-form-item label="项目">
      <el-select v-model="qp.projectId" placeholder="选择项目" filterable clearable style="width:220px">
        <el-option v-for="p in projectList" :key="p.id" :label="p.name" :value="p.id"/>
      </el-select>
    </el-form-item>
    <el-form-item label="验收编号"><el-input v-model="qp.acceptanceNo" placeholder="验收编号" clearable style="width:160px"/></el-form-item>
    <el-form-item><el-button type="primary" @click="handleQuery">搜索</el-button><el-button @click="resetQuery">重置</el-button></el-form-item>
  </el-form>
</el-card>
<el-card shadow="never" style="margin-top:12px">
  <div class="tb-ops"><el-button type="primary" size="small" @click="handleAdd">新增</el-button></div>
  <el-table v-loading="loading" :data="tableData" border>
    <el-table-column prop="acceptanceNo" label="验收编号" width="130"/>
    <el-table-column label="项目" width="150"><template #default="{row}">{{ getProjectName(row.projectId) }}</template></el-table-column>
    <el-table-column prop="acceptanceType" label="验收类型" width="130"><template #default="{row}"><el-tag size="small">{{row.acceptanceType||'-'}}</el-tag></template></el-table-column>
    <el-table-column prop="acceptanceDate" label="验收日期" width="110"/>
    <el-table-column prop="inspector" label="验收人" width="90"/>
    <el-table-column prop="result" label="验收结果" width="90" align="center">
      <template #default="{row}"><el-tag :type="resultType(row.result)" size="small">{{row.result||'-'}}</el-tag></template>
    </el-table-column>
    <el-table-column prop="issueDesc" label="问题描述" min-width="160" show-overflow-tooltip/>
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
  <el-form-item label="验收编号" prop="acceptanceNo"><el-input v-model="form.acceptanceNo"/></el-form-item>
  <el-form-item label="验收类型" prop="acceptanceType">
    <el-select v-model="form.acceptanceType" style="width:100%">
      <el-option label="分项验收" value="分项验收"/><el-option label="分部验收" value="分部验收"/><el-option label="单位工程验收" value="单位工程验收"/><el-option label="竣工验收" value="竣工验收"/>
    </el-select>
  </el-form-item>
  <el-form-item label="验收日期"><el-date-picker v-model="form.acceptanceDate" type="date" value-format="YYYY-MM-DD" style="width:100%"/></el-form-item>
  <el-form-item label="验收人"><el-input v-model="form.inspector"/></el-form-item>
  <el-form-item label="验收结果" prop="result">
    <el-select v-model="form.result" style="width:100%">
      <el-option label="通过" value="通过"/><el-option label="整改" value="整改"/><el-option label="未通过" value="未通过"/>
    </el-select>
  </el-form-item>
  <el-form-item label="问题描述"><el-input v-model="form.issueDesc" type="textarea" :rows="2"/></el-form-item>
  <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" :rows="2"/></el-form-item>
</el-form><template #footer><el-button @click="visible=false">取消</el-button><el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button></template></el-dialog>
</div>
</template>
<script setup>
const apiList=(p)=>request({url:'/biz/quality-acceptance/list',method:'get',params:p})
const apiSave=(d)=>request({url:'/biz/quality-acceptance',method:'post',data:d})
const apiUpdate=(d)=>request({url:'/biz/quality-acceptance',method:'put',data:d})
const apiDelete=(id)=>request({url:'/biz/quality-acceptance/'+id,method:'delete'})
import {ref,reactive,onMounted} from 'vue';import {ElMessage,ElMessageBox} from 'element-plus';import Pagination from '@/components/Pagination.vue';import request from '@/utils/request'
const loading=ref(false),submitting=ref(false),visible=ref(false),title=ref('新增'),fRef=ref(null),tableData=ref([]),total=ref(0),projectList=ref([])
const qp=reactive({page:1,size:10,projectId:null,acceptanceNo:''})
const form=reactive({id:null,projectId:null,acceptanceNo:'',acceptanceType:'',acceptanceDate:'',inspector:'',result:'通过',issueDesc:'',remark:''})
const rules={projectId:[{required:true,message:'请选择项目'}],acceptanceNo:[{required:true,message:'请输入验收编号'}],acceptanceType:[{required:true,message:'请选择验收类型'}],result:[{required:true,message:'请选择验收结果'}]}
function resultType(r){const m={'通过':'success','整改':'warning','未通过':'danger'};return m[r]||'info'}
function getProjectName(id){const p=projectList.value.find(v=>v.id===id);return p?p.name:'-'}
async function loadProjectList(){try{const r=await request({url:'/biz/project/list',method:'get',params:{page:1,size:999}});if(r.code===200){projectList.value=r.data.records||r.data||[]}}catch(e){}}
async function load(){loading.value=true;try{const params={page:qp.page,size:qp.size};if(qp.projectId)params.projectId=qp.projectId;if(qp.acceptanceNo)params.acceptanceNo=qp.acceptanceNo;const r=await apiList(params);if(r.code===200){tableData.value=r.data.records||[];total.value=r.data.total||0}}finally{loading.value=false}}
function handleQuery(){qp.page=1;load()}
function resetQuery(){qp.projectId=null;qp.acceptanceNo='';handleQuery()}
function handlePagination({page,limit}){qp.page=page;qp.size=limit;load()}
function handleAdd(){title.value='新增';Object.assign(form,{id:null,projectId:null,acceptanceNo:'',acceptanceType:'',acceptanceDate:'',inspector:'',result:'通过',issueDesc:'',remark:''});visible.value=true}
function handleEdit(row){title.value='编辑';Object.assign(form,{...row});visible.value=true}
async function handleSubmit(){if(!fRef.value)return;try{await fRef.value.validate()}catch{return};submitting.value=true;try{const r=form.id?await apiUpdate({...form}):await apiSave({...form});if(r.code===200){ElMessage.success('保存成功');visible.value=false;load()}}finally{submitting.value=false}}
function handleDelete(row){ElMessageBox.confirm('确认删除?','提示',{type:'warning'}).then(async()=>{await apiDelete(row.id);load()}).catch(()=>{})}
onMounted(()=>{loadProjectList();load()})
</script>
<style scoped>.container{padding:0}.tb-ops{margin-bottom:12px}</style>
