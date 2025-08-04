package com.blindplate.service.entity;

import java.util.List;

/**
 * 验收节点实体
 */
public class InspectionNode {
    
    private String id;
    private String templateId;
    private String name;
    private String description;
    private Integer sequence; // 节点顺序
    private String nodeType; // 节点类型：SAFETY_BRIEFING(安全技术交底), NODE_INSPECTION(节点验收), COMPLETION_VERIFICATION(完工验证)
    private Boolean required; // 是否必需
    private Boolean requiresPhoto; // 是否需要照片
    private Boolean requiresSignature; // 是否需要签名
    
    // 关联的验收标准
    private List<InspectionStandard> inspectionStandards;
    
    // Constructors
    public InspectionNode() {}
    
    public InspectionNode(String id, String templateId, String name, String nodeType, 
                         Integer sequence, Boolean required) {
        this.id = id;
        this.templateId = templateId;
        this.name = name;
        this.nodeType = nodeType;
        this.sequence = sequence;
        this.required = required;
        this.requiresPhoto = false;
        this.requiresSignature = false;
    }
    
    // Getters and Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getTemplateId() {
        return templateId;
    }
    
    public void setTemplateId(String templateId) {
        this.templateId = templateId;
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
    
    public Integer getSequence() {
        return sequence;
    }
    
    public void setSequence(Integer sequence) {
        this.sequence = sequence;
    }
    
    public String getNodeType() {
        return nodeType;
    }
    
    public void setNodeType(String nodeType) {
        this.nodeType = nodeType;
    }
    
    public Boolean getRequired() {
        return required;
    }
    
    public void setRequired(Boolean required) {
        this.required = required;
    }
    
    public Boolean getRequiresPhoto() {
        return requiresPhoto;
    }
    
    public void setRequiresPhoto(Boolean requiresPhoto) {
        this.requiresPhoto = requiresPhoto;
    }
    
    public Boolean getRequiresSignature() {
        return requiresSignature;
    }
    
    public void setRequiresSignature(Boolean requiresSignature) {
        this.requiresSignature = requiresSignature;
    }
    
    public List<InspectionStandard> getInspectionStandards() {
        return inspectionStandards;
    }
    
    public void setInspectionStandards(List<InspectionStandard> inspectionStandards) {
        this.inspectionStandards = inspectionStandards;
    }
}