package com.blindplate.service.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 待办任务DTO
 */
@Data
public class PendingTaskDTO {

    /**
     * 审批实例ID
     */
    private String instanceId;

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
     * 申请标题
     */
    private String title;

    /**
     * 申请内容
     */
    private String content;

    /**
     * 申请人姓名
     */
    private String applicantName;

    /**
     * 当前节点名称
     */
    private String currentNodeName;

    /**
     * 优先级
     */
    private String priority;

    /**
     * 优先级名称
     */
    private String priorityName;

    /**
     * 是否超时
     */
    private Boolean isTimeout;

    /**
     * 超时时间（小时）
     */
    private Integer timeoutHours;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 剩余处理时间（小时）
     */
    private Long remainingHours;
}