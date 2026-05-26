# 工程项目管理系统 - 第二轮审查报告

> **审查日期:** 2026-05-25
> **上轮修复状态:** 安全漏洞已修复 / SQL 缺失表已补全 / @Log AOP 已实现 / createBy 已填充
> **本轮重点:** 剩余代码问题 + 业务功能缺口补充

---

# 第一部分: 上轮修复确认 (已修复项)

以下问题在上轮审查中已被修复，本轮不再重复列出：
- SEC-1/SEC-2: application.yml 数据库密码和 JWT secret
- SEC-3: User.java password 字段 @JsonProperty(access=WRITE_ONLY) ✓
- SQL-1 ~ SQL-11: 10 张缺失表 + org_id 列 ✓
- ARCH-3: MyMetaObjectHandler createBy/updateBy 从 SecurityContextHolder 获取 ✓
- ARCH-4: LogAspect.java AOP 切面已实现 ✓

---

# 第二部分: 剩余待修复问题

## 剩余严重 Bug

### RB-1. 20 个 Controller 仍然直接注入 Mapper
以下 Controller 仍在绕过 Service 层直接使用 Mapper：
- `OrganizationController` — 直接用 OrganizationMapper
- `SupplierWarehouseController` — 直接用 SupplierMapper + WarehouseMapper
- `AccountSubjectController` — 直接用 AccountSubjectMapper
- `VoucherController` — 注入 8 个 Mapper
- `WorkScheduleController` — 直接用 WorkScheduleMapper + AttendanceMapper
- `ProjectPhaseController` — 直接用 ProjectPhaseMapper
- `DictController` — 直接用 DictDataMapper
- `UserController` — 注入 UserRoleMapper
- `WorkerController` — 注入 WorkerMapper + TeamMapper
- `RectificationController` — 注入 SafetyIssueMapper
- `SafetyIssueController` — 注入 InspectionMapper
- `ApprovalFlowController` — 注入 ApprovalNodeMapper
- `ApprovalRecordController` — 注入 ApprovalNodeMapper + UserRoleMapper
- `DocumentApprovalController` — 注入 4 个 Mapper + JdbcTemplate
- `BudgetController` — 注入 ProjectMapper
- `ExpenseController` — 注入 ProjectMapper
- `IncomeController` — 注入 ProjectMapper(未使用，死依赖)
- `InboundController` — 注入 MaterialMapper
- `OutboundController` — 注入 MaterialMapper
- `ProjectController` — 注入 mapper(部分)

**修复方案:** 为每个 Controller 中直接调用 Mapper 的方法创建对应的 Service 层方法，将 Mapper 注入移至 Service。

### RB-2. ApprovalFlowController.delete(flow) 仍缺 @Transactional
**文件:** `ApprovalFlowController.java`
**问题:** 删除审批流时先删 nodes 再删 flow，无事务保护

### RB-3. WorkScheduleController 仍缺 @Transactional
**文件:** `WorkScheduleController.java`
**问题:** batchSave 和 generateAttendance 无事务保护

### RB-4. DocumentApprovalController.recall 空指针风险
**文件:** `DocumentApprovalController.java`
**问题:** `record` 为 null 时仍调用 `resetDocStatus()`

### RB-5. ApprovalRecordServiceImpl 不防重复审批
**文件:** `ApprovalRecordServiceImpl.java` line 50
**问题:** 不检查当前 status，已审批/已驳回的仍可再次审批

### RB-6. Expense 更新/删除不调整 actualCost
**文件:** `ExpenseController.java`
**问题:** save 会增加 actualCost，但 update(改金额)和 delete 不会调整

## 剩余前端问题

### RFE-1. 拒绝采购单掉用 delete 而非 reject
**文件:** `frontend/src/views/material/purchase/index.vue` line 401
**修复:** `deletePurchaseOrder(row.id)` → `rejectPurchaseOrder(row.id, { comment: value })`

### RFE-2. 合同编辑调用列表接口
**文件:** `frontend/src/views/contract/list/index.vue` line 445
**修复:** `getContractList({ id: row.id })` → `getContract(row.id)`

