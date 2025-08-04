package com.blindplate.service.dto;

import java.time.LocalDateTime;

/**
 * 照片标注DTO（图+功能）
 */
public class PhotoAnnotationDTO {
    
    private String id;
    private String photoId;
    private String annotationType;
    private String annotationText;
    private String annotationColor;
    private Double positionX;
    private Double positionY;
    private Double width;
    private Double height;
    private String shape;
    private String targetObjectType;
    private String targetObjectId;
    private String targetObjectName;
    private String createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Getters and Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getPhotoId() {
        return photoId;
    }
    
    public void setPhotoId(String photoId) {
        this.photoId = photoId;
    }
    
    public String getAnnotationType() {
        return annotationType;
    }
    
    public void setAnnotationType(String annotationType) {
        this.annotationType = annotationType;
    }
    
    public String getAnnotationText() {
        return annotationText;
    }
    
    public void setAnnotationText(String annotationText) {
        this.annotationText = annotationText;
    }
    
    public String getAnnotationColor() {
        return annotationColor;
    }
    
    public void setAnnotationColor(String annotationColor) {
        this.annotationColor = annotationColor;
    }
    
    public Double getPositionX() {
        return positionX;
    }
    
    public void setPositionX(Double positionX) {
        this.positionX = positionX;
    }
    
    public Double getPositionY() {
        return positionY;
    }
    
    public void setPositionY(Double positionY) {
        this.positionY = positionY;
    }
    
    public Double getWidth() {
        return width;
    }
    
    public void setWidth(Double width) {
        this.width = width;
    }
    
    public Double getHeight() {
        return height;
    }
    
    public void setHeight(Double height) {
        this.height = height;
    }
    
    public String getShape() {
        return shape;
    }
    
    public void setShape(String shape) {
        this.shape = shape;
    }
    
    public String getTargetObjectType() {
        return targetObjectType;
    }
    
    public void setTargetObjectType(String targetObjectType) {
        this.targetObjectType = targetObjectType;
    }
    
    public String getTargetObjectId() {
        return targetObjectId;
    }
    
    public void setTargetObjectId(String targetObjectId) {
        this.targetObjectId = targetObjectId;
    }
    
    public String getTargetObjectName() {
        return targetObjectName;
    }
    
    public void setTargetObjectName(String targetObjectName) {
        this.targetObjectName = targetObjectName;
    }
    
    public String getCreatedBy() {
        return createdBy;
    }
    
    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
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