package com.blindplate.service.integration;

import com.blindplate.service.dto.*;
import com.blindplate.service.entity.*;
import com.blindplate.service.repository.*;
import com.blindplate.service.service.ApprovalService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 审批服务集成测试
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ApprovalServiceIntegrationTest {

    @Autowired
    private ApprovalService approvalService;

    @Autowired
    private ApprovalFlowRepository approvalFlowRepository;

    @Autowired
    private ApprovalNodeRepository approvalNodeRepository;

    @Autowired
    private ApprovalInstanceRepository approvalInstanceRepository;

    @Autowired
    private ApprovalRecordRepository approvalRecordRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrganizationRepository organizationRepository;

    private String testFlowId;
    private String testNodeId;
    private String testUserId;
    private String testOrganizationId;

    @BeforeEach
    void setUp() {
        // 创建测试组织
        Organization organization = new Organization();
        organization.setName("测试组织");
        organization.setType("COMPANY");
        organization.setCreatedAt(LocalDateTime.now());
        organizationRepository.insert(organization);
        testOrganizationId = organization.getId();

        // 创建测试用户
        User user = new User();
        user.setUsername("testuser");
        user.setRealName("测试用户");
        user.setOrganizationId(testOrganizationId);
        user.setCreatedAt(LocalDateTime.now());
        userRepository.insert(user);
        testUserId = user.getId();

        // 创建测试审批流程
        ApprovalFlow flow = new ApprovalFlow();
        flow.setFlowName("集成测试审批流程");
        flow.setFlowCode("INTEGRATION_TEST_FLOW");
        flow.setFlowType("WORK_PACKAGE");
        flow.setOrganizationId(testOrganizationId);
        flow.setDescription("用于集成测试的审批流程");
        flow.setStatus("ACTIVE");
        flow.setCreatedBy(testUserId);
        flow.setCreatedAt(LocalDateTime.now());
        flow.setUpdatedAt(LocalDateTime.now());
        approvalFlowRepository.insert(flow);
        testFlowId = flow.getId();

        // 创建测试审批节点
        ApprovalNode node = new ApprovalNode();
        node.setFlowId(testFlowId);
        node.setNodeName("集成测试审批节点");
        node.setNodeCode("INTEGRATION_TEST_NODE");
        node.setNodeOrder(1);
        node.setNodeType("APPROVAL");
        node.setApproverType("USER");
        node.setApproverConfig("[\"" + testUserId + "\"]");
        node.setIsRequired(true);
        node.setTimeoutHours(24);
        node.setCreatedAt(LocalDateTime.now());
        node.setUpdatedAt(LocalDateTime.now());
        approvalNodeRepository.insert(node);
        testNodeId = node.getId();
    }

    @Test
    void testCompleteApprovalWorkflow() {
        // 1. 提交审批申请
        SubmitApprovalRequest submitRequest = new SubmitApprovalRequest();
        submitRequest.setBusinessId("test-business-001");
        submitRequest.setBusinessType("WORK_PACKAGE");
        submitRequest.setApplicantId(testUserId);
        submitRequest.setApplicantName("测试申请人");
        submitRequest.setTitle("集成测试审批申请");
        submitRequest.setContent("这是一个集成测试的审批申请");
        submitRequest.setPriority("HIGH");

        String instanceId = approvalService.submitApproval(submitRequest);
        assertNotNull(instanceId);

        // 2. 验证审批实例已创建
        ApprovalInstanceDTO instance = approvalService.getApprovalInstance(instanceId);
        assertNotNull(instance);
        assertEquals("集成测试审批申请", instance.getTitle());
        assertEquals("PENDING", instance.getStatus());
        assertEquals("HIGH", instance.getPriority());

        // 3. 获取待办任务
        List<PendingTaskDTO> pendingTasks = approvalService.getPendingTasks(testUserId);
        assertNotNull(pendingTasks);
        assertTrue(pendingTasks.size() > 0);
        
        PendingTaskDTO task = pendingTasks.stream()
                .filter(t -> t.getInstanceId().equals(instanceId))
                .findFirst()
                .orElse(null);
        assertNotNull(task);
        assertEquals("集成测试审批申请", task.getTitle());

        // 4. 处理审批（同意）
        ProcessApprovalRequest processRequest = new ProcessApprovalRequest();
        processRequest.setInstanceId(instanceId);
        processRequest.setAction("APPROVE");
        processRequest.setApproverId(testUserId);
        processRequest.setApproverName("测试审批人");
        processRequest.setComments("集成测试审批通过");

        Boolean processResult = approvalService.processApproval(processRequest);
        assertTrue(processResult);

        // 5. 验证审批完成
        ApprovalInstanceDTO completedInstance = approvalService.getApprovalInstance(instanceId);
        assertNotNull(completedInstance);
        assertEquals("APPROVED", completedInstance.getStatus());
        assertNotNull(completedInstance.getCompletedAt());
        assertEquals(1, completedInstance.getRecords().size());

        ApprovalRecordDTO record = completedInstance.getRecords().get(0);
        assertEquals("APPROVE", record.getAction());
        assertEquals("集成测试审批通过", record.getComments());
        assertEquals(testUserId, record.getApproverId());

        // 6. 验证待办任务已清除
        List<PendingTaskDTO> remainingTasks = approvalService.getPendingTasks(testUserId);
        boolean hasTask = remainingTasks.stream()
                .anyMatch(t -> t.getInstanceId().equals(instanceId));
        assertFalse(hasTask);
    }

    @Test
    void testApprovalRejection() {
        // 1. 提交审批申请
        SubmitApprovalRequest submitRequest = new SubmitApprovalRequest();
        submitRequest.setBusinessId("test-business-002");
        submitRequest.setBusinessType("WORK_PACKAGE");
        submitRequest.setApplicantId(testUserId);
        submitRequest.setApplicantName("测试申请人");
        submitRequest.setTitle("将被驳回的审批申请");
        submitRequest.setContent("这个申请将被驳回");
        submitRequest.setPriority("NORMAL");

        String instanceId = approvalService.submitApproval(submitRequest);
        assertNotNull(instanceId);

        // 2. 处理审批（驳回）
        ProcessApprovalRequest processRequest = new ProcessApprovalRequest();
        processRequest.setInstanceId(instanceId);
        processRequest.setAction("REJECT");
        processRequest.setApproverId(testUserId);
        processRequest.setApproverName("测试审批人");
        processRequest.setComments("不符合要求，驳回");

        Boolean processResult = approvalService.processApproval(processRequest);
        assertTrue(processResult);

        // 3. 验证审批被驳回
        ApprovalInstanceDTO rejectedInstance = approvalService.getApprovalInstance(instanceId);
        assertNotNull(rejectedInstance);
        assertEquals("REJECTED", rejectedInstance.getStatus());
        assertNotNull(rejectedInstance.getCompletedAt());
        assertEquals(1, rejectedInstance.getRecords().size());

        ApprovalRecordDTO record = rejectedInstance.getRecords().get(0);
        assertEquals("REJECT", record.getAction());
        assertEquals("不符合要求，驳回", record.getComments());
    }

    @Test
    void testApprovalWithdrawal() {
        // 1. 提交审批申请
        SubmitApprovalRequest submitRequest = new SubmitApprovalRequest();
        submitRequest.setBusinessId("test-business-003");
        submitRequest.setBusinessType("WORK_PACKAGE");
        submitRequest.setApplicantId(testUserId);
        submitRequest.setApplicantName("测试申请人");
        submitRequest.setTitle("将被撤回的审批申请");
        submitRequest.setContent("这个申请将被撤回");
        submitRequest.setPriority("LOW");

        String instanceId = approvalService.submitApproval(submitRequest);
        assertNotNull(instanceId);

        // 2. 撤回审批
        Boolean withdrawResult = approvalService.withdrawApproval(instanceId, testUserId);
        assertTrue(withdrawResult);

        // 3. 验证审批被撤回
        ApprovalInstanceDTO withdrawnInstance = approvalService.getApprovalInstance(instanceId);
        assertNotNull(withdrawnInstance);
        assertEquals("CANCELLED", withdrawnInstance.getStatus());
        assertNotNull(withdrawnInstance.getCompletedAt());
    }

    @Test
    void testApprovalFlowManagement() {
        // 1. 创建新的审批流程
        ApprovalFlowDTO flowDTO = new ApprovalFlowDTO();
        flowDTO.setFlowName("动态创建的审批流程");
        flowDTO.setFlowCode("DYNAMIC_FLOW");
        flowDTO.setFlowType("PLAN_CHANGE");
        flowDTO.setOrganizationId(testOrganizationId);
        flowDTO.setDescription("通过API动态创建的审批流程");
        flowDTO.setStatus("ACTIVE");
        flowDTO.setCreatedBy(testUserId);

        // 创建审批节点
        ApprovalNodeDTO nodeDTO = new ApprovalNodeDTO();
        nodeDTO.setNodeName("动态审批节点");
        nodeDTO.setNodeCode("DYNAMIC_NODE");
        nodeDTO.setNodeOrder(1);
        nodeDTO.setNodeType("APPROVAL");
        nodeDTO.setApproverType("USER");
        nodeDTO.setApproverConfig("[\"" + testUserId + "\"]");
        nodeDTO.setIsRequired(true);
        nodeDTO.setTimeoutHours(48);

        flowDTO.setNodes(Arrays.asList(nodeDTO));

        String newFlowId = approvalService.createApprovalFlow(flowDTO);
        assertNotNull(newFlowId);

        // 2. 获取审批流程
        ApprovalFlowDTO createdFlow = approvalService.getApprovalFlow("PLAN_CHANGE", testOrganizationId);
        assertNotNull(createdFlow);
        assertEquals("动态创建的审批流程", createdFlow.getFlowName());
        assertEquals("PLAN_CHANGE", createdFlow.getFlowType());
        assertEquals(1, createdFlow.getNodes().size());

        // 3. 更新审批流程
        createdFlow.setFlowName("更新后的审批流程");
        createdFlow.setDescription("更新后的描述");
        createdFlow.setUpdatedBy(testUserId);

        Boolean updateResult = approvalService.updateApprovalFlow(createdFlow);
        assertTrue(updateResult);

        // 4. 验证更新结果
        ApprovalFlowDTO updatedFlow = approvalService.getApprovalFlow("PLAN_CHANGE", testOrganizationId);
        assertNotNull(updatedFlow);
        assertEquals("更新后的审批流程", updatedFlow.getFlowName());
        assertEquals("更新后的描述", updatedFlow.getDescription());

        // 5. 获取组织的所有审批流程
        List<ApprovalFlowDTO> flows = approvalService.getApprovalFlows(testOrganizationId);
        assertNotNull(flows);
        assertTrue(flows.size() >= 2); // 至少包含setUp中创建的和这里创建的

        // 6. 删除审批流程
        Boolean deleteResult = approvalService.deleteApprovalFlow(newFlowId);
        assertTrue(deleteResult);

        // 7. 验证删除结果
        ApprovalFlowDTO deletedFlow = approvalService.getApprovalFlow("PLAN_CHANGE", testOrganizationId);
        assertNull(deletedFlow);
    }

    @Test
    void testGetApprovalsByApplicant() {
        // 1. 创建多个审批申请
        for (int i = 1; i <= 3; i++) {
            SubmitApprovalRequest request = new SubmitApprovalRequest();
            request.setBusinessId("test-business-" + (100 + i));
            request.setBusinessType("WORK_PACKAGE");
            request.setApplicantId(testUserId);
            request.setApplicantName("测试申请人");
            request.setTitle("申请 " + i);
            request.setContent("申请内容 " + i);
            request.setPriority("NORMAL");

            approvalService.submitApproval(request);
        }

        // 2. 获取申请人的所有审批
        List<ApprovalInstanceDTO> approvals = approvalService.getApprovalsByApplicant(testUserId);
        assertNotNull(approvals);
        assertTrue(approvals.size() >= 3);

        // 3. 验证申请信息
        long pendingCount = approvals.stream()
                .filter(a -> "PENDING".equals(a.getStatus()))
                .count();
        assertTrue(pendingCount >= 3);
    }

    @Test
    void testCountPendingTasks() {
        // 1. 获取初始待办数量
        Long initialCount = approvalService.countPendingTasks(testUserId);
        assertNotNull(initialCount);

        // 2. 创建新的审批申请
        SubmitApprovalRequest request = new SubmitApprovalRequest();
        request.setBusinessId("test-business-count");
        request.setBusinessType("WORK_PACKAGE");
        request.setApplicantId("other-user");
        request.setApplicantName("其他申请人");
        request.setTitle("计数测试申请");
        request.setContent("用于测试待办计数");
        request.setPriority("NORMAL");

        approvalService.submitApproval(request);

        // 3. 验证待办数量增加
        Long newCount = approvalService.countPendingTasks(testUserId);
        assertNotNull(newCount);
        assertEquals(initialCount + 1, newCount.longValue());
    }

    @Test
    void testApprovalNotification() {
        // 1. 提交审批申请
        SubmitApprovalRequest request = new SubmitApprovalRequest();
        request.setBusinessId("test-notification");
        request.setBusinessType("WORK_PACKAGE");
        request.setApplicantId(testUserId);
        request.setApplicantName("测试申请人");
        request.setTitle("通知测试申请");
        request.setContent("用于测试通知功能");
        request.setPriority("URGENT");

        String instanceId = approvalService.submitApproval(request);
        assertNotNull(instanceId);

        // 2. 手动发送通知（测试通知功能不抛异常）
        assertDoesNotThrow(() -> {
            approvalService.sendApprovalNotification(instanceId);
        });

        // 3. 验证实例状态正常
        ApprovalInstanceDTO instance = approvalService.getApprovalInstance(instanceId);
        assertNotNull(instance);
        assertEquals("PENDING", instance.getStatus());
    }
}