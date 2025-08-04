package com.blindplate.service.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 提交现场验收请求DTO
 */
public class SubmitInspectionRequest {
    
    private String blindPlatePlanId;
    private String workPackageId;
    private String inspectionNodeId;
    private String inspectionType;
    private String inspectorUserId;
    private String inspectionResult;
    private String remarks;
    private LocalDateTime inspectionTime;
    private String location;
    private String qrCode;
    
    // 电子签名信息
    private String signatureData;
    private String signatureType;
    private String signatureDeviceInfo;
    private String signatureIpAddress;
    
    // 照片信息
    private List<InspectionPhotoRequest> photos;
    
    // 验收标准检查结果
    private List<InspectionStandardResultRequest> standardResults;
    
    // 内部类：照片请求
    public static class InspectionPhotoRequest {
        private String fileName;
        private String originalFileName;
        private String filePath;
        private String fileUrl;
        private String fileSize;
        private String mimeType;
        private String description;
        private String location;
        private LocalDateTime captureTime;
        private List<PhotoAnnotationRequest> annotations;
        
        // Getters and Setters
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
        
        public List<PhotoAnnotationRequest> getAnnotations() {
            return annotations;
        }
        
        public void setAnnotations(List<PhotoAnnotationRequest> annotations) {
            this.annotations = annotations;
        }
    }
    
    // 内部类：照片标注请求
    public static class PhotoAnnotationRequest {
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
        
        // Getters and Setters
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
    }
    
    // 内部类：验收标准结果请求
    public static class InspectionStandardResultRequest {
        private String inspectionStandardId;
        private String checkResult;
        private String actualValue;
        private String expectedValue;
        private String unit;
        private String remarks;
        
        // Getters and Setters
        public String getInspectionStandardId() {
            return inspectionStandardId;
        }
        
        public void setInspectionStandardId(String inspectionStandardId) {
            this.inspectionStandardId = inspectionStandardId;
        }
        
        public String getCheckResult() {
            return checkResult;
        }
        
        public void setCheckResult(String checkResult) {
            this.checkResult = checkResult;
        }
        
        public String getActualValue() {
            return actualValue;
        }
        
        public void setActualValue(String actualValue) {
            this.actualValue = actualValue;
        }
        
        public String getExpectedValue() {
            return expectedValue;
        }
        
        public void setExpectedValue(String expectedValue) {
            this.expectedValue = expectedValue;
        }
        
        public String getUnit() {
            return unit;
        }
        
        public void setUnit(String unit) {
            this.unit = unit;
        }
        
        public String getRemarks() {
            return remarks;
        }
        
        public void setRemarks(String remarks) {
            this.remarks = remarks;
        }
    }
    
    // Main class Getters and Setters
    public String getBlindPlatePlanId() {
        return blindPlatePlanId;
    }
    
    public void setBlindPlatePlanId(String blindPlatePlanId) {
        this.blindPlatePlanId = blindPlatePlanId;
    }
    
    public String getWorkPackageId() {
        return workPackageId;
    }
    
    public void setWorkPackageId(String workPackageId) {
        this.workPackageId = workPackageId;
    }
    
    public String getInspectionNodeId() {
        return inspectionNodeId;
    }
    
    public void setInspectionNodeId(String inspectionNodeId) {
        this.inspectionNodeId = inspectionNodeId;
    }
    
    public String getInspectionType() {
        return inspectionType;
    }
    
    public void setInspectionType(String inspectionType) {
        this.inspectionType = inspectionType;
    }
    
    public String getInspectorUserId() {
        return inspectorUserId;
    }
    
    public void setInspectorUserId(String inspectorUserId) {
        this.inspectorUserId = inspectorUserId;
    }
    
    public String getInspectionResult() {
        return inspectionResult;
    }
    
    public void setInspectionResult(String inspectionResult) {
        this.inspectionResult = inspectionResult;
    }
    
    public String getRemarks() {
        return remarks;
    }
    
    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
    
    public LocalDateTime getInspectionTime() {
        return inspectionTime;
    }
    
    public void setInspectionTime(LocalDateTime inspectionTime) {
        this.inspectionTime = inspectionTime;
    }
    
    public String getLocation() {
        return location;
    }
    
    public void setLocation(String location) {
        this.location = location;
    }
    
    public String getQrCode() {
        return qrCode;
    }
    
    public void setQrCode(String qrCode) {
        this.qrCode = qrCode;
    }
    
    public String getSignatureData() {
        return signatureData;
    }
    
    public void setSignatureData(String signatureData) {
        this.signatureData = signatureData;
    }
    
    public String getSignatureType() {
        return signatureType;
    }
    
    public void setSignatureType(String signatureType) {
        this.signatureType = signatureType;
    }
    
    public String getSignatureDeviceInfo() {
        return signatureDeviceInfo;
    }
    
    public void setSignatureDeviceInfo(String signatureDeviceInfo) {
        this.signatureDeviceInfo = signatureDeviceInfo;
    }
    
    public String getSignatureIpAddress() {
        return signatureIpAddress;
    }
    
    public void setSignatureIpAddress(String signatureIpAddress) {
        this.signatureIpAddress = signatureIpAddress;
    }
    
    public List<InspectionPhotoRequest> getPhotos() {
        return photos;
    }
    
    public void setPhotos(List<InspectionPhotoRequest> photos) {
        this.photos = photos;
    }
    
    public List<InspectionStandardResultRequest> getStandardResults() {
        return standardResults;
    }
    
    public void setStandardResults(List<InspectionStandardResultRequest> standardResults) {
        this.standardResults = standardResults;
    }
}