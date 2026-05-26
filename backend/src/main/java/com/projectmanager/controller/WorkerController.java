package com.projectmanager.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.projectmanager.common.PageResult;
import com.projectmanager.common.Result;
import com.projectmanager.common.annotation.Log;
import com.projectmanager.entity.personnel.Team;
import com.projectmanager.entity.personnel.Worker;
import com.projectmanager.mapper.TeamMapper;
import com.projectmanager.mapper.WorkerMapper;
import com.projectmanager.service.WorkerService;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/biz/worker")
@RequiredArgsConstructor
public class WorkerController {

    private final WorkerService workerService;
    private final WorkerMapper workerMapper;
    private final TeamMapper teamMapper;

    @GetMapping("/list")
    public Result<PageResult<Worker>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String workerName,
            @RequestParam(required = false) String workType,
            @RequestParam(required = false) Long teamId,
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) Integer status) {
        LambdaQueryWrapper<Worker> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(workerName)) wrapper.like(Worker::getWorkerName, workerName);
        if (StringUtils.hasText(workType)) wrapper.eq(Worker::getWorkType, workType);
        if (teamId != null) wrapper.eq(Worker::getTeamId, teamId);
        if (projectId != null) wrapper.eq(Worker::getProjectId, projectId);
        if (status != null) wrapper.eq(Worker::getStatus, status);
        wrapper.orderByDesc(Worker::getCreateTime);
        IPage<Worker> iPage = workerService.page(new Page<>(page, size), wrapper);
        return Result.ok(PageResult.of(iPage));
    }

    @GetMapping("/{id}")
    public Result<Worker> getById(@PathVariable Long id) {
        return Result.ok(workerService.getById(id));
    }

    @Log("新增工人")
    @PostMapping
    public Result<Void> save(@RequestBody Worker worker) {
        workerService.save(worker);
        syncTeamCount(worker.getTeamId());
        return Result.ok();
    }

    @Log("更新工人")
    @PutMapping
    public Result<Void> update(@RequestBody Worker worker) {
        Worker old = workerService.getById(worker.getId());
        workerService.updateById(worker);
        if (old != null && old.getTeamId() != null) syncTeamCount(old.getTeamId());
        if (worker.getTeamId() != null) syncTeamCount(worker.getTeamId());
        return Result.ok();
    }

    @Log("删除工人")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Worker worker = workerService.getById(id);
        Long teamId = worker != null ? worker.getTeamId() : null;
        workerService.removeById(id);
        if (teamId != null) syncTeamCount(teamId);
        return Result.ok();
    }

    @GetMapping("/byProject/{projectId}")
    public Result<List<Worker>> byProject(@PathVariable Long projectId) {
        return Result.ok(workerMapper.selectByProjectId(projectId));
    }

    private void syncTeamCount(Long teamId) {
        if (teamId == null) return;
        LambdaQueryWrapper<Worker> w = new LambdaQueryWrapper<>();
        w.eq(Worker::getTeamId, teamId);
        long count = workerService.count(w);
        Team team = teamMapper.selectById(teamId);
        if (team != null) {
            team.setWorkerCount((int) count);
            teamMapper.updateById(team);
        }
    }
}
