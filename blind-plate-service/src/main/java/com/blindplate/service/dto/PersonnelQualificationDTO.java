package com.blindplate.service.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 人员资质DTO
 */
@Data
public class PersonnelQualificationDTO {
    
    /**
     * 主键ID
     */
    private String id;
    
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
     * 资质类型：SAFETY_CERTIFICATE-安全证书，SKILL_CERTIFICATE-技能证书，OPERATION_PERMIT-操作许可等
     */
    private String qualificationType;
    
    /**
     * 资质名称
     */
    private String qualificationName;
    
    /**
     * 资质编号
     */
    private String qualificationNo;
    
    /**
     * 颁发机构
     */
    private String issuingAuthority;
    
    /**
     * 颁发日期
     */
    private LocalDate issueDate;
    
    /**
     * 有效期开始日期
     */
    private LocalDate validFrom;
    
    /**
     * 有效期结束日期
     */
    private LocalDate validTo;
    
    /**
     * 资质等级：A-高级，B-中级，C-初级
     */
    private String qualificationLevel;
    
    /**
     * 适用专业：MECHANICAL-机械，ELECTRICAL-电气，INSTRUMENTATION-仪表等
     */
    private String applicableSpecialty;
    
    /**
     * 适用作业类型：BLIND_PLATE-盲板作业，WELDING-焊接作业等
     */
    private String applicableWorkType;
    
    /**
     * 资质状态：VALID-有效，EXPIRED-已过期，SUSPENDED-暂停，REVOKED-撤销
     */
    private String status;
    
    /**
     * 证书文件路径
     */
    private String certificateFilePath;
    
    /**
     * 备注
     */
    private String remarks;
    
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
    
    /**
     * 是否即将过期（30天内）
     */
    private Boolean isExpiringSoon;
    
    /**
     * 剩余有效天数
     */
    private Long remainingDays;
}