### RFE-3. routesLoaded 登出未重置
**文件:** `frontend/src/permission.js`
**修复:** 在 userStore.logout() 中重置 `routesLoaded = false`

### RFE-4. Expense 重复审核按钮
**文件:** `frontend/src/views/finance/expense/index.vue` lines 74-75
**修复:** 合并两个审核按钮为单一入口

### RFE-5. 全局 CSS 覆盖表格布局
**文件:** `frontend/src/styles/index.css` lines 77-84
**修复:** 移除全局 .el-table .el-table__cell .cell 的 flex+center 覆盖

### RFE-6. 多个视图绕过 API 模块
**文件:** supplier, warehouse, subject, template, voucher, inbound, outbound, attendance 等视图
**修复:** 统一通过 `@/api/xxx` 模块调用

### RFE-7. 状态值类型不一致
**修复:** 统一使用数字枚举，通过 getDictLabel 显示中文

### RFE-8. 项目下拉框全量加载
**修复:** 改为 remote search 下拉框

### RFE-9. 审批视图 bizTypeOptions 未定义
**文件:** approval/done/index.vue, approval/my/index.vue
**修复:** 添加 ref 定义和 onMounted 加载


# 第三部分: 业务功能模块缺口

> 标准依据: T/XJBX 0016—2025《建筑工程项目管理系统框架与流程总体要求》、T/CASMES 2025《施工全周期信息化管理规范》

---

## 模块一: 进度管理 (优先级: 最高)

### 业务背景
工程项目管理的核心是进度控制。标准要求支持 WBS 任务分解、甘特图可视化、多级计划联动(总控→月→周)、关键路径计算、进度偏差超过 5% 自动预警。

### 当前缺失
项目仅有 `biz_project_phase` 简单阶段表，无任务分解、无甘特图、无进度跟踪。

### 需要新增

#### 1.1 数据库表

**biz_wbs_task** — WBS 任务分解表
```sql
CREATE TABLE `biz_wbs_task` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `project_id` BIGINT NOT NULL,
  `phase_id` BIGINT DEFAULT NULL,
  `parent_id` BIGINT DEFAULT 0,
  `task_name` VARCHAR(255) NOT NULL,
  `task_code` VARCHAR(64) DEFAULT NULL,
  `task_type` VARCHAR(20) DEFAULT NULL COMMENT 'task/milestone/summary',
  `planned_start_date` DATE DEFAULT NULL,
  `planned_end_date` DATE DEFAULT NULL,
  `actual_start_date` DATE DEFAULT NULL,
  `actual_end_date` DATE DEFAULT NULL,
  `planned_days` INT DEFAULT 0,
  `actual_days` INT DEFAULT 0,
  `progress_pct` DECIMAL(5,2) DEFAULT 0,
  `weight` DECIMAL(5,2) DEFAULT 100 COMMENT '权重(用于汇总进度)',
  `dependencies` TEXT DEFAULT NULL COMMENT '前置任务ID列表(JSON数组)',
  `assignee_id` BIGINT DEFAULT NULL,
  `assignee_name` VARCHAR(64) DEFAULT NULL,
  `status` INT DEFAULT 0 COMMENT '0=未开始 1=进行中 2=已完成 3=暂停 4=延期',
  `sort_order` INT DEFAULT 0,
  `remark` VARCHAR(500) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT DEFAULT 0,
  INDEX `idx_project_id` (`project_id`),
  INDEX `idx_phase_id` (`phase_id`),
  INDEX `idx_parent_id` (`parent_id`),
  INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='WBS任务分解';
```

**biz_milestone** — 里程碑表
```sql
CREATE TABLE `biz_milestone` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `project_id` BIGINT NOT NULL,
  `milestone_name` VARCHAR(255) NOT NULL,
  `milestone_code` VARCHAR(64) DEFAULT NULL,
  `planned_date` DATE NOT NULL,
  `actual_date` DATE DEFAULT NULL,
  `description` VARCHAR(500) DEFAULT NULL,
  `status` INT DEFAULT 0 COMMENT '0=待完成 1=已完成 2=已延期',
  `sort_order` INT DEFAULT 0,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT DEFAULT 0,
  INDEX `idx_project_id` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目里程碑';
```

