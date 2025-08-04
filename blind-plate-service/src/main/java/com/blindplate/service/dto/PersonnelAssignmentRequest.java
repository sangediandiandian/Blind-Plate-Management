package com.blindplate.service.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 人员指派请求
 */
@Data
public class PersonnelAssignmentRequest {
    
    /**
     * 盲板计划ID列表（批量指派时使用）
     */
    private List<String> blindPlatePlanIds;
    
    /**
     * 工作包ID（批量指派整个工作包时使用）
     */
    private String workPackageId;
    
    /**
     * 指派信息列表
     */
    @NotNull(message = "指派信息不能为空")
    private List<AssignmentInfo> assignments;
    
    /**
     * 指派信息
     */
    @Data
    public static class AssignmentInfo {
        
        /**
         * 被指派用户ID
         */
        @NotBlank(message = "被指派用户ID不能为空")
        private String assignedUserId;
        
        /**
         * 工作组ID（可选）
         */
        private String workGroupId;
        
        /**
         * 指派类型：CONSTRUCTOR-施工人员，INSPECTOR-验收人员，SUPERVISOR-监督人员
         */
        @NotBlank(message = "指派类型不能为空")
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
         * 指派备注
         */
        private String remarks;
    }
}