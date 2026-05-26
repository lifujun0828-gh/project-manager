<template>
<div class="container">
<el-card shadow="never">
  <el-form :inline="true" :model="qp" size="small">
    <el-form-item label="项目">
      <el-select v-model="qp.projectId" placeholder="选择项目" filterable clearable style="width:220px">
        <el-option v-for="p in projectList" :key="p.id" :label="p.name" :value="p.id"/>
      </el-select>
    </el-form-item>
    <el-form-item label="测试编号"><el-input v-model="qp.testNo" placeholder="测试编号" clearable style="width:160px"/></el-form-item>
    <el-form-item><el-button type="primary" @click="handleQuery">搜索</el-button><el-button @click="resetQuery">重置</el-button></el-form-item>
  </el-form>
</el-card>
<el-card shadow="never" style="margin-top:12px">
  <div class="tb-ops"><el-button type="primary" size="small" @click="handleAdd">新增</el-button></div>
  <el-table v-loading="loading" :data="tableData" border>
    <el-table-column prop="testNo" label="测试编号" width="120"/>
    <el-table-column label="项目" width="150"><template #default="{row}">{{ getProjectName(row.projectId) }}</template></el-table-column>
    <el-table-column prop="testType" label="测试类型" width="120"><template #default="{row}"><el-tag size="small">{{row.testType||'-'}}</el-tag></template></el-table-column>
    <el-table-column prop="testDate" label="测试日期" width="110"/>
    <el-table-column prop="tester" label="测试人" width="90"/>
    <el-table-column prop="testResult" label="测试结果" width="90" align="center">
      <template #default="{row}"><el-tag :type="resultType(row.testResult)" size="small">{{row.testResult||'-'}}</el-tag></template>
    </el-table-column>
    <el-table-column prop="powerOutput" label="功率输出" width="90"/>
    <el-table-column prop="efficiency" label="效率" width="80"/>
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
  <el-form-item label="测试编号" prop="testNo"><el-input v-model="form.testNo"/></el-form-item>
  <el-form-item label="测试类型" prop="testType">
    <el-select v-model="form.testType" style="width:100%">
      <el-option label="逆变器测试" value="逆变器测试"/><el-option label="电能质量" value="电能质量"/><el-option label="孤岛保护" value="孤岛保护"/><el-option label="低电压穿越" value="低电压穿越"/><el-option label="功率控制" value="功率控制"/>
    </el-select>
  </el-form-item>
  <el-form-item label="测试日期"><el-date-picker v-model="form.testDate" type="date" value-format="YYYY-MM-DD" style="width:100%"/></el-form-item>
  <el-form-item label="测试人"><el-input v-model="form.tester"/></el-form-item>
  <el-form-item label="测试结果" prop="testResult">
    <el-select v-model="form.testResult" style="width:100%">
      <el-option label="通过" value="通过"/><el-option label="未通过" value="未通过"/><el-option label="待复测" value="待复测"/>
    </el-select>
  </el-form-item>
  <el-form-item label="功率输出"><el-input v-model="form.powerOutput"/></el-form-item>
  <el-form-item label="效率"><el-input v-model="form.efficiency"/></el-form-item>
  <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" :rows="2"/></el-form-item>
</el-form><template #footer><el-button @click="visible=false">取消</el-button><el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button></template></el-dialog>
</div>
</template>
<script setup>
const apiList=(p)=>request({url:'/biz/grid-test/list',method:'get',params:p})
const apiSave=(d)=>request({url:'/biz/grid-test',method:'post',data:d})
const apiUpdate=(d)=>request({url:'/biz/grid-test',method:'put',data:d})
const apiDelete=(id)=>request({url:'/biz/grid-test/'+id,method:'delete'})
import {ref,reactive,onMounted} from 'vue';import {ElMessage,ElMessageBox} from 'element-plus';import Pagination from '@/components/Pagination.vue';import request from '@/utils/request'
const loading=ref(false),submitting=ref(false),visible=ref(false),title=ref('新增'),fRef=ref(null),tableData=ref([]),total=ref(0),projectList=ref([])
const qp=reactive({page:1,size:10,projectId:null,testNo:''})
const form=reactive({id:null,projectId:null,testNo:'',testType:'',testDate:'',tester:'',testResult:'通过',powerOutput:'',efficiency:'',remark:''})
const rules={projectId:[{required:true,message:'请选择项目'}],testNo:[{required:true,message:'请输入测试编号'}],testType:[{required:true,message:'请选择测试类型'}],testResult:[{required:true,message:'请选择测试结果'}]}
function resultType(r){const m={'通过':'success','未通过':'danger','待复测':'warning'};return m[r]||'info'}
function getProjectName(id){const p=projectList.value.find(v=>v.id===id);return p?p.name:'-'}
async function loadProjectList(){try{const r=await request({url:'/biz/project/list',method:'get',params:{page:1,size:999}});if(r.code===200){projectList.value=r.data.records||r.data||[]}}catch(e){}}
async function load(){loading.value=true;try{const params={page:qp.page,size:qp.size};if(qp.projectId)params.projectId=qp.projectId;if(qp.testNo)params.testNo=qp.testNo;const r=await apiList(params);if(r.code===200){tableData.value=r.data.records||[];total.value=r.data.total||0}}finally{loading.value=false}}
function handleQuery(){qp.page=1;load()}
function resetQuery(){qp.projectId=null;qp.testNo='';handleQuery()}
function handlePagination({page,limit}){qp.page=page;qp.size=limit;load()}
function handleAdd(){title.value='新增';Object.assign(form,{id:null,projectId:null,testNo:'',testType:'',testDate:'',tester:'',testResult:'通过',powerOutput:'',efficiency:'',remark:''});visible.value=true}
function handleEdit(row){title.value='编辑';Object.assign(form,{...row});visible.value=true}
async function handleSubmit(){if(!fRef.value)return;try{await fRef.value.validate()}catch{return};submitting.value=true;try{const r=form.id?await apiUpdate({...form}):await apiSave({...form});if(r.code===200){ElMessage.success('保存成功');visible.value=false;load()}}finally{submitting.value=false}}
function handleDelete(row){ElMessageBox.confirm('确认删除?','提示',{type:'warning'}).then(async()=>{await apiDelete(row.id);load()}).catch(()=>{})}
onMounted(()=>{loadProjectList();load()})
</script>
<style scoped>.container{padding:0}.tb-ops{margin-bottom:12px}</style>
