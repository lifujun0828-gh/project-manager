package com.projectmanager.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.projectmanager.common.PageResult;
import com.projectmanager.common.Result;
import com.projectmanager.entity.project.Milestone;
import com.projectmanager.service.MilestoneService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/biz/milestone")
@RequiredArgsConstructor
public class MilestoneController {

    private final MilestoneService milestoneService;

    @GetMapping("/list")
    public Result<PageResult<Milestone>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long projectId) {
        LambdaQueryWrapper<Milestone> wrapper = new LambdaQueryWrapper<>();
        if (projectId != null) wrapper.eq(Milestone::getProjectId, projectId);
        wrapper.orderByDesc(Milestone::getCreateTime);
        Page<Milestone> p = milestoneService.page(new Page<>(page, size), wrapper);
        return Result.ok(PageResult.of(p));
    }

    @GetMapping("/{id}")
    public Result<Milestone> getById(@PathVariable Long id) {
        return Result.ok(milestoneService.getById(id));
    }

    @PostMapping
    public Result<Milestone> save(@RequestBody Milestone record) {
        milestoneService.save(record);
        return Result.ok(record);
    }

    @PutMapping
    public Result<Milestone> update(@RequestBody Milestone record) {
        milestoneService.updateById(record);
        return Result.ok(record);
    }

    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        milestoneService.removeById(id);
        return Result.ok("删除成功");
    }
}
