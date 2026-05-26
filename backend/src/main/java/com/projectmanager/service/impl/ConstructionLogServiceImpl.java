package com.projectmanager.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.projectmanager.entity.construction.ConstructionLog;
import com.projectmanager.mapper.ConstructionLogMapper;
import com.projectmanager.service.ConstructionLogService;
import org.springframework.stereotype.Service;

@Service
public class ConstructionLogServiceImpl extends ServiceImpl<ConstructionLogMapper, ConstructionLog> implements ConstructionLogService {
}
