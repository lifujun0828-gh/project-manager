package com.projectmanager.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.projectmanager.entity.project.Milestone;
import com.projectmanager.mapper.MilestoneMapper;
import com.projectmanager.service.MilestoneService;
import org.springframework.stereotype.Service;

@Service
public class MilestoneServiceImpl extends ServiceImpl<MilestoneMapper, Milestone> implements MilestoneService {
}
