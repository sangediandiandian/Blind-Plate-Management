package com.blindplate.service.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 人员资质查询请求
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class PersonnelQualificationQueryRequest extends BaseQueryRequest {
    
    /**
     * 用户ID
     */
    private String userId;
    
    /**
     * 用户姓名（模糊查询）
     */
    private String userName;
    
    /**
     * 用户工号
     */
    private String employeeNo;
    
    /**
     * 资质类型
     */
    private String qualificationType;
    
    /**
     * 资质名称（模糊查询）
     */
    private String qualificationName;
    
    /**
     * 资质等级
     */
    private String qualificationLevel;
    
    /**
     * 适用专业
     */
    private String applicableSpecialty;
    
    /**
     * 适用作业类型
     */
    private String applicableWorkType;
    
    /**
     * 资质状态
     */
    private String status;
    
    /**
     * 是否即将过期
     */
    private Boolean isExpiringSoon;
    
    /**
     * 组织ID
     */
    private String organizationId;
}