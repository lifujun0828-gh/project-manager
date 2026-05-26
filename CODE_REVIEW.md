# 工程项目管理系统 - 完整代码审查与功能需求报告

> **审查日期:** 2026-05-25
> **项目:** 海泰新能源工程项目管理系统
> **技术栈:** Spring Boot 3.2 + Vue 3 + Element Plus + MyBatis-Plus + MySQL + Redis
> **审查范围:** 42 个 Entity、37 个 Controller、28 个 ServiceImpl、68 个前端 View 文件、SQL schema

---

# 第一部分: 安全漏洞 (CRITICAL)

## SEC-1. 数据库密码硬编码
**文件:** `backend/src/main/resources/application.yml` line 11
**当前:** `password: 1234qwer` (root 用户)
**修复:** 改为 `${DB_PASSWORD}`，通过环境变量注入

## SEC-2. JWT 密钥硬编码且可预测
**文件:** `backend/src/main/resources/application.yml` line 40
**当前:** `secret: cHJvamVjdC1tYW5hZ2VyLXNlY3JldC1rZXktZm9yLWp3dC10b2tlbi1nZW5lcmF0aW9uLTIwMjQ=` (Base64 解码后为 `project-manager-secret-key-for-jwt-token-generation-2024`)
**修复:** 改用 `${JWT_SECRET}` 环境变量，生成至少 256 位随机密钥

## SEC-3. User 实体 password 字段未添加写保护
**文件:** `backend/src/main/java/com/projectmanager/entity/sys/User.java`
**行号:** `private String password` 字段声明
**问题:** 没有 `@JsonProperty(access = JsonProperty.Access.WRITE_ONLY)`，密码哈希在 API 响应中泄露到前端
**修复:** 在 password 字段上添加 `@JsonProperty(access = JsonProperty.Access.WRITE_ONLY)` 注解

## SEC-4. 文件下载存在路径穿越漏洞
**文件:** `backend/src/main/java/com/projectmanager/controller/FileController.java` lines 53-64
**问题:** 文件名来自 URL 路径参数，`Paths.get(uploadPath).resolve(filename).normalize()` 后未验证结果是否仍在 uploadPath 内。攻击者可通过 `../../etc/passwd` 读取任意文件
**修复:** normalize() 后添加 `if (!resolvedPath.toAbsolutePath().startsWith(uploadPath.toAbsolutePath())) throw new SecurityException()`

## SEC-5. 文件上传无类型/大小校验
**文件:** `backend/src/main/java/com/projectmanager/controller/FileController.java` lines 34-49
**问题:** 接受任意文件类型，最大 100MB，无 MIME/扩展名白名单
**修复:** 添加扩展名白名单 (如 .jpg .png .pdf .docx .xlsx)，校验 MIME 类型，限制单文件大小

## SEC-6. CORS 配置过于宽松
**文件:** `backend/src/main/java/com/projectmanager/config/WebMvcConfig.java` lines 23-28
**问题:** `allowedOriginPatterns("*")` 配合 `allowCredentials(true)` 允许任意来源携带凭证
**修复:** 将 `allowedOriginPatterns` 限制为具体的域名列表

## SEC-7. 登录接口无限流保护
**文件:** `backend/src/main/java/com/projectmanager/controller/AuthController.java` lines 43-73
**问题:** `/api/auth/login` 无任何限流或账户锁定机制，可被暴力破解
**修复:** 使用 Redis 实现滑动窗口限流，连续失败 N 次后锁定账户

## SEC-8. 无授权控制 — 菜单权限标识未使用
**文件:** `backend/src/main/java/com/projectmanager/config/SecurityConfig.java`
**问题:** SecurityConfig 只做了认证(是否登录)，没有权限检查。Menu 表的 `perms` 字段已存储权限标识但从未被 `@PreAuthorize` 使用。任何登录用户可以访问任意 API 端点
**修复:** 添加 `@EnableMethodSecurity` 注解，为关键 Controller 方法添加 `@PreAuthorize("hasAuthority('xxx:xxx')")`


# 第二部分: 数据完整性 Bug (CRITICAL)

