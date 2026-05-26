<template>
  <div class="report-container">
    <el-card shadow="never">
      <el-form :inline="true" size="small">
        <el-form-item label="选择项目">
          <el-select v-model="selectedProjectId" placeholder="请选择项目查看成本报表" style="width: 280px" @change="loadReport">
            <el-option v-for="p in projectList" :key="p.id" :label="p.name" :value="p.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="年度">
          <el-select v-model="selectedYear" placeholder="年度" style="width: 100px" @change="loadReport">
            <el-option v-for="y in yearOptions" :key="y" :label="String(y)" :value="y" />
          </el-select>
        </el-form-item>
      </el-form>
    </el-card>

    <el-row :gutter="16" style="margin-top: 12px">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card" :class="{ highlight: stats.totalBudget > 0 }">
          <div class="stat-label">总预算</div>
          <div class="stat-value blue">¥{{ fmtWan(stats.totalBudget) }}万</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-label">实际成本</div>
          <div class="stat-value orange">¥{{ fmtWan(stats.totalActual) }}万</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-label">成本差额</div>
          <div class="stat-value" :class="stats.variance >= 0 ? 'green' : 'red'">¥{{ fmtWan(Math.abs(stats.variance)) }}万</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-label">预算执行率</div>
          <div class="stat-value" :class="execRateColor">{{ execRate }}%</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" style="margin-top: 12px">
      <el-col :span="12">
        <el-card shadow="never">
          <template #header><span class="card-title">成本构成分析</span></template>
          <v-chart v-if="chart1Ready" :option="chartOption1" style="height: 340px" autoresize @click="onChartClick" />
          <el-empty v-else description="请选择项目" :image-size="60" style="height:340px" />
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="never">
          <template #header><span class="card-title">月度成本趋势</span></template>
          <v-chart v-if="chart2Ready" :option="chartOption2" style="height: 340px" autoresize @click="onChartClick" />
          <el-empty v-else description="请选择项目" :image-size="60" style="height:340px" />
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never" style="margin-top: 12px">
      <template #header><span class="card-title">预算与实际对比明细</span></template>
      <el-table v-loading="loading" :data="detailData" border size="small">
        <el-table-column label="费用类型" width="110">
          <template #default="{ row }">
            <el-tag :type="typeTag(row.type)" size="small">{{ row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="预算金额" width="150" align="right">
          <template #default="{ row }">¥{{ (row.budgetAmount || 0).toLocaleString() }}</template>
        </el-table-column>
        <el-table-column label="实际金额" width="150" align="right">
          <template #default="{ row }">¥{{ (row.actualAmount || 0).toLocaleString() }}</template>
        </el-table-column>
        <el-table-column label="差额" width="150" align="right">
          <template #default="{ row }">
            <span :style="{ color: row.diff >= 0 ? '#67c23a' : '#f56c6c', fontWeight: 'bold' }">¥{{ Math.abs(row.diff || 0).toLocaleString() }}</span>
          </template>
        </el-table-column>
        <el-table-column label="执行率" width="180" align="center">
          <template #default="{ row }">
            <el-progress :percentage="row.rate" :color="progressColor(row.rate)" :stroke-width="10" :text-inside="true" />
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.rate > 100 ? 'danger' : row.rate > 80 ? 'warning' : 'success'" size="small">{{ row.rate > 100 ? '超支' : row.rate > 80 ? '预警' : '正常' }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="chartDetailVisible" title="图表详情" width="400px">
      <p>{{ chartDetailInfo }}</p>
      <template #footer><el-button @click="chartDetailVisible = false">关闭</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { listProject } from '@/api/project'
import { listBudget, listExpense } from '@/api/finance'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { BarChart, LineChart } from 'echarts/charts'
import { GridComponent, TooltipComponent, LegendComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'

use([CanvasRenderer, BarChart, LineChart, GridComponent, TooltipComponent, LegendComponent])

const loading = ref(false)
const projectList = ref([])
const selectedProjectId = ref(null)
const selectedYear = ref(new Date().getFullYear())
const chart1Ready = ref(false)
const chart2Ready = ref(false)
const chartDetailVisible = ref(false)
const chartDetailInfo = ref('')
const detailData = ref([])

const stats = reactive({ totalBudget: 0, totalActual: 0, variance: 0 })
const types = ['人工费', '材料费', '设备费', '管理费', '其他']

const yearOptions = computed(() => {
  const y = new Date().getFullYear()
  return [y - 2, y - 1, y, y + 1]
})

const execRate = computed(() => {
  if (!stats.totalBudget) return 0
  return Math.round((stats.totalActual / stats.totalBudget) * 100)
})

const execRateColor = computed(() => {
  if (execRate.value > 100) return 'red'
  if (execRate.value > 85) return 'orange'
  return 'green'
})

function fmtWan(v) { return (v / 10000).toFixed(1) }
function typeTag(t) { return { 人工费: '', 材料费: 'success', 设备费: 'warning', 管理费: 'info', 其他: 'danger' }[t] || '' }
function progressColor(rate) { return rate > 100 ? '#f56c6c' : rate > 80 ? '#e6a23c' : '#67c23a' }

function onChartClick(params) {
  chartDetailInfo.value = `${params.seriesName || ''}: ${params.name || ''} = ¥${(params.value || 0).toLocaleString()}`
  chartDetailVisible.value = true
}

const chartOption1 = computed(() => ({
  tooltip: { trigger: 'axis', formatter: (p) => p.map(i => `${i.seriesName}: ¥${i.value.toLocaleString()}`).join('<br/>') },
  legend: { data: ['预算', '实际'], bottom: 0 },
  grid: { left: 10, right: 20, bottom: 30, top: 10, containLabel: true },
  xAxis: { type: 'category', data: detailData.value.map(d => d.type) },
  yAxis: { type: 'value', axisLabel: { formatter: v => fmtWan(v) + '万' } },
  series: [
    { name: '预算', type: 'bar', data: detailData.value.map(d => d.budgetAmount || 0), itemStyle: { color: '#409eff', borderRadius: [4,4,0,0] }, barMaxWidth: 36 },
    { name: '实际', type: 'bar', data: detailData.value.map(d => d.actualAmount || 0), itemStyle: { color: '#67c23a', borderRadius: [4,4,0,0] }, barMaxWidth: 36 }
  ]
}))

const chartOption2 = computed(() => {
  const months = ['1月','2月','3月','4月','5月','6月','7月','8月','9月','10月','11月','12月']
  return {
    tooltip: { trigger: 'axis', formatter: (p) => `${p[0].name}<br/>支出: ¥${p[0].value.toLocaleString()}` },
    grid: { left: 10, right: 20, bottom: 5, top: 10, containLabel: true },
    xAxis: { type: 'category', data: months, boundaryGap: false },
    yAxis: { type: 'value', axisLabel: { formatter: v => fmtWan(v) + '万' } },
    series: [{
      name: '月度支出', type: 'line', data: monthlyData.value, smooth: true,
      itemStyle: { color: '#f56c6c' }, areaStyle: { color: 'rgba(245,108,108,0.08)' },
      markLine: { silent: true, symbol: 'none', data: [{ type: 'average', name: '月均' }], lineStyle: { color: '#e6a23c', type: 'dashed' } }
    }]
  }
})

const monthlyData = ref(new Array(12).fill(0))

async function loadReport() {
  if (!selectedProjectId.value) { resetData(); return }
  loading.value = true
  try {
    const [br, er] = await Promise.all([
      listBudget({ page: 1, size: 999, projectId: selectedProjectId.value }),
      listExpense({ page: 1, size: 999, projectId: selectedProjectId.value })
    ])
    const budgets = br.code === 200 ? (br.data.records || br.data || []) : []
    const expenses = er.code === 200 ? (er.data.records || er.data || []) : []

    // Aggregate budget by type
    const budgetMap = {}
    budgets.forEach(b => {
      const t = b.budgetType || '其他'
      budgetMap[t] = (budgetMap[t] || 0) + (b.budgetAmount || 0)
    })

    // Aggregate expense by type AND month
    const actualMap = {}
    const monthlyMap = {}
    expenses.forEach(e => {
      const t = e.expenseType || '其他'
      actualMap[t] = (actualMap[t] || 0) + (e.amount || 0)
      if (e.expenseDate) {
        const m = new Date(e.expenseDate).getMonth()
        monthlyMap[m] = (monthlyMap[m] || 0) + (e.amount || 0)
      }
    })

    // Build detail table
    const rows = types.map(t => ({
      type: t,
      budgetAmount: budgetMap[t] || 0,
      actualAmount: actualMap[t] || 0,
      diff: (budgetMap[t] || 0) - (actualMap[t] || 0),
      rate: budgetMap[t] ? Math.round(((actualMap[t] || 0) / budgetMap[t]) * 100) : 0
    }))
    detailData.value = rows

    stats.totalBudget = rows.reduce((s, r) => s + r.budgetAmount, 0)
    stats.totalActual = rows.reduce((s, r) => s + r.actualAmount, 0)
    stats.variance = stats.totalBudget - stats.totalActual

    monthlyData.value = Array.from({ length: 12 }, (_, i) => monthlyMap[i] || 0)
    chart1Ready.value = true
    chart2Ready.value = true
  } catch {
    resetData()
  } finally { loading.value = false }
}

function resetData() {
  stats.totalBudget = 0; stats.totalActual = 0; stats.variance = 0
  detailData.value = []; chart1Ready.value = false; chart2Ready.value = false
}

onMounted(async () => {
  try {
    const res = await listProject({ page: 1, size: 999 })
    if (res.code === 200) {
      projectList.value = res.data.records || res.data || []
      if (projectList.value.length > 0) {
        selectedProjectId.value = projectList.value[0].id
        loadReport()
      }
    }
  } catch { /* empty */ }
})
</script>

<style scoped>
.report-container { padding: 0; }
.stat-card { text-align: center; padding: 8px 0; cursor: pointer; transition: transform .2s; }
.stat-card:hover { transform: translateY(-2px); }
.stat-label { font-size: 13px; color: #909399; margin-bottom: 6px; }
.stat-value { font-size: 24px; font-weight: 700; }
.stat-value.blue { color: #409eff; }
.stat-value.orange { color: #e6a23c; }
.stat-value.green { color: #67c23a; }
.stat-value.red { color: #f56c6c; }
.card-title { font-size: 14px; font-weight: 600; }
</style>
