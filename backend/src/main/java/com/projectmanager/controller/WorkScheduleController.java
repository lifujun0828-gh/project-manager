package com.projectmanager.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.projectmanager.common.Result;
import com.projectmanager.entity.personnel.Attendance;
import com.projectmanager.entity.personnel.WorkSchedule;
import com.projectmanager.mapper.AttendanceMapper;
import com.projectmanager.mapper.WorkScheduleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/biz/schedule")
@RequiredArgsConstructor
public class WorkScheduleController {

    private final WorkScheduleMapper workScheduleMapper;
    private final AttendanceMapper attendanceMapper;

    @GetMapping("/list")
    public Result<List<WorkSchedule>> list(@RequestParam(required = false) Long projectId,
                                           @RequestParam(required = false) String date) {
        LambdaQueryWrapper<WorkSchedule> w = new LambdaQueryWrapper<>();
        if (projectId != null) w.eq(WorkSchedule::getProjectId, projectId);
        if (date != null && !date.isEmpty()) w.eq(WorkSchedule::getScheduleDate, date);
        else w.eq(WorkSchedule::getScheduleDate, LocalDate.now());
        w.orderByAsc(WorkSchedule::getShiftType);
        return Result.ok(workScheduleMapper.selectList(w));
    }

    @PostMapping
    public Result<Void> save(@RequestBody WorkSchedule s) {
        workScheduleMapper.insert(s);
        return Result.ok();
    }

    @PutMapping
    public Result<Void> update(@RequestBody WorkSchedule s) {
        workScheduleMapper.updateById(s);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        workScheduleMapper.deleteById(id);
        return Result.ok();
    }

    @Transactional
    @PostMapping("/batch")
    public Result<Void> batchSave(@RequestBody List<WorkSchedule> list) {
        for (WorkSchedule s : list) workScheduleMapper.insert(s);
        return Result.ok();
    }

    @Transactional
    @PostMapping("/generateAttendance")
    public Result<Void> generateAttendance(@RequestBody WorkSchedule schedule) {
        LambdaQueryWrapper<Attendance> w = new LambdaQueryWrapper<>();
        w.eq(Attendance::getWorkerId, schedule.getWorkerId())
         .eq(Attendance::getAttendanceDate, schedule.getScheduleDate());
        if (attendanceMapper.selectCount(w) > 0) {
            return Result.fail("该工人当日已有考勤记录");
        }
        Attendance att = new Attendance();
        att.setWorkerId(schedule.getWorkerId());
        att.setProjectId(schedule.getProjectId());
        att.setAttendanceDate(schedule.getScheduleDate());
        att.setCheckInTime(schedule.getStartTime());
        att.setCheckOutTime(schedule.getEndTime());
        att.setStatus(1);
        attendanceMapper.insert(att);
        return Result.ok();
    }
}
