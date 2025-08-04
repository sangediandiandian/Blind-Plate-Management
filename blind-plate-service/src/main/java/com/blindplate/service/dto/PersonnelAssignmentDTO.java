package com.blindplate.service.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 人员指派DTO
 */
@Data
public class PersonnelAssignmentDTO {
    
    /**
     * 主键ID
     */
    private String id;
    
    /**
     * 盲板计划ID
     */
    private String blindPlatePlanId;
    
    /**
     * 盲板计划编号
     */
    private String blindPlatePlanNo;
    
    /**
     * 盲板点位名称
     */
    private String blindPointName;
    
    /**
     * 工作包ID
     */
    private String workPackageId;
    
    /**
     * 工作包名称
     */
    private String workPackageName;
    
    /**
     * 被指派用户ID
     */
    private String assignedUserId;
    
    /**
     * 被指派用户姓名
     */
    private String assignedUserName;
    
    /**
     * 被指派用户工号
     */
    private String assignedUserEmployeeNo;
    
    /**
     * 被指派用户部门
     */
    private String assignedUserDepartment;
    
    /**
     * 工作组ID（可选）
     */
    private String workGroupId;
    
    /**
     * 工作组名称
     */
    private String workGroupName;
    
    /**
     * 指派类型：CONSTRUCTOR-施工人员，INSPECTOR-验收人员，SUPERVISOR-监督人员
     */
    private String assignmentType;
    
    /**
     * 指派角色：PRIMARY-主要负责人，SECONDARY-协助人员，BACKUP-备用人员
     */
    private String assignmentRole;
    
    /**
     * 专业要求
     */
    private String specialtyRequirement;
    
    /**
     * 资质要求
     */
    private String qualificationRequirement;
    
    /**
     * 指派开始时间
     */
    private LocalDateTime startTime;
    
    /**
     * 指派结束时间
     */
    private LocalDateTime endTime;
    
    /**
     * 指派状态：ASSIGNED-已指派，ACCEPTED-已接受，REJECTED-已拒绝，COMPLETED-已完成
     */
    private String status;
    
    /**
     * 指派备注
     */
    private String remarks;
    
    /**
     * 指派人ID
     */
    private String assignedBy;
    
    /**
     * 指派人姓名
     */
    private String assignedByName;
    
    /**
     * 指派时间
     */
    private LocalDateTime assignedAt;
    
    /**
     * 接受时间
     */
    private LocalDateTime acceptedAt;
    
    /**
     * 完成时间
     */
    private LocalDateTime completedAt;
    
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