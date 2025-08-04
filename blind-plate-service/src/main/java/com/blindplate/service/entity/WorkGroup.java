package com.blindplate.service.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 工作组实体
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("work_group")
public class WorkGroup {
    
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.ASSIGN_UUID)
    private String id;
    
    /**
     * 工作组名称
     */
    @TableField("name")
    private String name;
    
    /**
     * 工作组编码
     */
    @TableField("code")
    private String code;
    
    /**
     * 工作组描述
     */
    @TableField("description")
    private String description;
    
    /**
     * 工作组类型：CONSTRUCTION-施工组，INSPECTION-验收组，SUPERVISION-监督组
     */
    @TableField("type")
    private String type;
    
    /**
     * 所属组织ID
     */
    @TableField("organization_id")
    private String organizationId;
    
    /**
     * 组长用户ID
     */
    @TableField("leader_id")
    private String leaderId;
    
    /**
     * 专业类别：MECHANICAL-机械，ELECTRICAL-电气，INSTRUMENTATION-仪表等
     */
    @TableField("specialty")
    private String specialty;
    
    /**
     * 资质等级：A-高级，B-中级，C-初级
     */
    @TableField("qualification_level")
    private String qualificationLevel;
    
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
     * 组长信息（非数据库字段）
     */
    @TableField(exist = false)
    private User leader;
    
    /**
     * 组织信息（非数据库字段）
     */
    @TableField(exist = false)
    private Organization organization;
    
    /**
     * 工作组成员列表（非数据库字段）
     */
    @TableField(exist = false)
    private List<WorkGroupMember> members;
}