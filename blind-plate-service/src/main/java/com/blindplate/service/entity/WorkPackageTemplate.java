package com.blindplate.service.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 工作包模板实体
 * 用于管理工作包的标准模板
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("work_package_template")
public class WorkPackageTemplate {
    
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.ASSIGN_UUID)
    private String id;
    
    /**
     * 模板名称
     */
    @TableField("name")
    private String name;
    
    /**
     * 模板编号
     */
    @TableField("template_no")
    private String templateNo;
    
    /**
     * 模板类型：DAILY-日常维护，MAINTENANCE-大修，EMERGENCY-紧急抢修
     */
    @TableField("template_type")
    private String templateType;
    
    /**
     * 适用组织ID
     */
    @TableField("organization_id")
    private String organizationId;
    
    /**
     * 模板描述
     */
    @TableField("description")
    private String description;
    
    /**
     * 标准工期（小时）
     */
    @TableField("standard_duration")
    private Integer standardDuration;
    
    /**
     * 默认优先级：HIGH-高，MEDIUM-中，LOW-低
     */
    @TableField("default_priority")
    private String defaultPriority;
    
    /**
     * 默认风险等级：HIGH-高风险，MEDIUM-中风险，LOW-低风险
     */
    @TableField("default_risk_level")
    private String defaultRiskLevel;
    
    /**
     * 模板内容（JSON格式存储标准作业步骤）
     */
    @TableField("template_content")
    private String templateContent;
    
    /**
     * 是否启用：1-启用，0-禁用
     */
    @TableField("enabled")
    private Integer enabled;
    
    /**
     * 使用次数
     */
    @TableField("usage_count")
    private Integer usageCount;
    
    /**
     * 版本号
     */
    @TableField("version")
    private String version;
    
    /**
     * 创建时间
     */
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    
    /**
     * 创建人
     */
    @TableField("created_by")
    private String createdBy;
    
    /**
     * 更新人
     */
    @TableField("updated_by")
    private String updatedBy;
    
    /**
     * 逻辑删除标识：0-未删除，1-已删除
     */
    @TableLogic
    @TableField("deleted")
    private Integer deleted;
    
    /**
     * 所属组织信息（非数据库字段）
     */
    @TableField(exist = false)
    private Organization organization;
}