#### 1.2 后端 API
- `GET /api/biz/wbs/tasks/{projectId}` — 获取项目的 WBS 任务树(含子任务嵌套)
- `POST /api/biz/wbs/task` — 创建任务
- `PUT /api/biz/wbs/task` — 更新任务(含进度汇报)
- `DELETE /api/biz/wbs/task/{id}` — 删除任务(有子任务的禁止删除)
- `PUT /api/biz/wbs/task/progress/{id}` — 单独汇报进度
- `GET /api/biz/wbs/gantt/{projectId}` — 获取甘特图数据(任务列表+时间范围)
- `GET /api/biz/wbs/milestones/{projectId}` — 获取里程碑列表
- `POST /api/biz/wbs/milestone` — 创建里程碑
- `PUT /api/biz/wbs/milestone` — 更新里程碑
- `DELETE /api/biz/wbs/milestone/{id}` — 删除里程碑
- `GET /api/biz/wbs/progress-summary/{projectId}` — 进度汇总(加权完成百分比)

#### 1.3 前端页面
- **WBS 任务管理页** — 左侧树形结构(可拖拽调整层级)，右侧任务详情面板
- **甘特图页** — 使用 echarts 或 gantt-elastic 库，展示任务横道图+依赖连线+里程碑菱形标记+进度百分比
- **进度汇报弹窗** — 更新任务实际开始/结束日期和完成百分比
- **进度预警** — 在甘特图上红色标记延期任务(actual_end > planned_end 或当前日期 > planned_end 且未完成)

#### 1.4 业务规则
- 父任务进度 = Σ(子任务进度 × 子任务权重) / Σ(子任务权重)
- 项目总进度 = 各阶段的加权进度汇总
- 超过 planned_end 未完成 → 自动标记 status=4(延期)，在 Dashboard 的 overdue 统计中体现
- 里程碑延期超过 3 天 → 向项目经理发送通知


## 模块二: 风险管理 (优先级: 高)

### 业务背景
施工企业标准要求建立风险登记册、进行评估(概率×影响)、自动计算风险等级、逐级告警、形成处理闭环。

### 需要新增

#### 2.1 数据库表

**biz_risk_register** — 风险登记册
```sql
CREATE TABLE `biz_risk_register` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `project_id` BIGINT NOT NULL,
  `risk_no` VARCHAR(64) DEFAULT NULL,
  `risk_title` VARCHAR(255) NOT NULL,
  `risk_category` VARCHAR(50) DEFAULT NULL COMMENT '质量/安全/进度/成本/技术/合同/环境/其他',
  `risk_description` TEXT DEFAULT NULL,
  `probability` INT DEFAULT NULL COMMENT '发生概率 1-5',
  `impact` INT DEFAULT NULL COMMENT '影响程度 1-5',
  `risk_level` VARCHAR(10) DEFAULT NULL COMMENT '高/中/低(自动计算)',
  `risk_trigger` VARCHAR(255) DEFAULT NULL COMMENT '触发条件',
  `impact_description` TEXT DEFAULT NULL COMMENT '影响描述',
  `mitigation_plan` TEXT DEFAULT NULL COMMENT '预防措施',
  `contingency_plan` TEXT DEFAULT NULL COMMENT '应急措施',
  `owner_id` BIGINT DEFAULT NULL COMMENT '责任人ID',
  `owner_name` VARCHAR(64) DEFAULT NULL,
  `identified_by_id` BIGINT DEFAULT NULL COMMENT '识别者ID',
  `identified_by_name` VARCHAR(64) DEFAULT NULL,
  `identified_date` DATE DEFAULT NULL,
  `due_date` DATE DEFAULT NULL COMMENT '应处理日期',
  `resolved_date` DATE DEFAULT NULL COMMENT '实际处理日期',
  `status` INT DEFAULT 0 COMMENT '0=已识别 1=评估中 2=处理中 3=已关闭 4=已发生',
  `close_reason` VARCHAR(500) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT DEFAULT 0,
  INDEX `idx_project_id` (`project_id`),
  INDEX `idx_status` (`status`),
  INDEX `idx_risk_level` (`risk_level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='风险登记册';
