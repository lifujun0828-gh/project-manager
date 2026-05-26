# 光伏/储能工程项目管理系统 — 实施指南

> **已创建基础:** SQL(58张表)、Entity(17新)、Mapper(17)、Service(34)、Controller(17)、API模块(7)、WBS页面(1)
> **本指南:** 供 OpenCode AI 完成剩余前端页面和系统集成

---

## 一、已创建的文件清单

### 数据库 SQL
- `backend/sql/init.sql` — 新增 17 张业务表(从 biz_project_approval 到 biz_work_ticket)

### Java Entity (17个)
| 目录 | 文件 | 表名 |
|------|------|------|
| entity/project/ | ProjectApproval, GridConnection, StationArea, WbsTask, Milestone | biz_project_approval, biz_grid_connection, biz_station_area, biz_wbs_task, biz_milestone |
| entity/design/ | DesignDrawing, TechnicalSpec | biz_design_drawing, biz_technical_spec |
| entity/procurement/ | Bidding, EquipmentInspection, ComponentRegister | biz_bidding, biz_equipment_inspection, biz_component_register |
| entity/construction/ | ConstructionLog | biz_construction_log |
| entity/grid/ | GridTest | biz_grid_test |
| entity/quality/ | QualityAcceptance | biz_quality_acceptance |
| entity/risk/ | RiskRegister | biz_risk_register |
| entity/change/ | ChangeOrder | biz_change_order |
| entity/ops/ | DeviceMonitor, WorkTicket | biz_device_monitor, biz_work_ticket |

### Mapper (17个)
- `mapper/` — 每个 Entity 对应一个 `{Entity}Mapper.java` (extends BaseMapper)

### Service (34个)
- `service/` — 17个 Interface (extends IService)
- `service/impl/` — 17个 ServiceImpl (extends ServiceImpl)

### Controller (17个)
- `controller/` — 每个模块一个 REST Controller，含 list/getById/save/update/delete 5个端点

### 前端 API 模块 (7个)
| 文件 | 模块 | 端点前缀 |
|------|------|---------|
| `api/projectExtended.js` | ProjectApproval, GridConnection, StationArea, WbsTask, Milestone, ConstructionLog | /biz/project-approval, /biz/grid-connection, /biz/station-area, /biz/wbs-task, /biz/milestone, /biz/construction-log |
| `api/design.js` | DesignDrawing, TechnicalSpec | /biz/design-drawing, /biz/technical-spec |
| `api/procurement.js` | Bidding, EquipmentInspection, ComponentRegister | /biz/bidding, /biz/equipment-inspection, /biz/component-register |
| `api/gridTest.js` | GridTest | /biz/grid-test |
| `api/quality.js` | QualityAcceptance | /biz/quality-acceptance |
| `api/riskChange.js` | RiskRegister, ChangeOrder | /biz/risk-register, /biz/change-order |
| `api/ops.js` | DeviceMonitor, WorkTicket | /biz/device-monitor, /biz/work-ticket |

### 前端页面 (1个模板)
- `views/project/wbs.vue` — WBS 任务树形管理页(含搜索/树表/增删改/进度汇报)

---

## 二、待创建的前端页面 (16个)

> 每个页面遵循 wbs.vue 的模式: `<script setup>` + Element Plus + 搜索栏 + 数据表格(分页) + 新增/编辑弹窗 + 删除确认

### 2.1 项目前期开发 (2个页面)

**1. views/project/approval.vue** — 项目立项/审批证照
- 搜索: projectId 选择器、审批类型下拉
- 表格: 审批类型(字典标签)、批复文号、批复日期、到期日期、批复机关、状态、附件
- 弹窗: approvalType(select:发改委备案/环评批复/土地预审/电网接入意见/水保方案)、approvalNo、approvalDate、expiryDate、issuingAuthority、status、attachmentUrls
- 导入API: import { listProjectApproval, getProjectApproval, saveProjectApproval, updateProjectApproval, deleteProjectApproval } from '@/api/projectExtended'
- 过期高亮: expiryDate < today 且 status != 1 → 红色

**2. views/project/grid.vue** — 电网接入管理
- 搜索: projectId、接入方式(select)
- 表格: 接入方式、电压等级、接入变电站、接入容量(MW)、电网公司、接入协议日期、计划并网日期、状态(进度条)
- 弹窗: connectionType、voltageLevel、substationName、accessCapacity、gridCompany、accessAgreementDate、gridConnectionDate、status(0=未申请 1=已受理 2=方案批复 3=协议签订 4=已并网)
- 导入API: from '@/api/projectExtended' (GridConnection)

