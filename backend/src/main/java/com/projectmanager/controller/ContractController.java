package com.projectmanager.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.projectmanager.common.PageResult;
import com.projectmanager.common.Result;
import com.projectmanager.common.annotation.Log;
import com.projectmanager.entity.contract.Contract;
import com.projectmanager.service.ContractService;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/biz/contract")
@RequiredArgsConstructor
public class ContractController {

    private final ContractService contractService;

    @GetMapping("/list")
    public Result<PageResult<Contract>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String contractName,
            @RequestParam(required = false) String contractType,
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        LambdaQueryWrapper<Contract> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(contractName)) {
            wrapper.like(Contract::getContractName, contractName);
        }
        if (StringUtils.hasText(contractType)) {
            wrapper.eq(Contract::getContractType, contractType);
        }
        if (projectId != null) {
            wrapper.eq(Contract::getProjectId, projectId);
        }
        if (status != null) {
            wrapper.eq(Contract::getStatus, status);
        }
        if (StringUtils.hasText(startDate)) {
            wrapper.ge(Contract::getSignedDate, startDate);
        }
        if (StringUtils.hasText(endDate)) {
            wrapper.le(Contract::getSignedDate, endDate);
        }
        wrapper.orderByDesc(Contract::getCreateTime);
        IPage<Contract> iPage = contractService.page(new Page<>(page, size), wrapper);
        return Result.ok(PageResult.of(iPage));
    }

    @GetMapping("/{id}")
    public Result<Contract> getById(@PathVariable Long id) {
        return Result.ok(contractService.getById(id));
    }

    @Log("新增合同")
    @PostMapping
    public Result<Void> save(@RequestBody Contract contract) {
        contractService.save(contract);
        return Result.ok();
    }

    @Log("更新合同")
    @PutMapping
    public Result<Void> update(@RequestBody Contract contract) {
        contractService.updateById(contract);
        return Result.ok();
    }

    @Log("删除合同")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        contractService.removeById(id);
        return Result.ok();
    }
}
