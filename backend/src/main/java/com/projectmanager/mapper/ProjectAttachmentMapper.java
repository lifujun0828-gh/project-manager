package com.projectmanager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.projectmanager.entity.project.ProjectAttachment;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProjectAttachmentMapper extends BaseMapper<ProjectAttachment> {
}
