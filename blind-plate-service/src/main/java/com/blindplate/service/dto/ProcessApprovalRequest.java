package com.blindplate.service.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * 处理审批请求
 */
@Data
public class ProcessApprovalRequest {

    /**
     * 审批实例ID
     */
    @NotBlank(message = "审批实例ID不能为空")
    private String instanceId;

    /**
     * 审批动作：APPROVE-同意，REJECT-驳回，DELEGATE-委托，WITHDRAW-撤回
     */
    @NotBlank(message = "审批动作不能为空")
    private String action;

    /**
     * 审批意见
     */
    private String comments;

    /**
     * 审批人ID
     */
    private String approverId;

    /**
     * 审批人姓名
     */
    private String approverName;

    /**
     * 委托人ID（当动作为DELEGATE时使用）
     */
    private String delegateToUserId;

    /**
     * 附件列表
     */
    private List<String> attachments;
}