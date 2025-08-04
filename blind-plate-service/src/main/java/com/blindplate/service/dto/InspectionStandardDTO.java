package com.blindplate.service.dto;

/**
 * 验收标准DTO
 */
public class InspectionStandardDTO {
    
    private String id;
    private String nodeId;
    private String name;
    private String description;
    private String standardType; // 标准类型：CHECKLIST(检查清单), MEASUREMENT(测量标准), VISUAL(目视检查)
    private String acceptanceCriteria; // 验收标准
    private Boolean required; // 是否必需
    private Integer sequence; // 顺序
    
    // Constructors
    public InspectionStandardDTO() {}
    
    public InspectionStandardDTO(String id, String nodeId, String name, String standardType, 
                                String acceptanceCriteria, Boolean required) {
        this.id = id;
        this.nodeId = nodeId;
        this.name = name;
        this.standardType = standardType;
        this.acceptanceCriteria = acceptanceCriteria;
        this.required = required;
    }
    
    // Getters and Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getNodeId() {
        return nodeId;
    }
    
    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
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
    
    public String getStandardType() {
        return standardType;
    }
    
    public void setStandardType(String standardType) {
        this.standardType = standardType;
    }
    
    public String getAcceptanceCriteria() {
        return acceptanceCriteria;
    }
    
    public void setAcceptanceCriteria(String acceptanceCriteria) {
        this.acceptanceCriteria = acceptanceCriteria;
    }
    
    public Boolean getRequired() {
        return required;
    }
    
    public void setRequired(Boolean required) {
        this.required = required;
    }
    
    public Integer getSequence() {
        return sequence;
    }
    
    public void setSequence(Integer sequence) {
        this.sequence = sequence;
    }
}