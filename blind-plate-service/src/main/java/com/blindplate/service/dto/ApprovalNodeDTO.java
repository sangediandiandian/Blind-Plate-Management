package com.blindplate.service.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 审批节点DTO
 */
@Data
public class ApprovalNodeDTO {

    /**
     * 主键ID
     */
    private String id;

    /**
     * 审批流程ID
     */
    private String flowId;

    /**
     * 节点名称
     */
    private String nodeName;

    /**
     * 节点编码
     */
    private String nodeCode;

    /**
     * 节点顺序
     */
    private Integer nodeOrder;

    /**
     * 节点类型
     */
    private String nodeType;

    /**
     * 节点类型名称
     */
    private String nodeTypeName;

    /**
     * 审批人类型
     */
    private String approverType;

    /**
     * 审批人类型名称
     */
    private String approverTypeName;

    /**
     * 审批人配置
     */
    private String approverConfig;

    /**
     * 审批人列表
     */
    private List<UserDTO> approvers;

    /**
     * 是否必须审批
     */
    private Boolean isRequired;

    /**
     * 超时时间（小时）
     */
    private Integer timeoutHours;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}