package com.projectmanager.controller;

import com.projectmanager.common.Result;
import com.projectmanager.common.annotation.Log;
import com.projectmanager.entity.sys.Dept;
import com.projectmanager.service.DeptService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/system/dept")
@RequiredArgsConstructor
public class DeptController {

    private final DeptService deptService;

    @GetMapping("/list")
    public Result<List<Dept>> list() {
        return Result.ok(deptService.list());
    }

    @GetMapping("/tree")
    public Result<List<Dept>> tree() {
        return Result.ok(deptService.getDeptTree());
    }

    @GetMapping("/{id}")
    public Result<Dept> getById(@PathVariable Long id) {
        return Result.ok(deptService.getById(id));
    }

    @Log("新增部门")
    @PostMapping
    public Result<Void> save(@RequestBody Dept dept) {
        deptService.save(dept);
        return Result.ok();
    }

    @Log("更新部门")
    @PutMapping
    public Result<Void> update(@RequestBody Dept dept) {
        deptService.updateById(dept);
        return Result.ok();
    }

    @Log("删除部门")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        deptService.removeById(id);
        return Result.ok();
    }
}
