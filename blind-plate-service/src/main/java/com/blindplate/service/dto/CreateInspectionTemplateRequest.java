package com.blindplate.service.dto;

import java.util.List;

/**
 * 创建验收管控模板请求
 */
public class CreateInspectionTemplateRequest {
    
    private String name;
    private String description;
    private String organizationId;
    private String level; // 层级：WORKSHOP, UNIT, DEPARTMENT
    private String type; // 模板类型：BLIND_PLATE_REMOVAL, BLIND_PLATE_INSTALLATION
    private List<InspectionNodeDTO> inspectionNodes;
    
    // Constructors
    public CreateInspectionTemplateRequest() {}
    
    public CreateInspectionTemplateRequest(String name, String description, String organizationId, 
                                          String level, String type) {
        this.name = name;
        this.description = description;
        this.organizationId = organizationId;
        this.level = level;
        this.type = type;
    }
    
    // Getters and Setters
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
    
    public List<InspectionNodeDTO> getInspectionNodes() {
        return inspectionNodes;
    }
    
    public void setInspectionNodes(List<InspectionNodeDTO> inspectionNodes) {
        this.inspectionNodes = inspectionNodes;
    }
}