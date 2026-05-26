package com.projectmanager.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.projectmanager.common.PageResult;
import com.projectmanager.common.Result;
import com.projectmanager.common.annotation.Log;
import com.projectmanager.entity.material.Material;
import com.projectmanager.entity.material.Outbound;
import com.projectmanager.mapper.MaterialMapper;
import com.projectmanager.service.MaterialService;
import com.projectmanager.service.OutboundService;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/biz/outbound")
@RequiredArgsConstructor
public class OutboundController {

    private final OutboundService outboundService;
    private final MaterialService materialService;
    private final MaterialMapper materialMapper;

    @GetMapping("/list")
    public Result<PageResult<Outbound>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String outboundNo,
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) Long materialId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        LambdaQueryWrapper<Outbound> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(outboundNo)) wrapper.like(Outbound::getOutboundNo, outboundNo);
        if (projectId != null) wrapper.eq(Outbound::getProjectId, projectId);
        if (materialId != null) wrapper.eq(Outbound::getMaterialId, materialId);
        if (StringUtils.hasText(startDate)) wrapper.ge(Outbound::getOutboundDate, startDate);
        if (StringUtils.hasText(endDate)) wrapper.le(Outbound::getOutboundDate, endDate);
        wrapper.orderByDesc(Outbound::getCreateTime);
        IPage<Outbound> iPage = outboundService.page(new Page<>(page, size), wrapper);
        return Result.ok(PageResult.of(iPage));
    }

    @GetMapping("/{id}")
    public Result<Outbound> getById(@PathVariable Long id) {
        return Result.ok(outboundService.getById(id));
    }

    @Log("新增出库")
    @Transactional
    @PostMapping
    public Result<Void> save(@RequestBody Outbound outbound) {
        try {
            materialService.outbound(outbound);
            outboundService.save(outbound);
            return Result.ok();
        } catch (RuntimeException e) {
            return Result.fail(e.getMessage());
        }
    }

    @Log("更新出库")
    @PutMapping
    public Result<Void> update(@RequestBody Outbound outbound) {
        outboundService.updateById(outbound);
        return Result.ok();
    }

    @Log("删除出库")
    @Transactional
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Outbound outbound = outboundService.getById(id);
        if (outbound != null) {
            Material material = materialMapper.selectById(outbound.getMaterialId());
            if (material != null) {
                BigDecimal stock = material.getCurrentStock() != null ? material.getCurrentStock() : BigDecimal.ZERO;
                BigDecimal qty = outbound.getQuantity() != null ? outbound.getQuantity() : BigDecimal.ZERO;
                material.setCurrentStock(stock.add(qty));
                materialMapper.updateById(material);
            }
            outboundService.removeById(id);
        }
        return Result.ok();
    }

    @PutMapping("/approve/{id}")
    public Result<Void> approve(@PathVariable Long id) {
        Outbound outbound = outboundService.getById(id);
        if (outbound == null) return Result.fail("单据不存在");
        outbound.setApprovalStatus(2);
        outboundService.updateById(outbound);
        return Result.ok();
    }

    @PutMapping("/reject/{id}")
    public Result<Void> reject(@PathVariable Long id) {
        Outbound outbound = outboundService.getById(id);
        if (outbound == null) return Result.fail("单据不存在");
        outbound.setApprovalStatus(3);
        outboundService.updateById(outbound);
        return Result.ok();
    }
}
