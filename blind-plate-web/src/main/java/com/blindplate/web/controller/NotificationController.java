package com.blindplate.web.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.blindplate.common.response.Result;
import com.blindplate.service.dto.NotificationDTO;
import com.blindplate.service.dto.NotificationQueryRequest;
import com.blindplate.service.dto.SendNotificationRequest;
import com.blindplate.service.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 通知管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    /**
     * 发送通知
     */
    @PostMapping("/send")
    public Result<Boolean> sendNotification(@Valid @RequestBody SendNotificationRequest request) {
        log.info("发送通知请求: type={}, title={}", request.getType(), request.getTitle());
        Boolean result = notificationService.sendNotification(request);
        return Result.success(result);
    }

    /**
     * 分页查询通知
     */
    @PostMapping("/list")
    public Result<IPage<NotificationDTO>> getNotifications(@RequestBody NotificationQueryRequest request) {
        log.info("查询通知列表: recipientId={}, pageNum={}", request.getRecipientId(), request.getPageNum());
        IPage<NotificationDTO> result = notificationService.getNotifications(request);
        return Result.success(result);
    }

    /**
     * 查询用户未读通知
     */
    @GetMapping("/unread/{recipientId}")
    public Result<List<NotificationDTO>> getUnreadNotifications(@PathVariable String recipientId) {
        log.info("查询未读通知: recipientId={}", recipientId);
        List<NotificationDTO> result = notificationService.getUnreadNotifications(recipientId);
        return Result.success(result);
    }

    /**
     * 查询用户未读通知数量
     */
    @GetMapping("/unread/count/{recipientId}")
    public Result<Long> countUnreadNotifications(@PathVariable String recipientId) {
        log.info("查询未读通知数量: recipientId={}", recipientId);
        Long count = notificationService.countUnreadNotifications(recipientId);
        return Result.success(count);
    }

    /**
     * 查询用户未读通知数量（按类型）
     */
    @PostMapping("/unread/count/{recipientId}")
    public Result<Long> countUnreadNotificationsByTypes(
            @PathVariable String recipientId,
            @RequestBody List<String> types) {
        log.info("查询未读通知数量（按类型）: recipientId={}, types={}", recipientId, types);
        Long count = notificationService.countUnreadNotificationsByTypes(recipientId, types);
        return Result.success(count);
    }

    /**
     * 标记通知为已读
     */
    @PutMapping("/{id}/read")
    public Result<Boolean> markAsRead(@PathVariable String id, @RequestParam String recipientId) {
        log.info("标记通知为已读: id={}, recipientId={}", id, recipientId);
        Boolean result = notificationService.markAsRead(id, recipientId);
        return Result.success(result);
    }

    /**
     * 批量标记通知为已读
     */
    @PutMapping("/batch/read")
    public Result<Boolean> batchMarkAsRead(@RequestBody Map<String, Object> request) {
        @SuppressWarnings("unchecked")
        List<String> ids = (List<String>) request.get("ids");
        String recipientId = (String) request.get("recipientId");
        
        log.info("批量标记通知为已读: recipientId={}, count={}", recipientId, ids.size());
        Boolean result = notificationService.batchMarkAsRead(ids, recipientId);
        return Result.success(result);
    }

    /**
     * 标记所有通知为已读
     */
    @PutMapping("/all/read/{recipientId}")
    public Result<Boolean> markAllAsRead(@PathVariable String recipientId) {
        log.info("标记所有通知为已读: recipientId={}", recipientId);
        Boolean result = notificationService.markAllAsRead(recipientId);
        return Result.success(result);
    }

    /**
     * 删除通知
     */
    @DeleteMapping("/{id}")
    public Result<Boolean> deleteNotification(@PathVariable String id, @RequestParam String recipientId) {
        log.info("删除通知: id={}, recipientId={}", id, recipientId);
        Boolean result = notificationService.deleteNotification(id, recipientId);
        return Result.success(result);
    }

    /**
     * 获取通知详情
     */
    @GetMapping("/{id}")
    public Result<NotificationDTO> getNotificationDetail(@PathVariable String id, @RequestParam String recipientId) {
        log.info("获取通知详情: id={}, recipientId={}", id, recipientId);
        NotificationDTO result = notificationService.getNotificationDetail(id, recipientId);
        return Result.success(result);
    }

    /**
     * 处理待发送通知（管理员接口）
     */
    @PostMapping("/process/pending")
    public Result<Void> processPendingNotifications() {
        log.info("处理待发送通知");
        notificationService.processPendingNotifications();
        return Result.success();
    }

    /**
     * 处理超时审批通知（管理员接口）
     */
    @PostMapping("/process/timeout")
    public Result<Void> processTimeoutApprovalNotifications() {
        log.info("处理超时审批通知");
        notificationService.processTimeoutApprovalNotifications();
        return Result.success();
    }

    /**
     * 清理过期通知（管理员接口）
     */
    @DeleteMapping("/clean/expired")
    public Result<Long> cleanExpiredNotifications(@RequestParam(defaultValue = "30") int retentionDays) {
        log.info("清理过期通知: retentionDays={}", retentionDays);
        Long count = notificationService.cleanExpiredNotifications(retentionDays);
        return Result.success(count);
    }
}