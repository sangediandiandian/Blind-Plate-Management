package com.blindplate.service.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * 创建工作包请求对象
 */
@Data
public class CreateWorkPackageRequest {
    
    /**
     * 工作包名称
     */
    @NotBlank(message = "工作包名称不能为空")
    private String name;
    
    /**
     * 工作包类型：DAILY-日常维护，MAINTENANCE-大修，EMERGENCY-紧急抢修
     */
    @NotBlank(message = "工作包类型不能为空")
    private String packageType;
    
    /**
     * 所属组织ID
     */
    @NotBlank(message = "所属组织不能为空")
    private String organizationId;
    
    /**
     * 关联流程图ID（可选）
     */
    private String diagramId;
    
    /**
     * 工作包描述
     */
    private String description;
    
    /**
     * 计划开始时间
     */
    @NotNull(message = "计划开始时间不能为空")
    private LocalDateTime plannedStartTime;
    
    /**
     * 计划结束时间
     */
    @NotNull(message = "计划结束时间不能为空")
    private LocalDateTime plannedEndTime;
    
    /**
     * 负责人ID
     */
    @NotBlank(message = "负责人不能为空")
    private String responsiblePersonId;
    
    /**
     * 施工单位
     */
    private String constructionUnit;
    
    /**
     * 优先级：HIGH-高，MEDIUM-中，LOW-低
     */
    private String priority = "MEDIUM";
    
    /**
     * 风险等级：HIGH-高风险，MEDIUM-中风险，LOW-低风险
     */
    private String riskLevel = "MEDIUM";
    
    /**
     * 模板ID（如果基于模板创建）
     */
    private String templateId;
    
    /**
     * 备注
     */
    private String remarks;
}