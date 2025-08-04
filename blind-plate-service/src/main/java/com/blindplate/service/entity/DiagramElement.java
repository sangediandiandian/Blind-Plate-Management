package com.blindplate.service.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 流程图元素实体
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("diagram_element")
public class DiagramElement {
    
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.ASSIGN_UUID)
    private String id;
    
    /**
     * 所属流程图ID
     */
    @TableField("diagram_id")
    private String diagramId;
    
    /**
     * 元素名称
     */
    @TableField("name")
    private String name;
    
    /**
     * 元素类型：设备、管线、阀门、盲板点等
     */
    @TableField("type")
    private String type;
    
    /**
     * 元素子类型：具体的设备类型或管线类型
     */
    @TableField("sub_type")
    private String subType;
    
    /**
     * 元素在SVG中的ID
     */
    @TableField("svg_element_id")
    private String svgElementId;
    
    /**
     * X坐标
     */
    @TableField("x_coordinate")
    private Double xCoordinate;
    
    /**
     * Y坐标
     */
    @TableField("y_coordinate")
    private Double yCoordinate;
    
    /**
     * 宽度
     */
    @TableField("width")
    private Double width;
    
    /**
     * 高度
     */
    @TableField("height")
    private Double height;
    
    /**
     * 旋转角度
     */
    @TableField("rotation")
    private Double rotation;
    
    /**
     * 元素样式属性（JSON格式）
     */
    @TableField("style_properties")
    private String styleProperties;
    
    /**
     * 关联的设备ID（外部系统）
     */
    @TableField("equipment_id")
    private String equipmentId;
    
    /**
     * 关联的管线ID（外部系统）
     */
    @TableField("pipeline_id")
    private String pipelineId;
    
    /**
     * 关联的法兰副点位ID
     */
    @TableField("flange_point_id")
    private String flangePointId;
    
    /**
     * 元素属性（JSON格式）
     */
    @TableField("properties")
    private String properties;
    
    /**
     * 元素描述
     */
    @TableField("description")
    private String description;
    
    /**
     * 是否可交互：1-是，0-否
     */
    @TableField("is_interactive")
    private Integer isInteractive;
    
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
     * 所属流程图信息（非数据库字段）
     */
    @TableField(exist = false)
    private Diagram diagram;
}