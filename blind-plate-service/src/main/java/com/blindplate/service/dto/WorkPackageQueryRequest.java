package com.blindplate.service.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 工作包查询请求对象
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WorkPackageQueryRequest extends BaseQueryRequest {
    
    /**
     * 工作包名称（模糊查询）
     */
    private String name;
    
    /**
     * 工作包编号（模糊查询）
     */
    private String packageNo;
    
    /**
     * 工作包类型列表
     */
    private List<String> packageTypes;
    
    /**
     * 所属组织ID列表
     */
    private List<String> organizationIds;
    
    /**
     * 工作包状态列表
     */
    private List<String> statuses;
    
    /**
     * 审批状态列表
     */
    private List<String> approvalStatuses;
    
    /**
     * 负责人ID列表
     */
    private List<String> responsiblePersonIds;
    
    /**
     * 优先级列表
     */
    private List<String> priorities;
    
    /**
     * 风险等级列表
     */
    private List<String> riskLevels;
    
    /**
     * 计划开始时间范围 - 开始
     */
    private LocalDateTime plannedStartTimeFrom;
    
    /**
     * 计划开始时间范围 - 结束
     */
    private LocalDateTime plannedStartTimeTo;
    
    /**
     * 计划结束时间范围 - 开始
     */
    private LocalDateTime plannedEndTimeFrom;
    
    /**
     * 计划结束时间范围 - 结束
     */
    private LocalDateTime plannedEndTimeTo;
    
    /**
     * 创建时间范围 - 开始
     */
    private LocalDateTime createdAtFrom;
    
    /**
     * 创建时间范围 - 结束
     */
    private LocalDateTime createdAtTo;
    
    /**
     * 是否包含盲板计划详情
     */
    private Boolean includeBlindPlatePlans = false;
    
    /**
     * 是否只查询我负责的工作包
     */
    private Boolean onlyMyResponsible = false;
    
    /**
     * 当前用户ID（用于查询我负责的工作包）
     */
    private String currentUserId;
}