<template>
<div class="container">
<el-card shadow="never">
  <el-form :inline="true" size="small">
    <el-form-item label="项目"><el-select v-model="projectId" placeholder="选择项目" filterable style="width:280px" @change="loadData"><el-option v-for="p in projectList" :key="p.id" :label="p.name" :value="p.id"/></el-select></el-form-item>
  </el-form>
</el-card>
<el-card shadow="never" style="margin-top:12px" v-if="projectId">
  <template #header>
    <div style="display:flex;justify-content:space-between">
      <span>甘特图</span>
      <span style="font-size:12px;color:#909399">
        <span style="color:#1890ff">●</span> 正常
        <span style="color:#67c23a;margin-left:8px">●</span> 已完成
        <span style="color:#f56c6c;margin-left:8px">●</span> 延期
        <span style="color:#e6a23c;margin-left:8px">◆</span> 里程碑
      </span>
    </div>
  </template>
  <div class="gantt-wrap">
    <div class="gantt-left-col">
      <div class="gantt-hdr"><span class="hdr-name">任务名称</span></div>
      <div v-for="(t,i) in flatTasks" :key="t.id" class="gantt-row-cell" :style="{paddingLeft:(t._level*18+8)+'px'}">
        <span class="row-name">{{t.taskName}}</span>
      </div>
    </div>
    <div class="gantt-right-col">
      <div class="gantt-hdr"><span v-for="m in monthLabels" :key="m" class="hdr-month">{{m}}</span></div>
      <div v-for="(t,i) in flatTasks" :key="t.id" class="gantt-row-bars">
        <div class="gantt-bar-seg" :style="barStyle(t)">{{t.progressPct||0}}%</div>
        <div v-for="m in getMilestonesAt(i)" :key="m.id" class="gantt-ms" :style="msStyle(m)" :title="m.name">◆</div>
      </div>
    </div>
  </div>
</el-card>
</div>
</template>
<script setup>
import {ref,reactive,onMounted,computed} from 'vue';import request from '@/utils/request';import {listProject} from '@/api/project'
const projectId=ref(null),projectList=ref([]),tasks=ref([]),milestones=ref([]),flatTasks=ref([]),milestoneIndex=reactive({})
async function loadProjects(){const r=await listProject({page:1,size:999});if(r.code===200)projectList.value=r.data.records||[]}
async function loadData(){if(!projectId.value)return;const r=await request({url:'/biz/wbs/overview/'+projectId.value});if(r.code===200){const d=r.data;tasks.value=d.wbs||[];milestones.value=d.milestones||[];flatten()}}
function flatten(){const roots=tasks.value.filter(t=>!t.parentId||t.parentId===0).sort((a,b)=>(a.sortOrder||0)-(b.sortOrder||0));const r=[];function walk(list,level){for(const t of list){t._level=level;r.push(t);const children=tasks.value.filter(c=>c.parentId===t.id).sort((a,b)=>(a.sortOrder||0)-(b.sortOrder||0));if(children.length)walk(children,level+1)}}walk(roots,0);flatTasks.value=r}
const monthLabels=computed(()=>{if(!tasks.value.length)return[];const dates=tasks.value.flatMap(t=>[t.plannedStartDate?new Date(t.plannedStartDate):null,t.plannedEndDate?new Date(t.plannedEndDate):null]).filter(Boolean);if(!dates.length)return[];const min=new Date(Math.min(...dates.map(d=>d.getTime())));const max=new Date(Math.max(...dates.map(d=>d.getTime())));const months=[];let d=new Date(min.getFullYear(),min.getMonth(),1);while(d<=max){months.push((d.getMonth()+1)+'月');d.setMonth(d.getMonth()+1)}return months})
function allMin(){return tasks.value.length?new Date(Math.min(...tasks.value.map(t=>t.plannedStartDate?new Date(t.plannedStartDate).getTime():Infinity))):new Date()}
function allRange(){if(!tasks.value.length)return 365;const dates=tasks.value.flatMap(t=>[t.plannedStartDate?new Date(t.plannedStartDate).getTime():null,t.plannedEndDate?new Date(t.plannedEndDate).getTime():null]).filter(Boolean);const min=Math.min(...dates);const max=Math.max(...dates);return(max-min)/86400000||365}
function barStyle(t){if(!t.plannedStartDate||!t.plannedEndDate)return{width:'0%',marginLeft:'0%',background:'#909399'};const min=new Date(Math.min(...tasks.value.map(x=>x.plannedStartDate?new Date(x.plannedStartDate).getTime():Infinity))).getTime();const range=(Math.max(...tasks.value.map(x=>x.plannedEndDate?new Date(x.plannedEndDate).getTime():0))-min)/86400000||365;const start=(new Date(t.plannedStartDate).getTime()-min)/86400000;const dur=Math.max((new Date(t.plannedEndDate).getTime()-new Date(t.plannedStartDate).getTime())/86400000,3);const color=t.status===2?'#67c23a':t.status===4?'#f56c6c':'#1890ff';return{width:(dur/range*100)+'%',marginLeft:(start/range*100)+'%',background:color}}
function msStyle(m){const min=new Date(Math.min(...tasks.value.map(x=>x.plannedStartDate?new Date(x.plannedStartDate).getTime():Infinity))).getTime();const range=(Math.max(...tasks.value.map(x=>x.plannedEndDate?new Date(x.plannedEndDate).getTime():0))-min)/86400000||365;const left=((new Date(m.plannedDate).getTime()-min)/86400000)/range*100;return{marginLeft:Math.max(left,0)+'%',color:m.status===1?'#67c23a':'#e6a23c'}}
function getMilestonesAt(rowIdx){return milestones.value.filter(m=>Math.abs(Number(m.plannedDate?.split('-')[1]||0)-Number(flatTasks.value[rowIdx]?.plannedStartDate?.split('-')[1]||0))<1)}
onMounted(()=>{loadProjects()})
</script>
<style scoped>
.container{padding:0}.gantt-wrap{display:flex;border:1px solid #ebeef5;overflow:hidden}.gantt-left-col{min-width:220px;flex-shrink:0}.gantt-right-col{flex:1;overflow-x:auto}.gantt-hdr{display:flex;height:32px;background:#f5f7fa;border-bottom:1px solid #e0e0e0;align-items:center}.gantt-hdr .hdr-name{padding-left:8px;font-weight:600;font-size:12px}.gantt-hdr .hdr-month{min-width:80px;text-align:center;font-size:11px;color:#606266}.gantt-row-cell{height:36px;display:flex;align-items:center;border-bottom:1px solid #f5f5f5;font-size:13px}.row-name{overflow:hidden;text-overflow:ellipsis;white-space:nowrap}.gantt-row-bars{height:36px;position:relative;border-bottom:1px solid #f5f5f5}.gantt-bar-seg{position:absolute;top:6px;height:24px;line-height:24px;border-radius:3px;color:#fff;font-size:10px;text-align:center;overflow:hidden;min-width:30px}.gantt-ms{position:absolute;top:8px;font-size:14px;z-index:2}
</style>
