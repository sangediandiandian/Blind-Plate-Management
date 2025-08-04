package com.blindplate.service.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 作业记录实体
 * 用于记录盲板抽堵作业的详细操作记录
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("operation_record")
public class OperationRecord {
    
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.ASSIGN_UUID)
    private String id;
    
    /**
     * 关联的盲板台账ID
     */
    @TableField("ledger_id")
    private String ledgerId;
    
    /**
     * 关联的工作包ID
     */
    @TableField("work_package_id")
    private String workPackageId;
    
    /**
     * 关联的作业计划ID
     */
    @TableField("operation_plan_id")
    private String operationPlanId;
    
    /**
     * 操作类型：安装、拆除、验收、审批等
     */
    @TableField("operation_type")
    private String operationType;
    
    /**
     * 操作状态：进行中、已完成、已取消、异常
     */
    @TableField("operation_status")
    private String operationStatus;
    
    /**
     * 操作节点：安全技术交底、节点验收、完工验证等
     */
    @TableField("operation_node")
    private String operationNode;
    
    /**
     * 操作人员ID
     */
    @TableField("operator_id")
    private String operatorId;
    
    /**
     * 操作人员姓名
     */
    @TableField("operator_name")
    private String operatorName;
    
    /**
     * 验收人员ID
     */
    @TableField("inspector_id")
    private String inspectorId;
    
    /**
     * 验收人员姓名
     */
    @TableField("inspector_name")
    private String inspectorName;
    
    /**
     * 操作开始时间
     */
    @TableField("start_time")
    private LocalDateTime startTime;
    
    /**
     * 操作结束时间
     */
    @TableField("end_time")
    private LocalDateTime endTime;
    
    /**
     * 操作位置（GPS坐标或描述）
     */
    @TableField("operation_location")
    private String operationLocation;
    
    /**
     * 操作描述
     */
    @TableField("operation_description")
    private String operationDescription;
    
    /**
     * 操作结果：成功、失败、部分完成
     */
    @TableField("operation_result")
    private String operationResult;
    
    /**
     * 现场照片URL列表（JSON格式）
     */
    @TableField("photo_urls")
    private String photoUrls;
    
    /**
     * 电子签名数据
     */
    @TableField("signature_data")
    private String signatureData;
    
    /**
     * 备注信息
     */
    @TableField("remarks")
    private String remarks;
    
    /**
     * 质量检查结果
     */
    @TableField("quality_check_result")
    private String qualityCheckResult;
    
    /**
     * 安全检查结果
     */
    @TableField("safety_check_result")
    private String safetyCheckResult;
    
    /**
     * 异常信息
     */
    @TableField("exception_info")
    private String exceptionInfo;
    
    /**
     * 所属组织ID
     */
    @TableField("organization_id")
    private String organizationId;
    
    /**
     * 状态：1-有效，0-无效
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
     * 关联的盲板台账信息（非数据库字段）
     */
    @TableField(exist = false)
    private BlindPlateLedger blindPlateLedger;
    
    /**
     * 操作人员信息（非数据库字段）
     */
    @TableField(exist = false)
    private User operator;
    
    /**
     * 验收人员信息（非数据库字段）
     */
    @TableField(exist = false)
    private User inspector;
}