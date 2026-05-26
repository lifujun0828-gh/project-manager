<template>
<div class="container">
<el-card shadow="never">
  <el-form :inline="true" :model="qp" size="small">
    <el-form-item label="招标编号"><el-input v-model="qp.bidNo" placeholder="招标编号" clearable style="width:160px"/></el-form-item>
    <el-form-item label="招标名称"><el-input v-model="qp.bidName" placeholder="招标名称" clearable style="width:160px"/></el-form-item>
    <el-form-item><el-button type="primary" @click="handleQuery">搜索</el-button><el-button @click="resetQuery">重置</el-button></el-form-item>
  </el-form>
</el-card>
<el-card shadow="never" style="margin-top:12px">
  <div class="tb-ops"><el-button type="primary" size="small" @click="handleAdd">新增</el-button></div>
  <el-table v-loading="loading" :data="tableData" border>
    <el-table-column prop="bidNo" label="招标编号" width="130"/>
    <el-table-column prop="bidName" label="招标名称" min-width="150"/>
    <el-table-column prop="bidType" label="招标类型" width="100"><template #default="{row}"><el-tag size="small">{{row.bidType||'-'}}</el-tag></template></el-table-column>
    <el-table-column prop="bidAmount" label="标底金额" width="110"/>
    <el-table-column prop="openDate" label="开标日期" width="110"/>
    <el-table-column prop="winnerBidder" label="中标单位" width="140"/>
    <el-table-column prop="contractAmount" label="合同金额" width="110"/>
    <el-table-column prop="bidStatus" label="招标状态" width="100" align="center">
      <template #default="{row}"><el-tag :type="statusType(row.bidStatus)" size="small">{{row.bidStatus||'-'}}</el-tag></template>
    </el-table-column>
    <el-table-column label="操作" width="140" fixed="right" align="center">
      <template #default="{row}"><el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button><el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button></template>
    </el-table-column>
  </el-table>
  <Pagination :total="total" :page="qp.page" :limit="qp.size" @pagination="handlePagination"/>
</el-card>
<el-dialog v-model="visible" :title="title" width="550px"><el-form ref="fRef" :model="form" :rules="rules" label-width="100px" size="small">
  <el-form-item label="招标编号" prop="bidNo"><el-input v-model="form.bidNo"/></el-form-item>
  <el-form-item label="招标名称" prop="bidName"><el-input v-model="form.bidName"/></el-form-item>
  <el-form-item label="招标类型" prop="bidType">
    <el-select v-model="form.bidType" style="width:100%">
      <el-option label="设备采购" value="设备采购"/><el-option label="施工总包" value="施工总包"/><el-option label="勘测设计" value="勘测设计"/><el-option label="监理服务" value="监理服务"/>
    </el-select>
  </el-form-item>
  <el-form-item label="标底金额"><el-input v-model="form.bidAmount"/></el-form-item>
  <el-form-item label="开标日期"><el-date-picker v-model="form.openDate" type="date" value-format="YYYY-MM-DD" style="width:100%"/></el-form-item>
  <el-form-item label="截标日期"><el-date-picker v-model="form.closeDate" type="date" value-format="YYYY-MM-DD" style="width:100%"/></el-form-item>
  <el-form-item label="招标状态" prop="bidStatus">
    <el-select v-model="form.bidStatus" style="width:100%">
      <el-option label="准备中" value="准备中"/><el-option label="公告期" value="公告期"/><el-option label="开标" value="开标"/><el-option label="评标" value="评标"/><el-option label="定标" value="定标"/><el-option label="合同签订" value="合同签订"/>
    </el-select>
  </el-form-item>
  <el-form-item label="中标单位"><el-input v-model="form.winnerBidder"/></el-form-item>
  <el-form-item label="合同金额"><el-input v-model="form.contractAmount"/></el-form-item>
</el-form><template #footer><el-button @click="visible=false">取消</el-button><el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button></template></el-dialog>
</div>
</template>
<script setup>
const apiList=(p)=>request({url:'/biz/bidding/list',method:'get',params:p})
const apiSave=(d)=>request({url:'/biz/bidding',method:'post',data:d})
const apiUpdate=(d)=>request({url:'/biz/bidding',method:'put',data:d})
const apiDelete=(id)=>request({url:'/biz/bidding/'+id,method:'delete'})
import {ref,reactive,onMounted} from 'vue';import {ElMessage,ElMessageBox} from 'element-plus';import Pagination from '@/components/Pagination.vue';import request from '@/utils/request'
const loading=ref(false),submitting=ref(false),visible=ref(false),title=ref('新增'),fRef=ref(null),tableData=ref([]),total=ref(0)
const qp=reactive({page:1,size:10,bidNo:'',bidName:''})
const form=reactive({id:null,bidNo:'',bidName:'',bidType:'',bidAmount:'',openDate:'',closeDate:'',bidStatus:'准备中',winnerBidder:'',contractAmount:''})
const rules={bidNo:[{required:true,message:'请输入招标编号'}],bidName:[{required:true,message:'请输入招标名称'}],bidType:[{required:true,message:'请选择招标类型'}],bidStatus:[{required:true,message:'请选择招标状态'}]}
function statusType(s){const m={'准备中':'info','公告期':'info','开标':'warning','评标':'warning','定标':'success','合同签订':'success'};return m[s]||'info'}
async function load(){loading.value=true;try{const params={page:qp.page,size:qp.size};if(qp.bidNo)params.bidNo=qp.bidNo;if(qp.bidName)params.bidName=qp.bidName;const r=await apiList(params);if(r.code===200){tableData.value=r.data.records||[];total.value=r.data.total||0}}finally{loading.value=false}}
function handleQuery(){qp.page=1;load()}
function resetQuery(){qp.bidNo='';qp.bidName='';handleQuery()}
function handlePagination({page,limit}){qp.page=page;qp.size=limit;load()}
function handleAdd(){title.value='新增';Object.assign(form,{id:null,bidNo:'',bidName:'',bidType:'',bidAmount:'',openDate:'',closeDate:'',bidStatus:'准备中',winnerBidder:'',contractAmount:''});visible.value=true}
function handleEdit(row){title.value='编辑';Object.assign(form,{...row});visible.value=true}
async function handleSubmit(){if(!fRef.value)return;try{await fRef.value.validate()}catch{return};submitting.value=true;try{const r=form.id?await apiUpdate({...form}):await apiSave({...form});if(r.code===200){ElMessage.success('保存成功');visible.value=false;load()}}finally{submitting.value=false}}
function handleDelete(row){ElMessageBox.confirm('确认删除?','提示',{type:'warning'}).then(async()=>{await apiDelete(row.id);load()}).catch(()=>{})}
onMounted(()=>{load()})
</script>
<style scoped>.container{padding:0}.tb-ops{margin-bottom:12px}</style>
