<template>
<div class="container">
<el-card shadow="never">
  <el-form :inline="true" :model="qp" size="small">
    <el-form-item label="项目">
      <el-select v-model="qp.projectId" placeholder="选择项目" filterable clearable style="width:220px" @change="handleQuery">
        <el-option v-for="p in projectList" :key="p.id" :label="p.name" :value="p.id"/>
      </el-select>
    </el-form-item>
    <el-form-item label="任务名称"><el-input v-model="qp.taskName" placeholder="任务名称" clearable style="width:160px"/></el-form-item>
    <el-form-item label="状态">
      <el-select v-model="qp.status" placeholder="请选择" clearable style="width:120px">
        <el-option label="未开始" :value="0"/><el-option label="进行中" :value="1"/><el-option label="已完成" :value="2"/><el-option label="暂停" :value="3"/>
      </el-select>
    </el-form-item>
    <el-form-item><el-button type="primary" @click="handleQuery">搜索</el-button><el-button @click="resetQuery">重置</el-button></el-form-item>
  </el-form>
</el-card>
<el-card shadow="never" style="margin-top:12px">
  <div class="tb-ops">
    <el-button type="primary" size="small" @click="handleAdd(null)">新增顶级任务</el-button>
    <el-button size="small" @click="expandAll">展开全部</el-button>
    <el-button size="small" @click="collapseAll">收起全部</el-button>
  </div>
  <el-table v-loading="loading" :data="treeData" row-key="id" border size="small" :tree-props="{children:'children',hasChildren:'hasChildren'}" ref="tableRef" default-expand-all>
    <el-table-column prop="taskName" label="任务名称" min-width="180" show-overflow-tooltip/>
    <el-table-column prop="assigneeName" label="负责人" width="100" align="center"/>
    <el-table-column label="计划起止" width="200">
      <template #default="{row}">{{ row.plannedStartDate||'-' }} ~ {{ row.plannedEndDate||'-' }}</template>
    </el-table-column>
    <el-table-column label="进度" width="140">
      <template #default="{row}"><el-progress :percentage="row.progressPct||0" :stroke-width="8" :color="row.status===2?'#67c23a':'#409eff'"/></template>
    </el-table-column>
    <el-table-column prop="weight" label="权重" width="70" align="center"><template #default="{row}">{{ row.weight||'-' }}</template></el-table-column>
    <el-table-column label="状态" width="80" align="center">
      <template #default="{row}"><el-tag :type="statusTagType(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag></template>
    </el-table-column>
    <el-table-column label="操作" width="240" fixed="right" align="center">
      <template #default="{row}"><el-button link type="primary" size="small" @click="handleAdd(row)">子任务</el-button><el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button><el-button link type="success" size="small" @click="handleProgress(row)">进度</el-button><el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button></template>
    </el-table-column>
  </el-table>
</el-card>
<el-dialog v-model="visible" :title="title" width="560px" @closed="handleDialogClosed"><el-form ref="fRef" :model="form" :rules="rules" label-width="90px" size="small">
  <el-form-item label="任务名称" prop="taskName"><el-input v-model="form.taskName" maxlength="100"/></el-form-item>
  <el-row :gutter="12">
    <el-col :span="12"><el-form-item label="计划开始"><el-date-picker v-model="form.plannedStartDate" type="date" value-format="YYYY-MM-DD" style="width:100%"/></el-form-item></el-col>
    <el-col :span="12"><el-form-item label="计划结束"><el-date-picker v-model="form.plannedEndDate" type="date" value-format="YYYY-MM-DD" style="width:100%"/></el-form-item></el-col>
  </el-row>
  <el-row :gutter="12">
    <el-col :span="12"><el-form-item label="实际开始"><el-date-picker v-model="form.actualStartDate" type="date" value-format="YYYY-MM-DD" style="width:100%"/></el-form-item></el-col>
    <el-col :span="12"><el-form-item label="实际结束"><el-date-picker v-model="form.actualEndDate" type="date" value-format="YYYY-MM-DD" style="width:100%"/></el-form-item></el-col>
  </el-row>
  <el-row :gutter="12">
    <el-col :span="12"><el-form-item label="负责人"><el-input v-model="form.assigneeName"/></el-form-item></el-col>
    <el-col :span="12"><el-form-item label="权重"><el-input-number v-model="form.weight" :min="0" :max="1000" style="width:100%" controls-position="right"/></el-form-item></el-col>
  </el-row>
  <el-form-item label="任务状态">
    <el-select v-model="form.status" style="width:100%">
      <el-option label="未开始" :value="0"/><el-option label="进行中" :value="1"/><el-option label="已完成" :value="2"/><el-option label="暂停" :value="3"/>
    </el-select>
  </el-form-item>
  <el-form-item label="完成进度"><el-input-number v-model="form.progressPct" :min="0" :max="100" style="width:100%" controls-position="right"/></el-form-item>
  <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" :rows="3" maxlength="500"/></el-form-item>
