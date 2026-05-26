<template>
<div class="container">
<el-card shadow="never">
  <el-form :inline="true" :model="qp" size="small">
    <el-form-item label="项目">
      <el-select v-model="qp.projectId" placeholder="选择项目" filterable clearable style="width:220px">
        <el-option v-for="p in projectList" :key="p.id" :label="p.name" :value="p.id"/>
      </el-select>
    </el-form-item>
    <el-form-item label="区域类型">
      <el-select v-model="qp.areaType" placeholder="请选择" clearable style="width:140px">
        <el-option label="光伏方阵" value="光伏方阵"/><el-option label="升压站" value="升压站"/><el-option label="储能区" value="储能区"/><el-option label="办公区" value="办公区"/><el-option label="进场道路" value="进场道路"/>
      </el-select>
    </el-form-item>
    <el-form-item><el-button type="primary" @click="handleQuery">搜索</el-button><el-button @click="resetQuery">重置</el-button></el-form-item>
  </el-form>
</el-card>
<el-card shadow="never" style="margin-top:12px">
  <div class="tb-ops"><el-button type="primary" size="small" @click="handleAdd">新增</el-button></div>
  <el-table v-loading="loading" :data="tableData" border>
    <el-table-column prop="areaName" label="区域名称" width="130"/>
    <el-table-column prop="areaCode" label="区域编号" width="110"/>
    <el-table-column prop="areaType" label="区域类型" width="100"><template #default="{row}"><el-tag size="small">{{row.areaType||'-'}}</el-tag></template></el-table-column>
    <el-table-column prop="totalCapacity" label="总容量" width="90"/>
    <el-table-column prop="panelCount" label="组件数量" width="90"/>
    <el-table-column prop="inverterCount" label="逆变器数" width="90"/>
    <el-table-column prop="bracketType" label="支架类型" width="100"/>
    <el-table-column prop="landArea" label="占地面积" width="90"/>
    <el-table-column prop="constructionStatus" label="施工进度" width="180">
      <template #default="{row}"><el-progress :percentage="(row.constructionStatus||0)*16.67" :stroke-width="8" :color="row.constructionStatus===6?'#67c23a':'#409eff'"/></template>
    </el-table-column>
    <el-table-column prop="plannedStartDate" label="计划开始" width="100"/>
    <el-table-column prop="plannedEndDate" label="计划结束" width="100"/>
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
  <el-form-item label="区域名称" prop="areaName"><el-input v-model="form.areaName"/></el-form-item>
  <el-form-item label="区域编号"><el-input v-model="form.areaCode"/></el-form-item>
  <el-form-item label="区域类型" prop="areaType">
    <el-select v-model="form.areaType" style="width:100%">
      <el-option label="光伏方阵" value="光伏方阵"/><el-option label="升压站" value="升压站"/><el-option label="储能区" value="储能区"/><el-option label="办公区" value="办公区"/><el-option label="进场道路" value="进场道路"/>
    </el-select>
  </el-form-item>
  <el-form-item label="总容量"><el-input v-model="form.totalCapacity"/></el-form-item>
  <el-form-item label="组件数量"><el-input v-model="form.panelCount"/></el-form-item>
  <el-form-item label="逆变器数量"><el-input v-model="form.inverterCount"/></el-form-item>
  <el-form-item label="支架类型"><el-input v-model="form.bracketType"/></el-form-item>
  <el-form-item label="占地面积"><el-input v-model="form.landArea"/></el-form-item>
  <el-form-item label="施工进度">
    <el-select v-model="form.constructionStatus" style="width:100%">
      <el-option label="0-场地平整" :value="0"/><el-option label="1-基础施工" :value="1"/><el-option label="2-支架安装" :value="2"/><el-option label="3-组件安装" :value="3"/><el-option label="4-电气安装" :value="4"/><el-option label="5-调试" :value="5"/><el-option label="6-并网" :value="6"/>
    </el-select>
  </el-form-item>
  <el-form-item label="计划开始"><el-date-picker v-model="form.plannedStartDate" type="date" value-format="YYYY-MM-DD" style="width:100%"/></el-form-item>
  <el-form-item label="计划结束"><el-date-picker v-model="form.plannedEndDate" type="date" value-format="YYYY-MM-DD" style="width:100%"/></el-form-item>
  <el-form-item label="实际开始"><el-date-picker v-model="form.actualStartDate" type="date" value-format="YYYY-MM-DD" style="width:100%"/></el-form-item>
  <el-form-item label="实际结束"><el-date-picker v-model="form.actualEndDate" type="date" value-format="YYYY-MM-DD" style="width:100%"/></el-form-item>
