package com.blindplate.service.dto;

import lombok.Data;

import java.util.List;

/**
 * 台账导入结果
 */
@Data
public class LedgerImportResult {
    
    /**
     * 导入是否成功
     */
    private Boolean success;
    
    /**
     * 总记录数
     */
    private Integer totalCount;
    
    /**
     * 成功导入数量
     */
    private Integer successCount;
    
    /**
     * 失败数量
     */
    private Integer failureCount;
    
    /**
     * 跳过数量（已存在）
     */
    private Integer skipCount;
    
    /**
     * 错误信息列表
     */
    private List<String> errorMessages;
    
    /**
     * 详细错误信息（行号和错误描述）
     */
    private List<ImportError> detailErrors;
    
    @Data
    public static class ImportError {
        /**
         * 行号
         */
        private Integer rowIndex;
        
        /**
         * 错误描述
         */
        private String errorMessage;
        
        /**
         * 原始数据
         */
        private String rawData;
    }
}