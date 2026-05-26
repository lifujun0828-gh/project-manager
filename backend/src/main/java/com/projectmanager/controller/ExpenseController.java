package com.projectmanager.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.projectmanager.common.PageResult;
import com.projectmanager.common.Result;
import com.projectmanager.common.annotation.Log;
import com.projectmanager.entity.finance.Expense;
import com.projectmanager.entity.project.Project;
import com.projectmanager.mapper.ProjectMapper;
import com.projectmanager.service.ExpenseService;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/biz/expense")
@RequiredArgsConstructor
public class ExpenseController {

    private final ExpenseService expenseService;
    private final ProjectMapper projectMapper;

    @GetMapping("/list")
    public Result<PageResult<Expense>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) String expenseType,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        LambdaQueryWrapper<Expense> wrapper = new LambdaQueryWrapper<>();
        if (projectId != null) {
            wrapper.eq(Expense::getProjectId, projectId);
        }
        if (StringUtils.hasText(expenseType)) {
            wrapper.eq(Expense::getExpenseType, expenseType);
        }
        if (StringUtils.hasText(startDate)) {
            wrapper.ge(Expense::getExpenseDate, startDate);
        }
        if (StringUtils.hasText(endDate)) {
            wrapper.le(Expense::getExpenseDate, endDate);
        }
        wrapper.orderByDesc(Expense::getCreateTime);
        IPage<Expense> iPage = expenseService.page(new Page<>(page, size), wrapper);
        return Result.ok(PageResult.of(iPage));
    }

    @GetMapping("/{id}")
    public Result<Expense> getById(@PathVariable Long id) {
        return Result.ok(expenseService.getById(id));
    }

    @Log("新增支出")
    @Transactional
    @PostMapping
    public Result<Void> save(@RequestBody Expense expense) {
        expenseService.save(expense);
        if (expense.getProjectId() != null) {
            Project project = projectMapper.selectById(expense.getProjectId());
            if (project != null) {
                java.math.BigDecimal current = project.getActualCost() != null ? project.getActualCost() : java.math.BigDecimal.ZERO;
                java.math.BigDecimal amount = expense.getAmount() != null ? expense.getAmount() : java.math.BigDecimal.ZERO;
                project.setActualCost(current.add(amount));
                projectMapper.updateById(project);
            }
        }
        return Result.ok();
    }

    @Log("更新支出")
    @PutMapping
    public Result<Void> update(@RequestBody Expense expense) {
        Expense old = expenseService.getById(expense.getId());
        expenseService.updateById(expense);
        if (old != null && expense.getProjectId() != null) {
            Project project = projectMapper.selectById(expense.getProjectId());
            if (project != null) {
                java.math.BigDecimal current = project.getActualCost() != null ? project.getActualCost() : java.math.BigDecimal.ZERO;
                java.math.BigDecimal oldAmt = old.getAmount() != null ? old.getAmount() : java.math.BigDecimal.ZERO;
                java.math.BigDecimal newAmt = expense.getAmount() != null ? expense.getAmount() : java.math.BigDecimal.ZERO;
                project.setActualCost(current.subtract(oldAmt).add(newAmt));
                projectMapper.updateById(project);
            }
        }
        return Result.ok();
    }

    @Log("删除支出")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Expense expense = expenseService.getById(id);
        if (expense != null && expense.getProjectId() != null) {
            Project project = projectMapper.selectById(expense.getProjectId());
            if (project != null) {
                java.math.BigDecimal current = project.getActualCost() != null ? project.getActualCost() : java.math.BigDecimal.ZERO;
                java.math.BigDecimal amount = expense.getAmount() != null ? expense.getAmount() : java.math.BigDecimal.ZERO;
                project.setActualCost(current.subtract(amount));
                projectMapper.updateById(project);
            }
        }
        expenseService.removeById(id);
        return Result.ok();
    }

    @PutMapping("/audit/{id}")
    public Result<Void> audit(@PathVariable Long id) {
        Expense expense = expenseService.getById(id);
        if (expense == null) return Result.fail("单据不存在");
        expense.setStatus(1);
        expenseService.updateById(expense);
        return Result.ok();
    }
}
