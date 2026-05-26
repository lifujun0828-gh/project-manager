package com.projectmanager.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.projectmanager.entity.risk.RiskRegister;
import com.projectmanager.mapper.RiskRegisterMapper;
import com.projectmanager.service.RiskRegisterService;
import org.springframework.stereotype.Service;

@Service
public class RiskRegisterServiceImpl extends ServiceImpl<RiskRegisterMapper, RiskRegister> implements RiskRegisterService {
}
