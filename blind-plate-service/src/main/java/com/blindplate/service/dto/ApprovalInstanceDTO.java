package com.blindplate.service.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 审批实例DTO
 */
@Data
public class ApprovalInstanceDTO {

    /**
     * 主键ID
     */
    private String id;

    /**
     * 审批流程ID
     */
    private String flowId;

    /**
     * 流程名称
     */
    private String flowName;

    /**
     * 业务对象ID
     */
    private String businessId;

    /**
     * 业务对象类型
     */
    private String businessType;

    /**
     * 业务对象类型名称
     */
    private String businessTypeName;

    /**
     * 申请人ID
     */
    private String applicantId;

    /**
     * 申请人姓名
     */
    private String applicantName;

    /**
     * 申请标题
     */
    private String title;

    /**
     * 申请内容
     */
    private String content;

    /**
     * 当前节点ID
     */
    private String currentNodeId;

    /**
     * 当前节点名称
     */
    private String currentNodeName;

    /**
     * 实例状态
     */
    private String status;

    /**
     * 实例状态名称
     */
    private String statusName;

    /**
     * 优先级
     */
    private String priority;

    /**
     * 优先级名称
     */
    private String priorityName;

    /**
     * 审批记录列表
     */
    private List<ApprovalRecordDTO> records;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 完成时间
     */
    private LocalDateTime completedAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}