## BUG-1. MaterialServiceImpl 入库/出库不持久化交易记录
**文件:** `backend/src/main/java/com/projectmanager/service/impl/MaterialServiceImpl.java`
**问题:** `inbound()` 和 `outbound()` 方法更新了 `currentStock` 字段，但**没有将 Inbound/Outbound 记录插入数据库**。`inboundMapper` 和 `outboundMapper` 已注入但从未调用。库存变动的审计追踪完全缺失
**修复:** 在 updateStock 后添加 `inboundMapper.insert(inbound)` / `outboundMapper.insert(outbound)` 或在 Controller 层确保调用

## BUG-2. Expense 更新/删除不调整 Project.actualCost
**文件:** `backend/src/main/java/com/projectmanager/controller/ExpenseController.java`
**问题:** `save()` 方法会将 expense 金额累加到 project.actualCost，但 `update()` 和 `delete()` 方法**不会**调整金额。修改或删除费用后 actualCost 永久偏离真实值
**修复:** update 时计算差额并调整，delete 时从 actualCost 中减去金额

## BUG-3. Income 不更新 Project 任何字段 — 与 Expense 不对称
**文件:** `backend/src/main/java/com/projectmanager/controller/IncomeController.java`
**问题:** ExpenseController.save 会更新 project.actualCost，但 IncomeController.save 不更新任何 Project 字段。收入完全不参与项目财务核算
**修复:** 在 Project 实体中添加 `actualIncome` 字段，并在 IncomeController.save 时更新

## BUG-4. DocumentApprovalController.recall 可回退已审批通过的文档
**文件:** `backend/src/main/java/com/projectmanager/controller/DocumentApprovalController.java`
**问题:** `recall()` 在 `record == null` 时仍然调用 `resetDocStatus()`，将文档状态无条件重置为 0(草稿)。已审批通过的文档或从未提交的文档会被错误地回退状态
**修复:** 当 record 为 null 时不执行 resetDocStatus

## BUG-5. ApprovalFlowController.delete(flow) 缺少 @Transactional
**文件:** `backend/src/main/java/com/projectmanager/controller/ApprovalFlowController.java`
**问题:** 删除审批流时先删除 nodes 再删除 flow，但方法未标注 @Transactional。如果 flow 删除失败，nodes 已删除无法回滚
**修复:** 添加 @Transactional 注解

## BUG-6. WorkScheduleController 批量操作缺少事务
**文件:** `backend/src/main/java/com/projectmanager/controller/WorkScheduleController.java`
**问题:** `batchSave` 逐个 insert 且无 @Transactional，任何一个失败前面的已提交。`generateAttendance` 存在竞态条件（check-then-act）
**修复:** 添加 @Transactional，使用 saveBatch 替代循环 insert

## BUG-7. ApprovalRecordServiceImpl 允许重复审批
**文件:** `backend/src/main/java/com/projectmanager/service/impl/ApprovalRecordServiceImpl.java` line 50
**问题:** `approve()` 不检查当前状态，已审批(状态=1)或已驳回(状态=2)的记录可被再次审批
**修复:** 在 approve 开头检查 `record.getStatus() != 0` 则抛出异常

## BUG-8. 库存更新存在并发问题
**文件:** `backend/src/main/java/com/projectmanager/service/impl/MaterialServiceImpl.java`
**问题:** 先读取 currentStock，修改后再写回，无乐观锁 `@Version`。并发入库/出库操作可能丢失更新(lost update)
**修复:** 使用 SQL `UPDATE SET stock = stock + ?` 或添加 @Version 字段

## BUG-9. 按角色分配审批人时返回随机用户
**文件:** `backend/src/main/java/com/projectmanager/mapper/UserRoleMapper.java` line 20
**问题:** `selectUserIdByRoleId` 使用 `LIMIT 1` 返回任意用户。当多个用户同角色时，审批可能分配给错误的人
**修复:** 返回所有符合条件的用户列表，让业务层选择

## BUG-10. SafetyIssue 通用 update 可绕过状态机
**文件:** `backend/src/main/java/com/projectmanager/controller/SafetyIssueController.java`
**问题:** `update()` (PUT) 允许客户端直接修改 status 字段，完全绕过 `close()` 端点中的状态转换逻辑(关闭 issue 时需同步处理关联 inspection 的状态)
**修复:** update 不应该允许修改 status 字段，只能通过专门的状态变更接口


# 第三部分: 架构与代码质量问题 (HIGH)

