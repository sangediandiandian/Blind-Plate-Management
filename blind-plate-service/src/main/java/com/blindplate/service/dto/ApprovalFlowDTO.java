package com.blindplate.service.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 审批流程DTO
 */
@Data
public class ApprovalFlowDTO {

    /**
     * 主键ID
     */
    private String id;

    /**
     * 流程名称
     */
    private String flowName;

    /**
     * 流程编码
     */
    private String flowCode;

    /**
     * 流程类型
     */
    private String flowType;

    /**
     * 流程类型名称
     */
    private String flowTypeName;

    /**
     * 组织ID
     */
    private String organizationId;

    /**
     * 组织名称
     */
    private String organizationName;

    /**
     * 流程描述
     */
    private String description;

    /**
     * 流程状态
     */
    private String status;

    /**
     * 流程状态名称
     */
    private String statusName;

    /**
     * 审批节点列表
     */
    private List<ApprovalNodeDTO> nodes;

    /**
     * 创建人ID
     */
    private String createdBy;

    /**
     * 创建人姓名
     */
    private String createdByName;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新人ID
     */
    private String updatedBy;

    /**
     * 更新人姓名
     */
    private String updatedByName;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}