package com.projectmanager.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.projectmanager.entity.quality.QualityAcceptance;
import com.projectmanager.mapper.QualityAcceptanceMapper;
import com.projectmanager.service.QualityAcceptanceService;
import org.springframework.stereotype.Service;

@Service
public class QualityAcceptanceServiceImpl extends ServiceImpl<QualityAcceptanceMapper, QualityAcceptance> implements QualityAcceptanceService {
}
