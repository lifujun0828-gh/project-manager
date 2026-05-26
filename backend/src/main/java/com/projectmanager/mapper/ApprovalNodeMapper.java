package com.projectmanager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.projectmanager.entity.approval.ApprovalNode;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ApprovalNodeMapper extends BaseMapper<ApprovalNode> {

    @Select("SELECT * FROM biz_approval_node WHERE flow_id = #{flowId} AND deleted = 0 ORDER BY node_order ASC")
    List<ApprovalNode> selectByFlowId(Long flowId);
}
