package com.blindplate.service.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 验收照片DTO
 */
public class InspectionPhotoDTO {
    
    private String id;
    private String inspectionRecordId;
    private String fileName;
    private String originalFileName;
    private String filePath;
    private String fileUrl;
    private String fileSize;
    private String mimeType;
    private String description;
    private String location;
    private LocalDateTime captureTime;
    
    // 图+标注信息
    private List<PhotoAnnotationDTO> annotations;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Getters and Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getInspectionRecordId() {
        return inspectionRecordId;
    }
    
    public void setInspectionRecordId(String inspectionRecordId) {
        this.inspectionRecordId = inspectionRecordId;
    }
    
    public String getFileName() {
        return fileName;
    }
    
    public void setFileName(String fileName) {
        this.fileName = fileName;
    }
    
    public String getOriginalFileName() {
        return originalFileName;
    }
    
    public void setOriginalFileName(String originalFileName) {
        this.originalFileName = originalFileName;
    }
    
    public String getFilePath() {
        return filePath;
    }
    
    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }
    
    public String getFileUrl() {
        return fileUrl;
    }
    
    public void setFileUrl(String fileUrl) {
        this.fileUrl = fileUrl;
    }
    
    public String getFileSize() {
        return fileSize;
    }
    
    public void setFileSize(String fileSize) {
        this.fileSize = fileSize;
    }
    
    public String getMimeType() {
        return mimeType;
    }
    
    public void setMimeType(String mimeType) {
        this.mimeType = mimeType;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getLocation() {
        return location;
    }
    
    public void setLocation(String location) {
        this.location = location;
    }
    
    public LocalDateTime getCaptureTime() {
        return captureTime;
    }
    
    public void setCaptureTime(LocalDateTime captureTime) {
        this.captureTime = captureTime;
    }
    
    public List<PhotoAnnotationDTO> getAnnotations() {
        return annotations;
    }
    
    public void setAnnotations(List<PhotoAnnotationDTO> annotations) {
        this.annotations = annotations;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}