## ARCH-1. 5 个 Controller 完全无 Service 层
以下 Controller 仅注入 Mapper 直接操作数据库：
- `ProjectPhaseController` → 只用 `ProjectPhaseMapper`
- `OrganizationController` → 只用 `OrganizationMapper`
- `SupplierWarehouseController` → 只用 `SupplierMapper` + `WarehouseMapper`
- `AccountSubjectController` → 只用 `AccountSubjectMapper`
- `VoucherController` → 注入 8 个 Mapper + 包含复杂的生成逻辑(巨型 switch)
- `WorkScheduleController` → 只用 `WorkScheduleMapper` + `AttendanceMapper`

**修复:** 为每个创建对应的 Service 类，将业务逻辑从 Controller 迁移到 Service

## ARCH-2. 17 个 ServiceImpl 为空壳类
**文件:** NoticeServiceImpl, LoginLogServiceImpl, OperationLogServiceImpl, ProjectAttachmentServiceImpl, TeamServiceImpl, WorkerServiceImpl, AttendanceServiceImpl, MaterialCategoryServiceImpl, PurchaseOrderServiceImpl, InboundServiceImpl, OutboundServiceImpl, ContractServiceImpl, ContractPaymentServiceImpl, BudgetServiceImpl, ExpenseServiceImpl, IncomeServiceImpl, InspectionServiceImpl, SafetyIssueServiceImpl, RectificationServiceImpl, ApprovalFlowServiceImpl
**问题:** 完全依赖 MyBatis-Plus ServiceImpl 基类的默认实现，无任何自定义逻辑。同时 ServiceImpl 的 save/update/remove 方法**默认不带 @Transactional**
**修复:** 至少为需要事务保护的方法添加 @Transactional

## ARCH-3. createBy/updateBy 从不自动填充
**文件:** `backend/src/main/java/com/projectmanager/service/handler/MyMetaObjectHandler.java`
**问题:** 只填充了 createTime 和 updateTime。所有实体的 createBy/updateBy 字段标了 `@TableField(fill = FieldFill.INSERT/INSERT_UPDATE)` 但始终为 null。数据库中跟踪"谁创建/修改了记录"完全失效
**修复:** 从 SecurityContextHolder.getContext().getAuthentication() 获取当前用户 ID 并填充

## ARCH-4. @Log 切面注解不存在 — 操作日志完全无效
**文件:** `backend/src/main/java/com/projectmanager/common/annotation/Log.java`
**问题:** @Log 注解在多处 Controller 上使用，但没有拦截该注解的 AOP 切面实现。操作日志(sys_operation_log)从未被自动写入。是一个空注解
**修复:** 创建 `LogAspect.java`，使用 @Aspect + @Around("@annotation(log)") 拦截，提取请求参数/响应/IP/耗时并写入 sys_operation_log

## ARCH-5. VoucherController 业务逻辑在 Controller 层
**文件:** `backend/src/main/java/com/projectmanager/controller/VoucherController.java` lines 62-125
**问题:** `generate()` 方法包含 100+ 行的业务逻辑(生成凭证号、根据业务类型查询单据、构建分录)，全在 Controller 中。调用方无法复用
**修复:** 创建 VoucherService/VoucherServiceImpl，将 generate 逻辑迁移到 Service

## ARCH-6. 无 @Valid 请求体校验
**问题:** 37 个 Controller 中仅 AuthController.login 使用了 @Valid。所有其他 POST/PUT 端点直接接受未校验的请求体，可在数据库层面抛出异常而非在 API 层面友好拒绝
**修复:** 为 DTO 和 Entity 添加 Bean Validation 注解(@NotBlank, @NotNull, @Size, @Min, @Max)，并在 Controller 参数上添加 @Valid

## ARCH-7. SQL 脚本缺失 10 张表
**文件:** `backend/sql/init.sql`
**问题:** 以下 Java Entity 存在但对应用表名在 init.sql 中没有 CREATE TABLE：
- `sys_organization` — Organization.java
- `biz_project_phase` — ProjectPhase.java
- `biz_work_schedule` — WorkSchedule.java
- `biz_supplier` — Supplier.java
- `biz_warehouse` — Warehouse.java
- `biz_voucher` — Voucher.java
- `biz_voucher_entry` — VoucherEntry.java
- `biz_voucher_template` — VoucherTemplate.java
- `biz_account_subject` — AccountSubject.java
- `biz_approval_node` — ApprovalNode.java

