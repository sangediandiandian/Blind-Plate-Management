package com.blindplate.service.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 法兰副点位实体
 * 用于管理常用法兰副点位台账
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("flange_point")
public class FlangePoint {
    
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.ASSIGN_UUID)
    private String id;
    
    /**
     * 法兰副编号
     */
    @TableField("flange_no")
    private String flangeNo;
    
    /**
     * 法兰副名称
     */
    @TableField("flange_name")
    private String flangeName;
    
    /**
     * 所属组织ID
     */
    @TableField("organization_id")
    private String organizationId;
    
    /**
     * 所属装置
     */
    @TableField("unit_name")
    private String unitName;
    
    /**
     * 所属系统
     */
    @TableField("system_name")
    private String systemName;
    
    /**
     * 管线编号
     */
    @TableField("pipeline_no")
    private String pipelineNo;
    
    /**
     * 管线名称
     */
    @TableField("pipeline_name")
    private String pipelineName;
    
    /**
     * 介质名称
     */
    @TableField("medium_name")
    private String mediumName;
    
    /**
     * 设计压力(MPa)
     */
    @TableField("design_pressure")
    private BigDecimal designPressure;
    
    /**
     * 设计温度(℃)
     */
    @TableField("design_temperature")
    private BigDecimal designTemperature;
    
    /**
     * 法兰规格
     */
    @TableField("flange_spec")
    private String flangeSpec;
    
    /**
     * 法兰等级
     */
    @TableField("flange_grade")
    private String flangeGrade;
    
    /**
     * 法兰材质
     */
    @TableField("flange_material")
    private String flangeMaterial;
    
    /**
     * 盲板类型：8字盲板、平面插板等
     */
    @TableField("blind_plate_type")
    private String blindPlateType;
    
    /**
     * 盲板规格
     */
    @TableField("blind_plate_spec")
    private String blindPlateSpec;
    
    /**
     * 盲板材质
     */
    @TableField("blind_plate_material")
    private String blindPlateMaterial;
    
    /**
     * 位置描述
     */
    @TableField("location_desc")
    private String locationDesc;
    
    /**
     * X坐标（用于流程图定位）
     */
    @TableField("coordinate_x")
    private BigDecimal coordinateX;
    
    /**
     * Y坐标（用于流程图定位）
     */
    @TableField("coordinate_y")
    private BigDecimal coordinateY;
    
    /**
     * 关联的流程图ID
     */
    @TableField("diagram_id")
    private String diagramId;
    
    /**
     * 关联的图元ID
     */
    @TableField("element_id")
    private String elementId;
    
    /**
     * 备注
     */
    @TableField("remarks")
    private String remarks;
    
    /**
     * 状态：1-启用，0-禁用
     */
    @TableField("status")
    private Integer status;
    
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
    
    /**
     * 关联的流程图信息（非数据库字段）
     */
    @TableField(exist = false)
    private Diagram diagram;
}