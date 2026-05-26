-- =============================================
-- Project Manager System - MySQL 8.0 Init Script
-- Usage: mysql -u root -p project_manager < init.sql
-- =============================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;



-- =============================================
-- Database
-- =============================================

-- =============================================
-- Drop Tables (reverse dependency order)
-- =============================================
DROP TABLE IF EXISTS `biz_approval_record`;
DROP TABLE IF EXISTS `biz_approval_flow`;
DROP TABLE IF EXISTS `biz_rectification`;
DROP TABLE IF EXISTS `biz_safety_issue`;
DROP TABLE IF EXISTS `biz_inspection`;
DROP TABLE IF EXISTS `biz_income`;
DROP TABLE IF EXISTS `biz_expense`;
DROP TABLE IF EXISTS `biz_budget`;
DROP TABLE IF EXISTS `biz_contract_payment`;
DROP TABLE IF EXISTS `biz_contract`;
DROP TABLE IF EXISTS `biz_outbound`;
DROP TABLE IF EXISTS `biz_inbound`;
DROP TABLE IF EXISTS `biz_purchase_order`;
DROP TABLE IF EXISTS `biz_material`;
DROP TABLE IF EXISTS `biz_material_category`;
DROP TABLE IF EXISTS `biz_attendance`;
DROP TABLE IF EXISTS `biz_worker`;
DROP TABLE IF EXISTS `biz_team`;
DROP TABLE IF EXISTS `biz_project_attachment`;
DROP TABLE IF EXISTS `biz_project`;
DROP TABLE IF EXISTS `sys_notice`;
DROP TABLE IF EXISTS `sys_operation_log`;
DROP TABLE IF EXISTS `sys_login_log`;
DROP TABLE IF EXISTS `sys_dict_data`;
DROP TABLE IF EXISTS `sys_dict_type`;
DROP TABLE IF EXISTS `sys_role_menu`;
DROP TABLE IF EXISTS `sys_menu`;
DROP TABLE IF EXISTS `sys_user_role`;
DROP TABLE IF EXISTS `sys_dept`;
DROP TABLE IF EXISTS `sys_role`;
DROP TABLE IF EXISTS `sys_user`;

-- =============================================
-- System Tables
-- =============================================

