package com.projectmanager.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.projectmanager.common.exception.BusinessException;
import com.projectmanager.entity.approval.ApprovalNode;
import com.projectmanager.entity.approval.ApprovalRecord;
import com.projectmanager.mapper.ApprovalFlowMapper;
import com.projectmanager.mapper.ApprovalNodeMapper;
import com.projectmanager.mapper.ApprovalRecordMapper;
import com.projectmanager.mapper.UserRoleMapper;
import com.projectmanager.service.ApprovalRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ApprovalRecordServiceImpl extends ServiceImpl<ApprovalRecordMapper, ApprovalRecord> implements ApprovalRecordService {

    private final ApprovalRecordMapper approvalRecordMapper;
    private final ApprovalNodeMapper approvalNodeMapper;
    private final ApprovalFlowMapper approvalFlowMapper;
    private final UserRoleMapper userRoleMapper;
    private final JdbcTemplate jdbcTemplate;

    @Override
    public IPage<ApprovalRecord> getTodoList(Long userId, Integer page, Integer size) {
        Page<ApprovalRecord> p = new Page<>(page != null ? page : 1, size != null ? size : 10);
        LambdaQueryWrapper<ApprovalRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ApprovalRecord::getApproverId, userId)
                .eq(ApprovalRecord::getStatus, 0)
                .orderByDesc(ApprovalRecord::getCreateTime);
        IPage<ApprovalRecord> result = approvalRecordMapper.selectPage(p, wrapper);
        for (ApprovalRecord r : result.getRecords()) {
            if (r.getFlowId() != null) {
                var flow = approvalFlowMapper.selectById(r.getFlowId());
                if (flow != null) r.setFlowName(flow.getFlowName());
            }
        }
        return result;
    }

    @Override
    public IPage<ApprovalRecord> getDoneList(Long userId, Integer page, Integer size) {
        Page<ApprovalRecord> p = new Page<>(page != null ? page : 1, size != null ? size : 10);
        LambdaQueryWrapper<ApprovalRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ApprovalRecord::getApproverId, userId)
                .in(ApprovalRecord::getStatus, 1, 2)
                .orderByDesc(ApprovalRecord::getApproveTime);
        IPage<ApprovalRecord> result = approvalRecordMapper.selectPage(p, wrapper);
        for (ApprovalRecord r : result.getRecords()) {
            if (r.getFlowId() != null) {
                var flow = approvalFlowMapper.selectById(r.getFlowId());
                if (flow != null) r.setFlowName(flow.getFlowName());
            }
        }
        return result;
    }

    @Override
    @Transactional
    public void approve(Long id, Integer result, String comment) {
        ApprovalRecord record = approvalRecordMapper.selectById(id);
        if (record == null) {
            throw new BusinessException("审批记录不存在");
        }

        String docType = record.getBusinessType();
        Long docId = record.getBusinessId();

        if (result == 2) {
            record.setStatus(2);
            record.setApproveResult(result);
            record.setApproveComment(comment);
            record.setApproveTime(LocalDateTime.now());
            approvalRecordMapper.updateById(record);
            syncDocStatus(docType, docId, "rejected");
            return;
        }

        List<ApprovalNode> nodes = approvalNodeMapper.selectByFlowId(record.getFlowId());
        int currentNode = record.getCurrentNode() != null ? record.getCurrentNode() : 0;
        int totalNodes = nodes.size();

        if (totalNodes == 0 || currentNode >= totalNodes) {
            record.setStatus(1);
            record.setApproveResult(1);
            record.setApproveComment(comment);
            record.setApproveTime(LocalDateTime.now());
            approvalRecordMapper.updateById(record);
            syncDocStatus(docType, docId, "approved");
            return;
        }

        if (currentNode + 1 >= totalNodes) {
            record.setStatus(1);
            record.setTotalNodes(totalNodes);
            record.setCurrentNode(totalNodes);
            record.setApproveResult(1);
            record.setApproveComment(comment);
            record.setApproveTime(LocalDateTime.now());
            approvalRecordMapper.updateById(record);
            syncDocStatus(docType, docId, "approved");
        } else {
            ApprovalNode nextNode = nodes.get(currentNode + 1);
            record.setCurrentNode(currentNode + 1);
            record.setTotalNodes(totalNodes);
            Long nextApproverId = nextNode.getApproverUserId();
            String nextApproverName = nextNode.getApproverName();
            if (nextApproverId == null && nextNode.getApproverRoleId() != null) {
                nextApproverId = userRoleMapper.selectUserIdByRoleId(nextNode.getApproverRoleId());
                nextApproverName = "角色审批人";
            }
            record.setApproverId(nextApproverId);
            record.setApproverName(nextApproverName);
            record.setApproveResult(0);
            record.setApproveComment(comment != null ? comment : "已通过，流转至下一节点");
            record.setApproveTime(LocalDateTime.now());
            approvalRecordMapper.updateById(record);
            syncDocStatus(docType, docId, "in_review");
        }
    }

    private void syncDocStatus(String docType, Long docId, String status) {
        String table; String col;
        if ("project".equals(docType)) { table = "biz_project"; col = "workflow_status"; }
        else if ("contract".equals(docType)) { table = "biz_contract"; col = "workflow_status"; }
        else if ("inbound".equals(docType)) { table = "biz_inbound"; col = "approval_status"; }
        else if ("outbound".equals(docType)) { table = "biz_outbound"; col = "approval_status"; }
        else if ("contract_payment".equals(docType)) { table = "biz_contract_payment"; col = "approval_status"; }
        else if ("purchase".equals(docType)) { table = "biz_purchase_order"; col = "status"; }
        else if ("expense".equals(docType)) { table = "biz_expense"; col = "status"; }
        else if ("income".equals(docType)) { table = "biz_income"; col = "status"; }
        else { return; }

        if ("project".equals(docType) || "contract".equals(docType)) {
            jdbcTemplate.update("UPDATE " + table + " SET " + col + " = ? WHERE id = ?", status, docId);
        } else {
            int intStatus = "approved".equals(status) ? 2 : ("rejected".equals(status) ? 3 : 1);
            jdbcTemplate.update("UPDATE " + table + " SET " + col + " = ? WHERE id = ?", intStatus, docId);
        }
    }
}
