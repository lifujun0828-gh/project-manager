package com.projectmanager.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.projectmanager.common.PageResult;
import com.projectmanager.common.Result;
import com.projectmanager.entity.project.Milestone;
import com.projectmanager.entity.project.WbsTask;
import com.projectmanager.mapper.MilestoneMapper;
import com.projectmanager.mapper.WbsTaskMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/biz/wbs")
@RequiredArgsConstructor
public class WbsTaskController {

    private final WbsTaskMapper wbsTaskMapper;
    private final MilestoneMapper milestoneMapper;

    @GetMapping("/list")
    public Result<PageResult<WbsTask>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "999") Integer size,
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) String taskName,
            @RequestParam(required = false) Integer status) {
        LambdaQueryWrapper<WbsTask> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WbsTask::getProjectId, projectId);
        if (taskName != null && !taskName.isEmpty()) wrapper.like(WbsTask::getTaskName, taskName);
        if (status != null) wrapper.eq(WbsTask::getStatus, status);
        wrapper.orderByAsc(WbsTask::getSortOrder);
        Page<WbsTask> p = wbsTaskMapper.selectPage(new Page<>(page, size), wrapper);
        return Result.ok(PageResult.of(p));
    }

    @PostMapping
    public Result<WbsTask> save(@RequestBody WbsTask task) {
        wbsTaskMapper.insert(task);
        return Result.ok(task);
    }

    @PutMapping
    public Result<WbsTask> update(@RequestBody WbsTask task) {
        wbsTaskMapper.updateById(task);
        return Result.ok(task);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        wbsTaskMapper.deleteById(id);
        return Result.ok();
    }

    @GetMapping("/overview/{projectId}")
    public Result<Map<String, Object>> overview(@PathVariable Long projectId) {
        LambdaQueryWrapper<WbsTask> taskWrapper = new LambdaQueryWrapper<>();
        taskWrapper.eq(WbsTask::getProjectId, projectId);
        taskWrapper.orderByAsc(WbsTask::getSortOrder);
        List<WbsTask> wbs = wbsTaskMapper.selectList(taskWrapper);

        LambdaQueryWrapper<Milestone> msWrapper = new LambdaQueryWrapper<>();
        msWrapper.eq(Milestone::getProjectId, projectId);
        msWrapper.orderByAsc(Milestone::getSortOrder);
        List<Milestone> milestones = milestoneMapper.selectList(msWrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("wbs", wbs);
        result.put("milestones", milestones);
        return Result.ok(result);
    }
}
