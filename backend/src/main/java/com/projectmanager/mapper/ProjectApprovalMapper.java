package com.projectmanager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.projectmanager.entity.project.ProjectApproval;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProjectApprovalMapper extends BaseMapper<ProjectApproval> {
}
