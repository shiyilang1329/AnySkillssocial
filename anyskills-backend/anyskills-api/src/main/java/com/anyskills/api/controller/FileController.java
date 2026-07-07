package com.anyskills.api.controller;

import com.anyskills.common.oss.service.OssService;
import com.yljn.common.core.domain.Result;
import com.yljn.common.core.exception.BizException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.Locale;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * 文件上传控制器
 */
@RestController
@RequestMapping("/api/file")
@Tag(name = "文件管理", description = "文件上传、删除等接口")
@Slf4j
public class FileController {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            ".jpg", ".jpeg", ".png", ".gif", ".webp",
            ".mp4", ".mov", ".m4v", ".avi",
            ".mp3", ".m4a", ".aac", ".wav",
            ".pdf", ".doc", ".docx"
    );

    @Autowired
    private OssService ossService;

    @Value("${yljn.upload.max-file-size-mb:50}")
    private long maxFileSizeMb;

    @Value("${yljn.upload.max-batch-count:9}")
    private int maxBatchCount;

    /**
     * 上传文件
     */
    @PostMapping("/upload")
    @Operation(summary = "上传文件", description = "支持图片、视频等文件上传")
    public Result<String> upload(@RequestParam("file") MultipartFile file) {
        try {
            validateFile(file);

            // 上传文件
            String fileUrl = ossService.uploadFile(file);

            log.info("文件上传成功：{}", fileUrl);

            return Result.success(fileUrl);

        } catch (Exception e) {
            if (e instanceof IllegalArgumentException) {
                return Result.error(e.getMessage());
            }
            log.error("文件上传失败：{}", e.getMessage(), e);
            return Result.error("文件上传失败：" + e.getMessage());
        }
    }

    /**
     * 批量上传文件
     */
    @PostMapping("/upload/batch")
    @Operation(summary = "批量上传文件", description = "支持一次上传多个文件")
    public Result<Map<String, String>> uploadBatch(@RequestParam("files") MultipartFile[] files) {
        try {
            if (files == null || files.length == 0) {
                return Result.error("文件不能为空");
            }
            if (files.length > maxBatchCount) {
                return Result.error("一次最多上传" + maxBatchCount + "个文件");
            }

            Map<String, String> result = new HashMap<>();

            for (int i = 0; i < files.length; i++) {
                MultipartFile file = files[i];
                validateFile(file);

                // 上传文件
                String fileUrl = ossService.uploadFile(file);
                result.put("file_" + i, fileUrl);
            }

            return Result.success(result);

        } catch (Exception e) {
            if (e instanceof IllegalArgumentException) {
                return Result.error(e.getMessage());
            }
            log.error("批量上传失败：{}", e.getMessage(), e);
            return Result.error("批量上传失败：" + e.getMessage());
        }
    }

    /**
     * 删除文件
     */
    @DeleteMapping("/delete")
    @Operation(summary = "删除文件", description = "根据文件URL删除文件")
    public Result<Void> delete(@RequestParam("fileUrl") String fileUrl, HttpServletRequest request) {
        try {
            requireAdmin(request);
            ossService.deleteFile(fileUrl);
            return Result.success();
        } catch (Exception e) {
            if (e instanceof BizException) {
                return Result.error(((BizException) e).getCode(), e.getMessage());
            }
            log.error("文件删除失败：{}", e.getMessage(), e);
            return Result.error("文件删除失败：" + e.getMessage());
        }
    }

    /**
     * 验证文件类型是否允许
     */
    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("文件不能为空");
        }

        long maxSize = Math.max(1, maxFileSizeMb) * 1024 * 1024;
        if (file.getSize() > maxSize) {
            throw new IllegalArgumentException("文件大小不能超过" + maxFileSizeMb + "MB");
        }

        String originalFilename = file.getOriginalFilename();
        String extension = getExtension(originalFilename);
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException("不支持的文件扩展名");
        }

        String contentType = file.getContentType();
        if (contentType == null || !isAllowedContentType(contentType, extension)) {
            throw new IllegalArgumentException("不支持的文件类型");
        }
    }

    private boolean isAllowedContentType(String contentType, String extension) {
        String normalized = contentType.toLowerCase(Locale.ROOT);
        if (normalized.startsWith("image/")) {
            return isExtension(extension, ".jpg", ".jpeg", ".png", ".gif", ".webp");
        }
        if (normalized.startsWith("video/")) {
            return isExtension(extension, ".mp4", ".mov", ".m4v", ".avi");
        }
        if (normalized.startsWith("audio/")) {
            return isExtension(extension, ".mp3", ".m4a", ".aac", ".wav");
        }
        if (normalized.equals("application/pdf")) {
            return extension.equals(".pdf");
        }
        if (normalized.equals("application/msword")) {
            return extension.equals(".doc");
        }
        if (normalized.equals("application/vnd.openxmlformats-officedocument.wordprocessingml.document")) {
            return extension.equals(".docx");
        }
        return false;
    }

    private boolean isExtension(String extension, String... allowed) {
        return Arrays.asList(allowed).contains(extension);
    }

    private String getExtension(String filename) {
        if (filename == null || filename.isBlank()) {
            return "";
        }
        int index = filename.lastIndexOf(".");
        if (index < 0 || index == filename.length() - 1) {
            return "";
        }
        return filename.substring(index).toLowerCase(Locale.ROOT);
    }

    private void requireAdmin(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null || userId != 0L) {
            throw new BizException(403, "无管理端权限");
        }
    }
}
