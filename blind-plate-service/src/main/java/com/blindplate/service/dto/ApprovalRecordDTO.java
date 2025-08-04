package com.blindplate.service.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 审批记录DTO
 */
@Data
public class ApprovalRecordDTO {

    /**
     * 主键ID
     */
    private String id;

    /**
     * 审批实例ID
     */
    private String instanceId;

    /**
     * 审批节点ID
     */
    private String nodeId;

    /**
     * 节点名称
     */
    private String nodeName;

    /**
     * 审批人ID
     */
    private String approverId;

    /**
     * 审批人姓名
     */
    private String approverName;

    /**
     * 审批动作
     */
    private String action;

    /**
     * 审批动作名称
     */
    private String actionName;

    /**
     * 审批意见
     */
    private String comments;

    /**
     * 审批时间
     */
    private LocalDateTime approvalTime;

    /**
     * 是否超时
     */
    private Boolean isTimeout;

    /**
     * 附件信息
     */
    private String attachments;

    /**
     * 附件列表
     */
    private List<String> attachmentList;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
}