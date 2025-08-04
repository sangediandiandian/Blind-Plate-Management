package com.blindplate.service.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 审批实例实体
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("approval_instance")
public class ApprovalInstance {

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private String id;

    /**
     * 审批流程ID
     */
    @TableField("flow_id")
    private String flowId;

    /**
     * 业务对象ID
     */
    @TableField("business_id")
    private String businessId;

    /**
     * 业务对象类型：WORK_PACKAGE-工作包，PLAN_CHANGE-计划变更
     */
    @TableField("business_type")
    private String businessType;

    /**
     * 申请人ID
     */
    @TableField("applicant_id")
    private String applicantId;

    /**
     * 申请人姓名
     */
    @TableField("applicant_name")
    private String applicantName;

    /**
     * 申请标题
     */
    @TableField("title")
    private String title;

    /**
     * 申请内容
     */
    @TableField("content")
    private String content;

    /**
     * 当前节点ID
     */
    @TableField("current_node_id")
    private String currentNodeId;

    /**
     * 实例状态：PENDING-待审批，APPROVED-已通过，REJECTED-已驳回，CANCELLED-已取消
     */
    @TableField("status")
    private String status;

    /**
     * 优先级：LOW-低，NORMAL-普通，HIGH-高，URGENT-紧急
     */
    @TableField("priority")
    private String priority;

    /**
     * 创建时间
     */
    @TableField("created_at")
    private LocalDateTime createdAt;

    /**
     * 完成时间
     */
    @TableField("completed_at")
    private LocalDateTime completedAt;

    /**
     * 更新时间
     */
    @TableField("updated_at")
    private LocalDateTime updatedAt;
}