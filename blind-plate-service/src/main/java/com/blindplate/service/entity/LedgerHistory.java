package com.blindplate.service.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 台账历史记录实体
 * 用于追踪盲板台账的所有变更历史
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("ledger_history")
public class LedgerHistory {
    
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
     * 关联的作业记录ID
     */
    @TableField("operation_record_id")
    private String operationRecordId;
    
    /**
     * 变更类型：状态变更、信息修改、删除等
     */
    @TableField("change_type")
    private String changeType;
    
    /**
     * 变更字段名称
     */
    @TableField("field_name")
    private String fieldName;
    
    /**
     * 变更前的值
     */
    @TableField("old_value")
    private String oldValue;
    
    /**
     * 变更后的值
     */
    @TableField("new_value")
    private String newValue;
    
    /**
     * 变更原因
     */
    @TableField("change_reason")
    private String changeReason;
    
    /**
     * 变更描述
     */
    @TableField("change_description")
    private String changeDescription;
    
    /**
     * 变更人员ID
     */
    @TableField("changed_by")
    private String changedBy;
    
    /**
     * 变更人员姓名
     */
    @TableField("changed_by_name")
    private String changedByName;
    
    /**
     * 变更时间
     */
    @TableField("changed_at")
    private LocalDateTime changedAt;
    
    /**
     * 变更来源：手动修改、系统自动、接口同步等
     */
    @TableField("change_source")
    private String changeSource;
    
    /**
     * 变更前台账状态
     */
    @TableField("old_operation_status")
    private String oldOperationStatus;
    
    /**
     * 变更后台账状态
     */
    @TableField("new_operation_status")
    private String newOperationStatus;
    
    /**
     * 变更前验收状态
     */
    @TableField("old_acceptance_status")
    private String oldAcceptanceStatus;
    
    /**
     * 变更后验收状态
     */
    @TableField("new_acceptance_status")
    private String newAcceptanceStatus;
    
    /**
     * 业务数据快照（JSON格式）
     */
    @TableField("data_snapshot")
    private String dataSnapshot;
    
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
     * 关联的作业记录信息（非数据库字段）
     */
    @TableField(exist = false)
    private OperationRecord operationRecord;
    
    /**
     * 变更人员信息（非数据库字段）
     */
    @TableField(exist = false)
    private User changedByUser;
}