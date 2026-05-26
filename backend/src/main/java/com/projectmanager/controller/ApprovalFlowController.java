package com.projectmanager.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.projectmanager.common.Result;
import com.projectmanager.common.annotation.Log;
import com.projectmanager.entity.approval.ApprovalFlow;
import com.projectmanager.entity.approval.ApprovalNode;
import com.projectmanager.mapper.ApprovalNodeMapper;
import com.projectmanager.service.ApprovalFlowService;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/biz/approvalFlow")
@RequiredArgsConstructor
public class ApprovalFlowController {

    private final ApprovalFlowService approvalFlowService;
    private final ApprovalNodeMapper approvalNodeMapper;

    @GetMapping("/list")
    public Result<List<ApprovalFlow>> list() {
        return Result.ok(approvalFlowService.list());
    }

    @GetMapping("/{id}")
    public Result<ApprovalFlow> getById(@PathVariable Long id) {
        return Result.ok(approvalFlowService.getById(id));
    }

    @Log("新增审批流程")
    @PostMapping
    public Result<Void> save(@RequestBody ApprovalFlow flow) {
        approvalFlowService.save(flow);
        return Result.ok();
    }

    @Log("更新审批流程")
    @PutMapping
    public Result<Void> update(@RequestBody ApprovalFlow flow) {
        approvalFlowService.updateById(flow);
        return Result.ok();
    }

    @Log("删除审批流程")
    @Transactional
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        approvalFlowService.removeById(id);
        LambdaQueryWrapper<ApprovalNode> nw = new LambdaQueryWrapper<>();
        nw.eq(ApprovalNode::getFlowId, id);
        approvalNodeMapper.delete(nw);
        return Result.ok();
    }

    @GetMapping("/nodes/{flowId}")
    public Result<List<ApprovalNode>> getNodes(@PathVariable Long flowId) {
        return Result.ok(approvalNodeMapper.selectByFlowId(flowId));
    }

    @Log("新增审批节点")
    @PostMapping("/node")
    public Result<Void> saveNode(@RequestBody ApprovalNode node) {
        approvalNodeMapper.insert(node);
        return Result.ok();
    }

    @Log("更新审批节点")
    @PutMapping("/node")
    public Result<Void> updateNode(@RequestBody ApprovalNode node) {
        approvalNodeMapper.updateById(node);
        return Result.ok();
    }

    @Log("删除审批节点")
    @DeleteMapping("/node/{id}")
    public Result<Void> deleteNode(@PathVariable Long id) {
        approvalNodeMapper.deleteById(id);
        return Result.ok();
    }
}
