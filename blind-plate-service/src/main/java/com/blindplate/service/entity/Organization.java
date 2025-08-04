package com.blindplate.service.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 组织架构实体
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("organization")
public class Organization {
    
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.ASSIGN_UUID)
    private String id;
    
    /**
     * 组织名称
     */
    @TableField("name")
    private String name;
    
    /**
     * 父级组织ID
     */
    @TableField("parent_id")
    private String parentId;
    
    /**
     * 组织类型：集团、生产厂、生产装置、工艺单元
     */
    @TableField("type")
    private String type;
    
    /**
     * 组织编码
     */
    @TableField("code")
    private String code;
    
    /**
     * 组织描述
     */
    @TableField("description")
    private String description;
    
    /**
     * 排序号
     */
    @TableField("sort_order")
    private Integer sortOrder;
    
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
     * 子组织列表（非数据库字段）
     */
    @TableField(exist = false)
    private List<Organization> children;
}