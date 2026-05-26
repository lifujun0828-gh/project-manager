package com.projectmanager.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.projectmanager.common.PageResult;
import com.projectmanager.common.Result;
import com.projectmanager.common.annotation.Log;
import com.projectmanager.entity.contract.ContractPayment;
import com.projectmanager.service.ContractPaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/biz/contractPayment")
@RequiredArgsConstructor
public class ContractPaymentController {

    private final ContractPaymentService contractPaymentService;

    @GetMapping("/list")
    public Result<PageResult<ContractPayment>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long contractId) {
        LambdaQueryWrapper<ContractPayment> wrapper = new LambdaQueryWrapper<>();
        if (contractId != null) {
            wrapper.eq(ContractPayment::getContractId, contractId);
        }
        wrapper.orderByDesc(ContractPayment::getPaymentDate);
        IPage<ContractPayment> iPage = contractPaymentService.page(new Page<>(page, size), wrapper);
        return Result.ok(PageResult.of(iPage));
    }

    @GetMapping("/{id}")
    public Result<ContractPayment> getById(@PathVariable Long id) {
        return Result.ok(contractPaymentService.getById(id));
    }

    @Log("新增合同付款")
    @PostMapping
    public Result<Void> save(@RequestBody ContractPayment payment) {
        contractPaymentService.save(payment);
        return Result.ok();
    }

    @Log("更新合同付款")
    @PutMapping
    public Result<Void> update(@RequestBody ContractPayment payment) {
        contractPaymentService.updateById(payment);
        return Result.ok();
    }

    @Log("删除合同付款")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        contractPaymentService.removeById(id);
        return Result.ok();
    }

    @PutMapping("/approve/{id}")
    public Result<Void> approve(@PathVariable Long id) {
        ContractPayment cp = contractPaymentService.getById(id);
        if (cp == null) return Result.fail("单据不存在");
        cp.setApprovalStatus(2);
        contractPaymentService.updateById(cp);
        return Result.ok();
    }

    @PutMapping("/reject/{id}")
    public Result<Void> reject(@PathVariable Long id) {
        ContractPayment cp = contractPaymentService.getById(id);
        if (cp == null) return Result.fail("单据不存在");
        cp.setApprovalStatus(3);
        contractPaymentService.updateById(cp);
        return Result.ok();
    }
}
