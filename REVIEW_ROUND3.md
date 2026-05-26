# 工程项目管理系统 - 第三轮审查报告

> **日期:** 2026-05-25
> **状态:** 安全漏洞已修复，SQL 已补全，日志/审计已完善
> **本轮重点:** 剩余 Bug 清理 + 核心业务模块功能需求详细规格

---

# 一、前两轮修复确认

| 问题 | 状态 |
|------|------|
| application.yml 硬编码密码/JWT | ✓ 已环境变量化 |
| User.java password @JsonProperty(WRITE_ONLY) | ✓ |
| SQL 缺失 10 张表 + org_id 列 | ✓ |
| MyMetaObjectHandler createBy/updateBy 自动填充 | ✓ |
| LogAspect.java @Log 切面实现 | ✓ |
| LoginRateLimiter 登录限流 | ✓ 新增 |
| Purchase reject 调用 rejectPurchaseOrder | ✓ |

---

# 二、仍存在 Bug

### B1. DocumentApprovalController.recall 空记录时仍重置文档状态
**文件:** `DocumentApprovalController.java` lines 101-102
**问题:** `resetDocStatus()` 在 `if (record != null)` 块外部无条件调用。当无待审批记录时(record=null)，也把文档状态重置为 0(草稿)。已审批通过的文档会因此被错误回退
**修复:** 把 `resetDocStatus(docType, docId)` 移到 `if (record != null)` 块内部

### B2. ApprovalFlowController.delete(flow) 缺 @Transactional
**文件:** `ApprovalFlowController.java` — `delete()` 方法
**修复:** 添加 `@Transactional`

### B3. WorkScheduleController 缺 @Transactional
**文件:** `WorkScheduleController.java` — `batchSave()` 和 `generateAttendance()` 方法
**修复:** 添加 `@Transactional`

### B4. 仍无 @EnableMethodSecurity / @PreAuthorize
**文件:** `SecurityConfig.java`
**问题:** 登录限流已加，但权限标识(perms)仍未被强制检查。任意登录用户可访问所有 API
**修复:** 添加 `@EnableMethodSecurity`，关键接口加 `@PreAuthorize`

### B5. LoginRateLimiter 使用 ConcurrentHashMap
**文件:** `LoginRateLimiter.java`
**问题:** 同 CaptchaManager，多实例部署时限流不共享
**修复:** 迁移至 Redis(后续多实例部署时处理)

### B6. Expense 更新/删除不调整 Project.actualCost
**文件:** `ExpenseController.java`
**修复:** update 时计算差额，delete 时减去对应金额

### B7. 20 个 Controller 仍直接注入 Mapper
**问题:** Controller 层直接操作数据库，绕过 Service 事务和校验


# 三、核心业务模块功能需求（详细规格）

> 对比标准: T/XJBX 0016—2025、T/CASMES 2025、金蝶/致远/鲁班/华腾产品矩阵
> 当前项目已有: 项目/人员/物资/合同/财务/巡检/审批 7 个模块
> 行业标准要求: 至少 12 个模块(缺 5 个核心模块)


## 模块一: 进度管理（最重要，工程项目管理核心）

### 为什么需要
工程项目管理的"三控"之首就是进度控制。没有进度管理，项目就是一张静态名片，无法跟踪执行状态、无法预警延期。WBS 任务分解是 PMBOK 的标准实践，甘特图是项目经理的日常工具。

### 新增数据表

**biz_wbs_task — WBS 任务分解表**
```sql
CREATE TABLE `biz_wbs_task` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `project_id` BIGINT NOT NULL,
  `phase_id` BIGINT DEFAULT NULL COMMENT '关联阶段',
  `parent_id` BIGINT DEFAULT 0 COMMENT '父任务ID，0=顶级',
  `task_name` VARCHAR(255) NOT NULL,
  `task_code` VARCHAR(64) DEFAULT NULL,
  `planned_start_date` DATE DEFAULT NULL,
  `planned_end_date` DATE DEFAULT NULL,
  `actual_start_date` DATE DEFAULT NULL,
  `actual_end_date` DATE DEFAULT NULL,
  `planned_days` INT DEFAULT 0,
  `progress_pct` DECIMAL(5,2) DEFAULT 0,
  `weight` DECIMAL(5,2) DEFAULT 100 COMMENT '占父任务的权重',
  `dependencies` VARCHAR(500) DEFAULT NULL COMMENT '前置任务ID(逗号分隔)',
  `assignee_id` BIGINT DEFAULT NULL COMMENT '负责人',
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

**biz_milestone — 里程碑表**
```sql
CREATE TABLE `biz_milestone` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `project_id` BIGINT NOT NULL,
  `name` VARCHAR(255) NOT NULL,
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

