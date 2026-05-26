package com.projectmanager.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.projectmanager.common.Result;
import com.projectmanager.entity.approval.ApprovalFlow;
import com.projectmanager.entity.approval.ApprovalNode;
import com.projectmanager.entity.approval.ApprovalRecord;
import com.projectmanager.mapper.ApprovalFlowMapper;
import com.projectmanager.mapper.ApprovalNodeMapper;
import com.projectmanager.mapper.ApprovalRecordMapper;
import com.projectmanager.mapper.UserRoleMapper;
import com.projectmanager.security.UserDetailsServiceImpl.LoginUser;
import com.projectmanager.service.ApprovalRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/workflow")
@RequiredArgsConstructor
public class DocumentApprovalController {

    private final ApprovalRecordService approvalRecordService;
    private final ApprovalFlowMapper approvalFlowMapper;
    private final ApprovalNodeMapper approvalNodeMapper;
    private final ApprovalRecordMapper approvalRecordMapper;
    private final UserRoleMapper userRoleMapper;
    private final JdbcTemplate jdbcTemplate;

    @GetMapping("/flows")
    public Result<List<ApprovalFlow>> listFlows() {
        return Result.ok(approvalFlowMapper.selectList(null));
    }

    @PostMapping("/submit")
    @Transactional
    public Result<Map<String,Object>> submit(@RequestBody Map<String,String> params) {
        String docType = params.get("docType");
        Long docId = Long.valueOf(params.get("docId"));
        Long flowId = params.get("flowId") != null ? Long.valueOf(params.get("flowId")) : null;

        LoginUser user = getCurrentUser();

        LambdaQueryWrapper<ApprovalRecord> existW = new LambdaQueryWrapper<>();
        existW.eq(ApprovalRecord::getBusinessType, docType).eq(ApprovalRecord::getBusinessId, docId).eq(ApprovalRecord::getStatus, 0);
        if (approvalRecordMapper.selectCount(existW) > 0) return Result.fail("已存在待审批记录，请先撤回后再提交");

        ApprovalFlow flow = null;
        if (flowId == null) {
            LambdaQueryWrapper<ApprovalFlow> fw = new LambdaQueryWrapper<>();
            fw.eq(ApprovalFlow::getModule, docType).eq(ApprovalFlow::getStatus, 1);
            flow = approvalFlowMapper.selectOne(fw);
            if (flow != null) flowId = flow.getId();
        } else {
            flow = approvalFlowMapper.selectById(flowId);
        }
        if (flowId == null) return Result.fail("未找到对应审批流程模板");

        List<ApprovalNode> nodes = approvalNodeMapper.selectByFlowId(flowId);
        if (nodes.isEmpty()) return Result.fail("审批流程未配置节点");

        String docName = resolveDocName(docType, docId);
        String typeLabel = getTypeLabel(docType);
        String nodeName = flow.getFlowName() != null ? flow.getFlowName() : typeLabel;

        ApprovalRecord record = new ApprovalRecord();
        record.setFlowId(flowId);
        record.setBusinessId(docId);
        record.setBusinessType(docType);
        record.setApplicantId(user.getUser().getId());
        record.setApplicantName(user.getUser().getRealName());
        record.setApplyDate(LocalDateTime.now());
        record.setTitle(docName != null ? "【" + typeLabel + "】" + docName : typeLabel + "审批");
        record.setContent(docName != null ? "提交" + nodeName + "申请：" + docName : "提交" + typeLabel + "审批");
        record.setStatus(0);
        record.setCurrentNode(0);
        record.setTotalNodes(nodes.size());

        ApprovalNode first = nodes.get(0);
        Long approverId = first.getApproverUserId();
        if (approverId == null && first.getApproverRoleId() != null) {
            approverId = userRoleMapper.selectUserIdByRoleId(first.getApproverRoleId());
        }
        record.setApproverId(approverId);
        record.setApproverName(first.getApproverName());
        approvalRecordService.save(record);

        updateDocStatus(docType, docId);

        Map<String,Object> result = new HashMap<>();
        result.put("recordId", record.getId());
        result.put("message", "已提交审批");
        return Result.ok(result);
    }

    private String resolveDocName(String docType, Long docId) {
        String sql; Object[] args;
        switch (docType) {
            case "project": sql = "SELECT name FROM biz_project WHERE id = ?"; args = new Object[]{docId}; break;
            case "contract": sql = "SELECT contract_name FROM biz_contract WHERE id = ?"; args = new Object[]{docId}; break;
            case "inbound": sql = "SELECT CONCAT(warehouse_id, '-', inbound_code) FROM biz_inbound WHERE id = ?"; args = new Object[]{docId}; break;
            case "outbound": sql = "SELECT CONCAT(warehouse_id, '-', outbound_code) FROM biz_outbound WHERE id = ?"; args = new Object[]{docId}; break;
            case "purchase": sql = "SELECT order_code FROM biz_purchase_order WHERE id = ?"; args = new Object[]{docId}; break;
            case "expense": sql = "SELECT CONCAT(expense_type, ' ', CAST(amount AS CHAR)) FROM biz_expense WHERE id = ?"; args = new Object[]{docId}; break;
            case "income": sql = "SELECT CONCAT(income_type, ' ', CAST(amount AS CHAR)) FROM biz_income WHERE id = ?"; args = new Object[]{docId}; break;
            case "contract_payment": sql = "SELECT CONCAT(payment_type, ' ', CAST(amount AS CHAR)) FROM biz_contract_payment WHERE id = ?"; args = new Object[]{docId}; break;
            default: return null;
        }
        try {
            List<String> names = jdbcTemplate.queryForList(sql, String.class, args);
            return names.isEmpty() || names.get(0) == null ? null : names.get(0);
        } catch (Exception e) { return null; }
    }

