package com.projectmanager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.projectmanager.entity.personnel.WorkSchedule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface WorkScheduleMapper extends BaseMapper<WorkSchedule> {
    @Select("SELECT * FROM biz_work_schedule WHERE worker_id = #{workerId} AND schedule_date = #{date} AND deleted = 0")
    List<WorkSchedule> findByWorkerAndDate(Long workerId, String date);
}
