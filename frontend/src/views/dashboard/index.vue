<template>
  <div class="dashboard">
    <el-row :gutter="16" class="stat-row">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card" @click="showDetail('project')">
          <div class="stat-content">
            <div class="stat-left">
              <div class="stat-value">{{ stats.projectCount }}</div>
              <div class="stat-label">项目总数</div>
            </div>
            <div class="stat-icon stat-icon-blue"><el-icon :size="48"><Folder /></el-icon></div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card" @click="showDetail('inProgress')">
          <div class="stat-content">
            <div class="stat-left">
              <div class="stat-value">{{ stats.inProgressCount }}</div>
              <div class="stat-label">进行中</div>
            </div>
            <div class="stat-icon stat-icon-green"><el-icon :size="48"><Loading /></el-icon></div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card" @click="showDetail('completed')">
          <div class="stat-content">
            <div class="stat-left">
              <div class="stat-value">{{ stats.completedCount }}</div>
              <div class="stat-label">已完成</div>
            </div>
            <div class="stat-icon stat-icon-orange"><el-icon :size="48"><CircleCheckFilled /></el-icon></div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card" @click="showDetail('overdue')">
          <div class="stat-content">
            <div class="stat-left">
              <div class="stat-value text-danger">{{ stats.overdueCount }}</div>
              <div class="stat-label">已逾期</div>
            </div>
            <div class="stat-icon stat-icon-red"><el-icon :size="48"><WarningFilled /></el-icon></div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" style="margin-top: 16px;">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card" @click="showDetail('worker')">
          <div class="stat-content">
            <div class="stat-left">
              <div class="stat-value">{{ stats.totalWorkers }}</div>
              <div class="stat-label">工人总数</div>
            </div>
            <div class="stat-icon stat-icon-blue"><el-icon :size="48"><UserFilled /></el-icon></div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card" @click="showDetail('budget')">
          <div class="stat-content">
            <div class="stat-left">
              <div class="stat-value">{{ fmtMoney(stats.totalBudget) }}</div>
              <div class="stat-label">总预算(万)</div>
            </div>
            <div class="stat-icon stat-icon-green"><el-icon :size="48"><Money /></el-icon></div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card" @click="showDetail('cost')">
          <div class="stat-content">
            <div class="stat-left">
              <div class="stat-value">{{ fmtMoney(stats.totalCost) }}</div>
              <div class="stat-label">已支出(万)</div>
            </div>
            <div class="stat-icon stat-icon-orange"><el-icon :size="48"><CreditCard /></el-icon></div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card" @click="showDetail('approval')">
          <div class="stat-content">
            <div class="stat-left">
              <div class="stat-value text-warning">{{ stats.pendingApprovals }}</div>
              <div class="stat-label">待审批</div>
            </div>
            <div class="stat-icon stat-icon-red"><el-icon :size="48"><BellFilled /></el-icon></div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" style="margin-top: 16px;">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card" @click="showDetail('capacity')">
          <div class="stat-content">
            <div class="stat-left">
              <div class="stat-value text-primary">{{ fmtCapacity(stats.totalCapacity) }}</div>
              <div class="stat-label">总装机容量(MWp)</div>
            </div>
            <div class="stat-icon stat-icon-blue"><el-icon :size="48"><Odometer /></el-icon></div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card" @click="showDetail('gridConnected')">
          <div class="stat-content">
            <div class="stat-left">
              <div class="stat-value text-success">{{ stats.gridConnectedCount }}</div>
              <div class="stat-label">已并网项目</div>
            </div>
            <div class="stat-icon stat-icon-green"><el-icon :size="48"><Connection /></el-icon></div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card" @click="showDetail('delayed')">
          <div class="stat-content">
            <div class="stat-left">
              <div class="stat-value text-warning">{{ stats.delayedTaskCount }}</div>
              <div class="stat-label">延期任务</div>
            </div>
            <div class="stat-icon stat-icon-orange"><el-icon :size="48"><Clock /></el-icon></div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card" @click="showDetail('highRisk')">
          <div class="stat-content">
            <div class="stat-left">
              <div class="stat-value text-danger">{{ stats.highRiskCount }}</div>
              <div class="stat-label">高风险项</div>
            </div>
            <div class="stat-icon stat-icon-red"><el-icon :size="48"><WarningFilled /></el-icon></div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" style="margin-top: 16px;">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header><div class="card-header"><span>项目状态分布</span></div></template>
          <v-chart :option="progressChartOption" style="height: 320px;" autoresize @click="onChartClick('progress', $event)" />
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header><div class="card-header"><span>项目类型统计</span></div></template>
          <v-chart :option="typeChartOption" style="height: 320px;" autoresize @click="onChartClick('type', $event)" />
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" style="margin-top: 16px;">
      <el-col :span="16">
        <el-card shadow="hover">
          <template #header><div class="card-header"><span>月度成本趋势</span></div></template>
          <v-chart :option="costTrendOption" style="height: 300px;" autoresize @click="onChartClick('cost', $event)" />
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>最新公告</span>
              <el-button link type="primary" size="small" @click="showDetail('notices')">更多</el-button>
            </div>
          </template>
          <div v-if="notices.length === 0" style="text-align:center;color:#909399;padding:40px 0">暂无公告</div>
          <div v-else class="notice-list">
            <div v-for="item in notices" :key="item.id" class="notice-item" @click="showNoticeDetail(item)">
              <span class="notice-dot">●</span>
              <span class="notice-title">{{ item.title }}</span>
              <span class="notice-time">{{ (item.publishTime || '').slice(0, 10) }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-dialog v-model="detailVisible" :title="detailTitle" width="750px" :close-on-click-modal="false">
      <div v-if="detailType === 'project' || detailType === 'inProgress' || detailType === 'completed' || detailType === 'overdue'">
        <el-table :data="detailList" size="small" max-height="400">
          <el-table-column prop="name" label="项目名称" min-width="180" show-overflow-tooltip />
          <el-table-column prop="code" label="编号" width="120" />
          <el-table-column prop="type" label="类型" width="90" />
          <el-table-column prop="managerName" label="负责人" width="90" />
          <el-table-column prop="startDate" label="开始日期" width="110" />
          <el-table-column prop="endDate" label="结束日期" width="110" />
          <el-table-column label="状态" width="80">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? '' : row.status === 2 ? 'success' : 'info'" size="small">
                {{ row.status === 0 ? '待开工' : row.status === 1 ? '进行中' : row.status === 2 ? '已完工' : row.status === 3 ? '已归档' : '已停用' }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
      </div>
      <div v-else-if="detailType === 'worker'" style="text-align:center;padding:30px">
        <p style="font-size:48px;color:#1890ff;font-weight:bold">{{ stats.totalWorkers }}</p>
        <p style="color:#909399">在册施工人员总数</p>
      </div>
      <div v-else-if="detailType === 'budget' || detailType === 'cost'" style="text-align:center;padding:30px">
        <p style="font-size:36px;color:#1890ff;font-weight:bold">¥{{ fmtMoney(stats.totalBudget) }}万</p>
        <p style="color:#909399">项目预算总额</p>
        <p style="font-size:36px;color:#f56c6c;font-weight:bold;margin-top:20px">¥{{ fmtMoney(stats.totalCost) }}万</p>
        <p style="color:#909399">累计实际支出</p>
      </div>
      <div v-else-if="detailType === 'approval'" style="text-align:center;padding:30px">
        <p style="font-size:48px;color:#e6a23c;font-weight:bold">{{ stats.pendingApprovals }}</p>
        <p style="color:#909399">待处理审批事项</p>
      </div>
      <div v-else-if="detailType === 'chart'">
        <p style="margin-bottom:16px;color:#606266">点击的图表数据：<strong>{{ chartDetailInfo }}</strong></p>
      </div>
      <div v-else-if="detailType === 'notices'" style="padding:10px">
        <div v-for="item in notices" :key="item.id" style="padding:12px 0;border-bottom:1px solid #ebeef5">
          <h4 style="margin:0 0 8px;color:#303133">{{ item.title }}</h4>
          <p style="margin:0;color:#909399;font-size:13px;white-space:pre-wrap">{{ item.content }}</p>
          <p style="margin:8px 0 0;color:#c0c4cc;font-size:12px">{{ item.publishTime }} by {{ item.publisherName }}</p>
        </div>
      </div>
      <template #footer>
        <el-button size="small" @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { PieChart, BarChart, LineChart } from 'echarts/charts'
import { TitleComponent, TooltipComponent, LegendComponent, GridComponent } from 'echarts/components'
import { getDashboardStats, getLatestNotices } from '@/api/dashboard'
import { getProjectList } from '@/api/project'

use([CanvasRenderer, PieChart, BarChart, LineChart, TitleComponent, TooltipComponent, LegendComponent, GridComponent])

const router = useRouter()

const stats = reactive({
  projectCount: 0, inProgressCount: 0, completedCount: 0, overdueCount: 0,
  totalWorkers: 0, totalBudget: 0, totalCost: 0, pendingApprovals: 0, openIssues: 0,
  totalCapacity: 0, gridConnectedCount: 0, delayedTaskCount: 0, highRiskCount: 0
})

const notices = ref([])
const detailVisible = ref(false)
const detailTitle = ref('')
const detailType = ref('')
const detailList = ref([])
const chartDetailInfo = ref('')

function fmtMoney(val) {
  if (!val) return '0'
  return (val / 10000).toFixed(0)
}

function fmtCapacity(val) {
  if (!val) return '0'
  return (val / 10000).toFixed(2)
}

const progressChartOption = ref({
  tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
  legend: { bottom: 0 },
  series: [{ type: 'pie', radius: ['40%', '65%'], center: ['50%', '45%'], label: { show: true, formatter: '{b}\n{d}%' }, data: [] }]
})

const typeChartOption = ref({
  tooltip: { trigger: 'axis' },
  xAxis: { type: 'category', data: [] },
  yAxis: { type: 'value' },
  series: [{ type: 'bar', barWidth: '45%', itemStyle: { borderRadius: [4, 4, 0, 0], color: '#1890ff' }, data: [] }]
})

const costTrendOption = ref({
  tooltip: { trigger: 'axis' },
  xAxis: { type: 'category', data: [] },
  yAxis: { type: 'value', name: '万元' },
  series: [
    { name: '支出', type: 'line', smooth: true, data: [], itemStyle: { color: '#f56c6c' }, areaStyle: { color: 'rgba(245,108,108,0.1)' } }
  ]
})

async function loadStats() {
  try {
    const res = await getDashboardStats()
    if (res.code === 200 && res.data) {
      Object.assign(stats, res.data)
    }
  } catch { /* use defaults */ }
}

async function loadCharts() {
  try {
    const [pr, pt, ct] = await Promise.all([
      import('@/api/dashboard').then(m => m.getProjectStatusChart()),
      import('@/api/dashboard').then(m => m.getProjectTypeChart()),
      import('@/api/dashboard').then(m => m.getCostTrendChart())
    ])
    if (pr.code === 200 && pr.data) {
      progressChartOption.value.series[0].data = pr.data.map(i => ({ ...i, name: i.name || '未知' }))
    }
    if (pt.code === 200 && pt.data) {
      typeChartOption.value.xAxis.data = pt.data.map(i => i.name)
      typeChartOption.value.series[0].data = pt.data.map(i => i.value)
    }
    if (ct.code === 200 && ct.data) {
      const sorted = (ct.data || []).sort((a, b) => a.month - b.month)
      costTrendOption.value.xAxis.data = sorted.map(i => i.month + '月')
      costTrendOption.value.series[0].data = sorted.map(i => +(i.amount || 0) / 10000)
    }
  } catch { /* use defaults */ }
}

async function loadNotices() {
  try {
    const res = await getLatestNotices()
    if (res.code === 200 && res.data) {
      notices.value = (res.data || []).slice(0, 5)
    }
  } catch { notices.value = [] }
}

function onChartClick(type, params) {
  chartDetailInfo.value = params.name || params.seriesName || ''
  detailType.value = 'chart'
  detailTitle.value = '图表详情'
  detailVisible.value = true
}

async function showDetail(type) {
  detailType.value = type
  if (type === 'project' || type === 'inProgress' || type === 'completed' || type === 'overdue') {
    detailTitle.value = { project: '全部项目', inProgress: '进行中项目', completed: '已完成项目', overdue: '逾期项目' }[type]
    try {
      const res = await getProjectList({ page: 1, size: 100 })
      if (res.code === 200) {
        let list = res.data.records || []
        if (type === 'inProgress') list = list.filter(p => p.status === 1)
        else if (type === 'completed') list = list.filter(p => p.status === 2)
        else if (type === 'overdue') list = list.filter(p => p.status !== 2 && p.endDate && p.endDate < new Date().toISOString().slice(0, 10))
        detailList.value = list
      }
    } catch { detailList.value = [] }
    detailVisible.value = true
  } else if (type === 'worker') {
    detailTitle.value = '施工人员统计'
    detailVisible.value = true
  } else if (type === 'budget' || type === 'cost') {
    detailTitle.value = '财务概览'
    detailVisible.value = true
  } else if (type === 'approval') {
    detailTitle.value = '审批概览'
    router.push('/approval/todo')
    return
  } else if (type === 'capacity') {
    detailTitle.value = '装机容量统计'
    router.push('/project/station-area')
    return
  } else if (type === 'gridConnected') {
    detailTitle.value = '已并网项目'
    router.push('/project/grid')
    return
  } else if (type === 'delayed') {
    detailTitle.value = '延期任务'
    router.push('/project/wbs')
    return
  } else if (type === 'highRisk') {
    detailTitle.value = '高风险项'
    router.push('/risk/register')
    return
  } else if (type === 'notices') {
    detailTitle.value = '全部公告'
    detailVisible.value = true
  }
}

function showNoticeDetail(item) {
  detailType.value = 'notices'
  detailTitle.value = item.title
  notices.value = notices.value.filter(n => n.id === item.id).length ? notices.value : [item]
  detailVisible.value = true
}

onMounted(() => {
  loadStats()
  loadCharts()
  loadNotices()
})
</script>

<style scoped>
.dashboard { min-height: 100%; }
.stat-card { cursor: pointer; transition: transform 0.2s; }
.stat-card:hover { transform: translateY(-2px); }
.stat-content { display: flex; justify-content: space-between; align-items: center; }
.stat-left { flex: 1; }
.stat-value { font-size: 28px; font-weight: 700; color: #303133; margin-bottom: 4px; }
.stat-label { font-size: 13px; color: #909399; }
.text-danger { color: #f56c6c !important; }
.text-warning { color: #e6a23c !important; }
.stat-icon-blue { color: #1890ff; opacity: 0.5; }
.stat-icon-green { color: #67c23a; opacity: 0.5; }
.stat-icon-orange { color: #e6a23c; opacity: 0.5; }
.stat-icon-red { color: #f56c6c; opacity: 0.5; }
.card-header { display: flex; justify-content: space-between; align-items: center; font-size: 15px; font-weight: 600; }
.notice-list { max-height: 290px; overflow-y: auto; }
.notice-item { display: flex; align-items: center; padding: 10px 0; border-bottom: 1px solid #f0f0f0; cursor: pointer; }
.notice-item:last-child { border-bottom: none; }
.notice-item:hover { background: #f5f7fa; }
.notice-dot { color: #1890ff; margin-right: 8px; font-size: 16px; flex-shrink: 0; }
.notice-title { flex: 1; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; font-size: 13px; color: #303133; }
.notice-time { font-size: 12px; color: #c0c4cc; margin-left: 8px; flex-shrink: 0; }
</style>