### 2.2 站区管理 (1个页面)

**3. views/project/stationArea.vue** — 站区/方阵管理
- 搜索: projectId、areaType
- 表格: 站区名称、编号、类型、装机容量(MWp)、组件数、逆变器数、支架类型、占地面积(亩)、施工状态(进度条)、计划/实际日期
- 弹窗: areaName、areaCode、areaType(光伏方阵/升压站/储能区/办公区/进场道路)、totalCapacity、panelCount、inverterCount、bracketType、landArea、constructionStatus(0-6七步)、plannedStart/End、actualStart/End
- 导入API: from '@/api/projectExtended' (StationArea)

### 2.3 设计管理 (2个页面)

**4. views/design/drawing.vue** — 设计图纸管理
- 搜索: projectId、drawingType、status
- 表格: 图纸编号、名称、类型(总图/电气/结构/土建/暖通)、版本号、状态(设计中/待审核/已批准/已作废)、设计日期、审核日期、附件
- 弹窗: drawingNo、drawingName、drawingType、versionNo、designerId、reviewerId、designDate、reviewDate、filePath、status
- 导入API: from '@/api/design' (DesignDrawing)

**5. views/design/spec.vue** — 技术规范书
- 搜索: projectId、equipmentType
- 表格: 规范编号、名称、设备类型(组件/逆变器/支架/箱变/储能电池/PCS/BMS/EMS/电缆)、编制日期、批准日期、状态
- 弹窗: specNo、specName、equipmentType(select含上述选项)、specContent(富文本)、preparedById、approvedById、status
- 导入API: from '@/api/design' (TechnicalSpec)

### 2.4 采购招标 (3个页面)

**6. views/procurement/bidding.vue** — 招投标管理
- 搜索: projectId、bidType、bidStatus
- 表格: 招标编号、名称、类型(设备采购/施工总包/勘测设计/监理服务)、招标控制价、开标日期、中标单位、中标金额、状态(准备中→公告期→开标→评标→定标→合同签订)
- 弹窗: bidNo、bidName、bidType、bidScope、bidAmount、openDate、closeDate、bidStatus、winnerBidder、contractAmount
- 导入API: from '@/api/procurement' (Bidding)

**7. views/procurement/equipmentInspection.vue** — 设备监造/出厂验收
- 搜索: projectId、equipmentType、inspectionResult
- 表格: 设备类型、批次号、采购单号、供应商、制造商、数量、检验日期、检验结果(待检/合格/不合格/让步接收)、检验报告
- 弹窗: equipmentType、batchNo、orderNo、supplierId、manufacturer、quantity、inspectionDate、inspectorId、inspectionResult、inspectionReport、attachmentUrls
- 导入API: from '@/api/procurement' (EquipmentInspection)

**8. views/procurement/component.vue** — 设备台账
- 搜索: projectId、stationAreaId、componentType、status、serialNo
- 表格: 序列号、条码、设备类型、品牌型号、额定功率(W)、生产日期、进场日期、安装位置(方阵-支架-行-列)、状态(在途/已进场/已安装/已并网)、二维码
- 弹窗: componentType、brand、model、serialNo、barcode、ratedPower、productionDate、arrivalDate、warehouseId、storageLocation、installationDate、installPosition、status、qrCode
- 状态流转按钮: 已进场→标记已安装、已安装→标记已并网
- 导入API: from '@/api/procurement' (ComponentRegister)

### 2.5 施工管理 (2个页面)

**9. views/project/gantt.vue** — 甘特图(基于 echarts)
- 导入: listWbsTask, listMilestone from '@/api/projectExtended'
- 页面布局: 顶部项目选择器 + 甘特图区域
- 甘特图: 使用 echarts 自定义图表
  - X轴 = 日期时间轴
  - Y轴 = 任务名称列表(树形缩进)
  - 横道: 计划日期(蓝色)、实际日期(绿色，叠加在计划上)
  - 里程碑: 菱形标记(红色=延期、绿色=完成)
  - 今天线: 红色竖虚线
- 双击横道可编辑任务
- 项目选择器切换时重新加载