-- sys_user: 系统用户表
CREATE TABLE `sys_user` (
    `id`              BIGINT        NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username`        VARCHAR(64)   NOT NULL COMMENT '用户名',
    `password`        VARCHAR(128)  NOT NULL COMMENT '密码(BCrypt)',
    `real_name`       VARCHAR(64)   DEFAULT NULL COMMENT '真实姓名',
    `email`           VARCHAR(128)  DEFAULT NULL COMMENT '邮箱',
    `phone`           VARCHAR(20)   DEFAULT NULL COMMENT '手机号',
    `avatar`          VARCHAR(255)  DEFAULT NULL COMMENT '头像URL',
    `gender`          TINYINT       DEFAULT 0 COMMENT '性别: 0女 1男',
    `dept_id`         BIGINT        DEFAULT NULL COMMENT '部门ID',
    `status`          TINYINT       DEFAULT 1 COMMENT '状态: 0禁用 1启用',
    `last_login_time` DATETIME      DEFAULT NULL COMMENT '最后登录时间',
    `remark`          VARCHAR(500)  DEFAULT NULL COMMENT '备注',
    `create_time`     DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`     DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`       BIGINT        DEFAULT NULL COMMENT '创建人ID',
    `update_by`       BIGINT        DEFAULT NULL COMMENT '更新人ID',
    `deleted`         TINYINT       DEFAULT 0 COMMENT '逻辑删除: 0未删除 1已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_dept_id` (`dept_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统用户表';

-- sys_role: 系统角色表
CREATE TABLE `sys_role` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '角色ID',
    `role_name`   VARCHAR(64)  NOT NULL COMMENT '角色名称',
    `role_code`   VARCHAR(64)  NOT NULL COMMENT '角色编码',
    `description` VARCHAR(255) DEFAULT NULL COMMENT '角色描述',
    `status`      TINYINT      DEFAULT 1 COMMENT '状态: 0禁用 1启用',
    `sort_order`  INT          DEFAULT 0 COMMENT '排序',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`   BIGINT       DEFAULT NULL COMMENT '创建人ID',
    `update_by`   BIGINT       DEFAULT NULL COMMENT '更新人ID',
    `deleted`     TINYINT      DEFAULT 0 COMMENT '逻辑删除: 0未删除 1已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_code` (`role_code`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统角色表';

-- sys_user_role: 用户角色关联表
CREATE TABLE `sys_user_role` (
    `id`          BIGINT   NOT NULL AUTO_INCREMENT COMMENT '关联ID',
    `user_id`     BIGINT   NOT NULL COMMENT '用户ID',
    `role_id`     BIGINT   NOT NULL COMMENT '角色ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`   BIGINT   DEFAULT NULL COMMENT '创建人ID',
    `update_by`   BIGINT   DEFAULT NULL COMMENT '更新人ID',
    `deleted`     TINYINT  DEFAULT 0 COMMENT '逻辑删除: 0未删除 1已删除',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户角色关联表';

-- sys_menu: 系统菜单表
CREATE TABLE `sys_menu` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
    `parent_id`   BIGINT       DEFAULT 0 COMMENT '父菜单ID',
    `menu_name`   VARCHAR(64)  NOT NULL COMMENT '菜单名称',
    `menu_type`   VARCHAR(10)  DEFAULT 'MENU' COMMENT '菜单类型: DIR目录 MENU菜单 BTN按钮',
    `path`        VARCHAR(255) DEFAULT NULL COMMENT '路由地址',
    `component`   VARCHAR(255) DEFAULT NULL COMMENT '组件路径',
    `icon`        VARCHAR(128) DEFAULT NULL COMMENT '菜单图标',
    `perms`       VARCHAR(255) DEFAULT NULL COMMENT '权限标识',
    `sort_order`  INT          DEFAULT 0 COMMENT '排序',
    `visible`     TINYINT      DEFAULT 1 COMMENT '是否可见: 0隐藏 1显示',
    `status`      TINYINT      DEFAULT 1 COMMENT '状态: 0禁用 1启用',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`   BIGINT       DEFAULT NULL COMMENT '创建人ID',
    `update_by`   BIGINT       DEFAULT NULL COMMENT '更新人ID',
    `deleted`     TINYINT      DEFAULT 0 COMMENT '逻辑删除: 0未删除 1已删除',
    PRIMARY KEY (`id`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_menu_type` (`menu_type`)
) ENGINE=InnoDB AUTO_INCREMENT=1000 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统菜单表';

-- sys_role_menu: 角色菜单关联表
CREATE TABLE `sys_role_menu` (
    `id`          BIGINT   NOT NULL AUTO_INCREMENT COMMENT '关联ID',
    `role_id`     BIGINT   NOT NULL COMMENT '角色ID',
    `menu_id`     BIGINT   NOT NULL COMMENT '菜单ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`   BIGINT   DEFAULT NULL COMMENT '创建人ID',
    `update_by`   BIGINT   DEFAULT NULL COMMENT '更新人ID',
    `deleted`     TINYINT  DEFAULT 0 COMMENT '逻辑删除: 0未删除 1已删除',
    PRIMARY KEY (`id`),
    KEY `idx_role_id` (`role_id`),
    KEY `idx_menu_id` (`menu_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1000 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色菜单关联表';

-- sys_dept: 部门表
CREATE TABLE `sys_dept` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '部门ID',
    `parent_id`   BIGINT       DEFAULT 0 COMMENT '父部门ID',
    `dept_name`   VARCHAR(64)  NOT NULL COMMENT '部门名称',
    `leader`      VARCHAR(64)  DEFAULT NULL COMMENT '负责人',
    `phone`       VARCHAR(20)  DEFAULT NULL COMMENT '联系电话',
    `sort_order`  INT          DEFAULT 0 COMMENT '排序',
    `status`      TINYINT      DEFAULT 1 COMMENT '状态: 0禁用 1启用',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`   BIGINT       DEFAULT NULL COMMENT '创建人ID',
    `update_by`   BIGINT       DEFAULT NULL COMMENT '更新人ID',
    `deleted`     TINYINT      DEFAULT 0 COMMENT '逻辑删除: 0未删除 1已删除',
    PRIMARY KEY (`id`),
    KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='部门表';

-- sys_dict_type: 字典类型表
CREATE TABLE `sys_dict_type` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '字典类型ID',
    `dict_name`   VARCHAR(100) NOT NULL COMMENT '字典名称',
    `dict_code`   VARCHAR(100) NOT NULL COMMENT '字典编码',
    `status`      TINYINT      DEFAULT 1 COMMENT '状态: 0禁用 1启用',
    `remark`      VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`   BIGINT       DEFAULT NULL COMMENT '创建人ID',
    `update_by`   BIGINT       DEFAULT NULL COMMENT '更新人ID',
    `deleted`     TINYINT      DEFAULT 0 COMMENT '逻辑删除: 0未删除 1已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_dict_code` (`dict_code`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='字典类型表';

-- sys_dict_data: 字典数据表
CREATE TABLE `sys_dict_data` (
    `id`           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '字典数据ID',
    `dict_type_id` BIGINT       NOT NULL COMMENT '字典类型ID',
    `dict_label`   VARCHAR(100) NOT NULL COMMENT '字典标签',
    `dict_value`   VARCHAR(100) NOT NULL COMMENT '字典值',
    `sort_order`   INT          DEFAULT 0 COMMENT '排序',
    `css_class`    VARCHAR(100) DEFAULT NULL COMMENT 'CSS样式类',
    `list_class`   VARCHAR(100) DEFAULT NULL COMMENT '列表样式类',
    `is_default`   TINYINT      DEFAULT 0 COMMENT '是否默认: 0否 1是',
    `status`       TINYINT      DEFAULT 1 COMMENT '状态: 0禁用 1启用',
    `remark`       VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_time`  DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`  DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`    BIGINT       DEFAULT NULL COMMENT '创建人ID',
    `update_by`    BIGINT       DEFAULT NULL COMMENT '更新人ID',
    `deleted`      TINYINT      DEFAULT 0 COMMENT '逻辑删除: 0未删除 1已删除',
    PRIMARY KEY (`id`),
    KEY `idx_dict_type_id` (`dict_type_id`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='字典数据表';

-- sys_login_log: 登录日志表
CREATE TABLE `sys_login_log` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    `username`    VARCHAR(64)  DEFAULT NULL COMMENT '登录用户名',
    `ip`          VARCHAR(128) DEFAULT NULL COMMENT 'IP地址',
    `login_time`  DATETIME     DEFAULT NULL COMMENT '登录时间',
    `status`      TINYINT      DEFAULT NULL COMMENT '登录状态: 0失败 1成功',
    `message`     VARCHAR(255) DEFAULT NULL COMMENT '消息',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`   BIGINT       DEFAULT NULL COMMENT '创建人ID',
    `update_by`   BIGINT       DEFAULT NULL COMMENT '更新人ID',
    `deleted`     TINYINT      DEFAULT 0 COMMENT '逻辑删除: 0未删除 1已删除',
    PRIMARY KEY (`id`),
    KEY `idx_username` (`username`),
    KEY `idx_login_time` (`login_time`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='登录日志表';

-- sys_operation_log: 操作日志表
CREATE TABLE `sys_operation_log` (
    `id`             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    `module`         VARCHAR(100) DEFAULT NULL COMMENT '操作模块',
    `operation_type` VARCHAR(100) DEFAULT NULL COMMENT '操作类型',
    `method`         VARCHAR(255) DEFAULT NULL COMMENT '请求方法',
    `request_method` VARCHAR(10)  DEFAULT NULL COMMENT '请求方式(GET/POST等)',
    `request_url`    VARCHAR(255) DEFAULT NULL COMMENT '请求URL',
    `request_params` TEXT         DEFAULT NULL COMMENT '请求参数',
    `response_result` TEXT        DEFAULT NULL COMMENT '响应结果',
    `operator_name`  VARCHAR(64)  DEFAULT NULL COMMENT '操作人姓名',
    `operator_id`    BIGINT       DEFAULT NULL COMMENT '操作人ID',
    `operation_time` DATETIME     DEFAULT NULL COMMENT '操作时间',
    `cost_time`      BIGINT       DEFAULT NULL COMMENT '耗时(毫秒)',
    `ip`             VARCHAR(128) DEFAULT NULL COMMENT 'IP地址',
    `status`         TINYINT      DEFAULT NULL COMMENT '执行状态: 0失败 1成功',
    `error_msg`      TEXT         DEFAULT NULL COMMENT '错误信息',
    `create_time`    DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`    DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`      BIGINT       DEFAULT NULL COMMENT '创建人ID',
    `update_by`      BIGINT       DEFAULT NULL COMMENT '更新人ID',
    `deleted`        TINYINT      DEFAULT 0 COMMENT '逻辑删除: 0未删除 1已删除',
    PRIMARY KEY (`id`),
    KEY `idx_operator_id` (`operator_id`),
    KEY `idx_operation_time` (`operation_time`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表';

-- sys_notice: 通知公告表
CREATE TABLE `sys_notice` (
    `id`             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '公告ID',
    `title`          VARCHAR(255) NOT NULL COMMENT '公告标题',
    `content`        TEXT         DEFAULT NULL COMMENT '公告内容',
    `notice_type`    TINYINT      DEFAULT 1 COMMENT '类型: 1通知 2公告',
    `status`         TINYINT      DEFAULT 0 COMMENT '状态: 0草稿 1已发布',
    `publisher_id`   BIGINT       DEFAULT NULL COMMENT '发布人ID',
    `publisher_name` VARCHAR(64)  DEFAULT NULL COMMENT '发布人姓名',
    `publish_time`   DATETIME     DEFAULT NULL COMMENT '发布时间',
    `top_flag`       TINYINT      DEFAULT 0 COMMENT '是否置顶: 0否 1是',
    `create_time`    DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`    DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`      BIGINT       DEFAULT NULL COMMENT '创建人ID',
    `update_by`      BIGINT       DEFAULT NULL COMMENT '更新人ID',
    `deleted`        TINYINT      DEFAULT 0 COMMENT '逻辑删除: 0未删除 1已删除',
    PRIMARY KEY (`id`),
    KEY `idx_status` (`status`),
    KEY `idx_publisher_id` (`publisher_id`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通知公告表';

-- =============================================
-- Business Tables
-- =============================================

-- biz_project: 项目表
CREATE TABLE `biz_project` (
    `id`              BIGINT        NOT NULL AUTO_INCREMENT COMMENT '项目ID',
    `name`            VARCHAR(255)  NOT NULL COMMENT '项目名称',
    `code`            VARCHAR(64)   DEFAULT NULL COMMENT '项目编号',
    `type`            VARCHAR(50)   DEFAULT NULL COMMENT '项目类型',
    `priority`        VARCHAR(20)   DEFAULT 'medium' COMMENT '优先级: high高 medium中 low低',
    `address`         VARCHAR(500)  DEFAULT NULL COMMENT '项目地址',
    `builder_unit`    VARCHAR(255)  DEFAULT NULL COMMENT '建设单位',
    `contractor_unit` VARCHAR(255)  DEFAULT NULL COMMENT '施工单位',
    `manager_name`    VARCHAR(64)   DEFAULT NULL COMMENT '项目经理',
    `manager_phone`   VARCHAR(20)   DEFAULT NULL COMMENT '项目经理电话',
    `budget_amount`   DECIMAL(18,2) DEFAULT 0 COMMENT '预算金额',
    `actual_cost`     DECIMAL(18,2) DEFAULT 0 COMMENT '实际成本',
    `start_date`      DATE          DEFAULT NULL COMMENT '开工日期',
    `end_date`        DATE          DEFAULT NULL COMMENT '竣工日期',
    `actual_end_date` DATE          DEFAULT NULL COMMENT '实际竣工日期',
    `status`          INT           DEFAULT 0 COMMENT '项目状态: 0待开工 1进行中 2已完工 3已归档 4已停用',
    `description`     TEXT          DEFAULT NULL COMMENT '项目描述',
    `remark`          VARCHAR(500)  DEFAULT NULL COMMENT '备注',
    `create_time`     DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`     DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`       BIGINT        DEFAULT NULL COMMENT '创建人ID',
    `update_by`       BIGINT        DEFAULT NULL COMMENT '更新人ID',
    `deleted`         TINYINT       DEFAULT 0 COMMENT '逻辑删除: 0未删除 1已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_code` (`code`),
    KEY `idx_status` (`status`),
    KEY `idx_type` (`type`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='项目表';

-- biz_project_attachment: 项目附件表
CREATE TABLE `biz_project_attachment` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '附件ID',
    `project_id`  BIGINT       NOT NULL COMMENT '项目ID',
    `file_name`   VARCHAR(255) DEFAULT NULL COMMENT '文件名',
    `file_path`   VARCHAR(500) DEFAULT NULL COMMENT '文件路径',
    `file_size`   BIGINT       DEFAULT NULL COMMENT '文件大小(字节)',
    `file_type`   VARCHAR(50)  DEFAULT NULL COMMENT '文件类型',
    `upload_by`   BIGINT       DEFAULT NULL COMMENT '上传人ID',
    `upload_time` DATETIME     DEFAULT NULL COMMENT '上传时间',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`   BIGINT       DEFAULT NULL COMMENT '创建人ID',
    `update_by`   BIGINT       DEFAULT NULL COMMENT '更新人ID',
    `deleted`     TINYINT      DEFAULT 0 COMMENT '逻辑删除: 0未删除 1已删除',
    PRIMARY KEY (`id`),
    KEY `idx_project_id` (`project_id`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='项目附件表';

-- biz_team: 班组表
CREATE TABLE `biz_team` (
    `id`           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '班组ID',
    `team_name`    VARCHAR(100) NOT NULL COMMENT '班组名称',
    `leader`       VARCHAR(64)  DEFAULT NULL COMMENT '班组长',
    `leader_phone` VARCHAR(20)  DEFAULT NULL COMMENT '班组长电话',
    `worker_count` INT          DEFAULT 0 COMMENT '工人数量',
    `status`       TINYINT      DEFAULT 1 COMMENT '状态: 0禁用 1启用',
    `remark`       VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_time`  DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`  DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`    BIGINT       DEFAULT NULL COMMENT '创建人ID',
    `update_by`    BIGINT       DEFAULT NULL COMMENT '更新人ID',
    `deleted`      TINYINT      DEFAULT 0 COMMENT '逻辑删除: 0未删除 1已删除',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='班组表';

-- biz_worker: 工人表
CREATE TABLE `biz_worker` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '工人ID',
    `worker_name` VARCHAR(64)  NOT NULL COMMENT '工人姓名',
    `phone`       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    `id_card`     VARCHAR(18)  DEFAULT NULL COMMENT '身份证号',
    `work_type`   VARCHAR(50)  DEFAULT NULL COMMENT '工种',
    `level`       VARCHAR(20)  DEFAULT NULL COMMENT '技能等级',
    `team_id`     BIGINT       DEFAULT NULL COMMENT '班组ID',
    `project_id`  BIGINT       DEFAULT NULL COMMENT '所属项目ID',
    `status`      TINYINT      DEFAULT 1 COMMENT '状态: 0离岗 1在岗',
    `entry_date`  DATE         DEFAULT NULL COMMENT '入职日期',
    `remark`      VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`   BIGINT       DEFAULT NULL COMMENT '创建人ID',
    `update_by`   BIGINT       DEFAULT NULL COMMENT '更新人ID',
    `deleted`     TINYINT      DEFAULT 0 COMMENT '逻辑删除: 0未删除 1已删除',
    PRIMARY KEY (`id`),
    KEY `idx_team_id` (`team_id`),
    KEY `idx_project_id` (`project_id`),
    KEY `idx_work_type` (`work_type`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='工人表';

-- biz_attendance: 考勤表
CREATE TABLE `biz_attendance` (
    `id`              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '考勤ID',
    `worker_id`       BIGINT       NOT NULL COMMENT '工人ID',
    `project_id`      BIGINT       DEFAULT NULL COMMENT '项目ID',
    `attendance_date` DATE         NOT NULL COMMENT '考勤日期',
    `status`          TINYINT      DEFAULT 1 COMMENT '考勤状态: 1出勤 2请假 3旷工 4迟到 5早退',
    `check_in_time`   TIME         DEFAULT NULL COMMENT '签到时间',
    `check_out_time`  TIME         DEFAULT NULL COMMENT '签退时间',
    `work_hours`      DECIMAL(5,2) DEFAULT NULL COMMENT '工时',
    `remark`          VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_by`       BIGINT       DEFAULT NULL COMMENT '创建人ID',
    `create_time`     DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `deleted`         TINYINT      DEFAULT 0 COMMENT '逻辑删除: 0未删除 1已删除',
    PRIMARY KEY (`id`),
    KEY `idx_worker_id` (`worker_id`),
    KEY `idx_project_id` (`project_id`),
    KEY `idx_attendance_date` (`attendance_date`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='考勤表';

-- biz_material_category: 材料分类表
CREATE TABLE `biz_material_category` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    `category_name` VARCHAR(100) NOT NULL COMMENT '分类名称',
    `parent_id`     BIGINT       DEFAULT 0 COMMENT '父分类ID',
    `sort_order`    INT          DEFAULT 0 COMMENT '排序',
    `status`        TINYINT      DEFAULT 1 COMMENT '状态: 0禁用 1启用',
    `remark`        VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_time`   DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`     BIGINT       DEFAULT NULL COMMENT '创建人ID',
    `update_by`     BIGINT       DEFAULT NULL COMMENT '更新人ID',
    `deleted`       TINYINT      DEFAULT 0 COMMENT '逻辑删除: 0未删除 1已删除',
    PRIMARY KEY (`id`),
    KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='材料分类表';

-- biz_material: 材料表
CREATE TABLE `biz_material` (
    `id`            BIGINT        NOT NULL AUTO_INCREMENT COMMENT '材料ID',
    `material_name` VARCHAR(255)  NOT NULL COMMENT '材料名称',
    `material_code` VARCHAR(64)   DEFAULT NULL COMMENT '材料编码',
    `category_id`   BIGINT        DEFAULT NULL COMMENT '分类ID',
    `specification` VARCHAR(255)  DEFAULT NULL COMMENT '规格型号',
    `unit`          VARCHAR(20)   DEFAULT NULL COMMENT '计量单位',
    `unit_price`    DECIMAL(18,2) DEFAULT NULL COMMENT '单价',
    `current_stock` DECIMAL(18,2) DEFAULT 0 COMMENT '当前库存',
    `min_stock`     DECIMAL(18,2) DEFAULT 0 COMMENT '最低库存',
    `warn_quantity` DECIMAL(18,2) DEFAULT 0 COMMENT '预警数量',
    `status`        TINYINT       DEFAULT 1 COMMENT '状态: 0禁用 1启用',
    `remark`        VARCHAR(500)  DEFAULT NULL COMMENT '备注',
    `create_time`   DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`     BIGINT        DEFAULT NULL COMMENT '创建人ID',
    `update_by`     BIGINT        DEFAULT NULL COMMENT '更新人ID',
    `deleted`       TINYINT       DEFAULT 0 COMMENT '逻辑删除: 0未删除 1已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_material_code` (`material_code`),
    KEY `idx_category_id` (`category_id`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='材料表';

-- biz_purchase_order: 采购订单表
CREATE TABLE `biz_purchase_order` (
    `id`             BIGINT        NOT NULL AUTO_INCREMENT COMMENT '采购ID',
    `order_no`       VARCHAR(64)   DEFAULT NULL COMMENT '采购单号',
    `material_id`    BIGINT        DEFAULT NULL COMMENT '材料ID',
    `category_id`    BIGINT        DEFAULT NULL COMMENT '分类ID',
    `project_id`     BIGINT        DEFAULT NULL COMMENT '项目ID',
    `quantity`       DECIMAL(18,2) DEFAULT NULL COMMENT '采购数量',
    `unit_price`     DECIMAL(18,2) DEFAULT NULL COMMENT '采购单价',
    `total_amount`   DECIMAL(18,2) DEFAULT NULL COMMENT '总金额',
    `supplier`       VARCHAR(255)  DEFAULT NULL COMMENT '供应商',
    `order_date`     DATE          DEFAULT NULL COMMENT '采购日期',
    `expected_date`  DATE          DEFAULT NULL COMMENT '预计到货日期',
    `status`         INT           DEFAULT 0 COMMENT '状态: 0待审批 1已审批 2已驳回 3已完成',
    `applicant_id`   BIGINT        DEFAULT NULL COMMENT '申请人ID',
    `applicant_name` VARCHAR(64)   DEFAULT NULL COMMENT '申请人姓名',
    `remark`         VARCHAR(500)  DEFAULT NULL COMMENT '备注',
    `create_time`    DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`    DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`      BIGINT        DEFAULT NULL COMMENT '创建人ID',
    `update_by`      BIGINT        DEFAULT NULL COMMENT '更新人ID',
    `deleted`        TINYINT       DEFAULT 0 COMMENT '逻辑删除: 0未删除 1已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_material_id` (`material_id`),
    KEY `idx_project_id` (`project_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='采购订单表';

-- biz_inbound: 入库表
CREATE TABLE `biz_inbound` (
    `id`            BIGINT        NOT NULL AUTO_INCREMENT COMMENT '入库ID',
    `inbound_no`    VARCHAR(64)   DEFAULT NULL COMMENT '入库单号',
    `material_id`   BIGINT        DEFAULT NULL COMMENT '材料ID',
    `project_id`    BIGINT        DEFAULT NULL COMMENT '项目ID',
    `quantity`      DECIMAL(18,2) DEFAULT NULL COMMENT '入库数量',
    `unit_price`    DECIMAL(18,2) DEFAULT NULL COMMENT '单价',
    `total_amount`  DECIMAL(18,2) DEFAULT NULL COMMENT '总金额',
    `supplier`      VARCHAR(255)  DEFAULT NULL COMMENT '供应商',
    `warehouse`     VARCHAR(100)  DEFAULT NULL COMMENT '仓库',
    `inbound_date`  DATE          DEFAULT NULL COMMENT '入库日期',
    `operator_id`   BIGINT        DEFAULT NULL COMMENT '操作人ID',
    `operator_name` VARCHAR(64)   DEFAULT NULL COMMENT '操作人姓名',
    `remark`        VARCHAR(500)  DEFAULT NULL COMMENT '备注',
    `create_time`   DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`     BIGINT        DEFAULT NULL COMMENT '创建人ID',
    `update_by`     BIGINT        DEFAULT NULL COMMENT '更新人ID',
    `deleted`       TINYINT       DEFAULT 0 COMMENT '逻辑删除: 0未删除 1已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_inbound_no` (`inbound_no`),
    KEY `idx_material_id` (`material_id`),
    KEY `idx_project_id` (`project_id`),
    KEY `idx_inbound_date` (`inbound_date`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='入库表';

-- biz_outbound: 出库表
CREATE TABLE `biz_outbound` (
    `id`             BIGINT        NOT NULL AUTO_INCREMENT COMMENT '出库ID',
    `outbound_no`    VARCHAR(64)   DEFAULT NULL COMMENT '出库单号',
    `material_id`    BIGINT        DEFAULT NULL COMMENT '材料ID',
    `project_id`     BIGINT        DEFAULT NULL COMMENT '项目ID',
    `quantity`       DECIMAL(18,2) DEFAULT NULL COMMENT '出库数量',
    `unit_price`     DECIMAL(18,2) DEFAULT NULL COMMENT '单价',
    `total_amount`   DECIMAL(18,2) DEFAULT NULL COMMENT '总金额',
    `recipient_name` VARCHAR(64)   DEFAULT NULL COMMENT '领用人',
    `outbound_date`  DATE          DEFAULT NULL COMMENT '出库日期',
    `usage`          VARCHAR(500)  DEFAULT NULL COMMENT '用途',
    `operator_id`    BIGINT        DEFAULT NULL COMMENT '操作人ID',
    `operator_name`  VARCHAR(64)   DEFAULT NULL COMMENT '操作人姓名',
    `remark`         VARCHAR(500)  DEFAULT NULL COMMENT '备注',
    `create_time`    DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`    DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`      BIGINT        DEFAULT NULL COMMENT '创建人ID',
    `update_by`      BIGINT        DEFAULT NULL COMMENT '更新人ID',
    `deleted`        TINYINT       DEFAULT 0 COMMENT '逻辑删除: 0未删除 1已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_outbound_no` (`outbound_no`),
    KEY `idx_material_id` (`material_id`),
    KEY `idx_project_id` (`project_id`),
    KEY `idx_outbound_date` (`outbound_date`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='出库表';

-- biz_contract: 合同表
CREATE TABLE `biz_contract` (
    `id`             BIGINT        NOT NULL AUTO_INCREMENT COMMENT '合同ID',
    `contract_no`    VARCHAR(64)   DEFAULT NULL COMMENT '合同编号',
    `contract_name`  VARCHAR(255)  NOT NULL COMMENT '合同名称',
    `project_id`     BIGINT        DEFAULT NULL COMMENT '项目ID',
    `contract_type`  VARCHAR(50)   DEFAULT NULL COMMENT '合同类型',
    `party_a`        VARCHAR(255)  DEFAULT NULL COMMENT '甲方',
    `party_b`        VARCHAR(255)  DEFAULT NULL COMMENT '乙方',
    `contract_amount` DECIMAL(18,2) DEFAULT NULL COMMENT '合同金额',
    `signed_date`    DATE          DEFAULT NULL COMMENT '签订日期',
    `start_date`     DATE          DEFAULT NULL COMMENT '开始日期',
    `end_date`       DATE          DEFAULT NULL COMMENT '结束日期',
    `status`         INT           DEFAULT 0 COMMENT '合同状态: 0草稿 1已签订 2执行中 3已到期 4已终止',
    `payment_terms`  VARCHAR(500)  DEFAULT NULL COMMENT '付款条款',
    `remark`         VARCHAR(500)  DEFAULT NULL COMMENT '备注',
    `create_time`    DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`    DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`      BIGINT        DEFAULT NULL COMMENT '创建人ID',
    `update_by`      BIGINT        DEFAULT NULL COMMENT '更新人ID',
    `deleted`        TINYINT       DEFAULT 0 COMMENT '逻辑删除: 0未删除 1已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_contract_no` (`contract_no`),
    KEY `idx_project_id` (`project_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='合同表';

-- biz_contract_payment: 合同收付款表
CREATE TABLE `biz_contract_payment` (
    `id`            BIGINT        NOT NULL AUTO_INCREMENT COMMENT '付款ID',
    `contract_id`   BIGINT        NOT NULL COMMENT '合同ID',
    `payment_no`    VARCHAR(64)   DEFAULT NULL COMMENT '付款单号',
    `payment_type`  TINYINT       DEFAULT NULL COMMENT '类型: 1收入 2支出',
    `amount`        DECIMAL(18,2) DEFAULT NULL COMMENT '金额',
    `payment_date`  DATE          DEFAULT NULL COMMENT '收付日期',
    `payment_method` VARCHAR(50)  DEFAULT NULL COMMENT '收付款方式',
    `payee_name`    VARCHAR(64)   DEFAULT NULL COMMENT '收款/付款方',
    `remark`        VARCHAR(500)  DEFAULT NULL COMMENT '备注',
    `create_time`   DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`     BIGINT        DEFAULT NULL COMMENT '创建人ID',
    `update_by`     BIGINT        DEFAULT NULL COMMENT '更新人ID',
    `deleted`       TINYINT       DEFAULT 0 COMMENT '逻辑删除: 0未删除 1已删除',
    PRIMARY KEY (`id`),
    KEY `idx_contract_id` (`contract_id`),
    KEY `idx_payment_date` (`payment_date`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='合同收付款表';

-- biz_budget: 预算表
CREATE TABLE `biz_budget` (
    `id`            BIGINT        NOT NULL AUTO_INCREMENT COMMENT '预算ID',
    `project_id`    BIGINT        NOT NULL COMMENT '项目ID',
    `budget_type`   VARCHAR(50)   DEFAULT NULL COMMENT '预算类型',
    `budget_amount` DECIMAL(18,2) DEFAULT 0 COMMENT '预算金额',
    `actual_amount` DECIMAL(18,2) DEFAULT 0 COMMENT '实际金额',
    `variance`      DECIMAL(18,2) DEFAULT 0 COMMENT '偏差',
    `budget_year`   INT           DEFAULT NULL COMMENT '预算年份',
    `remark`        VARCHAR(500)  DEFAULT NULL COMMENT '备注',
    `create_time`   DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`     BIGINT        DEFAULT NULL COMMENT '创建人ID',
    `update_by`     BIGINT        DEFAULT NULL COMMENT '更新人ID',
    `deleted`       TINYINT       DEFAULT 0 COMMENT '逻辑删除: 0未删除 1已删除',
    PRIMARY KEY (`id`),
    KEY `idx_project_id` (`project_id`),
    KEY `idx_budget_type` (`budget_type`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='预算表';

-- biz_expense: 支出表
CREATE TABLE `biz_expense` (
    `id`            BIGINT        NOT NULL AUTO_INCREMENT COMMENT '支出ID',
    `project_id`    BIGINT        NOT NULL COMMENT '项目ID',
    `expense_no`    VARCHAR(64)   DEFAULT NULL COMMENT '支出单号',
    `expense_type`  VARCHAR(50)   DEFAULT NULL COMMENT '支出类型',
    `amount`        DECIMAL(18,2) DEFAULT NULL COMMENT '支出金额',
    `expense_date`  DATE          DEFAULT NULL COMMENT '支出日期',
    `payee`         VARCHAR(255)  DEFAULT NULL COMMENT '收款方',
    `description`   VARCHAR(500)  DEFAULT NULL COMMENT '支出说明',
    `operator_id`   BIGINT        DEFAULT NULL COMMENT '操作人ID',
    `operator_name` VARCHAR(64)   DEFAULT NULL COMMENT '操作人姓名',
    `status`        TINYINT       DEFAULT 0 COMMENT '状态: 0待审核 1已审核',
    `remark`        VARCHAR(500)  DEFAULT NULL COMMENT '备注',
    `create_time`   DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`     BIGINT        DEFAULT NULL COMMENT '创建人ID',
    `update_by`     BIGINT        DEFAULT NULL COMMENT '更新人ID',
    `deleted`       TINYINT       DEFAULT 0 COMMENT '逻辑删除: 0未删除 1已删除',
    PRIMARY KEY (`id`),
    KEY `idx_project_id` (`project_id`),
    KEY `idx_expense_date` (`expense_date`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='支出表';

-- biz_income: 收入表
CREATE TABLE `biz_income` (
    `id`            BIGINT        NOT NULL AUTO_INCREMENT COMMENT '收入ID',
    `project_id`    BIGINT        NOT NULL COMMENT '项目ID',
    `income_no`     VARCHAR(64)   DEFAULT NULL COMMENT '收入单号',
    `income_type`   VARCHAR(50)   DEFAULT NULL COMMENT '收入类型',
    `amount`        DECIMAL(18,2) DEFAULT NULL COMMENT '收入金额',
    `income_date`   DATE          DEFAULT NULL COMMENT '收入日期',
    `payer`         VARCHAR(255)  DEFAULT NULL COMMENT '付款方',
    `description`   VARCHAR(500)  DEFAULT NULL COMMENT '收入说明',
    `operator_id`   BIGINT        DEFAULT NULL COMMENT '操作人ID',
    `operator_name` VARCHAR(64)   DEFAULT NULL COMMENT '操作人姓名',
    `status`        TINYINT       DEFAULT 0 COMMENT '状态: 0待审核 1已审核',
    `remark`        VARCHAR(500)  DEFAULT NULL COMMENT '备注',
    `create_time`   DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`     BIGINT        DEFAULT NULL COMMENT '创建人ID',
    `update_by`     BIGINT        DEFAULT NULL COMMENT '更新人ID',
    `deleted`       TINYINT       DEFAULT 0 COMMENT '逻辑删除: 0未删除 1已删除',
    PRIMARY KEY (`id`),
    KEY `idx_project_id` (`project_id`),
    KEY `idx_income_date` (`income_date`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='收入表';

-- biz_inspection: 巡检记录表
CREATE TABLE `biz_inspection` (
    `id`             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '巡检ID',
    `project_id`     BIGINT       NOT NULL COMMENT '项目ID',
    `inspector_id`   BIGINT       DEFAULT NULL COMMENT '巡检人ID',
    `inspector_name` VARCHAR(64)  DEFAULT NULL COMMENT '巡检人姓名',
    `inspect_date`   DATE         DEFAULT NULL COMMENT '巡检日期',
    `location`       VARCHAR(255) DEFAULT NULL COMMENT '巡检位置',
    `content`        TEXT         DEFAULT NULL COMMENT '巡检内容',
    `result`         VARCHAR(255) DEFAULT NULL COMMENT '巡检结果',
    `image_urls`     TEXT         DEFAULT NULL COMMENT '图片URL(逗号分隔)',
    `status`         TINYINT      DEFAULT 0 COMMENT '巡检状态: 0正常 1有问题',
    `remark`         VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_by`      BIGINT       DEFAULT NULL COMMENT '创建人ID',
    `create_time`    DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `deleted`        TINYINT      DEFAULT 0 COMMENT '逻辑删除: 0未删除 1已删除',
    PRIMARY KEY (`id`),
    KEY `idx_project_id` (`project_id`),
    KEY `idx_inspector_id` (`inspector_id`),
    KEY `idx_inspect_date` (`inspect_date`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='巡检记录表';

-- biz_safety_issue: 安全隐患表
CREATE TABLE `biz_safety_issue` (
    `id`                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '安全隐患ID',
    `project_id`        BIGINT       NOT NULL COMMENT '项目ID',
    `inspection_id`     BIGINT       DEFAULT NULL COMMENT '巡检ID',
    `issue_title`       VARCHAR(255) NOT NULL COMMENT '隐患标题',
    `issue_level`       VARCHAR(20)  DEFAULT NULL COMMENT '隐患等级: 高/中/低',
    `description`       TEXT         DEFAULT NULL COMMENT '隐患描述',
    `image_urls`        TEXT         DEFAULT NULL COMMENT '图片URL',
    `reporter_id`       BIGINT       DEFAULT NULL COMMENT '报告人ID',
    `reporter_name`     VARCHAR(64)  DEFAULT NULL COMMENT '报告人姓名',
    `report_date`       DATE         DEFAULT NULL COMMENT '报告日期',
    `status`            INT          DEFAULT 0 COMMENT '状态: 0待处理 1整改中 2已整改 3已关闭',
    `deadline`          DATE         DEFAULT NULL COMMENT '整改期限',
    `assigned_to_id`    BIGINT       DEFAULT NULL COMMENT '指派处理人ID',
    `assigned_to_name`  VARCHAR(64)  DEFAULT NULL COMMENT '指派处理人姓名',
    `remark`            VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_time`       DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`       DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`         BIGINT       DEFAULT NULL COMMENT '创建人ID',
    `update_by`         BIGINT       DEFAULT NULL COMMENT '更新人ID',
    `deleted`           TINYINT      DEFAULT 0 COMMENT '逻辑删除: 0未删除 1已删除',
    PRIMARY KEY (`id`),
    KEY `idx_project_id` (`project_id`),
    KEY `idx_inspection_id` (`inspection_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='安全隐患表';

-- biz_rectification: 整改记录表
CREATE TABLE `biz_rectification` (
    `id`                  BIGINT   NOT NULL AUTO_INCREMENT COMMENT '整改ID',
    `issue_id`            BIGINT   NOT NULL COMMENT '安全隐患ID',
    `project_id`          BIGINT   DEFAULT NULL COMMENT '项目ID',
    `rectification_content` TEXT   DEFAULT NULL COMMENT '整改内容',
    `rectification_date`  DATE     DEFAULT NULL COMMENT '整改日期',
    `completed_date`      DATE     DEFAULT NULL COMMENT '完成日期',
    `rectifier_id`        BIGINT   DEFAULT NULL COMMENT '整改人ID',
    `rectifier_name`      VARCHAR(64) DEFAULT NULL COMMENT '整改人姓名',
    `before_images`       TEXT     DEFAULT NULL COMMENT '整改前图片',
    `after_images`        TEXT     DEFAULT NULL COMMENT '整改后图片',
    `status`              INT      DEFAULT 0 COMMENT '状态: 0待整改 1整改中 2待复查 3已完成 4超时',
    `reviewer_id`         BIGINT   DEFAULT NULL COMMENT '复查人ID',
    `reviewer_name`       VARCHAR(64) DEFAULT NULL COMMENT '复查人姓名',
    `review_opinion`      TEXT     DEFAULT NULL COMMENT '复查意见',
    `review_date`         DATE     DEFAULT NULL COMMENT '复查日期',
    `remark`              VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_time`         DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`         DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`           BIGINT   DEFAULT NULL COMMENT '创建人ID',
    `update_by`           BIGINT   DEFAULT NULL COMMENT '更新人ID',
    `deleted`             TINYINT  DEFAULT 0 COMMENT '逻辑删除: 0未删除 1已删除',
    PRIMARY KEY (`id`),
    KEY `idx_issue_id` (`issue_id`),
    KEY `idx_project_id` (`project_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='整改记录表';

-- biz_approval_flow: 审批流程表
CREATE TABLE `biz_approval_flow` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '流程ID',
    `flow_name`   VARCHAR(100) NOT NULL COMMENT '流程名称',
    `flow_code`   VARCHAR(100) DEFAULT NULL COMMENT '流程编码',
    `module`      VARCHAR(50)  DEFAULT NULL COMMENT '关联模块',
    `status`      TINYINT      DEFAULT 1 COMMENT '状态: 0禁用 1启用',
    `remark`      VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`   BIGINT       DEFAULT NULL COMMENT '创建人ID',
    `update_by`   BIGINT       DEFAULT NULL COMMENT '更新人ID',
    `deleted`     TINYINT      DEFAULT 0 COMMENT '逻辑删除: 0未删除 1已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_flow_code` (`flow_code`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='审批流程表';

-- biz_approval_record: 审批记录表
CREATE TABLE `biz_approval_record` (
    `id`              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '审批记录ID',
    `flow_id`         BIGINT       DEFAULT NULL COMMENT '流程ID',
    `business_id`     BIGINT       DEFAULT NULL COMMENT '业务ID',
    `business_type`   VARCHAR(50)  DEFAULT NULL COMMENT '业务类型',
    `applicant_id`    BIGINT       DEFAULT NULL COMMENT '申请人ID',
    `applicant_name`  VARCHAR(64)  DEFAULT NULL COMMENT '申请人姓名',
    `apply_date`      DATETIME     DEFAULT NULL COMMENT '申请日期',
    `title`           VARCHAR(255) DEFAULT NULL COMMENT '审批标题',
    `content`         TEXT         DEFAULT NULL COMMENT '审批内容',
    `current_node`    INT          DEFAULT 0 COMMENT '当前节点',
    `status`          INT          DEFAULT 0 COMMENT '状态: 0审批中 1已通过 2已驳回 3已撤销',
    `approver_id`     BIGINT       DEFAULT NULL COMMENT '审批人ID',
    `approver_name`   VARCHAR(64)  DEFAULT NULL COMMENT '审批人姓名',
    `approve_time`    DATETIME     DEFAULT NULL COMMENT '审批时间',
    `approve_result`  INT          DEFAULT 0 COMMENT '审批结果: 0待审批 1通过 2驳回 3转交',
    `approve_comment` TEXT         DEFAULT NULL COMMENT '审批意见',
    `remark`          VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_time`     DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`     DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`       BIGINT       DEFAULT NULL COMMENT '创建人ID',
    `update_by`       BIGINT       DEFAULT NULL COMMENT '更新人ID',
    `deleted`         TINYINT      DEFAULT 0 COMMENT '逻辑删除: 0未删除 1已删除',
    PRIMARY KEY (`id`),
    KEY `idx_flow_id` (`flow_id`),
    KEY `idx_business_id` (`business_id`),
    KEY `idx_applicant_id` (`applicant_id`),
    KEY `idx_approver_id` (`approver_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='审批记录表';

-- =============================================
-- Test Data
-- =============================================

-- -----------------------------------------
-- sys_dept (部门)
-- -----------------------------------------
INSERT INTO `sys_dept` (`id`, `parent_id`, `dept_name`, `leader`, `phone`, `sort_order`, `status`, `create_by`, `update_by`) VALUES
(1, 0, '总公司', '系统管理员', '13800000000', 1, 1, 1, 1),
(2, 1, '工程部', '张经理', '13800000001', 1, 1, 1, 1),
(3, 1, '财务部', '赵财务', '13800000002', 2, 1, 1, 1),
(4, 1, '综合部', '王资料', '13800000003', 3, 1, 1, 1),
(5, 1, '技术部', '孙员工', '13800000004', 4, 1, 1, 1);

-- -----------------------------------------
-- sys_user (系统用户 - password: 123456)
-- -----------------------------------------
-- BCrypt hash for "123456"
INSERT INTO `sys_user` (`id`, `username`, `password`, `real_name`, `email`, `phone`, `gender`, `dept_id`, `status`, `remark`, `create_by`, `update_by`) VALUES
(1, 'admin', '$2a$10$kdRiThFp80mG0/pA.jq5c.Hj7PYyRWSuGUqTTWL7Vj19W1bTyZ9Ei', '系统管理员', 'admin@project.com', '13800000000', 1, 1, 1, '超级管理员账户', 1, 1),
(2, 'zhang', '$2a$10$kdRiThFp80mG0/pA.jq5c.Hj7PYyRWSuGUqTTWL7Vj19W1bTyZ9Ei', '张经理', 'zhang@project.com', '13811111111', 1, 2, 1, '项目经理', 1, 1),
(3, 'li',    '$2a$10$kdRiThFp80mG0/pA.jq5c.Hj7PYyRWSuGUqTTWL7Vj19W1bTyZ9Ei', '李施工', 'li@project.com', '13822222222', 1, 2, 1, '施工员', 1, 1),
(4, 'wang',  '$2a$10$kdRiThFp80mG0/pA.jq5c.Hj7PYyRWSuGUqTTWL7Vj19W1bTyZ9Ei', '王资料', 'wang@project.com', '13833333333', 0, 4, 1, '资料员', 1, 1),
(5, 'zhao',  '$2a$10$kdRiThFp80mG0/pA.jq5c.Hj7PYyRWSuGUqTTWL7Vj19W1bTyZ9Ei', '赵财务', 'zhao@project.com', '13844444444', 0, 3, 1, '财务', 1, 1),
(6, 'sun',   '$2a$10$kdRiThFp80mG0/pA.jq5c.Hj7PYyRWSuGUqTTWL7Vj19W1bTyZ9Ei', '孙员工', 'sun@project.com', '13855555555', 1, 5, 1, '普通员工', 1, 1);

-- -----------------------------------------
-- sys_role (角色)
-- -----------------------------------------
INSERT INTO `sys_role` (`id`, `role_name`, `role_code`, `description`, `status`, `sort_order`, `create_by`, `update_by`) VALUES
(1, '超级管理员', 'super_admin',     '系统超级管理员，拥有全部权限', 1, 1, 1, 1),
(2, '项目经理',   'project_manager', '项目负责人，管理项目相关事务', 1, 2, 1, 1),
(3, '施工员',     'construction',    '现场施工人员', 1, 3, 1, 1),
(4, '资料员',     'document',        '文档资料管理人员', 1, 4, 1, 1),
(5, '财务',       'finance',         '财务管理人员', 1, 5, 1, 1),
(6, '普通员工',   'employee',        '普通员工，基础查看权限', 1, 6, 1, 1);

-- -----------------------------------------
-- sys_user_role (用户-角色关联)
-- -----------------------------------------
INSERT INTO `sys_user_role` (`user_id`, `role_id`, `create_by`, `update_by`) VALUES
(1, 1, 1, 1),
(2, 2, 1, 1),
(3, 3, 1, 1),
(4, 4, 1, 1),
(5, 5, 1, 1),
(6, 6, 1, 1);

-- -----------------------------------------
-- sys_menu (菜单 - 含目录、菜单、按钮)
-- -----------------------------------------
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_type`, `path`, `component`, `icon`, `perms`, `sort_order`, `visible`, `status`, `create_by`, `update_by`) VALUES

-- 一级目录 (parent_id=0)
(1,  0, '系统管理', 'DIR', '/system',     NULL, 'Setting',       NULL, 100, 1, 1, 1, 1),
(2,  0, '项目管理', 'DIR', '/project',    NULL, 'OfficeBuilding', NULL, 200, 1, 1, 1, 1),
(3,  0, '人员管理', 'DIR', '/personnel',  NULL, 'User',          NULL, 300, 1, 1, 1, 1),
(4,  0, '物资管理', 'DIR', '/material',   NULL, 'Box',           NULL, 400, 1, 1, 1, 1),
(5,  0, '合同管理', 'DIR', '/contract',   NULL, 'Document',      NULL, 500, 1, 1, 1, 1),
(6,  0, '财务管理', 'DIR', '/finance',    NULL, 'Money',         NULL, 600, 1, 1, 1, 1),
(7,  0, '现场管理', 'DIR', '/site',       NULL, 'Monitor',       NULL, 700, 1, 1, 1, 1),
(8,  0, '审批管理', 'DIR', '/approval',   NULL, 'Check',         NULL, 800, 1, 1, 1, 1),

-- 二级菜单 - 系统管理(1)
(11, 1, '用户管理',   'MENU', '/system/user',         'system/user/index.vue',         NULL, 'system:user:list',   1, 1, 1, 1, 1),
(12, 1, '角色管理',   'MENU', '/system/role',         'system/role/index.vue',         NULL, 'system:role:list',   2, 1, 1, 1, 1),
(13, 1, '菜单管理',   'MENU', '/system/menu',         'system/menu/index.vue',         NULL, 'system:menu:list',   3, 1, 1, 1, 1),
(14, 1, '部门管理',   'MENU', '/system/dept',         'system/dept/index.vue',         NULL, 'system:dept:list',   4, 1, 1, 1, 1),
(15, 1, '字典管理',   'MENU', '/system/dict',         'system/dict/index.vue',         NULL, 'system:dict:list',   5, 1, 1, 1, 1),
(16, 1, '公告管理',   'MENU', '/system/notice',       'system/notice/index.vue',       NULL, 'system:notice:list',  6, 1, 1, 1, 1),
(17, 1, '登录日志',   'MENU', '/system/loginLog',     'system/loginLog/index.vue',     NULL, 'system:loginLog:list', 7, 1, 1, 1, 1),
(18, 1, '操作日志',   'MENU', '/system/operationLog', 'system/operationLog/index.vue', NULL, 'system:operationLog:list', 8, 1, 1, 1, 1),

-- 二级菜单 - 项目管理(2)
(21, 2, '项目列表', 'MENU', '/project/list',     'project/list/index.vue',     NULL, 'project:list', 1, 1, 1, 1, 1),
(22, 2, '项目进度', 'MENU', '/project/progress', 'project/progress/index.vue', NULL, 'project:progress', 2, 1, 1, 1, 1),

-- 二级菜单 - 人员管理(3)
(31, 3, '班组管理', 'MENU', '/personnel/team',       'personnel/team/index.vue',       NULL, 'personnel:team:list',       1, 1, 1, 1, 1),
(32, 3, '人员管理', 'MENU', '/personnel/worker',     'personnel/worker/index.vue',     NULL, 'personnel:worker:list',     2, 1, 1, 1, 1),
(33, 3, '考勤管理', 'MENU', '/personnel/attendance', 'personnel/attendance/index.vue', NULL, 'personnel:attendance:list', 3, 1, 1, 1, 1),

-- 二级菜单 - 物资管理(4)
(41, 4, '材料分类', 'MENU', '/material/category', 'material/category/index.vue', NULL, 'material:category:list', 1, 1, 1, 1, 1),
(42, 4, '材料库存', 'MENU', '/material/stock',    'material/stock/index.vue',    NULL, 'material:stock:list',    2, 1, 1, 1, 1),
(43, 4, '采购管理', 'MENU', '/material/purchase', 'material/purchase/index.vue', NULL, 'material:purchase:list', 3, 1, 1, 1, 1),
(44, 4, '入库管理', 'MENU', '/material/inbound',  'material/inbound/index.vue',  NULL, 'material:inbound:list',  4, 1, 1, 1, 1),
(45, 4, '出库管理', 'MENU', '/material/outbound', 'material/outbound/index.vue', NULL, 'material:outbound:list', 5, 1, 1, 1, 1),

-- 二级菜单 - 合同管理(5)
(51, 5, '合同列表', 'MENU', '/contract/list',    'contract/list/index.vue',    NULL, 'contract:list', 1, 1, 1, 1, 1),
(52, 5, '收付款',   'MENU', '/contract/payment', 'contract/payment/index.vue', NULL, 'contract:payment:list', 2, 1, 1, 1, 1),

-- 二级菜单 - 财务管理(6)
(61, 6, '预算管理', 'MENU', '/finance/budget', 'finance/budget/index.vue', NULL, 'finance:budget:list', 1, 1, 1, 1, 1),
(62, 6, '支出管理', 'MENU', '/finance/expense', 'finance/expense/index.vue', NULL, 'finance:expense:list', 2, 1, 1, 1, 1),
(63, 6, '收入管理', 'MENU', '/finance/income', 'finance/income/index.vue', NULL, 'finance:income:list', 3, 1, 1, 1, 1),
(64, 6, '成本报表', 'MENU', '/finance/report', 'finance/report/index.vue', NULL, 'finance:report:list', 4, 1, 1, 1, 1),

-- 二级菜单 - 现场管理(7)
(71, 7, '巡检记录', 'MENU', '/site/inspection', 'site/inspection/index.vue', NULL, 'site:inspection:list', 1, 1, 1, 1, 1),
(72, 7, '安全隐患', 'MENU', '/site/safetyIssue', 'site/safetyIssue/index.vue', NULL, 'site:safetyIssue:list', 2, 1, 1, 1, 1),
(73, 7, '整改记录', 'MENU', '/site/rectification', 'site/rectification/index.vue', NULL, 'site:rectification:list', 3, 1, 1, 1, 1),

-- 二级菜单 - 审批管理(8)
(81, 8, '审批流程', 'MENU', '/approval/flow', 'approval/flow/index.vue', NULL, 'approval:flow:list', 1, 1, 1, 1, 1),
(82, 8, '待办审批', 'MENU', '/approval/todo', 'approval/todo/index.vue', NULL, 'approval:todo:list', 2, 1, 1, 1, 1),
(83, 8, '已办审批', 'MENU', '/approval/done', 'approval/done/index.vue', NULL, 'approval:done:list', 3, 1, 1, 1, 1),
(84, 8, '我的申请', 'MENU', '/approval/my',   'approval/my/index.vue',   NULL, 'approval:my:list',   4, 1, 1, 1, 1),

-- 按钮权限 - 用户管理 (parent=11)
(101, 11, '用户新增', 'BTN', NULL, NULL, NULL, 'system:user:add',    1, 1, 1, 1, 1),
(102, 11, '用户编辑', 'BTN', NULL, NULL, NULL, 'system:user:edit',   2, 1, 1, 1, 1),
(103, 11, '用户删除', 'BTN', NULL, NULL, NULL, 'system:user:delete', 3, 1, 1, 1, 1),
(104, 11, '用户导出', 'BTN', NULL, NULL, NULL, 'system:user:export', 4, 1, 1, 1, 1),

-- 按钮权限 - 角色管理 (parent=12)
(105, 12, '角色新增', 'BTN', NULL, NULL, NULL, 'system:role:add',    1, 1, 1, 1, 1),
(106, 12, '角色编辑', 'BTN', NULL, NULL, NULL, 'system:role:edit',   2, 1, 1, 1, 1),
(107, 12, '角色删除', 'BTN', NULL, NULL, NULL, 'system:role:delete', 3, 1, 1, 1, 1),

-- 按钮权限 - 菜单管理 (parent=13)
(108, 13, '菜单新增', 'BTN', NULL, NULL, NULL, 'system:menu:add',    1, 1, 1, 1, 1),
(109, 13, '菜单编辑', 'BTN', NULL, NULL, NULL, 'system:menu:edit',   2, 1, 1, 1, 1),
(110, 13, '菜单删除', 'BTN', NULL, NULL, NULL, 'system:menu:delete', 3, 1, 1, 1, 1),

-- 按钮权限 - 部门管理 (parent=14)
(111, 14, '部门新增', 'BTN', NULL, NULL, NULL, 'system:dept:add',    1, 1, 1, 1, 1),
(112, 14, '部门编辑', 'BTN', NULL, NULL, NULL, 'system:dept:edit',   2, 1, 1, 1, 1),
(113, 14, '部门删除', 'BTN', NULL, NULL, NULL, 'system:dept:delete', 3, 1, 1, 1, 1),

-- 按钮权限 - 字典管理 (parent=15)
(114, 15, '字典新增', 'BTN', NULL, NULL, NULL, 'system:dict:add',    1, 1, 1, 1, 1),
(115, 15, '字典编辑', 'BTN', NULL, NULL, NULL, 'system:dict:edit',   2, 1, 1, 1, 1),
(116, 15, '字典删除', 'BTN', NULL, NULL, NULL, 'system:dict:delete', 3, 1, 1, 1, 1),

-- 按钮权限 - 公告管理 (parent=16)
(117, 16, '公告新增', 'BTN', NULL, NULL, NULL, 'system:notice:add',    1, 1, 1, 1, 1),
(118, 16, '公告编辑', 'BTN', NULL, NULL, NULL, 'system:notice:edit',   2, 1, 1, 1, 1),
(119, 16, '公告删除', 'BTN', NULL, NULL, NULL, 'system:notice:delete', 3, 1, 1, 1, 1),

-- 按钮权限 - 项目列表 (parent=21)
(201, 21, '项目新增', 'BTN', NULL, NULL, NULL, 'project:add',    1, 1, 1, 1, 1),
(202, 21, '项目编辑', 'BTN', NULL, NULL, NULL, 'project:edit',   2, 1, 1, 1, 1),
(203, 21, '项目删除', 'BTN', NULL, NULL, NULL, 'project:delete', 3, 1, 1, 1, 1),

-- 按钮权限 - 班组管理 (parent=31)
(301, 31, '班组新增', 'BTN', NULL, NULL, NULL, 'personnel:team:add',    1, 1, 1, 1, 1),
(302, 31, '班组编辑', 'BTN', NULL, NULL, NULL, 'personnel:team:edit',   2, 1, 1, 1, 1),
(303, 31, '班组删除', 'BTN', NULL, NULL, NULL, 'personnel:team:delete', 3, 1, 1, 1, 1),

-- 按钮权限 - 材料库存 (parent=42)
(401, 42, '材料新增', 'BTN', NULL, NULL, NULL, 'material:stock:add',    1, 1, 1, 1, 1),
(402, 42, '材料编辑', 'BTN', NULL, NULL, NULL, 'material:stock:edit',   2, 1, 1, 1, 1),
(403, 42, '材料删除', 'BTN', NULL, NULL, NULL, 'material:stock:delete', 3, 1, 1, 1, 1),

-- 按钮权限 - 合同列表 (parent=51)
(501, 51, '合同新增', 'BTN', NULL, NULL, NULL, 'contract:add',    1, 1, 1, 1, 1),
(502, 51, '合同编辑', 'BTN', NULL, NULL, NULL, 'contract:edit',   2, 1, 1, 1, 1),
(503, 51, '合同删除', 'BTN', NULL, NULL, NULL, 'contract:delete', 3, 1, 1, 1, 1),

-- 按钮权限 - 支出管理 (parent=62)
(601, 62, '支出新增', 'BTN', NULL, NULL, NULL, 'finance:expense:add',    1, 1, 1, 1, 1),
(602, 62, '支出编辑', 'BTN', NULL, NULL, NULL, 'finance:expense:edit',   2, 1, 1, 1, 1),
(603, 62, '支出删除', 'BTN', NULL, NULL, NULL, 'finance:expense:delete', 3, 1, 1, 1, 1),

-- 按钮权限 - 巡检记录 (parent=71)
(701, 71, '巡检新增', 'BTN', NULL, NULL, NULL, 'site:inspection:add',    1, 1, 1, 1, 1),
(702, 71, '巡检编辑', 'BTN', NULL, NULL, NULL, 'site:inspection:edit',   2, 1, 1, 1, 1),
(703, 71, '巡检删除', 'BTN', NULL, NULL, NULL, 'site:inspection:delete', 3, 1, 1, 1, 1),

-- 按钮权限 - 审批流程 (parent=81)
(801, 81, '流程新增', 'BTN', NULL, NULL, NULL, 'approval:flow:add',    1, 1, 1, 1, 1),
(802, 81, '流程编辑', 'BTN', NULL, NULL, NULL, 'approval:flow:edit',   2, 1, 1, 1, 1),
(803, 81, '流程删除', 'BTN', NULL, NULL, NULL, 'approval:flow:delete', 3, 1, 1, 1, 1);

-- -----------------------------------------
-- sys_role_menu (角色-菜单关联)
-- -----------------------------------------
-- 超级管理员 (role_id=1): 拥有所有菜单
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`, `create_by`, `update_by`)
SELECT 1, id, 1, 1 FROM `sys_menu` WHERE deleted = 0;

-- 项目经理 (role_id=2): 项目、人员、物资、合同、财务、现场、审批、公告、日志
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`, `create_by`, `update_by`) VALUES
(2, 2, 1, 1), (2, 21, 1, 1), (2, 22, 1, 1), (2, 201, 1, 1), (2, 202, 1, 1), (2, 203, 1, 1),
(2, 3, 1, 1), (2, 31, 1, 1), (2, 32, 1, 1), (2, 33, 1, 1), (2, 301, 1, 1), (2, 302, 1, 1), (2, 303, 1, 1),
(2, 4, 1, 1), (2, 41, 1, 1), (2, 42, 1, 1), (2, 43, 1, 1), (2, 44, 1, 1), (2, 45, 1, 1), (2, 401, 1, 1), (2, 402, 1, 1), (2, 403, 1, 1),
(2, 5, 1, 1), (2, 51, 1, 1), (2, 52, 1, 1), (2, 501, 1, 1), (2, 502, 1, 1), (2, 503, 1, 1),
(2, 6, 1, 1), (2, 61, 1, 1), (2, 62, 1, 1), (2, 63, 1, 1), (2, 64, 1, 1), (2, 601, 1, 1), (2, 602, 1, 1), (2, 603, 1, 1),
(2, 7, 1, 1), (2, 71, 1, 1), (2, 72, 1, 1), (2, 73, 1, 1), (2, 701, 1, 1), (2, 702, 1, 1), (2, 703, 1, 1),
(2, 8, 1, 1), (2, 81, 1, 1), (2, 82, 1, 1), (2, 83, 1, 1), (2, 84, 1, 1), (2, 801, 1, 1), (2, 802, 1, 1), (2, 803, 1, 1),
(2, 16, 1, 1), (2, 117, 1, 1), (2, 118, 1, 1), (2, 119, 1, 1),
(2, 17, 1, 1), (2, 18, 1, 1);

-- 施工员 (role_id=3): 人员管理、现场管理、物资管理
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`, `create_by`, `update_by`) VALUES
(3, 3, 1, 1), (3, 31, 1, 1), (3, 32, 1, 1), (3, 33, 1, 1), (3, 301, 1, 1), (3, 302, 1, 1), (3, 303, 1, 1),
(3, 4, 1, 1), (3, 41, 1, 1), (3, 42, 1, 1), (3, 43, 1, 1), (3, 44, 1, 1), (3, 45, 1, 1), (3, 401, 1, 1), (3, 402, 1, 1), (3, 403, 1, 1),
(3, 7, 1, 1), (3, 71, 1, 1), (3, 72, 1, 1), (3, 73, 1, 1), (3, 701, 1, 1), (3, 702, 1, 1), (3, 703, 1, 1);

-- 资料员 (role_id=4): 系统管理(字典、公告、日志)、合同管理
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`, `create_by`, `update_by`) VALUES
(4, 1, 1, 1),
(4, 15, 1, 1), (4, 114, 1, 1), (4, 115, 1, 1), (4, 116, 1, 1),
(4, 16, 1, 1), (4, 117, 1, 1), (4, 118, 1, 1), (4, 119, 1, 1),
(4, 17, 1, 1), (4, 18, 1, 1),
(4, 5, 1, 1), (4, 51, 1, 1), (4, 52, 1, 1), (4, 501, 1, 1), (4, 502, 1, 1), (4, 503, 1, 1);

-- 财务 (role_id=5): 财务管理、合同管理、项目查看
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`, `create_by`, `update_by`) VALUES
(5, 6, 1, 1), (5, 61, 1, 1), (5, 62, 1, 1), (5, 63, 1, 1), (5, 64, 1, 1), (5, 601, 1, 1), (5, 602, 1, 1), (5, 603, 1, 1),
(5, 5, 1, 1), (5, 51, 1, 1), (5, 52, 1, 1), (5, 501, 1, 1), (5, 502, 1, 1), (5, 503, 1, 1),
(5, 2, 1, 1), (5, 21, 1, 1), (5, 22, 1, 1);

-- 普通员工 (role_id=6): 基础查看权限 (项目、人员、物资、通知)
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`, `create_by`, `update_by`) VALUES
(6, 2, 1, 1), (6, 21, 1, 1), (6, 22, 1, 1),
(6, 3, 1, 1), (6, 31, 1, 1), (6, 32, 1, 1), (6, 33, 1, 1),
(6, 4, 1, 1), (6, 41, 1, 1), (6, 42, 1, 1),
(6, 16, 1, 1);

-- -----------------------------------------
-- sys_dict_type (字典类型)
-- -----------------------------------------
INSERT INTO `sys_dict_type` (`id`, `dict_name`, `dict_code`, `status`, `remark`, `create_by`, `update_by`) VALUES
(1, '项目类型', 'project_type',   1, '工程建设项目类型', 1, 1),
(2, '项目状态', 'project_status', 1, '项目当前所处状态', 1, 1),
(3, '工种',     'work_type',      1, '工人的工种分类', 1, 1),
(4, '合同类型', 'contract_type',  1, '合同的类型分类', 1, 1),
(5, '支出类型', 'expense_type',   1, '支出费用分类', 1, 1),
(6, '收入类型', 'income_type',    1, '收入来源分类', 1, 1),
(7, '优先级',   'priority',       1, '事项优先级', 1, 1);

-- -----------------------------------------
-- sys_dict_data (字典数据)
-- -----------------------------------------
INSERT INTO `sys_dict_data` (`dict_type_id`, `dict_label`, `dict_value`, `sort_order`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `update_by`) VALUES
-- 项目类型 (dict_type_id=1)
(1, '建筑工程', 'architectural', 1, NULL, 'default', 1, 1, 1, 1),
(1, '市政工程', 'municipal',     2, NULL, 'default', 0, 1, 1, 1),
(1, '装修工程', 'decoration',    3, NULL, 'default', 0, 1, 1, 1),
(1, '桥梁工程', 'bridge',        4, NULL, 'default', 0, 1, 1, 1),
(1, '水利工程', 'water',         5, NULL, 'default', 0, 1, 1, 1),

-- 项目状态 (dict_type_id=2)
(2, '待开工', '0', 1, NULL, 'info',    1, 1, 1, 1),
(2, '进行中', '1', 2, NULL, 'primary', 0, 1, 1, 1),
(2, '已完工', '2', 3, NULL, 'success', 0, 1, 1, 1),
(2, '已归档', '3', 4, NULL, 'default', 0, 1, 1, 1),
(2, '已停用', '4', 5, NULL, 'danger',  0, 1, 1, 1),

-- 工种 (dict_type_id=3)
(3, '木工',     'woodworker',  1, NULL, 'default', 1, 1, 1, 1),
(3, '钢筋工',   'steel_worker', 2, NULL, 'default', 0, 1, 1, 1),
(3, '混凝土工', 'concrete',     3, NULL, 'default', 0, 1, 1, 1),
(3, '电工',     'electrician',  4, NULL, 'default', 0, 1, 1, 1),
(3, '焊工',     'welder',       5, NULL, 'default', 0, 1, 1, 1),
(3, '架子工',   'scaffolder',   6, NULL, 'default', 0, 1, 1, 1),
(3, '普工',     'general',      7, NULL, 'default', 0, 1, 1, 1),

-- 合同类型 (dict_type_id=4)
(4, '工程合同', 'engineering', 1, NULL, 'default', 1, 1, 1, 1),
(4, '分包合同', 'subcontract', 2, NULL, 'default', 0, 1, 1, 1),
(4, '劳务合同', 'labor',       3, NULL, 'default', 0, 1, 1, 1),
(4, '采购合同', 'purchase',    4, NULL, 'default', 0, 1, 1, 1),

-- 支出类型 (dict_type_id=5)
(5, '人工费', 'labor_cost',   1, NULL, 'default', 1, 1, 1, 1),
(5, '材料费', 'material_cost', 2, NULL, 'default', 0, 1, 1, 1),
(5, '设备费', 'equipment_cost', 3, NULL, 'default', 0, 1, 1, 1),
(5, '管理费', 'management_cost', 4, NULL, 'default', 0, 1, 1, 1),
(5, '其他',   'other_cost',   5, NULL, 'default', 0, 1, 1, 1),

-- 收入类型 (dict_type_id=6)
(6, '工程款', 'project_payment', 1, NULL, 'default', 1, 1, 1, 1),
(6, '预付款', 'advance_payment', 2, NULL, 'default', 0, 1, 1, 1),
(6, '质保金', 'warranty',        3, NULL, 'default', 0, 1, 1, 1),
(6, '其他收入', 'other_income',  4, NULL, 'default', 0, 1, 1, 1),

-- 优先级 (dict_type_id=7)
(7, '高', 'high',   1, NULL, 'danger',  0, 1, 1, 1),
(7, '中', 'medium', 2, NULL, 'warning', 1, 1, 1, 1),
(7, '低', 'low',    3, NULL, 'info',    0, 1, 1, 1);

-- -----------------------------------------
-- sys_notice (通知公告)
-- -----------------------------------------
INSERT INTO `sys_notice` (`id`, `title`, `content`, `notice_type`, `status`, `publisher_id`, `publisher_name`, `publish_time`, `top_flag`, `create_by`, `update_by`) VALUES
(1, '关于2024年度安全生产检查的通知',
    '各部门、各项目组：为确保2024年度安全生产目标顺利实现，公司决定组织开展年度安全生产大检查工作。请各项目组提前做好自查自纠，确保施工现场安全无隐患。具体检查时间安排将另行通知。',
    1, 1, 1, '系统管理员', '2024-03-15 09:00:00', 1, 1, 1),
(2, '关于加强工程质量管理的公告',
    '为全面提升工程质量，现发布以下管理要求：\n1. 所有进场材料必须经过严格检验，确保符合设计标准。\n2. 各工序必须按照施工规范操作，杜绝偷工减料。\n3. 隐蔽工程必须经监理验收合格后方可进行下一道工序。',
    2, 1, 1, '系统管理员', '2024-04-01 08:30:00', 0, 1, 1),
(3, '关于2024年五一劳动节放假安排的通知（草稿）',
    '根据国家节假日安排，2024年五一劳动节放假安排如下：5月1日至5月5日放假调休，共5天。4月28日（星期日）、5月11日（星期六）上班。各项目部根据实际情况安排值班人员。',
    1, 0, 2, '张经理', NULL, 0, 2, 2);

-- -----------------------------------------
-- biz_project (项目)
-- -----------------------------------------
INSERT INTO `biz_project` (`id`, `name`, `code`, `type`, `priority`, `address`, `builder_unit`, `contractor_unit`, `manager_name`, `manager_phone`, `budget_amount`, `actual_cost`, `start_date`, `end_date`, `actual_end_date`, `status`, `description`, `remark`, `create_by`, `update_by`) VALUES
(1, '创业大厦建设工程', 'PRJ-2024-001', 'architectural', 'high',
    '上海市浦东新区陆家嘴金融贸易区',
    '上海建设集团有限公司', '上海建工集团公司',
    '张经理', '13811111111',
    50000000.00, 32500000.00,
    '2024-01-15', '2025-06-30', NULL,
    1, '创业大厦是一座集办公、商业于一体的综合性建筑，总建筑面积约8.5万平方米，地上32层，地下3层。采用框架-核心筒结构体系。',
    '重点项目，已纳入市重点工程名录', 1, 1),

(2, '阳光花园住宅区项目', 'PRJ-2024-002', 'architectural', 'medium',
    '上海市闵行区七宝镇',
    '阳光房地产开发有限公司', '上海建工集团公司',
    '张经理', '13811111111',
    30000000.00, 8500000.00,
    '2024-04-01', '2025-12-31', NULL,
    1, '阳光花园住宅区项目规划建设8栋高层住宅楼，总建筑面积约12万平方米，容积率2.5，绿化率35%。',
    '配套建设幼儿园及社区服务中心', 1, 1),

(3, '市政道路改造工程', 'PRJ-2024-003', 'municipal', 'high',
    '上海市杨浦区四平路沿线',
    '上海市杨浦区建设和管理委员会', '上海城建市政工程有限公司',
    '李施工', '13822222222',
    20000000.00, 12800000.00,
    '2024-02-20', '2024-10-31', NULL,
    1, '对四平路（大连路至国定路段）进行道路改造，包括路面翻新、排水管网改造、绿化提升、交通设施完善等内容。道路全长约3.2公里。',
    '需注意交通导改方案', 1, 1),

(4, '泰安桥梁建设工程', 'PRJ-2024-004', 'bridge', 'high',
    '江苏省南京市江宁区',
    '南京市交通运输局', '中铁大桥局集团有限公司',
    '李施工', '13822222222',
    85000000.00, 79000000.00,
    '2023-03-01', '2024-09-30', '2024-08-20',
    2, '泰安大桥全长560米，主跨260米，采用双塔双索面斜拉桥方案。桥面宽32米，双向六车道。',
    '已提前完工并通过验收', 1, 1),

(5, '滨河水利整治工程', 'PRJ-2024-005', 'water', 'medium',
    '浙江省杭州市余杭区',
    '杭州市水利局', '浙江省水利水电工程局',
    '张经理', '13811111111',
    15000000.00, 9800000.00,
    '2024-03-10', '2024-12-31', NULL,
    1, '对滨河进行河道疏浚、堤防加固、生态修复及景观提升等综合整治，河道长度约4.5公里。',
    '汛期施工需特别注意安全', 1, 1);

-- -----------------------------------------
-- biz_team (班组)
-- -----------------------------------------
INSERT INTO `biz_team` (`id`, `team_name`, `leader`, `leader_phone`, `worker_count`, `status`, `remark`, `create_by`, `update_by`) VALUES
(1, '施工一队', '李施工', '13822222222', 5, 1, '主要负责建筑主体结构施工', 1, 1),
(2, '施工二队', '王工头', '13966666666', 5, 1, '负责市政及道路工程施工', 1, 1),
(3, '装修队',   '陈技师', '13977777777', 3, 1, '负责装修装饰工程施工', 1, 1);

-- -----------------------------------------
-- biz_worker (工人)
-- -----------------------------------------
INSERT INTO `biz_worker` (`id`, `worker_name`, `phone`, `id_card`, `work_type`, `level`, `team_id`, `project_id`, `status`, `entry_date`, `remark`, `create_by`, `update_by`) VALUES
(1,  '张工', '13910001001', '310101199001011234', 'woodworker',  '高级', 1, 1, 1, '2024-01-20', '资深木工', 1, 1),
(2,  '李工', '13910001002', '310102199105052345', 'steel_worker', '中级', 1, 1, 1, '2024-01-20', '钢筋工', 1, 1),
(3,  '王工', '13910001003', '310103198810103456', 'concrete',    '高级', 1, 1, 1, '2024-01-22', '混凝土工', 1, 1),
(4,  '赵工', '13910001004', '310104199208084567', 'electrician', '中级', 1, 1, 1, '2024-02-01', '电工', 1, 1),
(5,  '刘工', '13910001005', '310105199312125678', 'welder',      '高级', 1, 1, 1, '2024-02-10', '焊工', 1, 1),
(6,  '杨工', '13910001006', '310106199507076789', 'general',     '初级', 2, 3, 1, '2024-03-01', '普工', 1, 1),
(7,  '周工', '13910001007', '310107199606068890', 'general',     '初级', 2, 3, 1, '2024-03-01', '普工', 1, 1),
(8,  '吴工', '13910001008', '310108198811119001', 'scaffolder',  '中级', 2, 3, 1, '2024-03-05', '架子工', 1, 1),
(9,  '黄工', '13910001009', '310109199010101112', 'concrete',    '中级', 2, 5, 1, '2024-03-15', '混凝土工', 1, 1),
(10, '徐工', '13910001010', '310110199212121213', 'welder',      '高级', 2, 5, 1, '2024-03-20', '焊工', 1, 1),
(11, '孙工', '13910001011', '310111199311111314', 'woodworker',  '中级', 3, 2, 1, '2024-06-01', '木工-装修', 1, 1),
(12, '马工', '13910001012', '310112199508081415', 'electrician', '初级', 3, 2, 1, '2024-06-01', '电工-装修', 1, 1);

-- -----------------------------------------
-- biz_attendance (考勤)
-- -----------------------------------------
INSERT INTO `biz_attendance` (`worker_id`, `project_id`, `attendance_date`, `status`, `check_in_time`, `check_out_time`, `work_hours`, `create_by`) VALUES
(1,  1, '2024-05-20', 1, '07:00:00', '17:30:00', 10.50, 3),
(2,  1, '2024-05-20', 1, '07:05:00', '17:35:00', 10.50, 3),
(3,  1, '2024-05-20', 4, '08:15:00', '17:30:00',  9.25, 3),
(4,  1, '2024-05-20', 1, '07:00:00', '17:30:00', 10.50, 3),
(5,  1, '2024-05-20', 2, NULL, NULL,  0.00, 3),
(6,  3, '2024-05-20', 1, '06:50:00', '18:00:00', 11.17, 3),
(7,  3, '2024-05-20', 1, '06:55:00', '18:05:00', 11.17, 3),
(8,  3, '2024-05-20', 1, '07:00:00', '17:30:00', 10.50, 3),
(1,  1, '2024-05-21', 1, '07:02:00', '17:28:00', 10.43, 3),
(2,  1, '2024-05-21', 5, '07:00:00', '15:30:00',  8.50, 3),
(6,  3, '2024-05-21', 3, NULL, NULL,  0.00, 3),
(9,  5, '2024-05-20', 1, '07:00:00', '17:30:00', 10.50, 3),
(10, 5, '2024-05-20', 1, '07:10:00', '17:40:00', 10.50, 3),
(11, 2, '2024-06-10', 1, '07:00:00', '17:30:00', 10.50, 3),
(12, 2, '2024-06-10', 1, '07:05:00', '17:35:00', 10.50, 3);

-- -----------------------------------------
-- biz_material_category (材料分类)
-- -----------------------------------------
INSERT INTO `biz_material_category` (`id`, `category_name`, `parent_id`, `sort_order`, `status`, `remark`, `create_by`, `update_by`) VALUES
(1, '建筑材料',   0, 1, 1, '建筑主体施工用材', 1, 1),
(2, '装饰材料',   0, 2, 1, '装饰装修用材', 1, 1),
(3, '金属材料',   0, 3, 1, '各类金属材料', 1, 1),
(4, '辅助材料',   0, 4, 1, '施工辅助耗材', 1, 1),
(5, '水泥/砂石',  1, 1, 1, NULL, 1, 1),
(6, '钢材/钢筋',  1, 2, 1, NULL, 1, 1);

-- -----------------------------------------
-- biz_material (材料)
-- -----------------------------------------
INSERT INTO `biz_material` (`id`, `material_name`, `material_code`, `category_id`, `specification`, `unit`, `unit_price`, `current_stock`, `min_stock`, `warn_quantity`, `status`, `remark`, `create_by`, `update_by`) VALUES
(1,  '普通硅酸盐水泥',  'MAT-001', 5, 'P.O 42.5',          '吨',     380.00,  120.00,  50.00,  30.00, 1, '海螺水泥', 1, 1),
(2,  '热轧带肋钢筋',    'MAT-002', 6, 'HRB400 Φ12',         '吨',    3850.00,   45.00,  10.00,   5.00, 1, '沙钢集团', 1, 1),
(3,  '中砂',            'MAT-003', 5, '河砂 细度模数2.3-3.0', '立方米',  85.00,  200.00,  50.00,  30.00, 1, NULL, 1, 1),
(4,  '碎石',            'MAT-004', 5, '5-31.5mm 连续粒级',  '立方米',  90.00,  150.00,  50.00,  30.00, 1, NULL, 1, 1),
(5,  '标准砖',          'MAT-005', 1, '240×115×53mm',      '块',       0.45, 50000.00, 10000.00, 5000.00, 1, NULL, 1, 1),
(6,  '商品混凝土',      'MAT-006', 1, 'C30 泵送',           '立方米', 420.00,    0.00,   0.00,   0.00, 1, '即用即送', 1, 1),
(7,  '防水卷材',        'MAT-007', 2, 'SBS II型 3mm',     '平方米',  25.00, 3000.00, 500.00, 300.00, 1, NULL, 1, 1),
(8,  '焊接钢管',        'MAT-008', 3, 'Φ48×3.5mm',         '吨',    4200.00,   20.00,   5.00,   3.00, 1, '脚手架用管', 1, 1),
(9,  '建筑木材',        'MAT-009', 1, '松木 方料',          '立方米',1800.00,   15.00,   5.00,   3.00, 1, NULL, 1, 1),
(10, '预埋件',          'MAT-010', 4, 'M16 镀锌',           '个',      15.00,  500.00, 100.00,  50.00, 1, NULL, 1, 1);

-- -----------------------------------------
-- biz_purchase_order (采购订单)
-- -----------------------------------------
INSERT INTO `biz_purchase_order` (`id`, `order_no`, `material_id`, `category_id`, `project_id`, `quantity`, `unit_price`, `total_amount`, `supplier`, `order_date`, `expected_date`, `status`, `applicant_id`, `applicant_name`, `remark`, `create_by`, `update_by`) VALUES
(1, 'PO-2024-0001', 1, 5, 1, 100.00, 375.00, 37500.00, '海螺水泥销售有限公司',  '2024-03-10', '2024-03-15', 3, 3, '李施工', '水泥采购第一批', 1, 1),
(2, 'PO-2024-0002', 2, 6, 1,  30.00, 3800.00, 114000.00, '沙钢集团上海分公司', '2024-03-12', '2024-03-20', 3, 3, '李施工', '钢筋采购', 1, 1),
(3, 'PO-2024-0003', 7, 2, 2, 2000.00, 24.50, 49000.00, '东方雨虹防水技术有限公司', '2024-05-10', '2024-05-15', 1, 2, '张经理', '防水卷材采购', 1, 1),
(4, 'PO-2024-0004', 6, 1, 3, 150.00, 415.00, 62250.00, '上海建工材料有限公司', '2024-04-01', '2024-04-03', 1, 3, '李施工', 'C30商品混凝土', 1, 1);

-- -----------------------------------------
-- biz_inbound (入库)
-- -----------------------------------------
INSERT INTO `biz_inbound` (`id`, `inbound_no`, `material_id`, `project_id`, `quantity`, `unit_price`, `total_amount`, `supplier`, `warehouse`, `inbound_date`, `operator_id`, `operator_name`, `remark`, `create_by`, `update_by`) VALUES
(1, 'IN-2024-0001', 1, 1, 100.00, 375.00, 37500.00, '海螺水泥销售有限公司',  '1号仓库', '2024-03-16', 3, '李施工', '水泥入库', 1, 1),
(2, 'IN-2024-0002', 2, 1,  30.00, 3800.00, 114000.00, '沙钢集团上海分公司', '1号仓库', '2024-03-21', 3, '李施工', '钢筋入库', 1, 1),
(3, 'IN-2024-0003', 7, 2, 2000.00, 24.50, 49000.00, '东方雨虹防水技术有限公司', '2号仓库', '2024-05-16', 2, '张经理', '防水卷材入库', 1, 1),
(4, 'IN-2024-0004', 3, 1,  80.00, 85.00, 6800.00, '本地砂石供应商', '1号料场', '2024-02-10', 3, '李施工', '中砂入库', 1, 1),
(5, 'IN-2024-0005', 4, 1,  60.00, 90.00, 5400.00, '本地砂石供应商', '1号料场', '2024-02-10', 3, '李施工', '碎石入库', 1, 1);

-- -----------------------------------------
-- biz_outbound (出库)
-- -----------------------------------------
INSERT INTO `biz_outbound` (`id`, `outbound_no`, `material_id`, `project_id`, `quantity`, `unit_price`, `total_amount`, `recipient_name`, `outbound_date`, `usage`, `operator_id`, `operator_name`, `remark`, `create_by`, `update_by`) VALUES
(1, 'OUT-2024-0001', 1, 1, 30.00, 380.00, 11400.00, '李施工', '2024-04-01', '创业大厦主体结构施工使用', 3, '李施工', NULL, 1, 1),
(2, 'OUT-2024-0002', 2, 1, 15.00, 3850.00, 57750.00, '张工', '2024-04-02', '地下室底板钢筋绑扎', 3, '李施工', NULL, 1, 1),
(3, 'OUT-2024-0003', 3, 3, 40.00, 85.00, 3400.00, '杨工', '2024-04-15', '道路基层混合料搅拌', 3, '李施工', NULL, 1, 1),
(4, 'OUT-2024-0004', 8, 1, 5.00, 4200.00, 21000.00, '吴工', '2024-05-01', '外脚手架搭设', 3, '李施工', NULL, 1, 1);

-- -----------------------------------------
-- biz_contract (合同)
-- -----------------------------------------
INSERT INTO `biz_contract` (`id`, `contract_no`, `contract_name`, `project_id`, `contract_type`, `party_a`, `party_b`, `contract_amount`, `signed_date`, `start_date`, `end_date`, `status`, `payment_terms`, `remark`, `create_by`, `update_by`) VALUES
(1, 'HT-2024-0001', '创业大厦主体施工合同', 1, 'engineering',
    '上海建设集团有限公司', '上海建工集团公司',
    35000000.00, '2024-01-10', '2024-01-15', '2025-06-30',
    2, '按工程进度付款：签订合同后支付30%预付款，主体封顶支付40%，竣工验收后支付25%，质保期满支付5%。', '主合同', 1, 1),

(2, 'HT-2024-0002', '市政道路改造工程分包合同', 3, 'subcontract',
    '上海城建市政工程有限公司', '上海通达路桥工程有限公司',
    5000000.00, '2024-02-15', '2024-03-01', '2024-09-30',
    2, '按月结算，每月25日报工程量，次月5日前付款。', '路面工程分包', 1, 1),

(3, 'HT-2024-0003', '阳光花园住宅区劳务用工合同', 2, 'labor',
    '阳光房地产开发有限公司', '上海建工集团公司',
    8000000.00, '2024-03-20', '2024-04-01', '2025-08-31',
    1, '按实际用工人数及工日结算，按月支付。', '劳务用工', 1, 1),

(4, 'HT-2024-0004', '建材集中采购框架合同', 1, 'purchase',
    '上海建工集团公司', '上海建筑材料供应有限公司',
    2000000.00, '2024-01-05', '2024-01-05', '2024-12-31',
    2, '按月结算，次月10日前对账无误后付款。', '框架合同', 1, 1);

-- -----------------------------------------
-- biz_contract_payment (合同收付款)
-- -----------------------------------------
INSERT INTO `biz_contract_payment` (`id`, `contract_id`, `payment_no`, `payment_type`, `amount`, `payment_date`, `payment_method`, `payee_name`, `remark`, `create_by`, `update_by`) VALUES
(1, 1, 'PAY-2024-0001', 1, 10500000.00, '2024-01-15', '银行转账', '上海建工集团公司', '预付款30%', 1, 1),
(2, 1, 'PAY-2024-0002', 2, 14000000.00, '2024-07-20', '银行转账', '上海建设集团有限公司', '主体封顶进度款40%', 1, 1),
(3, 2, 'PAY-2024-0003', 2, 1500000.00, '2024-04-05', '银行转账', '上海通达路桥工程有限公司', '3月份工程款', 1, 1),
(4, 2, 'PAY-2024-0004', 2, 1800000.00, '2024-05-06', '银行转账', '上海通达路桥工程有限公司', '4月份工程款', 1, 1);

-- -----------------------------------------
-- biz_budget (预算)
-- -----------------------------------------
INSERT INTO `biz_budget` (`id`, `project_id`, `budget_type`, `budget_amount`, `actual_amount`, `variance`, `budget_year`, `remark`, `create_by`, `update_by`) VALUES
(1,  1, '人工费', 15000000.00, 10200000.00, 4800000.00,  2024, '创业大厦人工预算', 1, 1),
(2,  1, '材料费', 25000000.00, 15800000.00, 9200000.00,  2024, '创业大厦材料预算', 1, 1),
(3,  1, '设备费',  5000000.00,  3800000.00, 1200000.00,  2024, '创业大厦设备预算', 1, 1),
(4,  1, '管理费',  5000000.00,  2700000.00, 2300000.00,  2024, '创业大厦管理预算', 1, 1),
(5,  3, '人工费',  6000000.00,  4100000.00, 1900000.00,  2024, '市政道路人工预算', 1, 1),
(6,  3, '材料费', 10000000.00,  6500000.00, 3500000.00,  2024, '市政道路材料预算', 1, 1),
(7,  3, '设备费',  2500000.00,  1400000.00, 1100000.00,  2024, '市政道路设备预算', 1, 1),
(8,  3, '管理费',  1500000.00,   800000.00,  700000.00,  2024, '市政道路管理预算', 1, 1),
(9,  4, '人工费', 20000000.00, 18500000.00, 1500000.00,  2024, '泰安桥梁人工预算', 1, 1),
(10, 4, '材料费', 45000000.00, 43000000.00, 2000000.00,  2024, '泰安桥梁材料预算', 1, 1),
(11, 5, '人工费',  5000000.00,  3200000.00, 1800000.00,  2024, '滨河水利人工预算', 1, 1),
(12, 5, '材料费',  7000000.00,  4800000.00, 2200000.00,  2024, '滨河水利材料预算', 1, 1);

-- -----------------------------------------
-- biz_expense (支出)
-- -----------------------------------------
INSERT INTO `biz_expense` (`id`, `project_id`, `expense_no`, `expense_type`, `amount`, `expense_date`, `payee`, `description`, `operator_id`, `operator_name`, `status`, `remark`, `create_by`, `update_by`) VALUES
(1, 1, 'EXP-2024-0001', 'labor_cost',    800000.00, '2024-03-05', '上海建工集团公司', '3月份人工费结算',      3, '李施工', 1, NULL, 1, 1),
(2, 1, 'EXP-2024-0002', 'material_cost', 37500.00,  '2024-03-16', '海螺水泥销售有限公司', '水泥采购支出',     3, '李施工', 1, NULL, 1, 1),
(3, 1, 'EXP-2024-0003', 'equipment_cost', 15000.00, '2024-03-20', '上海机械设备租赁公司', '塔吊租赁费3月',   3, '李施工', 1, NULL, 1, 1),
(4, 1, 'EXP-2024-0004', 'management_cost', 5000.00, '2024-03-25', '上海市建设工程检测中心', '材料检测费用', 2, '张经理', 1, NULL, 1, 1),
(5, 3, 'EXP-2024-0005', 'labor_cost',    300000.00, '2024-04-05', '上海城建市政工程有限公司', '4月份人工费',   3, '李施工', 1, NULL, 1, 1),
(6, 3, 'EXP-2024-0006', 'material_cost', 85000.00,  '2024-04-08', '上海沥青混凝土有限公司', '沥青混合料采购', 3, '李施工', 0, NULL, 1, 1),
(7, 5, 'EXP-2024-0007', 'labor_cost',    200000.00, '2024-04-10', '浙江省水利水电工程局', '河道施工人工费',  2, '张经理', 1, NULL, 1, 1);

-- -----------------------------------------
-- biz_income (收入)
-- -----------------------------------------
INSERT INTO `biz_income` (`id`, `project_id`, `income_no`, `income_type`, `amount`, `income_date`, `payer`, `description`, `operator_id`, `operator_name`, `status`, `remark`, `create_by`, `update_by`) VALUES
(1, 1, 'INC-2024-0001', 'project_payment', 10500000.00, '2024-01-15', '上海建设集团有限公司', '创业大厦进度款（第一期30%）', 5, '赵财务', 1, NULL, 1, 1),
(2, 1, 'INC-2024-0002', 'project_payment', 14000000.00, '2024-07-20', '上海建设集团有限公司', '创业大厦进度款（第二期40%）', 5, '赵财务', 1, NULL, 1, 1),
(3, 3, 'INC-2024-0003', 'project_payment',  5000000.00, '2024-03-05', '上海市杨浦区建设和管理委员会', '市政道路工程进度款', 5, '赵财务', 1, NULL, 1, 1),
(4, 3, 'INC-2024-0004', 'advance_payment',  3000000.00, '2024-01-20', '上海市杨浦区建设和管理委员会', '市政道路工程预付款', 5, '赵财务', 1, NULL, 1, 1),
(5, 4, 'INC-2024-0005', 'warranty',         2500000.00, '2024-09-15', '南京市交通运输局', '泰安桥梁质保金返还', 5, '赵财务', 1, NULL, 1, 1);

-- -----------------------------------------
-- biz_inspection (巡检记录)
-- -----------------------------------------
INSERT INTO `biz_inspection` (`id`, `project_id`, `inspector_id`, `inspector_name`, `inspect_date`, `location`, `content`, `result`, `status`, `remark`, `create_by`) VALUES
(1, 1, 3, '李施工', '2024-05-15', '创业大厦施工现场A区',
    '1. 检查脚手架搭设是否规范\n2. 检查安全网设置情况\n3. 检查临时用电安全\n4. 检查施工人员安全帽佩戴情况',
    '整体施工秩序良好，脚手架搭设基本规范，个别区域安全网有破损需更换，临时用电线路规范敷设，安全帽佩戴率100%。', 1, '破损安全网已安排更换', 3),
(2, 1, 3, '李施工', '2024-05-22', '创业大厦施工现场B区',
    '1. 检查基坑支护情况\n2. 检查塔吊运行状态\n3. 检查材料堆放是否规范\n4. 检查消防设施配备情况',
    '基坑支护结构稳定无变形，塔吊运行正常维护记录完整，材料堆放存在混放问题需整改，消防器材配置齐全但部分灭火器临近有效期需更换。', 0, '责令限期整改', 3);

-- -----------------------------------------
-- biz_safety_issue (安全隐患)
-- -----------------------------------------
INSERT INTO `biz_safety_issue` (`id`, `project_id`, `inspection_id`, `issue_title`, `issue_level`, `description`, `reporter_id`, `reporter_name`, `report_date`, `status`, `deadline`, `assigned_to_id`, `assigned_to_name`, `remark`, `create_by`, `update_by`) VALUES
(1, 1, 2, '材料堆放区域混放存在安全隐患', '中',
    '在B区材料堆放区域检查时发现，钢筋与木料混放在同一区域，且部分材料堆放高度超过2米未采取防倾倒措施。不符合《建筑施工安全检查标准》（JGJ59）相关要求。',
    3, '李施工', '2024-05-22', 1, '2024-05-30', 1, '系统管理员', '需立即整改并复查', 1, 1),
(2, 1, NULL, '临时用电线路老化漏电风险', '高',
    '项目日常安全巡查中发现创业大厦地下室部分临时照明线路绝缘层老化破损，存在漏电风险。该问题涉及施工人员日常作业安全，需高度重视。',
    3, '李施工', '2024-04-10', 3, '2024-04-15', 4, '王资料', '已完成整改并复查通过', 1, 1);

-- -----------------------------------------
-- biz_rectification (整改记录)
-- -----------------------------------------
INSERT INTO `biz_rectification` (`id`, `issue_id`, `project_id`, `rectification_content`, `rectification_date`, `completed_date`, `rectifier_id`, `rectifier_name`, `status`, `reviewer_id`, `reviewer_name`, `review_opinion`, `review_date`, `remark`, `create_by`, `update_by`) VALUES
(1, 2, 1, '1. 更换地下室所有老化破损的临时照明线路\n2. 加装漏电保护器\n3. 对全部临时用电线路进行全面排查\n4. 张贴安全用电警示标识',
    '2024-04-11', '2024-04-14', 3, '李施工', 3, 4, '王资料',
    '经复查，线路已全部更换，漏电保护器安装到位，验收合格。', '2024-04-15', '整改及时，质量合格', 1, 1),
(2, 1, 1, '1. 将钢筋与木料分类分区堆放\n2. 设置材料标识牌\n3. 超高堆放材料降低堆放高度并加设防倾倒支撑\n4. 清理通道，确保消防通道畅通',
    '2024-05-23', NULL, 3, '李施工', 1, NULL, NULL, NULL, NULL, '正在整改中', 1, 1);

-- -----------------------------------------
-- biz_approval_flow (审批流程)
-- -----------------------------------------
INSERT INTO `biz_approval_flow` (`id`, `flow_name`, `flow_code`, `module`, `status`, `remark`, `create_by`, `update_by`) VALUES
(1, '采购审批流程',      'PURCHASE_APPROVAL',       'purchase',   1, '采购订单审批流程：施工员申请->项目经理审批->财务备案', 1, 1),
(2, '支出审批流程',      'EXPENSE_APPROVAL',        'expense',    1, '费用支出审批流程：经办人申请->项目经理审核->财务审批', 1, 1),
(3, '合同签订审批流程',  'CONTRACT_APPROVAL',       'contract',   1, '合同签订审批流程：经办人发起->法务审核->项目经理审批->总经理审批', 1, 1),
(4, '巡检整改审批流程',  'INSPECTION_APPROVAL',     'inspection', 1, '安全巡检整改审批流程：巡检人上报->项目经理指派->责任人整改->复查人验收', 1, 1);

-- -----------------------------------------
-- biz_approval_record (审批记录)
-- -----------------------------------------
INSERT INTO `biz_approval_record` (`id`, `flow_id`, `business_id`, `business_type`, `applicant_id`, `applicant_name`, `apply_date`, `title`, `content`, `current_node`, `status`, `approver_id`, `approver_name`, `approve_time`, `approve_result`, `approve_comment`, `remark`, `create_by`, `update_by`) VALUES
(1, 1, 1, 'purchase', 3, '李施工', '2024-03-10 09:00:00',
    '创业大厦水泥采购申请', '申请采购普通硅酸盐水泥P.O 42.5，数量100吨，预算金额37500元，用于创业大厦主体结构施工。',
    2, 1, 2, '张经理', '2024-03-11 10:30:00', 1, '同意采购，注意控制成本。', NULL, 1, 1),

(2, 1, 3, 'purchase', 2, '张经理', '2024-05-10 14:00:00',
    '阳光花园防水卷材采购申请', '申请采购SBS II型防水卷材2000平方米，预算金额49000元，用于阳光花园住宅区地下室防水施工。',
    1, 1, 2, '张经理', '2024-05-10 14:30:00', 1, '批准，尽快安排采购。', NULL, 1, 1),

(3, 2, 6, 'expense', 3, '李施工', '2024-04-08 08:30:00',
    '市政道路沥青混合料采购支出', '市政道路改造工程需采购沥青混合料，金额85000元。',
    1, 0, NULL, NULL, NULL, 0, NULL, '待项目经理审批', 1, 1),

(4, 3, 1, 'contract', 2, '张经理', '2024-01-05 10:00:00',
    '创业大厦主体施工合同签订审批', '拟与上海建工集团公司签订创业大厦主体施工合同，合同金额3500万元，工期2024年1月15日至2025年6月30日。',
    3, 1, 1, '系统管理员', '2024-01-08 16:00:00', 1, '合同条款已审核，同意签订。', NULL, 1, 1);

-- -----------------------------------------
-- sys_login_log (登录日志)
-- -----------------------------------------
INSERT INTO `sys_login_log` (`id`, `username`, `ip`, `login_time`, `status`, `message`) VALUES
(1, 'admin', '127.0.0.1', '2024-05-22 08:00:00', 1, '登录成功'),
(2, 'zhang', '127.0.0.1', '2024-05-22 08:05:00', 1, '登录成功'),
(3, 'li',    '127.0.0.1', '2024-05-22 08:10:00', 1, '登录成功'),
(4, 'admin', '192.168.1.100', '2024-05-21 20:30:00', 0, '密码错误'),
(5, 'admin', '127.0.0.1', '2024-05-21 08:00:00', 1, '登录成功'),
(6, 'zhang', '192.168.1.101', '2024-05-21 08:30:00', 1, '登录成功');

-- -----------------------------------------
-- sys_operation_log (操作日志)
-- -----------------------------------------
INSERT INTO `sys_operation_log` (`id`, `module`, `operation_type`, `method`, `request_method`, `request_url`, `request_params`, `response_result`, `operator_name`, `operator_id`, `operation_time`, `cost_time`, `ip`, `status`) VALUES
(1, '项目管理', '新增', 'com.project.controller.ProjectController.add()', 'POST', '/api/project', '{"name":"创业大厦建设工程"}', '{"code":200,"message":"操作成功"}', '系统管理员', 1, '2024-01-15 10:00:00', 150, '127.0.0.1', 1),
(2, '用户管理', '修改', 'com.system.controller.UserController.edit()', 'PUT', '/api/system/user', '{"id":2,"realName":"张经理"}', '{"code":200,"message":"操作成功"}', '系统管理员', 1, '2024-01-16 14:30:00', 120, '127.0.0.1', 1),
(3, '巡检管理', '新增', 'com.biz.controller.InspectionController.add()', 'POST', '/api/inspection', '{"projectId":1}', '{"code":200,"message":"操作成功"}', '李施工', 3, '2024-05-15 09:00:00', 200, '192.168.1.102', 1);

-- =============================================
-- Done
-- =============================================
SET FOREIGN_KEY_CHECKS = 1;

-- =============================================
-- Phase 2: Extended tables (added during development)
-- =============================================

-- SQL-1: Approval flow node configuration
DROP TABLE IF EXISTS `biz_approval_node`;
CREATE TABLE `biz_approval_node` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
  `flow_id` BIGINT NOT NULL COMMENT '流程ID',
  `node_name` VARCHAR(100) NOT NULL COMMENT '节点名称',
  `node_order` INT NOT NULL DEFAULT 1 COMMENT '排序号',
  `approver_role_id` BIGINT COMMENT '审批角色ID',
  `approver_user_id` BIGINT COMMENT '指定审批人ID',
  `approver_name` VARCHAR(64) COMMENT '审批人名称',
  `remark` VARCHAR(500) COMMENT '备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT,
  `update_by` BIGINT,
  `deleted` TINYINT DEFAULT 0
) COMMENT '审批流程节点配置';

-- SQL-2: Worker scheduling
DROP TABLE IF EXISTS `biz_work_schedule`;
CREATE TABLE `biz_work_schedule` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
  `worker_id` BIGINT NOT NULL COMMENT '工人ID',
  `project_id` BIGINT COMMENT '项目ID',
  `schedule_date` DATE NOT NULL COMMENT '排班日期',
  `shift_type` VARCHAR(20) DEFAULT 'day' COMMENT '班次: day/night/rest',
  `start_time` TIME COMMENT '上班时间',
  `end_time` TIME COMMENT '下班时间',
  `remark` VARCHAR(200) COMMENT '备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `create_by` BIGINT,
  `deleted` TINYINT DEFAULT 0
) COMMENT '工人排班表';

-- SQL-3: Organization/company archive
DROP TABLE IF EXISTS `sys_organization`;
CREATE TABLE `sys_organization` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
  `org_name` VARCHAR(100) NOT NULL COMMENT '组织名称',
  `org_code` VARCHAR(50) COMMENT '组织编码',
  `leader` VARCHAR(64) COMMENT '负责人',
  `phone` VARCHAR(20) COMMENT '联系电话',
  `address` VARCHAR(255) COMMENT '地址',
  `sort_order` INT DEFAULT 0 COMMENT '排序',
  `status` TINYINT DEFAULT 1 COMMENT '0停用1启用',
  `remark` VARCHAR(500) COMMENT '备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT,
  `update_by` BIGINT,
  `deleted` TINYINT DEFAULT 0
) COMMENT '组织/公司档案';

-- SQL-4: Supplier archive
DROP TABLE IF EXISTS `biz_supplier`;
CREATE TABLE `biz_supplier` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
  `supplier_name` VARCHAR(100) NOT NULL COMMENT '供应商名称',
  `supplier_code` VARCHAR(50) COMMENT '供应商编码',
  `contact_person` VARCHAR(64) COMMENT '联系人',
  `contact_phone` VARCHAR(20) COMMENT '联系电话',
  `address` VARCHAR(255) COMMENT '地址',
  `bank_account` VARCHAR(50) COMMENT '银行账号',
  `tax_no` VARCHAR(50) COMMENT '税号',
  `status` TINYINT DEFAULT 1 COMMENT '0停用1启用',
  `remark` VARCHAR(500) COMMENT '备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT,
  `update_by` BIGINT,
  `deleted` TINYINT DEFAULT 0
) COMMENT '供应商档案';

-- SQL-5: Warehouse archive
DROP TABLE IF EXISTS `biz_warehouse`;
CREATE TABLE `biz_warehouse` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
  `warehouse_name` VARCHAR(100) NOT NULL COMMENT '仓库名称',
  `warehouse_code` VARCHAR(50) COMMENT '仓库编码',
  `address` VARCHAR(255) COMMENT '仓库地址',
  `manager` VARCHAR(64) COMMENT '负责人',
  `phone` VARCHAR(20) COMMENT '联系电话',
  `capacity` VARCHAR(50) COMMENT '库容',
  `status` TINYINT DEFAULT 1 COMMENT '0停用1启用',
  `remark` VARCHAR(500) COMMENT '备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT,
  `update_by` BIGINT,
  `deleted` TINYINT DEFAULT 0
) COMMENT '仓库档案';

-- SQL-6: Project phase planning
DROP TABLE IF EXISTS `biz_project_phase`;
CREATE TABLE `biz_project_phase` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
  `project_id` BIGINT NOT NULL COMMENT '项目ID',
  `phase_name` VARCHAR(100) NOT NULL COMMENT '阶段名称',
  `phase_order` INT NOT NULL DEFAULT 1 COMMENT '排序',
  `start_date` DATE COMMENT '计划开始',
  `end_date` DATE COMMENT '计划结束',
  `actual_start_date` DATE COMMENT '实际开始',
  `actual_end_date` DATE COMMENT '实际结束',
  `progress` INT DEFAULT 0 COMMENT '进度百分比 0-100',
  `status` INT DEFAULT 0 COMMENT '0未开始 1进行中 2已完成',
  `remark` VARCHAR(500) COMMENT '备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT,
  `update_by` BIGINT,
  `deleted` TINYINT DEFAULT 0
) COMMENT '项目阶段计划';

-- SQL-7: Voucher template
DROP TABLE IF EXISTS `biz_voucher_template`;
CREATE TABLE `biz_voucher_template` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
  `template_name` VARCHAR(100) NOT NULL COMMENT '模板名称',
  `template_code` VARCHAR(50) COMMENT '模板编码',
  `business_type` VARCHAR(50) NOT NULL COMMENT '业务类型',
  `dr_subject` VARCHAR(100) COMMENT '借方科目',
  `cr_subject` VARCHAR(100) COMMENT '贷方科目',
  `dr_formula` VARCHAR(200) COMMENT '借方金额公式',
  `cr_formula` VARCHAR(200) COMMENT '贷方金额公式',
  `dr_subject_id` BIGINT COMMENT '借方科目ID',
  `cr_subject_id` BIGINT COMMENT '贷方科目ID',
  `summary_template` VARCHAR(200) COMMENT '摘要模板',
  `status` TINYINT DEFAULT 1 COMMENT '0停用1启用',
  `remark` VARCHAR(500) COMMENT '备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT,
  `update_by` BIGINT,
  `deleted` TINYINT DEFAULT 0
) COMMENT '凭证模板';

-- SQL-8: Accounting voucher
DROP TABLE IF EXISTS `biz_voucher`;
CREATE TABLE `biz_voucher` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
  `voucher_no` VARCHAR(50) NOT NULL COMMENT '凭证号',
  `voucher_date` DATE NOT NULL COMMENT '凭证日期',
  `business_type` VARCHAR(50) COMMENT '业务类型',
  `business_id` BIGINT COMMENT '业务单据ID',
  `summary` VARCHAR(500) COMMENT '摘要',
  `total_amount` DECIMAL(18,2) DEFAULT 0 COMMENT '合计金额',
  `status` TINYINT DEFAULT 1 COMMENT '0草稿1已审核',
  `auditor_id` BIGINT COMMENT '审核人ID',
  `auditor_name` VARCHAR(64) COMMENT '审核人',
  `audit_time` DATETIME COMMENT '审核时间',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT,
  `update_by` BIGINT,
  `deleted` TINYINT DEFAULT 0
) COMMENT '会计凭证';

-- SQL-9: Voucher entry (debit/credit lines)
DROP TABLE IF EXISTS `biz_voucher_entry`;
CREATE TABLE `biz_voucher_entry` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
  `voucher_id` BIGINT NOT NULL COMMENT '凭证ID',
  `entry_order` INT DEFAULT 1 COMMENT '分录序号',
  `direction` VARCHAR(4) NOT NULL COMMENT '借/贷',
  `subject` VARCHAR(100) COMMENT '会计科目',
  `amount` DECIMAL(18,2) NOT NULL COMMENT '金额',
  `summary` VARCHAR(500) COMMENT '摘要',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `deleted` TINYINT DEFAULT 0
) COMMENT '凭证分录';

-- SQL-10: Account subject (chart of accounts)
DROP TABLE IF EXISTS `biz_account_subject`;
CREATE TABLE `biz_account_subject` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
  `parent_id` BIGINT DEFAULT 0 COMMENT '上级科目ID',
  `subject_code` VARCHAR(20) NOT NULL COMMENT '科目编码',
  `subject_name` VARCHAR(100) NOT NULL COMMENT '科目名称',
  `subject_full_name` VARCHAR(200) COMMENT '科目全称',
  `subject_type` VARCHAR(20) COMMENT '资产/负债/权益/成本/损益',
  `direction` VARCHAR(4) DEFAULT '借' COMMENT '余额方向: 借/贷',
  `level` INT DEFAULT 1 COMMENT '科目级别',
  `is_leaf` TINYINT DEFAULT 1 COMMENT '是否末级',
  `is_cash` TINYINT DEFAULT 0 COMMENT '是否现金科目',
  `aux_type` VARCHAR(100) COMMENT '辅助核算类型',
  `sort_order` INT DEFAULT 0 COMMENT '排序',
  `status` TINYINT DEFAULT 1 COMMENT '0停用1启用',
  `remark` VARCHAR(500) COMMENT '备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT,
  `update_by` BIGINT,
  `deleted` TINYINT DEFAULT 0
) COMMENT '会计科目档案';

-- =============================================
-- SQL-11: ALTER TABLE additions for extended fields
-- =============================================

-- Add org_id to sys_user
ALTER TABLE `sys_user` ADD COLUMN `org_id` BIGINT DEFAULT NULL COMMENT '所属组织ID' AFTER `dept_id`;

-- Add org_id to sys_dept
ALTER TABLE `sys_dept` ADD COLUMN `org_id` BIGINT DEFAULT NULL COMMENT '所属组织ID' AFTER `parent_id`;

-- Add org_id to biz_worker
ALTER TABLE `biz_worker` ADD COLUMN `org_id` BIGINT DEFAULT NULL COMMENT '所属组织ID' AFTER `team_id`;

-- Add approval_status to biz_inbound
ALTER TABLE `biz_inbound` ADD COLUMN `approval_status` INT DEFAULT 0 COMMENT '审批状态: 0草稿 1已提交 2已审批 3已驳回';
ALTER TABLE `biz_inbound` ADD COLUMN `workflow_status` VARCHAR(20) DEFAULT 'draft' COMMENT '工作流状态';

-- Add approval_status to biz_outbound
ALTER TABLE `biz_outbound` ADD COLUMN `approval_status` INT DEFAULT 0 COMMENT '审批状态';
ALTER TABLE `biz_outbound` ADD COLUMN `workflow_status` VARCHAR(20) DEFAULT 'draft' COMMENT '工作流状态';

-- Add approval_status to biz_contract_payment
ALTER TABLE `biz_contract_payment` ADD COLUMN `approval_status` INT DEFAULT 0 COMMENT '审批状态';
ALTER TABLE `biz_contract_payment` ADD COLUMN `workflow_status` VARCHAR(20) DEFAULT 'draft' COMMENT '工作流状态';

-- Add workflow_status to biz_expense, biz_income, biz_purchase_order, biz_contract
ALTER TABLE `biz_expense` ADD COLUMN `workflow_status` VARCHAR(20) DEFAULT 'draft' COMMENT '工作流状态';
ALTER TABLE `biz_income` ADD COLUMN `workflow_status` VARCHAR(20) DEFAULT 'draft' COMMENT '工作流状态';
ALTER TABLE `biz_purchase_order` ADD COLUMN `workflow_status` VARCHAR(20) DEFAULT 'draft' COMMENT '工作流状态';
ALTER TABLE `biz_contract` ADD COLUMN `workflow_status` VARCHAR(20) DEFAULT 'draft' COMMENT '工作流状态';

-- Add total_nodes to biz_approval_record
ALTER TABLE `biz_approval_record` ADD COLUMN `total_nodes` INT DEFAULT 1 COMMENT '总节点数' AFTER `current_node`;

-- =============================================
-- Phase 1: 光伏/储能项目扩展表 (18 tables)
-- =============================================

-- ---------- 前期开发 ----------
CREATE TABLE `biz_project_approval` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `project_id` BIGINT NOT NULL,
  `approval_type` VARCHAR(50) DEFAULT NULL COMMENT '发改委备案/环评批复/土地预审/电网接入意见/水保方案/压覆矿/文物',
  `approval_no` VARCHAR(100) DEFAULT NULL COMMENT '批复文号',
  `approval_date` DATE DEFAULT NULL,
  `expiry_date` DATE DEFAULT NULL,
  `issuing_authority` VARCHAR(255) DEFAULT NULL COMMENT '批复机关',
  `status` INT DEFAULT 0 COMMENT '0=办理中 1=已取得 2=过期',
  `attachment_urls` TEXT DEFAULT NULL,
  `remark` VARCHAR(500) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT DEFAULT 0,
  INDEX `idx_project_id` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目审批/备案证照';

CREATE TABLE `biz_grid_connection` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `project_id` BIGINT NOT NULL,
  `connection_type` VARCHAR(50) DEFAULT NULL COMMENT '专线/T接/全额上网/自发自用余电上网',
  `voltage_level` VARCHAR(20) DEFAULT NULL COMMENT '接入电压等级(kV)',
  `substation_name` VARCHAR(255) DEFAULT NULL COMMENT '接入变电站名称',
  `access_capacity` DECIMAL(18,4) DEFAULT NULL COMMENT '接入容量(MW)',
  `grid_company` VARCHAR(255) DEFAULT NULL COMMENT '电网公司名称',
  `access_agreement_date` DATE DEFAULT NULL COMMENT '接入协议签订日',
  `grid_connection_date` DATE DEFAULT NULL COMMENT '计划并网日期',
  `status` INT DEFAULT 0 COMMENT '0=未申请 1=已受理 2=方案批复 3=协议签订 4=已并网',
  `remark` VARCHAR(500) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT DEFAULT 0,
  INDEX `idx_project_id` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='电网接入管理';

-- ---------- 设计阶段 ----------
CREATE TABLE `biz_design_drawing` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `project_id` BIGINT NOT NULL,
  `drawing_no` VARCHAR(100) DEFAULT NULL COMMENT '图纸编号',
  `drawing_name` VARCHAR(255) DEFAULT NULL,
  `drawing_type` VARCHAR(50) DEFAULT NULL COMMENT '总图/电气/结构/土建/暖通/给排水/消防',
  `version_no` VARCHAR(20) DEFAULT 'V1',
  `status` INT DEFAULT 0 COMMENT '0=设计中 1=待审核 2=已批准 3=已作废',
  `designer_id` BIGINT DEFAULT NULL,
  `reviewer_id` BIGINT DEFAULT NULL,
  `design_date` DATE DEFAULT NULL,
  `review_date` DATE DEFAULT NULL,
  `file_path` VARCHAR(500) DEFAULT NULL,
  `remark` VARCHAR(500) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT DEFAULT 0,
  UNIQUE KEY `uk_drawing_no` (`drawing_no`),
  INDEX `idx_project_id` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设计图纸管理';

CREATE TABLE `biz_technical_spec` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `project_id` BIGINT NOT NULL,
  `spec_no` VARCHAR(100) DEFAULT NULL,
  `spec_name` VARCHAR(255) DEFAULT NULL,
  `equipment_type` VARCHAR(50) DEFAULT NULL COMMENT '光伏组件/逆变器/支架/箱变/储能电池/PCS/BMS/EMS/开关柜/电缆',
  `spec_content` TEXT DEFAULT NULL,
  `attachment_urls` TEXT DEFAULT NULL,
  `prepared_by_id` BIGINT DEFAULT NULL,
  `approved_by_id` BIGINT DEFAULT NULL,
  `prepared_date` DATE DEFAULT NULL,
  `approved_date` DATE DEFAULT NULL,
  `status` INT DEFAULT 0 COMMENT '0=草稿 1=审批中 2=已发布',
  `remark` VARCHAR(500) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT DEFAULT 0,
  UNIQUE KEY `uk_spec_no` (`spec_no`),
  INDEX `idx_project_id` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备技术规范书';

-- ---------- 采购招标 ----------
CREATE TABLE `biz_bidding` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `project_id` BIGINT NOT NULL,
  `bid_no` VARCHAR(100) DEFAULT NULL COMMENT '招标编号',
  `bid_name` VARCHAR(255) DEFAULT NULL,
  `bid_type` VARCHAR(50) DEFAULT NULL COMMENT '设备采购/施工总包/勘测设计/监理服务',
  `bid_scope` TEXT DEFAULT NULL COMMENT '招标范围',
  `bid_amount` DECIMAL(18,2) DEFAULT NULL COMMENT '招标控制价',
  `open_date` DATE DEFAULT NULL COMMENT '开标日期',
  `close_date` DATE DEFAULT NULL COMMENT '投标截止日期',
  `bid_status` INT DEFAULT 0 COMMENT '0=准备中 1=公告期 2=开标 3=评标 4=定标 5=合同签订',
  `winner_bidder` VARCHAR(255) DEFAULT NULL COMMENT '中标单位',
  `contract_amount` DECIMAL(18,2) DEFAULT NULL COMMENT '中标金额',
  `attachment_urls` TEXT DEFAULT NULL,
  `remark` VARCHAR(500) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT DEFAULT 0,
  UNIQUE KEY `uk_bid_no` (`bid_no`),
  INDEX `idx_project_id` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='招投标管理';

CREATE TABLE `biz_station_area` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `project_id` BIGINT NOT NULL,
  `area_name` VARCHAR(100) NOT NULL COMMENT '站区/方阵名称',
  `area_code` VARCHAR(64) DEFAULT NULL COMMENT '编号(A区/B区/C区/1#方阵)',
  `area_type` VARCHAR(50) DEFAULT NULL COMMENT '光伏方阵/升压站/储能区/办公区/进场道路',
  `total_capacity` DECIMAL(18,4) DEFAULT NULL COMMENT '装机容量(MWp)',
  `panel_count` INT DEFAULT NULL COMMENT '组件数量',
  `inverter_count` INT DEFAULT NULL COMMENT '逆变器数量',
  `bracket_type` VARCHAR(50) DEFAULT NULL COMMENT '固定支架/平单轴/斜单轴/双轴/柔性支架',
  `land_area` DECIMAL(18,4) DEFAULT NULL COMMENT '占地面积(亩)',
  `construction_status` INT DEFAULT 0 COMMENT '0=未开工 1=场平 2=基础施工 3=支架安装 4=组件安装 5=电气安装 6=已完工',
  `planned_start` DATE DEFAULT NULL,
  `planned_end` DATE DEFAULT NULL,
  `actual_start` DATE DEFAULT NULL,
  `actual_end` DATE DEFAULT NULL,
  `remark` VARCHAR(500) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT DEFAULT 0,
  INDEX `idx_project_id` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='站区/方阵管理';

CREATE TABLE `biz_equipment_inspection` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `project_id` BIGINT NOT NULL,
  `equipment_type` VARCHAR(50) DEFAULT NULL COMMENT '组件/逆变器/支架/箱变/储能电池/PCS/开关柜/电缆',
  `batch_no` VARCHAR(100) DEFAULT NULL,
  `order_no` VARCHAR(100) DEFAULT NULL COMMENT '采购单号',
  `supplier_id` BIGINT DEFAULT NULL,
  `manufacturer` VARCHAR(255) DEFAULT NULL,
  `quantity` INT DEFAULT NULL,
  `inspection_date` DATE DEFAULT NULL,
  `inspector_id` BIGINT DEFAULT NULL,
  `inspector_name` VARCHAR(64) DEFAULT NULL,
  `inspection_result` INT DEFAULT 0 COMMENT '0=待检 1=合格 2=不合格 3=让步接收',
  `inspection_report` TEXT DEFAULT NULL,
  `attachment_urls` TEXT DEFAULT NULL,
  `remark` VARCHAR(500) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT DEFAULT 0,
  INDEX `idx_project_id` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备监造/出厂验收';

CREATE TABLE `biz_component_register` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `project_id` BIGINT NOT NULL,
  `station_area_id` BIGINT DEFAULT NULL COMMENT '关联方阵',
  `component_type` VARCHAR(50) DEFAULT NULL COMMENT '光伏组件/储能电池模组/PCS/逆变器',
  `brand` VARCHAR(100) DEFAULT NULL,
  `model` VARCHAR(100) DEFAULT NULL,
  `serial_no` VARCHAR(100) DEFAULT NULL COMMENT '出厂序列号',
  `barcode` VARCHAR(100) DEFAULT NULL COMMENT '条码',
  `rated_power` DECIMAL(10,2) DEFAULT NULL COMMENT '额定功率(W)',
  `production_date` DATE DEFAULT NULL,
  `arrival_date` DATE DEFAULT NULL COMMENT '进场日期',
  `warehouse_id` BIGINT DEFAULT NULL,
  `storage_location` VARCHAR(255) DEFAULT NULL COMMENT '存放位置',
  `installation_date` DATE DEFAULT NULL COMMENT '安装日期',
  `install_position` VARCHAR(255) DEFAULT NULL COMMENT '安装位置(方阵-支架-行-列)',
  `status` INT DEFAULT 0 COMMENT '0=在途 1=已进场 2=已安装 3=已并网',
  `qr_code` VARCHAR(500) DEFAULT NULL COMMENT '二维码URL',
  `remark` VARCHAR(500) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT DEFAULT 0,
  UNIQUE KEY `uk_serial_no` (`serial_no`),
  INDEX `idx_project_id` (`project_id`),
  INDEX `idx_station_area_id` (`station_area_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备台账(组件级可追溯)';

-- ---------- 施工进度 ----------
CREATE TABLE `biz_wbs_task` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `project_id` BIGINT NOT NULL,
  `station_area_id` BIGINT DEFAULT NULL COMMENT '关联站区',
  `parent_id` BIGINT DEFAULT 0,
  `task_name` VARCHAR(255) NOT NULL,
  `task_code` VARCHAR(64) DEFAULT NULL,
  `planned_start` DATE DEFAULT NULL,
  `planned_end` DATE DEFAULT NULL,
  `planned_days` INT DEFAULT 0,
  `actual_start` DATE DEFAULT NULL,
  `actual_end` DATE DEFAULT NULL,
  `progress_pct` DECIMAL(5,2) DEFAULT 0,
  `weight` DECIMAL(5,2) DEFAULT 100 COMMENT '占父任务的权重',
  `dependencies` VARCHAR(500) DEFAULT NULL COMMENT '前置任务ID(逗号分隔)',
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
  INDEX `idx_area_id` (`station_area_id`),
  INDEX `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='WBS任务分解';

CREATE TABLE `biz_milestone` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `project_id` BIGINT NOT NULL,
  `name` VARCHAR(255) NOT NULL,
  `planned_date` DATE NOT NULL,
  `actual_date` DATE DEFAULT NULL,
  `milestone_type` VARCHAR(50) DEFAULT NULL COMMENT '开工/基础完成/组件安装完成/电气安装完成/并网/竣工',
  `status` INT DEFAULT 0 COMMENT '0=待完成 1=已完成 2=已延期',
  `sort_order` INT DEFAULT 0,
  `remark` VARCHAR(500) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT DEFAULT 0,
  INDEX `idx_project_id` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目里程碑';

CREATE TABLE `biz_construction_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `project_id` BIGINT NOT NULL,
  `station_area_id` BIGINT DEFAULT NULL,
  `log_date` DATE NOT NULL,
  `weather` VARCHAR(50) DEFAULT NULL,
  `temperature` VARCHAR(20) DEFAULT NULL,
  `worker_count` INT DEFAULT 0 COMMENT '施工人数',
  `equipment_count` INT DEFAULT 0 COMMENT '施工机械台数',
  `work_content` TEXT DEFAULT NULL COMMENT '当日工作内容',
  `material_used` TEXT DEFAULT NULL COMMENT '当日材料消耗',
  `safety_incident` TEXT DEFAULT NULL COMMENT '安全事件',
  `quality_issue` TEXT DEFAULT NULL COMMENT '质量问题',
  `next_day_plan` TEXT DEFAULT NULL COMMENT '明日计划',
  `recorder_id` BIGINT DEFAULT NULL,
  `recorder_name` VARCHAR(64) DEFAULT NULL,
  `remark` VARCHAR(500) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT DEFAULT 0,
  INDEX `idx_project_id` (`project_id`),
  INDEX `idx_log_date` (`log_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='施工日志';

-- ---------- 并网验收 ----------
CREATE TABLE `biz_grid_test` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `project_id` BIGINT NOT NULL,
  `test_name` VARCHAR(255) DEFAULT NULL,
  `test_type` VARCHAR(50) DEFAULT NULL COMMENT '并网检测/涉网试验/性能测试/电能质量/AGC/AVC/一次调频/低电压穿越',
  `test_standard` VARCHAR(255) DEFAULT NULL COMMENT '试验标准',
  `planned_date` DATE DEFAULT NULL,
  `actual_date` DATE DEFAULT NULL,
  `test_organization` VARCHAR(255) DEFAULT NULL COMMENT '试验单位',
  `test_result` INT DEFAULT 0 COMMENT '0=待测 1=测试中 2=合格 3=不合格',
  `test_report` TEXT DEFAULT NULL,
  `attachment_urls` TEXT DEFAULT NULL,
  `responsible_id` BIGINT DEFAULT NULL,
  `responsible_name` VARCHAR(64) DEFAULT NULL,
  `remark` VARCHAR(500) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT DEFAULT 0,
  INDEX `idx_project_id` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='并网测试/涉网试验';

CREATE TABLE `biz_quality_acceptance` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `project_id` BIGINT NOT NULL,
  `station_area_id` BIGINT DEFAULT NULL,
  `acceptance_type` VARCHAR(50) DEFAULT NULL COMMENT '分项工程/分部工程/单位工程/竣工验收/并网前验收',
  `acceptance_item` VARCHAR(255) DEFAULT NULL COMMENT '验收项目',
  `acceptance_standard` TEXT DEFAULT NULL COMMENT '验收标准',
  `planned_date` DATE DEFAULT NULL,
  `actual_date` DATE DEFAULT NULL,
  `acceptance_result` INT DEFAULT 0 COMMENT '0=待验 1=合格 2=不合格需整改',
  `rectification_deadline` DATE DEFAULT NULL COMMENT '整改期限',
  `acceptance_org` VARCHAR(255) DEFAULT NULL COMMENT '验收单位',
  `inspector_names` VARCHAR(500) DEFAULT NULL COMMENT '验收人员(逗号分隔)',
  `attachment_urls` TEXT DEFAULT NULL,
  `remark` VARCHAR(500) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT DEFAULT 0,
  INDEX `idx_project_id` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='质检验收管理';

-- ---------- 风险与变更 ----------
CREATE TABLE `biz_risk_register` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `project_id` BIGINT NOT NULL,
  `risk_no` VARCHAR(64) DEFAULT NULL,
  `risk_title` VARCHAR(255) NOT NULL,
  `risk_category` VARCHAR(50) DEFAULT NULL COMMENT '技术/进度/成本/安全/政策/环境/供应链',
  `risk_description` TEXT DEFAULT NULL,
  `probability` INT DEFAULT NULL COMMENT '概率 1-5',
  `impact` INT DEFAULT NULL COMMENT '影响 1-5',
  `risk_level` VARCHAR(10) DEFAULT NULL COMMENT '高/中/低(自动计算)',
  `mitigation_plan` TEXT DEFAULT NULL COMMENT '预防措施',
  `contingency_plan` TEXT DEFAULT NULL COMMENT '应急预案',
  `owner_id` BIGINT DEFAULT NULL,
  `owner_name` VARCHAR(64) DEFAULT NULL,
  `identified_by_id` BIGINT DEFAULT NULL,
  `identified_by_name` VARCHAR(64) DEFAULT NULL,
  `identified_date` DATE DEFAULT NULL,
  `due_date` DATE DEFAULT NULL COMMENT '应处理日期',
  `resolved_date` DATE DEFAULT NULL,
  `status` INT DEFAULT 0 COMMENT '0=已识别 1=评估中 2=处理中 3=已关闭',
  `remark` VARCHAR(500) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT DEFAULT 0,
  INDEX `idx_project_id` (`project_id`),
  INDEX `idx_risk_level` (`risk_level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='风险登记册';

CREATE TABLE `biz_change_order` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `project_id` BIGINT NOT NULL,
  `change_no` VARCHAR(64) DEFAULT NULL,
  `change_type` VARCHAR(50) DEFAULT NULL COMMENT '设计变更/现场签证/合同变更/范围变更',
  `change_reason` TEXT DEFAULT NULL,
  `change_content` TEXT DEFAULT NULL,
  `original_amount` DECIMAL(18,2) DEFAULT 0,
  `change_amount` DECIMAL(18,2) DEFAULT 0 COMMENT '变更金额(正增负减)',
  `affect_days` INT DEFAULT 0 COMMENT '影响工期(天)',
  `applicant_id` BIGINT DEFAULT NULL,
  `applicant_name` VARCHAR(64) DEFAULT NULL,
  `apply_date` DATE DEFAULT NULL,
  `approval_flow_id` BIGINT DEFAULT NULL COMMENT '关联审批流',
  `status` INT DEFAULT 0 COMMENT '0=草稿 1=审批中 2=已批准 3=已驳回 4=已执行',
  `attachment_urls` TEXT DEFAULT NULL,
  `remark` VARCHAR(500) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT DEFAULT 0,
  UNIQUE KEY `uk_change_no` (`change_no`),
  INDEX `idx_project_id` (`project_id`),
  INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='变更管理';

-- ---------- 运维阶段 ----------
CREATE TABLE `biz_device_monitor` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `project_id` BIGINT NOT NULL,
  `component_id` BIGINT DEFAULT NULL COMMENT '关联 biz_component_register',
  `monitor_time` DATETIME NOT NULL,
  `dc_voltage` DECIMAL(10,2) DEFAULT NULL COMMENT '直流电压(V)',
  `dc_current` DECIMAL(10,2) DEFAULT NULL COMMENT '直流电流(A)',
  `ac_voltage` DECIMAL(10,2) DEFAULT NULL COMMENT '交流电压(V)',
  `ac_current` DECIMAL(10,2) DEFAULT NULL COMMENT '交流电流(A)',
  `active_power` DECIMAL(10,2) DEFAULT NULL COMMENT '有功功率(kW)',
  `reactive_power` DECIMAL(10,2) DEFAULT NULL COMMENT '无功功率(kVar)',
  `power_factor` DECIMAL(5,3) DEFAULT NULL COMMENT '功率因数',
  `temperature` DECIMAL(5,1) DEFAULT NULL COMMENT '设备温度(°C)',
  `status` INT DEFAULT 0 COMMENT '0=正常 1=告警 2=故障 3=离线',
  `remark` VARCHAR(500) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX `idx_monitor_time` (`monitor_time`),
  INDEX `idx_component` (`component_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备运行监控';

CREATE TABLE `biz_work_ticket` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `project_id` BIGINT NOT NULL,
  `component_id` BIGINT DEFAULT NULL,
  `ticket_no` VARCHAR(64) DEFAULT NULL,
  `ticket_type` VARCHAR(50) DEFAULT NULL COMMENT '故障维修/定期巡检/预防性维护/技改/组件清洗',
  `priority` INT DEFAULT 2 COMMENT '1=紧急 2=高 3=中 4=低',
  `description` TEXT DEFAULT NULL,
  `fault_type` VARCHAR(50) DEFAULT NULL COMMENT '故障类型',
  `creator_id` BIGINT DEFAULT NULL,
  `creator_name` VARCHAR(64) DEFAULT NULL,
  `assignee_id` BIGINT DEFAULT NULL,
  `assignee_name` VARCHAR(64) DEFAULT NULL,
  `created_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `assigned_time` DATETIME DEFAULT NULL,
  `planned_start` DATETIME DEFAULT NULL,
  `planned_end` DATETIME DEFAULT NULL,
  `actual_start` DATETIME DEFAULT NULL,
  `actual_end` DATETIME DEFAULT NULL,
  `resolution` TEXT DEFAULT NULL COMMENT '处理方案',
  `parts_used` TEXT DEFAULT NULL COMMENT '更换备件',
  `status` INT DEFAULT 0 COMMENT '0=待派发 1=处理中 2=已完成 3=已关闭',
  `attachment_urls` TEXT DEFAULT NULL,
  `remark` VARCHAR(500) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT DEFAULT 0,
  UNIQUE KEY `uk_ticket_no` (`ticket_no`),
  INDEX `idx_project_id` (`project_id`),
  INDEX `idx_assignee` (`assignee_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='运维工单';

SET FOREIGN_KEY_CHECKS = 1;

-- =============================================
-- Organization demo data
-- =============================================
INSERT IGNORE INTO sys_organization (id, org_name, org_code, leader, phone, address, sort_order, status, create_by, update_by) VALUES
(1, '建设集团总公司', 'ORG-001', '张总', '13800000001', '上海市浦东新区', 1, 1, 1, 1),
(2, '华东分公司', 'ORG-002', '李总', '13800000002', '浙江省杭州市西湖区', 2, 1, 1, 1),
(3, '华南分公司', 'ORG-003', '王总', '13800000003', '广东省深圳市南山区', 3, 1, 1, 1);
