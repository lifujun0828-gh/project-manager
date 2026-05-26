<template>
  <div class="todo-container">
    <el-card shadow="never">
      <div class="table-operations">
        <el-button type="primary" size="small" @click="loadTableData">刷新</el-button>
        <span class="pending-count" v-if="total > 0">共 {{ total }} 条待审批</span>
      </div>

      <el-table v-loading="loading" :data="tableData" row-key="id">
        <el-table-column prop="title" label="审批标题" min-width="160" show-overflow-tooltip />
        <el-table-column prop="applicantName" label="申请人" width="100" />
        <el-table-column prop="applyDate" label="申请日期" width="120" />
        <el-table-column prop="businessType" label="业务类型" width="100">
          <template #default="{ row }">
            <el-tag :type="businessTypeTag(row.businessType)" size="small">{{ businessTypeLabel(row.businessType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="flowName" label="流程名称" min-width="120" show-overflow-tooltip />
        <el-table-column prop="content" label="申请内容" min-width="180" show-overflow-tooltip>
          <template #default="{ row }">
            {{ row.content ? row.content.substring(0, 30) + (row.content.length > 30 ? '...' : '') : '' }}
          </template>
        </el-table-column>
        <el-table-column label="进度" width="130" align="center">
          <template #default="{ row }">
            <span v-if="row.totalNodes">{{ row.currentNode || 0 }}/{{ row.totalNodes }} 节点</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default>
            <el-tag type="warning" size="small">审批中</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="120" show-overflow-tooltip />
        <el-table-column label="操作" width="220" fixed="right" align="center">
          <template #default="{ row }"><el-button link type="success" size="small" @click="handleApprove(row)">通过</el-button>
            <el-button link type="danger" size="small" @click="handleReject(row)">驳回</el-button>
            <el-button link type="primary" size="small" @click="handleDetail(row)">查看</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="!loading && tableData.length === 0" description="暂无待审批事项" :image-size="80" />

      <Pagination
        :total="total"
        :page="queryParams.page"
        :limit="queryParams.size"
        @pagination="handlePagination"
      />
    </el-card>

    <el-dialog v-model="detailVisible" title="申请详情" width="700px" :close-on-click-modal="false">
      <el-descriptions :column="2" border size="small">
        <el-descriptions-item label="审批标题">{{ detailData.title }}</el-descriptions-item>
        <el-descriptions-item label="申请人">{{ detailData.applicantName }}</el-descriptions-item>
        <el-descriptions-item label="申请日期">{{ detailData.applyDate }}</el-descriptions-item>
        <el-descriptions-item label="业务类型">
          <el-tag :type="businessTypeTag(detailData.businessType)" size="small">{{ businessTypeLabel(detailData.businessType) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="流程名称">{{ detailData.flowName }}</el-descriptions-item>
        <el-descriptions-item label="节点名称">{{ detailData.nodeName }}</el-descriptions-item>
        <el-descriptions-item label="申请部门">{{ detailData.deptName }}</el-descriptions-item>
        <el-descriptions-item label="紧急程度">{{ detailData.urgency || '普通' }}</el-descriptions-item>
        <el-descriptions-item label="申请内容" :span="2">{{ detailData.content }}</el-descriptions-item>
        <el-descriptions-item v-if="detailData.remark" label="备注" :span="2">{{ detailData.remark }}</el-descriptions-item>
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
import { ElMessage, ElMessageBox } from 'element-plus'
import Pagination from '@/components/Pagination.vue'
import { getTodoList, approveApproval } from '@/api/approval'

const loading = ref(false)
const approving = ref(false)
const detailVisible = ref(false)
const tableData = ref([])
const total = ref(0)
const detailData = ref({})

const queryParams = reactive({
  page: 1,
  size: 10
})

function businessTypeTag(type) {
  const map = { 'project': 'primary', 'contract': 'warning', 'purchase': 'success', 'expense': 'danger', 'income': 'warning', 'inbound': '', 'outbound': 'info', 'contract_payment': 'danger' }
  return map[type] || 'info'
}

function businessTypeLabel(type) {
  const map = { 'project': '项目立项', 'contract': '合同审批', 'purchase': '采购订单', 'expense': '费用支出', 'income': '收入确认', 'inbound': '入库', 'outbound': '出库', 'contract_payment': '合同付款' }
  return map[type] || type || ''
}

function loadTableData() {
  loading.value = true
  getTodoList({ page: queryParams.page, size: queryParams.size }).then(res => {
    if (res.code === 200) {
      tableData.value = res.data.records
      total.value = res.data.total
    }
  }).finally(() => { loading.value = false })
}

function handlePagination({ page, limit }) {
  queryParams.page = page
  queryParams.size = limit
  loadTableData()
}

function handleApprove(row) {
  ElMessageBox.prompt('请输入审批意见', '通过审批', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputType: 'textarea',
    inputPlaceholder: '请输入审批意见（选填）'
  }).then(({ value }) => {
    approving.value = true
    approveApproval(row.id, { result: 1, comment: value || '' }).then(res => {
      if (res.code === 200) {
        ElMessage.success('审批通过')
        loadTableData()
      }
    }).finally(() => { approving.value = false })
  }).catch(() => {})
}

function handleReject(row) {
  ElMessageBox.prompt('请输入驳回原因', '驳回审批', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputType: 'textarea',
    inputPlaceholder: '请输入驳回原因（必填）',
    inputValidator: (value) => {
      if (!value || !value.trim()) return '驳回原因不能为空'
      return true
    }
  }).then(({ value }) => {
    approving.value = true
    approveApproval(row.id, { result: 2, comment: value }).then(res => {
      if (res.code === 200) {
        ElMessage.success('已驳回')
        loadTableData()
      }
    }).finally(() => { approving.value = false })
  }).catch(() => {})
}

function handleDetail(row) {
  detailData.value = row
  detailVisible.value = true
}

onMounted(() => {
  loadTableData()
})
</script>

<style scoped>
.todo-container {
  padding: 0;
}
.table-operations {
  margin-bottom: 12px;
  display: flex;
  align-items: center;
  gap: 12px;
}
.pending-count {
  font-size: 13px;
  color: #909399;
}
</style>
