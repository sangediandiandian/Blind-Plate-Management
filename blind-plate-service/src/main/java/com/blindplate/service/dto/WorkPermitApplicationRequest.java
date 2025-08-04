package com.blindplate.service.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 作业许可证申请请求DTO
 */
public class WorkPermitApplicationRequest {
    
    private String workPackageId;
    private String permitType;
    private String title;
    private String description;
    private String workLocation;
    private LocalDateTime plannedStartTime;
    private LocalDateTime plannedEndTime;
    private String riskLevel;
    private List<String> safetyMeasures;
    private List<String> attachments;
    private String applicantId;
    private String organizationId;
    
    // Constructors
    public WorkPermitApplicationRequest() {}
    
    public WorkPermitApplicationRequest(String workPackageId, String permitType) {
        this.workPackageId = workPackageId;
        this.permitType = permitType;
    }
    
    // Getters and Setters
    public String getWorkPackageId() {
        return workPackageId;
    }
    
    public void setWorkPackageId(String workPackageId) {
        this.workPackageId = workPackageId;
    }
    
    public String getPermitType() {
        return permitType;
    }
    
    public void setPermitType(String permitType) {
        this.permitType = permitType;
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
    
    public String getApplicantId() {
        return applicantId;
    }
    
    public void setApplicantId(String applicantId) {
        this.applicantId = applicantId;
    }
    
    public String getOrganizationId() {
        return organizationId;
    }
    
    public void setOrganizationId(String organizationId) {
        this.organizationId = organizationId;
    }
}