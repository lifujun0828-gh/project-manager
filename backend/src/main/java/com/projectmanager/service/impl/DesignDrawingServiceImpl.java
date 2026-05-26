package com.projectmanager.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.projectmanager.entity.design.DesignDrawing;
import com.projectmanager.mapper.DesignDrawingMapper;
import com.projectmanager.service.DesignDrawingService;
import org.springframework.stereotype.Service;

@Service
public class DesignDrawingServiceImpl extends ServiceImpl<DesignDrawingMapper, DesignDrawing> implements DesignDrawingService {
}
