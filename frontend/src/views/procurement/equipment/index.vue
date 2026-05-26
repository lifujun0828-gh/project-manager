<template>
<div class="container">
<el-card shadow="never">
  <el-form :inline="true" :model="qp" size="small">
    <el-form-item label="设备名称"><el-input v-model="qp.equipmentName" placeholder="设备名称" clearable style="width:160px"/></el-form-item>
    <el-form-item label="供应商"><el-input v-model="qp.supplier" placeholder="供应商" clearable style="width:160px"/></el-form-item>
    <el-form-item><el-button type="primary" @click="handleQuery">搜索</el-button><el-button @click="resetQuery">重置</el-button></el-form-item>
  </el-form>
</el-card>
<el-card shadow="never" style="margin-top:12px">
  <div class="tb-ops"><el-button type="primary" size="small" @click="handleAdd">新增</el-button></div>
  <el-table v-loading="loading" :data="tableData" border>
    <el-table-column prop="equipmentName" label="设备名称" width="130"/>
    <el-table-column prop="equipmentType" label="设备类型" width="100"/>
    <el-table-column prop="supplier" label="供应商" width="120"/>
    <el-table-column prop="model" label="型号" width="100"/>
    <el-table-column prop="quantity" label="数量" width="70"/>
    <el-table-column prop="inspectionDate" label="验收日期" width="110"/>
    <el-table-column prop="inspector" label="验收人" width="90"/>
    <el-table-column prop="result" label="验收结果" width="90" align="center">
      <template #default="{row}"><el-tag :type="resultType(row.result)" size="small">{{row.result||'-'}}</el-tag></template>
    </el-table-column>
    <el-table-column prop="reportNo" label="报告编号" width="120"/>
    <el-table-column label="操作" width="140" fixed="right" align="center">
      <template #default="{row}"><el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button><el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button></template>
    </el-table-column>
  </el-table>
  <Pagination :total="total" :page="qp.page" :limit="qp.size" @pagination="handlePagination"/>
</el-card>
<el-dialog v-model="visible" :title="title" width="550px"><el-form ref="fRef" :model="form" :rules="rules" label-width="100px" size="small">
  <el-form-item label="设备名称" prop="equipmentName"><el-input v-model="form.equipmentName"/></el-form-item>
  <el-form-item label="设备类型"><el-input v-model="form.equipmentType"/></el-form-item>
  <el-form-item label="供应商"><el-input v-model="form.supplier"/></el-form-item>
  <el-form-item label="型号"><el-input v-model="form.model"/></el-form-item>
  <el-form-item label="数量"><el-input v-model="form.quantity"/></el-form-item>
  <el-form-item label="验收日期"><el-date-picker v-model="form.inspectionDate" type="date" value-format="YYYY-MM-DD" style="width:100%"/></el-form-item>
  <el-form-item label="验收人"><el-input v-model="form.inspector"/></el-form-item>
  <el-form-item label="验收结果" prop="result">
    <el-select v-model="form.result" style="width:100%">
      <el-option label="合格" value="合格"/><el-option label="不合格" value="不合格"/><el-option label="待复检" value="待复检"/>
    </el-select>
  </el-form-item>
  <el-form-item label="报告编号"><el-input v-model="form.reportNo"/></el-form-item>
  <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" :rows="2"/></el-form-item>
</el-form><template #footer><el-button @click="visible=false">取消</el-button><el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button></template></el-dialog>
</div>
</template>
<script setup>
const apiList=(p)=>request({url:'/biz/equipment-inspection/list',method:'get',params:p})
const apiSave=(d)=>request({url:'/biz/equipment-inspection',method:'post',data:d})
const apiUpdate=(d)=>request({url:'/biz/equipment-inspection',method:'put',data:d})
const apiDelete=(id)=>request({url:'/biz/equipment-inspection/'+id,method:'delete'})
import {ref,reactive,onMounted} from 'vue';import {ElMessage,ElMessageBox} from 'element-plus';import Pagination from '@/components/Pagination.vue';import request from '@/utils/request'
const loading=ref(false),submitting=ref(false),visible=ref(false),title=ref('新增'),fRef=ref(null),tableData=ref([]),total=ref(0)
const qp=reactive({page:1,size:10,equipmentName:'',supplier:''})
const form=reactive({id:null,equipmentName:'',equipmentType:'',supplier:'',model:'',quantity:'',inspectionDate:'',inspector:'',result:'合格',reportNo:'',remark:''})
const rules={equipmentName:[{required:true,message:'请输入设备名称'}],result:[{required:true,message:'请选择验收结果'}]}
function resultType(r){const m={'合格':'success','不合格':'danger','待复检':'warning'};return m[r]||'info'}
async function load(){loading.value=true;try{const params={page:qp.page,size:qp.size};if(qp.equipmentName)params.equipmentName=qp.equipmentName;if(qp.supplier)params.supplier=qp.supplier;const r=await apiList(params);if(r.code===200){tableData.value=r.data.records||[];total.value=r.data.total||0}}finally{loading.value=false}}
function handleQuery(){qp.page=1;load()}
function resetQuery(){qp.equipmentName='';qp.supplier='';handleQuery()}
function handlePagination({page,limit}){qp.page=page;qp.size=limit;load()}
function handleAdd(){title.value='新增';Object.assign(form,{id:null,equipmentName:'',equipmentType:'',supplier:'',model:'',quantity:'',inspectionDate:'',inspector:'',result:'合格',reportNo:'',remark:''});visible.value=true}
function handleEdit(row){title.value='编辑';Object.assign(form,{...row});visible.value=true}
async function handleSubmit(){if(!fRef.value)return;try{await fRef.value.validate()}catch{return};submitting.value=true;try{const r=form.id?await apiUpdate({...form}):await apiSave({...form});if(r.code===200){ElMessage.success('保存成功');visible.value=false;load()}}finally{submitting.value=false}}
function handleDelete(row){ElMessageBox.confirm('确认删除?','提示',{type:'warning'}).then(async()=>{await apiDelete(row.id);load()}).catch(()=>{})}
onMounted(()=>{load()})
</script>
<style scoped>.container{padding:0}.tb-ops{margin-bottom:12px}</style>
