package com.projectmanager.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.projectmanager.entity.project.ProjectAttachment;
import com.projectmanager.mapper.ProjectAttachmentMapper;
import com.projectmanager.service.ProjectAttachmentService;
import org.springframework.stereotype.Service;

@Service
public class ProjectAttachmentServiceImpl extends ServiceImpl<ProjectAttachmentMapper, ProjectAttachment> implements ProjectAttachmentService {
}
