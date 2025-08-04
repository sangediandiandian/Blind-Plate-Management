package com.blindplate.service.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blindplate.service.dto.NotificationQueryRequest;
import com.blindplate.service.entity.Notification;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 通知Repository
 */
@Mapper
public interface NotificationRepository extends BaseMapper<Notification> {

    /**
     * 分页查询通知
     * @param page 分页参数
     * @param request 查询条件
     * @return 通知列表
     */
    IPage<Notification> selectByCondition(Page<Notification> page, @Param("req") NotificationQueryRequest request);

    /**
     * 查询用户未读通知数量
     * @param recipientId 接收人ID
     * @return 未读通知数量
     */
    Long countUnreadByRecipient(@Param("recipientId") String recipientId);

    /**
     * 查询用户未读通知数量（按类型）
     * @param recipientId 接收人ID
     * @param types 通知类型列表
     * @return 未读通知数量
     */
    Long countUnreadByRecipientAndTypes(@Param("recipientId") String recipientId, @Param("types") List<String> types);

    /**
     * 标记通知为已读
     * @param id 通知ID
     * @param readAt 阅读时间
     * @return 更新结果
     */
    int markAsRead(@Param("id") String id, @Param("readAt") LocalDateTime readAt);

    /**
     * 批量标记通知为已读
     * @param recipientId 接收人ID
     * @param ids 通知ID列表
     * @param readAt 阅读时间
     * @return 更新结果
     */
    int batchMarkAsRead(@Param("recipientId") String recipientId, @Param("ids") List<String> ids, @Param("readAt") LocalDateTime readAt);

    /**
     * 标记用户所有通知为已读
     * @param recipientId 接收人ID
     * @param readAt 阅读时间
     * @return 更新结果
     */
    int markAllAsRead(@Param("recipientId") String recipientId, @Param("readAt") LocalDateTime readAt);

    /**
     * 查询待发送的通知
     * @return 待发送通知列表
     */
    List<Notification> selectPendingNotifications();

    /**
     * 更新发送状态
     * @param id 通知ID
     * @param sendStatus 发送状态
     * @param sentAt 发送时间
     * @return 更新结果
     */
    int updateSendStatus(@Param("id") String id, @Param("sendStatus") String sendStatus, @Param("sentAt") LocalDateTime sentAt);

    /**
     * 删除过期通知
     * @param expireTime 过期时间
     * @return 删除数量
     */
    int deleteExpiredNotifications(@Param("expireTime") LocalDateTime expireTime);

    /**
     * 查询业务相关的通知
     * @param businessId 业务ID
     * @param businessType 业务类型
     * @return 通知列表
     */
    List<Notification> selectByBusiness(@Param("businessId") String businessId, @Param("businessType") String businessType);

    /**
     * 查询审批实例相关的通知
     * @param instanceId 审批实例ID
     * @return 通知列表
     */
    List<Notification> selectByInstance(@Param("instanceId") String instanceId);
}