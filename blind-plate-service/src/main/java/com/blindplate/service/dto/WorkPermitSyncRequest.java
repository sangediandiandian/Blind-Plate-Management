package com.blindplate.service.dto;

import java.time.LocalDateTime;

/**
 * 作业许可证同步请求DTO
 */
public class WorkPermitSyncRequest {
    
    private String permitId;
    private String externalSystemId;
    private String status;
    private LocalDateTime actualStartTime;
    private LocalDateTime actualEndTime;
    private String approver;
    private String remarks;
    private LocalDateTime syncTime;
    
    // Constructors
    public WorkPermitSyncRequest() {}
    
    public WorkPermitSyncRequest(String permitId, String externalSystemId) {
        this.permitId = permitId;
        this.externalSystemId = externalSystemId;
    }
    
    // Getters and Setters
    public String getPermitId() {
        return permitId;
    }
    
    public void setPermitId(String permitId) {
        this.permitId = permitId;
    }
    
    public String getExternalSystemId() {
        return externalSystemId;
    }
    
    public void setExternalSystemId(String externalSystemId) {
        this.externalSystemId = externalSystemId;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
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
    
    public String getApprover() {
        return approver;
    }
    
    public void setApprover(String approver) {
        this.approver = approver;
    }
    
    public String getRemarks() {
        return remarks;
    }
    
    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
    
    public LocalDateTime getSyncTime() {
        return syncTime;
    }
    
    public void setSyncTime(LocalDateTime syncTime) {
        this.syncTime = syncTime;
    }
}