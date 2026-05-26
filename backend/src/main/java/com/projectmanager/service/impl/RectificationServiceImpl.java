package com.projectmanager.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.projectmanager.entity.inspection.Rectification;
import com.projectmanager.mapper.RectificationMapper;
import com.projectmanager.service.RectificationService;
import org.springframework.stereotype.Service;

@Service
public class RectificationServiceImpl extends ServiceImpl<RectificationMapper, Rectification> implements RectificationService {
}
