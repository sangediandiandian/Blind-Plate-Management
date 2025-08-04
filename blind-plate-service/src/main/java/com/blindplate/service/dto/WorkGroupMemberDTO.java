package com.blindplate.service.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 工作组成员DTO
 */
@Data
public class WorkGroupMemberDTO {
    
    /**
     * 主键ID
     */
    private String id;
    
    /**
     * 工作组ID
     */
    private String workGroupId;
    
    /**
     * 工作组名称
     */
    private String workGroupName;
    
    /**
     * 用户ID
     */
    private String userId;
    
    /**
     * 用户姓名
     */
    private String userName;
    
    /**
     * 用户工号
     */
    private String employeeNo;
    
    /**
     * 用户部门
     */
    private String department;
    
    /**
     * 用户职位
     */
    private String position;
    
    /**
     * 成员角色：LEADER-组长，MEMBER-成员，DEPUTY-副组长
     */
    private String role;
    
    /**
     * 专业技能
     */
    private String skills;
    
    /**
     * 资质证书
     */
    private String certifications;
    
    /**
     * 加入时间
     */
    private LocalDateTime joinedAt;
    
    /**
     * 状态：1-活跃，0-非活跃
     */
    private Integer status;
    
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