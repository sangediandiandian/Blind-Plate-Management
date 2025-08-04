package com.blindplate.service.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 作业记录DTO
 */
@Data
public class OperationRecordDTO {
    
    /**
     * 主键ID
     */
    private String id;
    
    /**
     * 关联的盲板台账ID
     */
    private String ledgerId;
    
    /**
     * 关联的工作包ID
     */
    private String workPackageId;
    
    /**
     * 关联的作业计划ID
     */
    private String operationPlanId;
    
    /**
     * 操作类型：安装、拆除、验收、审批等
     */
    private String operationType;
    
    /**
     * 操作状态：进行中、已完成、已取消、异常
     */
    private String operationStatus;
    
    /**
     * 操作节点：安全技术交底、节点验收、完工验证等
     */
    private String operationNode;
    
    /**
     * 操作人员ID
     */
    private String operatorId;
    
    /**
     * 操作人员姓名
     */
    private String operatorName;
    
    /**
     * 验收人员ID
     */
    private String inspectorId;
    
    /**
     * 验收人员姓名
     */
    private String inspectorName;
    
    /**
     * 操作开始时间
     */
    private LocalDateTime startTime;
    
    /**
     * 操作结束时间
     */
    private LocalDateTime endTime;
    
    /**
     * 操作位置（GPS坐标或描述）
     */
    private String operationLocation;
    
    /**
     * 操作描述
     */
    private String operationDescription;
    
    /**
     * 操作结果：成功、失败、部分完成
     */
    private String operationResult;
    
    /**
     * 现场照片URL列表
     */
    private List<String> photoUrls;
    
    /**
     * 电子签名数据
     */
    private String signatureData;
    
    /**
     * 备注信息
     */
    private String remarks;
    
    /**
     * 质量检查结果
     */
    private String qualityCheckResult;
    
    /**
     * 安全检查结果
     */
    private String safetyCheckResult;
    
    /**
     * 异常信息
     */
    private String exceptionInfo;
    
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
     * 操作人员信息
     */
    private UserDTO operator;
    
    /**
     * 验收人员信息
     */
    private UserDTO inspector;
}