package com.projectmanager.controller;

import com.projectmanager.common.Result;
import com.projectmanager.entity.material.Supplier;
import com.projectmanager.entity.material.Warehouse;
import com.projectmanager.mapper.SupplierMapper;
import com.projectmanager.mapper.WarehouseMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/biz")
@RequiredArgsConstructor
public class SupplierWarehouseController {

    private final SupplierMapper supplierMapper;
    private final WarehouseMapper warehouseMapper;

    @GetMapping("/supplier/list")
    public Result<List<Supplier>> listSuppliers() { return Result.ok(supplierMapper.selectList(null)); }
    @GetMapping("/supplier/{id}") public Result<Supplier> getSupplier(@PathVariable Long id) { return Result.ok(supplierMapper.selectById(id)); }
    @PostMapping("/supplier") public Result<Void> saveSupplier(@RequestBody Supplier s) { supplierMapper.insert(s); return Result.ok(); }
    @PutMapping("/supplier") public Result<Void> updateSupplier(@RequestBody Supplier s) { supplierMapper.updateById(s); return Result.ok(); }
    @DeleteMapping("/supplier/{id}") public Result<Void> delSupplier(@PathVariable Long id) { supplierMapper.deleteById(id); return Result.ok(); }

    @GetMapping("/warehouse/list")
    public Result<List<Warehouse>> listWarehouses() { return Result.ok(warehouseMapper.selectList(null)); }
    @GetMapping("/warehouse/{id}") public Result<Warehouse> getWarehouse(@PathVariable Long id) { return Result.ok(warehouseMapper.selectById(id)); }
    @PostMapping("/warehouse") public Result<Void> saveWarehouse(@RequestBody Warehouse w) { warehouseMapper.insert(w); return Result.ok(); }
    @PutMapping("/warehouse") public Result<Void> updateWarehouse(@RequestBody Warehouse w) { warehouseMapper.updateById(w); return Result.ok(); }
    @DeleteMapping("/warehouse/{id}") public Result<Void> delWarehouse(@PathVariable Long id) { warehouseMapper.deleteById(id); return Result.ok(); }
}