### 后端新增文件
```
entity/biz/WbsTask.java
entity/biz/Milestone.java
mapper/WbsTaskMapper.java
mapper/MilestoneMapper.java
service/WbsTaskService.java
service/MilestoneService.java
service/impl/WbsTaskServiceImpl.java
service/impl/MilestoneServiceImpl.java
controller/WbsTaskController.java
controller/MilestoneController.java
```

### 后端 API
```
GET    /api/biz/wbs/list/{projectId}         — 获取项目 WBS 任务(树形嵌套)
POST   /api/biz/wbs/task                     — 创建任务
PUT    /api/biz/wbs/task                     — 更新任务(含进度汇报)
DELETE /api/biz/wbs/task/{id}                — 删除(有子任务则拒绝)
PUT    /api/biz/wbs/task/progress/{id}       — 单独汇报进度
GET    /api/biz/wbs/gantt/{projectId}        — 获取甘特图数据
GET    /api/biz/wbs/progress/{projectId}     — 进度汇总(加权完成率)

GET    /api/biz/milestone/list/{projectId}   — 里程碑列表
POST   /api/biz/milestone                    — 创建
PUT    /api/biz/milestone                    — 更新
DELETE /api/biz/milestone/{id}               — 删除
```

### 业务规则
1. 父任务进度 = Σ(子任务.progress_pct × 子任务.weight) / Σ(子任务.weight)
2. 超过 planned_end 日期且 status ≠ 2 → 自动标记 status=4(延期)
3. 里程碑超过 planned_date 3 天未完成 → 向项目经理推送通知
4. 依赖任务未完成时不允许开始后续任务

### 前端页面
1. **WBS 任务管理页** (`views/project/wbs/index.vue`)
   - 左侧: 树形表格(el-tree-table)，显示任务名称、负责人、日期、进度条
   - 支持拖拽调整层级和排序
   - 工具栏: 新增子任务、编辑、删除、汇报进度
2. **甘特图页** (`views/project/gantt/index.vue`)
   - 使用 echarts 自定义甘特图或 gantt-elastic 组件
   - X 轴=日期，Y 轴=任务列表(按层级缩进)
   - 横道颜色: 计划=蓝色、实际=绿色、延期=红色
   - 里程碑显示为菱形标记
   - 依赖关系显示为连线箭头
3. **Dashboard 集成**
   - 进度卡片: 项目总完成率(环形图)
   - 延期任务列表(红色高亮)


## 模块二: 风险管理（安全管控必需）

### 为什么需要
施工企业安全管理规范要求建立双重预防机制(风险分级管控+隐患排查治理)。当前项目已有隐患排查(safety_issue + rectification)，但缺少前置的风险识别和评估环节。

### 新增数据表