此外 `sys_user` 表缺少 `org_id` 列，与 User.java 定义的字段不匹配

**修复:** 在 init.sql 中补全以上 10 张表的 CREATE TABLE 语句 + 补全 sys_user.org_id 列

## ARCH-8. 分页参数无限制
**问题:** 所有分页接口的 page 和 size 参数无 @Max/@Min 校验，传入 size=1000000 可制造性能事故
**修复:** 为 DTO 的 page 添加 @Min(1)，size 添加 @Min(1) @Max(100)


# 第四部分: 前端问题 (HIGH/MEDIUM)

## FE-1. 拒绝采购单错误调用 delete 而非 reject
**文件:** `frontend/src/views/material/purchase/index.vue` line 401
**当前:** `deletePurchaseOrder(row.id)` (硬删除)
**修复:** 改为 `rejectPurchaseOrder(row.id, { comment: value })`

## FE-2. 合同编辑错误调用列表接口
**文件:** `frontend/src/views/contract/list/index.vue` line 445
**当前:** `getContractList({ id: row.id })` (分页列表 API)
**修复:** 改为 `getContract(row.id)` (详情 API)

## FE-3. 路由标记未在登出时重置
**文件:** `frontend/src/permission.js` line 9
**问题:** `routesLoaded` 设为 true 后从不重置。用户 A 登出、用户 B 登录(无页面刷新)时，用户 B 会看到用户 A 的菜单和权限
**修复:** 在 `userStore.logout()` 中重置 `routesLoaded = false`

## FE-4. Expense 页面存在两个不同的审核按钮
**文件:** `frontend/src/views/finance/expense/index.vue` lines 74-75
**问题:** 操作列有两个"审核"按钮，分别调用 `handleAudit()` 和 `handleApprove()`，使用不同的 API 端点
**修复:** 移除一个，统一审核逻辑

## FE-5. 多处 View 绕过 API 模块直接使用 request()
**文件:** supplier, warehouse, subject, template, voucher, inbound, outbound, attendance 等视图
**问题:** 直接 `request({ url: '/xxx' })` 而非通过 `import { xxx } from '@/api/xxx'`，URL 分散难以维护
**修复:** 在对应的 API 模块文件中添加缺失的导出函数，视图改为通过 API 模块调用

## FE-6. 全局 CSS 覆盖 Element Plus 表格布局
**文件:** `frontend/src/styles/index.css` lines 77-84
**问题:** 全局 `.el-table .el-table__cell .cell { display: flex; justify-content: center; }` 导致金额列右对齐失效，text-overflow: ellipsis 失效
**修复:** 移除全局覆盖，改为在需要居中列上使用 scoped class

## FE-7. 状态值类型不一致(数字 vs 字符串)
**文件:** contract, expense, purchase, inbound, outbound 等多个视图
**问题:** 有的用 `status === 0`，有的用 `status === '待审核'`，还有混合 `row.status !== 0 && row.status !== '草稿'`。类型不一致导致条件判断失效
**修复:** 统一使用数字枚举，通过 getDictLabel(status, 'xxx_status') 显示中文

## FE-8. 项目下拉框全量加载 size=999
**文件:** 十几个视图中的 listProject 调用
**问题:** 几乎所有带项目选择器的页面都调用 `listProject({ page: 1, size: 999 })`，项目多时不扩展
**修复:** 改为 Element Plus 的 remote-method 搜索下拉框

## FE-9. Form 数据 Object.assign 拷贝多余字段
**文件:** supplier, warehouse, subject, voucher 等视图的 handleEdit
**问题:** `Object.assign(form, { ...row })` 拷贝了 createTime/updateTime/createBy 等内部字段，提交时可能发送多余/错误的数据
**修复:** 只拷贝表单需要的字段

## FE-10. Dashboard 图表 API 用动态 import 重复加载
**文件:** `frontend/src/views/dashboard/index.vue` lines 252-257
**问题:** 已经顶部 import 的 `@/api/dashboard` 模块又用 `import()` 动态加载
**修复:** 在顶部 import 所有需要的函数，直接调用

## FE-11. 审批视图 bizTypeOptions 未定义
**文件:** `frontend/src/views/approval/done/index.vue` line 6, `frontend/src/views/approval/my/index.vue` line 7
**问题:** 模板中使用 `bizTypeOptions` 但 script 中未定义该响应式变量
**修复:** 添加 `const bizTypeOptions = ref([])`，onMounted 时调用 getDictOptions 加载

