package com.blindplate.service.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 盲板台账DTO
 */
@Data
public class BlindPlateLedgerDTO {
    
    /**
     * 主键ID
     */
    private String id;
    
    /**
     * 台账编号
     */
    private String ledgerNo;
    
    /**
     * 关联的法兰副点位ID
     */
    private String flangePointId;
    
    /**
     * 关联的盲板ID
     */
    private String blindPlateId;
    
    /**
     * 所属组织ID
     */
    private String organizationId;
    
    /**
     * 台账类型
     */
    private String ledgerType;
    
    /**
     * 当前操作状态
     */
    private String operationStatus;
    
    /**
     * 安装时间
     */
    private LocalDateTime installTime;
    
    /**
     * 安装人员
     */
    private String installPerson;
    
    /**
     * 拆除时间
     */
    private LocalDateTime removeTime;
    
    /**
     * 拆除人员
     */
    private String removePerson;
    
    /**
     * 关联的工作包ID
     */
    private String workPackageId;
    
    /**
     * 关联的作业计划ID
     */
    private String operationPlanId;
    
    /**
     * 操作类型
     */
    private String operationType;
    
    /**
     * 计划开始时间
     */
    private LocalDateTime plannedStartTime;
    
    /**
     * 计划结束时间
     */
    private LocalDateTime plannedEndTime;
    
    /**
     * 实际开始时间
     */
    private LocalDateTime actualStartTime;
    
    /**
     * 实际结束时间
     */
    private LocalDateTime actualEndTime;
    
    /**
     * 验收状态
     */
    private String acceptanceStatus;
    
    /**
     * 验收人员
     */
    private String acceptancePerson;
    
    /**
     * 验收时间
     */
    private LocalDateTime acceptanceTime;
    
    /**
     * 验收备注
     */
    private String acceptanceRemarks;
    
    /**
     * 二维码
     */
    private String qrCode;
    
    /**
     * 备注
     */
    private String remarks;
    
    /**
     * 状态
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
     * 关联的法兰副点位信息
     */
    private FlangePointDTO flangePoint;
}