    private String getTypeLabel(String docType) {
        switch (docType) {
            case "project": return "项目立项";
            case "contract": return "合同审批";
            case "inbound": return "入库";
            case "outbound": return "出库";
            case "purchase": return "采购";
            case "expense": return "支出";
            case "income": return "收入";
            case "contract_payment": return "合同付款";
            default: return docType;
        }
    }

    @PostMapping("/recall")
    @Transactional
    public Result<Map<String,Object>> recall(@RequestBody Map<String,String> params) {
        String docType = params.get("docType");
        Long docId = Long.valueOf(params.get("docId"));
        LambdaQueryWrapper<ApprovalRecord> w = new LambdaQueryWrapper<>();
        w.eq(ApprovalRecord::getBusinessType, docType).eq(ApprovalRecord::getBusinessId, docId).eq(ApprovalRecord::getStatus, 0);
        ApprovalRecord record = approvalRecordMapper.selectOne(w);
        if (record != null) { record.setStatus(3); approvalRecordService.updateById(record); resetDocStatus(docType, docId); }
        Map<String,Object> result = new HashMap<>();
        result.put("message", "已撤回");
        return Result.ok(result);
    }

    @GetMapping("/progress/{docType}/{docId}")
    public Result<Map<String,Object>> progress(@PathVariable String docType, @PathVariable Long docId) {
        LambdaQueryWrapper<ApprovalRecord> w = new LambdaQueryWrapper<>();
        w.eq(ApprovalRecord::getBusinessType, docType).eq(ApprovalRecord::getBusinessId, docId);
        w.orderByDesc(ApprovalRecord::getCreateTime);
        w.last("LIMIT 1");
        ApprovalRecord record = approvalRecordMapper.selectOne(w);

        Map<String,Object> result = new HashMap<>();
        if (record != null) {
            result.put("recordId", record.getId());
            result.put("status", record.getStatus());
            result.put("currentNode", record.getCurrentNode());
            result.put("totalNodes", record.getTotalNodes());
            result.put("approveResult", record.getApproveResult());
            result.put("approveComment", record.getApproveComment());
            result.put("approverName", record.getApproverName());
            result.put("applicantName", record.getApplicantName());
            result.put("applyDate", record.getApplyDate() != null ? record.getApplyDate().toString() : null);
            result.put("approveTime", record.getApproveTime() != null ? record.getApproveTime().toString() : null);
            if (record.getApplyDate() != null && record.getApproveTime() != null) {
                long hours = java.time.Duration.between(record.getApplyDate(), record.getApproveTime()).toHours();
                result.put("durationHours", hours);
            }
            if (record.getFlowId() != null) {
                List<ApprovalNode> nodes = approvalNodeMapper.selectByFlowId(record.getFlowId());
                result.put("nodes", nodes);
            }
            // Get approval history
            LambdaQueryWrapper<ApprovalRecord> hw = new LambdaQueryWrapper<>();
            hw.eq(ApprovalRecord::getBusinessType, docType).eq(ApprovalRecord::getBusinessId, docId).orderByAsc(ApprovalRecord::getCreateTime);
            result.put("history", approvalRecordMapper.selectList(hw));
        }
        return Result.ok(result);
    }

    private void updateDocStatus(String docType, Long docId) {
        String table; String col;
        switch(docType){
            case "inbound": table="biz_inbound"; col="approval_status"; break;
            case "outbound": table="biz_outbound"; col="approval_status"; break;
            case "contract_payment": table="biz_contract_payment"; col="approval_status"; break;
            case "purchase": table="biz_purchase_order"; col="status"; break;
            case "expense": table="biz_expense"; col="status"; break;
            case "income": table="biz_income"; col="status"; break;
            case "project": table="biz_project"; col="workflow_status"; break;
            case "contract": table="biz_contract"; col="workflow_status"; break;
            default: return;
        }
        for (String dt : new String[]{"project", "contract"}) {
            if (dt.equals(docType)) {
                jdbcTemplate.update("UPDATE " + table + " SET " + col + " = 'submitted' WHERE id = ?", docId);
                return;
            }
        }
        jdbcTemplate.update("UPDATE " + table + " SET " + col + " = 1 WHERE id = ?", docId);
    }

    private void resetDocStatus(String docType, Long docId) {
        String table; String col;
        switch(docType){
            case "inbound": table="biz_inbound"; col="approval_status"; break;
            case "outbound": table="biz_outbound"; col="approval_status"; break;
            case "contract_payment": table="biz_contract_payment"; col="approval_status"; break;
            case "purchase": table="biz_purchase_order"; col="status"; break;
            case "expense": table="biz_expense"; col="status"; break;
            case "income": table="biz_income"; col="status"; break;
            case "project": table="biz_project"; col="workflow_status"; break;
            case "contract": table="biz_contract"; col="workflow_status"; break;
            default: return;
        }
        for (String dt : new String[]{"project", "contract"}) {
            if (dt.equals(docType)) {
                jdbcTemplate.update("UPDATE " + table + " SET " + col + " = 'draft' WHERE id = ?", docId);
                return;
            }
        }
        jdbcTemplate.update("UPDATE " + table + " SET " + col + " = 0 WHERE id = ?", docId);
    }

    private LoginUser getCurrentUser() {
        return (LoginUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
}