</el-form><template #footer><el-button @click="visible=false">取消</el-button><el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button></template></el-dialog>
</div>
</template>
<script setup>
const apiList=(p)=>request({url:'/biz/station-area/list',method:'get',params:p})
const apiSave=(d)=>request({url:'/biz/station-area',method:'post',data:d})
const apiUpdate=(d)=>request({url:'/biz/station-area',method:'put',data:d})
const apiDelete=(id)=>request({url:'/biz/station-area/'+id,method:'delete'})
import {ref,reactive,onMounted} from 'vue';import {ElMessage,ElMessageBox} from 'element-plus';import Pagination from '@/components/Pagination.vue';import request from '@/utils/request'
const loading=ref(false),submitting=ref(false),visible=ref(false),title=ref('新增'),fRef=ref(null),tableData=ref([]),total=ref(0),projectList=ref([])
const qp=reactive({page:1,size:10,projectId:null,areaType:''})
const form=reactive({id:null,projectId:null,areaName:'',areaCode:'',areaType:'',totalCapacity:'',panelCount:'',inverterCount:'',bracketType:'',landArea:'',constructionStatus:0,plannedStartDate:'',plannedEndDate:'',actualStartDate:'',actualEndDate:''})
const rules={projectId:[{required:true,message:'请选择项目'}],areaName:[{required:true,message:'请输入区域名称'}],areaType:[{required:true,message:'请选择区域类型'}]}
async function loadProjectList(){try{const r=await request({url:'/biz/project/list',method:'get',params:{page:1,size:999}});if(r.code===200){projectList.value=r.data.records||r.data||[]}}catch(e){}}
async function load(){loading.value=true;try{const params={page:qp.page,size:qp.size};if(qp.projectId)params.projectId=qp.projectId;if(qp.areaType)params.areaType=qp.areaType;const r=await apiList(params);if(r.code===200){tableData.value=r.data.records||[];total.value=r.data.total||0}}finally{loading.value=false}}
function handleQuery(){qp.page=1;load()}
function resetQuery(){qp.projectId=null;qp.areaType='';handleQuery()}
function handlePagination({page,limit}){qp.page=page;qp.size=limit;load()}
function handleAdd(){title.value='新增';Object.assign(form,{id:null,projectId:null,areaName:'',areaCode:'',areaType:'',totalCapacity:'',panelCount:'',inverterCount:'',bracketType:'',landArea:'',constructionStatus:0,plannedStartDate:'',plannedEndDate:'',actualStartDate:'',actualEndDate:''});visible.value=true}
function handleEdit(row){title.value='编辑';Object.assign(form,{...row});visible.value=true}
async function handleSubmit(){if(!fRef.value)return;try{await fRef.value.validate()}catch{return};submitting.value=true;try{const r=form.id?await apiUpdate({...form}):await apiSave({...form});if(r.code===200){ElMessage.success('保存成功');visible.value=false;load()}}finally{submitting.value=false}}
function handleDelete(row){ElMessageBox.confirm('确认删除?','提示',{type:'warning'}).then(async()=>{await apiDelete(row.id);load()}).catch(()=>{})}
onMounted(()=>{loadProjectList();load()})
</script>
<style scoped>.container{padding:0}.tb-ops{margin-bottom:12px}</style>
