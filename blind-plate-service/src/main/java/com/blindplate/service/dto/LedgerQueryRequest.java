package com.blindplate.service.dto;

import lombok.Data;

/**
 * 台账查询请求
 */
@Data
public class LedgerQueryRequest {
    
    /**
     * 页码
     */
    private Integer pageNum = 1;
    
    /**
     * 页大小
     */
    private Integer pageSize = 20;
    
    /**
     * 组织ID
     */
    private String organizationId;
    
    /**
     * 装置名称
     */
    private String unitName;
    
    /**
     * 系统名称
     */
    private String systemName;
    
    /**
     * 法兰副编号
     */
    private String flangeNo;
    
    /**
     * 管线编号
     */
    private String pipelineNo;
    
    /**
     * 台账类型
     */
    private String ledgerType;
    
    /**
     * 操作状态
     */
    private String operationStatus;
    
    /**
     * 验收状态
     */
    private String acceptanceStatus;
    
    /**
     * 工作包ID
     */
    private String workPackageId;
    
    /**
     * 关键字搜索（法兰副编号、名称、管线编号等）
     */
    private String keyword;
    
    // ==================== 动态更新查询字段 ====================
    
    /**
     * 台账ID（用于历史记录查询）
     */
    private String ledgerId;
    
    /**
     * 变更类型（用于历史记录查询）
     */
    private String changeType;
    
    /**
     * 变更人员ID（用于历史记录查询）
     */
    private String changedBy;
    
    /**
     * 操作类型（用于作业记录查询）
     */
    private String operationType;
    
    /**
     * 操作人员ID（用于作业记录查询）
     */
    private String operatorId;
    
    /**
     * 开始时间（用于时间范围查询）
     */
    private java.time.LocalDateTime startTime;
    
    /**
     * 结束时间（用于时间范围查询）
     */
    private java.time.LocalDateTime endTime;
}