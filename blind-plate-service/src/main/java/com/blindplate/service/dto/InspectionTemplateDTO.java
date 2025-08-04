package com.blindplate.service.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 验收管控模板DTO
 */
public class InspectionTemplateDTO {
    
    private String id;
    private String name;
    private String description;
    private String organizationId;
    private String organizationName;
    private String level; // 层级：WORKSHOP(车间级), UNIT(装置级), DEPARTMENT(部门级)
    private String type; // 模板类型：BLIND_PLATE_REMOVAL(盲板抽取), BLIND_PLATE_INSTALLATION(盲板安装)
    private String status; // 状态：ACTIVE(启用), INACTIVE(停用)
    private List<InspectionNodeDTO> inspectionNodes;
    private String createdBy;
    private LocalDateTime createdAt;
    private String updatedBy;
    private LocalDateTime updatedAt;
    
    // Constructors
    public InspectionTemplateDTO() {}
    
    public InspectionTemplateDTO(String id, String name, String description, String organizationId, 
                                String level, String type, String status) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.organizationId = organizationId;
        this.level = level;
        this.type = type;
        this.status = status;
    }
    
    // Getters and Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getOrganizationId() {
        return organizationId;
    }
    
    public void setOrganizationId(String organizationId) {
        this.organizationId = organizationId;
    }
    
    public String getOrganizationName() {
        return organizationName;
    }
    
    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
    }
    
    public String getLevel() {
        return level;
    }
    
    public void setLevel(String level) {
        this.level = level;
    }
    
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public List<InspectionNodeDTO> getInspectionNodes() {
        return inspectionNodes;
    }
    
    public void setInspectionNodes(List<InspectionNodeDTO> inspectionNodes) {
        this.inspectionNodes = inspectionNodes;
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
    
    public String getUpdatedBy() {
        return updatedBy;
    }
    
    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}