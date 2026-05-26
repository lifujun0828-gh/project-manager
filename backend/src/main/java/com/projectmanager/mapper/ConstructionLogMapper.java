package com.projectmanager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.projectmanager.entity.construction.ConstructionLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ConstructionLogMapper extends BaseMapper<ConstructionLog> {
}
