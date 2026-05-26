package com.projectmanager.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.projectmanager.entity.inspection.SafetyIssue;
import com.projectmanager.mapper.SafetyIssueMapper;
import com.projectmanager.service.SafetyIssueService;
import org.springframework.stereotype.Service;

@Service
public class SafetyIssueServiceImpl extends ServiceImpl<SafetyIssueMapper, SafetyIssue> implements SafetyIssueService {
}
