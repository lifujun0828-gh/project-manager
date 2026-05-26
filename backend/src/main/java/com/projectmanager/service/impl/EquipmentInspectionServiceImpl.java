package com.projectmanager.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.projectmanager.entity.procurement.EquipmentInspection;
import com.projectmanager.mapper.EquipmentInspectionMapper;
import com.projectmanager.service.EquipmentInspectionService;
import org.springframework.stereotype.Service;

@Service
public class EquipmentInspectionServiceImpl extends ServiceImpl<EquipmentInspectionMapper, EquipmentInspection> implements EquipmentInspectionService {
}