```

**biz_risk_alert** — 风险预警记录
```sql
CREATE TABLE `biz_risk_alert` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `risk_id` BIGINT NOT NULL,
  `alert_level` VARCHAR(10) DEFAULT NULL,
  `alert_message` VARCHAR(500) DEFAULT NULL,
  `alert_time` DATETIME DEFAULT NULL,
  `acknowledged_by` BIGINT DEFAULT NULL,
  `acknowledged_time` DATETIME DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX `idx_risk_id` (`risk_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='风险预警记录';
```

#### 2.2 业务规则
- 风险等级自动计算: probability × impact ≥ 15 → 高, ≥ 8 → 中, 其他 → 低
- 高风险需在 24h 内指定处理人，逾期未处理 → 逐级告警(项目经理→项目总监)
- status=1 超过 due_date 未关闭 → 每天生成一条 alert 记录
- 已关闭(status=3)的风险可归档到知识库

#### 2.3 后端 API
- `GET /api/biz/risk/list` — 分页查询风险列表(支持 projectId/category/level/status 筛选)
- `GET /api/biz/risk/{id}` — 获取风险详情
- `POST /api/biz/risk` — 创建风险(自动计算 level)
- `PUT /api/biz/risk` — 更新风险
- `PUT /api/biz/risk/close/{id}` — 关闭风险
- `PUT /api/biz/risk/evaluate/{id}` — 风险评估
- `GET /api/biz/risk/matrix/{projectId}` — 风险评估矩阵数据(用于热力图)
- `GET /api/biz/risk/alerts` — 待处理预警列表

#### 2.4 前端页面
- **风险登记册列表页** — 支持筛选，风险等级用红/黄/绿色标签
- **风险登记/编辑弹窗** — 表单含概率/影响评分滑块
- **风险评估矩阵(热力图)** — 5×5 矩阵，单元格颜色深度表示风险数量
- **风险预警卡片** — Dashboard 上展示高风险和逾期未处理的风险数量


## 模块三: 变更管理 (优先级: 高)

### 业务背景
工程项目中设计变更、现场签证是成本超支的主因。标准要求变更申请→影响分析→审批→台账全流程管理。

### 需要新增

#### 3.1 数据库表

**biz_change_order** — 变更单
```sql
CREATE TABLE `biz_change_order` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `project_id` BIGINT NOT NULL,
  `change_no` VARCHAR(64) DEFAULT NULL,
  `change_type` VARCHAR(50) DEFAULT NULL COMMENT '设计变更/现场签证/技术核定/其他',
  `change_reason` TEXT DEFAULT NULL,
  `change_content` TEXT DEFAULT NULL,
  `original_amount` DECIMAL(18,2) DEFAULT 0 COMMENT '原金额',
  `change_amount` DECIMAL(18,2) DEFAULT 0 COMMENT '变更金额(正=增加/负=减少)',
  `impact_schedule_days` INT DEFAULT 0 COMMENT '影响工期天数',
  `impact_description` TEXT DEFAULT NULL,
  `attachment_urls` TEXT DEFAULT NULL,
  `applicant_id` BIGINT DEFAULT NULL,
  `applicant_name` VARCHAR(64) DEFAULT NULL,
  `apply_date` DATE DEFAULT NULL,
  `approval_flow_id` BIGINT DEFAULT NULL,
  `status` INT DEFAULT 0 COMMENT '0=草稿 1=审批中 2=已批准 3=已驳回 4=已执行',
  `executed_date` DATE DEFAULT NULL,
  `executed_by_id` BIGINT DEFAULT NULL,
  `remark` VARCHAR(500) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT DEFAULT 0,
  UNIQUE KEY `uk_change_no` (`change_no`),
  INDEX `idx_project_id` (`project_id`),
  INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='变更单';
```

#### 3.2 业务规则
- 变更批准后自动更新 Project 的 budget_amount 和 contract_amount
- 变更影响分析: 预估对工期的影响天数 + 对成本的影响金额
- 变更台账: 可按项目统计累计变更金额、变更次数
- 与现有审批工作流(ApprovalFlow)集成

#### 3.3 后端 API
- `GET /api/biz/change/list` — 分页查询(支持 projectId/type/status 筛选)
- `GET /api/biz/change/{id}` — 详情
- `POST /api/biz/change` — 创建变更单
- `PUT /api/biz/change` — 更新
- `DELETE /api/biz/change/{id}` — 删除草稿
- `POST /api/biz/change/submit/{id}` — 提交审批(创建 ApprovalRecord)
- `GET /api/biz/change/stats/{projectId}` — 变更统计

#### 3.4 前端页面
- **变更单列表页** — 支持按项目/类型/状态筛选
- **变更申请/编辑弹窗** — 关联项目、填写影响分析
- **变更审批流程** — 复用现有审批组件
- **变更统计卡片** — 在 Dashboard 上显示累计变更金额


## 模块四: 设备管理 (优先级: 中)

### 业务背景
施工企业需要管理自有和租赁设备的台账、维护保养、台班记录。特种设备证书到期需自动提醒。

### 需要新增

#### 4.1 数据库表

**biz_equipment** — 设备台账
```sql
CREATE TABLE `biz_equipment` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `project_id` BIGINT DEFAULT NULL,
  `equipment_name` VARCHAR(255) NOT NULL,
  `equipment_code` VARCHAR(64) DEFAULT NULL,
  `category` VARCHAR(50) DEFAULT NULL COMMENT '塔吊/施工电梯/搅拌机/挖掘机/装载机/起重机/其他',
  `brand_model` VARCHAR(255) DEFAULT NULL,
  `owner_type` VARCHAR(20) DEFAULT NULL COMMENT '自有/租赁',
  `supplier_id` BIGINT DEFAULT NULL,
  `specifications` VARCHAR(500) DEFAULT NULL,
  `certificate_no` VARCHAR(100) DEFAULT NULL COMMENT '特种设备证书编号',
  `certificate_expiry` DATE DEFAULT NULL COMMENT '证书到期日',
  `purchase_date` DATE DEFAULT NULL,
  `purchase_price` DECIMAL(18,2) DEFAULT NULL,
  `lease_start_date` DATE DEFAULT NULL,
  `lease_end_date` DATE DEFAULT NULL,
  `lease_fee` DECIMAL(18,2) DEFAULT NULL COMMENT '日租金',
  `status` INT DEFAULT 0 COMMENT '0=闲置 1=使用中 2=维修中 3=已报废',
  `remark` VARCHAR(500) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT DEFAULT 0,
  UNIQUE KEY `uk_equipment_code` (`equipment_code`),
  INDEX `idx_project_id` (`project_id`),
  INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备台账';
```

**biz_equipment_maintenance** — 维保记录
```sql
CREATE TABLE `biz_equipment_maintenance` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `equipment_id` BIGINT NOT NULL,
  `maintenance_type` VARCHAR(50) DEFAULT NULL COMMENT '日常保养/定期检修/故障维修/大修',
  `planned_date` DATE DEFAULT NULL,
  `actual_date` DATE DEFAULT NULL,
  `cost` DECIMAL(18,2) DEFAULT 0,
  `description` VARCHAR(500) DEFAULT NULL,
  `operator_id` BIGINT DEFAULT NULL,
  `operator_name` VARCHAR(64) DEFAULT NULL,
  `status` INT DEFAULT 0 COMMENT '0=计划中 1=已完成',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT DEFAULT 0,
  INDEX `idx_equipment_id` (`equipment_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备维保记录';
```

**biz_equipment_usage** — 台班记录
```sql
CREATE TABLE `biz_equipment_usage` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `equipment_id` BIGINT NOT NULL,
  `project_id` BIGINT DEFAULT NULL,
  `usage_date` DATE NOT NULL,
  `work_hours` DECIMAL(5,1) DEFAULT 0 COMMENT '工时(小时)',
  `work_content` VARCHAR(500) DEFAULT NULL,
  `operator_id` BIGINT DEFAULT NULL,
  `operator_name` VARCHAR(64) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT DEFAULT 0,
  INDEX `idx_equipment_id` (`equipment_id`),
  INDEX `idx_project_id` (`project_id`),
  INDEX `idx_usage_date` (`usage_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备台班记录';
```

#### 4.2 业务规则
- 证书到期前 30 天 → 向设备管理员发提醒
- 设备维保计划超期未执行 → 标记为 overdue

#### 4.3 后端 API
- 设备 CRUD: `GET/POST/PUT/DELETE /api/biz/equipment/...`
- 维保记录 CRUD + 按设备查询
- 台班记录 CRUD + 按月汇总(用于租赁费用结算)
- `GET /api/biz/equipment/expiring-certificates` — 证书即将过期的设备

#### 4.4 前端页面
- **设备台账列表页** — 支持按类别/状态/项目筛选
- **设备详情页** — 含维保记录+台班记录选项卡
- **维保提醒** — Dashboard 上显示即将到期的维保/证书


## 模块五: 文档管理 (优先级: 中)

### 5.1 数据库表
- `biz_document` — 文档主表(项目ID, 文档名, 编码, 分类, 当前版本号, 状态...)
- `biz_document_version` — 版本记录(文档ID, 版本号, 文件路径, 修改说明...)

### 5.2 前端页面
- 文档库页面(按分类树+项目筛选)
- 文档上传+版本管理(上传新版本自动创建版本记录)
- 文档预览/下载

## 模块六: 报表管理 (优先级: 低)

### 6.1 数据库表
- `biz_report_template` — 报表模板(日报/周报/月报/专项报告)
- `biz_report_record` — 报表生成记录

### 6.2 业务规则
- 日报: 当日人员出勤+设备使用+材料消耗+安全事件
- 周报: 本周进度完成率+下周计划+风险项+变更单
- 月报: 月度成本汇总(预算vs实际)+进度偏差+质量安全统计

## 模块七: 移动端功能增强 (优先级: 低)

- 移动端巡检拍照(关联项目+位置+时间水印)
- 移动端审批(待办列表+审批操作)
- 移动端考勤(打卡+定位验证)


# 第四部分: 实施路线图

## Step 1 — 剩余 Bug 修复 (预计 2-3 轮)
1. RB-4: DocumentApprovalController recall 空指针
2. RB-2/RB-3: 补 @Transactional
3. RB-5: 审批防重复
4. RB-6: Expense 金额一致性
5. RFE-1/RFE-2: 前端 API 修复

## Step 2 — 前端质量提升 (预计 2-3 轮)
6. RFE-3 ~ RFE-9: 前端 7 项修复

## Step 3 — 进度管理模块 (预计 3-4 轮)
7. 创建 biz_wbs_task / biz_milestone 表
8. 创建后端 Entity/Mapper/Service/Controller
9. 创建前端 WBS 任务管理 + 甘特图页面
10. 进度预警 + Dashboard 集成

## Step 4 — 风险管理模块 (预计 2-3 轮)
11. 创建 biz_risk_register / biz_risk_alert 表
12. 创建后端 API + 风险评估矩阵
13. 创建前端风险登记册 + 热力图

## Step 5 — 变更管理模块 (预计 2-3 轮)
14. 创建 biz_change_order 表
15. 创建后端 API + 与审批流集成
16. 创建前端变更单管理页面

## Step 6 — 设备管理模块 (预计 2-3 轮)
17. 创建 3 张设备相关表
18. 创建后端 API + 证书过期提醒
19. 创建前端设备管理页面

## Step 7 — 文档/报表/移动端 (按需实施)

---

# 统计总览

| 类别 | 数量 |
|------|------|
| 剩余 Bug | 6 |
| 前端问题 | 9 |
| 缺失业务模块 | 7 |
| 新增数据库表 | 14 张 |
| 新增后端类 | ~60 个文件 |
| 新增前端页面 | ~10 个页面 |
