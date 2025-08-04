package com.blindplate.service.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 人员指派实体
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("personnel_assignment")
public class PersonnelAssignment {
    
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.ASSIGN_UUID)
    private String id;
    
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
     * 被指派用户ID
     */
    @TableField("assigned_user_id")
    private String assignedUserId;
    
    /**
     * 工作组ID（可选）
     */
    @TableField("work_group_id")
    private String workGroupId;
    
    /**
     * 指派类型：CONSTRUCTOR-施工人员，INSPECTOR-验收人员，SUPERVISOR-监督人员
     */
    @TableField("assignment_type")
    private String assignmentType;
    
    /**
     * 指派角色：PRIMARY-主要负责人，SECONDARY-协助人员，BACKUP-备用人员
     */
    @TableField("assignment_role")
    private String assignmentRole;
    
    /**
     * 专业要求
     */
    @TableField("specialty_requirement")
    private String specialtyRequirement;
    
    /**
     * 资质要求
     */
    @TableField("qualification_requirement")
    private String qualificationRequirement;
    
    /**
     * 指派开始时间
     */
    @TableField("start_time")
    private LocalDateTime startTime;
    
    /**
     * 指派结束时间
     */
    @TableField("end_time")
    private LocalDateTime endTime;
    
    /**
     * 指派状态：ASSIGNED-已指派，ACCEPTED-已接受，REJECTED-已拒绝，COMPLETED-已完成
     */
    @TableField("status")
    private String status;
    
    /**
     * 指派备注
     */
    @TableField("remarks")
    private String remarks;
    
    /**
     * 指派人ID
     */
    @TableField("assigned_by")
    private String assignedBy;
    
    /**
     * 指派时间
     */
    @TableField("assigned_at")
    private LocalDateTime assignedAt;
    
    /**
     * 接受时间
     */
    @TableField("accepted_at")
    private LocalDateTime acceptedAt;
    
    /**
     * 完成时间
     */
    @TableField("completed_at")
    private LocalDateTime completedAt;
    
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
     * 盲板计划信息（非数据库字段）
     */
    @TableField(exist = false)
    private BlindPlatePlan blindPlatePlan;
    
    /**
     * 工作包信息（非数据库字段）
     */
    @TableField(exist = false)
    private WorkPackage workPackage;
    
    /**
     * 被指派用户信息（非数据库字段）
     */
    @TableField(exist = false)
    private User assignedUser;
    
    /**
     * 工作组信息（非数据库字段）
     */
    @TableField(exist = false)
    private WorkGroup workGroup;
    
    /**
     * 指派人信息（非数据库字段）
     */
    @TableField(exist = false)
    private User assignedByUser;
}