**biz_risk_register — 风险登记册**
```sql
CREATE TABLE `biz_risk_register` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `project_id` BIGINT NOT NULL,
  `risk_no` VARCHAR(64) DEFAULT NULL COMMENT '风险编号',
  `risk_title` VARCHAR(255) NOT NULL,
  `risk_category` VARCHAR(50) DEFAULT NULL COMMENT '质量/安全/进度/成本/技术/合同/环境',
  `risk_description` TEXT DEFAULT NULL,
  `probability` INT DEFAULT NULL COMMENT '概率1-5',
  `impact` INT DEFAULT NULL COMMENT '影响1-5',
  `risk_level` VARCHAR(10) DEFAULT NULL COMMENT '高/中/低(自动计算)',
  `mitigation_plan` TEXT DEFAULT NULL COMMENT '预防措施',
  `contingency_plan` TEXT DEFAULT NULL COMMENT '应急预案',
  `owner_id` BIGINT DEFAULT NULL COMMENT '责任人',
  `owner_name` VARCHAR(64) DEFAULT NULL,
  `identified_by_id` BIGINT DEFAULT NULL COMMENT '识别者',
  `identified_by_name` VARCHAR(64) DEFAULT NULL,
  `identified_date` DATE DEFAULT NULL,
  `due_date` DATE DEFAULT NULL COMMENT '应处理日期',
  `resolved_date` DATE DEFAULT NULL,
  `status` INT DEFAULT 0 COMMENT '0=已识别 1=评估中 2=处理中 3=已关闭',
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

### 业务规则
- risk_level 自动计算: probability × impact ≥ 15 → "高", ≥ 8 → "中", 其他 → "低"
- 高风险项需 24h 内指定处理人，逾期未处理 → 向项目经理告警
- dashboard 集成: 风险矩阵热力图(5×5)、高风险项数量

### 后端 API
```
GET    /api/biz/risk/list            — 分页查询(projectId/category/level/status)
GET    /api/biz/risk/{id}            — 详情
POST   /api/biz/risk                 — 创建(自动计算level)
PUT    /api/biz/risk                 — 更新
PUT    /api/biz/risk/close/{id}      — 关闭风险
GET    /api/biz/risk/matrix/{projectId} — 评估矩阵数据(5×5热力图)
GET    /api/biz/risk/stats           — 风险统计(高/中/低数量)
```

### 前端页面
1. **风险登记册** (`views/risk/index.vue`) — 列表 + 弹窗表单(概率/影响用滑块)
2. **风险评估矩阵** — 5×5 热力图，颜色深度=该格风险数量
3. **Dashboard 集成** — 风险统计卡片


## 模块三: 变更管理（成本控制关键）

### 为什么需要
工程变更是成本超支的首要原因。建设方/设计方/施工方各方都可能在施工过程中提出变更。缺少变更管理，预算与实际成本永远对不上。

### 新增数据表

**biz_change_order — 变更单**
```sql
CREATE TABLE `biz_change_order` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `project_id` BIGINT NOT NULL,
  `change_no` VARCHAR(64) DEFAULT NULL COMMENT '变更编号',
  `change_type` VARCHAR(50) DEFAULT NULL COMMENT '设计变更/现场签证/技术核定/其他',
  `change_reason` TEXT DEFAULT NULL,
  `change_content` TEXT DEFAULT NULL,
  `original_amount` DECIMAL(18,2) DEFAULT 0,
  `change_amount` DECIMAL(18,2) DEFAULT 0 COMMENT '变更金额(正增负减)',
  `affect_days` INT DEFAULT 0 COMMENT '影响工期天数',
  `attachment_urls` TEXT DEFAULT NULL,
  `applicant_id` BIGINT DEFAULT NULL,
  `applicant_name` VARCHAR(64) DEFAULT NULL,
  `apply_date` DATE DEFAULT NULL,
  `approval_flow_id` BIGINT DEFAULT NULL COMMENT '关联审批流',
  `status` INT DEFAULT 0 COMMENT '0=草稿 1=审批中 2=已批准 3=已驳回 4=已执行',
  `executed_date` DATE DEFAULT NULL,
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

### 业务规则
- 变更批准后自动更新 Project.budgetAmount
- 与审批流(ApprovalFlow)集成
- 变更台账: 按项目统计累计变更金额、次数

### 后端 API
```
GET    /api/biz/change/list            — 分页(projectId/type/status)
GET    /api/biz/change/{id}            — 详情
POST   /api/biz/change                 — 创建
PUT    /api/biz/change                 — 更新
DELETE /api/biz/change/{id}            — 删除草稿
POST   /api/biz/change/submit/{id}     — 提交审批
GET    /api/biz/change/stats/{projectId} — 变更统计
```

### 前端页面
1. **变更单管理** (`views/change/index.vue`) — 列表 + 表单(含影响分析)
2. **Dashboard 集成** — 本月变更金额统计


## 模块四: 设备管理（施工现场必备）

### 新增数据表

