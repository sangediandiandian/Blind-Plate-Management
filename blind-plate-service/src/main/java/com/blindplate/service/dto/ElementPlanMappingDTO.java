package com.blindplate.service.dto;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

/**
 * 图元与计划条目映射关系数据传输对象
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ElementPlanMappingDTO {
    
    /**
     * 主键ID
     */
    private String id;
    
    /**
     * 流程图元素ID
     */
    private String diagramElementId;
    
    /**
     * 盲板计划ID
     */
    private String blindPlatePlanId;
    
    /**
     * 工作包ID
     */
    private String workPackageId;
    
    /**
     * 映射类型：AUTO-自动生成，MANUAL-手动关联
     */
    private String mappingType;
    
    /**
     * 映射状态：ACTIVE-有效，INACTIVE-无效
     */
    private String mappingStatus;
    
    /**
     * 映射描述
     */
    private String mappingDescription;
    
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
     * 更新人
     */
    private String updatedBy;
    
    /**
     * 关联的流程图元素信息
     */
    private DiagramElementDTO diagramElement;
    
    /**
     * 关联的盲板计划信息
     */
    private BlindPlatePlanDTO blindPlatePlan;
}