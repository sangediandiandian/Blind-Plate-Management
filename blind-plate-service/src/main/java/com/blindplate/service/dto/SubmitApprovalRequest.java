package com.blindplate.service.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 提交审批请求
 */
@Data
public class SubmitApprovalRequest {

    /**
     * 业务对象ID
     */
    @NotBlank(message = "业务对象ID不能为空")
    private String businessId;

    /**
     * 业务对象类型
     */
    @NotBlank(message = "业务对象类型不能为空")
    private String businessType;

    /**
     * 申请标题
     */
    @NotBlank(message = "申请标题不能为空")
    private String title;

    /**
     * 申请内容
     */
    private String content;

    /**
     * 优先级：LOW-低，NORMAL-普通，HIGH-高，URGENT-紧急
     */
    private String priority = "NORMAL";

    /**
     * 申请人ID
     */
    private String applicantId;

    /**
     * 申请人姓名
     */
    private String applicantName;
}