<template>
<div class="container">
<el-card shadow="never">
  <el-form :inline="true" :model="qp" size="small">
    <el-form-item label="入库单号"><el-input v-model="qp.inboundNo" clearable style="width:160px"/></el-form-item>
    <el-form-item label="材料"><el-select v-model="qp.materialId" clearable filterable style="width:180px"><el-option v-for="m in materialList" :key="m.id" :label="m.materialName" :value="m.id"/></el-select></el-form-item>
    <el-form-item label="日期"><el-date-picker v-model="qp.dateRange" type="daterange" range-separator="-" value-format="YYYY-MM-DD" style="width:230px"/></el-form-item>
    <el-form-item><el-button type="primary" @click="handleQuery">搜索</el-button><el-button @click="resetQuery">重置</el-button></el-form-item>
  </el-form>
</el-card>
<el-card shadow="never" style="margin-top:12px">
  <div class="tb-ops"><el-button type="primary" size="small" @click="handleAdd">新增入库</el-button></div>
  <el-table v-loading="loading" :data="tableData" border>
    <el-table-column prop="inboundNo" label="入库单号" min-width="150"/>
    <el-table-column label="材料名称" min-width="140"><template #default="{row}">{{getMatName(row.materialId)}}</template></el-table-column>
    <el-table-column label="项目名称" min-width="140"><template #default="{row}">{{getProjName(row.projectId)}}</template></el-table-column>
    <el-table-column prop="quantity" label="数量" width="100" align="center"/>
    <el-table-column prop="supplier" label="供应商" min-width="120"/>
    <el-table-column label="单据状态" width="90" align="center">
      <template #default="{row}"><el-tag :type="statusTag(row.approvalStatus)" size="small">{{statusLabel(row.approvalStatus)}}</el-tag></template>
    </el-table-column>
    <el-table-column label="操作" width="340" fixed="right" align="center">
      <template #default="{row}">
        <el-button v-if="!row.approvalStatus || row.approvalStatus===0" link type="primary" size="small" @click="handleSubmitWF(row)">提交</el-button>
        <el-button v-if="row.approvalStatus===1" link type="warning" size="small" @click="handleRecall(row)">撤回</el-button>
        <el-button link type="info" size="small" @click="handleViewFlow(row)">流程</el-button>
        <el-button link type="primary" size="small" :disabled="row.approvalStatus===1||row.approvalStatus===2" @click="handleEdit(row)">编辑</el-button>
        <el-button link type="danger" size="small" :disabled="row.approvalStatus===1||row.approvalStatus===2" @click="handleDelete(row)">删除</el-button>
      </template>
    </el-table-column>
  </el-table>
  <Pagination :total="total" :page="qp.page" :limit="qp.size" @pagination="handlePagination"/>
</el-card>
<el-dialog v-model="visible" :title="title" width="550px"><el-form ref="fRef" :model="form" :rules="rules" label-width="80px" size="small">
  <div style="margin-bottom:12px"><el-button type="success" size="small" @click="openPullDialog">从采购单拉单</el-button></div>
  <el-form-item label="材料" prop="materialId"><el-select v-model="form.materialId" filterable style="width:100%"><el-option v-for="m in materialList" :key="m.id" :label="m.materialName" :value="m.id"/></el-select></el-form-item>
  <el-form-item label="项目"><el-select v-model="form.projectId" filterable style="width:100%"><el-option v-for="p in projectList" :key="p.id" :label="p.name" :value="p.id"/></el-select></el-form-item>
  <el-form-item label="数量" prop="quantity"><el-input-number v-model="form.quantity" :min="0.01" :precision="2" style="width:100%"/></el-form-item>
  <el-form-item label="单价"><el-input-number v-model="form.unitPrice" :min="0" :precision="2" style="width:100%"/></el-form-item>
  <el-form-item label="供应商"><el-select v-model="form.supplier" clearable filterable style="width:100%"><el-option v-for="s in supplierList" :key="s.id" :label="s.supplierName" :value="s.supplierName"/></el-select></el-form-item>
  <el-form-item label="仓库"><el-select v-model="form.warehouse" clearable filterable style="width:100%"><el-option v-for="w in warehouseList" :key="w.id" :label="w.warehouseName" :value="w.warehouseName"/></el-select></el-form-item>
  <el-form-item label="日期" prop="inboundDate"><el-date-picker v-model="form.inboundDate" type="date" value-format="YYYY-MM-DD" style="width:100%"/></el-form-item>
  <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" :rows="2"/></el-form-item>
