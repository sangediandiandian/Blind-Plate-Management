package com.blindplate.service.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 审批流程实体
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("approval_flow")
public class ApprovalFlow {

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private String id;

    /**
     * 流程名称
     */
    @TableField("flow_name")
    private String flowName;

    /**
     * 流程编码
     */
    @TableField("flow_code")
    private String flowCode;

    /**
     * 流程类型：WORK_PACKAGE-工作包审批，PLAN_CHANGE-计划变更审批
     */
    @TableField("flow_type")
    private String flowType;

    /**
     * 组织ID
     */
    @TableField("organization_id")
    private String organizationId;

    /**
     * 流程描述
     */
    @TableField("description")
    private String description;

    /**
     * 流程状态：ACTIVE-启用，INACTIVE-停用
     */
    @TableField("status")
    private String status;

    /**
     * 创建人ID
     */
    @TableField("created_by")
    private String createdBy;

    /**
     * 创建时间
     */
    @TableField("created_at")
    private LocalDateTime createdAt;

    /**
     * 更新人ID
     */
    @TableField("updated_by")
    private String updatedBy;

    /**
     * 更新时间
     */
    @TableField("updated_at")
    private LocalDateTime updatedAt;
}