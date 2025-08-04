package com.blindplate.service.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blindplate.common.exception.BusinessException;
import com.blindplate.service.dto.NotificationDTO;
import com.blindplate.service.dto.NotificationQueryRequest;
import com.blindplate.service.dto.SendNotificationRequest;
import com.blindplate.service.entity.*;
import com.blindplate.service.repository.*;
import com.blindplate.service.service.NotificationService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 通知服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final ApprovalInstanceRepository approvalInstanceRepository;
    private final ApprovalNodeRepository approvalNodeRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean sendNotification(SendNotificationRequest request) {
        log.info("发送通知: type={}, title={}, recipientCount={}", 
                request.getType(), request.getTitle(), 
                request.getRecipientIds() != null ? request.getRecipientIds().size() : 0);

        if (CollectionUtils.isEmpty(request.getRecipientIds())) {
            log.warn("接收人列表为空，跳过发送通知");
            return false;
        }

        List<String> channels = request.getChannels();
        if (CollectionUtils.isEmpty(channels)) {
            channels = Arrays.asList("SYSTEM"); // 默认系统内通知
        }

        LocalDateTime now = LocalDateTime.now();
        List<Notification> notifications = new ArrayList<>();

        for (String recipientId : request.getRecipientIds()) {
            // 获取接收人信息
            User recipient = userRepository.selectById(recipientId);
            if (recipient == null) {
                log.warn("接收人不存在: recipientId={}", recipientId);
                continue;
            }

            for (String channel : channels) {
                Notification notification = new Notification();
                notification.setRecipientId(recipientId);
                notification.setRecipientName(recipient.getRealName());
                notification.setType(request.getType());
                notification.setTitle(request.getTitle());
                notification.setContent(request.getContent());
                notification.setBusinessId(request.getBusinessId());
                notification.setBusinessType(request.getBusinessType());
                notification.setInstanceId(request.getInstanceId());
                notification.setChannel(channel);
                notification.setIsRead(false);
                notification.setPriority(request.getPriority());
                notification.setSendStatus("PENDING");
                notification.setCreatedAt(now);
                notification.setUpdatedAt(now);

                // 序列化扩展参数
                if (request.getParams() != null && !request.getParams().isEmpty()) {
                    try {
                        notification.setParams(objectMapper.writeValueAsString(request.getParams()));
                    } catch (Exception e) {
                        log.warn("序列化通知参数失败", e);
                    }
                }

                notifications.add(notification);
            }
        }

        // 批量插入通知
        for (Notification notification : notifications) {
            notificationRepository.insert(notification);
        }

        // 异步处理通知发送
        processPendingNotifications();

        log.info("通知发送完成: 创建通知数量={}", notifications.size());
        return true;
    }

    @Override
    public Boolean sendApprovalNotification(String instanceId, String type) {
        log.info("发送审批通知: instanceId={}, type={}", instanceId, type);

        ApprovalInstance instance = approvalInstanceRepository.selectById(instanceId);
        if (instance == null) {
            log.warn("审批实例不存在: instanceId={}", instanceId);
            return false;
        }

        List<String> recipientIds = new ArrayList<>();
        String title = "";
        String content = "";

        switch (type) {
            case "APPROVAL_PENDING":
                // 获取当前节点的审批人
                recipientIds = getCurrentNodeApprovers(instance.getCurrentNodeId());
                title = "待审批：" + instance.getTitle();
                content = String.format("您有一个新的审批任务需要处理：%s，申请人：%s", 
                        instance.getTitle(), instance.getApplicantName());
                break;
            case "APPROVAL_APPROVED":
                // 通知申请人
                recipientIds.add(instance.getApplicantId());
                title = "审批通过：" + instance.getTitle();
                content = String.format("您的申请\"%s\"已审批通过", instance.getTitle());
                break;
            case "APPROVAL_REJECTED":
                // 通知申请人
                recipientIds.add(instance.getApplicantId());
                title = "审批驳回：" + instance.getTitle();
                content = String.format("您的申请\"%s\"已被驳回", instance.getTitle());
                break;
            case "APPROVAL_TIMEOUT":
                // 获取当前节点的审批人
                recipientIds = getCurrentNodeApprovers(instance.getCurrentNodeId());
                title = "审批超时提醒：" + instance.getTitle();
                content = String.format("审批任务\"%s\"即将超时，请及时处理，申请人：%s", 
                        instance.getTitle(), instance.getApplicantName());
                break;
            default:
                log.warn("不支持的审批通知类型: {}", type);
                return false;
        }

        if (CollectionUtils.isEmpty(recipientIds)) {
            log.warn("未找到通知接收人: instanceId={}, type={}", instanceId, type);
            return false;
        }

        SendNotificationRequest request = new SendNotificationRequest();
        request.setRecipientIds(recipientIds);
        request.setType(type);
        request.setTitle(title);
        request.setContent(content);
        request.setBusinessId(instance.getBusinessId());
        request.setBusinessType(instance.getBusinessType());
        request.setInstanceId(instanceId);
        request.setChannels(Arrays.asList("SYSTEM", "PUSH"));
        request.setPriority(instance.getPriority());

        Map<String, Object> params = new HashMap<>();
        params.put("instanceId", instanceId);
        params.put("businessId", instance.getBusinessId());
        params.put("businessType", instance.getBusinessType());
        request.setParams(params);

        return sendNotification(request);
    }

    @Override
    public IPage<NotificationDTO> getNotifications(NotificationQueryRequest request) {
        Page<Notification> page = new Page<>(request.getPageNum(), request.getPageSize());
        IPage<Notification> result = notificationRepository.selectByCondition(page, request);
        
        return result.convert(this::convertToNotificationDTO);
    }

    @Override
    public List<NotificationDTO> getUnreadNotifications(String recipientId) {
        NotificationQueryRequest request = new NotificationQueryRequest();
        request.setRecipientId(recipientId);
        request.setIsRead(false);
        request.setPageNum(1);
        request.setPageSize(100); // 限制最多返回100条未读通知
        
        IPage<NotificationDTO> result = getNotifications(request);
        return result.getRecords();
    }

    @Override
    public Long countUnreadNotifications(String recipientId) {
        return notificationRepository.countUnreadByRecipient(recipientId);
    }

    @Override
    public Long countUnreadNotificationsByTypes(String recipientId, List<String> types) {
        return notificationRepository.countUnreadByRecipientAndTypes(recipientId, types);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean markAsRead(String id, String recipientId) {
        // 验证通知归属
        Notification notification = notificationRepository.selectById(id);
        if (notification == null || !recipientId.equals(notification.getRecipientId())) {
            throw new BusinessException("通知不存在或无权限操作");
        }

        if (notification.getIsRead()) {
            return true; // 已经是已读状态
        }

        int result = notificationRepository.markAsRead(id, LocalDateTime.now());
        return result > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean batchMarkAsRead(List<String> ids, String recipientId) {
        if (CollectionUtils.isEmpty(ids)) {
            return true;
        }

        int result = notificationRepository.batchMarkAsRead(recipientId, ids, LocalDateTime.now());
        return result > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean markAllAsRead(String recipientId) {
        int result = notificationRepository.markAllAsRead(recipientId, LocalDateTime.now());
        return result >= 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteNotification(String id, String recipientId) {
        // 验证通知归属
        Notification notification = notificationRepository.selectById(id);
        if (notification == null || !recipientId.equals(notification.getRecipientId())) {
            throw new BusinessException("通知不存在或无权限操作");
        }

        int result = notificationRepository.deleteById(id);
        return result > 0;
    }

    @Override
    public void processPendingNotifications() {
        List<Notification> pendingNotifications = notificationRepository.selectPendingNotifications();
        
        for (Notification notification : pendingNotifications) {
            try {
                boolean sent = sendNotificationByChannel(notification);
                String status = sent ? "SENT" : "FAILED";
                LocalDateTime sentAt = sent ? LocalDateTime.now() : null;
                
                notificationRepository.updateSendStatus(notification.getId(), status, sentAt);
                
                log.debug("通知发送完成: id={}, channel={}, status={}", 
                        notification.getId(), notification.getChannel(), status);
            } catch (Exception e) {
                log.error("发送通知失败: id=" + notification.getId(), e);
                notificationRepository.updateSendStatus(notification.getId(), "FAILED", null);
            }
        }
    }

    @Override
    public void processTimeoutApprovalNotifications() {
        log.info("开始处理超时审批通知");

        // 查询所有待审批的实例
        QueryWrapper<ApprovalInstance> wrapper = new QueryWrapper<>();
        wrapper.eq("status", "PENDING");
        List<ApprovalInstance> pendingInstances = approvalInstanceRepository.selectList(wrapper);

        for (ApprovalInstance instance : pendingInstances) {
            try {
                ApprovalNode currentNode = approvalNodeRepository.selectById(instance.getCurrentNodeId());
                if (currentNode == null || currentNode.getTimeoutHours() == null || currentNode.getTimeoutHours() <= 0) {
                    continue;
                }

                // 计算已经过去的时间
                long elapsedHours = ChronoUnit.HOURS.between(instance.getCreatedAt(), LocalDateTime.now());
                long remainingHours = currentNode.getTimeoutHours() - elapsedHours;

                // 检查是否需要发送超时提醒
                if (shouldSendTimeoutReminder(instance, remainingHours)) {
                    sendApprovalNotification(instance.getId(), "APPROVAL_TIMEOUT");
                    log.info("发送超时提醒: instanceId={}, remainingHours={}", instance.getId(), remainingHours);
                }
            } catch (Exception e) {
                log.error("处理超时审批通知失败: instanceId=" + instance.getId(), e);
            }
        }

        log.info("超时审批通知处理完成");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long cleanExpiredNotifications(int retentionDays) {
        LocalDateTime expireTime = LocalDateTime.now().minusDays(retentionDays);
        int deletedCount = notificationRepository.deleteExpiredNotifications(expireTime);
        
        log.info("清理过期通知完成: 删除数量={}, 保留天数={}", deletedCount, retentionDays);
        return (long) deletedCount;
    }

    @Override
    public NotificationDTO getNotificationDetail(String id, String recipientId) {
        Notification notification = notificationRepository.selectById(id);
        if (notification == null || !recipientId.equals(notification.getRecipientId())) {
            return null;
        }

        return convertToNotificationDTO(notification);
    }

    // 私有辅助方法

    private List<String> getCurrentNodeApprovers(String nodeId) {
        ApprovalNode node = approvalNodeRepository.selectById(nodeId);
        if (node == null || !StringUtils.hasText(node.getApproverConfig())) {
            return new ArrayList<>();
        }

        try {
            List<String> approverIds = objectMapper.readValue(
                    node.getApproverConfig(), new TypeReference<List<String>>() {});
            return approverIds != null ? approverIds : new ArrayList<>();
        } catch (Exception e) {
            log.warn("解析审批人配置失败: nodeId={}", nodeId, e);
            return new ArrayList<>();
        }
    }

    private boolean sendNotificationByChannel(Notification notification) {
        switch (notification.getChannel()) {
            case "SYSTEM":
                // 系统内通知，直接标记为已发送
                return true;
            case "EMAIL":
                return sendEmailNotification(notification);
            case "SMS":
                return sendSmsNotification(notification);
            case "PUSH":
                return sendPushNotification(notification);
            default:
                log.warn("不支持的通知渠道: {}", notification.getChannel());
                return false;
        }
    }

    private boolean sendEmailNotification(Notification notification) {
        // TODO: 实现邮件通知发送逻辑
        log.info("发送邮件通知: recipientId={}, title={}", 
                notification.getRecipientId(), notification.getTitle());
        return true;
    }

    private boolean sendSmsNotification(Notification notification) {
        // TODO: 实现短信通知发送逻辑
        log.info("发送短信通知: recipientId={}, title={}", 
                notification.getRecipientId(), notification.getTitle());
        return true;
    }

    private boolean sendPushNotification(Notification notification) {
        // TODO: 实现推送通知发送逻辑
        log.info("发送推送通知: recipientId={}, title={}", 
                notification.getRecipientId(), notification.getTitle());
        return true;
    }

    private boolean shouldSendTimeoutReminder(ApprovalInstance instance, long remainingHours) {
        // 在剩余2小时和24小时时发送提醒
        if (remainingHours == 2 || remainingHours == 24) {
            // 检查是否已经发送过相同类型的提醒
            QueryWrapper<Notification> wrapper = new QueryWrapper<>();
            wrapper.eq("instance_id", instance.getId())
                   .eq("type", "APPROVAL_TIMEOUT")
                   .eq("send_status", "SENT")
                   .ge("created_at", LocalDateTime.now().minusHours(1)); // 1小时内不重复发送
            
            Long count = notificationRepository.selectCount(wrapper);
            return count == 0;
        }
        
        return false;
    }

    private NotificationDTO convertToNotificationDTO(Notification notification) {
        NotificationDTO dto = new NotificationDTO();
        dto.setId(notification.getId());
        dto.setRecipientId(notification.getRecipientId());
        dto.setRecipientName(notification.getRecipientName());
        dto.setType(notification.getType());
        dto.setTypeName(getNotificationTypeName(notification.getType()));
        dto.setTitle(notification.getTitle());
        dto.setContent(notification.getContent());
        dto.setBusinessId(notification.getBusinessId());
        dto.setBusinessType(notification.getBusinessType());
        dto.setInstanceId(notification.getInstanceId());
        dto.setChannel(notification.getChannel());
        dto.setIsRead(notification.getIsRead());
        dto.setPriority(notification.getPriority());
        dto.setSendStatus(notification.getSendStatus());
        dto.setSentAt(notification.getSentAt());
        dto.setReadAt(notification.getReadAt());
        dto.setCreatedAt(notification.getCreatedAt());
        dto.setUpdatedAt(notification.getUpdatedAt());

        // 解析扩展参数
        if (StringUtils.hasText(notification.getParams())) {
            try {
                Map<String, Object> params = objectMapper.readValue(
                        notification.getParams(), new TypeReference<Map<String, Object>>() {});
                dto.setParams(params);
            } catch (Exception e) {
                log.warn("解析通知参数失败: id={}", notification.getId(), e);
            }
        }

        return dto;
    }

    private String getNotificationTypeName(String type) {
        switch (type) {
            case "APPROVAL_PENDING": return "待审批";
            case "APPROVAL_TIMEOUT": return "审批超时";
            case "APPROVAL_APPROVED": return "审批通过";
            case "APPROVAL_REJECTED": return "审批驳回";
            case "SYSTEM_NOTICE": return "系统通知";
            case "WORK_REMINDER": return "工作提醒";
            default: return type;
        }
    }
}