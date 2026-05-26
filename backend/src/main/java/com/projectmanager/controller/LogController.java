package com.projectmanager.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.projectmanager.common.Result;
import com.projectmanager.entity.sys.LoginLog;
import com.projectmanager.entity.sys.OperationLog;
import com.projectmanager.service.LoginLogService;
import com.projectmanager.service.OperationLogService;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/api/system/log")
@RequiredArgsConstructor
public class LogController {

    private final LoginLogService loginLogService;
    private final OperationLogService operationLogService;

    @GetMapping("/login/list")
    public Result<IPage<LoginLog>> loginList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        LambdaQueryWrapper<LoginLog> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(username)) {
            wrapper.like(LoginLog::getUsername, username);
        }
        if (status != null) {
            wrapper.eq(LoginLog::getStatus, status);
        }
        if (StringUtils.hasText(startDate)) {
            wrapper.ge(LoginLog::getLoginTime, startDate);
        }
        if (StringUtils.hasText(endDate)) {
            wrapper.le(LoginLog::getLoginTime, endDate);
        }
        wrapper.orderByDesc(LoginLog::getLoginTime);
        return Result.ok(loginLogService.page(new Page<>(page, size), wrapper));
    }

    @GetMapping("/operation/list")
    public Result<IPage<OperationLog>> operationList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String operatorName,
            @RequestParam(required = false) String module,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(operatorName)) {
            wrapper.like(OperationLog::getOperatorName, operatorName);
        }
        if (StringUtils.hasText(module)) {
            wrapper.eq(OperationLog::getModule, module);
        }
        if (StringUtils.hasText(startDate)) {
            wrapper.ge(OperationLog::getOperationTime, startDate);
        }
        if (StringUtils.hasText(endDate)) {
            wrapper.le(OperationLog::getOperationTime, endDate);
        }
        wrapper.orderByDesc(OperationLog::getOperationTime);
        return Result.ok(operationLogService.page(new Page<>(page, size), wrapper));
    }

    @GetMapping("/login/export")
    public ResponseEntity<byte[]> exportLoginLog(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) throws IOException {
        LambdaQueryWrapper<LoginLog> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(username)) wrapper.like(LoginLog::getUsername, username);
        if (status != null) wrapper.eq(LoginLog::getStatus, status);
        if (StringUtils.hasText(startDate)) wrapper.ge(LoginLog::getLoginTime, startDate + " 00:00:00");
        if (StringUtils.hasText(endDate)) wrapper.le(LoginLog::getLoginTime, endDate + " 23:59:59");
        wrapper.orderByDesc(LoginLog::getLoginTime);
        List<LoginLog> list = loginLogService.list(wrapper);

        Workbook wb = new XSSFWorkbook();
        Sheet sheet = wb.createSheet("登录日志");
        Row header = sheet.createRow(0);
        String[] h = {"用户名", "IP地址", "登录时间", "状态", "消息"};
        for (int i = 0; i < h.length; i++) header.createCell(i).setCellValue(h[i]);
        int r = 1;
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        for (LoginLog log : list) {
            Row row = sheet.createRow(r++);
            row.createCell(0).setCellValue(log.getUsername() != null ? log.getUsername() : "");
            row.createCell(1).setCellValue(log.getIp() != null ? log.getIp() : "");
            row.createCell(2).setCellValue(log.getLoginTime() != null ? log.getLoginTime().format(fmt) : "");
            row.createCell(3).setCellValue(log.getStatus() != null && log.getStatus() == 1 ? "成功" : "失败");
            row.createCell(4).setCellValue(log.getMessage() != null ? log.getMessage() : "");
        }
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        wb.write(bos);
        wb.close();
        String filename = URLEncoder.encode("登录日志.xlsx", StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + filename)
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(bos.toByteArray());
    }

    @GetMapping("/operation/export")
    public ResponseEntity<byte[]> exportOperationLog(
            @RequestParam(required = false) String operatorName,
            @RequestParam(required = false) String module,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) throws IOException {
        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(operatorName)) wrapper.like(OperationLog::getOperatorName, operatorName);
        if (StringUtils.hasText(module)) wrapper.eq(OperationLog::getModule, module);
        if (StringUtils.hasText(startDate)) wrapper.ge(OperationLog::getOperationTime, startDate + " 00:00:00");
        if (StringUtils.hasText(endDate)) wrapper.le(OperationLog::getOperationTime, endDate + " 23:59:59");
        wrapper.orderByDesc(OperationLog::getOperationTime);
        List<OperationLog> list = operationLogService.list(wrapper);

        Workbook wb = new XSSFWorkbook();
        Sheet sheet = wb.createSheet("操作日志");
        Row header = sheet.createRow(0);
        String[] h = {"模块", "操作类型", "方法", "请求方式", "请求URL", "操作人", "操作时间", "耗时(ms)", "状态"};
        for (int i = 0; i < h.length; i++) header.createCell(i).setCellValue(h[i]);
        int r = 1;
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        for (OperationLog log : list) {
            Row row = sheet.createRow(r++);
            row.createCell(0).setCellValue(log.getModule() != null ? log.getModule() : "");
            row.createCell(1).setCellValue(log.getOperationType() != null ? log.getOperationType() : "");
            row.createCell(2).setCellValue(log.getMethod() != null ? log.getMethod() : "");
            row.createCell(3).setCellValue(log.getRequestMethod() != null ? log.getRequestMethod() : "");
            row.createCell(4).setCellValue(log.getRequestUrl() != null ? log.getRequestUrl() : "");
            row.createCell(5).setCellValue(log.getOperatorName() != null ? log.getOperatorName() : "");
            row.createCell(6).setCellValue(log.getOperationTime() != null ? log.getOperationTime().format(fmt) : "");
            row.createCell(7).setCellValue(log.getCostTime() != null ? log.getCostTime().toString() : "");
            row.createCell(8).setCellValue(log.getStatus() != null && log.getStatus() == 1 ? "成功" : "失败");
        }
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        wb.write(bos);
        wb.close();
        String filename = URLEncoder.encode("操作日志.xlsx", StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + filename)
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(bos.toByteArray());
    }
}
