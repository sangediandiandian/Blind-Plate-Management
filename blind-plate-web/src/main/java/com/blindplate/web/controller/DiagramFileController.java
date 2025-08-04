package com.blindplate.web.controller;

import com.blindplate.common.response.Result;
import com.blindplate.service.dto.DiagramDTO;
import com.blindplate.service.dto.FileProcessingResult;
import com.blindplate.service.service.ProcessDiagramService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 流程图文件处理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/diagrams")
@RequiredArgsConstructor
public class DiagramFileController {
    
    private final ProcessDiagramService processDiagramService;
    
    /**
     * 上传流程图文件
     */
    @PostMapping("/upload")
    public Result<FileProcessingResult> uploadDiagramFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam("organizationId") String organizationId,
            @RequestParam(value = "diagramId", required = false) String diagramId) {
        
        log.info("Uploading diagram file: {}, organization: {}", 
                file.getOriginalFilename(), organizationId);
        
        FileProcessingResult result = processDiagramService.uploadDiagramFile(file, organizationId, diagramId);
        return Result.success(result);
    }
    
    /**
     * 从上传的文件创建流程图
     */
    @PostMapping("/create-from-file")
    public Result<DiagramDTO> createDiagramFromFile(
            @RequestBody CreateFromFileRequest request) {
        
        log.info("Creating diagram from file: {}", request.getDiagramName());
        
        // 这里需要从缓存或临时存储中获取文件处理结果
        // 简化实现：假设前端会传递完整的文件处理结果
        DiagramDTO diagram = processDiagramService.createDiagramFromFile(
                request.getFileProcessingResult(), 
                request.getDiagramName(),
                request.getOrganizationId(),
                request.getCreatedBy());
        
        return Result.success(diagram);
    }
    
    /**
     * 获取流程图预览
     */
    @GetMapping("/{diagramId}/preview")
    public Result<String> getDiagramPreview(@PathVariable String diagramId) {
        log.info("Getting diagram preview: {}", diagramId);
        
        String previewUrl = processDiagramService.getDiagramPreviewUrl(diagramId);
        return Result.success(previewUrl);
    }
    
    /**
     * 转换流程图为指定格式并下载
     */
    @GetMapping("/{diagramId}/convert/{format}")
    public ResponseEntity<byte[]> convertDiagramToFormat(
            @PathVariable String diagramId,
            @PathVariable String format) {
        
        log.info("Converting diagram {} to format: {}", diagramId, format);
        
        try {
            byte[] data = processDiagramService.convertDiagramToFormat(diagramId, format);
            
            // 设置响应头
            HttpHeaders headers = new HttpHeaders();
            String filename = "diagram_" + diagramId + "." + format.toLowerCase();
            headers.setContentDispositionFormData("attachment", filename);
            
            // 设置内容类型
            MediaType mediaType = getMediaTypeForFormat(format);
            headers.setContentType(mediaType);
            
            return new ResponseEntity<>(data, headers, HttpStatus.OK);
            
        } catch (Exception e) {
            log.error("Failed to convert diagram to format: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * 搜索流程图
     */
    @GetMapping("/search")
    public Result<java.util.List<DiagramDTO>> searchDiagrams(
            @RequestParam String keyword,
            @RequestParam(required = false) String organizationId,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String libraryId) {
        
        log.info("Searching diagrams with keyword: {}", keyword);
        
        java.util.List<DiagramDTO> diagrams = processDiagramService.searchDiagrams(keyword, organizationId, type, libraryId);
        return Result.success(diagrams);
    }
    
    /**
     * 按流程图库获取流程图
     */
    @GetMapping("/library/{libraryId}")
    public Result<java.util.List<DiagramDTO>> getDiagramsByLibrary(@PathVariable String libraryId) {
        log.info("Getting diagrams by library: {}", libraryId);
        
        java.util.List<DiagramDTO> diagrams = processDiagramService.getDiagramsByLibrary(libraryId);
        return Result.success(diagrams);
    }
    
    /**
     * 获取流程图SVG预览
     */
    @GetMapping("/{diagramId}/preview/svg")
    public ResponseEntity<String> getDiagramSvgPreview(@PathVariable String diagramId) {
        log.info("Getting SVG preview for diagram: {}", diagramId);
        
        try {
            byte[] svgData = processDiagramService.convertDiagramToFormat(diagramId, "svg");
            String svgContent = new String(svgData, "UTF-8");
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.valueOf("image/svg+xml"));
            
            return new ResponseEntity<>(svgContent, headers, HttpStatus.OK);
            
        } catch (Exception e) {
            log.error("Failed to get SVG preview: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * 根据格式获取媒体类型
     */
    private MediaType getMediaTypeForFormat(String format) {
        switch (format.toLowerCase()) {
            case "pdf":
                return MediaType.APPLICATION_PDF;
            case "png":
                return MediaType.IMAGE_PNG;
            case "jpg":
            case "jpeg":
                return MediaType.IMAGE_JPEG;
            case "svg":
                return MediaType.valueOf("image/svg+xml");
            default:
                return MediaType.APPLICATION_OCTET_STREAM;
        }
    }
    
    /**
     * 从文件创建流程图的请求DTO
     */
    public static class CreateFromFileRequest {
        private FileProcessingResult fileProcessingResult;
        private String diagramName;
        private String organizationId;
        private String createdBy;
        
        // Getters and setters
        public FileProcessingResult getFileProcessingResult() {
            return fileProcessingResult;
        }
        
        public void setFileProcessingResult(FileProcessingResult fileProcessingResult) {
            this.fileProcessingResult = fileProcessingResult;
        }
        
        public String getDiagramName() {
            return diagramName;
        }
        
        public void setDiagramName(String diagramName) {
            this.diagramName = diagramName;
        }
        
        public String getOrganizationId() {
            return organizationId;
        }
        
        public void setOrganizationId(String organizationId) {
            this.organizationId = organizationId;
        }
        
        public String getCreatedBy() {
            return createdBy;
        }
        
        public void setCreatedBy(String createdBy) {
            this.createdBy = createdBy;
        }
    }
}