package com.blindplate.service.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 工作包模板数据传输对象
 */
@Data
public class WorkPackageTemplateDTO {
    
    /**
     * 主键ID
     */
    private String id;
    
    /**
     * 模板名称
     */
    private String name;
    
    /**
     * 模板编号
     */
    private String templateNo;
    
    /**
     * 模板类型：DAILY-日常维护，MAINTENANCE-大修，EMERGENCY-紧急抢修
     */
    private String templateType;
    
    /**
     * 模板类型名称
     */
    private String templateTypeName;
    
    /**
     * 适用组织ID
     */
    private String organizationId;
    
    /**
     * 适用组织名称
     */
    private String organizationName;
    
    /**
     * 模板描述
     */
    private String description;
    
    /**
     * 标准工期（小时）
     */
    private Integer standardDuration;
    
    /**
     * 默认优先级：HIGH-高，MEDIUM-中，LOW-低
     */
    private String defaultPriority;
    
    /**
     * 默认优先级名称
     */
    private String defaultPriorityName;
    
    /**
     * 默认风险等级：HIGH-高风险，MEDIUM-中风险，LOW-低风险
     */
    private String defaultRiskLevel;
    
    /**
     * 默认风险等级名称
     */
    private String defaultRiskLevelName;
    
    /**
     * 模板内容（JSON格式存储标准作业步骤）
     */
    private String templateContent;
    
    /**
     * 是否启用：1-启用，0-禁用
     */
    private Integer enabled;
    
    /**
     * 启用状态名称
     */
    private String enabledName;
    
    /**
     * 使用次数
     */
    private Integer usageCount;
    
    /**
     * 版本号
     */
    private String version;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
    
    /**
     * 创建人
     */
    private String createdBy;
    
    /**
     * 创建人姓名
     */
    private String createdByName;
    
    /**
     * 更新人
     */
    private String updatedBy;
    
    /**
     * 更新人姓名
     */
    private String updatedByName;
}