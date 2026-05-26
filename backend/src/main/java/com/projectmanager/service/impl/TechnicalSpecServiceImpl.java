package com.projectmanager.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.projectmanager.entity.design.TechnicalSpec;
import com.projectmanager.mapper.TechnicalSpecMapper;
import com.projectmanager.service.TechnicalSpecService;
import org.springframework.stereotype.Service;

@Service
public class TechnicalSpecServiceImpl extends ServiceImpl<TechnicalSpecMapper, TechnicalSpec> implements TechnicalSpecService {
}
