package com.blindplate.service.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 通知实体
 */
@Data
@TableName("notification")
public class Notification {

    /**
     * 通知ID
     */
    @TableId(type = IdType.ASSIGN_UUID)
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
     * 通知类型
     */
    private String type;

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
     * 通知渠道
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
     * 扩展参数（JSON格式）
     */
    private String params;

    /**
     * 发送状态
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