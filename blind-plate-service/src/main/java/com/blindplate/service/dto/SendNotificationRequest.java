package com.blindplate.service.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.List;
import java.util.Map;

/**
 * 发送通知请求
 */
@Data
public class SendNotificationRequest {

    /**
     * 接收人ID列表
     */
    private List<String> recipientIds;

    /**
     * 通知类型
     */
    @NotBlank(message = "通知类型不能为空")
    private String type;

    /**
     * 通知标题
     */
    @NotBlank(message = "通知标题不能为空")
    private String title;

    /**
     * 通知内容
     */
    @NotBlank(message = "通知内容不能为空")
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
     * 通知渠道列表
     */
    private List<String> channels;

    /**
     * 优先级
     */
    private String priority = "NORMAL";

    /**
     * 扩展参数
     */
    private Map<String, Object> params;
}