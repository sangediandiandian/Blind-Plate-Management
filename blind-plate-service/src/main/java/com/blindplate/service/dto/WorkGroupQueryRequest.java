package com.blindplate.service.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 工作组查询请求
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WorkGroupQueryRequest extends BaseQueryRequest {
    
    /**
     * 工作组名称（模糊查询）
     */
    private String name;
    
    /**
     * 工作组编码
     */
    private String code;
    
    /**
     * 工作组类型
     */
    private String type;
    
    /**
     * 所属组织ID
     */
    private String organizationId;
    
    /**
     * 组长用户ID
     */
    private String leaderId;
    
    /**
     * 专业类别
     */
    private String specialty;
    
    /**
     * 资质等级
     */
    private String qualificationLevel;
    
    /**
     * 状态
     */
    private Integer status;
}