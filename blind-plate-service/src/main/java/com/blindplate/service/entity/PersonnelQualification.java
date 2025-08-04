package com.blindplate.service.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 人员资质实体
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("personnel_qualification")
public class PersonnelQualification {
    
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.ASSIGN_UUID)
    private String id;
    
    /**
     * 用户ID
     */
    @TableField("user_id")
    private String userId;
    
    /**
     * 资质类型：SAFETY_CERTIFICATE-安全证书，SKILL_CERTIFICATE-技能证书，OPERATION_PERMIT-操作许可等
     */
    @TableField("qualification_type")
    private String qualificationType;
    
    /**
     * 资质名称
     */
    @TableField("qualification_name")
    private String qualificationName;
    
    /**
     * 资质编号
     */
    @TableField("qualification_no")
    private String qualificationNo;
    
    /**
     * 颁发机构
     */
    @TableField("issuing_authority")
    private String issuingAuthority;
    
    /**
     * 颁发日期
     */
    @TableField("issue_date")
    private LocalDate issueDate;
    
    /**
     * 有效期开始日期
     */
    @TableField("valid_from")
    private LocalDate validFrom;
    
    /**
     * 有效期结束日期
     */
    @TableField("valid_to")
    private LocalDate validTo;
    
    /**
     * 资质等级：A-高级，B-中级，C-初级
     */
    @TableField("qualification_level")
    private String qualificationLevel;
    
    /**
     * 适用专业：MECHANICAL-机械，ELECTRICAL-电气，INSTRUMENTATION-仪表等
     */
    @TableField("applicable_specialty")
    private String applicableSpecialty;
    
    /**
     * 适用作业类型：BLIND_PLATE-盲板作业，WELDING-焊接作业等
     */
    @TableField("applicable_work_type")
    private String applicableWorkType;
    
    /**
     * 资质状态：VALID-有效，EXPIRED-已过期，SUSPENDED-暂停，REVOKED-撤销
     */
    @TableField("status")
    private String status;
    
    /**
     * 证书文件路径
     */
    @TableField("certificate_file_path")
    private String certificateFilePath;
    
    /**
     * 备注
     */
    @TableField("remarks")
    private String remarks;
    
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
     * 用户信息（非数据库字段）
     */
    @TableField(exist = false)
    private User user;
}