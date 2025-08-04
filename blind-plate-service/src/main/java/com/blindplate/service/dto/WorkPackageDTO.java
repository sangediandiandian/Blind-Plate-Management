package com.blindplate.service.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 工作包数据传输对象
 */
@Data
public class WorkPackageDTO {
    
    /**
     * 主键ID
     */
    private String id;
    
    /**
     * 工作包名称
     */
    private String name;
    
    /**
     * 工作包编号
     */
    private String packageNo;
    
    /**
     * 工作包类型：DAILY-日常维护，MAINTENANCE-大修，EMERGENCY-紧急抢修
     */
    private String packageType;
    
    /**
     * 所属组织ID
     */
    private String organizationId;
    
    /**
     * 所属组织名称
     */
    private String organizationName;
    
    /**
     * 关联流程图ID
     */
    private String diagramId;
    
    /**
     * 关联流程图名称
     */
    private String diagramName;
    
    /**
     * 工作包描述
     */
    private String description;
    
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
     * 工作包状态：DRAFT-草稿，SUBMITTED-已提交，APPROVED-已审批，IN_PROGRESS-进行中，COMPLETED-已完成，CANCELLED-已取消
     */
    private String status;
    
    /**
     * 工作包状态名称
     */
    private String statusName;
    
    /**
     * 审批状态：PENDING-待审批，APPROVED-已审批，REJECTED-已驳回
     */
    private String approvalStatus;
    
    /**
     * 审批状态名称
     */
    private String approvalStatusName;
    
    /**
     * 负责人ID
     */
    private String responsiblePersonId;
    
    /**
     * 负责人姓名
     */
    private String responsiblePersonName;
    
    /**
     * 施工单位
     */
    private String constructionUnit;
    
    /**
     * 优先级：HIGH-高，MEDIUM-中，LOW-低
     */
    private String priority;
    
    /**
     * 优先级名称
     */
    private String priorityName;
    
    /**
     * 风险等级：HIGH-高风险，MEDIUM-中风险，LOW-低风险
     */
    private String riskLevel;
    
    /**
     * 风险等级名称
     */
    private String riskLevelName;
    
    /**
     * 模板ID（如果基于模板创建）
     */
    private String templateId;
    
    /**
     * 模板名称
     */
    private String templateName;
    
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
     * 创建人姓名
     */
    private String createdByName;
    
    /**
     * 更新人
     */
    private String updatedBy;
    
    /**
     * 更新人姓名
     */
    private String updatedByName;
    
    /**
     * 关联的盲板计划数量
     */
    private Integer blindPlatePlanCount;
    
    /**
     * 已完成的盲板计划数量
     */
    private Integer completedPlanCount;
    
    /**
     * 进度百分比
     */
    private Double progressPercentage;
    
    /**
     * 关联的盲板计划列表
     */
    private List<BlindPlateLedgerDTO> blindPlatePlans;
}