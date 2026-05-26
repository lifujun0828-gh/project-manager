package com.projectmanager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.projectmanager.entity.sys.OperationLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OperationLogMapper extends BaseMapper<OperationLog> {
}
