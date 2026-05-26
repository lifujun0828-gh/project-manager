package com.projectmanager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.projectmanager.entity.contract.ContractPayment;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ContractPaymentMapper extends BaseMapper<ContractPayment> {
}
