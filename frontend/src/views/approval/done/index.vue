<template>
  <div class="done-container">
    <el-card shadow="never">
      <el-form :inline="true" :model="queryParams" size="small">
        <el-form-item label="业务类型">
          <el-select v-model="queryParams.businessType" placeholder="请选择" clearable style="width: 140px">
            <el-option v-for="bt in bizTypeOptions" :key="bt.value" :label="bt.label" :value="bt.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="审批结果">
          <el-select v-model="queryParams.status" placeholder="请选择" clearable style="width: 120px">
            <el-option label="已通过" :value="1" />
            <el-option label="已驳回" :value="2" />
            <el-option label="已转交" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期范围">
          <el-date-picker
            v-model="queryParams.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width: 240px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">搜索</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never" style="margin-top: 12px">
      <el-table v-loading="loading" :data="tableData" row-key="id" @row-click="handleRowClick" highlight-current-row>
        <el-table-column prop="title" label="审批标题" min-width="160" show-overflow-tooltip />
        <el-table-column prop="applicantName" label="申请人" width="100" />
        <el-table-column prop="applyDate" label="申请日期" width="120" />
        <el-table-column prop="businessType" label="业务类型" width="100">
          <template #default="{ row }">
            <el-tag :type="businessTypeTag(row.businessType)" size="small">{{ businessTypeLabel(row.businessType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="approveResult" label="审批结果" width="100">
          <template #default="{ row }">
            <el-tag :type="approveResultTag(row.approveResult)" size="small">{{ approveResultLabel(row.approveResult) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="approveComment" label="审批意见" min-width="180" show-overflow-tooltip />
        <el-table-column prop="approverName" label="审批人" width="100" />
        <el-table-column prop="approveTime" label="审批时间" min-width="160" show-overflow-tooltip />
        <el-table-column label="操作" width="120" fixed="right" align="center">
          <template #default="{ row }"><el-button link type="primary" size="small" @click.stop="handleRowClick(row)">查看</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="!loading && tableData.length === 0" description="暂无已审批记录" :image-size="80" />

      <Pagination
        :total="total"
        :page="queryParams.page"
        :limit="queryParams.size"
        @pagination="handlePagination"
      />
    </el-card>

    <el-dialog v-model="detailVisible" title="审批详情" width="700px" :close-on-click-modal="false">
      <el-descriptions :column="2" border size="small">
        <el-descriptions-item label="审批标题">{{ detailData.title }}</el-descriptions-item>
        <el-descriptions-item label="申请人">{{ detailData.applicantName }}</el-descriptions-item>
        <el-descriptions-item label="申请日期">{{ detailData.applyDate }}</el-descriptions-item>
        <el-descriptions-item label="业务类型">
          <el-tag :type="businessTypeTag(detailData.businessType)" size="small">{{ businessTypeLabel(detailData.businessType) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="流程名称">{{ detailData.flowName }}</el-descriptions-item>
        <el-descriptions-item label="审批结果">
          <el-tag :type="approveResultTag(detailData.approveResult)" size="small">{{ approveResultLabel(detailData.approveResult) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="审批时间">{{ detailData.approveTime }}</el-descriptions-item>
        <el-descriptions-item label="审批人">{{ detailData.approverName }}</el-descriptions-item>
        <el-descriptions-item label="申请部门">{{ detailData.deptName }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detailData.createTime }}</el-descriptions-item>
        <el-descriptions-item label="申请内容" :span="2">{{ detailData.content }}</el-descriptions-item>
        <el-descriptions-item label="审批意见" :span="2">{{ detailData.approveComment || '无' }}</el-descriptions-item>
        <el-descriptions-item v-if="detailData.attachmentUrls" label="附件" :span="2">
          <template v-for="(url, idx) in (detailData.attachmentUrls || '').split(',').filter(Boolean)" :key="idx">
            <el-link :href="url" target="_blank" type="primary" style="margin-right: 12px">附件{{ idx + 1 }}</el-link>
          </template>
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button size="small" @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import Pagination from '@/components/Pagination.vue'
import { getDoneList } from '@/api/approval'

const bizTypeOptions = [
  { value: 'project', label: '项目立项' },
  { value: 'contract', label: '合同审批' },
  { value: 'purchase', label: '采购订单' },
  { value: 'expense', label: '费用支出' },
  { value: 'income', label: '收入确认' },
  { value: 'inbound', label: '入库' },
  { value: 'outbound', label: '出库' },
  { value: 'contract_payment', label: '合同付款' }
]
import { getDictLabel, getDictOptions } from '@/utils/dict'

const loading = ref(false)
const detailVisible = ref(false)
const tableData = ref([])
const total = ref(0)
const detailData = ref({})

const queryParams = reactive({
  page: 1,
  size: 10,
  businessType: '',
  status: null,
  dateRange: null
})

function businessTypeTag(type) {
  const map = { 'project': 'primary', 'contract': 'warning', 'purchase': 'success', 'expense': 'danger', 'income': 'warning', 'inbound': '', 'outbound': 'info', 'contract_payment': 'danger' }
  return map[type] || 'info'
}

function businessTypeLabel(type) {
  const map = { 'project': '项目立项', 'contract': '合同审批', 'purchase': '采购订单', 'expense': '费用支出', 'income': '收入确认', 'inbound': '入库', 'outbound': '出库', 'contract_payment': '合同付款' }
  return map[type] || type || ''
}

function approveResultTag(result) {
  const map = { 1: 'success', 2: 'danger', 3: 'warning' }
  return map[result] || 'info'
}

function approveResultLabel(result) {
  const map = { 1: '通过', 2: '驳回', 3: '转交' }
  return map[result] || '未知'
}

function loadTableData() {
  loading.value = true
  const params = { page: queryParams.page, size: queryParams.size }
  if (queryParams.businessType) params.businessType = queryParams.businessType
  if (queryParams.status !== null && queryParams.status !== '') params.status = queryParams.status
  if (queryParams.dateRange && queryParams.dateRange.length === 2) {
    params.startDate = queryParams.dateRange[0]
    params.endDate = queryParams.dateRange[1]
  }
  getDoneList(params).then(res => {
    if (res.code === 200) {
      tableData.value = res.data.records
      total.value = res.data.total
    }
  }).finally(() => { loading.value = false })
}

function handleQuery() {
  queryParams.page = 1
  loadTableData()
}

function resetQuery() {
  queryParams.businessType = ''
  queryParams.status = null
  queryParams.dateRange = null
  handleQuery()
}

function handlePagination({ page, limit }) {
  queryParams.page = page
  queryParams.size = limit
  loadTableData()
}

function handleRowClick(row) {
  detailData.value = row
  detailVisible.value = true
}

onMounted(() => {
  loadTableData()
})
</script>

<style scoped>
.done-container {
  padding: 0;
}
</style>
