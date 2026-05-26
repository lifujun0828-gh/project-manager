package com.projectmanager.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.projectmanager.common.Result;
import com.projectmanager.common.annotation.Log;
import com.projectmanager.entity.sys.DictData;
import com.projectmanager.entity.sys.DictType;
import com.projectmanager.mapper.DictDataMapper;
import com.projectmanager.service.DictService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/system/dict")
@RequiredArgsConstructor
public class DictController {

    private final DictService dictTypeService;
    private final DictDataMapper dictDataMapper;

    @GetMapping("/type/list")
    public Result<List<DictType>> typeList() {
        return Result.ok(dictTypeService.list());
    }

    @GetMapping("/type/{id}")
    public Result<DictType> typeGetById(@PathVariable Long id) {
        return Result.ok(dictTypeService.getById(id));
    }

    @Log("新增字典类型")
    @PostMapping("/type")
    public Result<Void> typeSave(@RequestBody DictType dictType) {
        dictTypeService.save(dictType);
        return Result.ok();
    }

    @Log("更新字典类型")
    @PutMapping("/type")
    public Result<Void> typeUpdate(@RequestBody DictType dictType) {
        dictTypeService.updateById(dictType);
        return Result.ok();
    }

    @Log("删除字典类型")
    @DeleteMapping("/type/{id}")
    public Result<Void> typeDelete(@PathVariable Long id) {
        dictTypeService.removeById(id);
        return Result.ok();
    }

    @GetMapping("/data/{dictCode}")
    public Result<List<DictData>> dataByCode(@PathVariable String dictCode) {
        return Result.ok(dictTypeService.getDictDataByCode(dictCode));
    }

    @GetMapping("/data/type/{dictCode}")
    public Result<List<DictData>> dataByTypeCode(@PathVariable String dictCode) {
        return Result.ok(dictTypeService.getDictDataByCode(dictCode));
    }

    @GetMapping("/data/list/{typeId}")
    public Result<List<DictData>> dataList(@PathVariable Long typeId) {
        LambdaQueryWrapper<DictData> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DictData::getDictTypeId, typeId);
        wrapper.orderByAsc(DictData::getSortOrder);
        return Result.ok(dictDataMapper.selectList(wrapper));
    }

    @Log("新增字典数据")
    @PostMapping("/data")
    public Result<Void> dataSave(@RequestBody DictData dictData) {
        dictDataMapper.insert(dictData);
        return Result.ok();
    }

    @Log("更新字典数据")
    @PutMapping("/data")
    public Result<Void> dataUpdate(@RequestBody DictData dictData) {
        dictDataMapper.updateById(dictData);
        return Result.ok();
    }

    @Log("删除字典数据")
    @DeleteMapping("/data/{id}")
    public Result<Void> dataDelete(@PathVariable Long id) {
        dictDataMapper.deleteById(id);
        return Result.ok();
    }
}