**biz_equipment**
```sql
CREATE TABLE `biz_equipment` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `project_id` BIGINT DEFAULT NULL,
  `equipment_name` VARCHAR(255) NOT NULL,
  `equipment_code` VARCHAR(64) DEFAULT NULL,
  `category` VARCHAR(50) DEFAULT NULL COMMENT '塔吊/升降机/挖掘机/装载机/起重机/搅拌机/其他',
  `brand_model` VARCHAR(255) DEFAULT NULL,
  `owner_type` VARCHAR(20) DEFAULT NULL COMMENT '自有/租赁',
  `supplier_id` BIGINT DEFAULT NULL,
  `certificate_no` VARCHAR(100) DEFAULT NULL COMMENT '特种设备证书编号',
  `certificate_expiry` DATE DEFAULT NULL,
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

### 业务规则
- 证书到期前 30 天 → Dashboard 提醒

### 后端 API
```
GET    /api/biz/equipment/list             — 分页(projectId/category/status)
POST/PUT/DELETE /api/biz/equipment/...     — CRUD
GET    /api/biz/equipment/expiring-certificates — 证书即将过期设备
```

### 前端页面
1. **设备台账** (`views/equipment/index.vue`) — 列表 + 编辑弹窗


## 模块五: 文档管理

### 新增数据表

**biz_document**
```sql
CREATE TABLE `biz_document` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `project_id` BIGINT NOT NULL,
  `doc_name` VARCHAR(255) NOT NULL,
  `doc_code` VARCHAR(64) DEFAULT NULL COMMENT '文档编码(如QD-20240501-V1)',
  `doc_category` VARCHAR(50) DEFAULT NULL COMMENT '施工图纸/技术规范/合同文件/会议纪要/其他',
  `current_version` INT DEFAULT 1,
  `file_path` VARCHAR(500) DEFAULT NULL,
  `file_size` BIGINT DEFAULT 0,
  `upload_by_id` BIGINT DEFAULT NULL,
  `upload_by_name` VARCHAR(64) DEFAULT NULL,
  `status` INT DEFAULT 0 COMMENT '0=正常 1=已归档',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT DEFAULT 0,
  UNIQUE KEY `uk_doc_code` (`doc_code`),
  INDEX `idx_project_id` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文档管理';
```

**biz_document_version**
```sql
CREATE TABLE `biz_document_version` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `document_id` BIGINT NOT NULL,
  `version_no` INT NOT NULL,
  `file_path` VARCHAR(500) DEFAULT NULL,
  `file_size` BIGINT DEFAULT 0,
  `change_description` VARCHAR(500) DEFAULT NULL,
  `upload_by_id` BIGINT DEFAULT NULL,
  `upload_date` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX `idx_document_id` (`document_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文档版本';
```

### 前端页面
1. **文档库** (`views/document/index.vue`) — 左侧分类树 + 右侧文档列表 + 上传/下载/版本查看


# 四、实施路线图

## Step 1 — 剩余 Bug 清理
- B1: DocumentApprovalController.recall 空指针修复
- B2: ApprovalFlowController.delete 加 @Transactional
- B3: WorkScheduleController 加 @Transactional
- B6: Expense update/delete 金额调整

## Step 2 — 进度管理模块（最高优先级）
- 创建 biz_wbs_task + biz_milestone 表(SQL)
- 创建后端全栈(Entity/Mapper/Service/Controller)
- 创建前端 WBS 任务管理页 + 甘特图页
- Dashboard 集成进度卡片

## Step 3 — 风险管理模块
- 创建 biz_risk_register 表
- 创建后端全栈(含风险等级自动计算)
- 创建前端风险登记册 + 评估矩阵
- Dashboard 集成风险卡片

## Step 4 — 变更管理模块
- 创建 biz_change_order 表
- 创建后端全栈(含审批流集成)
- 创建前端变更单管理页

## Step 5 — 设备管理模块
- 创建 biz_equipment 表
- 创建后端全栈(含证书过期提醒)
- 创建前端设备台账页

## Step 6 — 文档管理模块
- 创建 biz_document + biz_document_version 表
- 创建后端全栈(含版本控制)
- 创建前端文档库页

---

# 五、统计

| 类别 | 数量 |
|------|------|
| 剩余 Bug | 7 |
| 缺失业务模块 | 5 个核心模块 |
| 新增数据表 | 7 张 |
| 新增后端文件(预估) | ~45 个 |
| 新增前端页面(预估) | ~8 个 |

**最优先实施的 3 个模块:**
1. 进度管理 — 工程管理"三控"之首，没有进度就没有项目控制
2. 风险管理 — 安全管控合规要求，与现有安全检查形成闭环
3. 变更管理 — 成本控制的源头，变更是超预算的第一原因
