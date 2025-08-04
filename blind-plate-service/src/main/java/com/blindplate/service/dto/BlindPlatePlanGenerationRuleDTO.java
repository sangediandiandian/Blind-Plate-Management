package com.blindplate.service.dto;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 盲板计划生成规则配置
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BlindPlatePlanGenerationRuleDTO {
    
    /**
     * 包含的图元类型列表
     */
    private List<String> includedElementTypes;
    
    /**
     * 排除的图元类型列表
     */
    private List<String> excludedElementTypes;
    
    /**
     * 图元类型与盲板类型的映射关系
     */
    private Map<String, String> elementTypeToBlindPlateTypeMapping;
    
    /**
     * 图元类型与操作类型的映射关系
     */
    private Map<String, String> elementTypeToOperationTypeMapping;
    
    /**
     * 图元类型与优先级的映射关系
     */
    private Map<String, String> elementTypeToPriorityMapping;
    
    /**
     * 图元类型与风险等级的映射关系
     */
    private Map<String, String> elementTypeToRiskLevelMapping;
    
    /**
     * 是否自动关联法兰副点位
     */
    private Boolean autoLinkFlangePoints;
    
    /**
     * 是否生成二维码
     */
    private Boolean generateQRCode;
    
    /**
     * 计划编号生成规则
     */
    private String planNoGenerationRule;
    
    /**
     * 默认安全注意事项模板
     */
    private String defaultSafetyNotesTemplate;
    
    /**
     * 默认作业要求模板
     */
    private String defaultWorkRequirementsTemplate;
    
    /**
     * 默认验收标准模板
     */
    private String defaultAcceptanceCriteriaTemplate;
}