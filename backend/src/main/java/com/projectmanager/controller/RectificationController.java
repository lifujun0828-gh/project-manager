package com.projectmanager.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.projectmanager.common.PageResult;
import com.projectmanager.common.Result;
import com.projectmanager.common.annotation.Log;
import com.projectmanager.entity.inspection.Inspection;
import com.projectmanager.entity.inspection.Rectification;
import com.projectmanager.entity.inspection.SafetyIssue;
import com.projectmanager.mapper.InspectionMapper;
import com.projectmanager.mapper.SafetyIssueMapper;
import com.projectmanager.service.RectificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/biz/rectification")
@RequiredArgsConstructor
public class RectificationController {

    private final RectificationService rectificationService;
    private final SafetyIssueMapper safetyIssueMapper;

    @GetMapping("/list")
    public Result<PageResult<Rectification>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long issueId) {
        LambdaQueryWrapper<Rectification> wrapper = new LambdaQueryWrapper<>();
        if (issueId != null) wrapper.eq(Rectification::getIssueId, issueId);
        wrapper.orderByDesc(Rectification::getCreateTime);
        IPage<Rectification> iPage = rectificationService.page(new Page<>(page, size), wrapper);
        return Result.ok(PageResult.of(iPage));
    }

    @GetMapping("/{id}")
    public Result<Rectification> getById(@PathVariable Long id) {
        return Result.ok(rectificationService.getById(id));
    }

    @Log("新增整改")
    @Transactional
    @PostMapping
    public Result<Void> save(@RequestBody Rectification rectification) {
        rectificationService.save(rectification);
        if (rectification.getIssueId() != null) {
            SafetyIssue issue = safetyIssueMapper.selectById(rectification.getIssueId());
            if (issue != null && issue.getStatus() != null && issue.getStatus() < 2) {
                issue.setStatus(1);
                safetyIssueMapper.updateById(issue);
            }
        }
        return Result.ok();
    }

    @Log("更新整改")
    @PutMapping
    public Result<Void> update(@RequestBody Rectification rectification) {
        rectificationService.updateById(rectification);
        return Result.ok();
    }

    @Log("审核整改")
    @Transactional
    @PutMapping("/review/{id}")
    public Result<Void> review(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        Rectification rectification = rectificationService.getById(id);
        String reviewOpinion = (String) params.get("reviewOpinion");
        String resultStr = params.get("result") != null ? params.get("result").toString() : null;

        rectification.setReviewOpinion(reviewOpinion);
        rectification.setReviewDate(LocalDate.now());

        Long reviewerId = params.get("reviewerId") != null ? Long.valueOf(params.get("reviewerId").toString()) : null;
        String reviewerName = (String) params.get("reviewerName");
        if (reviewerId != null) rectification.setReviewerId(reviewerId);
        if (reviewerName != null) rectification.setReviewerName(reviewerName);

        if ("pass".equals(resultStr) || "1".equals(resultStr) || "3".equals(resultStr)) {
            rectification.setStatus(3);
        } else {
            rectification.setStatus(4);
        }
        rectificationService.updateById(rectification);

        if (rectification.getIssueId() != null) {
            SafetyIssue issue = safetyIssueMapper.selectById(rectification.getIssueId());
            if (issue != null) {
                issue.setStatus(rectification.getStatus() == 3 ? 2 : 1);
                safetyIssueMapper.updateById(issue);
            }
        }
        return Result.ok();
    }
}
