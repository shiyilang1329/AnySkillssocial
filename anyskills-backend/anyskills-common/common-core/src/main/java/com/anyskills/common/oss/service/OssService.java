package com.anyskills.common.oss.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * 本地文件上传服务
 */
@Service
@Slf4j
public class OssService {

    @Value("${yljn.upload.local-dir:uploads}")
    private String localUploadDir;

    @Value("${yljn.upload.local-domain:http://localhost:8080}")
    private String localDomain;

    @Value("${yljn.upload.prefix:anyskills/}")
    private String uploadPrefix;

    /**
     * 上传文件
     *
     * @param file 文件
     * @return 文件访问URL
     */
    public String uploadFile(MultipartFile file) {
        try {
            // 获取文件名
            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null || originalFilename.isEmpty()) {
                throw new RuntimeException("文件名不能为空");
            }

            // 获取文件扩展名
            String extension = getFileExtension(originalFilename);

            // 生成文件路径：prefix/yyyy/MM/dd/uuid.ext
            String filePath = generateFilePath(extension);

            return uploadLocal(file.getInputStream(), filePath);

        } catch (IOException e) {
            log.error("文件上传失败：{}", e.getMessage(), e);
            throw new RuntimeException("文件上传失败：" + e.getMessage());
        }
    }

    /**
     * 上传文件（指定文件名）
     *
     * @param inputStream 文件输入流
     * @param fileName    文件名
     * @param contentType 文件类型
     * @return 文件访问URL
     */
    public String uploadFile(InputStream inputStream, String fileName, String contentType, long contentLength) {
        try {
            // 获取文件扩展名
            String extension = getFileExtension(fileName);

            // 生成文件路径
            String filePath = generateFilePath(extension);

            return uploadLocal(inputStream, filePath);

        } catch (Exception e) {
            log.error("文件上传失败：{}", e.getMessage(), e);
            throw new RuntimeException("文件上传失败：" + e.getMessage());
        }
    }

    /**
     * 删除文件
     *
     * @param fileUrl 文件URL
     */
    public void deleteFile(String fileUrl) {
        try {
            if (isLocalFileUrl(fileUrl)) {
                deleteLocalFile(fileUrl);
                return;
            }

            log.warn("仅支持删除本地上传文件：{}", fileUrl);

        } catch (Exception e) {
            log.error("文件删除失败：{}", e.getMessage(), e);
            throw new RuntimeException("文件删除失败：" + e.getMessage());
        }
    }

    /**
     * 生成文件路径
     * 格式：prefix/yyyy/MM/dd/uuid.ext
     */
    private String generateFilePath(String extension) {
        // 获取当前日期
        LocalDate now = LocalDate.now();
        String datePath = now.format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));

        // 生成UUID
        String uuid = UUID.randomUUID().toString().replace("-", "");

        // 组合文件路径
        return normalizePrefix(uploadPrefix) + datePath + "/" + uuid + extension;
    }

    /**
     * 获取文件扩展名（包含点）
     */
    private String getFileExtension(String filename) {
        int lastIndexOf = filename.lastIndexOf(".");
        if (lastIndexOf == -1) {
            return "";
        }
        return filename.substring(lastIndexOf);
    }

    private String uploadLocal(InputStream inputStream, String filePath) {
        try (InputStream stream = inputStream) {
            Path baseDir = Paths.get(localUploadDir).toAbsolutePath().normalize();
            Path target = baseDir.resolve(filePath).normalize();
            if (!target.startsWith(baseDir)) {
                throw new RuntimeException("非法文件路径");
            }

            Files.createDirectories(target.getParent());
            Files.copy(stream, target);

            String urlPath = "/uploads/" + filePath.replace("\\", "/");
            String baseUrl = trimTrailingSlash(localDomain);
            String fileUrl = baseUrl + urlPath;
            log.info("文件已保存到本地：{}", target);
            return fileUrl;
        } catch (IOException e) {
            log.error("本地文件上传失败：{}", e.getMessage(), e);
            throw new RuntimeException("文件上传失败：" + e.getMessage());
        }
    }

    private boolean isLocalFileUrl(String fileUrl) {
        if (fileUrl == null) {
            return false;
        }
        return fileUrl.startsWith("/uploads/") || fileUrl.startsWith(trimTrailingSlash(localDomain) + "/uploads/");
    }

    private void deleteLocalFile(String fileUrl) {
        try {
            String localPath = fileUrl;
            String baseUrl = trimTrailingSlash(localDomain);
            if (localPath.startsWith(baseUrl)) {
                localPath = localPath.substring(baseUrl.length());
            }
            if (localPath.startsWith("/uploads/")) {
                localPath = localPath.substring("/uploads/".length());
            }
            while (localPath.startsWith("/") || localPath.startsWith("\\")) {
                localPath = localPath.substring(1);
            }

            Path baseDir = Paths.get(localUploadDir).toAbsolutePath().normalize();
            Path target = baseDir.resolve(localPath).normalize();
            if (!target.startsWith(baseDir)) {
                throw new RuntimeException("非法文件路径");
            }

            Files.deleteIfExists(target);
            log.info("本地文件删除成功：{}", target);
        } catch (Exception e) {
            log.error("本地文件删除失败：{}", e.getMessage(), e);
            throw new RuntimeException("文件删除失败：" + e.getMessage());
        }
    }

    private String trimTrailingSlash(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }
        return value.endsWith("/") ? value.substring(0, value.length() - 1) : value;
    }

    private String normalizePrefix(String prefix) {
        if (prefix == null || prefix.isBlank()) {
            return "";
        }
        String normalized = prefix.replace("\\", "/");
        return normalized.endsWith("/") ? normalized : normalized + "/";
    }
}
