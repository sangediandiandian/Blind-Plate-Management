package com.blindplate.service.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 盲板实体
 * 用于管理具体的盲板信息
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("blind_plate")
public class BlindPlate {
    
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.ASSIGN_UUID)
    private String id;
    
    /**
     * 盲板编号
     */
    @TableField("plate_no")
    private String plateNo;
    
    /**
     * 盲板名称
     */
    @TableField("plate_name")
    private String plateName;
    
    /**
     * 盲板类型：8字盲板、平面插板、眼镜盲板等
     */
    @TableField("plate_type")
    private String plateType;
    
    /**
     * 盲板规格
     */
    @TableField("plate_spec")
    private String plateSpec;
    
    /**
     * 盲板材质
     */
    @TableField("plate_material")
    private String plateMaterial;
    
    /**
     * 盲板厚度(mm)
     */
    @TableField("plate_thickness")
    private BigDecimal plateThickness;
    
    /**
     * 盲板重量(kg)
     */
    @TableField("plate_weight")
    private BigDecimal plateWeight;
    
    /**
     * 制造厂家
     */
    @TableField("manufacturer")
    private String manufacturer;
    
    /**
     * 制造日期
     */
    @TableField("manufacture_date")
    private LocalDateTime manufactureDate;
    
    /**
     * 检验日期
     */
    @TableField("inspection_date")
    private LocalDateTime inspectionDate;
    
    /**
     * 检验结果：合格、不合格
     */
    @TableField("inspection_result")
    private String inspectionResult;
    
    /**
     * 检验人员
     */
    @TableField("inspector")
    private String inspector;
    
    /**
     * 存放位置
     */
    @TableField("storage_location")
    private String storageLocation;
    
    /**
     * 当前状态：在库、使用中、维修中、报废
     */
    @TableField("current_status")
    private String currentStatus;
    
    /**
     * 所属组织ID
     */
    @TableField("organization_id")
    private String organizationId;
    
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
}