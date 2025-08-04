package com.blindplate.service.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 法兰副点位DTO
 */
@Data
public class FlangePointDTO {
    
    /**
     * 主键ID
     */
    private String id;
    
    /**
     * 法兰副编号
     */
    private String flangeNo;
    
    /**
     * 法兰副名称
     */
    private String flangeName;
    
    /**
     * 所属组织ID
     */
    private String organizationId;
    
    /**
     * 所属装置
     */
    private String unitName;
    
    /**
     * 所属系统
     */
    private String systemName;
    
    /**
     * 管线编号
     */
    private String pipelineNo;
    
    /**
     * 管线名称
     */
    private String pipelineName;
    
    /**
     * 介质名称
     */
    private String mediumName;
    
    /**
     * 设计压力(MPa)
     */
    private BigDecimal designPressure;
    
    /**
     * 设计温度(℃)
     */
    private BigDecimal designTemperature;
    
    /**
     * 法兰规格
     */
    private String flangeSpec;
    
    /**
     * 法兰等级
     */
    private String flangeGrade;
    
    /**
     * 法兰材质
     */
    private String flangeMaterial;
    
    /**
     * 盲板类型
     */
    private String blindPlateType;
    
    /**
     * 盲板规格
     */
    private String blindPlateSpec;
    
    /**
     * 盲板材质
     */
    private String blindPlateMaterial;
    
    /**
     * 位置描述
     */
    private String locationDesc;
    
    /**
     * X坐标
     */
    private BigDecimal coordinateX;
    
    /**
     * Y坐标
     */
    private BigDecimal coordinateY;
    
    /**
     * 关联的流程图ID
     */
    private String diagramId;
    
    /**
     * 关联的图元ID
     */
    private String elementId;
    
    /**
     * 备注
     */
    private String remarks;
    
    /**
     * 状态
     */
    private Integer status;
    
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
}