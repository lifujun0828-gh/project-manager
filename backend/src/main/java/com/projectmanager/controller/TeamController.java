package com.projectmanager.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.projectmanager.common.PageResult;
import com.projectmanager.common.Result;
import com.projectmanager.common.annotation.Log;
import com.projectmanager.entity.personnel.Team;
import com.projectmanager.service.TeamService;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/biz/team")
@RequiredArgsConstructor
public class TeamController {

    private final TeamService teamService;

    @GetMapping("/list")
    public Result<PageResult<Team>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String teamName,
            @RequestParam(required = false) String leader) {
        LambdaQueryWrapper<Team> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(teamName)) wrapper.like(Team::getTeamName, teamName);
        if (StringUtils.hasText(leader)) wrapper.like(Team::getLeader, leader);
        wrapper.orderByDesc(Team::getCreateTime);
        return Result.ok(PageResult.of(teamService.page(new Page<>(page, size), wrapper)));
    }

    @GetMapping("/{id}") public Result<Team> getById(@PathVariable Long id) { return Result.ok(teamService.getById(id)); }
    @PostMapping public Result<Void> save(@RequestBody Team team) { teamService.save(team); return Result.ok(); }
    @PutMapping public Result<Void> update(@RequestBody Team team) { teamService.updateById(team); return Result.ok(); }
    @DeleteMapping("/{id}") public Result<Void> delete(@PathVariable Long id) { teamService.removeById(id); return Result.ok(); }
}
