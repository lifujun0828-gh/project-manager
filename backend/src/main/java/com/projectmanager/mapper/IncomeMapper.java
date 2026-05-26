package com.projectmanager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.projectmanager.entity.finance.Income;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface IncomeMapper extends BaseMapper<Income> {
}
