<template>
<div class="container">
<el-card shadow="never">
  <el-form :inline="true" :model="qp" size="small">
    <el-form-item label="合同"><el-select v-model="qp.contractId" placeholder="请选择" clearable filterable style="width:200px"><el-option v-for="c in contractList" :key="c.id" :label="c.contractNo+' - '+c.contractName" :value="c.id"/></el-select></el-form-item>
    <el-form-item label="类型"><el-select v-model="qp.paymentType" placeholder="请选择" clearable style="width:120px"><el-option label="收入" :value="1"/><el-option label="支出" :value="2"/></el-select></el-form-item>
    <el-form-item label="日期"><el-date-picker v-model="qp.dateRange" type="daterange" range-separator="-" start-placeholder="开始" end-placeholder="结束" value-format="YYYY-MM-DD" style="width:230px"/></el-form-item>
    <el-form-item><el-button type="primary" @click="handleQuery">搜索</el-button><el-button @click="resetQuery">重置</el-button></el-form-item>
  </el-form>
</el-card>
<el-card shadow="never" style="margin-top:12px">
  <div class="tb-ops"><el-button type="primary" size="small" @click="handleAdd">新增收付款</el-button></div>
  <el-table v-loading="loading" :data="tableData" border>
    <el-table-column label="合同编号" width="130"><template #default="{row}">{{getContractNo(row.contractId)}}</template></el-table-column>
    <el-table-column label="合同名称" min-width="160" show-overflow-tooltip><template #default="{row}">{{getContractName(row.contractId)}}</template></el-table-column>
    <el-table-column prop="paymentNo" label="流水号" min-width="150"/>
    <el-table-column label="类型" width="80" align="center"><template #default="{row}"><el-tag :type="row.paymentType===1?'success':'danger'" size="small">{{row.paymentType===1?'收入':'支出'}}</el-tag></template></el-table-column>
    <el-table-column label="金额" width="140" align="right"><template #default="{row}">¥{{(row.amount||0).toLocaleString()}}</template></el-table-column>
    <el-table-column prop="paymentDate" label="日期" width="110" align="center"/>
    <el-table-column prop="paymentMethod" label="方式" width="90"><template #default="{row}"><el-tag size="small" type="info">{{row.paymentMethod}}</el-tag></template></el-table-column>
    <el-table-column prop="payeeName" label="收支方" min-width="120"/>
            <el-table-column label="单据状态" width="90" align="center">
          <template #default="{ row }"><el-tag :type="row.approvalStatus===2?'success':row.approvalStatus===3?'danger':'info'" size="small">{{ row.approvalStatus===2?'已审批':row.approvalStatus===3?'已驳回':row.approvalStatus===1?'已提交':'草稿' }}</el-tag></template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right" align="center">
      <template #default="{row}"><el-button link type="primary" size="small" :disabled="row.approvalStatus !== 0 && row.approvalStatus !== null && row.approvalStatus !== undefined" @click="handleEdit(row)">编辑</el-button><el-button link type="danger" size="small" :disabled="row.approvalStatus !== 0 && row.approvalStatus !== null && row.approvalStatus !== undefined" @click="handleDelete(row)">删除</el-button></template>
    </el-table-column>
  </el-table>
  <Pagination :total="total" :page="qp.page" :limit="qp.size" @pagination="handlePagination"/>
