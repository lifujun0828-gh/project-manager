package com.projectmanager.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.projectmanager.common.PageResult;
import com.projectmanager.common.Result;
import com.projectmanager.common.annotation.Log;
import com.projectmanager.common.exception.BusinessException;
import com.projectmanager.entity.material.Inbound;
import com.projectmanager.entity.material.Material;
import com.projectmanager.mapper.MaterialMapper;
import com.projectmanager.service.InboundService;
import com.projectmanager.service.MaterialService;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/biz/inbound")
@RequiredArgsConstructor
public class InboundController {

    private final InboundService inboundService;
    private final MaterialService materialService;
    private final MaterialMapper materialMapper;

    @GetMapping("/list")
    public Result<PageResult<Inbound>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String inboundNo,
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) Long materialId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        LambdaQueryWrapper<Inbound> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(inboundNo)) wrapper.like(Inbound::getInboundNo, inboundNo);
        if (projectId != null) wrapper.eq(Inbound::getProjectId, projectId);
        if (materialId != null) wrapper.eq(Inbound::getMaterialId, materialId);
        if (StringUtils.hasText(startDate)) wrapper.ge(Inbound::getInboundDate, startDate);
        if (StringUtils.hasText(endDate)) wrapper.le(Inbound::getInboundDate, endDate);
        wrapper.orderByDesc(Inbound::getCreateTime);
        IPage<Inbound> iPage = inboundService.page(new Page<>(page, size), wrapper);
        return Result.ok(PageResult.of(iPage));
    }

    @GetMapping("/{id}")
    public Result<Inbound> getById(@PathVariable Long id) {
        return Result.ok(inboundService.getById(id));
    }

    @Log("新增入库")
    @Transactional
    @PostMapping
    public Result<Void> save(@RequestBody Inbound inbound) {
        try {
            inboundService.save(inbound);
            materialService.inbound(inbound);
            return Result.ok();
        } catch (BusinessException e) {
            return Result.fail(e.getMessage());
        } catch (RuntimeException e) {
            return Result.fail("入库失败：" + e.getMessage());
        }
    }

    @Log("更新入库")
    @PutMapping
    public Result<Void> update(@RequestBody Inbound inbound) {
        inboundService.updateById(inbound);
        return Result.ok();
    }

    @Log("删除入库")
    @Transactional
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Inbound inbound = inboundService.getById(id);
        if (inbound != null) {
            Material material = materialMapper.selectById(inbound.getMaterialId());
            if (material != null) {
                BigDecimal stock = material.getCurrentStock() != null ? material.getCurrentStock() : BigDecimal.ZERO;
                BigDecimal qty = inbound.getQuantity() != null ? inbound.getQuantity() : BigDecimal.ZERO;
                material.setCurrentStock(stock.subtract(qty));
                materialMapper.updateById(material);
            }
            inboundService.removeById(id);
        }
        return Result.ok();
    }

    @PutMapping("/approve/{id}")
    public Result<Void> approve(@PathVariable Long id) {
        Inbound inbound = inboundService.getById(id);
        if (inbound == null) return Result.fail("单据不存在");
        inbound.setApprovalStatus(2);
        inboundService.updateById(inbound);
        return Result.ok();
    }

    @PutMapping("/reject/{id}")
    public Result<Void> reject(@PathVariable Long id) {
        Inbound inbound = inboundService.getById(id);
        if (inbound == null) return Result.fail("单据不存在");
        inbound.setApprovalStatus(3);
        inboundService.updateById(inbound);
        return Result.ok();
    }
}
