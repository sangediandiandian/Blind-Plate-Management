package com.blindplate.service.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 作业许可证DTO
 */
public class WorkPermitDTO {
    
    private String id;
    private String permitNumber;
    private String permitType;
    private String workPackageId;
    private String title;
    private String description;
    private String applicant;
    private String approver;
    private String workLocation;
    private LocalDateTime plannedStartTime;
    private LocalDateTime plannedEndTime;
    private LocalDateTime actualStartTime;
    private LocalDateTime actualEndTime;
    private String status;
    private String riskLevel;
    private List<String> safetyMeasures;
    private List<String> attachments;
    private String externalSystemId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Constructors
    public WorkPermitDTO() {}
    
    public WorkPermitDTO(String permitNumber, String permitType, String workPackageId) {
        this.permitNumber = permitNumber;
        this.permitType = permitType;
        this.workPackageId = workPackageId;
    }
    
    // Getters and Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getPermitNumber() {
        return permitNumber;
    }
    
    public void setPermitNumber(String permitNumber) {
        this.permitNumber = permitNumber;
    }
    
    public String getPermitType() {
        return permitType;
    }
    
    public void setPermitType(String permitType) {
        this.permitType = permitType;
    }
    
    public String getWorkPackageId() {
        return workPackageId;
    }
    
    public void setWorkPackageId(String workPackageId) {
        this.workPackageId = workPackageId;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getApplicant() {
        return applicant;
    }
    
    public void setApplicant(String applicant) {
        this.applicant = applicant;
    }
    
    public String getApprover() {
        return approver;
    }
    
    public void setApprover(String approver) {
        this.approver = approver;
    }
    
    public String getWorkLocation() {
        return workLocation;
    }
    
    public void setWorkLocation(String workLocation) {
        this.workLocation = workLocation;
    }
    
    public LocalDateTime getPlannedStartTime() {
        return plannedStartTime;
    }
    
    public void setPlannedStartTime(LocalDateTime plannedStartTime) {
        this.plannedStartTime = plannedStartTime;
    }
    
    public LocalDateTime getPlannedEndTime() {
        return plannedEndTime;
    }
    
    public void setPlannedEndTime(LocalDateTime plannedEndTime) {
        this.plannedEndTime = plannedEndTime;
    }
    
    public LocalDateTime getActualStartTime() {
        return actualStartTime;
    }
    
    public void setActualStartTime(LocalDateTime actualStartTime) {
        this.actualStartTime = actualStartTime;
    }
    
    public LocalDateTime getActualEndTime() {
        return actualEndTime;
    }
    
    public void setActualEndTime(LocalDateTime actualEndTime) {
        this.actualEndTime = actualEndTime;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getRiskLevel() {
        return riskLevel;
    }
    
    public void setRiskLevel(String riskLevel) {
        this.riskLevel = riskLevel;
    }
    
    public List<String> getSafetyMeasures() {
        return safetyMeasures;
    }
    
    public void setSafetyMeasures(List<String> safetyMeasures) {
        this.safetyMeasures = safetyMeasures;
    }
    
    public List<String> getAttachments() {
        return attachments;
    }
    
    public void setAttachments(List<String> attachments) {
        this.attachments = attachments;
    }
    
    public String getExternalSystemId() {
        return externalSystemId;
    }
    
    public void setExternalSystemId(String externalSystemId) {
        this.externalSystemId = externalSystemId;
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