**10. views/project/constructionLog.vue** — 施工日志
- 搜索: projectId、stationAreaId、logDate(日期范围)
- 表格: 日期、天气、温度、施工人数、机械台数、工作内容(缩略)、记录人
- 弹窗(大): logDate、weather、temperature、workerCount、equipmentCount、workContent(大文本)、materialUsed、safetyIncident、qualityIssue、nextDayPlan
- 导入API: from '@/api/projectExtended' (ConstructionLog)

### 2.6 并网验收 (2个页面)

**11. views/grid/test.vue** — 并网测试/涉网试验
- 搜索: projectId、testType、testResult
- 表格: 试验名称、类型(并网检测/涉网试验/性能测试/电能质量/AGC/AVC/一次调频/低电压穿越)、试验标准、计划/实际日期、试验单位、结果(待测/测试中/合格/不合格)
- 弹窗: testName、testType、testStandard、plannedDate、actualDate、testOrganization、testResult、testReport、attachmentUrls、responsibleId
- 导入API: from '@/api/gridTest' (GridTest)

**12. views/quality/acceptance.vue** — 质检验收
- 搜索: projectId、acceptanceType、acceptanceResult
- 表格: 验收类型(分项/分部/单位/竣工)、验收项目、标准、计划/实际日期、结果(待验/合格/不合格需整改)、整改期限、验收单位
- 弹窗: acceptanceType、acceptanceItem、acceptanceStandard、plannedDate、actualDate、acceptanceResult、rectificationDeadline、acceptanceOrg、inspectorNames、attachmentUrls
- 导入API: from '@/api/quality' (QualityAcceptance)

### 2.7 风险与变更 (2个页面)

**13. views/risk/register.vue** — 风险登记册
- 搜索: projectId、riskCategory、riskLevel
- 表格: 风险编号、标题、类别(技术/进度/成本/安全/政策/环境/供应链)、概率×影响=等级(红/黄/绿)、责任人、识别日期、应处理日期、状态(已识别→评估中→处理中→已关闭)
- 弹窗: riskTitle、riskCategory、riskDescription、probability(1-5 slider)、impact(1-5 slider)、riskLevel(自动计算)、mitigationPlan、contingencyPlan、ownerId、dueDate
- riskLevel 前端计算: probability * impact >= 15 → '高', >= 8 → '中', < 8 → '低'
- 导入API: from '@/api/riskChange' (RiskRegister)

**14. views/change/order.vue** — 变更管理
- 搜索: projectId、changeType、status
- 表格: 变更编号、类型(设计变更/现场签证/合同变更/范围变更)、变更内容(缩略)、原金额、变更金额(红色=增加/绿色=减少)、影响工期(天)、申请人、状态(草稿→审批中→已批准→已驳回→已执行)
- 弹窗: changeNo、changeType、changeReason、changeContent、originalAmount、changeAmount、affectDays、applicantId、applyDate、attachmentUrls
- 提交审批按钮: 创建 ApprovalRecord(复用现有审批流)
- 导入API: from '@/api/riskChange' (ChangeOrder)

### 2.8 运维 (2个页面)

**15. views/ops/monitor.vue** — 设备监控
- 搜索: projectId、componentId、status、monitorTime(时间范围)
- 表格: 监控时间、直流电压(V)、直流电流(A)、交流电压(V)、交流电流(A)、有功功率(kW)、无功功率(kVar)、功率因数、温度(°C)、状态(正常/告警/故障/离线)
- 状态颜色: 0=绿 1=橙 2=红 3=灰
- 导出按钮: CSV/Excel 导出运行数据
- 导入API: from '@/api/ops' (DeviceMonitor)

**16. views/ops/ticket.vue** — 运维工单
- 搜索: projectId、ticketType、priority、status、assigneeId
- 表格: 工单号、类型(故障维修/定期巡检/预防性维护/技改/组件清洗)、优先级(紧急🔴/高🟠/中🟡/低🟢)、描述(缩略)、创建人、指派给、创建时间、状态(待派发→处理中→已完成→已关闭)
- 弹窗: ticketType、priority、description、faultType、assigneeId、plannedStart/End、resolution、partsUsed、attachmentUrls
- 状态流转: 待派发→派发→处理中→标记完成→关闭
- 导入API: from '@/api/ops' (WorkTicket)

---

## 三、路由配置

在 `frontend/src/router/index.js` 中动态添加(或在菜单管理后台配置):

