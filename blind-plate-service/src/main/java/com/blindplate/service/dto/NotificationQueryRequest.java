package com.blindplate.service.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 通知查询请求
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class NotificationQueryRequest extends BaseQueryRequest {

    /**
     * 接收人ID
     */
    private String recipientId;

    /**
     * 通知类型列表
     */
    private List<String> types;

    /**
     * 是否已读
     */
    private Boolean isRead;

    /**
     * 业务类型
     */
    private String businessType;

    /**
     * 优先级
     */
    private String priority;

    /**
     * 开始时间
     */
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    private LocalDateTime endTime;
}