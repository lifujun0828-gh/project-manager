package com.projectmanager.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.projectmanager.common.PageResult;
import com.projectmanager.common.Result;
import com.projectmanager.common.annotation.Log;
import com.projectmanager.entity.inspection.Inspection;
import com.projectmanager.service.InspectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/biz/inspection")
@RequiredArgsConstructor
public class InspectionController {

    private final InspectionService inspectionService;

    @GetMapping("/list")
    public Result<PageResult<Inspection>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) String inspectorName,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String result) {
        LambdaQueryWrapper<Inspection> wrapper = new LambdaQueryWrapper<>();
        if (projectId != null) {
            wrapper.eq(Inspection::getProjectId, projectId);
        }
        if (StringUtils.hasText(inspectorName)) {
            wrapper.like(Inspection::getInspectorName, inspectorName);
        }
        if (StringUtils.hasText(startDate)) {
            wrapper.ge(Inspection::getInspectDate, startDate);
        }
        if (StringUtils.hasText(endDate)) {
            wrapper.le(Inspection::getInspectDate, endDate);
        }
        if (StringUtils.hasText(result)) {
            wrapper.eq(Inspection::getResult, result);
        }
        wrapper.orderByDesc(Inspection::getCreateTime);
        IPage<Inspection> iPage = inspectionService.page(new Page<>(page, size), wrapper);
        return Result.ok(PageResult.of(iPage));
    }

    @GetMapping("/{id}")
    public Result<Inspection> getById(@PathVariable Long id) {
        return Result.ok(inspectionService.getById(id));
    }

    @Log("新增检查")
    @PostMapping
    public Result<Void> save(@RequestBody Inspection inspection) {
        inspectionService.save(inspection);
        return Result.ok();
    }

    @Log("更新检查")
    @PutMapping
    public Result<Void> update(@RequestBody Inspection inspection) {
        inspectionService.updateById(inspection);
        return Result.ok();
    }

    @Log("删除检查")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        inspectionService.removeById(id);
        return Result.ok();
    }
}
