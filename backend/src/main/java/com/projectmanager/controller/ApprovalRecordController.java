package com.projectmanager.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.projectmanager.common.PageResult;
import com.projectmanager.common.Result;
import com.projectmanager.common.annotation.Log;
import com.projectmanager.entity.approval.ApprovalNode;
import com.projectmanager.entity.approval.ApprovalRecord;
import com.projectmanager.mapper.ApprovalFlowMapper;
import com.projectmanager.mapper.ApprovalNodeMapper;
import com.projectmanager.mapper.UserRoleMapper;
import com.projectmanager.security.UserDetailsServiceImpl;
import com.projectmanager.security.UserDetailsServiceImpl.LoginUser;
import com.projectmanager.service.ApprovalRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/biz/approval")
@RequiredArgsConstructor
public class ApprovalRecordController {

    private final ApprovalRecordService approvalRecordService;
    private final ApprovalNodeMapper approvalNodeMapper;
    private final ApprovalFlowMapper approvalFlowMapper;
    private final UserRoleMapper userRoleMapper;

    @GetMapping("/todo")
    public Result<PageResult<ApprovalRecord>> todo(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        LoginUser loginUser = getCurrentUser();
        IPage<ApprovalRecord> iPage = approvalRecordService.getTodoList(loginUser.getUser().getId(), page, size);
        return Result.ok(PageResult.of(iPage));
    }

    @GetMapping("/done")
    public Result<PageResult<ApprovalRecord>> done(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        LoginUser loginUser = getCurrentUser();
        IPage<ApprovalRecord> iPage = approvalRecordService.getDoneList(loginUser.getUser().getId(), page, size);
        return Result.ok(PageResult.of(iPage));
    }

    @GetMapping("/my")
    public Result<PageResult<ApprovalRecord>> my(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        LoginUser loginUser = getCurrentUser();
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<ApprovalRecord> wrapper =
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
        wrapper.eq(ApprovalRecord::getApplicantId, loginUser.getUser().getId());
        wrapper.orderByDesc(ApprovalRecord::getCreateTime);
        IPage<ApprovalRecord> iPage = approvalRecordService.page(new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page, size), wrapper);
        for (ApprovalRecord r : iPage.getRecords()) {
            if (r.getFlowId() != null) {
                var flow = approvalFlowMapper.selectById(r.getFlowId());
                if (flow != null) r.setFlowName(flow.getFlowName());
            }
        }
        return Result.ok(PageResult.of(iPage));
    }

    @GetMapping("/{id}")
    public Result<ApprovalRecord> getById(@PathVariable Long id) {
        return Result.ok(approvalRecordService.getById(id));
    }

    @GetMapping("/nodes/{flowId}")
    public Result<List<ApprovalNode>> getFlowNodes(@PathVariable Long flowId) {
        return Result.ok(approvalNodeMapper.selectByFlowId(flowId));
    }

    @Log("提交审批")
    @PostMapping
    public Result<Void> save(@RequestBody ApprovalRecord record) {
        LoginUser loginUser = getCurrentUser();
        record.setApplicantId(loginUser.getUser().getId());
        record.setApplicantName(loginUser.getUser().getRealName());
        record.setStatus(0);
        record.setCurrentNode(0);

        if (record.getFlowId() != null) {
            List<ApprovalNode> nodes = approvalNodeMapper.selectByFlowId(record.getFlowId());
            record.setTotalNodes(nodes.size());
            if (!nodes.isEmpty()) {
                ApprovalNode firstNode = nodes.get(0);
                Long approverId = resolveApproverId(firstNode);
                String approverName = resolveApproverName(firstNode);
                record.setApproverId(approverId);
                record.setApproverName(approverName);
                record.setCurrentNode(0);
            }
        }
        approvalRecordService.save(record);
        return Result.ok();
    }

    @Log("审批操作")
    @PostMapping("/approve/{id}")
    public Result<Void> approve(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        Integer result = Integer.valueOf(params.get("result").toString());
        String comment = (String) params.get("comment");
        approvalRecordService.approve(id, result, comment);
        return Result.ok();
    }

    private LoginUser getCurrentUser() {
        return (LoginUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    private Long resolveApproverId(ApprovalNode node) {
        if (node.getApproverUserId() != null) return node.getApproverUserId();
        if (node.getApproverRoleId() != null) {
            return userRoleMapper.selectUserIdByRoleId(node.getApproverRoleId());
        }
        return null;
    }

    private String resolveApproverName(ApprovalNode node) {
        if (node.getApproverName() != null && !node.getApproverName().isEmpty()) return node.getApproverName();
        if (node.getApproverRoleId() != null) {
            return "角色审批人";
        }
        return "未指定";
    }
}
