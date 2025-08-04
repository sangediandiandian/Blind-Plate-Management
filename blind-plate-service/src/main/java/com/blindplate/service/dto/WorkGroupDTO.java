package com.blindplate.service.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 工作组DTO
 */
@Data
public class WorkGroupDTO {
    
    /**
     * 主键ID
     */
    private String id;
    
    /**
     * 工作组名称
     */
    private String name;
    
    /**
     * 工作组编码
     */
    private String code;
    
    /**
     * 工作组描述
     */
    private String description;
    
    /**
     * 工作组类型：CONSTRUCTION-施工组，INSPECTION-验收组，SUPERVISION-监督组
     */
    private String type;
    
    /**
     * 所属组织ID
     */
    private String organizationId;
    
    /**
     * 所属组织名称
     */
    private String organizationName;
    
    /**
     * 组长用户ID
     */
    private String leaderId;
    
    /**
     * 组长姓名
     */
    private String leaderName;
    
    /**
     * 专业类别：MECHANICAL-机械，ELECTRICAL-电气，INSTRUMENTATION-仪表等
     */
    private String specialty;
    
    /**
     * 资质等级：A-高级，B-中级，C-初级
     */
    private String qualificationLevel;
    
    /**
     * 状态：1-启用，0-禁用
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
     * 工作组成员列表
     */
    private List<WorkGroupMemberDTO> members;
    
    /**
     * 成员数量
     */
    private Integer memberCount;
}