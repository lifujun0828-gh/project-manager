<template>
<div class="container">
<el-card shadow="never">
  <el-form :inline="true" :model="qp" size="small">
    <el-form-item label="设备名称"><el-input v-model="qp.deviceName" placeholder="设备名称" clearable style="width:160px"/></el-form-item>
    <el-form-item label="设备类型">
      <el-select v-model="qp.deviceType" placeholder="请选择" clearable style="width:140px">
        <el-option label="逆变器" value="逆变器"/><el-option label="箱变" value="箱变"/><el-option label="汇流箱" value="汇流箱"/><el-option label="气象站" value="气象站"/><el-option label="电表" value="电表"/>
      </el-select>
    </el-form-item>
    <el-form-item><el-button type="primary" @click="handleQuery">搜索</el-button><el-button @click="resetQuery">重置</el-button></el-form-item>
  </el-form>
</el-card>
<el-card shadow="never" style="margin-top:12px">
  <div class="tb-ops"><el-button type="primary" size="small" @click="handleAdd">新增</el-button></div>
  <el-table v-loading="loading" :data="tableData" border>
    <el-table-column prop="deviceName" label="设备名称" width="130"/>
    <el-table-column prop="deviceType" label="设备类型" width="100"><template #default="{row}"><el-tag size="small">{{row.deviceType||'-'}}</el-tag></template></el-table-column>
    <el-table-column prop="stationArea" label="站区" width="110"/>
    <el-table-column prop="monitorDate" label="监测日期" width="110"/>
    <el-table-column prop="powerOutput" label="功率输出" width="90"/>
    <el-table-column prop="efficiency" label="效率" width="80"/>
    <el-table-column prop="temperature" label="温度" width="80"/>
    <el-table-column prop="status" label="状态" width="80" align="center">
      <template #default="{row}"><el-tag :type="statusType(row.status)" size="small">{{row.status||'-'}}</el-tag></template>
    </el-table-column>
    <el-table-column label="操作" width="140" fixed="right" align="center">
      <template #default="{row}"><el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button><el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button></template>
    </el-table-column>
  </el-table>
  <Pagination :total="total" :page="qp.page" :limit="qp.size" @pagination="handlePagination"/>
</el-card>
<el-dialog v-model="visible" :title="title" width="550px"><el-form ref="fRef" :model="form" :rules="rules" label-width="100px" size="small">
  <el-form-item label="设备名称" prop="deviceName"><el-input v-model="form.deviceName"/></el-form-item>
  <el-form-item label="设备类型" prop="deviceType">
    <el-select v-model="form.deviceType" style="width:100%">
      <el-option label="逆变器" value="逆变器"/><el-option label="箱变" value="箱变"/><el-option label="汇流箱" value="汇流箱"/><el-option label="气象站" value="气象站"/><el-option label="电表" value="电表"/>
    </el-select>
  </el-form-item>
  <el-form-item label="站区"><el-input v-model="form.stationArea"/></el-form-item>
  <el-form-item label="监测日期"><el-date-picker v-model="form.monitorDate" type="date" value-format="YYYY-MM-DD" style="width:100%"/></el-form-item>
  <el-form-item label="功率输出"><el-input v-model="form.powerOutput"/></el-form-item>
  <el-form-item label="效率"><el-input v-model="form.efficiency"/></el-form-item>
  <el-form-item label="温度"><el-input v-model="form.temperature"/></el-form-item>
  <el-form-item label="状态" prop="status">
    <el-select v-model="form.status" style="width:100%">
      <el-option label="正常" value="正常"/><el-option label="告警" value="告警"/><el-option label="故障" value="故障"/><el-option label="离线" value="离线"/>
    </el-select>
  </el-form-item>
  <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" :rows="2"/></el-form-item>
</el-form><template #footer><el-button @click="visible=false">取消</el-button><el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button></template></el-dialog>
</div>
</template>
<script setup>
const apiList=(p)=>request({url:'/biz/device-monitor/list',method:'get',params:p})
const apiSave=(d)=>request({url:'/biz/device-monitor',method:'post',data:d})
const apiUpdate=(d)=>request({url:'/biz/device-monitor',method:'put',data:d})
const apiDelete=(id)=>request({url:'/biz/device-monitor/'+id,method:'delete'})
import {ref,reactive,onMounted} from 'vue';import {ElMessage,ElMessageBox} from 'element-plus';import Pagination from '@/components/Pagination.vue';import request from '@/utils/request'
const loading=ref(false),submitting=ref(false),visible=ref(false),title=ref('新增'),fRef=ref(null),tableData=ref([]),total=ref(0)
const qp=reactive({page:1,size:10,deviceName:'',deviceType:''})
const form=reactive({id:null,deviceName:'',deviceType:'',stationArea:'',monitorDate:'',powerOutput:'',efficiency:'',temperature:'',status:'正常',remark:''})
const rules={deviceName:[{required:true,message:'请输入设备名称'}],deviceType:[{required:true,message:'请选择设备类型'}],status:[{required:true,message:'请选择状态'}]}
function statusType(s){const m={'正常':'success','告警':'warning','故障':'danger','离线':'info'};return m[s]||'info'}
async function load(){loading.value=true;try{const params={page:qp.page,size:qp.size};if(qp.deviceName)params.deviceName=qp.deviceName;if(qp.deviceType)params.deviceType=qp.deviceType;const r=await apiList(params);if(r.code===200){tableData.value=r.data.records||[];total.value=r.data.total||0}}finally{loading.value=false}}
function handleQuery(){qp.page=1;load()}
function resetQuery(){qp.deviceName='';qp.deviceType='';handleQuery()}
function handlePagination({page,limit}){qp.page=page;qp.size=limit;load()}
function handleAdd(){title.value='新增';Object.assign(form,{id:null,deviceName:'',deviceType:'',stationArea:'',monitorDate:'',powerOutput:'',efficiency:'',temperature:'',status:'正常',remark:''});visible.value=true}
function handleEdit(row){title.value='编辑';Object.assign(form,{...row});visible.value=true}
async function handleSubmit(){if(!fRef.value)return;try{await fRef.value.validate()}catch{return};submitting.value=true;try{const r=form.id?await apiUpdate({...form}):await apiSave({...form});if(r.code===200){ElMessage.success('保存成功');visible.value=false;load()}}finally{submitting.value=false}}
function handleDelete(row){ElMessageBox.confirm('确认删除?','提示',{type:'warning'}).then(async()=>{await apiDelete(row.id);load()}).catch(()=>{})}
onMounted(()=>{load()})
</script>
<style scoped>.container{padding:0}.tb-ops{margin-bottom:12px}</style>