## FE-12. 科目新增子级时复制父级 subjectCode
**文件:** `frontend/src/views/finance/subject/index.vue` line 40
**问题:** 新增子科目时 `subjectCode: row.subjectCode` 复制父级编码，导致提交时编码重复错误
**修复:** 子级 subjectCode 设为空字符串


# 第五部分: 业务功能缺失评估

> 对比标准: T/XJBX 0016—2025 建筑工程项目管理系统标准、金蝶/致远互联/鲁班软件/华腾等主流产品功能矩阵

## 已具备的功能模块
| 模块 | 完成度 | 备注 |
|------|--------|------|
| 项目基本信息管理 | 80% | 缺少阶段(WBS)分解 |
| 人员/班组/考勤管理 | 70% | 缺排班关联、资质证书 |
| 物资/库存管理 | 60% | 入库/出库记录不持久化(BUG) |
| 合同/付款管理 | 60% | 缺电子签章、履约跟踪 |
| 财务/预算/收支 | 50% | 收支不对称、凭证生成不完整 |
| 巡检/安全隐患/整改 | 70% | 缺分级预警、知识库 |
| 审批工作流 | 50% | 多节点基本可用，但分配机制有问题 |
| 系统管理(RBAC) | 70% | 权限标识未使用 |

## 缺失的必要功能模块

### 缺-1. 进度管理模块 (优先级: 高)
**标准要求:** WBS 工作分解、甘特图展示、多级计划联动(总控→月→周)、关键路径计算、进度偏差预警(>5%)
**当前状态:** 仅有 biz_project_phase 简单阶段表，无 WBS、无甘特图数据模型、无偏差预警
**需要新增:**
- 表: `biz_wbs_task` (id, project_id, parent_id, phase_id, task_name, planned_start, planned_end, actual_start, actual_end, progress_pct, weight, dependencies, assignee_id, status...)
- 表: `biz_milestone` (id, project_id, name, planned_date, actual_date, status...)
- 后端: WbsTaskService/Controller、MilestoneService/Controller
- 前端: 甘特图页面(可使用 echarts 或 gantt-elastic)

### 缺-2. 风险管理模块 (优先级: 高)
**标准要求:** 风险登记册、评估矩阵(概率×影响)、风险等级自动计算、逐级告警、风险处理闭环、历史风险知识库
**当前状态:** 完全缺失
**需要新增:**
- 表: `biz_risk_register` (id, project_id, risk_title, risk_category, probability, impact, risk_level, status, identified_by_id, identified_date, mitigation_plan, contingency_plan, owner_id, due_date, resolved_date...)
- 表: `biz_risk_alert` (id, risk_id, alert_level, alert_message, alert_time, acknowledged_by, acknowledged_time...)
- 后端: RiskService/Controller、风险等级自动计算、Dashboard 风险卡片
- 前端: 风险登记页面、风险矩阵图(热力图)

### 缺-3. 变更管理模块 (优先级: 高)
**标准要求:** 设计变更单、变更影响分析(成本/进度/资源)、变更审批流程、变更台账、签证管理
**当前状态:** 完全缺失
**需要新增:**
- 表: `biz_change_order` (id, project_id, change_no, change_type, change_reason, original_amount, change_amount, impact_on_schedule, impact_on_cost, applicant_id, status, approval_flow_id...)
- 后端: ChangeOrderService/Controller、变更审批流程集成
- 前端: 变更申请/审批/查询页面

### 缺-4. 设备管理模块 (优先级: 中)
**标准要求:** 设备台账、租赁/自有管理、维修保养计划/记录、台班记录、特种设备证书到期提醒、二维码标识
**当前状态:** 完全缺失
**需要新增:**
- 表: `biz_equipment` (id, project_id, equipment_name, equipment_code, category, brand_model, owner_type[自有/租赁], supplier_id, purchase_date, specifications, certificate_no, certificate_expiry, status...)
- 表: `biz_equipment_maintenance` (id, equipment_id, maintenance_type, planned_date, actual_date, cost, description, operator_id...)
- 表: `biz_equipment_usage` (id, equipment_id, project_id, usage_date, work_hours, operator_id...)
- 后端: EquipmentService/Controller、证书过期自动提醒
- 前端: 设备台账、维保记录、使用记录页面

