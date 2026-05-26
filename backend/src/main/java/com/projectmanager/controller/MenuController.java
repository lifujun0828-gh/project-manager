package com.projectmanager.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.projectmanager.common.Result;
import com.projectmanager.common.annotation.Log;
import com.projectmanager.entity.sys.Menu;
import com.projectmanager.service.MenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/system/menu")
@RequiredArgsConstructor
public class MenuController {

    private final MenuService menuService;

    @GetMapping("/list")
    public Result<List<Menu>> list() {
        LambdaQueryWrapper<Menu> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Menu::getSortOrder);
        return Result.ok(menuService.list(wrapper));
    }

    @GetMapping("/tree")
    public Result<List<Menu>> tree() {
        return Result.ok(menuService.getMenuTree());
    }

    @GetMapping("/{id}")
    public Result<Menu> getById(@PathVariable Long id) {
        return Result.ok(menuService.getById(id));
    }

    @Log("新增菜单")
    @PostMapping
    public Result<Void> save(@RequestBody Menu menu) {
        menuService.save(menu);
        return Result.ok();
    }

    @Log("更新菜单")
    @PutMapping
    public Result<Void> update(@RequestBody Menu menu) {
        menuService.updateById(menu);
        return Result.ok();
    }

    @Log("删除菜单")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        menuService.removeById(id);
        return Result.ok();
    }
}
