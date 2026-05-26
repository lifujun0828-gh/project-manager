package com.projectmanager.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.projectmanager.common.PageResult;
import com.projectmanager.common.Result;
import com.projectmanager.common.annotation.Log;
import com.projectmanager.entity.personnel.Attendance;
import com.projectmanager.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/biz/attendance")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;

    @GetMapping("/list")
    public Result<PageResult<Attendance>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long workerId,
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) Integer status) {
        LambdaQueryWrapper<Attendance> wrapper = new LambdaQueryWrapper<>();
        if (workerId != null) {
            wrapper.eq(Attendance::getWorkerId, workerId);
        }
        if (projectId != null) {
            wrapper.eq(Attendance::getProjectId, projectId);
        }
        if (StringUtils.hasText(startDate)) {
            wrapper.ge(Attendance::getAttendanceDate, startDate);
        }
        if (StringUtils.hasText(endDate)) {
            wrapper.le(Attendance::getAttendanceDate, endDate);
        }
        if (status != null) {
            wrapper.eq(Attendance::getStatus, status);
        }
        wrapper.orderByDesc(Attendance::getAttendanceDate);
        IPage<Attendance> iPage = attendanceService.page(new Page<>(page, size), wrapper);
        return Result.ok(PageResult.of(iPage));
    }

    @GetMapping("/{id}")
    public Result<Attendance> getById(@PathVariable Long id) {
        return Result.ok(attendanceService.getById(id));
    }

    @Log("新增考勤")
    @PostMapping
    public Result<Void> save(@RequestBody Attendance attendance) {
        calculateWorkHours(attendance);
        attendanceService.save(attendance);
        return Result.ok();
    }

    @Log("更新考勤")
    @PutMapping
    public Result<Void> update(@RequestBody Attendance attendance) {
        calculateWorkHours(attendance);
        attendanceService.updateById(attendance);
        return Result.ok();
    }

    @Log("删除考勤")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        attendanceService.removeById(id);
        return Result.ok();
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> stats(
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        LambdaQueryWrapper<Attendance> wrapper = new LambdaQueryWrapper<>();
        if (projectId != null) {
            wrapper.eq(Attendance::getProjectId, projectId);
        }
        if (StringUtils.hasText(startDate)) {
            wrapper.ge(Attendance::getAttendanceDate, startDate);
        }
        if (StringUtils.hasText(endDate)) {
            wrapper.le(Attendance::getAttendanceDate, endDate);
        }
        java.util.List<Attendance> list = attendanceService.list(wrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("totalRecords", list.size());
        long normalCount = list.stream().filter(a -> a.getStatus() != null && a.getStatus() == 1).count();
        long abnormalCount = list.size() - normalCount;
        result.put("normalCount", normalCount);
        result.put("abnormalCount", abnormalCount);
        BigDecimal totalHours = list.stream()
                .map(a -> a.getWorkHours() != null ? a.getWorkHours() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        result.put("totalHours", totalHours);
        return Result.ok(result);
    }

    private void calculateWorkHours(Attendance attendance) {
        if (attendance.getCheckInTime() != null && attendance.getCheckOutTime() != null) {
            long minutes = java.time.Duration.between(attendance.getCheckInTime(), attendance.getCheckOutTime()).toMinutes();
            BigDecimal hours = BigDecimal.valueOf(minutes).divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
            if (hours.compareTo(BigDecimal.ZERO) < 0) {
                hours = hours.add(BigDecimal.valueOf(24));
            }
            attendance.setWorkHours(hours);
        }
    }
}
