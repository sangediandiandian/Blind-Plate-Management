package com.blindplate.service.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.blindplate.common.exception.BusinessException;
import com.blindplate.service.dto.*;
import com.blindplate.service.entity.*;
import com.blindplate.service.repository.*;
import com.blindplate.service.service.ApprovalService;
import com.blindplate.service.service.NotificationService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 审批服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ApprovalServiceImpl implements ApprovalService {

    private final ApprovalFlowRepository approvalFlowRepository;
    private final ApprovalNodeRepository approvalNodeRepository;
    private final ApprovalInstanceRepository approvalInstanceRepository;
    private final ApprovalRecordRepository approvalRecordRepository;
    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final NotificationService notificationService;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String submitApproval(SubmitApprovalRequest request) {
        log.info("提交审批申请: businessId={}, businessType={}", request.getBusinessId(), request.getBusinessType());

        // 检查是否已存在审批实例
        ApprovalInstance existingInstance = approvalInstanceRepository.selectByBusinessId(
                request.getBusinessId(), request.getBusinessType());
        if (existingInstance != null && "PENDING".equals(existingInstance.getStatus())) {
            throw new BusinessException("该业务对象已存在待审批的实例");
        }

        // 获取审批流程配置
        String organizationId = getBusinessOrganizationId(request.getBusinessId(), request.getBusinessType());
        ApprovalFlow flow = approvalFlowRepository.selectByFlowTypeAndOrganization(
                request.getBusinessType(), organizationId);
        if (flow == null) {
            throw new BusinessException("未找到对应的审批流程配置");
        }

        // 获取第一个审批节点
        ApprovalNode firstNode = approvalNodeRepository.selectFirstNode(flow.getId());
        if (firstNode == null) {
            throw new BusinessException("审批流程配置错误：未找到起始节点");
        }

        // 创建审批实例
        ApprovalInstance instance = new ApprovalInstance();
        instance.setFlowId(flow.getId());
        instance.setBusinessId(request.getBusinessId());
        instance.setBusinessType(request.getBusinessType());
        instance.setApplicantId(request.getApplicantId());
        instance.setApplicantName(request.getApplicantName());
        instance.setTitle(request.getTitle());
        instance.setContent(request.getContent());
        instance.setCurrentNodeId(firstNode.getId());
        instance.setStatus("PENDING");
        instance.setPriority(request.getPriority());
        instance.setCreatedAt(LocalDateTime.now());
        instance.setUpdatedAt(LocalDateTime.now());

        approvalInstanceRepository.insert(instance);

        // 发送审批通知
        sendApprovalNotification(instance.getId());

        log.info("审批申请提交成功: instanceId={}", instance.getId());
        return instance.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean processApproval(ProcessApprovalRequest request) {
        log.info("处理审批: instanceId={}, action={}", request.getInstanceId(), request.getAction());

        // 获取审批实例
        ApprovalInstance instance = approvalInstanceRepository.selectById(request.getInstanceId());
        if (instance == null) {
            throw new BusinessException("审批实例不存在");
        }

        if (!"PENDING".equals(instance.getStatus())) {
            throw new BusinessException("审批实例状态错误，无法处理");
        }

        // 获取当前节点
        ApprovalNode currentNode = approvalNodeRepository.selectById(instance.getCurrentNodeId());
        if (currentNode == null) {
            throw new BusinessException("当前审批节点不存在");
        }

        // 验证审批人权限
        if (!validateApprover(currentNode, request.getApproverId())) {
            throw new BusinessException("当前用户无权限处理此审批");
        }

        // 创建审批记录
        ApprovalRecord record = new ApprovalRecord();
        record.setInstanceId(request.getInstanceId());
        record.setNodeId(currentNode.getId());
        record.setApproverId(request.getApproverId());
        record.setApproverName(request.getApproverName());
        record.setAction(request.getAction());
        record.setComments(request.getComments());
        record.setApprovalTime(LocalDateTime.now());
        record.setIsTimeout(isTimeout(instance, currentNode));
        if (request.getAttachments() != null && !request.getAttachments().isEmpty()) {
            try {
                record.setAttachments(objectMapper.writeValueAsString(request.getAttachments()));
            } catch (Exception e) {
                log.warn("序列化附件信息失败", e);
            }
        }
        record.setCreatedAt(LocalDateTime.now());

        approvalRecordRepository.insert(record);

        // 根据审批动作处理流程
        switch (request.getAction()) {
            case "APPROVE":
                handleApprove(instance, currentNode);
                break;
            case "REJECT":
                handleReject(instance);
                break;
            case "DELEGATE":
                handleDelegate(instance, request.getDelegateToUserId());
                break;
            case "WITHDRAW":
                handleWithdraw(instance, request.getApproverId());
                break;
            default:
                throw new BusinessException("不支持的审批动作: " + request.getAction());
        }

        log.info("审批处理完成: instanceId={}, action={}", request.getInstanceId(), request.getAction());
        return true;
    }

    @Override
    public List<PendingTaskDTO> getPendingTasks(String userId) {
        List<ApprovalInstance> instances = approvalInstanceRepository.selectPendingByApprover(userId);
        return instances.stream()
                .map(this::convertToPendingTaskDTO)
                .collect(Collectors.toList());
    }

    @Override
    public ApprovalInstanceDTO getApprovalInstance(String instanceId) {
        ApprovalInstance instance = approvalInstanceRepository.selectById(instanceId);
        if (instance == null) {
            return null;
        }
        return convertToApprovalInstanceDTO(instance);
    }

    @Override
    public List<ApprovalInstanceDTO> getApprovalsByApplicant(String applicantId) {
        List<ApprovalInstance> instances = approvalInstanceRepository.selectByApplicant(applicantId);
        return instances.stream()
                .map(this::convertToApprovalInstanceDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean withdrawApproval(String instanceId, String userId) {
        ApprovalInstance instance = approvalInstanceRepository.selectById(instanceId);
        if (instance == null) {
            throw new BusinessException("审批实例不存在");
        }

        if (!userId.equals(instance.getApplicantId())) {
            throw new BusinessException("只有申请人可以撤回审批");
        }

        if (!"PENDING".equals(instance.getStatus())) {
            throw new BusinessException("只有待审批状态的实例可以撤回");
        }

        instance.setStatus("CANCELLED");
        instance.setCompletedAt(LocalDateTime.now());
        instance.setUpdatedAt(LocalDateTime.now());

        approvalInstanceRepository.updateById(instance);
        return true;
    }

    @Override
    public void sendApprovalNotification(String instanceId) {
        log.info("发送审批通知: instanceId={}", instanceId);
        notificationService.sendApprovalNotification(instanceId, "APPROVAL_PENDING");
    }

    @Override
    public ApprovalFlowDTO getApprovalFlow(String flowType, String organizationId) {
        ApprovalFlow flow = approvalFlowRepository.selectByFlowTypeAndOrganization(flowType, organizationId);
        if (flow == null) {
            return null;
        }
        return convertToApprovalFlowDTO(flow);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createApprovalFlow(ApprovalFlowDTO flowDTO) {
        ApprovalFlow flow = new ApprovalFlow();
        flow.setFlowName(flowDTO.getFlowName());
        flow.setFlowCode(flowDTO.getFlowCode());
        flow.setFlowType(flowDTO.getFlowType());
        flow.setOrganizationId(flowDTO.getOrganizationId());
        flow.setDescription(flowDTO.getDescription());
        flow.setStatus(flowDTO.getStatus());
        flow.setCreatedBy(flowDTO.getCreatedBy());
        flow.setCreatedAt(LocalDateTime.now());
        flow.setUpdatedAt(LocalDateTime.now());

        approvalFlowRepository.insert(flow);

        // 创建审批节点
        if (flowDTO.getNodes() != null) {
            for (ApprovalNodeDTO nodeDTO : flowDTO.getNodes()) {
                ApprovalNode node = new ApprovalNode();
                node.setFlowId(flow.getId());
                node.setNodeName(nodeDTO.getNodeName());
                node.setNodeCode(nodeDTO.getNodeCode());
                node.setNodeOrder(nodeDTO.getNodeOrder());
                node.setNodeType(nodeDTO.getNodeType());
                node.setApproverType(nodeDTO.getApproverType());
                node.setApproverConfig(nodeDTO.getApproverConfig());
                node.setIsRequired(nodeDTO.getIsRequired());
                node.setTimeoutHours(nodeDTO.getTimeoutHours());
                node.setCreatedAt(LocalDateTime.now());
                node.setUpdatedAt(LocalDateTime.now());

                approvalNodeRepository.insert(node);
            }
        }

        return flow.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateApprovalFlow(ApprovalFlowDTO flowDTO) {
        ApprovalFlow flow = approvalFlowRepository.selectById(flowDTO.getId());
        if (flow == null) {
            throw new BusinessException("审批流程不存在");
        }

        flow.setFlowName(flowDTO.getFlowName());
        flow.setFlowCode(flowDTO.getFlowCode());
        flow.setFlowType(flowDTO.getFlowType());
        flow.setDescription(flowDTO.getDescription());
        flow.setStatus(flowDTO.getStatus());
        flow.setUpdatedBy(flowDTO.getUpdatedBy());
        flow.setUpdatedAt(LocalDateTime.now());

        approvalFlowRepository.updateById(flow);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteApprovalFlow(String flowId) {
        // 检查是否有正在使用的审批实例
        QueryWrapper<ApprovalInstance> wrapper = new QueryWrapper<>();
        wrapper.eq("flow_id", flowId).eq("status", "PENDING");
        Long count = approvalInstanceRepository.selectCount(wrapper);
        if (count > 0) {
            throw new BusinessException("该审批流程正在使用中，无法删除");
        }

        approvalFlowRepository.deleteById(flowId);
        
        // 删除相关节点
        QueryWrapper<ApprovalNode> nodeWrapper = new QueryWrapper<>();
        nodeWrapper.eq("flow_id", flowId);
        approvalNodeRepository.delete(nodeWrapper);

        return true;
    }

    @Override
    public List<ApprovalFlowDTO> getApprovalFlows(String organizationId) {
        List<ApprovalFlow> flows = approvalFlowRepository.selectByOrganizationId(organizationId);
        return flows.stream()
                .map(this::convertToApprovalFlowDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Long countPendingTasks(String userId) {
        return approvalInstanceRepository.countPendingByApprover(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleTimeoutApprovals() {
        // 处理超时审批通知
        notificationService.processTimeoutApprovalNotifications();
        
        // 处理真正超时的审批实例
        List<ApprovalInstance> timeoutInstances = approvalInstanceRepository.selectTimeoutInstances();
        for (ApprovalInstance instance : timeoutInstances) {
            // TODO: 实现超时处理逻辑，如自动通过、升级审批等
            log.warn("审批超时: instanceId={}", instance.getId());
        }
    }

    // 私有辅助方法

    private void handleApprove(ApprovalInstance instance, ApprovalNode currentNode) {
        // 查找下一个节点
        ApprovalNode nextNode = approvalNodeRepository.selectNextNode(
                instance.getFlowId(), currentNode.getNodeOrder());

        if (nextNode == null || "END".equals(nextNode.getNodeType())) {
            // 流程结束
            instance.setStatus("APPROVED");
            instance.setCompletedAt(LocalDateTime.now());
            // 发送审批通过通知
            notificationService.sendApprovalNotification(instance.getId(), "APPROVAL_APPROVED");
        } else {
            // 流转到下一个节点
            instance.setCurrentNodeId(nextNode.getId());
            // 发送下一节点通知
            sendApprovalNotification(instance.getId());
        }

        instance.setUpdatedAt(LocalDateTime.now());
        approvalInstanceRepository.updateById(instance);
    }

    private void handleReject(ApprovalInstance instance) {
        instance.setStatus("REJECTED");
        instance.setCompletedAt(LocalDateTime.now());
        instance.setUpdatedAt(LocalDateTime.now());
        approvalInstanceRepository.updateById(instance);
        
        // 发送审批驳回通知
        notificationService.sendApprovalNotification(instance.getId(), "APPROVAL_REJECTED");
    }

    private void handleDelegate(ApprovalInstance instance, String delegateToUserId) {
        // TODO: 实现委托逻辑
        log.info("处理审批委托: instanceId={}, delegateToUserId={}", instance.getId(), delegateToUserId);
    }

    private void handleWithdraw(ApprovalInstance instance, String userId) {
        if (!userId.equals(instance.getApplicantId())) {
            throw new BusinessException("只有申请人可以撤回审批");
        }
        
        instance.setStatus("CANCELLED");
        instance.setCompletedAt(LocalDateTime.now());
        instance.setUpdatedAt(LocalDateTime.now());
        approvalInstanceRepository.updateById(instance);
    }

    private boolean validateApprover(ApprovalNode node, String approverId) {
        // TODO: 实现审批人权限验证逻辑
        // 根据节点配置的审批人类型和配置信息验证用户权限
        return true;
    }

    private boolean isTimeout(ApprovalInstance instance, ApprovalNode node) {
        if (node.getTimeoutHours() == null || node.getTimeoutHours() <= 0) {
            return false;
        }
        
        long hours = ChronoUnit.HOURS.between(instance.getCreatedAt(), LocalDateTime.now());
        return hours > node.getTimeoutHours();
    }

    private String getBusinessOrganizationId(String businessId, String businessType) {
        // TODO: 根据业务对象类型和ID获取组织ID
        // 这里需要根据具体业务逻辑实现
        return "default-org";
    }

    private PendingTaskDTO convertToPendingTaskDTO(ApprovalInstance instance) {
        PendingTaskDTO dto = new PendingTaskDTO();
        dto.setInstanceId(instance.getId());
        dto.setBusinessId(instance.getBusinessId());
        dto.setBusinessType(instance.getBusinessType());
        dto.setBusinessTypeName(getBusinessTypeName(instance.getBusinessType()));
        dto.setTitle(instance.getTitle());
        dto.setContent(instance.getContent());
        dto.setApplicantName(instance.getApplicantName());
        dto.setPriority(instance.getPriority());
        dto.setPriorityName(getPriorityName(instance.getPriority()));
        dto.setCreatedAt(instance.getCreatedAt());

        // 获取当前节点信息
        ApprovalNode currentNode = approvalNodeRepository.selectById(instance.getCurrentNodeId());
        if (currentNode != null) {
            dto.setCurrentNodeName(currentNode.getNodeName());
            dto.setTimeoutHours(currentNode.getTimeoutHours());
            dto.setIsTimeout(isTimeout(instance, currentNode));
            
            if (currentNode.getTimeoutHours() != null && currentNode.getTimeoutHours() > 0) {
                long elapsedHours = ChronoUnit.HOURS.between(instance.getCreatedAt(), LocalDateTime.now());
                dto.setRemainingHours(Math.max(0, currentNode.getTimeoutHours() - elapsedHours));
            }
        }

        return dto;
    }

    private ApprovalInstanceDTO convertToApprovalInstanceDTO(ApprovalInstance instance) {
        ApprovalInstanceDTO dto = new ApprovalInstanceDTO();
        dto.setId(instance.getId());
        dto.setFlowId(instance.getFlowId());
        dto.setBusinessId(instance.getBusinessId());
        dto.setBusinessType(instance.getBusinessType());
        dto.setBusinessTypeName(getBusinessTypeName(instance.getBusinessType()));
        dto.setApplicantId(instance.getApplicantId());
        dto.setApplicantName(instance.getApplicantName());
        dto.setTitle(instance.getTitle());
        dto.setContent(instance.getContent());
        dto.setCurrentNodeId(instance.getCurrentNodeId());
        dto.setStatus(instance.getStatus());
        dto.setStatusName(getStatusName(instance.getStatus()));
        dto.setPriority(instance.getPriority());
        dto.setPriorityName(getPriorityName(instance.getPriority()));
        dto.setCreatedAt(instance.getCreatedAt());
        dto.setCompletedAt(instance.getCompletedAt());
        dto.setUpdatedAt(instance.getUpdatedAt());

        // 获取流程名称
        ApprovalFlow flow = approvalFlowRepository.selectById(instance.getFlowId());
        if (flow != null) {
            dto.setFlowName(flow.getFlowName());
        }

        // 获取当前节点名称
        if (StringUtils.hasText(instance.getCurrentNodeId())) {
            ApprovalNode currentNode = approvalNodeRepository.selectById(instance.getCurrentNodeId());
            if (currentNode != null) {
                dto.setCurrentNodeName(currentNode.getNodeName());
            }
        }

        // 获取审批记录
        List<ApprovalRecord> records = approvalRecordRepository.selectByInstanceId(instance.getId());
        dto.setRecords(records.stream()
                .map(this::convertToApprovalRecordDTO)
                .collect(Collectors.toList()));

        return dto;
    }

    private ApprovalFlowDTO convertToApprovalFlowDTO(ApprovalFlow flow) {
        ApprovalFlowDTO dto = new ApprovalFlowDTO();
        dto.setId(flow.getId());
        dto.setFlowName(flow.getFlowName());
        dto.setFlowCode(flow.getFlowCode());
        dto.setFlowType(flow.getFlowType());
        dto.setFlowTypeName(getFlowTypeName(flow.getFlowType()));
        dto.setOrganizationId(flow.getOrganizationId());
        dto.setDescription(flow.getDescription());
        dto.setStatus(flow.getStatus());
        dto.setStatusName(getStatusName(flow.getStatus()));
        dto.setCreatedBy(flow.getCreatedBy());
        dto.setCreatedAt(flow.getCreatedAt());
        dto.setUpdatedBy(flow.getUpdatedBy());
        dto.setUpdatedAt(flow.getUpdatedAt());

        // 获取组织名称
        if (StringUtils.hasText(flow.getOrganizationId())) {
            Organization org = organizationRepository.selectById(flow.getOrganizationId());
            if (org != null) {
                dto.setOrganizationName(org.getName());
            }
        }

        // 获取创建人和更新人姓名
        if (StringUtils.hasText(flow.getCreatedBy())) {
            User creator = userRepository.selectById(flow.getCreatedBy());
            if (creator != null) {
                dto.setCreatedByName(creator.getRealName());
            }
        }

        if (StringUtils.hasText(flow.getUpdatedBy())) {
            User updater = userRepository.selectById(flow.getUpdatedBy());
            if (updater != null) {
                dto.setUpdatedByName(updater.getRealName());
            }
        }

        // 获取审批节点
        List<ApprovalNode> nodes = approvalNodeRepository.selectByFlowId(flow.getId());
        dto.setNodes(nodes.stream()
                .map(this::convertToApprovalNodeDTO)
                .collect(Collectors.toList()));

        return dto;
    }

    private ApprovalNodeDTO convertToApprovalNodeDTO(ApprovalNode node) {
        ApprovalNodeDTO dto = new ApprovalNodeDTO();
        dto.setId(node.getId());
        dto.setFlowId(node.getFlowId());
        dto.setNodeName(node.getNodeName());
        dto.setNodeCode(node.getNodeCode());
        dto.setNodeOrder(node.getNodeOrder());
        dto.setNodeType(node.getNodeType());
        dto.setNodeTypeName(getNodeTypeName(node.getNodeType()));
        dto.setApproverType(node.getApproverType());
        dto.setApproverTypeName(getApproverTypeName(node.getApproverType()));
        dto.setApproverConfig(node.getApproverConfig());
        dto.setIsRequired(node.getIsRequired());
        dto.setTimeoutHours(node.getTimeoutHours());
        dto.setCreatedAt(node.getCreatedAt());
        dto.setUpdatedAt(node.getUpdatedAt());

        // 解析审批人配置
        if (StringUtils.hasText(node.getApproverConfig())) {
            try {
                List<String> approverIds = objectMapper.readValue(
                        node.getApproverConfig(), new TypeReference<List<String>>() {});
                List<UserDTO> approvers = new ArrayList<>();
                for (String approverId : approverIds) {
                    User user = userRepository.selectById(approverId);
                    if (user != null) {
                        UserDTO userDTO = new UserDTO();
                        userDTO.setId(user.getId());
                        userDTO.setUsername(user.getUsername());
                        userDTO.setRealName(user.getRealName());
                        approvers.add(userDTO);
                    }
                }
                dto.setApprovers(approvers);
            } catch (Exception e) {
                log.warn("解析审批人配置失败: nodeId={}", node.getId(), e);
            }
        }

        return dto;
    }

    private ApprovalRecordDTO convertToApprovalRecordDTO(ApprovalRecord record) {
        ApprovalRecordDTO dto = new ApprovalRecordDTO();
        dto.setId(record.getId());
        dto.setInstanceId(record.getInstanceId());
        dto.setNodeId(record.getNodeId());
        dto.setApproverId(record.getApproverId());
        dto.setApproverName(record.getApproverName());
        dto.setAction(record.getAction());
        dto.setActionName(getActionName(record.getAction()));
        dto.setComments(record.getComments());
        dto.setApprovalTime(record.getApprovalTime());
        dto.setIsTimeout(record.getIsTimeout());
        dto.setAttachments(record.getAttachments());
        dto.setCreatedAt(record.getCreatedAt());

        // 获取节点名称
        if (StringUtils.hasText(record.getNodeId())) {
            ApprovalNode node = approvalNodeRepository.selectById(record.getNodeId());
            if (node != null) {
                dto.setNodeName(node.getNodeName());
            }
        }

        // 解析附件列表
        if (StringUtils.hasText(record.getAttachments())) {
            try {
                List<String> attachmentList = objectMapper.readValue(
                        record.getAttachments(), new TypeReference<List<String>>() {});
                dto.setAttachmentList(attachmentList);
            } catch (Exception e) {
                log.warn("解析附件信息失败: recordId={}", record.getId(), e);
            }
        }

        return dto;
    }

    // 状态名称转换方法
    private String getBusinessTypeName(String businessType) {
        switch (businessType) {
            case "WORK_PACKAGE": return "工作包";
            case "PLAN_CHANGE": return "计划变更";
            default: return businessType;
        }
    }

    private String getStatusName(String status) {
        switch (status) {
            case "PENDING": return "待审批";
            case "APPROVED": return "已通过";
            case "REJECTED": return "已驳回";
            case "CANCELLED": return "已取消";
            case "ACTIVE": return "启用";
            case "INACTIVE": return "停用";
            default: return status;
        }
    }

    private String getPriorityName(String priority) {
        switch (priority) {
            case "LOW": return "低";
            case "NORMAL": return "普通";
            case "HIGH": return "高";
            case "URGENT": return "紧急";
            default: return priority;
        }
    }

    private String getFlowTypeName(String flowType) {
        switch (flowType) {
            case "WORK_PACKAGE": return "工作包审批";
            case "PLAN_CHANGE": return "计划变更审批";
            default: return flowType;
        }
    }

    private String getNodeTypeName(String nodeType) {
        switch (nodeType) {
            case "START": return "开始节点";
            case "APPROVAL": return "审批节点";
            case "END": return "结束节点";
            default: return nodeType;
        }
    }

    private String getApproverTypeName(String approverType) {
        switch (approverType) {
            case "USER": return "指定用户";
            case "ROLE": return "角色";
            case "DEPT": return "部门";
            default: return approverType;
        }
    }

    private String getActionName(String action) {
        switch (action) {
            case "APPROVE": return "同意";
            case "REJECT": return "驳回";
            case "DELEGATE": return "委托";
            case "WITHDRAW": return "撤回";
            default: return action;
        }
    }
}