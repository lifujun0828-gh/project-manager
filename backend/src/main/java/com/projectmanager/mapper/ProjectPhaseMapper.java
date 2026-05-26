package com.projectmanager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.projectmanager.entity.project.ProjectPhase;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ProjectPhaseMapper extends BaseMapper<ProjectPhase> {

    @Select("SELECT * FROM biz_project_phase WHERE project_id = #{projectId} AND deleted = 0 ORDER BY phase_order ASC")
    List<ProjectPhase> selectByProjectId(Long projectId);
}
