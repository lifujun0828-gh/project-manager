package com.projectmanager.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.projectmanager.common.PageResult;
import com.projectmanager.common.Result;
import com.projectmanager.common.annotation.Log;
import com.projectmanager.dto.UserQueryDTO;
import com.projectmanager.entity.sys.User;
import com.projectmanager.mapper.UserRoleMapper;
import com.projectmanager.service.UserService;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/system/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final UserRoleMapper userRoleMapper;

    @GetMapping("/roleIds/{userId}")
    public Result<Map<String, Object>> getRoleIds(@PathVariable Long userId) {
        Map<String, Object> result = new HashMap<>();
        result.put("roleIds", userRoleMapper.selectRoleIdsByUserId(userId));
        return Result.ok(result);
    }

    @GetMapping("/list")
    public Result<PageResult<User>> list(UserQueryDTO dto) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(dto.getUsername())) {
            wrapper.like(User::getUsername, dto.getUsername());
        }
        if (StringUtils.hasText(dto.getRealName())) {
            wrapper.like(User::getRealName, dto.getRealName());
        }
        if (dto.getStatus() != null) {
            wrapper.eq(User::getStatus, dto.getStatus());
        }
        if (dto.getDeptId() != null) {
            wrapper.eq(User::getDeptId, dto.getDeptId());
        }
        if (dto.getOrgId() != null) {
            wrapper.eq(User::getOrgId, dto.getOrgId());
        }
        wrapper.orderByDesc(User::getCreateTime);
        IPage<User> page = userService.page(new Page<>(dto.getPage() != null ? dto.getPage() : 1, dto.getSize() != null ? dto.getSize() : 10), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    public Result<User> getById(@PathVariable Long id) {
        return Result.ok(userService.getById(id));
    }

    @Log("新增用户")
    @PostMapping
    public Result<Void> save(@RequestBody User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userService.save(user);
        return Result.ok();
    }

    @Log("更新用户")
    @PutMapping
    public Result<Void> update(@RequestBody User user) {
        user.setPassword(null);
        userService.updateById(user);
        return Result.ok();
    }

    @Log("删除用户")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        userService.removeById(id);
        return Result.ok();
    }

    @Log("分配角色")
    @PostMapping("/assignRoles")
    @SuppressWarnings("unchecked")
    public Result<Void> assignRoles(@RequestBody Map<String, Object> params) {
        Long userId = Long.valueOf(params.get("userId").toString());
        @SuppressWarnings("unchecked")
        List<Object> rawIds = (List<Object>) params.get("roleIds");
        List<Long> roleIds = rawIds.stream()
                .map(id -> id instanceof Number ? ((Number) id).longValue() : Long.valueOf(id.toString()))
                .toList();
        userService.assignRoles(userId, roleIds);
        return Result.ok();
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> export(UserQueryDTO dto) throws IOException {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(dto.getUsername())) wrapper.like(User::getUsername, dto.getUsername());
        if (StringUtils.hasText(dto.getRealName())) wrapper.like(User::getRealName, dto.getRealName());
        if (dto.getStatus() != null) wrapper.eq(User::getStatus, dto.getStatus());
        if (dto.getDeptId() != null) wrapper.eq(User::getDeptId, dto.getDeptId());
        wrapper.orderByDesc(User::getCreateTime);
        List<User> list = userService.list(wrapper);

        Workbook wb = new XSSFWorkbook();
        Sheet sheet = wb.createSheet("用户列表");
        Row header = sheet.createRow(0);
        String[] h = {"用户名", "姓名", "邮箱", "手机号", "性别", "状态", "创建时间"};
        for (int i = 0; i < h.length; i++) header.createCell(i).setCellValue(h[i]);
        int r = 1;
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        for (User u : list) {
            Row row = sheet.createRow(r++);
            row.createCell(0).setCellValue(u.getUsername() != null ? u.getUsername() : "");
            row.createCell(1).setCellValue(u.getRealName() != null ? u.getRealName() : "");
            row.createCell(2).setCellValue(u.getEmail() != null ? u.getEmail() : "");
            row.createCell(3).setCellValue(u.getPhone() != null ? u.getPhone() : "");
            row.createCell(4).setCellValue(u.getGender() != null ? (u.getGender() == 1 ? "男" : "女") : "");
            row.createCell(5).setCellValue(u.getStatus() != null && u.getStatus() == 1 ? "正常" : "停用");
            row.createCell(6).setCellValue(u.getCreateTime() != null ? u.getCreateTime().format(fmt) : "");
        }
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        wb.write(bos);
        wb.close();
        String filename = URLEncoder.encode("用户列表.xlsx", StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + filename)
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(bos.toByteArray());
    }
}
