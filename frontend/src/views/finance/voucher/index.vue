<template>
<div class="container">
<el-card shadow="never">
  <el-form :inline="true" size="small">
    <el-form-item label="业务类型"><el-select v-model="queryParams.businessType" placeholder="全部" clearable style="width:140px"><el-option label="材料入库" value="inbound"/><el-option label="材料出库" value="outbound"/><el-option label="费用支出" value="expense"/><el-option label="项目收入" value="income"/><el-option label="合同付款" value="contract_payment"/></el-select></el-form-item>
    <el-form-item label="日期"><el-date-picker v-model="dateRange" type="daterange" range-separator="-" start-placeholder="开始" end-placeholder="结束" value-format="YYYY-MM-DD" style="width:230px"/></el-form-item>
    <el-form-item><el-button type="primary" @click="handleQuery">搜索</el-button></el-form-item>
  </el-form>
</el-card>
<el-card shadow="never" style="margin-top:12px">
  <div class="tb-ops"><el-button type="primary" size="small" @click="openGenDialog">生成凭证</el-button></div>
  <el-table v-loading="loading" :data="tableData" border size="small">
    <el-table-column prop="voucherNo" label="凭证号" width="150"/><el-table-column prop="voucherDate" label="日期" width="110"/><el-table-column label="业务类型" width="100"><template #default="{row}"><el-tag size="small">{{bizLabel(row.businessType)}}</el-tag></template></el-table-column><el-table-column prop="summary" label="摘要" min-width="180" show-overflow-tooltip/><el-table-column label="金额" width="140" align="right"><template #default="{row}">¥{{(row.totalAmount||0).toLocaleString()}}</template></el-table-column><el-table-column label="状态" width="90" align="center"><template #default="{row}"><el-tag :type="row.status===1?'success':'info'" size="small">{{row.status===1?'已审核':'草稿'}}</el-tag></template></el-table-column>
    <el-table-column label="操作" width="200" align="center">
      <template #default="{row}"><el-button link type="primary" size="small" @click="handleDetail(row)">详情</el-button><el-button v-if="row.status===0" link type="success" size="small" @click="handleAudit(row)">审核</el-button><el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button></template>
    </el-table-column>
  </el-table>
  <Pagination :total="total" :page="queryParams.page" :limit="queryParams.size" @pagination="handlePagination"/>
</el-card>

<el-dialog v-model="genVisible" title="生成凭证" width="550px">
  <el-form ref="genRef" :model="genForm" label-width="90px" size="small">
    <el-form-item label="业务类型" prop="businessType"><el-select v-model="genForm.businessType" style="width:100%" @change="loadBizDocs"><el-option v-for="t in bizTypes" :key="t.value" :label="t.label" :value="t.value"/></el-select></el-form-item>
    <el-form-item label="业务单据" prop="businessId"><el-select v-model="genForm.businessId" filterable style="width:100%" placeholder="请选择单据"><el-option v-for="d in bizDocs" :key="d.id" :label="d.label" :value="d.id"/></el-select></el-form-item>
  </el-form>
  <template #footer><el-button size="small" @click="genVisible=false">取消</el-button><el-button type="primary" size="small" :loading="submitting" @click="handleGenerate">生成</el-button></template>
</el-dialog>

<el-dialog v-model="detailVisible" title="凭证详情" width="700px">
  <template v-if="detail">
    <el-descriptions :column="2" border size="small">
      <el-descriptions-item label="凭证号">{{detail.voucherNo}}</el-descriptions-item><el-descriptions-item label="日期">{{detail.voucherDate}}</el-descriptions-item>
      <el-descriptions-item label="摘要" :span="2">{{detail.summary}}</el-descriptions-item>
      <el-descriptions-item label="金额">¥{{(detail.totalAmount||0).toLocaleString()}}</el-descriptions-item><el-descriptions-item label="状态">{{detail.status===1?'已审核':'草稿'}}</el-descriptions-item>
    </el-descriptions>
    <el-table :data="detail.entries||[]" border size="small" style="margin-top:12px">
      <el-table-column prop="entryOrder" label="序号" width="60"/><el-table-column label="方向" width="60"><template #default="{row}"><el-tag :type="row.direction==='借'?'':'success'" size="small">{{row.direction}}</el-tag></template></el-table-column>
      <el-table-column prop="subject" label="科目" width="130"/><el-table-column label="金额" align="right"><template #default="{row}">¥{{(row.amount||0).toLocaleString()}}</template></el-table-column>
      <el-table-column prop="summary" label="摘要" show-overflow-tooltip/>
    </el-table>
  </template>
  <template #footer><el-button @click="detailVisible=false">关闭</el-button></template>
