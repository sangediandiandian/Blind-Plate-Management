package com.blindplate.service.dto;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

/**
 * 流程图元素数据传输对象
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DiagramElementDTO {
    
    /**
     * 主键ID
     */
    private String id;
    
    /**
     * 所属流程图ID
     */
    private String diagramId;
    
    /**
     * 元素名称
     */
    private String name;
    
    /**
     * 元素类型
     */
    private String type;
    
    /**
     * 元素子类型
     */
    private String subType;
    
    /**
     * 元素在SVG中的ID
     */
    private String svgElementId;
    
    /**
     * X坐标
     */
    private Double xCoordinate;
    
    /**
     * Y坐标
     */
    private Double yCoordinate;
    
    /**
     * 宽度
     */
    private Double width;
    
    /**
     * 高度
     */
    private Double height;
    
    /**
     * 旋转角度
     */
    private Double rotation;
    
    /**
     * 元素样式属性
     */
    private String styleProperties;
    
    /**
     * 关联的设备ID
     */
    private String equipmentId;
    
    /**
     * 关联的管线ID
     */
    private String pipelineId;
    
    /**
     * 关联的法兰副点位ID
     */
    private String flangePointId;
    
    /**
     * 元素属性
     */
    private String properties;
    
    /**
     * 元素描述
     */
    private String description;
    
    /**
     * 是否可交互
     */
    private Integer isInteractive;
    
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