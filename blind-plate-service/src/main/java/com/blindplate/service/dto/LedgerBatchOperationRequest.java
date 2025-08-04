package com.blindplate.service.dto;

import lombok.Data;

import java.util.List;

/**
 * 台账批量操作请求
 */
@Data
public class LedgerBatchOperationRequest {
    
    /**
     * 操作类型：delete-删除, update_status-更新状态, export-导出
     */
    private String operationType;
    
    /**
     * 目标ID列表
     */
    private List<String> targetIds;
    
    /**
     * 新状态值（用于状态更新）
     */
    private String newStatus;
    
    /**
     * 操作人ID
     */
    private String operatorId;
    
    /**
     * 备注
     */
    private String remarks;
}