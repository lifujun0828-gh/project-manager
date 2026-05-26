package com.projectmanager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.projectmanager.entity.approval.ApprovalFlow;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ApprovalFlowMapper extends BaseMapper<ApprovalFlow> {
}
