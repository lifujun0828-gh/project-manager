package com.projectmanager.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.projectmanager.entity.sys.DictData;
import com.projectmanager.entity.sys.DictType;

import java.util.List;

public interface DictService extends IService<DictType> {

    List<DictData> getDictDataByCode(String dictCode);
}
