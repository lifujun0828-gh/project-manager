-- =============================================
-- 光伏/储能工程项目管理系统 - 数据迁移脚本
-- 用途: 将通用建筑工程的种子数据更新为光伏/储能专属数据
-- 执行方式: mysql -u root -p1234qwer engineer_project < update_pv_seed.sql
-- =============================================

-- 1. 更新项目类型字典 (dict_type_id=1)
DELETE FROM `sys_dict_data` WHERE `dict_type_id` = 1;
INSERT INTO `sys_dict_data` (`dict_type_id`, `dict_label`, `dict_value`, `sort_order`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `update_by`) VALUES
(1, '集中式光伏', 'centralized_pv',   1, NULL, 'default', 1, 1, 1, 1),
(1, '分布式光伏', 'distributed_pv',   2, NULL, 'default', 0, 1, 1, 1),
(1, '储能电站',   'energy_storage',   3, NULL, 'default', 0, 1, 1, 1),
(1, '光储一体',   'pv_storage_hybrid',4, NULL, 'default', 0, 1, 1, 1),
(1, '地面电站',   'ground_station',   5, NULL, 'default', 0, 1, 1, 1);

-- 2. 更新合同类型字典 (dict_type_id=4)
DELETE FROM `sys_dict_data` WHERE `dict_type_id` = 4;
INSERT INTO `sys_dict_data` (`dict_type_id`, `dict_label`, `dict_value`, `sort_order`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `update_by`) VALUES
(4, 'EPC总包合同',  'epc_contract',      1, NULL, 'default', 1, 1, 1, 1),
(4, '设备采购合同', 'equipment_purchase', 2, NULL, 'default', 0, 1, 1, 1),
(4, '施工分包合同', 'construction_sub',   3, NULL, 'default', 0, 1, 1, 1),
(4, '设计合同',     'design_contract',    4, NULL, 'default', 0, 1, 1, 1),
(4, '监理合同',     'supervision',        5, NULL, 'default', 0, 1, 1, 1),
(4, '运维合同',     'oms_contract',       6, NULL, 'default', 0, 1, 1, 1),
(4, '劳务合同',     'labor',              7, NULL, 'default', 0, 1, 1, 1);

-- 3. 更新材料分类为光伏/储能专属
DELETE FROM `biz_material_category` WHERE `id` > 0;
INSERT INTO `biz_material_category` (`id`, `category_name`, `parent_id`, `sort_order`, `status`, `remark`, `create_by`, `update_by`) VALUES
(1, '光伏组件',   0, 1, 1, '光伏组件类材料', 1, 1),
(2, '逆变器',     0, 2, 1, '逆变器及配套设备', 1, 1),
(3, '支架系统',   0, 3, 1, '光伏支架及跟踪系统', 1, 1),
(4, '电缆线缆',   0, 4, 1, '电力电缆及通信线缆', 1, 1),
(5, '储能系统',   0, 5, 1, '储能电池及配套设备', 1, 1),
(6, '电气设备',   0, 6, 1, '箱变/开关柜/汇流箱等', 1, 1),
(7, '辅材耗材',   0, 7, 1, '施工辅助材料及耗材', 1, 1),
-- 子分类
(8,  '单晶组件',     1, 1, 1, NULL, 1, 1),
(9,  '多晶组件',     1, 2, 1, NULL, 1, 1),
(10, '薄膜组件',     1, 3, 1, NULL, 1, 1),
(11, '组串式逆变器', 2, 1, 1, NULL, 1, 1),
(12, '集中式逆变器', 2, 2, 1, NULL, 1, 1),
(13, '固定支架',     3, 1, 1, NULL, 1, 1),
(14, '跟踪支架',     3, 2, 1, NULL, 1, 1),
(15, '直流电缆',     4, 1, 1, NULL, 1, 1),
(16, '交流电缆',     4, 2, 1, NULL, 1, 1),
(17, '锂电池储能',   5, 1, 1, NULL, 1, 1),
(18, 'PCS变流器',   5, 2, 1, NULL, 1, 1),
(19, 'BMS电池管理', 5, 3, 1, NULL, 1, 1),
(20, 'EMS能源管理', 5, 4, 1, NULL, 1, 1),
(21, '箱变',         6, 1, 1, NULL, 1, 1),
(22, '开关柜',       6, 2, 1, NULL, 1, 1),
(23, '汇流箱',       6, 3, 1, NULL, 1, 1),
(24, '螺栓/紧固件',  7, 1, 1, NULL, 1, 1),
(25, '桥架/线槽',   7, 2, 1, NULL, 1, 1);

-- 4. 新增审批流模板
DELETE FROM `biz_approval_flow` WHERE `id` > 0;
INSERT INTO `biz_approval_flow` (`id`, `flow_name`, `flow_code`, `module`, `status`, `remark`, `create_by`, `update_by`) VALUES
(1, '开工报审流程',           'CONSTRUCTION_START',   'construction', 1, '施工单位申请开工→监理审核→项目经理审批', 1, 1),
(2, '施工组织设计审批流程',   'CONSTRUCTION_PLAN',    'design',       1, '编制施工方案→技术负责人审核→项目经理审批', 1, 1),
(3, '并网申请审批流程',       'GRID_CONNECTION',      'grid',         1, '提交并网申请→电网公司受理→方案批复→协议签订→并网验收', 1, 1),
(4, '设计变更审批流程',       'DESIGN_CHANGE',        'change',       1, '提出变更→设计审核→成本评估→项目经理审批', 1, 1),
(5, '采购审批流程',           'PURCHASE_APPROVAL',    'procurement',  1, '采购申请→项目经理审批→财务备案', 1, 1),
(6, '支出审批流程',           'EXPENSE_APPROVAL',     'finance',      1, '费用申请→项目经理审核→财务审批', 1, 1),
(7, '合同签订审批流程',       'CONTRACT_APPROVAL',    'contract',     1, '合同起草→法务审核→项目经理审批→总经理审批', 1, 1),
(8, '并网测试审批流程',       'GRID_TEST',            'grid',         1, '测试申请→技术审核→试验执行→结果审批', 1, 1),
(9, '运维工单审批流程',       'WORK_TICKET',          'ops',          1, '工单创建→派发→执行→验收关闭', 1, 1);

-- 5. 更新字典类型描述
UPDATE `sys_dict_type` SET `remark` = '光伏/储能项目类型' WHERE `id` = 1;
UPDATE `sys_dict_type` SET `remark` = '光伏/储能合同类型' WHERE `id` = 4;

-- =============================================
-- 验证SQL
-- SELECT * FROM sys_dict_data WHERE dict_type_id IN (1,4) ORDER BY dict_type_id, sort_order;
-- SELECT * FROM biz_material_category ORDER BY parent_id, sort_order;
-- SELECT * FROM biz_approval_flow ORDER BY id;
-- =============================================
