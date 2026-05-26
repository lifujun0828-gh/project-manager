package com.projectmanager.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.projectmanager.entity.finance.Income;
import com.projectmanager.mapper.IncomeMapper;
import com.projectmanager.service.IncomeService;
import org.springframework.stereotype.Service;

@Service
public class IncomeServiceImpl extends ServiceImpl<IncomeMapper, Income> implements IncomeService {
}
