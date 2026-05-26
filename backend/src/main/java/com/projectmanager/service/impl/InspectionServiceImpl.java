package com.projectmanager.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.projectmanager.entity.inspection.Inspection;
import com.projectmanager.mapper.InspectionMapper;
import com.projectmanager.service.InspectionService;
import org.springframework.stereotype.Service;

@Service
public class InspectionServiceImpl extends ServiceImpl<InspectionMapper, Inspection> implements InspectionService {
}
