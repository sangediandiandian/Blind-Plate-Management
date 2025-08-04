package com.blindplate.service.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 现场验收记录DTO
 */
public class InspectionRecordDTO {
    
    private String id;
    private String blindPlatePlanId;
    private String workPackageId;
    private String inspectionNodeId;
    private String inspectionType;
    private String inspectorUserId;
    private String inspectorName;
    private String inspectionResult;
    private String remarks;
    private LocalDateTime inspectionTime;
    private String location;
    private String qrCode;
    private String status;
    
    // 电子签名信息
    private String signatureData;
    private String signatureType;
    private LocalDateTime signatureTime;
    private String signatureDeviceInfo;
    private String signatureIpAddress;
    
    // 照片和标注信息
    private List<InspectionPhotoDTO> photos;
    
    // 验收标准检查结果
    private List<InspectionStandardResultDTO> standardResults;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Getters and Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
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
    
    public String getInspectorName() {
        return inspectorName;
    }
    
    public void setInspectorName(String inspectorName) {
        this.inspectorName = inspectorName;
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
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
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
    
    public LocalDateTime getSignatureTime() {
        return signatureTime;
    }
    
    public void setSignatureTime(LocalDateTime signatureTime) {
        this.signatureTime = signatureTime;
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
    
    public List<InspectionPhotoDTO> getPhotos() {
        return photos;
    }
    
    public void setPhotos(List<InspectionPhotoDTO> photos) {
        this.photos = photos;
    }
    
    public List<InspectionStandardResultDTO> getStandardResults() {
        return standardResults;
    }
    
    public void setStandardResults(List<InspectionStandardResultDTO> standardResults) {
        this.standardResults = standardResults;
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