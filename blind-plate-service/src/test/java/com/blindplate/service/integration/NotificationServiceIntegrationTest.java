package com.blindplate.service.integration;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.blindplate.service.dto.*;
import com.blindplate.service.entity.*;
import com.blindplate.service.repository.*;
import com.blindplate.service.service.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 通知服务集成测试
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class NotificationServiceIntegrationTest {

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ApprovalInstanceRepository approvalInstanceRepository;

    @Autowired
    private ApprovalFlowRepository approvalFlowRepository;

    @Autowired
    private ApprovalNodeRepository approvalNodeRepository;

    private String testUserId;
    private String testInstanceId;

    @BeforeEach
    void setUp() {
        // 创建测试用户
        User testUser = new User();
        testUser.setUsername("testuser");
        testUser.setRealName("测试用户");
        testUser.setEmail("test@example.com");
        testUser.setPhone("13800138000");
        testUser.setStatus("ACTIVE");
        testUser.setCreatedAt(LocalDateTime.now());
        testUser.setUpdatedAt(LocalDateTime.now());
        userRepository.insert(testUser);
        testUserId = testUser.getId();

        // 创建测试审批流程
        ApprovalFlow flow = new ApprovalFlow();
        flow.setFlowName("测试审批流程");
        flow.setFlowCode("TEST_FLOW");
        flow.setFlowType("WORK_PACKAGE");
        flow.setOrganizationId("test-org");
        flow.setStatus("ACTIVE");
        flow.setCreatedBy(testUserId);
        flow.setCreatedAt(LocalDateTime.now());
        flow.setUpdatedAt(LocalDateTime.now());
        approvalFlowRepository.insert(flow);

        // 创建审批节点
        ApprovalNode node = new ApprovalNode();
        node.setFlowId(flow.getId());
        node.setNodeName("测试审批节点");
        node.setNodeCode("TEST_NODE");
        node.setNodeOrder(1);
        node.setNodeType("APPROVAL");
        node.setApproverType("USER");
        node.setApproverConfig("[\"" + testUserId + "\"]");
        node.setIsRequired(true);
        node.setTimeoutHours(24);
        node.setCreatedAt(LocalDateTime.now());
        node.setUpdatedAt(LocalDateTime.now());
        approvalNodeRepository.insert(node);

        // 创建测试审批实例
        ApprovalInstance instance = new ApprovalInstance();
        instance.setFlowId(flow.getId());
        instance.setBusinessId("test-business");
        instance.setBusinessType("WORK_PACKAGE");
        instance.setApplicantId(testUserId);
        instance.setApplicantName("测试申请人");
        instance.setTitle("测试审批申请");
        instance.setContent("测试审批内容");
        instance.setCurrentNodeId(node.getId());
        instance.setStatus("PENDING");
        instance.setPriority("NORMAL");
        instance.setCreatedAt(LocalDateTime.now());
        instance.setUpdatedAt(LocalDateTime.now());
        approvalInstanceRepository.insert(instance);
        testInstanceId = instance.getId();
    }

    @Test
    void testSendNotification() {
        // 准备测试数据
        SendNotificationRequest request = new SendNotificationRequest();
        request.setRecipientIds(Arrays.asList(testUserId));
        request.setType("SYSTEM_NOTICE");
        request.setTitle("测试通知");
        request.setContent("这是一条测试通知");
        request.setBusinessId("test-business");
        request.setBusinessType("WORK_PACKAGE");
        request.setChannels(Arrays.asList("SYSTEM", "EMAIL"));
        request.setPriority("NORMAL");

        Map<String, Object> params = new HashMap<>();
        params.put("key1", "value1");
        params.put("key2", "value2");
        request.setParams(params);

        // 执行测试
        Boolean result = notificationService.sendNotification(request);

        // 验证结果
        assertTrue(result);

        // 验证数据库中的通知记录
        List<Notification> notifications = notificationRepository.selectByBusiness("test-business", "WORK_PACKAGE");
        assertEquals(2, notifications.size()); // 两个渠道，两条通知

        Notification notification = notifications.get(0);
        assertEquals(testUserId, notification.getRecipientId());
        assertEquals("SYSTEM_NOTICE", notification.getType());
        assertEquals("测试通知", notification.getTitle());
        assertEquals("这是一条测试通知", notification.getContent());
        assertEquals("test-business", notification.getBusinessId());
        assertEquals("WORK_PACKAGE", notification.getBusinessType());
        assertFalse(notification.getIsRead());
        assertEquals("NORMAL", notification.getPriority());
        assertNotNull(notification.getParams());
    }

    @Test
    void testSendApprovalNotification() {
        // 执行测试
        Boolean result = notificationService.sendApprovalNotification(testInstanceId, "APPROVAL_PENDING");

        // 验证结果
        assertTrue(result);

        // 验证数据库中的通知记录
        List<Notification> notifications = notificationRepository.selectByInstance(testInstanceId);
        assertFalse(notifications.isEmpty());

        Notification notification = notifications.get(0);
        assertEquals(testUserId, notification.getRecipientId());
        assertEquals("APPROVAL_PENDING", notification.getType());
        assertTrue(notification.getTitle().contains("待审批"));
        assertEquals(testInstanceId, notification.getInstanceId());
    }

    @Test
    void testGetNotifications() {
        // 先创建一些测试通知
        createTestNotifications();

        // 准备查询条件
        NotificationQueryRequest request = new NotificationQueryRequest();
        request.setRecipientId(testUserId);
        request.setPageNum(1);
        request.setPageSize(10);

        // 执行测试
        IPage<NotificationDTO> result = notificationService.getNotifications(request);

        // 验证结果
        assertNotNull(result);
        assertTrue(result.getTotal() > 0);
        assertFalse(result.getRecords().isEmpty());

        NotificationDTO dto = result.getRecords().get(0);
        assertEquals(testUserId, dto.getRecipientId());
        assertNotNull(dto.getTypeName());
    }

    @Test
    void testGetUnreadNotifications() {
        // 先创建一些测试通知
        createTestNotifications();

        // 执行测试
        List<NotificationDTO> result = notificationService.getUnreadNotifications(testUserId);

        // 验证结果
        assertNotNull(result);
        assertFalse(result.isEmpty());

        for (NotificationDTO dto : result) {
            assertEquals(testUserId, dto.getRecipientId());
            assertFalse(dto.getIsRead());
        }
    }

    @Test
    void testCountUnreadNotifications() {
        // 先创建一些测试通知
        createTestNotifications();

        // 执行测试
        Long count = notificationService.countUnreadNotifications(testUserId);

        // 验证结果
        assertNotNull(count);
        assertTrue(count > 0);
    }

    @Test
    void testMarkAsRead() {
        // 先创建一个测试通知
        Notification notification = createSingleTestNotification();

        // 执行测试
        Boolean result = notificationService.markAsRead(notification.getId(), testUserId);

        // 验证结果
        assertTrue(result);

        // 验证数据库中的记录
        Notification updated = notificationRepository.selectById(notification.getId());
        assertTrue(updated.getIsRead());
        assertNotNull(updated.getReadAt());
    }

    @Test
    void testBatchMarkAsRead() {
        // 先创建一些测试通知
        List<Notification> notifications = createMultipleTestNotifications(3);
        List<String> ids = notifications.stream()
                .map(Notification::getId)
                .collect(java.util.stream.Collectors.toList());

        // 执行测试
        Boolean result = notificationService.batchMarkAsRead(ids, testUserId);

        // 验证结果
        assertTrue(result);

        // 验证数据库中的记录
        for (String id : ids) {
            Notification updated = notificationRepository.selectById(id);
            assertTrue(updated.getIsRead());
            assertNotNull(updated.getReadAt());
        }
    }

    @Test
    void testMarkAllAsRead() {
        // 先创建一些测试通知
        createTestNotifications();

        // 执行测试
        Boolean result = notificationService.markAllAsRead(testUserId);

        // 验证结果
        assertTrue(result);

        // 验证未读通知数量为0
        Long unreadCount = notificationService.countUnreadNotifications(testUserId);
        assertEquals(0L, unreadCount);
    }

    @Test
    void testDeleteNotification() {
        // 先创建一个测试通知
        Notification notification = createSingleTestNotification();

        // 执行测试
        Boolean result = notificationService.deleteNotification(notification.getId(), testUserId);

        // 验证结果
        assertTrue(result);

        // 验证数据库中的记录已删除
        Notification deleted = notificationRepository.selectById(notification.getId());
        assertNull(deleted);
    }

    @Test
    void testProcessPendingNotifications() {
        // 先创建一些待发送的通知
        createPendingNotifications();

        // 执行测试
        assertDoesNotThrow(() -> notificationService.processPendingNotifications());

        // 验证通知状态已更新
        List<Notification> pendingNotifications = notificationRepository.selectPendingNotifications();
        assertTrue(pendingNotifications.isEmpty() || 
                   pendingNotifications.stream().allMatch(n -> !"PENDING".equals(n.getSendStatus())));
    }

    @Test
    void testProcessTimeoutApprovalNotifications() {
        // 创建一个即将超时的审批实例
        ApprovalInstance instance = approvalInstanceRepository.selectById(testInstanceId);
        instance.setCreatedAt(LocalDateTime.now().minusHours(23)); // 23小时前创建，即将超时
        approvalInstanceRepository.updateById(instance);

        // 执行测试
        assertDoesNotThrow(() -> notificationService.processTimeoutApprovalNotifications());

        // 验证是否生成了超时提醒通知
        List<Notification> timeoutNotifications = notificationRepository.selectByInstance(testInstanceId);
        boolean hasTimeoutNotification = timeoutNotifications.stream()
                .anyMatch(n -> "APPROVAL_TIMEOUT".equals(n.getType()));
        assertTrue(hasTimeoutNotification);
    }

    @Test
    void testCleanExpiredNotifications() {
        // 创建一些过期的已读通知
        createExpiredNotifications();

        // 执行测试
        Long count = notificationService.cleanExpiredNotifications(7); // 保留7天

        // 验证结果
        assertNotNull(count);
        assertTrue(count >= 0);
    }

    // 辅助方法

    private void createTestNotifications() {
        for (int i = 0; i < 5; i++) {
            Notification notification = new Notification();
            notification.setRecipientId(testUserId);
            notification.setRecipientName("测试用户");
            notification.setType("SYSTEM_NOTICE");
            notification.setTitle("测试通知 " + (i + 1));
            notification.setContent("测试通知内容 " + (i + 1));
            notification.setChannel("SYSTEM");
            notification.setIsRead(i % 2 == 0); // 一半已读，一半未读
            notification.setPriority("NORMAL");
            notification.setSendStatus("SENT");
            notification.setCreatedAt(LocalDateTime.now().minusHours(i));
            notification.setUpdatedAt(LocalDateTime.now().minusHours(i));
            notificationRepository.insert(notification);
        }
    }

    private Notification createSingleTestNotification() {
        Notification notification = new Notification();
        notification.setRecipientId(testUserId);
        notification.setRecipientName("测试用户");
        notification.setType("SYSTEM_NOTICE");
        notification.setTitle("单个测试通知");
        notification.setContent("单个测试通知内容");
        notification.setChannel("SYSTEM");
        notification.setIsRead(false);
        notification.setPriority("NORMAL");
        notification.setSendStatus("SENT");
        notification.setCreatedAt(LocalDateTime.now());
        notification.setUpdatedAt(LocalDateTime.now());
        notificationRepository.insert(notification);
        return notification;
    }

    private List<Notification> createMultipleTestNotifications(int count) {
        List<Notification> notifications = new java.util.ArrayList<>();
        for (int i = 0; i < count; i++) {
            Notification notification = new Notification();
            notification.setRecipientId(testUserId);
            notification.setRecipientName("测试用户");
            notification.setType("SYSTEM_NOTICE");
            notification.setTitle("批量测试通知 " + (i + 1));
            notification.setContent("批量测试通知内容 " + (i + 1));
            notification.setChannel("SYSTEM");
            notification.setIsRead(false);
            notification.setPriority("NORMAL");
            notification.setSendStatus("SENT");
            notification.setCreatedAt(LocalDateTime.now());
            notification.setUpdatedAt(LocalDateTime.now());
            notificationRepository.insert(notification);
            notifications.add(notification);
        }
        return notifications;
    }

    private void createPendingNotifications() {
        for (int i = 0; i < 3; i++) {
            Notification notification = new Notification();
            notification.setRecipientId(testUserId);
            notification.setRecipientName("测试用户");
            notification.setType("SYSTEM_NOTICE");
            notification.setTitle("待发送通知 " + (i + 1));
            notification.setContent("待发送通知内容 " + (i + 1));
            notification.setChannel("EMAIL");
            notification.setIsRead(false);
            notification.setPriority("NORMAL");
            notification.setSendStatus("PENDING");
            notification.setCreatedAt(LocalDateTime.now());
            notification.setUpdatedAt(LocalDateTime.now());
            notificationRepository.insert(notification);
        }
    }

    private void createExpiredNotifications() {
        for (int i = 0; i < 3; i++) {
            Notification notification = new Notification();
            notification.setRecipientId(testUserId);
            notification.setRecipientName("测试用户");
            notification.setType("SYSTEM_NOTICE");
            notification.setTitle("过期通知 " + (i + 1));
            notification.setContent("过期通知内容 " + (i + 1));
            notification.setChannel("SYSTEM");
            notification.setIsRead(true);
            notification.setPriority("NORMAL");
            notification.setSendStatus("SENT");
            notification.setCreatedAt(LocalDateTime.now().minusDays(10)); // 10天前
            notification.setUpdatedAt(LocalDateTime.now().minusDays(10));
            notification.setReadAt(LocalDateTime.now().minusDays(9));
            notificationRepository.insert(notification);
        }
    }
}