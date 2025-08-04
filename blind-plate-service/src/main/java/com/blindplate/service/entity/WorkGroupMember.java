package com.blindplate.service.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 工作组成员实体
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("work_group_member")
public class WorkGroupMember {
    
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.ASSIGN_UUID)
    private String id;
    
    /**
     * 工作组ID
     */
    @TableField("work_group_id")
    private String workGroupId;
    
    /**
     * 用户ID
     */
    @TableField("user_id")
    private String userId;
    
    /**
     * 成员角色：LEADER-组长，MEMBER-成员，DEPUTY-副组长
     */
    @TableField("role")
    private String role;
    
    /**
     * 专业技能
     */
    @TableField("skills")
    private String skills;
    
    /**
     * 资质证书
     */
    @TableField("certifications")
    private String certifications;
    
    /**
     * 加入时间
     */
    @TableField("joined_at")
    private LocalDateTime joinedAt;
    
    /**
     * 状态：1-活跃，0-非活跃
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
     * 用户信息（非数据库字段）
     */
    @TableField(exist = false)
    private User user;
    
    /**
     * 工作组信息（非数据库字段）
     */
    @TableField(exist = false)
    private WorkGroup workGroup;
}