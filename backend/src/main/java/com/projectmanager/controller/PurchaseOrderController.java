package com.projectmanager.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.projectmanager.common.PageResult;
import com.projectmanager.common.Result;
import com.projectmanager.common.annotation.Log;
import com.projectmanager.entity.material.Inbound;
import com.projectmanager.entity.material.PurchaseOrder;
import com.projectmanager.service.InboundService;
import com.projectmanager.service.MaterialService;
import com.projectmanager.service.PurchaseOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/biz/purchaseOrder")
@RequiredArgsConstructor
public class PurchaseOrderController {

    private final PurchaseOrderService purchaseOrderService;
    private final InboundService inboundService;
    private final MaterialService materialService;

    @GetMapping("/list")
    public Result<PageResult<PurchaseOrder>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        LambdaQueryWrapper<PurchaseOrder> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(orderNo)) wrapper.like(PurchaseOrder::getOrderNo, orderNo);
        if (projectId != null) wrapper.eq(PurchaseOrder::getProjectId, projectId);
        if (status != null) wrapper.eq(PurchaseOrder::getStatus, status);
        if (StringUtils.hasText(startDate)) wrapper.ge(PurchaseOrder::getOrderDate, startDate);
        if (StringUtils.hasText(endDate)) wrapper.le(PurchaseOrder::getOrderDate, endDate);
        wrapper.orderByDesc(PurchaseOrder::getCreateTime);
        IPage<PurchaseOrder> iPage = purchaseOrderService.page(new Page<>(page, size), wrapper);
        return Result.ok(PageResult.of(iPage));
    }

    @GetMapping("/{id}")
    public Result<PurchaseOrder> getById(@PathVariable Long id) {
        return Result.ok(purchaseOrderService.getById(id));
    }

    @Log("新增采购单")
    @PostMapping
    public Result<Void> save(@RequestBody PurchaseOrder order) {
        order.setStatus(0);
        purchaseOrderService.save(order);
        return Result.ok();
    }

    @Log("更新采购单")
    @PutMapping
    public Result<Void> update(@RequestBody PurchaseOrder order) {
        purchaseOrderService.updateById(order);
        return Result.ok();
    }

    @Log("删除采购单")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        purchaseOrderService.removeById(id);
        return Result.ok();
    }

    @Log("审批通过采购单")
    @Transactional
    @PutMapping("/approve/{id}")
    public Result<Void> approve(@PathVariable Long id) {
        PurchaseOrder order = purchaseOrderService.getById(id);
        if (order == null) return Result.fail("采购单不存在");
        order.setStatus(1);
        purchaseOrderService.updateById(order);
        return Result.ok();
    }

    @Log("驳回采购单")
    @PutMapping("/reject/{id}")
    public Result<Void> reject(@PathVariable Long id) {
        PurchaseOrder order = purchaseOrderService.getById(id);
        if (order == null) return Result.fail("采购单不存在");
        order.setStatus(2);
        purchaseOrderService.updateById(order);
        return Result.ok();
    }
}