</el-card>
<el-dialog v-model="visible" :title="title" width="500px" :close-on-click-modal="false">
  <el-form ref="fRef" :model="form" :rules="rules" label-width="80px" size="small">
    <el-form-item label="合同" prop="contractId"><el-select v-model="form.contractId" filterable style="width:100%"><el-option v-for="c in contractList" :key="c.id" :label="c.contractNo+' - '+c.contractName" :value="c.id"/></el-select></el-form-item>
    <el-form-item label="类型" prop="paymentType"><el-radio-group v-model="form.paymentType"><el-radio :value="1">收入</el-radio><el-radio :value="2">支出</el-radio></el-radio-group></el-form-item>
    <el-form-item label="金额" prop="amount"><el-input-number v-model="form.amount" :min="0" :precision="2" style="width:100%"/></el-form-item>
    <el-form-item label="日期" prop="paymentDate"><el-date-picker v-model="form.paymentDate" type="date" value-format="YYYY-MM-DD" style="width:100%"/></el-form-item>
    <el-form-item label="方式"><el-select v-model="form.paymentMethod"><el-option label="银行转账" value="银行转账"/><el-option label="现金" value="现金"/><el-option label="支票" value="支票"/><el-option label="支付宝" value="支付宝"/><el-option label="微信" value="微信"/></el-select></el-form-item>
    <el-form-item label="收支方"><el-input v-model="form.payeeName" maxlength="100"/></el-form-item>
    <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" :rows="2" maxlength="200"/></el-form-item>
  </el-form>
  <template #footer><el-button size="small" @click="visible=false">取消</el-button><el-button type="primary" size="small" :loading="submitting" @click="handleSubmit">确定</el-button></template>
</el-dialog>
</div>
</template>
<script setup>
import {ref,reactive,onMounted} from 'vue';import {ElMessage,ElMessageBox} from 'element-plus';import Pagination from '@/components/Pagination.vue';import request from '@/utils/request'
import {getPaymentList,addPayment,updatePayment,deletePayment,getContractList} from '@/api/contract'
const loading=ref(false),submitting=ref(false),visible=ref(false),title=ref('新增'),fRef=ref(null),tableData=ref([]),total=ref(0),contractList=ref([])
const qp=reactive({page:1,size:10,contractId:null,paymentType:null,dateRange:null})
const form=reactive({id:null,contractId:null,paymentType:1,amount:null,paymentDate:'',paymentMethod:'银行转账',payeeName:'',remark:''})
const rules={contractId:[{required:true,message:'请选择合同'}],amount:[{required:true,message:'请输入金额'}],paymentDate:[{required:true,message:'请选择日期'}]}
function getContractNo(id){const c=contractList.value.find(i=>i.id===id);return c?c.contractNo:''}
function getContractName(id){const c=contractList.value.find(i=>i.id===id);return c?c.contractName:''}
async function loadContracts(){const r=await getContractList({page:1,size:999});if(r.code===200)contractList.value=r.data.records||[]}
async function load(){loading.value=true;try{const p={page:qp.page,size:qp.size};if(qp.contractId)p.contractId=qp.contractId;if(qp.paymentType!==null)p.paymentType=qp.paymentType;if(qp.dateRange?.length===2){p.startDate=qp.dateRange[0];p.endDate=qp.dateRange[1]}const r=await getPaymentList(p);if(r.code===200){tableData.value=r.data.records||[];total.value=r.data.total||0}}finally{loading.value=false}}
function handleQuery(){qp.page=1;load()}
function resetQuery(){qp.contractId=null;qp.paymentType=null;qp.dateRange=null;handleQuery()}
function handlePagination({page,limit}){qp.page=page;qp.size=limit;load()}
function handleAdd(){title.value='新增收付款';Object.assign(form,{id:null,contractId:null,paymentType:1,amount:null,paymentDate:'',paymentMethod:'银行转账',payeeName:'',remark:''});visible.value=true}
function handleEdit(row){title.value='编辑收付款';Object.assign(form,{...row});visible.value=true}
async function handleSubmit(){if(!fRef.value)return;try{await fRef.value.validate()}catch{return};submitting.value=true;try{const r=form.id?await updatePayment({...form}):await addPayment({...form});if(r.code===200){ElMessage.success(form.id?'更新成功':'新增成功');visible.value=false;load()}}finally{submitting.value=false}}
function handleDelete(row){ElMessageBox.confirm('确认删除?','提示',{type:'warning'}).then(async()=>{await deletePayment(row.id);load()}).catch(()=>{})}
onMounted(()=>{loadContracts();load()})
</script>
<style scoped>.container{padding:0}.tb-ops{margin-bottom:12px}</style>