</el-form><template #footer><el-button @click="visible=false">取消</el-button><el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button></template></el-dialog>

<el-dialog v-model="flowVisible" title="审批流程" width="700px">
  <template v-if="flowData">
    <el-steps :active="flowData.currentNode||0" align-center finish-status="success" process-status="process">
      <el-step v-for="(n,i) in (flowData.nodes||[])" :key="i" :title="n.nodeName" :description="i<(flowData.currentNode||0)?'已完成':i===(flowData.currentNode||0)?'审批中':'待审批'"/>
    </el-steps>
    <el-descriptions :column="2" border size="small" style="margin-top:16px">
      <el-descriptions-item label="申请人">{{flowData.applicantName||'-'}}</el-descriptions-item>
      <el-descriptions-item label="当前审批人">{{flowData.approverName||'-'}}</el-descriptions-item>
      <el-descriptions-item label="申请时间">{{flowData.applyDate||'-'}}</el-descriptions-item>
      <el-descriptions-item label="审批意见">{{flowData.approveComment||'-'}}</el-descriptions-item>
      <el-descriptions-item label="在手时长">{{flowData.durationHours!=null?flowData.durationHours+'小时':'-'}}</el-descriptions-item>
      <el-descriptions-item label="审批状态">{{flowData.status===1?'已通过':flowData.status===2?'已驳回':flowData.status===3?'已撤销':'审批中'}}</el-descriptions-item>
    </el-descriptions>
    <el-divider>审批历史</el-divider>
    <el-timeline v-if="flowData.history&&flowData.history.length">
      <el-timeline-item v-for="h in flowData.history" :key="h.id" :timestamp="h.approveTime||h.applyDate" placement="top" :type="h.approveResult===1?'success':h.approveResult===2?'danger':'primary'">
        <p>{{h.applicantName}} 提交审批</p>
        <p v-if="h.approveComment">审批意见: {{h.approveComment}}</p>
        <p v-if="h.approverName">审批人: {{h.approverName}}</p>
      </el-timeline-item>
    </el-timeline>
  </template>
  <template #footer><el-button @click="flowVisible=false">关闭</el-button></template>
</el-dialog>

<el-dialog v-model="pullVisible" title="选择采购单" width="700px">
  <el-table :data="pullList" border size="small" @row-click="handlePullSelect" highlight-current-row>
    <el-table-column prop="orderNo" label="采购单号" width="150"/>
    <el-table-column label="材料" min-width="140"><template #default="{row}">{{getMatName(row.materialId)}}</template></el-table-column>
    <el-table-column prop="quantity" label="数量" width="100"/>
    <el-table-column prop="unitPrice" label="单价" width="100"/>
    <el-table-column prop="supplier" label="供应商" min-width="120"/>
    <el-table-column label="状态" width="80"><template #default="{row}"><el-tag :type="row.status===1?'success':'info'" size="small">{{row.status===1?'已审批':'待审批'}}</el-tag></template></el-table-column>
    <el-table-column label="操作" width="100"><template #default="{row}"><el-button link type="primary" size="small" @click="handlePullSelect(row)">选择</el-button></template></el-table-column>
  </el-table>
  <template #footer><el-button @click="pullVisible=false">取消</el-button></template>
