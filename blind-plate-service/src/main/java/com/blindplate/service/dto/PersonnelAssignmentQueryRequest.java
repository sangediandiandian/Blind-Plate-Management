package com.blindplate.service.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 人员指派查询请求
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class PersonnelAssignmentQueryRequest extends BaseQueryRequest {
    
    /**
     * 盲板计划ID
     */
    private String blindPlatePlanId;
    
    /**
     * 工作包ID
     */
    private String workPackageId;
    
    /**
     * 被指派用户ID
     */
    private String assignedUserId;
    
    /**
     * 被指派用户姓名（模糊查询）
     */
    private String assignedUserName;
    
    /**
     * 工作组ID
     */
    private String workGroupId;
    
    /**
     * 指派类型
     */
    private String assignmentType;
    
    /**
     * 指派角色
     */
    private String assignmentRole;
    
    /**
     * 指派状态
     */
    private String status;
    
    /**
     * 指派人ID
     */
    private String assignedBy;
    
    /**
     * 指派开始时间（起始）
     */
    private LocalDateTime startTimeFrom;
    
    /**
     * 指派开始时间（结束）
     */
    private LocalDateTime startTimeTo;
    
    /**
     * 组织ID
     */
    private String organizationId;
}