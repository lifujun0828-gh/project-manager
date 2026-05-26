package com.projectmanager.controller;

import com.projectmanager.common.Result;
import com.projectmanager.common.annotation.Log;
import com.projectmanager.entity.sys.Role;
import com.projectmanager.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/system/role")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    @GetMapping("/list")
    public Result<List<Role>> list() {
        List<Role> list = roleService.list();
        return Result.ok(list);
    }

    @GetMapping("/{id}")
    public Result<Role> getById(@PathVariable Long id) {
        return Result.ok(roleService.getById(id));
    }

    @Log("新增角色")
    @PostMapping
    public Result<Void> save(@RequestBody Role role) {
        roleService.save(role);
        return Result.ok();
    }

    @Log("更新角色")
    @PutMapping
    public Result<Void> update(@RequestBody Role role) {
        roleService.updateById(role);
        return Result.ok();
    }

    @Log("删除角色")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        roleService.removeById(id);
        return Result.ok();
    }

    @GetMapping("/menuIds/{roleId}")
    public Result<List<Long>> getMenuIds(@PathVariable Long roleId) {
        return Result.ok(roleService.getMenuIds(roleId));
    }

    @Log("分配菜单权限")
    @PostMapping("/assignMenus")
    @SuppressWarnings("unchecked")
    public Result<Void> assignMenus(@RequestBody Map<String, Object> params) {
        Long roleId = Long.valueOf(params.get("roleId").toString());
        List<Long> menuIds = ((List<Integer>) params.get("menuIds")).stream()
                .map(Long::valueOf)
                .toList();
        roleService.saveMenuPerms(roleId, menuIds);
        return Result.ok();
    }
}
