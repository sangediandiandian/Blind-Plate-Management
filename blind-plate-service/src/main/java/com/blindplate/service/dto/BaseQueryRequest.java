package com.blindplate.service.dto;

import lombok.Data;

/**
 * 基础查询请求对象
 */
@Data
public class BaseQueryRequest {
    
    /**
     * 页码（从1开始）
     */
    private Integer pageNum = 1;
    
    /**
     * 每页大小
     */
    private Integer pageSize = 10;
    
    /**
     * 排序字段
     */
    private String orderBy = "created_at";
    
    /**
     * 排序方向：ASC-升序，DESC-降序
     */
    private String orderDirection = "DESC";
    
    /**
     * 关键词搜索（用于全文搜索）
     */
    private String keyword;
}