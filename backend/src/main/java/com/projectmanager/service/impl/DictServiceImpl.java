package com.projectmanager.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.projectmanager.entity.sys.DictData;
import com.projectmanager.entity.sys.DictType;
import com.projectmanager.mapper.DictDataMapper;
import com.projectmanager.mapper.DictTypeMapper;
import com.projectmanager.service.DictService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DictServiceImpl extends ServiceImpl<DictTypeMapper, DictType> implements DictService {

    private final DictDataMapper dictDataMapper;

    @Override
    public List<DictData> getDictDataByCode(String dictCode) {
        return dictDataMapper.selectByDictCode(dictCode);
    }
}