</el-dialog>
</div>
</template>
<script setup>
import {ref,reactive,onMounted} from 'vue';import {ElMessage,ElMessageBox} from 'element-plus';import Pagination from '@/components/Pagination.vue';import request from '@/utils/request'
const loading=ref(false),submitting=ref(false),total=ref(0),tableData=ref([]),dateRange=ref([]),detailVisible=ref(false),genVisible=ref(false),detail=ref(null),genRef=ref(null),bizDocs=ref([])
const queryParams=reactive({page:1,size:10,businessType:''})
const genForm=reactive({businessType:'expense',businessId:null})
const bizTypes=[{label:'材料入库',value:'inbound'},{label:'材料出库',value:'outbound'},{label:'费用支出',value:'expense'},{label:'项目收入',value:'income'},{label:'合同付款',value:'contract_payment'}]
function bizLabel(t){return {inbound:'材料入库',outbound:'材料出库',expense:'费用支出',income:'项目收入',contract_payment:'合同付款'}[t]||t}

async function load(){loading.value=true;try{const p={page:queryParams.page,size:queryParams.size};if(queryParams.businessType)p.businessType=queryParams.businessType;if(dateRange.value?.length===2){p.startDate=dateRange.value[0];p.endDate=dateRange.value[1]}const r=await request({url:'/finance/voucher/list',params:p});if(r.code===200){tableData.value=r.data.records||[];total.value=r.data.total||0}}finally{loading.value=false}}
function handleQuery(){queryParams.page=1;load()}
function handlePagination({page,limit}){queryParams.page=page;queryParams.size=limit;load()}
async function handleDetail(row){const r=await request({url:'/finance/voucher/'+row.id});if(r.code===200){detail.value=r.data;detailVisible.value=true}}
async function handleAudit(row){await request({url:'/finance/voucher/audit/'+row.id,method:'put'});ElMessage.success('审核成功');load()}
function handleDelete(row){ElMessageBox.confirm('确认删除?','提示',{type:'warning'}).then(async()=>{await request({url:'/finance/voucher/'+row.id,method:'delete'});load()}).catch(()=>{})}
function openGenDialog(){genForm.businessType='expense';genForm.businessId=null;bizDocs.value=[];genVisible.value=true}
async function loadBizDocs(){const t=genForm.businessType;genForm.businessId=null;bizDocs.value=[];if(!t)return;const apis={inbound:'/biz/inbound/list',outbound:'/biz/outbound/list',expense:'/biz/expense/list',income:'/biz/income/list',contract_payment:'/biz/contractPayment/list'};const r=await request({url:apis[t],params:{page:1,size:999}});if(r.code===200){const list=r.data.records||r.data||[];bizDocs.value=list.map(d=>({id:d.id,label:(d.inboundNo||d.outboundNo||d.expenseNo||d.incomeNo||d.paymentNo||'')+' - '+(d.supplier||d.recipientName||d.payee||d.payer||d.payeeName||'')}))}}
async function handleGenerate(){if(!genForm.businessId)return;submitting.value=true;try{const r=await request({url:'/finance/voucher/generate',method:'post',data:{businessType:genForm.businessType,businessId:genForm.businessId}});if(r.code===200){ElMessage.success('凭证生成成功');genVisible.value=false;load()}}finally{submitting.value=false}}
onMounted(()=>load())
</script>
<style scoped>.container{padding:0}.tb-ops{margin-bottom:12px}</style>
