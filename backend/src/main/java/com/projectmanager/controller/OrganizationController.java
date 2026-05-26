package com.projectmanager.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.projectmanager.common.Result;
import com.projectmanager.entity.sys.Organization;
import com.projectmanager.mapper.OrganizationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/system/org")
@RequiredArgsConstructor
public class OrganizationController {

    private final OrganizationMapper organizationMapper;

    @GetMapping("/list")
    public Result<List<Organization>> list() {
        LambdaQueryWrapper<Organization> w = new LambdaQueryWrapper<>();
        w.orderByAsc(Organization::getSortOrder);
        return Result.ok(organizationMapper.selectList(w));
    }

    @GetMapping("/{id}")
    public Result<Organization> get(@PathVariable Long id) {
        return Result.ok(organizationMapper.selectById(id));
    }

    @PostMapping
    public Result<Void> save(@RequestBody Organization org) {
        organizationMapper.insert(org);
        return Result.ok();
    }

    @PutMapping
    public Result<Void> update(@RequestBody Organization org) {
        organizationMapper.updateById(org);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        organizationMapper.deleteById(id);
        return Result.ok();
    }
}
