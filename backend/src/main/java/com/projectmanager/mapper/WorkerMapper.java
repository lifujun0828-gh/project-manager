package com.projectmanager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.projectmanager.entity.personnel.Worker;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface WorkerMapper extends BaseMapper<Worker> {

    @Select("SELECT * FROM biz_worker WHERE project_id = #{projectId} AND deleted = 0")
    List<Worker> selectByProjectId(Long projectId);
}
