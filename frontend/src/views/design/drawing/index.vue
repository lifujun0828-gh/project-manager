<template>
<div class="container">
<el-card shadow="never">
  <el-form :inline="true" :model="qp" size="small">
    <el-form-item label="图纸编号"><el-input v-model="qp.drawingNo" placeholder="图纸编号" clearable style="width:160px"/></el-form-item>
    <el-form-item label="图纸名称"><el-input v-model="qp.drawingName" placeholder="图纸名称" clearable style="width:160px"/></el-form-item>
    <el-form-item><el-button type="primary" @click="handleQuery">搜索</el-button><el-button @click="resetQuery">重置</el-button></el-form-item>
  </el-form>
</el-card>
<el-card shadow="never" style="margin-top:12px">
  <div class="tb-ops"><el-button type="primary" size="small" @click="handleAdd">新增</el-button></div>
  <el-table v-loading="loading" :data="tableData" border>
    <el-table-column prop="drawingNo" label="图纸编号" width="120"/>
    <el-table-column prop="drawingName" label="图纸名称" min-width="150"/>
    <el-table-column prop="drawingType" label="图纸类型" width="100">
      <template #default="{row}"><el-tag size="small">{{row.drawingType||'-'}}</el-tag></template>
    </el-table-column>
    <el-table-column prop="versionNo" label="版本号" width="80"/>
    <el-table-column prop="status" label="状态" width="90" align="center">
      <template #default="{row}"><el-tag :type="statusType(row.status)" size="small">{{row.status||'-'}}</el-tag></template>
    </el-table-column>
    <el-table-column prop="designDate" label="设计日期" width="110"/>
    <el-table-column prop="reviewDate" label="审核日期" width="110"/>
    <el-table-column prop="filePath" label="文件路径" min-width="150" show-overflow-tooltip/>
    <el-table-column label="操作" width="140" fixed="right" align="center">
      <template #default="{row}"><el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button><el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button></template>
    </el-table-column>
  </el-table>
  <Pagination :total="total" :page="qp.page" :limit="qp.size" @pagination="handlePagination"/>
</el-card>
<el-dialog v-model="visible" :title="title" width="550px"><el-form ref="fRef" :model="form" :rules="rules" label-width="100px" size="small">
  <el-form-item label="图纸编号" prop="drawingNo"><el-input v-model="form.drawingNo"/></el-form-item>
  <el-form-item label="图纸名称" prop="drawingName"><el-input v-model="form.drawingName"/></el-form-item>
  <el-form-item label="图纸类型" prop="drawingType">
    <el-select v-model="form.drawingType" style="width:100%">
      <el-option label="总图" value="总图"/><el-option label="电气" value="电气"/><el-option label="结构" value="结构"/><el-option label="土建" value="土建"/><el-option label="暖通" value="暖通"/>
    </el-select>
  </el-form-item>
  <el-form-item label="版本号"><el-input v-model="form.versionNo"/></el-form-item>
  <el-form-item label="设计日期"><el-date-picker v-model="form.designDate" type="date" value-format="YYYY-MM-DD" style="width:100%"/></el-form-item>
  <el-form-item label="审核日期"><el-date-picker v-model="form.reviewDate" type="date" value-format="YYYY-MM-DD" style="width:100%"/></el-form-item>
  <el-form-item label="文件路径"><el-input v-model="form.filePath"/></el-form-item>
  <el-form-item label="状态" prop="status">
    <el-select v-model="form.status" style="width:100%">
      <el-option label="设计中" value="设计中"/><el-option label="待审核" value="待审核"/><el-option label="已批准" value="已批准"/><el-option label="已作废" value="已作废"/>
    </el-select>
  </el-form-item>
</el-form><template #footer><el-button @click="visible=false">取消</el-button><el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button></template></el-dialog>
</div>
</template>
<script setup>
const apiList=(p)=>request({url:'/biz/design-drawing/list',method:'get',params:p})
const apiSave=(d)=>request({url:'/biz/design-drawing',method:'post',data:d})
const apiUpdate=(d)=>request({url:'/biz/design-drawing',method:'put',data:d})
const apiDelete=(id)=>request({url:'/biz/design-drawing/'+id,method:'delete'})
import {ref,reactive,onMounted} from 'vue';import {ElMessage,ElMessageBox} from 'element-plus';import Pagination from '@/components/Pagination.vue';import request from '@/utils/request'
const loading=ref(false),submitting=ref(false),visible=ref(false),title=ref('新增'),fRef=ref(null),tableData=ref([]),total=ref(0)
const qp=reactive({page:1,size:10,drawingNo:'',drawingName:''})
const form=reactive({id:null,drawingNo:'',drawingName:'',drawingType:'',versionNo:'',status:'设计中',designDate:'',reviewDate:'',filePath:''})
const rules={drawingNo:[{required:true,message:'请输入图纸编号'}],drawingName:[{required:true,message:'请输入图纸名称'}],drawingType:[{required:true,message:'请选择图纸类型'}],status:[{required:true,message:'请选择状态'}]}
function statusType(s){const m={'设计中':'info','待审核':'warning','已批准':'success','已作废':'danger'};return m[s]||'info'}
async function load(){loading.value=true;try{const params={page:qp.page,size:qp.size};if(qp.drawingNo)params.drawingNo=qp.drawingNo;if(qp.drawingName)params.drawingName=qp.drawingName;const r=await apiList(params);if(r.code===200){tableData.value=r.data.records||[];total.value=r.data.total||0}}finally{loading.value=false}}
function handleQuery(){qp.page=1;load()}
function resetQuery(){qp.drawingNo='';qp.drawingName='';handleQuery()}
function handlePagination({page,limit}){qp.page=page;qp.size=limit;load()}
function handleAdd(){title.value='新增';Object.assign(form,{id:null,drawingNo:'',drawingName:'',drawingType:'',versionNo:'',status:'设计中',designDate:'',reviewDate:'',filePath:''});visible.value=true}
function handleEdit(row){title.value='编辑';Object.assign(form,{...row});visible.value=true}
async function handleSubmit(){if(!fRef.value)return;try{await fRef.value.validate()}catch{return};submitting.value=true;try{const r=form.id?await apiUpdate({...form}):await apiSave({...form});if(r.code===200){ElMessage.success('保存成功');visible.value=false;load()}}finally{submitting.value=false}}
function handleDelete(row){ElMessageBox.confirm('确认删除?','提示',{type:'warning'}).then(async()=>{await apiDelete(row.id);load()}).catch(()=>{})}
onMounted(()=>{load()})
</script>
<style scoped>.container{padding:0}.tb-ops{margin-bottom:12px}</style>
