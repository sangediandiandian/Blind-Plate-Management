package com.blindplate.web.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 文件预览控制器
 * 提供上传文件的在线预览功能
 */
@Slf4j
@RestController
@RequestMapping("/api/files")
public class FilePreviewController {
    
    @Value("${file.upload.path:/tmp/blind-plate/uploads}")
    private String uploadPath;
    
    /**
     * 文件预览
     */
    @GetMapping("/preview/{filename}")
    public ResponseEntity<Resource> previewFile(
            @PathVariable String filename,
            @RequestParam(value = "type", required = false) String fileType) {
        
        log.info("Previewing file: {}, type: {}", filename, fileType);
        
        try {
            // 构建文件路径
            Path filePath = Paths.get(uploadPath).resolve(filename);
            
            // 检查文件是否存在
            if (!Files.exists(filePath)) {
                log.warn("File not found: {}", filePath);
                return ResponseEntity.notFound().build();
            }
            
            // 检查文件是否在允许的目录内（安全检查）
            Path uploadDir = Paths.get(uploadPath).toAbsolutePath().normalize();
            Path requestedFile = filePath.toAbsolutePath().normalize();
            if (!requestedFile.startsWith(uploadDir)) {
                log.warn("Attempted to access file outside upload directory: {}", requestedFile);
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
            
            // 创建资源
            Resource resource = new FileSystemResource(filePath);
            if (!resource.exists() || !resource.isReadable()) {
                log.warn("File not readable: {}", filePath);
                return ResponseEntity.notFound().build();
            }
            
            // 确定媒体类型
            MediaType mediaType = determineMediaType(filename, fileType);
            
            // 设置响应头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(mediaType);
            
            // 对于某些文件类型，设置为内联显示
            if (isInlineDisplayType(mediaType)) {
                headers.setContentDispositionFormData("inline", filename);
            } else {
                headers.setContentDispositionFormData("attachment", filename);
            }
            
            // 设置缓存控制
            headers.setCacheControl("max-age=3600"); // 缓存1小时
            
            log.info("Serving file: {}, size: {} bytes, type: {}", 
                    filename, resource.contentLength(), mediaType);
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(resource);
                    
        } catch (IOException e) {
            log.error("Error serving file: {}", filename, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * 获取文件信息
     */
    @GetMapping("/info/{filename}")
    public ResponseEntity<FileInfo> getFileInfo(@PathVariable String filename) {
        log.info("Getting file info: {}", filename);
        
        try {
            Path filePath = Paths.get(uploadPath).resolve(filename);
            
            if (!Files.exists(filePath)) {
                return ResponseEntity.notFound().build();
            }
            
            // 安全检查
            Path uploadDir = Paths.get(uploadPath).toAbsolutePath().normalize();
            Path requestedFile = filePath.toAbsolutePath().normalize();
            if (!requestedFile.startsWith(uploadDir)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
            
            FileInfo fileInfo = new FileInfo();
            fileInfo.setFilename(filename);
            fileInfo.setSize(Files.size(filePath));
            fileInfo.setLastModified(Files.getLastModifiedTime(filePath).toMillis());
            fileInfo.setContentType(determineMediaType(filename, null).toString());
            fileInfo.setPreviewable(isPreviewableType(filename));
            
            return ResponseEntity.ok(fileInfo);
            
        } catch (IOException e) {
            log.error("Error getting file info: {}", filename, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * 确定文件的媒体类型
     */
    private MediaType determineMediaType(String filename, String fileType) {
        // 优先使用传入的文件类型
        if (StringUtils.hasText(fileType)) {
            switch (fileType.toLowerCase()) {
                case "pdf":
                    return MediaType.APPLICATION_PDF;
                case "jpg":
                case "jpeg":
                    return MediaType.IMAGE_JPEG;
                case "png":
                    return MediaType.IMAGE_PNG;
                case "gif":
                    return MediaType.IMAGE_GIF;
                case "bmp":
                    return MediaType.valueOf("image/bmp");
                case "svg":
                    return MediaType.valueOf("image/svg+xml");
                case "dwg":
                case "dxf":
                    return MediaType.APPLICATION_OCTET_STREAM;
                case "vsd":
                case "vsdx":
                    return MediaType.valueOf("application/vnd.visio");
            }
        }
        
        // 根据文件扩展名确定类型
        String extension = getFileExtension(filename).toLowerCase();
        switch (extension) {
            case "pdf":
                return MediaType.APPLICATION_PDF;
            case "jpg":
            case "jpeg":
                return MediaType.IMAGE_JPEG;
            case "png":
                return MediaType.IMAGE_PNG;
            case "gif":
                return MediaType.IMAGE_GIF;
            case "bmp":
                return MediaType.valueOf("image/bmp");
            case "svg":
                return MediaType.valueOf("image/svg+xml");
            case "txt":
                return MediaType.TEXT_PLAIN;
            case "html":
                return MediaType.TEXT_HTML;
            case "css":
                return MediaType.valueOf("text/css");
            case "js":
                return MediaType.valueOf("application/javascript");
            case "json":
                return MediaType.APPLICATION_JSON;
            case "xml":
                return MediaType.APPLICATION_XML;
            default:
                return MediaType.APPLICATION_OCTET_STREAM;
        }
    }
    
    /**
     * 判断是否为内联显示类型
     */
    private boolean isInlineDisplayType(MediaType mediaType) {
        return mediaType.getType().equals("image") ||
               mediaType.equals(MediaType.APPLICATION_PDF) ||
               mediaType.equals(MediaType.TEXT_PLAIN) ||
               mediaType.equals(MediaType.TEXT_HTML) ||
               mediaType.toString().equals("image/svg+xml");
    }
    
    /**
     * 判断文件是否可预览
     */
    private boolean isPreviewableType(String filename) {
        String extension = getFileExtension(filename).toLowerCase();
        String[] previewableTypes = {"pdf", "jpg", "jpeg", "png", "gif", "bmp", "svg", "txt", "html"};
        
        for (String type : previewableTypes) {
            if (type.equals(extension)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * 获取文件扩展名
     */
    private String getFileExtension(String filename) {
        if (!StringUtils.hasText(filename)) {
            return "";
        }
        
        int lastDotIndex = filename.lastIndexOf('.');
        if (lastDotIndex == -1 || lastDotIndex == filename.length() - 1) {
            return "";
        }
        
        return filename.substring(lastDotIndex + 1);
    }
    
    /**
     * 文件信息DTO
     */
    public static class FileInfo {
        private String filename;
        private Long size;
        private Long lastModified;
        private String contentType;
        private Boolean previewable;
        
        // Getters and setters
        public String getFilename() {
            return filename;
        }
        
        public void setFilename(String filename) {
            this.filename = filename;
        }
        
        public Long getSize() {
            return size;
        }
        
        public void setSize(Long size) {
            this.size = size;
        }
        
        public Long getLastModified() {
            return lastModified;
        }
        
        public void setLastModified(Long lastModified) {
            this.lastModified = lastModified;
        }
        
        public String getContentType() {
            return contentType;
        }
        
        public void setContentType(String contentType) {
            this.contentType = contentType;
        }
        
        public Boolean getPreviewable() {
            return previewable;
        }
        
        public void setPreviewable(Boolean previewable) {
            this.previewable = previewable;
        }
    }
}