```javascript
// 前期开发
{ path: '/project/approval', component: () => import('@/views/project/approval.vue'), meta: { title: '项目审批' } },
{ path: '/project/grid', component: () => import('@/views/project/grid.vue'), meta: { title: '电网接入' } },
// 站区管理
{ path: '/project/station-area', component: () => import('@/views/project/stationArea.vue'), meta: { title: '站区管理' } },
// 进度管理
{ path: '/project/wbs', component: () => import('@/views/project/wbs.vue'), meta: { title: 'WBS任务' } },
{ path: '/project/gantt', component: () => import('@/views/project/gantt.vue'), meta: { title: '甘特图' } },
// 设计管理
{ path: '/design/drawing', component: () => import('@/views/design/drawing.vue'), meta: { title: '设计图纸' } },
{ path: '/design/spec', component: () => import('@/views/design/spec.vue'), meta: { title: '技术规范书' } },
// 采购招标
{ path: '/procurement/bidding', component: () => import('@/views/procurement/bidding.vue'), meta: { title: '招投标管理' } },
{ path: '/procurement/inspection', component: () => import('@/views/procurement/equipmentInspection.vue'), meta: { title: '设备监造' } },
{ path: '/procurement/component', component: () => import('@/views/procurement/component.vue'), meta: { title: '设备台账' } },
// 施工管理
{ path: '/construction/log', component: () => import('@/views/project/constructionLog.vue'), meta: { title: '施工日志' } },
// 并网验收
{ path: '/grid/test', component: () => import('@/views/grid/test.vue'), meta: { title: '并网测试' } },
{ path: '/quality/acceptance', component: () => import('@/views/quality/acceptance.vue'), meta: { title: '质检验收' } },
// 风险变更
{ path: '/risk/register', component: () => import('@/views/risk/register.vue'), meta: { title: '风险登记册' } },
{ path: '/change/order', component: () => import('@/views/change/order.vue'), meta: { title: '变更管理' } },
// 运维
{ path: '/ops/monitor', component: () => import('@/views/ops/monitor.vue'), meta: { title: '设备监控' } },
{ path: '/ops/ticket', component: () => import('@/views/ops/ticket.vue'), meta: { title: '运维工单' } },
```

---

## 四、现有页面改造

### Dashboard 改造 (views/dashboard/index.vue)
在 stats 接口的基础上，新增卡片:
- 总装机容量(SUM biz_station_area.total_capacity)
- 在建项目数
- 已并网项目数
- 延期任务数(SELECT COUNT(*) FROM biz_wbs_task WHERE status=4)
- 高风险项数(SELECT COUNT(*) FROM biz_risk_register WHERE risk_level='高' AND status<3)

### 项目列表改造 (views/project/list/index.vue)
新增表格列:
- 项目类型: 集中式光伏/分布式光伏/储能电站/光储一体
- 装机容量: biz_station_area.total_capacity 汇总
- 并网日期: biz_grid_connection.grid_connection_date
- 施工进度: 百分比进度条(从 WBS 汇总计算)

### 合同管理改造
- 合同类型新增: EPC总包合同、设备采购合同、施工分包合同、设计合同、监理合同、运维合同

### 物资管理改造
- 材料分类新增: 光伏组件、逆变器、支架、电缆、储能电池、PCS、BMS、EMS、开关柜

### 审批流模板
- 新增审批流程: 开工报审、施工组织设计审批、并网申请审批、变更审批

---

## 五、验证清单

- [ ] `grep "CREATE TABLE" init.sql | wc -l` 返回 58
- [ ] `find backend/src -name "*.java" | wc -l` 返回 202+ =  ~253
- [ ] `find frontend/src/views -name "*.vue" | wc -l` 返回 53+16 = ~69
- [ ] `find frontend/src/api -name "*.js" | wc -l` 返回 ~20
- [ ] 后端编译: `cd backend && mvn compile -q`
- [ ] 前端编译: `cd frontend && npm run build`
- [ ] 创建一个"XX县100MW集中式光伏电站"测试项目，走通全流程

---

## 六、文件统计总览

| 层 | 本次新增 | 现有 | 合计 |
|----|---------|------|------|
| SQL表 | 17 | 41 | 58 |
| Entity | 17 | 42 | 59 |
| Mapper | 17 | 41 | 58 |
| Service接口 | 17 | 28 | 45 |
| ServiceImpl | 17 | 28 | 45 |
| Controller | 17 | 37 | 54 |
| 前端API模块 | 7 | 13 | 20 |
| Vue页面 | 1(模板) + 待建16 | 53 | ~70 |
| **总计** | **~127文件** | | |
