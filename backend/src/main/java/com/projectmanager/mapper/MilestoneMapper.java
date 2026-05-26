package com.projectmanager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.projectmanager.entity.project.Milestone;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MilestoneMapper extends BaseMapper<Milestone> {
}
