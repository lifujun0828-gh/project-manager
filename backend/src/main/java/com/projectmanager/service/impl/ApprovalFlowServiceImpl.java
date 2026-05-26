package com.projectmanager.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.projectmanager.entity.approval.ApprovalFlow;
import com.projectmanager.mapper.ApprovalFlowMapper;
import com.projectmanager.service.ApprovalFlowService;
import org.springframework.stereotype.Service;

@Service
public class ApprovalFlowServiceImpl extends ServiceImpl<ApprovalFlowMapper, ApprovalFlow> implements ApprovalFlowService {
}
