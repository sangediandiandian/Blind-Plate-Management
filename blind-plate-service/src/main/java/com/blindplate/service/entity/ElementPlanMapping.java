package com.blindplate.service.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 图元与计划条目映射关系实体
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("element_plan_mapping")
public class ElementPlanMapping {
    
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.ASSIGN_UUID)
    private String id;
    
    /**
     * 流程图元素ID
     */
    @TableField("diagram_element_id")
    private String diagramElementId;
    
    /**
     * 盲板计划ID
     */
    @TableField("blind_plate_plan_id")
    private String blindPlatePlanId;
    
    /**
     * 工作包ID
     */
    @TableField("work_package_id")
    private String workPackageId;
    
    /**
     * 映射类型：AUTO-自动生成，MANUAL-手动关联
     */
    @TableField("mapping_type")
    private String mappingType;
    
    /**
     * 映射状态：ACTIVE-有效，INACTIVE-无效
     */
    @TableField("mapping_status")
    private String mappingStatus;
    
    /**
     * 映射描述
     */
    @TableField("mapping_description")
    private String mappingDescription;
    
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
     * 关联的流程图元素信息（非数据库字段）
     */
    @TableField(exist = false)
    private DiagramElement diagramElement;
    
    /**
     * 关联的盲板计划信息（非数据库字段）
     */
    @TableField(exist = false)
    private BlindPlatePlan blindPlatePlan;
    
    /**
     * 关联的工作包信息（非数据库字段）
     */
    @TableField(exist = false)
    private WorkPackage workPackage;
}