</el-form><template #footer><el-button @click="visible=false">取消</el-button><el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button></template></el-dialog>
<el-dialog v-model="progressVisible" title="汇报进度" width="400px"><el-form label-width="80px" size="small">
  <el-form-item label="完成进度"><el-input-number v-model="progressForm.progressPct" :min="0" :max="100" style="width:100%" controls-position="right"/></el-form-item>
  <el-form-item label="任务状态">
    <el-select v-model="progressForm.status" style="width:100%">
      <el-option label="未开始" :value="0"/><el-option label="进行中" :value="1"/><el-option label="已完成" :value="2"/>
    </el-select>
  </el-form-item>
  <el-form-item label="实际开始"><el-date-picker v-model="progressForm.actualStartDate" type="date" value-format="YYYY-MM-DD" style="width:100%"/></el-form-item>
  <el-form-item label="实际结束"><el-date-picker v-model="progressForm.actualEndDate" type="date" value-format="YYYY-MM-DD" style="width:100%"/></el-form-item>
</el-form><template #footer><el-button @click="progressVisible=false">取消</el-button><el-button type="primary" :loading="progressSubmitting" @click="handleProgressSubmit">确定</el-button></template></el-dialog>
</div>
</template>
<script setup>
import {ref,reactive,onMounted,nextTick} from 'vue';import {ElMessage,ElMessageBox} from 'element-plus';import request from '@/utils/request'
const apiList=(params)=>request({url:'/biz/wbs/list',method:'get',params})
const apiSave=(data)=>request({url:'/biz/wbs',method:'post',data})
const apiUpdate=(data)=>request({url:'/biz/wbs',method:'put',data})
const apiDelete=(id)=>request({url:'/biz/wbs/'+id,method:'delete'})
const loading=ref(false),submitting=ref(false),visible=ref(false),title=ref('新增'),fRef=ref(null),tableRef=ref(null),treeData=ref([]),projectList=ref([])
const progressVisible=ref(false),progressSubmitting=ref(false),currentProgressId=ref(null)
const qp=reactive({projectId:null,taskName:'',status:null})
const form=reactive({id:null,projectId:null,parentId:0,taskName:'',plannedStartDate:'',plannedEndDate:'',actualStartDate:'',actualEndDate:'',assigneeName:'',weight:100,status:0,progressPct:0,remark:''})
const progressForm=reactive({progressPct:0,status:0,actualStartDate:'',actualEndDate:''})
const rules={taskName:[{required:true,message:'请输入任务名称',trigger:'blur'}]}
function statusTagType(s){const m={0:'info',1:'',2:'success',3:'warning'};return m[s]||'info'}
function statusLabel(s){const m={0:'未开始',1:'进行中',2:'已完成',3:'暂停'};return m[s]||'未知'}
function buildTree(list){if(!list||list.length===0)return[];const map={},roots=[];list.forEach(item=>{map[item.id]={...item,children:[]}});list.forEach(item=>{const node=map[item.id];if(item.parentId&&map[item.parentId]){map[item.parentId].children.push(node)}else{roots.push(node)}});return roots}
function expandAll(){if(tableRef.value){expandAllRecursive(treeData.value)}}
function expandAllRecursive(nodes){nodes.forEach(node=>{if(tableRef.value){tableRef.value.toggleRowExpansion(node,true)};if(node.children&&node.children.length>0){expandAllRecursive(node.children)}})}
function collapseAll(){if(tableRef.value){collapseAllRecursive(treeData.value)}}
function collapseAllRecursive(nodes){nodes.forEach(node=>{if(node.children&&node.children.length>0){collapseAllRecursive(node.children)};if(tableRef.value){tableRef.value.toggleRowExpansion(node,false)}})}
async function loadProjectList(){try{const r=await request({url:'/biz/project/list',method:'get',params:{page:1,size:999}});if(r.code===200){projectList.value=r.data.records||r.data||[]}}catch(e){}}
async function load(){if(!qp.projectId){treeData.value=[];return};loading.value=true;try{const params={projectId:qp.projectId};if(qp.taskName)params.taskName=qp.taskName;if(qp.status!==null&&qp.status!=='')params.status=qp.status;const r=await apiList(params);if(r.code===200){const list=r.data.records||r.data||[];treeData.value=buildTree(list)}}finally{loading.value=false}}
function handleQuery(){load()}
function resetQuery(){qp.taskName='';qp.status=null;load()}
function resetForm(){Object.assign(form,{id:null,projectId:qp.projectId,parentId:0,taskName:'',plannedStartDate:'',plannedEndDate:'',actualStartDate:'',actualEndDate:'',assigneeName:'',weight:100,status:0,progressPct:0,remark:''})}
function handleAdd(parent){if(!qp.projectId){ElMessage.warning('请先选择项目');return};title.value=parent?'新增子任务':'新增顶级任务';resetForm();form.parentId=parent?parent.id:0;visible.value=true}
function handleEdit(row){title.value='编辑任务';Object.assign(form,{id:row.id,projectId:row.projectId,parentId:row.parentId||0,taskName:row.taskName,plannedStartDate:row.plannedStartDate||'',plannedEndDate:row.plannedEndDate||'',actualStartDate:row.actualStartDate||'',actualEndDate:row.actualEndDate||'',assigneeName:row.assigneeName||'',weight:row.weight||100,status:row.status!==undefined?row.status:0,progressPct:row.progressPct||0,remark:row.remark||''});visible.value=true}
function handleDialogClosed(){fRef.value?.resetFields()}
async function handleSubmit(){if(!fRef.value)return;try{await fRef.value.validate()}catch{return};submitting.value=true;try{const r=form.id?await apiUpdate({...form}):await apiSave({...form});if(r.code===200){ElMessage.success(form.id?'更新成功':'新增成功');visible.value=false;load()}}finally{submitting.value=false}}
function handleDelete(row){ElMessageBox.confirm('确认删除任务「'+row.taskName+'」吗？','删除确认',{type:'warning'}).then(async()=>{await apiDelete(row.id);ElMessage.success('删除成功');load()}).catch(()=>{})}
function handleProgress(row){currentProgressId.value=row.id;progressForm.progressPct=row.progressPct||0;progressForm.status=row.status!==undefined?row.status:0;progressForm.actualStartDate=row.actualStartDate||'';progressForm.actualEndDate=row.actualEndDate||'';progressVisible.value=true}
async function handleProgressSubmit(){progressSubmitting.value=true;try{const r=await apiUpdate({id:currentProgressId.value,progressPct:progressForm.progressPct,status:progressForm.status,actualStartDate:progressForm.actualStartDate||undefined,actualEndDate:progressForm.actualEndDate||undefined});if(r.code===200){ElMessage.success('进度已更新');progressVisible.value=false;load()}}finally{progressSubmitting.value=false}}
onMounted(()=>{loadProjectList()})
</script>
<style scoped>.container{padding:0}.tb-ops{margin-bottom:12px;display:flex;gap:8px}</style>
