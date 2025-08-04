package com.blindplate.service.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 审批节点实体
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("approval_node")
public class ApprovalNode {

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
     * 节点名称
     */
    @TableField("node_name")
    private String nodeName;

    /**
     * 节点编码
     */
    @TableField("node_code")
    private String nodeCode;

    /**
     * 节点顺序
     */
    @TableField("node_order")
    private Integer nodeOrder;

    /**
     * 节点类型：START-开始节点，APPROVAL-审批节点，END-结束节点
     */
    @TableField("node_type")
    private String nodeType;

    /**
     * 审批人类型：USER-指定用户，ROLE-角色，DEPT-部门
     */
    @TableField("approver_type")
    private String approverType;

    /**
     * 审批人配置（JSON格式）
     */
    @TableField("approver_config")
    private String approverConfig;

    /**
     * 是否必须审批
     */
    @TableField("is_required")
    private Boolean isRequired;

    /**
     * 超时时间（小时）
     */
    @TableField("timeout_hours")
    private Integer timeoutHours;

    /**
     * 创建时间
     */
    @TableField("created_at")
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField("updated_at")
    private LocalDateTime updatedAt;
}