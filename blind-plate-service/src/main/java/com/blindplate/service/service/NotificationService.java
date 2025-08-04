package com.blindplate.service.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.blindplate.service.dto.NotificationDTO;
import com.blindplate.service.dto.NotificationQueryRequest;
import com.blindplate.service.dto.SendNotificationRequest;

import java.util.List;

/**
 * 通知服务接口
 */
public interface NotificationService {

    /**
     * 发送通知
     * @param request 发送通知请求
     * @return 发送结果
     */
    Boolean sendNotification(SendNotificationRequest request);

    /**
     * 发送审批通知
     * @param instanceId 审批实例ID
     * @param type 通知类型
     * @return 发送结果
     */
    Boolean sendApprovalNotification(String instanceId, String type);

    /**
     * 分页查询通知
     * @param request 查询条件
     * @return 通知列表
     */
    IPage<NotificationDTO> getNotifications(NotificationQueryRequest request);

    /**
     * 查询用户未读通知
     * @param recipientId 接收人ID
     * @return 未读通知列表
     */
    List<NotificationDTO> getUnreadNotifications(String recipientId);

    /**
     * 查询用户未读通知数量
     * @param recipientId 接收人ID
     * @return 未读通知数量
     */
    Long countUnreadNotifications(String recipientId);

    /**
     * 查询用户未读通知数量（按类型）
     * @param recipientId 接收人ID
     * @param types 通知类型列表
     * @return 未读通知数量
     */
    Long countUnreadNotificationsByTypes(String recipientId, List<String> types);

    /**
     * 标记通知为已读
     * @param id 通知ID
     * @param recipientId 接收人ID
     * @return 标记结果
     */
    Boolean markAsRead(String id, String recipientId);

    /**
     * 批量标记通知为已读
     * @param ids 通知ID列表
     * @param recipientId 接收人ID
     * @return 标记结果
     */
    Boolean batchMarkAsRead(List<String> ids, String recipientId);

    /**
     * 标记所有通知为已读
     * @param recipientId 接收人ID
     * @return 标记结果
     */
    Boolean markAllAsRead(String recipientId);

    /**
     * 删除通知
     * @param id 通知ID
     * @param recipientId 接收人ID
     * @return 删除结果
     */
    Boolean deleteNotification(String id, String recipientId);

    /**
     * 处理待发送通知
     */
    void processPendingNotifications();

    /**
     * 处理超时审批通知
     */
    void processTimeoutApprovalNotifications();

    /**
     * 清理过期通知
     * @param retentionDays 保留天数
     * @return 清理数量
     */
    Long cleanExpiredNotifications(int retentionDays);

    /**
     * 获取通知详情
     * @param id 通知ID
     * @param recipientId 接收人ID
     * @return 通知详情
     */
    NotificationDTO getNotificationDetail(String id, String recipientId);
}