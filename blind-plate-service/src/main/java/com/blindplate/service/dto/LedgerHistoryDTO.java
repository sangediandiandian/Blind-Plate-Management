package com.blindplate.service.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 台账历史记录DTO
 */
@Data
public class LedgerHistoryDTO {
    
    /**
     * 主键ID
     */
    private String id;
    
    /**
     * 关联的盲板台账ID
     */
    private String ledgerId;
    
    /**
     * 关联的作业记录ID
     */
    private String operationRecordId;
    
    /**
     * 变更类型：状态变更、信息修改、删除等
     */
    private String changeType;
    
    /**
     * 变更字段名称
     */
    private String fieldName;
    
    /**
     * 变更前的值
     */
    private String oldValue;
    
    /**
     * 变更后的值
     */
    private String newValue;
    
    /**
     * 变更原因
     */
    private String changeReason;
    
    /**
     * 变更描述
     */
    private String changeDescription;
    
    /**
     * 变更人员ID
     */
    private String changedBy;
    
    /**
     * 变更人员姓名
     */
    private String changedByName;
    
    /**
     * 变更时间
     */
    private LocalDateTime changedAt;
    
    /**
     * 变更来源：手动修改、系统自动、接口同步等
     */
    private String changeSource;
    
    /**
     * 变更前台账状态
     */
    private String oldOperationStatus;
    
    /**
     * 变更后台账状态
     */
    private String newOperationStatus;
    
    /**
     * 变更前验收状态
     */
    private String oldAcceptanceStatus;
    
    /**
     * 变更后验收状态
     */
    private String newAcceptanceStatus;
    
    /**
     * 业务数据快照
     */
    private String dataSnapshot;
    
    /**
     * 所属组织ID
     */
    private String organizationId;
    
    /**
     * 状态：1-有效，0-无效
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
    
    /**
     * 关联的盲板台账信息
     */
    private BlindPlateLedgerDTO blindPlateLedger;
    
    /**
     * 关联的作业记录信息
     */
    private OperationRecordDTO operationRecord;
    
    /**
     * 变更人员信息
     */
    private UserDTO changedByUser;
}