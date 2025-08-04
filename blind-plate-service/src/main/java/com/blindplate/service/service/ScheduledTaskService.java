package com.blindplate.service.service;

import com.blindplate.service.service.ApprovalService;
import com.blindplate.service.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/**
 * 定时任务服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ScheduledTaskService {

    private final NotificationService notificationService;
    private final ApprovalService approvalService;

    /**
     * 处理待发送通知
     * 每分钟执行一次
     */
    @Scheduled(fixedRate = 60000)
    public void processPendingNotifications() {
        try {
            notificationService.processPendingNotifications();
        } catch (Exception e) {
            log.error("处理待发送通知失败", e);
        }
    }

    /**
     * 处理超时审批通知
     * 每小时执行一次
     */
    @Scheduled(fixedRate = 3600000)
    public void processTimeoutApprovalNotifications() {
        try {
            notificationService.processTimeoutApprovalNotifications();
        } catch (Exception e) {
            log.error("处理超时审批通知失败", e);
        }
    }

    /**
     * 处理超时审批
     * 每小时执行一次
     */
    @Scheduled(fixedRate = 3600000)
    public void handleTimeoutApprovals() {
        try {
            approvalService.handleTimeoutApprovals();
        } catch (Exception e) {
            log.error("处理超时审批失败", e);
        }
    }

    /**
     * 清理过期通知
     * 每天凌晨2点执行
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void cleanExpiredNotifications() {
        try {
            Long count = notificationService.cleanExpiredNotifications(30); // 保留30天
            log.info("清理过期通知完成: 删除数量={}", count);
        } catch (Exception e) {
            log.error("清理过期通知失败", e);
        }
    }
}