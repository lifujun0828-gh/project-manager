package com.projectmanager.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.projectmanager.common.PageResult;
import com.projectmanager.common.Result;
import com.projectmanager.common.annotation.Log;
import com.projectmanager.entity.finance.Budget;
import com.projectmanager.entity.project.Project;
import com.projectmanager.mapper.ProjectMapper;
import com.projectmanager.service.BudgetService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/biz/budget")
@RequiredArgsConstructor
public class BudgetController {

    private final BudgetService budgetService;
    private final ProjectMapper projectMapper;

    @GetMapping("/list")
    public Result<PageResult<Budget>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long projectId) {
        LambdaQueryWrapper<Budget> wrapper = new LambdaQueryWrapper<>();
        if (projectId != null) {
            wrapper.eq(Budget::getProjectId, projectId);
        }
        wrapper.orderByDesc(Budget::getBudgetYear);
        IPage<Budget> iPage = budgetService.page(new Page<>(page, size), wrapper);
        return Result.ok(PageResult.of(iPage));
    }

    @GetMapping("/{id}")
    public Result<Budget> getById(@PathVariable Long id) {
        return Result.ok(budgetService.getById(id));
    }

    @Log("新增预算")
    @PostMapping
    public Result<Void> save(@RequestBody Budget budget) {
        budgetService.save(budget);
        syncProjectBudget(budget.getProjectId());
        return Result.ok();
    }

    @Log("更新预算")
    @PutMapping
    public Result<Void> update(@RequestBody Budget budget) {
        budgetService.updateById(budget);
        syncProjectBudget(budget.getProjectId());
        return Result.ok();
    }

    @Log("删除预算")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Budget budget = budgetService.getById(id);
        Long projectId = budget != null ? budget.getProjectId() : null;
        budgetService.removeById(id);
        if (projectId != null) syncProjectBudget(projectId);
        return Result.ok();
    }

    private void syncProjectBudget(Long projectId) {
        if (projectId == null) return;
        LambdaQueryWrapper<Budget> w = new LambdaQueryWrapper<>();
        w.eq(Budget::getProjectId, projectId);
        java.util.List<Budget> list = budgetService.list(w);
        java.math.BigDecimal total = list.stream()
            .map(b -> b.getBudgetAmount() != null ? b.getBudgetAmount() : java.math.BigDecimal.ZERO)
            .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
        Project project = projectMapper.selectById(projectId);
        if (project != null) {
            project.setBudgetAmount(total);
            projectMapper.updateById(project);
        }
    }

    @GetMapping("/summary/{projectId}")
    public Result<Map<String, Object>> summary(@PathVariable Long projectId) {
        LambdaQueryWrapper<Budget> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Budget::getProjectId, projectId);
        List<Budget> budgets = budgetService.list(wrapper);

        BigDecimal totalBudget = budgets.stream()
                .map(b -> b.getBudgetAmount() != null ? b.getBudgetAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalActual = budgets.stream()
                .map(b -> b.getActualAmount() != null ? b.getActualAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalVariance = totalBudget.subtract(totalActual);

        Map<String, Object> result = new HashMap<>();
        result.put("totalBudget", totalBudget);
        result.put("totalActual", totalActual);
        result.put("totalVariance", totalVariance);
        return Result.ok(result);
    }
}
