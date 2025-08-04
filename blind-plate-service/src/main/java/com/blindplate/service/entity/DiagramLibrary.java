package com.blindplate.service.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 流程图库实体
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("diagram_library")
public class DiagramLibrary {
    
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.ASSIGN_UUID)
    private String id;
    
    /**
     * 图库名称
     */
    @TableField("name")
    private String name;
    
    /**
     * 父级图库ID
     */
    @TableField("parent_id")
    private String parentId;
    
    /**
     * 所属组织ID
     */
    @TableField("organization_id")
    private String organizationId;
    
    /**
     * 图库类型：工艺单元、装置、厂区等
     */
    @TableField("type")
    private String type;
    
    /**
     * 图库编码
     */
    @TableField("code")
    private String code;
    
    /**
     * 图库描述
     */
    @TableField("description")
    private String description;
    
    /**
     * 排序号
     */
    @TableField("sort_order")
    private Integer sortOrder;
    
    /**
     * 图库路径（用于快速查询层级关系）
     */
    @TableField("path")
    private String path;
    
    /**
     * 层级深度
     */
    @TableField("level")
    private Integer level;
    
    /**
     * 是否为叶子节点：1-是，0-否
     */
    @TableField("is_leaf")
    private Integer isLeaf;
    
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
     * 子图库列表（非数据库字段）
     */
    @TableField(exist = false)
    private List<DiagramLibrary> children;
    
    /**
     * 图库中的流程图列表（非数据库字段）
     */
    @TableField(exist = false)
    private List<Diagram> diagrams;
    
    /**
     * 父级图库信息（非数据库字段）
     */
    @TableField(exist = false)
    private DiagramLibrary parent;
}