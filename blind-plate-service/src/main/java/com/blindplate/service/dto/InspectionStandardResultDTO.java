package com.blindplate.service.dto;

import java.time.LocalDateTime;

/**
 * 验收标准检查结果DTO
 */
public class InspectionStandardResultDTO {
    
    private String id;
    private String inspectionRecordId;
    private String inspectionStandardId;
    private String standardName;
    private String standardDescription;
    private String checkResult;
    private String actualValue;
    private String expectedValue;
    private String unit;
    private String remarks;
    private String checkedBy;
    private LocalDateTime checkedAt;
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
    
    public String getInspectionStandardId() {
        return inspectionStandardId;
    }
    
    public void setInspectionStandardId(String inspectionStandardId) {
        this.inspectionStandardId = inspectionStandardId;
    }
    
    public String getStandardName() {
        return standardName;
    }
    
    public void setStandardName(String standardName) {
        this.standardName = standardName;
    }
    
    public String getStandardDescription() {
        return standardDescription;
    }
    
    public void setStandardDescription(String standardDescription) {
        this.standardDescription = standardDescription;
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
    
    public String getCheckedBy() {
        return checkedBy;
    }
    
    public void setCheckedBy(String checkedBy) {
        this.checkedBy = checkedBy;
    }
    
    public LocalDateTime getCheckedAt() {
        return checkedAt;
    }
    
    public void setCheckedAt(LocalDateTime checkedAt) {
        this.checkedAt = checkedAt;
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