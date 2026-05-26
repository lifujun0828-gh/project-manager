package com.projectmanager.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.projectmanager.common.PageResult;
import com.projectmanager.common.Result;
import com.projectmanager.common.annotation.Log;
import com.projectmanager.entity.material.Material;
import com.projectmanager.service.MaterialService;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/biz/material")
@RequiredArgsConstructor
public class MaterialController {

    private final MaterialService materialService;

    @GetMapping("/list")
    public Result<PageResult<Material>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String materialName,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String materialCode) {
        LambdaQueryWrapper<Material> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(materialName)) {
            wrapper.like(Material::getMaterialName, materialName);
        }
        if (categoryId != null) {
            wrapper.eq(Material::getCategoryId, categoryId);
        }
        if (StringUtils.hasText(materialCode)) {
            wrapper.like(Material::getMaterialCode, materialCode);
        }
        wrapper.orderByDesc(Material::getCreateTime);
        IPage<Material> iPage = materialService.page(new Page<>(page, size), wrapper);
        return Result.ok(PageResult.of(iPage));
    }

    @GetMapping("/{id}")
    public Result<Material> getById(@PathVariable Long id) {
        return Result.ok(materialService.getById(id));
    }

    @Log("新增物料")
    @PostMapping
    public Result<Void> save(@RequestBody Material material) {
        materialService.save(material);
        return Result.ok();
    }

    @Log("更新物料")
    @PutMapping
    public Result<Void> update(@RequestBody Material material) {
        materialService.updateById(material);
        return Result.ok();
    }

    @Log("删除物料")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        materialService.removeById(id);
        return Result.ok();
    }

    @GetMapping("/lowStock")
    public Result<List<Material>> lowStock() {
        return Result.ok(materialService.getLowStock());
    }
}
