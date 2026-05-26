<template>
<div class="container">
<el-card shadow="never">
  <div class="tb-ops"><el-button type="primary" size="small" @click="handleAdd">新增模板</el-button></div>
  <el-table v-loading="loading" :data="tableData" border size="small">
    <el-table-column prop="templateName" label="模板名称" min-width="130"/>
    <el-table-column prop="templateCode" label="编码" width="120"/>
    <el-table-column prop="businessType" label="业务类型" width="100">
      <template #default="{row}"><el-tag size="small">{{bizLabel(row.businessType)}}</el-tag></template>
    </el-table-column>
    <el-table-column label="借方科目" width="150"><template #default="{row}">{{getSubjName(row.drSubjectId)}}</template></el-table-column>
    <el-table-column label="贷方科目" width="150"><template #default="{row}">{{getSubjName(row.crSubjectId)}}</template></el-table-column>
    <el-table-column prop="summaryTemplate" label="摘要模板" min-width="150" show-overflow-tooltip/>
    <el-table-column label="状态" width="70" align="center">
      <template #default="{row}"><el-tag :type="row.status===1?'success':'danger'" size="small">{{row.status===1?'启用':'停用'}}</el-tag></template>
    </el-table-column>
    <el-table-column label="操作" width="140" align="center">
      <template #default="{row}"><el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button><el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button></template>
    </el-table-column>
  </el-table>
</el-card>
<el-dialog v-model="visible" :title="title" width="520px" :close-on-click-modal="false">
  <el-form ref="fRef" :model="form" :rules="rules" label-width="90px" size="small">
    <el-row :gutter="12"><el-col :span="12"><el-form-item label="名称" prop="templateName"><el-input v-model="form.templateName" maxlength="50"/></el-form-item></el-col><el-col :span="12"><el-form-item label="编码"><el-input v-model="form.templateCode" maxlength="30"/></el-form-item></el-col></el-row>
    <el-form-item label="业务类型" prop="businessType">
      <el-select v-model="form.businessType" style="width:100%"><el-option label="材料入库" value="inbound"/><el-option label="材料出库" value="outbound"/><el-option label="费用支出" value="expense"/><el-option label="项目收入" value="income"/><el-option label="合同付款" value="contract_payment"/></el-select>
    </el-form-item>
    <el-row :gutter="12"><el-col :span="12"><el-form-item label="借方科目" prop="drSubjectId">
      <el-select v-model="form.drSubjectId" filterable style="width:100%" placeholder="选择科目"><el-option v-for="s in leafSubjects" :key="s.id" :label="s.subjectCode+' '+s.subjectName" :value="s.id"/></el-select>
    </el-form-item></el-col><el-col :span="12"><el-form-item label="贷方科目" prop="crSubjectId">
      <el-select v-model="form.crSubjectId" filterable style="width:100%" placeholder="选择科目"><el-option v-for="s in leafSubjects" :key="s.id" :label="s.subjectCode+' '+s.subjectName" :value="s.id"/></el-select>
    </el-form-item></el-col></el-row>
    <el-form-item label="借方公式"><el-input v-model="form.drFormula" placeholder="amount" maxlength="100"/></el-form-item>
    <el-form-item label="贷方公式"><el-input v-model="form.crFormula" placeholder="amount" maxlength="100"/></el-form-item>
    <el-form-item label="摘要模板"><el-input v-model="form.summaryTemplate" placeholder="如: 采购入库: {supplier}" maxlength="200"/></el-form-item>
    <el-form-item label="状态"><el-switch v-model="form.status" :active-value="1" :inactive-value="0"/></el-form-item>
    <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" :rows="2"/></el-form-item>
  </el-form>
  <template #footer><el-button size="small" @click="visible=false">取消</el-button><el-button type="primary" size="small" :loading="submitting" @click="handleSubmit">确定</el-button></template>
</el-dialog>
</div>
</template>
<script setup>
import {ref,reactive,onMounted} from 'vue';import {ElMessage,ElMessageBox} from 'element-plus';import request from '@/utils/request'
const loading=ref(false),submitting=ref(false),visible=ref(false),title=ref('新增'),fRef=ref(null),tableData=ref([]),leafSubjects=ref([])
const form=reactive({id:null,templateName:'',templateCode:'',businessType:'inbound',drSubject:'',crSubject:'',drFormula:'amount',crFormula:'amount',drSubjectId:null,crSubjectId:null,summaryTemplate:'',status:1,remark:''})
const rules={templateName:[{required:true,message:'请输入名称'}],businessType:[{required:true,message:'请选择业务类型'}],drSubjectId:[{required:true,message:'请选择借方科目'}],crSubjectId:[{required:true,message:'请选择贷方科目'}]}
function bizLabel(t){return {inbound:'材料入库',outbound:'材料出库',expense:'费用支出',income:'项目收入',contract_payment:'合同付款'}[t]||t}
function getSubjName(id){const s=leafSubjects.value.find(i=>i.id===id);return s?s.subjectCode+' '+s.subjectName:''}
async function load(){loading.value=true;try{const r=await request({url:'/finance/template/list'});if(r.code===200)tableData.value=r.data||[]}finally{loading.value=false}}
function handleAdd(){title.value='新增';Object.assign(form,{id:null,templateName:'',templateCode:'',businessType:'inbound',drSubject:'',crSubject:'',drFormula:'amount',crFormula:'amount',summaryTemplate:'',status:1,remark:''});visible.value=true}
function handleEdit(row){title.value='编辑';Object.assign(form,{...row});visible.value=true}
async function handleSubmit(){if(!fRef.value)return;try{await fRef.value.validate()}catch{return};submitting.value=true;try{const r=form.id?await request({url:'/finance/template',method:'put',data:{...form}}):await request({url:'/finance/template',method:'post',data:{...form}});if(r.code===200){ElMessage.success(form.id?'更新成功':'新增成功');visible.value=false;load()}}finally{submitting.value=false}}
function handleDelete(row){ElMessageBox.confirm('确认删除?','提示',{type:'warning'}).then(async()=>{await request({url:'/finance/template/'+row.id,method:'delete'});load()}).catch(()=>{})}
onMounted(()=>{load();request({url:'/finance/subject/leafs'}).then(r=>{if(r.code===200)leafSubjects.value=r.data||[]})})
</script>
<style scoped>.container{padding:0}.tb-ops{margin-bottom:12px}</style>
