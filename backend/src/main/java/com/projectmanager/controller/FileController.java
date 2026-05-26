package com.projectmanager.controller;

import com.projectmanager.common.Result;
import com.projectmanager.common.annotation.Log;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/file")
@RequiredArgsConstructor
public class FileController {

    @Value("${upload.path}")
    private String uploadPath;

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
        "jpg", "jpeg", "png", "gif", "bmp", "svg",
        "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx",
        "txt", "csv", "zip", "rar", "dwg", "dxf"
    );

    private static final long MAX_FILE_SIZE = 20 * 1024 * 1024; // 20MB

    @Log("上传文件")
    @PostMapping("/upload")
    public Result<Map<String, Object>> upload(@RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) return Result.fail("文件为空");
        if (file.getSize() > MAX_FILE_SIZE) return Result.fail("文件大小不能超过20MB");

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) return Result.fail("文件名无效");

        String suffix = originalFilename.contains(".") ? originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toLowerCase() : "";
        if (!ALLOWED_EXTENSIONS.contains(suffix)) return Result.fail("不支持的文件类型: ." + suffix);

        File dir = new File(uploadPath);
        if (!dir.exists()) dir.mkdirs();

        String newFileName = UUID.randomUUID() + "." + suffix;
        String filePath = uploadPath + newFileName;
        file.transferTo(new File(filePath));

        Map<String, Object> result = new HashMap<>();
        result.put("fileName", originalFilename);
        result.put("filePath", filePath);
        result.put("url", "/uploads/" + newFileName);
        return Result.ok(result);
    }

    @GetMapping("/download/{filename}")
    public ResponseEntity<Resource> download(@PathVariable String filename) throws MalformedURLException {
        Path uploadDir = Paths.get(uploadPath).toAbsolutePath().normalize();
        Path filePath = uploadDir.resolve(filename).normalize();
        if (!filePath.startsWith(uploadDir)) return ResponseEntity.badRequest().build();

        Resource resource = new UrlResource(filePath.toUri());
        if (!resource.exists()) return ResponseEntity.notFound().build();

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .body(resource);
    }
}
