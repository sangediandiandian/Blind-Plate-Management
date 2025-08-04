package com.blindplate.service.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blindplate.service.dto.*;
import com.blindplate.service.entity.*;
import com.blindplate.service.repository.*;
import com.blindplate.service.service.impl.NotificationServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 通知服务单元测试
 */
@ExtendWith(MockitoExtension.class)
public class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private ApprovalInstanceRepository approvalInstanceRepository;

    @Mock
    private ApprovalNodeRepository approvalNodeRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private NotificationServiceImpl notificationService;

    private User testUser;
    private ApprovalInstance testInstance;
    private ApprovalNode testNode;
    private Notification testNotification;

    @BeforeEach
    void setUp() {
        // 初始化测试数据
        testUser = new User();
        testUser.setId("user-1");
        testUser.setUsername("testuser");
        testUser.setRealName("测试用户");
        testUser.setEmail("test@example.com");

        testInstance = new ApprovalInstance();
        testInstance.setId("instance-1");
        testInstance.setBusinessId("business-1");
        testInstance.setBusinessType("WORK_PACKAGE");
        testInstance.setApplicantId("user-1");
        testInstance.setApplicantName("申请人");
        testInstance.setTitle("测试审批");
        testInstance.setCurrentNodeId("node-1");
        testInstance.setStatus("PENDING");
        testInstance.setPriority("NORMAL");
        testInstance.setCreatedAt(LocalDateTime.now());

        testNode = new ApprovalNode();
        testNode.setId("node-1");
        testNode.setNodeName("测试节点");
        testNode.setApproverConfig("[\"user-1\"]");
        testNode.setTimeoutHours(24);

        testNotification = new Notification();
        testNotification.setId("notification-1");
        testNotification.setRecipientId("user-1");
        testNotification.setRecipientName("测试用户");
        testNotification.setType("SYSTEM_NOTICE");
        testNotification.setTitle("测试通知");
        testNotification.setContent("测试内容");
        testNotification.setIsRead(false);
        testNotification.setCreatedAt(LocalDateTime.now());
    }

    @Test
    void testSendNotification() {
        // 准备测试数据
        SendNotificationRequest request = new SendNotificationRequest();
        request.setRecipientIds(Arrays.asList("user-1"));
        request.setType("SYSTEM_NOTICE");
        request.setTitle("测试通知");
        request.setContent("测试内容");
        request.setChannels(Arrays.asList("SYSTEM"));

        // Mock 依赖
        when(userRepository.selectById("user-1")).thenReturn(testUser);
        when(notificationRepository.insert(any(Notification.class))).thenReturn(1);

        // 执行测试
        Boolean result = notificationService.sendNotification(request);

        // 验证结果
        assertTrue(result);
        verify(notificationRepository, times(1)).insert(any(Notification.class));
    }

    @Test
    void testSendApprovalNotification_Pending() {
        // Mock 依赖
        when(approvalInstanceRepository.selectById("instance-1")).thenReturn(testInstance);
        when(approvalNodeRepository.selectById("node-1")).thenReturn(testNode);
        when(objectMapper.readValue(anyString(), any(com.fasterxml.jackson.core.type.TypeReference.class)))
                .thenReturn(Arrays.asList("user-1"));
        when(userRepository.selectById("user-1")).thenReturn(testUser);
        when(notificationRepository.insert(any(Notification.class))).thenReturn(1);

        // 执行测试
        Boolean result = notificationService.sendApprovalNotification("instance-1", "APPROVAL_PENDING");

        // 验证结果
        assertTrue(result);
        verify(approvalInstanceRepository).selectById("instance-1");
        verify(approvalNodeRepository).selectById("node-1");
    }

    @Test
    void testSendApprovalNotification_Approved() {
        // Mock 依赖
        when(approvalInstanceRepository.selectById("instance-1")).thenReturn(testInstance);
        when(userRepository.selectById("user-1")).thenReturn(testUser);
        when(notificationRepository.insert(any(Notification.class))).thenReturn(1);

        // 执行测试
        Boolean result = notificationService.sendApprovalNotification("instance-1", "APPROVAL_APPROVED");

        // 验证结果
        assertTrue(result);
        verify(approvalInstanceRepository).selectById("instance-1");
    }

    @Test
    void testGetNotifications() {
        // 准备测试数据
        NotificationQueryRequest request = new NotificationQueryRequest();
        request.setRecipientId("user-1");
        request.setPageNum(1);
        request.setPageSize(10);

        Page<Notification> page = new Page<>(1, 10);
        page.setRecords(Arrays.asList(testNotification));
        page.setTotal(1);

        // Mock 依赖
        when(notificationRepository.selectByCondition(any(Page.class), eq(request))).thenReturn(page);

        // 执行测试
        IPage<NotificationDTO> result = notificationService.getNotifications(request);

        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.getTotal());
        assertEquals(1, result.getRecords().size());
        assertEquals("notification-1", result.getRecords().get(0).getId());
    }

    @Test
    void testCountUnreadNotifications() {
        // Mock 依赖
        when(notificationRepository.countUnreadByRecipient("user-1")).thenReturn(5L);

        // 执行测试
        Long count = notificationService.countUnreadNotifications("user-1");

        // 验证结果
        assertEquals(5L, count);
        verify(notificationRepository).countUnreadByRecipient("user-1");
    }

    @Test
    void testMarkAsRead() {
        // Mock 依赖
        when(notificationRepository.selectById("notification-1")).thenReturn(testNotification);
        when(notificationRepository.markAsRead(eq("notification-1"), any(LocalDateTime.class))).thenReturn(1);

        // 执行测试
        Boolean result = notificationService.markAsRead("notification-1", "user-1");

        // 验证结果
        assertTrue(result);
        verify(notificationRepository).markAsRead(eq("notification-1"), any(LocalDateTime.class));
    }

    @Test
    void testMarkAsRead_AlreadyRead() {
        // 设置通知为已读状态
        testNotification.setIsRead(true);

        // Mock 依赖
        when(notificationRepository.selectById("notification-1")).thenReturn(testNotification);

        // 执行测试
        Boolean result = notificationService.markAsRead("notification-1", "user-1");

        // 验证结果
        assertTrue(result);
        verify(notificationRepository, never()).markAsRead(anyString(), any(LocalDateTime.class));
    }

    @Test
    void testBatchMarkAsRead() {
        // 准备测试数据
        List<String> ids = Arrays.asList("notification-1", "notification-2");

        // Mock 依赖
        when(notificationRepository.batchMarkAsRead(eq("user-1"), eq(ids), any(LocalDateTime.class))).thenReturn(2);

        // 执行测试
        Boolean result = notificationService.batchMarkAsRead(ids, "user-1");

        // 验证结果
        assertTrue(result);
        verify(notificationRepository).batchMarkAsRead(eq("user-1"), eq(ids), any(LocalDateTime.class));
    }

    @Test
    void testMarkAllAsRead() {
        // Mock 依赖
        when(notificationRepository.markAllAsRead(eq("user-1"), any(LocalDateTime.class))).thenReturn(3);

        // 执行测试
        Boolean result = notificationService.markAllAsRead("user-1");

        // 验证结果
        assertTrue(result);
        verify(notificationRepository).markAllAsRead(eq("user-1"), any(LocalDateTime.class));
    }

    @Test
    void testDeleteNotification() {
        // Mock 依赖
        when(notificationRepository.selectById("notification-1")).thenReturn(testNotification);
        when(notificationRepository.deleteById("notification-1")).thenReturn(1);

        // 执行测试
        Boolean result = notificationService.deleteNotification("notification-1", "user-1");

        // 验证结果
        assertTrue(result);
        verify(notificationRepository).deleteById("notification-1");
    }

    @Test
    void testProcessPendingNotifications() {
        // 准备测试数据
        Notification pendingNotification = new Notification();
        pendingNotification.setId("notification-1");
        pendingNotification.setChannel("SYSTEM");
        pendingNotification.setSendStatus("PENDING");

        // Mock 依赖
        when(notificationRepository.selectPendingNotifications()).thenReturn(Arrays.asList(pendingNotification));
        when(notificationRepository.updateSendStatus(eq("notification-1"), eq("SENT"), any(LocalDateTime.class))).thenReturn(1);

        // 执行测试
        assertDoesNotThrow(() -> notificationService.processPendingNotifications());

        // 验证结果
        verify(notificationRepository).selectPendingNotifications();
        verify(notificationRepository).updateSendStatus(eq("notification-1"), eq("SENT"), any(LocalDateTime.class));
    }

    @Test
    void testProcessTimeoutApprovalNotifications() {
        // 准备测试数据
        ApprovalInstance timeoutInstance = new ApprovalInstance();
        timeoutInstance.setId("instance-1");
        timeoutInstance.setCurrentNodeId("node-1");
        timeoutInstance.setStatus("PENDING");
        timeoutInstance.setCreatedAt(LocalDateTime.now().minusHours(23)); // 23小时前

        ApprovalNode timeoutNode = new ApprovalNode();
        timeoutNode.setId("node-1");
        timeoutNode.setTimeoutHours(24);
        timeoutNode.setApproverConfig("[\"user-1\"]");

        // Mock 依赖
        when(approvalInstanceRepository.selectList(any())).thenReturn(Arrays.asList(timeoutInstance));
        when(approvalNodeRepository.selectById("node-1")).thenReturn(timeoutNode);
        when(notificationRepository.selectCount(any())).thenReturn(0L); // 没有发送过提醒
        when(objectMapper.readValue(anyString(), any(com.fasterxml.jackson.core.type.TypeReference.class)))
                .thenReturn(Arrays.asList("user-1"));
        when(userRepository.selectById("user-1")).thenReturn(testUser);
        when(notificationRepository.insert(any(Notification.class))).thenReturn(1);

        // 执行测试
        assertDoesNotThrow(() -> notificationService.processTimeoutApprovalNotifications());

        // 验证结果
        verify(approvalInstanceRepository).selectList(any());
        verify(approvalNodeRepository).selectById("node-1");
    }

    @Test
    void testCleanExpiredNotifications() {
        // Mock 依赖
        when(notificationRepository.deleteExpiredNotifications(any(LocalDateTime.class))).thenReturn(10);

        // 执行测试
        Long count = notificationService.cleanExpiredNotifications(30);

        // 验证结果
        assertEquals(10L, count);
        verify(notificationRepository).deleteExpiredNotifications(any(LocalDateTime.class));
    }

    @Test
    void testGetNotificationDetail() {
        // Mock 依赖
        when(notificationRepository.selectById("notification-1")).thenReturn(testNotification);

        // 执行测试
        NotificationDTO result = notificationService.getNotificationDetail("notification-1", "user-1");

        // 验证结果
        assertNotNull(result);
        assertEquals("notification-1", result.getId());
        assertEquals("user-1", result.getRecipientId());
        assertEquals("测试通知", result.getTitle());
    }

    @Test
    void testGetNotificationDetail_NotFound() {
        // Mock 依赖
        when(notificationRepository.selectById("notification-1")).thenReturn(null);

        // 执行测试
        NotificationDTO result = notificationService.getNotificationDetail("notification-1", "user-1");

        // 验证结果
        assertNull(result);
    }

    @Test
    void testGetNotificationDetail_WrongRecipient() {
        // Mock 依赖
        when(notificationRepository.selectById("notification-1")).thenReturn(testNotification);

        // 执行测试
        NotificationDTO result = notificationService.getNotificationDetail("notification-1", "user-2");

        // 验证结果
        assertNull(result);
    }
}