package com.projectmanager.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.projectmanager.common.PageResult;
import com.projectmanager.common.Result;
import com.projectmanager.common.annotation.Log;
import com.projectmanager.dto.ProjectQueryDTO;
import com.projectmanager.entity.project.Project;
import com.projectmanager.entity.project.ProjectAttachment;
import com.projectmanager.security.UserDetailsServiceImpl;
import com.projectmanager.security.UserDetailsServiceImpl.LoginUser;
import com.projectmanager.entity.project.ProjectPhase;
import com.projectmanager.mapper.ProjectPhaseMapper;
import com.projectmanager.service.ProjectAttachmentService;
import com.projectmanager.service.ProjectService;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/biz/project")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;
    private final ProjectAttachmentService projectAttachmentService;

    private static final String UPLOAD_DIR = "./uploads/project/";

    @GetMapping("/list")
    public Result<PageResult<Project>> list(ProjectQueryDTO dto) {
        LambdaQueryWrapper<Project> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(dto.getName())) {
            wrapper.like(Project::getName, dto.getName());
        }
        if (StringUtils.hasText(dto.getCode())) {
            wrapper.like(Project::getCode, dto.getCode());
        }
        if (StringUtils.hasText(dto.getType())) {
            wrapper.eq(Project::getType, dto.getType());
        }
        if (dto.getStatus() != null) {
            wrapper.eq(Project::getStatus, dto.getStatus());
        }
        if (StringUtils.hasText(dto.getManagerName())) {
            wrapper.like(Project::getManagerName, dto.getManagerName());
        }
        wrapper.orderByDesc(Project::getCreateTime);
        IPage<Project> page = projectService.page(new Page<>(dto.getPage() != null ? dto.getPage() : 1, dto.getSize() != null ? dto.getSize() : 10), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    public Result<Project> getById(@PathVariable Long id) {
        return Result.ok(projectService.getById(id));
    }

    @Log("新增项目")
    @PostMapping
    public Result<Void> save(@RequestBody Project project) {
        LoginUser loginUser = (LoginUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        project.setCreateBy(loginUser.getUser().getId());
        projectService.save(project);
        return Result.ok();
    }

    @Log("更新项目")
    @PutMapping
    public Result<Void> update(@RequestBody Project project) {
        projectService.updateById(project);
        return Result.ok();
    }

    @Log("删除项目")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        projectService.removeById(id);
        return Result.ok();
    }

    @Log("归档项目")
    @PutMapping("/archive/{id}")
    public Result<Void> archive(@PathVariable Long id) {
        projectService.archive(id);
        return Result.ok();
    }

    @Log("停用项目")
    @PutMapping("/disable/{id}")
    public Result<Void> disable(@PathVariable Long id) {
        projectService.disable(id);
        return Result.ok();
    }

    @PostMapping("/upload")
    public Result<Object> upload(@RequestParam MultipartFile file) throws IOException {
        File dir = new File(UPLOAD_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        String originalFilename = file.getOriginalFilename();
        String suffix = originalFilename != null ? originalFilename.substring(originalFilename.lastIndexOf(".")) : "";
        String newFileName = UUID.randomUUID().toString() + suffix;
        String filePath = UPLOAD_DIR + newFileName;
        file.transferTo(new File(filePath));

        LoginUser loginUser = (LoginUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        ProjectAttachment attachment = new ProjectAttachment();
        attachment.setFileName(originalFilename);
        attachment.setFilePath(filePath);
        attachment.setFileSize(file.getSize());
        attachment.setFileType(suffix);
        attachment.setUploadBy(loginUser.getUser().getId());
        attachment.setUploadTime(LocalDateTime.now());
        projectAttachmentService.save(attachment);

        java.util.Map<String, String> result = new java.util.HashMap<>();
        result.put("fileName", originalFilename);
        result.put("filePath", filePath);
        return Result.ok(result);
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> export(ProjectQueryDTO dto) throws IOException {
        LambdaQueryWrapper<Project> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(dto.getName())) {
            wrapper.like(Project::getName, dto.getName());
        }
        if (StringUtils.hasText(dto.getCode())) {
            wrapper.like(Project::getCode, dto.getCode());
        }
        if (StringUtils.hasText(dto.getType())) {
            wrapper.eq(Project::getType, dto.getType());
        }
        if (dto.getStatus() != null) {
            wrapper.eq(Project::getStatus, dto.getStatus());
        }
        if (StringUtils.hasText(dto.getManagerName())) {
            wrapper.like(Project::getManagerName, dto.getManagerName());
        }
        List<Project> list = projectService.list(wrapper);

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("项目列表");
        Row header = sheet.createRow(0);
        String[] headers = {"项目名称", "项目编号", "项目类型", "优先级", "地址", "施工单位", "承包单位",
                "负责人", "负责人电话", "预算金额", "实际成本", "开始日期", "结束日期", "状态", "描述"};
        for (int i = 0; i < headers.length; i++) {
            header.createCell(i).setCellValue(headers[i]);
        }

        int rowIndex = 1;
        for (Project project : list) {
            Row row = sheet.createRow(rowIndex++);
            row.createCell(0).setCellValue(project.getName() != null ? project.getName() : "");
            row.createCell(1).setCellValue(project.getCode() != null ? project.getCode() : "");
            row.createCell(2).setCellValue(project.getType() != null ? project.getType() : "");
            row.createCell(3).setCellValue(project.getPriority() != null ? project.getPriority() : "");
            row.createCell(4).setCellValue(project.getAddress() != null ? project.getAddress() : "");
            row.createCell(5).setCellValue(project.getBuilderUnit() != null ? project.getBuilderUnit() : "");
            row.createCell(6).setCellValue(project.getContractorUnit() != null ? project.getContractorUnit() : "");
            row.createCell(7).setCellValue(project.getManagerName() != null ? project.getManagerName() : "");
            row.createCell(8).setCellValue(project.getManagerPhone() != null ? project.getManagerPhone() : "");
            row.createCell(9).setCellValue(project.getBudgetAmount() != null ? project.getBudgetAmount().doubleValue() : 0);
            row.createCell(10).setCellValue(project.getActualCost() != null ? project.getActualCost().doubleValue() : 0);
            row.createCell(11).setCellValue(project.getStartDate() != null ? project.getStartDate().toString() : "");
            row.createCell(12).setCellValue(project.getEndDate() != null ? project.getEndDate().toString() : "");
            row.createCell(13).setCellValue(project.getStatus() != null ? project.getStatus() : 0);
            row.createCell(14).setCellValue(project.getDescription() != null ? project.getDescription() : "");
        }

        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        workbook.write(bos);
        workbook.close();

        String fileName = URLEncoder.encode("项目列表.xlsx", StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + fileName)
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(bos.toByteArray());
    }
}
