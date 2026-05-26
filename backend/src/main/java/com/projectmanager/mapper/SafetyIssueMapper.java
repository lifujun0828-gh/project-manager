package com.projectmanager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.projectmanager.entity.inspection.SafetyIssue;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SafetyIssueMapper extends BaseMapper<SafetyIssue> {
}
