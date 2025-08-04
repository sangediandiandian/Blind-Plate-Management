package com.blindplate.service.service;

import com.blindplate.service.dto.*;

import java.util.List;

/**
 * 审批服务接口
 */
public interface ApprovalService {

    /**
     * 提交审批
     * @param request 提交审批请求
     * @return 审批实例ID
     */
    String submitApproval(SubmitApprovalRequest request);

    /**
     * 处理审批
     * @param request 处理审批请求
     * @return 处理结果
     */
    Boolean processApproval(ProcessApprovalRequest request);

    /**
     * 获取待办事项
     * @param userId 用户ID
     * @return 待办事项列表
     */
    List<PendingTaskDTO> getPendingTasks(String userId);

    /**
     * 获取审批实例详情
     * @param instanceId 审批实例ID
     * @return 审批实例详情
     */
    ApprovalInstanceDTO getApprovalInstance(String instanceId);

    /**
     * 获取用户申请的审批实例
     * @param applicantId 申请人ID
     * @return 审批实例列表
     */
    List<ApprovalInstanceDTO> getApprovalsByApplicant(String applicantId);

    /**
     * 撤回审批
     * @param instanceId 审批实例ID
     * @param userId 用户ID
     * @return 撤回结果
     */
    Boolean withdrawApproval(String instanceId, String userId);

    /**
     * 发送审批通知
     * @param instanceId 审批实例ID
     */
    void sendApprovalNotification(String instanceId);

    /**
     * 获取审批流程配置
     * @param flowType 流程类型
     * @param organizationId 组织ID
     * @return 审批流程配置
     */
    ApprovalFlowDTO getApprovalFlow(String flowType, String organizationId);

    /**
     * 创建审批流程
     * @param flowDTO 审批流程DTO
     * @return 创建结果
     */
    String createApprovalFlow(ApprovalFlowDTO flowDTO);

    /**
     * 更新审批流程
     * @param flowDTO 审批流程DTO
     * @return 更新结果
     */
    Boolean updateApprovalFlow(ApprovalFlowDTO flowDTO);

    /**
     * 删除审批流程
     * @param flowId 流程ID
     * @return 删除结果
     */
    Boolean deleteApprovalFlow(String flowId);

    /**
     * 获取组织的审批流程列表
     * @param organizationId 组织ID
     * @return 审批流程列表
     */
    List<ApprovalFlowDTO> getApprovalFlows(String organizationId);

    /**
     * 统计用户待办数量
     * @param userId 用户ID
     * @return 待办数量
     */
    Long countPendingTasks(String userId);

    /**
     * 处理超时审批
     */
    void handleTimeoutApprovals();
}