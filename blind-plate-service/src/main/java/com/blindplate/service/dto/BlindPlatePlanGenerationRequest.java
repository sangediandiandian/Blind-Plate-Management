package com.blindplate.service.dto;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 盲板计划生成请求
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BlindPlatePlanGenerationRequest {
    
    /**
     * 工作包ID
     */
    private String workPackageId;
    
    /**
     * 流程图ID
     */
    private String diagramId;
    
    /**
     * 生成模式：AUTO-自动生成，SELECTIVE-选择性生成
     */
    private String generationMode;
    
    /**
     * 选择的图元ID列表（选择性生成时使用）
     */
    private List<String> selectedElementIds;
    
    /**
     * 默认操作类型
     */
    private String defaultOperationType;
    
    /**
     * 默认优先级
     */
    private String defaultPriority;
    
    /**
     * 默认风险等级
     */
    private String defaultRiskLevel;
    
    /**
     * 计划开始时间
     */
    private LocalDateTime plannedStartTime;
    
    /**
     * 计划结束时间
     */
    private LocalDateTime plannedEndTime;
    
    /**
     * 是否覆盖已存在的计划
     */
    private Boolean overrideExisting;
    
    /**
     * 生成规则配置
     */
    private BlindPlatePlanGenerationRuleDTO generationRule;
}