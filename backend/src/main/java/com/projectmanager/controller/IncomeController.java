package com.projectmanager.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.projectmanager.common.PageResult;
import com.projectmanager.common.Result;
import com.projectmanager.common.annotation.Log;
import com.projectmanager.entity.finance.Income;
import com.projectmanager.entity.project.Project;
import com.projectmanager.mapper.ProjectMapper;
import com.projectmanager.service.IncomeService;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/biz/income")
@RequiredArgsConstructor
public class IncomeController {

    private final IncomeService incomeService;
    private final ProjectMapper projectMapper;

    @GetMapping("/list")
    public Result<PageResult<Income>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) String incomeType,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        LambdaQueryWrapper<Income> wrapper = new LambdaQueryWrapper<>();
        if (projectId != null) {
            wrapper.eq(Income::getProjectId, projectId);
        }
        if (StringUtils.hasText(incomeType)) {
            wrapper.eq(Income::getIncomeType, incomeType);
        }
        if (StringUtils.hasText(startDate)) {
            wrapper.ge(Income::getIncomeDate, startDate);
        }
        if (StringUtils.hasText(endDate)) {
            wrapper.le(Income::getIncomeDate, endDate);
        }
        wrapper.orderByDesc(Income::getCreateTime);
        IPage<Income> iPage = incomeService.page(new Page<>(page, size), wrapper);
        return Result.ok(PageResult.of(iPage));
    }

    @GetMapping("/{id}")
    public Result<Income> getById(@PathVariable Long id) {
        return Result.ok(incomeService.getById(id));
    }

    @Log("新增收入")
    @PostMapping
    public Result<Void> save(@RequestBody Income income) {
        incomeService.save(income);
        return Result.ok();
    }

    @Log("更新收入")
    @PutMapping
    public Result<Void> update(@RequestBody Income income) {
        incomeService.updateById(income);
        return Result.ok();
    }

    @Log("删除收入")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        incomeService.removeById(id);
        return Result.ok();
    }

    @PutMapping("/audit/{id}")
    public Result<Void> audit(@PathVariable Long id) {
        Income income = incomeService.getById(id);
        if (income == null) return Result.fail("单据不存在");
        income.setStatus(1);
        incomeService.updateById(income);
        return Result.ok();
    }
}