### 缺-5. 文档管理模块 (优先级: 中)
**标准要求:** 文档分类体系、版本控制、图纸会审、RFI(技术澄清)管理、文档编码规则(QD-20240501-V1)
**当前状态:** 仅有 biz_project_attachment 简单附件表，无分类、无版本
**需要新增:**
- 表: `biz_document` (id, project_id, doc_name, doc_code, doc_category, current_version, status, author_id, created_date...)
- 表: `biz_document_version` (id, document_id, version_no, file_path, file_size, upload_by_id, upload_date, change_description...)
- 表: `biz_rfi` (id, project_id, rfi_no, subject, question, answer, raised_by_id, assigned_to_id, raised_date, due_date, answered_date, status...)
- 前端: 文档库页面、版本管理、RFI 管理

### 缺-6. 报表管理模块 (优先级: 中)
**标准要求:** 日报/周报/月报模板、自动定时生成、多维度数据交叉分析、报表审批与分发
**当前状态:** 仅有 Dashboard 固定图表，无可配置报表
**需要新增:**
- 表: `biz_report_template` (id, template_name, report_type[日报/周报/月报], modules[], schedule_cron, recipients[], status...)
- 表: `biz_report_record` (id, template_id, project_id, report_date, content_json, generated_by_id, generated_time, status...)
- 前端: 报表模板配置、报表生成/查看页面

### 缺-7. 知识管理模块 (优先级: 低)
**标准要求:** 经验教训库、标准工艺库、常见质量问题与解决方案、施工方案模板
**当前状态:** 完全缺失
**需要新增:**
- 表: `biz_knowledge_base` (id, category, title, content, tags[], source_project_id, author_id, publish_date, view_count, status...)
- 前端: 知识库搜索/浏览页面

### 缺-8. 沟通协同模块 (优先级: 低)
**标准要求:** 站内消息、任务评论/@提及、会议纪要管理、待办事项统一入口
**当前状态:** 仅有 sys_notice 单向通知
**需要新增:**
- 表: `sys_message` (id, from_user_id, to_user_id, title, content, is_read, created_at...)
- 表: `biz_meeting_minutes` (id, project_id, meeting_date, subject, attendees, content, decisions[], action_items[], recorder_id...)
- 前端: 消息中心、会议纪要管理


# 第六部分: SQL Schema 补全

## SQL-1. 补全 sys_organization 表
```sql
CREATE TABLE `sys_organization` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `org_name` VARCHAR(100) NOT NULL,
  `org_code` VARCHAR(64) NOT NULL,
  `leader` VARCHAR(64) DEFAULT NULL,
  `phone` VARCHAR(20) DEFAULT NULL,
  `address` VARCHAR(255) DEFAULT NULL,
  `sort_order` INT DEFAULT 0,
  `status` TINYINT DEFAULT 1,
  `remark` VARCHAR(500) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT DEFAULT 0,
  INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

## SQL-2. 补全 biz_supplier 表
```sql
CREATE TABLE `biz_supplier` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `supplier_name` VARCHAR(255) NOT NULL,
  `supplier_code` VARCHAR(64) DEFAULT NULL,
  `contact_person` VARCHAR(64) DEFAULT NULL,
  `contact_phone` VARCHAR(20) DEFAULT NULL,
  `address` VARCHAR(500) DEFAULT NULL,
  `bank_account` VARCHAR(64) DEFAULT NULL,
  `tax_no` VARCHAR(64) DEFAULT NULL,
  `status` TINYINT DEFAULT 1,
  `remark` VARCHAR(500) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT DEFAULT 0,
  UNIQUE KEY `uk_supplier_code` (`supplier_code`),
  INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

