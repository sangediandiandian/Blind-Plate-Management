package com.blindplate.service.dto;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 盲板计划批量编辑请求
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BlindPlatePlanBatchEditRequest {
    
    /**
     * 要编辑的计划ID列表
     */
    private List<String> planIds;
    
    /**
     * 编辑操作类型：UPDATE-更新，DELETE-删除，COPY-复制
     */
    private String editOperation;
    
    /**
     * 批量更新的字段和值
     */
    private Map<String, Object> updateFields;
    
    /**
     * 复制操作的目标工作包ID（复制操作时使用）
     */
    private String targetWorkPackageId;
    
    /**
     * 是否保持原有的图元映射关系（复制操作时使用）
     */
    private Boolean keepElementMapping;
    
    /**
     * 批量操作的原因说明
     */
    private String operationReason;
}