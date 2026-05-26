package com.projectmanager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.projectmanager.entity.change.ChangeOrder;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ChangeOrderMapper extends BaseMapper<ChangeOrder> {
}
