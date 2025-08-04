package com.blindplate.service.dto;

/**
 * 验收管控模板查询请求
 */
public class InspectionTemplateQueryRequest extends BaseQueryRequest {
    
    private String organizationId;
    private String level;
    private String type;
    private String status;
    private String name;
    
    // Constructors
    public InspectionTemplateQueryRequest() {}
    
    public InspectionTemplateQueryRequest(String organizationId, String level, String type, String status) {
        this.organizationId = organizationId;
        this.level = level;
        this.type = type;
        this.status = status;
    }
    
    // Getters and Setters
    public String getOrganizationId() {
        return organizationId;
    }
    
    public void setOrganizationId(String organizationId) {
        this.organizationId = organizationId;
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
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
}