## SQL-3. 补全 biz_warehouse 表
```sql
CREATE TABLE `biz_warehouse` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `warehouse_name` VARCHAR(255) NOT NULL,
  `warehouse_code` VARCHAR(64) DEFAULT NULL,
  `address` VARCHAR(500) DEFAULT NULL,
  `manager` VARCHAR(64) DEFAULT NULL,
  `phone` VARCHAR(20) DEFAULT NULL,
  `capacity` DECIMAL(18,2) DEFAULT NULL,
  `status` TINYINT DEFAULT 1,
  `remark` VARCHAR(500) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT DEFAULT 0,
  UNIQUE KEY `uk_warehouse_code` (`warehouse_code`),
  INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

## SQL-4. 补全 biz_project_phase 表
```sql
CREATE TABLE `biz_project_phase` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `project_id` BIGINT NOT NULL,
  `phase_name` VARCHAR(100) NOT NULL,
  `phase_order` INT DEFAULT 0,
  `start_date` DATE DEFAULT NULL,
  `end_date` DATE DEFAULT NULL,
  `actual_start_date` DATE DEFAULT NULL,
  `actual_end_date` DATE DEFAULT NULL,
  `progress` DECIMAL(5,2) DEFAULT 0 COMMENT '进度百分比',
  `status` TINYINT DEFAULT 0,
  `remark` VARCHAR(500) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT DEFAULT 0,
  INDEX `idx_project_id` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

## SQL-5. 补全 biz_work_schedule 表
```sql
CREATE TABLE `biz_work_schedule` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `worker_id` BIGINT NOT NULL,
  `project_id` BIGINT DEFAULT NULL,
  `schedule_date` DATE NOT NULL,
  `shift_type` VARCHAR(20) DEFAULT NULL COMMENT '班次类型: day/night/middle',
  `start_time` TIME DEFAULT NULL,
  `end_time` TIME DEFAULT NULL,
  `remark` VARCHAR(500) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT DEFAULT 0,
  INDEX `idx_worker_id` (`worker_id`),
  INDEX `idx_project_id` (`project_id`),
  INDEX `idx_schedule_date` (`schedule_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

## SQL-6. 补全 biz_account_subject 表
```sql
CREATE TABLE `biz_account_subject` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `parent_id` BIGINT DEFAULT 0,
  `subject_code` VARCHAR(32) NOT NULL,
  `subject_name` VARCHAR(100) NOT NULL,
  `subject_full_name` VARCHAR(500) DEFAULT NULL,
  `subject_type` VARCHAR(20) DEFAULT NULL COMMENT '资产/负债/权益/成本/损益',
  `direction` VARCHAR(4) DEFAULT 'dr' COMMENT 'dr=借方/cr=贷方',
  `level` INT DEFAULT 1,
  `is_leaf` TINYINT DEFAULT 1,
  `is_cash` TINYINT DEFAULT 0,
  `aux_type` VARCHAR(50) DEFAULT NULL,
  `sort_order` INT DEFAULT 0,
  `status` TINYINT DEFAULT 1,
  `remark` VARCHAR(500) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT DEFAULT 0,
  UNIQUE KEY `uk_subject_code` (`subject_code`),
  INDEX `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

## SQL-7. 补全 biz_voucher 表
```sql
CREATE TABLE `biz_voucher` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `voucher_no` VARCHAR(64) DEFAULT NULL,
  `voucher_date` DATE DEFAULT NULL,
  `business_type` VARCHAR(50) DEFAULT NULL,
  `business_id` BIGINT DEFAULT NULL,
  `summary` VARCHAR(500) DEFAULT NULL,
  `total_amount` DECIMAL(18,2) DEFAULT NULL,
  `status` TINYINT DEFAULT 0 COMMENT '0=草稿 1=已审核',
  `auditor_id` BIGINT DEFAULT NULL,
  `auditor_name` VARCHAR(64) DEFAULT NULL,
  `audit_time` DATETIME DEFAULT NULL,
  `remark` VARCHAR(500) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT DEFAULT 0,
  UNIQUE KEY `uk_voucher_no` (`voucher_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

## SQL-8. 补全 biz_voucher_entry 表
```sql
CREATE TABLE `biz_voucher_entry` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `voucher_id` BIGINT NOT NULL,
  `entry_order` INT DEFAULT 0,
  `direction` VARCHAR(4) NOT NULL COMMENT 'dr=借/cr=贷',
  `subject_id` BIGINT DEFAULT NULL,
  `subject_code` VARCHAR(32) DEFAULT NULL,
  `subject_name` VARCHAR(100) DEFAULT NULL,
  `amount` DECIMAL(18,2) NOT NULL,
  `summary` VARCHAR(500) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT DEFAULT 0,
  INDEX `idx_voucher_id` (`voucher_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

