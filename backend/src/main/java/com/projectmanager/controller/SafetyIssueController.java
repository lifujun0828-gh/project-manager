package com.projectmanager.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.projectmanager.common.PageResult;
import com.projectmanager.common.Result;
import com.projectmanager.common.annotation.Log;
import com.projectmanager.entity.inspection.Inspection;
import com.projectmanager.entity.inspection.SafetyIssue;
import com.projectmanager.mapper.InspectionMapper;
import com.projectmanager.service.SafetyIssueService;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/biz/safetyIssue")
@RequiredArgsConstructor
public class SafetyIssueController {

    private final SafetyIssueService safetyIssueService;
    private final InspectionMapper inspectionMapper;

    @GetMapping("/list")
    public Result<PageResult<SafetyIssue>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) String issueLevel,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        LambdaQueryWrapper<SafetyIssue> wrapper = new LambdaQueryWrapper<>();
        if (projectId != null) {
            wrapper.eq(SafetyIssue::getProjectId, projectId);
        }
        if (StringUtils.hasText(issueLevel)) {
            wrapper.eq(SafetyIssue::getIssueLevel, issueLevel);
        }
        if (status != null) {
            wrapper.eq(SafetyIssue::getStatus, status);
        }
        if (StringUtils.hasText(startDate)) {
            wrapper.ge(SafetyIssue::getReportDate, startDate);
        }
        if (StringUtils.hasText(endDate)) {
            wrapper.le(SafetyIssue::getReportDate, endDate);
        }
        wrapper.orderByDesc(SafetyIssue::getCreateTime);
        IPage<SafetyIssue> iPage = safetyIssueService.page(new Page<>(page, size), wrapper);
        return Result.ok(PageResult.of(iPage));
    }

    @GetMapping("/{id}")
    public Result<SafetyIssue> getById(@PathVariable Long id) {
        return Result.ok(safetyIssueService.getById(id));
    }

    @Log("新增安全问题")
    @PostMapping
    public Result<Void> save(@RequestBody SafetyIssue issue) {
        issue.setStatus(0);
        safetyIssueService.save(issue);
        if (issue.getInspectionId() != null) {
            Inspection inspection = inspectionMapper.selectById(issue.getInspectionId());
            if (inspection != null && inspection.getStatus() != null && inspection.getStatus() == 0) {
                inspection.setStatus(1);
                inspectionMapper.updateById(inspection);
            }
        }
        return Result.ok();
    }

    @Log("关闭安全问题")
    @PutMapping("/close/{id}")
    public Result<Void> close(@PathVariable Long id) {
        SafetyIssue issue = safetyIssueService.getById(id);
        if (issue != null) {
            issue.setStatus(3);
            safetyIssueService.updateById(issue);
            if (issue.getInspectionId() != null) {
                Inspection inspection = inspectionMapper.selectById(issue.getInspectionId());
                if (inspection != null) {
                    inspection.setStatus(0);
                    inspectionMapper.updateById(inspection);
                }
            }
        }
        return Result.ok();
    }

    @Log("更新安全问题")
    @PutMapping
    public Result<Void> update(@RequestBody SafetyIssue issue) {
        safetyIssueService.updateById(issue);
        return Result.ok();
    }

    @Log("删除安全问题")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        safetyIssueService.removeById(id);
        return Result.ok();
    }

    @GetMapping("/stats/{projectId}")
    public Result<Map<String, Object>> stats(@PathVariable Long projectId) {
        LambdaQueryWrapper<SafetyIssue> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SafetyIssue::getProjectId, projectId);
        List<SafetyIssue> issues = safetyIssueService.list(wrapper);

        Map<String, Long> byLevel = new HashMap<>();
        Map<String, Long> byStatus = new HashMap<>();
        for (SafetyIssue issue : issues) {
            String level = issue.getIssueLevel() != null ? issue.getIssueLevel() : "未知";
            byLevel.merge(level, 1L, Long::sum);
            String statusKey = "status_" + (issue.getStatus() != null ? issue.getStatus() : 0);
            byStatus.merge(statusKey, 1L, Long::sum);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("totalCount", issues.size());
        result.put("countByLevel", byLevel);
        result.put("countByStatus", byStatus);
        return Result.ok(result);
    }
}
