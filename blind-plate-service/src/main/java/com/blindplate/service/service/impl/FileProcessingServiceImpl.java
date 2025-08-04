package com.blindplate.service.service.impl;

import com.blindplate.common.exception.BusinessException;
import com.blindplate.common.exception.SystemException;
import com.blindplate.service.dto.FileProcessingResult;
import com.blindplate.service.service.FileProcessingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.UUID;

/**
 * 文件处理服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FileProcessingServiceImpl implements FileProcessingService {
    
    @Value("${file.upload.path:/tmp/blind-plate/uploads}")
    private String uploadPath;
    
    @Value("${file.preview.base-url:http://localhost:8080/api/files/preview}")
    private String previewBaseUrl;
    
    // 支持的文件类型
    private static final String[] SUPPORTED_FILE_TYPES = {
        "pdf", "jpg", "jpeg", "png", "gif", "bmp", "svg", 
        "dwg", "dxf", "vsd", "vsdx", "visio"
    };
    
    // 图片文件类型
    private static final String[] IMAGE_FILE_TYPES = {
        "jpg", "jpeg", "png", "gif", "bmp", "svg"
    };
    
    @Override
    public FileProcessingResult uploadAndProcessFile(MultipartFile file, String organizationId, String diagramId) {
        log.info("Processing file upload: {}, size: {} bytes", file.getOriginalFilename(), file.getSize());
        
        if (file.isEmpty()) {
            throw new BusinessException("FILE_EMPTY", "上传的文件为空");
        }
        
        String originalFilename = file.getOriginalFilename();
        if (!StringUtils.hasText(originalFilename)) {
            throw new BusinessException("INVALID_FILENAME", "文件名无效");
        }
        
        // 获取文件扩展名
        String fileType = getFileExtension(originalFilename).toLowerCase();
        if (!isSupportedFileType(fileType)) {
            return FileProcessingResult.builder()
                    .fileName(originalFilename)
                    .fileType(fileType)
                    .fileSize(file.getSize())
                    .status(FileProcessingResult.ProcessingStatus.UNSUPPORTED)
                    .errorMessage("不支持的文件类型: " + fileType)
                    .timestamp(System.currentTimeMillis())
                    .build();
        }
        
        try {
            // 生成唯一文件名
            String uniqueFilename = generateUniqueFilename(originalFilename, organizationId);
            
            // 确保上传目录存在
            Path uploadDir = Paths.get(uploadPath);
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }
            
            // 保存文件
            Path filePath = uploadDir.resolve(uniqueFilename);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
            
            String fileUrl = filePath.toString();
            log.info("File saved successfully: {}", fileUrl);
            
            // 生成预览URL
            String previewUrl = generatePreviewUrl(fileUrl, fileType);
            
            // 尝试转换为SVG（如果适用）
            String svgData = null;
            FileProcessingResult.ProcessingStatus status = FileProcessingResult.ProcessingStatus.SUCCESS;
            String errorMessage = null;
            
            try {
                if (isConvertibleToSvg(fileType)) {
                    svgData = convertToSvg(fileUrl, fileType);
                }
            } catch (Exception e) {
                log.warn("Failed to convert file to SVG: {}", e.getMessage());
                status = FileProcessingResult.ProcessingStatus.PARTIAL_SUCCESS;
                errorMessage = "文件上传成功，但SVG转换失败: " + e.getMessage();
            }
            
            return FileProcessingResult.builder()
                    .originalFileUrl(fileUrl)
                    .fileName(originalFilename)
                    .fileType(fileType)
                    .fileSize(file.getSize())
                    .previewUrl(previewUrl)
                    .svgData(svgData)
                    .status(status)
                    .errorMessage(errorMessage)
                    .timestamp(System.currentTimeMillis())
                    .build();
                    
        } catch (IOException e) {
            log.error("Failed to save uploaded file: {}", originalFilename, e);
            throw new SystemException("FILE_SAVE_FAILED", "文件保存失败: " + e.getMessage());
        }
    }
    
    @Override
    public String convertToSvg(String fileUrl, String fileType) {
        log.info("Converting file to SVG: {}, type: {}", fileUrl, fileType);
        
        if (!isConvertibleToSvg(fileType)) {
            throw new BusinessException("CONVERSION_NOT_SUPPORTED", 
                    "文件类型 " + fileType + " 不支持转换为SVG");
        }
        
        try {
            switch (fileType.toLowerCase()) {
                case "svg":
                    return readSvgFile(fileUrl);
                case "jpg":
                case "jpeg":
                case "png":
                case "gif":
                case "bmp":
                    return convertImageToSvg(fileUrl, fileType);
                case "pdf":
                    return convertPdfToSvg(fileUrl);
                default:
                    throw new BusinessException("CONVERSION_NOT_IMPLEMENTED", 
                            "文件类型 " + fileType + " 的SVG转换功能尚未实现");
            }
        } catch (Exception e) {
            log.error("Failed to convert file to SVG: {}", fileUrl, e);
            throw new SystemException("SVG_CONVERSION_FAILED", "SVG转换失败: " + e.getMessage());
        }
    }
    
    @Override
    public String generatePreviewUrl(String fileUrl, String fileType) {
        if (!StringUtils.hasText(fileUrl)) {
            return null;
        }
        
        // 从文件路径中提取文件名
        Path path = Paths.get(fileUrl);
        String filename = path.getFileName().toString();
        
        return previewBaseUrl + "/" + filename + "?type=" + fileType;
    }
    
    @Override
    public boolean isSupportedFileType(String fileType) {
        if (!StringUtils.hasText(fileType)) {
            return false;
        }
        return Arrays.asList(SUPPORTED_FILE_TYPES).contains(fileType.toLowerCase());
    }
    
    @Override
    public String[] getSupportedFileTypes() {
        return SUPPORTED_FILE_TYPES.clone();
    }
    
    @Override
    public boolean deleteFile(String fileUrl) {
        if (!StringUtils.hasText(fileUrl)) {
            return false;
        }
        
        try {
            Path filePath = Paths.get(fileUrl);
            boolean deleted = Files.deleteIfExists(filePath);
            if (deleted) {
                log.info("File deleted successfully: {}", fileUrl);
            } else {
                log.warn("File not found for deletion: {}", fileUrl);
            }
            return deleted;
        } catch (IOException e) {
            log.error("Failed to delete file: {}", fileUrl, e);
            return false;
        }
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
     * 生成唯一文件名
     */
    private String generateUniqueFilename(String originalFilename, String organizationId) {
        String fileExtension = getFileExtension(originalFilename);
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String uuid = UUID.randomUUID().toString().substring(0, 8);
        
        StringBuilder filename = new StringBuilder();
        if (StringUtils.hasText(organizationId)) {
            filename.append(organizationId).append("_");
        }
        filename.append(timestamp).append("_").append(uuid);
        if (StringUtils.hasText(fileExtension)) {
            filename.append(".").append(fileExtension);
        }
        
        return filename.toString();
    }
    
    /**
     * 检查文件类型是否可以转换为SVG
     */
    private boolean isConvertibleToSvg(String fileType) {
        String[] convertibleTypes = {"svg", "jpg", "jpeg", "png", "gif", "bmp", "pdf"};
        return Arrays.asList(convertibleTypes).contains(fileType.toLowerCase());
    }
    
    /**
     * 读取SVG文件内容
     */
    private String readSvgFile(String fileUrl) throws IOException {
        Path filePath = Paths.get(fileUrl);
        return Files.readString(filePath);
    }
    
    /**
     * 将图片转换为SVG
     */
    private String convertImageToSvg(String fileUrl, String fileType) throws IOException {
        Path filePath = Paths.get(fileUrl);
        String filename = filePath.getFileName().toString();
        
        // 读取图片文件并转换为Base64
        byte[] imageBytes = Files.readAllBytes(filePath);
        String base64Image = java.util.Base64.getEncoder().encodeToString(imageBytes);
        
        // 创建包含图片的SVG
        String mimeType = getMimeType(fileType);
        StringBuilder svgBuilder = new StringBuilder();
        svgBuilder.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        svgBuilder.append("<svg xmlns=\"http://www.w3.org/2000/svg\" ");
        svgBuilder.append("xmlns:xlink=\"http://www.w3.org/1999/xlink\" ");
        svgBuilder.append("version=\"1.1\" width=\"800\" height=\"600\">\n");
        svgBuilder.append("  <title>").append(filename).append("</title>\n");
        svgBuilder.append("  <image x=\"0\" y=\"0\" width=\"800\" height=\"600\" ");
        svgBuilder.append("xlink:href=\"data:").append(mimeType).append(";base64,");
        svgBuilder.append(base64Image).append("\"/>\n");
        svgBuilder.append("</svg>");
        
        return svgBuilder.toString();
    }
    
    /**
     * 将PDF转换为SVG（简化实现）
     */
    private String convertPdfToSvg(String fileUrl) {
        // 注意：这是一个简化的实现
        // 实际项目中可能需要使用PDF处理库如Apache PDFBox
        Path filePath = Paths.get(fileUrl);
        String filename = filePath.getFileName().toString();
        
        StringBuilder svgBuilder = new StringBuilder();
        svgBuilder.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        svgBuilder.append("<svg xmlns=\"http://www.w3.org/2000/svg\" version=\"1.1\" ");
        svgBuilder.append("width=\"800\" height=\"600\">\n");
        svgBuilder.append("  <title>PDF: ").append(filename).append("</title>\n");
        svgBuilder.append("  <rect x=\"10\" y=\"10\" width=\"780\" height=\"580\" ");
        svgBuilder.append("fill=\"white\" stroke=\"black\" stroke-width=\"2\"/>\n");
        svgBuilder.append("  <text x=\"400\" y=\"300\" text-anchor=\"middle\" ");
        svgBuilder.append("font-family=\"Arial\" font-size=\"16\" fill=\"black\">\n");
        svgBuilder.append("    PDF文件: ").append(filename).append("\n");
        svgBuilder.append("    (需要专门的PDF转换库支持)\n");
        svgBuilder.append("  </text>\n");
        svgBuilder.append("</svg>");
        
        return svgBuilder.toString();
    }
    
    /**
     * 根据文件类型获取MIME类型
     */
    private String getMimeType(String fileType) {
        switch (fileType.toLowerCase()) {
            case "jpg":
            case "jpeg":
                return "image/jpeg";
            case "png":
                return "image/png";
            case "gif":
                return "image/gif";
            case "bmp":
                return "image/bmp";
            case "svg":
                return "image/svg+xml";
            default:
                return "application/octet-stream";
        }
    }
}