## SQL-9. 补全 biz_voucher_template 表
```sql
CREATE TABLE `biz_voucher_template` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `template_name` VARCHAR(100) NOT NULL,
  `template_code` VARCHAR(64) NOT NULL,
  `business_type` VARCHAR(50) NOT NULL,
  `dr_subject_id` BIGINT DEFAULT NULL,
  `dr_subject_code` VARCHAR(32) DEFAULT NULL,
  `dr_subject_name` VARCHAR(100) DEFAULT NULL,
  `cr_subject_id` BIGINT DEFAULT NULL,
  `cr_subject_code` VARCHAR(32) DEFAULT NULL,
  `cr_subject_name` VARCHAR(100) DEFAULT NULL,
  `summary_template` VARCHAR(500) DEFAULT NULL,
  `status` TINYINT DEFAULT 1,
  `remark` VARCHAR(500) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT DEFAULT 0,
  UNIQUE KEY `uk_template_code` (`template_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

## SQL-10. 补全 biz_approval_node 表
```sql
CREATE TABLE `biz_approval_node` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `flow_id` BIGINT NOT NULL,
  `node_name` VARCHAR(100) NOT NULL,
  `node_order` INT DEFAULT 0,
  `approver_role_id` BIGINT DEFAULT NULL,
  `approver_user_id` BIGINT DEFAULT NULL,
  `approver_name` VARCHAR(64) DEFAULT NULL,
  `remark` VARCHAR(500) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT DEFAULT 0,
  INDEX `idx_flow_id` (`flow_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

## SQL-11. 补全 sys_user.org_id 列
```sql
ALTER TABLE `sys_user` ADD COLUMN `org_id` BIGINT DEFAULT NULL COMMENT '所属组织ID' AFTER `dept_id`;
```


# 第七部分: 修复优先级路线图

## Phase 0 — 即时安全修复 (立即执行)
1. SEC-1 + SEC-2: application.yml 敏感配置环境变量化
2. SEC-3: User.java password 字段添加 @JsonProperty(access = WRITE_ONLY)
3. SEC-4: FileController 路径穿越修复

## Phase 1 — SQL 补全 + 关键 Bug (第 1 批)
4. SQL-1 到 SQL-11: init.sql 补全所有 10 张缺失表 + ALTER TABLE
5. BUG-1: MaterialServiceImpl 持久化入库/出库记录
6. BUG-2 + BUG-3: Expense/Income 与 Project 金额一致性
7. BUG-4: DocumentApprovalController recall null 保护
8. BUG-5 + BUG-6: @Transactional 补全

## Phase 2 — 架构修复 + 前端 Bug
9. ARCH-3: MyMetaObjectHandler createBy/updateBy 自动填充
10. ARCH-4: 实现 @Log AOP 切面
11. FE-1 + FE-2: purchase reject / contract edit API 修复
12. FE-3: routesLoaded 登出重置
13. FE-4: Expense 重复审核按钮
14. BUG-7: ApprovalRecordService 重复审批保护

## Phase 3 — 架构升级
15. ARCH-1: 6 个无 Service 的 Controller 补全 Service 层
16. ARCH-5: VoucherController 生成逻辑迁移到 Service
17. ARCH-6: 所有 POST/PUT 端点添加 @Valid 校验
18. ARCH-7: 分页参数添加 @Min/@Max

## Phase 4 — 前端质量
19. FE-5: API 模块统一调用
20. FE-6: 全局 CSS 修复
21. FE-7: 状态值类型统一
22. FE-8: 项目下拉框搜索化改造

## Phase 5 — 新功能模块
23. 缺-1: 进度管理(WBS + 里程碑 + 甘特图)
24. 缺-2: 风险管理(风险登记册 + 评估矩阵 + 预警)
25. 缺-3: 变更管理(变更单 + 影响分析 + 审批)
26. 缺-4: 设备管理(台账 + 维保 + 台班)
27. 缺-5: 文档管理(分类 + 版本 + RFI)
28. 缺-6: 报表管理(模板 + 自动生成)

---

# 统计总览

| 类别 | 数量 |
|------|------|
| 安全漏洞 | 8 |
| 数据完整性 Bug | 10 |
| 架构/质量 | 8 |
| 前端 Bug | 12 |
| SQL schema 缺失 | 11 处 |
| 缺失业务模块 | 8 |
| **总计** | **57** |
