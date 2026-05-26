package com.projectmanager.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.projectmanager.common.Result;
import com.projectmanager.common.annotation.Log;
import com.projectmanager.entity.material.MaterialCategory;
import com.projectmanager.service.MaterialCategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/biz/materialCategory")
@RequiredArgsConstructor
public class MaterialCategoryController {

    private final MaterialCategoryService materialCategoryService;

    @GetMapping("/list")
    public Result<List<MaterialCategory>> list() {
        LambdaQueryWrapper<MaterialCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(MaterialCategory::getSortOrder);
        return Result.ok(materialCategoryService.list(wrapper));
    }

    @GetMapping("/tree")
    public Result<List<MaterialCategory>> tree() {
        List<MaterialCategory> all = materialCategoryService.list();
        Map<Long, List<MaterialCategory>> parentMap = all.stream()
                .collect(Collectors.groupingBy(c -> c.getParentId() != null ? c.getParentId() : 0L));
        List<MaterialCategory> roots = all.stream()
                .filter(c -> c.getParentId() == null || c.getParentId() == 0L)
                .collect(Collectors.toList());
        for (MaterialCategory root : roots) {
            buildChildren(root, parentMap);
        }
        return Result.ok(roots);
    }

    private void buildChildren(MaterialCategory parent, Map<Long, List<MaterialCategory>> parentMap) {
        List<MaterialCategory> children = parentMap.getOrDefault(parent.getId(), new ArrayList<>());
        parent.setChildren(children);
        for (MaterialCategory child : children) {
            buildChildren(child, parentMap);
        }
    }

    @GetMapping("/{id}")
    public Result<MaterialCategory> getById(@PathVariable Long id) {
        return Result.ok(materialCategoryService.getById(id));
    }

    @Log("新增物料分类")
    @PostMapping
    public Result<Void> save(@RequestBody MaterialCategory category) {
        materialCategoryService.save(category);
        return Result.ok();
    }

    @Log("更新物料分类")
    @PutMapping
    public Result<Void> update(@RequestBody MaterialCategory category) {
        materialCategoryService.updateById(category);
        return Result.ok();
    }

    @Log("删除物料分类")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        materialCategoryService.removeById(id);
        return Result.ok();
    }
}