</el-dialog>
</div>
</template>
<script setup>
import {ref,reactive,onMounted} from 'vue';import {ElMessage,ElMessageBox} from 'element-plus';import Pagination from '@/components/Pagination.vue';import request from '@/utils/request'
import {getInboundList,addInbound,updateInbound,deleteInbound,getMaterialList} from '@/api/material';import {getProjectList} from '@/api/project'
const loading=ref(false),submitting=ref(false),visible=ref(false),title=ref('新增'),fRef=ref(null),tableData=ref([]),total=ref(0),materialList=ref([]),projectList=ref([]),flowVisible=ref(false),flowData=ref(null),pullVisible=ref(false),pullList=ref([]),supplierList=ref([]),warehouseList=ref([])
const qp=reactive({page:1,size:10,inboundNo:'',materialId:null,dateRange:null})
const form=reactive({id:null,materialId:null,projectId:null,quantity:null,unitPrice:null,supplier:'',warehouse:'',inboundDate:'',remark:''})
const rules={materialId:[{required:true}],quantity:[{required:true}],inboundDate:[{required:true}]}
function statusTag(s){return s===2?'success':s===3?'danger':s===1?'warning':'info'}
function statusLabel(s){return s===2?'已审批':s===3?'已驳回':s===1?'审批中':'草稿'}
function getMatName(id){const m=materialList.value.find(i=>i.id===id);return m?m.materialName:''}
function getProjName(id){const p=projectList.value.find(i=>i.id===id);return p?p.name:''}
async function loadMats(){const r=await getMaterialList({page:1,size:999});if(r.code===200)materialList.value=r.data.records||[]}
async function loadProjs(){const r=await getProjectList({page:1,size:999});if(r.code===200)projectList.value=r.data.records||[]}
async function load(){loading.value=true;try{const p={page:qp.page,size:qp.size};if(qp.inboundNo)p.inboundNo=qp.inboundNo;if(qp.materialId)p.materialId=qp.materialId;if(qp.dateRange?.length===2){p.startDate=qp.dateRange[0];p.endDate=qp.dateRange[1]}const r=await getInboundList(p);if(r.code===200){tableData.value=r.data.records||[];total.value=r.data.total||0}}finally{loading.value=false}}
function handleQuery(){qp.page=1;load()}
function resetQuery(){qp.inboundNo='';qp.materialId=null;qp.dateRange=null;handleQuery()}
function handlePagination({page,limit}){qp.page=page;qp.size=limit;load()}
function handleAdd(){title.value='新增入库';Object.assign(form,{id:null,materialId:null,projectId:null,quantity:null,unitPrice:null,supplier:'',warehouse:'',inboundDate:'',remark:''});visible.value=true}
function handleEdit(row){title.value='编辑入库';Object.assign(form,{...row});visible.value=true}
async function handleSubmit(){if(!fRef.value)return;try{await fRef.value.validate()}catch{return};submitting.value=true;try{const r=form.id?await updateInbound({...form}):await addInbound({...form});if(r.code===200){ElMessage.success('保存成功');visible.value=false;load()}}finally{submitting.value=false}}
function handleDelete(row){ElMessageBox.confirm('确认删除?','提示',{type:'warning'}).then(async()=>{await deleteInbound(row.id);load()}).catch(()=>{})}
async function handleSubmitWF(row){try{const r=await request({url:'/workflow/submit',method:'post',data:{docType:'inbound',docId:row.id}});if(r.code===200){ElMessage.success('已提交');load()}else{ElMessage.warning(r.message||'提交失败')}}catch(e){ElMessage.error('提交失败')}}
async function handleRecall(row){try{const r=await request({url:'/workflow/recall',method:'post',data:{docType:'inbound',docId:row.id}});if(r.code===200){ElMessage.success('已撤回');load()}else{ElMessage.warning(r.message||'撤回失败')}}catch(e){ElMessage.error('撤回失败')}}
async function handleViewFlow(row){try{const r=await request({url:'/workflow/progress/inbound/'+row.id});if(r.code===200){flowData.value=r.data;flowVisible.value=true}}catch(e){ElMessage.error('查询失败')}}
async function openPullDialog(){try{const r=await request({url:'/biz/purchaseOrder/list',params:{page:1,size:999,status:1}});if(r.code===200){pullList.value=(r.data.records||[]).filter(p=>p.status===1);pullVisible.value=true}}catch(e){ElMessage.error('加载采购单失败')}}
function handlePullSelect(row){form.materialId=row.materialId;form.projectId=row.projectId;form.quantity=row.quantity;form.unitPrice=row.unitPrice;form.supplier=row.supplier||'';pullVisible.value=false}
onMounted(()=>{loadMats();loadProjs();load();request({url:'/biz/supplier/list'}).then(r=>{if(r.code===200)supplierList.value=r.data||[]});request({url:'/biz/warehouse/list'}).then(r=>{if(r.code===200)warehouseList.value=r.data||[]})})
</script>
<style scoped>.container{padding:0}.tb-ops{margin-bottom:12px}</style>
