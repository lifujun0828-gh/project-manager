package com.projectmanager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.projectmanager.entity.inspection.Inspection;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface InspectionMapper extends BaseMapper<Inspection> {
}
