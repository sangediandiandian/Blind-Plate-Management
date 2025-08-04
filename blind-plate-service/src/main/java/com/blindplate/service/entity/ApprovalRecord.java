package com.blindplate.service.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 审批记录实体
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("approval_record")
public class ApprovalRecord {

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private String id;

    /**
     * 审批实例ID
     */
    @TableField("instance_id")
    private String instanceId;

    /**
     * 审批节点ID
     */
    @TableField("node_id")
    private String nodeId;

    /**
     * 审批人ID
     */
    @TableField("approver_id")
    private String approverId;

    /**
     * 审批人姓名
     */
    @TableField("approver_name")
    private String approverName;

    /**
     * 审批动作：APPROVE-同意，REJECT-驳回，DELEGATE-委托，WITHDRAW-撤回
     */
    @TableField("action")
    private String action;

    /**
     * 审批意见
     */
    @TableField("comments")
    private String comments;

    /**
     * 审批时间
     */
    @TableField("approval_time")
    private LocalDateTime approvalTime;

    /**
     * 是否超时
     */
    @TableField("is_timeout")
    private Boolean isTimeout;

    /**
     * 附件信息（JSON格式）
     */
    @TableField("attachments")
    private String attachments;

    /**
     * 创建时间
     */
    @TableField("created_at")
    private LocalDateTime createdAt;
}