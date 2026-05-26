package com.projectmanager.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.projectmanager.entity.project.ProjectApproval;
import com.projectmanager.mapper.ProjectApprovalMapper;
import com.projectmanager.service.ProjectApprovalService;
import org.springframework.stereotype.Service;

@Service
public class ProjectApprovalServiceImpl extends ServiceImpl<ProjectApprovalMapper, ProjectApproval> implements ProjectApprovalService {
}
