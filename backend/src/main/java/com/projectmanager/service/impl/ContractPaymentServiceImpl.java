package com.projectmanager.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.projectmanager.entity.contract.ContractPayment;
import com.projectmanager.mapper.ContractPaymentMapper;
import com.projectmanager.service.ContractPaymentService;
import org.springframework.stereotype.Service;

@Service
public class ContractPaymentServiceImpl extends ServiceImpl<ContractPaymentMapper, ContractPayment> implements ContractPaymentService {
}
