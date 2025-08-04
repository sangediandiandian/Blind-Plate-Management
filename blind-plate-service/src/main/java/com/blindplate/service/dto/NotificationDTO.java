package com.blindplate.service.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 通知DTO
 */
@Data
public class NotificationDTO {

    /**
     * 通知ID
     */
    private String id;

    /**
     * 接收人ID
     */
    private String recipientId;

    /**
     * 接收人姓名
     */
    private String recipientName;

    /**
     * 通知类型：APPROVAL_PENDING-待审批，APPROVAL_TIMEOUT-审批超时，APPROVAL_APPROVED-审批通过，APPROVAL_REJECTED-审批驳回
     */
    private String type;

    /**
     * 通知类型名称
     */
    private String typeName;

    /**
     * 通知标题
     */
    private String title;

    /**
     * 通知内容
     */
    private String content;

    /**
     * 关联业务ID
     */
    private String businessId;

    /**
     * 关联业务类型
     */
    private String businessType;

    /**
     * 审批实例ID
     */
    private String instanceId;

    /**
     * 通知渠道：SYSTEM-系统内，EMAIL-邮件，SMS-短信，PUSH-推送
     */
    private String channel;

    /**
     * 是否已读
     */
    private Boolean isRead;

    /**
     * 优先级
     */
    private String priority;

    /**
     * 扩展参数
     */
    private Map<String, Object> params;

    /**
     * 发送状态：PENDING-待发送，SENT-已发送，FAILED-发送失败
     */
    private String sendStatus;

    /**
     * 发送时间
     */
    private LocalDateTime sentAt;

    /**
     * 阅读时间
     */
    private LocalDateTime readAt;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}