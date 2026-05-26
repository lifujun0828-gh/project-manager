<template>
<div class="container">
<el-card shadow="never">
  <div class="tb-ops"><el-button type="primary" size="small" @click="handleAdd">新增科目</el-button></div>
  <el-table v-loading="loading" :data="treeData" border size="small" row-key="id" :tree-props="{children:'children',hasChildren:'hasChildren'}" default-expand-all>
    <el-table-column prop="subjectCode" label="科目编码" width="110"/>
    <el-table-column prop="subjectName" label="科目名称" min-width="150"><template #default="{row}"><span :style="{paddingLeft: (row.level-1)*20+'px'}">{{row.subjectName}}</span></template></el-table-column>
    <el-table-column prop="subjectType" label="类别" width="80"><template #default="{row}"><el-tag size="small">{{row.subjectType||'-'}}</el-tag></template></el-table-column>
    <el-table-column prop="direction" label="方向" width="60" align="center"/>
    <el-table-column prop="isLeaf" label="末级" width="60" align="center"><template #default="{row}"><el-tag :type="row.isLeaf?'success':'warning'" size="small">{{row.isLeaf?'是':'否'}}</el-tag></template></el-table-column>
    <el-table-column prop="auxType" label="辅助核算" width="150" show-overflow-tooltip><template #default="{row}">{{row.auxType||'-'}}</template></el-table-column>
    <el-table-column label="状态" width="70" align="center"><template #default="{row}"><el-tag :type="row.status===1?'success':'danger'" size="small">{{row.status===1?'启用':'停用'}}</el-tag></template></el-table-column>
    <el-table-column label="操作" width="180" align="center">
      <template #default="{row}"><el-button link type="primary" size="small" @click="handleAddChild(row)">新增下级</el-button><el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button><el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button></template>
    </el-table-column>
  </el-table>
</el-card>
<el-dialog v-model="visible" :title="title" width="550px" :close-on-click-modal="false">
  <el-form ref="fRef" :model="form" :rules="rules" label-width="90px" size="small">
    <el-row :gutter="12"><el-col :span="12"><el-form-item label="科目编码" prop="subjectCode"><el-input v-model="form.subjectCode" maxlength="20"/></el-form-item></el-col><el-col :span="12"><el-form-item label="科目名称" prop="subjectName"><el-input v-model="form.subjectName" maxlength="50"/></el-form-item></el-col></el-row>
    <el-row :gutter="12"><el-col :span="12"><el-form-item label="上级科目"><el-tree-select v-model="form.parentId" :data="subjectTree" :props="{label:'subjectName',value:'id',children:'children'}" check-strictly clearable placeholder="不选为一级"/></el-form-item></el-col><el-col :span="12"><el-form-item label="科目类别"><el-select v-model="form.subjectType" style="width:100%"><el-option v-for="t in types" :key="t" :label="t" :value="t"/></el-select></el-form-item></el-col></el-row>
    <el-row :gutter="12"><el-col :span="8"><el-form-item label="方向"><el-select v-model="form.direction"><el-option label="借" value="借"/><el-option label="贷" value="贷"/></el-select></el-form-item></el-col><el-col :span="8"><el-form-item label="末级"><el-switch v-model="form.isLeaf" :active-value="1" :inactive-value="0"/></el-form-item></el-col><el-col :span="8"><el-form-item label="现金"><el-switch v-model="form.isCash" :active-value="1" :inactive-value="0"/></el-form-item></el-col></el-row>
    <el-form-item label="辅助核算"><el-input v-model="form.auxType" placeholder="如: supplier,project,dept"/></el-form-item>
    <el-row :gutter="12"><el-col :span="12"><el-form-item label="排序"><el-input-number v-model="form.sortOrder" :min="0"/></el-form-item></el-col><el-col :span="12"><el-form-item label="状态"><el-switch v-model="form.status" :active-value="1" :inactive-value="0"/></el-form-item></el-col></el-row>
  </el-form>
  <template #footer><el-button size="small" @click="visible=false">取消</el-button><el-button type="primary" size="small" :loading="submitting" @click="handleSubmit">确定</el-button></template>
</el-dialog>
</div>
</template>
<script setup>
import {ref,reactive,onMounted} from 'vue';import {ElMessage,ElMessageBox} from 'element-plus';import request from '@/utils/request'
const loading=ref(false),submitting=ref(false),visible=ref(false),title=ref('新增'),fRef=ref(null),tableData=ref([]),subjectTree=ref([])
const types=['资产','负债','权益','成本','损益']
const form=reactive({id:null,parentId:0,subjectCode:'',subjectName:'',subjectType:'资产',direction:'借',level:1,isLeaf:1,isCash:0,auxType:'',sortOrder:0,status:1,remark:''})
const rules={subjectCode:[{required:true,message:'请输入编码'}],subjectName:[{required:true,message:'请输入名称'}]}
const treeData=ref([])
function buildTree(list,pid){return list.filter(s=>s.parentId===pid).map(s=>({...s,children:buildTree(list,s.id)}))}
async function load(){loading.value=true;try{const r=await request({url:'/finance/subject/list'});if(r.code===200){tableData.value=r.data||[];treeData.value=buildTree(r.data||[],0);const r2=await request({url:'/finance/subject/tree'});if(r2.code===200)subjectTree.value=r2.data||[]}}finally{loading.value=false}}
function handleAdd(){title.value='新增科目';Object.assign(form,{id:null,parentId:0,subjectCode:'',subjectName:'',subjectType:'资产',direction:'借',level:1,isLeaf:1,isCash:0,auxType:'',sortOrder:0,status:1});visible.value=true}
function handleAddChild(row){title.value='新增下级';Object.assign(form,{id:null,parentId:row.id,subjectCode:row.subjectCode,subjectName:'',subjectType:row.subjectType,direction:row.direction,level:(row.level||1)+1,isLeaf:1,isCash:0,auxType:'',sortOrder:0,status:1});visible.value=true}
function handleEdit(row){title.value='编辑科目';Object.assign(form,{...row});visible.value=true}
async function handleSubmit(){if(!fRef.value)return;try{await fRef.value.validate()}catch{return};submitting.value=true;try{const r=form.id?await request({url:'/finance/subject',method:'put',data:{...form}}):await request({url:'/finance/subject',method:'post',data:{...form}});if(r.code===200){ElMessage.success(form.id?'更新成功':'新增成功');visible.value=false;load()}}finally{submitting.value=false}}
function handleDelete(row){ElMessageBox.confirm('确认删除?','提示',{type:'warning'}).then(async()=>{await request({url:'/finance/subject/'+row.id,method:'delete'});load()}).catch(()=>{})}
onMounted(()=>load())
</script>
<style scoped>.container{padding:0}.tb-ops{margin-bottom:12px}</style>
