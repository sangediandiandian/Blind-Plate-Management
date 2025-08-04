package com.blindplate.web.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blindplate.service.dto.NotificationDTO;
import com.blindplate.service.dto.NotificationQueryRequest;
import com.blindplate.service.dto.SendNotificationRequest;
import com.blindplate.service.service.NotificationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 通知控制器测试
 */
@WebMvcTest(NotificationController.class)
public class NotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private NotificationService notificationService;

    @Autowired
    private ObjectMapper objectMapper;

    private NotificationDTO testNotificationDTO;

    @BeforeEach
    void setUp() {
        testNotificationDTO = new NotificationDTO();
        testNotificationDTO.setId("notification-1");
        testNotificationDTO.setRecipientId("user-1");
        testNotificationDTO.setRecipientName("测试用户");
        testNotificationDTO.setType("SYSTEM_NOTICE");
        testNotificationDTO.setTypeName("系统通知");
        testNotificationDTO.setTitle("测试通知");
        testNotificationDTO.setContent("测试内容");
        testNotificationDTO.setIsRead(false);
        testNotificationDTO.setPriority("NORMAL");
        testNotificationDTO.setCreatedAt(LocalDateTime.now());
    }

    @Test
    void testSendNotification() throws Exception {
        // 准备测试数据
        SendNotificationRequest request = new SendNotificationRequest();
        request.setRecipientIds(Arrays.asList("user-1"));
        request.setType("SYSTEM_NOTICE");
        request.setTitle("测试通知");
        request.setContent("测试内容");

        // Mock 服务
        when(notificationService.sendNotification(any(SendNotificationRequest.class))).thenReturn(true);

        // 执行测试
        mockMvc.perform(post("/api/notifications/send")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    void testGetNotifications() throws Exception {
        // 准备测试数据
        NotificationQueryRequest request = new NotificationQueryRequest();
        request.setRecipientId("user-1");
        request.setPageNum(1);
        request.setPageSize(10);

        Page<NotificationDTO> page = new Page<>(1, 10);
        page.setRecords(Arrays.asList(testNotificationDTO));
        page.setTotal(1);

        // Mock 服务
        when(notificationService.getNotifications(any(NotificationQueryRequest.class))).thenReturn(page);

        // 执行测试
        mockMvc.perform(post("/api/notifications/list")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].id").value("notification-1"));
    }

    @Test
    void testGetUnreadNotifications() throws Exception {
        // Mock 服务
        when(notificationService.getUnreadNotifications("user-1"))
                .thenReturn(Arrays.asList(testNotificationDTO));

        // 执行测试
        mockMvc.perform(get("/api/notifications/unread/user-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].id").value("notification-1"))
                .andExpect(jsonPath("$.data[0].isRead").value(false));
    }

    @Test
    void testCountUnreadNotifications() throws Exception {
        // Mock 服务
        when(notificationService.countUnreadNotifications("user-1")).thenReturn(5L);

        // 执行测试
        mockMvc.perform(get("/api/notifications/unread/count/user-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").value(5));
    }

    @Test
    void testCountUnreadNotificationsByTypes() throws Exception {
        // 准备测试数据
        List<String> types = Arrays.asList("APPROVAL_PENDING", "SYSTEM_NOTICE");

        // Mock 服务
        when(notificationService.countUnreadNotificationsByTypes("user-1", types)).thenReturn(3L);

        // 执行测试
        mockMvc.perform(post("/api/notifications/unread/count/user-1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(types)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").value(3));
    }

    @Test
    void testMarkAsRead() throws Exception {
        // Mock 服务
        when(notificationService.markAsRead("notification-1", "user-1")).thenReturn(true);

        // 执行测试
        mockMvc.perform(put("/api/notifications/notification-1/read")
                .param("recipientId", "user-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    void testBatchMarkAsRead() throws Exception {
        // 准备测试数据
        Map<String, Object> request = new HashMap<>();
        request.put("ids", Arrays.asList("notification-1", "notification-2"));
        request.put("recipientId", "user-1");

        // Mock 服务
        when(notificationService.batchMarkAsRead(anyList(), eq("user-1"))).thenReturn(true);

        // 执行测试
        mockMvc.perform(put("/api/notifications/batch/read")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    void testMarkAllAsRead() throws Exception {
        // Mock 服务
        when(notificationService.markAllAsRead("user-1")).thenReturn(true);

        // 执行测试
        mockMvc.perform(put("/api/notifications/all/read/user-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    void testDeleteNotification() throws Exception {
        // Mock 服务
        when(notificationService.deleteNotification("notification-1", "user-1")).thenReturn(true);

        // 执行测试
        mockMvc.perform(delete("/api/notifications/notification-1")
                .param("recipientId", "user-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    void testGetNotificationDetail() throws Exception {
        // Mock 服务
        when(notificationService.getNotificationDetail("notification-1", "user-1"))
                .thenReturn(testNotificationDTO);

        // 执行测试
        mockMvc.perform(get("/api/notifications/notification-1")
                .param("recipientId", "user-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value("notification-1"))
                .andExpect(jsonPath("$.data.title").value("测试通知"));
    }

    @Test
    void testProcessPendingNotifications() throws Exception {
        // 执行测试
        mockMvc.perform(post("/api/notifications/process/pending"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void testProcessTimeoutApprovalNotifications() throws Exception {
        // 执行测试
        mockMvc.perform(post("/api/notifications/process/timeout"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void testCleanExpiredNotifications() throws Exception {
        // Mock 服务
        when(notificationService.cleanExpiredNotifications(30)).thenReturn(10L);

        // 执行测试
        mockMvc.perform(delete("/api/notifications/clean/expired")
                .param("retentionDays", "30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").value(10));
    }

    @Test
    void testSendNotification_ValidationError() throws Exception {
        // 准备无效的测试数据
        SendNotificationRequest request = new SendNotificationRequest();
        // 缺少必填字段

        // 执行测试
        mockMvc.perform(post("/api/notifications/send")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}