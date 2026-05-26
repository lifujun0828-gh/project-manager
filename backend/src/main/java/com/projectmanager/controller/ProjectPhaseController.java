package com.projectmanager.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.projectmanager.common.Result;
import com.projectmanager.common.annotation.Log;
import com.projectmanager.entity.project.ProjectPhase;
import com.projectmanager.mapper.ProjectPhaseMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/biz/project/phase")
@RequiredArgsConstructor
public class ProjectPhaseController {

    private final ProjectPhaseMapper projectPhaseMapper;

    @GetMapping("/list/{projectId}")
    public Result<List<ProjectPhase>> listByProject(@PathVariable Long projectId) {
        return Result.ok(projectPhaseMapper.selectByProjectId(projectId));
    }

    @GetMapping("/{id}")
    public Result<ProjectPhase> getById(@PathVariable Long id) {
        return Result.ok(projectPhaseMapper.selectById(id));
    }

    @Log("新增项目阶段")
    @PostMapping
    public Result<Void> save(@RequestBody ProjectPhase phase) {
        projectPhaseMapper.insert(phase);
        return Result.ok();
    }

    @Log("更新项目阶段")
    @PutMapping
    public Result<Void> update(@RequestBody ProjectPhase phase) {
        projectPhaseMapper.updateById(phase);
        return Result.ok();
    }

    @Log("删除项目阶段")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        projectPhaseMapper.deleteById(id);
        return Result.ok();
    }
}
