package com.blindplate.service.service;

import com.blindplate.common.exception.BusinessException;
import com.blindplate.service.dto.*;
import com.blindplate.service.entity.*;
import com.blindplate.service.repository.*;
import com.blindplate.service.service.impl.ApprovalServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 审批服务简单测试
 */
@ExtendWith(MockitoExtension.class)
class ApprovalServiceSimpleTest {

    @Mock
    private ApprovalFlowRepository approvalFlowRepository;

    @Mock
    private ApprovalNodeRepository approvalNodeRepository;

    @Mock
    private ApprovalInstanceRepository approvalInstanceRepository;

    @Mock
    private ApprovalRecordRepository approvalRecordRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private OrganizationRepository organizationRepository;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private ApprovalServiceImpl approvalService;

    private ApprovalFlow testFlow;
    private ApprovalNode testNode;
    private ApprovalInstance testInstance;

    @BeforeEach
    void setUp() {
        testFlow = new ApprovalFlow();
        testFlow.setId("flow-001");
        testFlow.setFlowName("测试审批流程");
        testFlow.setFlowType("WORK_PACKAGE");
        testFlow.setStatus("ACTIVE");

        testNode = new ApprovalNode();
        testNode.setId("node-001");
        testNode.setFlowId("flow-001");
        testNode.setNodeName("测试审批节点");
        testNode.setNodeOrder(1);
        testNode.setNodeType("APPROVAL");
        testNode.setApproverType("USER");
        testNode.setApproverConfig("[\"user-001\"]");
        testNode.setIsRequired(true);
        testNode.setTimeoutHours(24);

        testInstance = new ApprovalInstance();
        testInstance.setId("instance-001");
        testInstance.setFlowId("flow-001");
        testInstance.setBusinessId("wp-001");
        testInstance.setBusinessType("WORK_PACKAGE");
        testInstance.setApplicantId("user-002");
        testInstance.setApplicantName("测试申请人");
        testInstance.setTitle("测试审批申请");
        testInstance.setCurrentNodeId("node-001");
        testInstance.setStatus("PENDING");
        testInstance.setPriority("NORMAL");
        testInstance.setCreatedAt(LocalDateTime.now());
    }

    @Test
    void testSubmitApproval_Success() {
        // 准备测试数据
        SubmitApprovalRequest request = new SubmitApprovalRequest();
        request.setBusinessId("wp-001");
        request.setBusinessType("WORK_PACKAGE");
        request.setApplicantId("user-002");
        request.setApplicantName("测试申请人");
        request.setTitle("测试审批申请");
        request.setPriority("NORMAL");

        when(approvalInstanceRepository.selectByBusinessId("wp-001", "WORK_PACKAGE"))
                .thenReturn(null);
        when(approvalFlowRepository.selectByFlowTypeAndOrganization("WORK_PACKAGE", "default-org"))
                .thenReturn(testFlow);
        when(approvalNodeRepository.selectFirstNode("flow-001"))
                .thenReturn(testNode);
        when(approvalInstanceRepository.insert(any(ApprovalInstance.class)))
                .thenReturn(1);

        // 执行测试
        String instanceId = approvalService.submitApproval(request);

        // 验证结果
        assertNotNull(instanceId);
        verify(approvalInstanceRepository).insert(any(ApprovalInstance.class));
    }

    @Test
    void testSubmitApproval_ExistingInstance() {
        // 准备测试数据
        SubmitApprovalRequest request = new SubmitApprovalRequest();
        request.setBusinessId("wp-001");
        request.setBusinessType("WORK_PACKAGE");

        ApprovalInstance existingInstance = new ApprovalInstance();
        existingInstance.setStatus("PENDING");

        when(approvalInstanceRepository.selectByBusinessId("wp-001", "WORK_PACKAGE"))
                .thenReturn(existingInstance);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class,
                () -> approvalService.submitApproval(request));

        assertEquals("该业务对象已存在待审批的实例", exception.getMessage());
    }

    @Test
    void testProcessApproval_Approve() {
        // 准备测试数据
        ProcessApprovalRequest request = new ProcessApprovalRequest();
        request.setInstanceId("instance-001");
        request.setAction("APPROVE");
        request.setApproverId("user-001");
        request.setApproverName("测试审批人");
        request.setComments("同意");

        when(approvalInstanceRepository.selectById("instance-001"))
                .thenReturn(testInstance);
        when(approvalNodeRepository.selectById("node-001"))
                .thenReturn(testNode);
        when(approvalNodeRepository.selectNextNode("flow-001", 1))
                .thenReturn(null); // 没有下一个节点，流程结束
        when(approvalRecordRepository.insert(any(ApprovalRecord.class)))
                .thenReturn(1);
        when(approvalInstanceRepository.updateById(any(ApprovalInstance.class)))
                .thenReturn(1);

        // 执行测试
        Boolean result = approvalService.processApproval(request);

        // 验证结果
        assertTrue(result);
        verify(approvalRecordRepository).insert(any(ApprovalRecord.class));
        verify(approvalInstanceRepository).updateById(any(ApprovalInstance.class));
    }

    @Test
    void testGetPendingTasks() {
        // 准备测试数据
        List<ApprovalInstance> instances = Arrays.asList(testInstance);

        when(approvalInstanceRepository.selectPendingByApprover("user-001"))
                .thenReturn(instances);
        when(approvalNodeRepository.selectById("node-001"))
                .thenReturn(testNode);

        // 执行测试
        List<PendingTaskDTO> result = approvalService.getPendingTasks("user-001");

        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        
        PendingTaskDTO task = result.get(0);
        assertEquals("instance-001", task.getInstanceId());
        assertEquals("wp-001", task.getBusinessId());
        assertEquals("测试审批申请", task.getTitle());
    }

    @Test
    void testWithdrawApproval() {
        // 准备测试数据
        when(approvalInstanceRepository.selectById("instance-001"))
                .thenReturn(testInstance);
        when(approvalInstanceRepository.updateById(any(ApprovalInstance.class)))
                .thenReturn(1);

        // 执行测试
        Boolean result = approvalService.withdrawApproval("instance-001", "user-002");

        // 验证结果
        assertTrue(result);
        verify(approvalInstanceRepository).updateById(any(ApprovalInstance.class));
    }

    @Test
    void testCountPendingTasks() {
        // 准备测试数据
        when(approvalInstanceRepository.countPendingByApprover("user-001"))
                .thenReturn(5L);

        // 执行测试
        Long result = approvalService.countPendingTasks("user-001");

        // 验证结果
        assertEquals(5L, result);
    }

    @Test
    void testCreateApprovalFlow() {
        // 准备测试数据
        ApprovalFlowDTO flowDTO = new ApprovalFlowDTO();
        flowDTO.setFlowName("新审批流程");
        flowDTO.setFlowCode("NEW_FLOW");
        flowDTO.setFlowType("TEST");
        flowDTO.setOrganizationId("org-001");
        flowDTO.setStatus("ACTIVE");
        flowDTO.setCreatedBy("user-001");

        when(approvalFlowRepository.insert(any(ApprovalFlow.class)))
                .thenReturn(1);

        // 执行测试
        String flowId = approvalService.createApprovalFlow(flowDTO);

        // 验证结果
        assertNotNull(flowId);
        verify(approvalFlowRepository).insert(any(ApprovalFlow.class));
    }

    @Test
    void testGetApprovalFlow() {
        // 准备测试数据
        when(approvalFlowRepository.selectByFlowTypeAndOrganization("WORK_PACKAGE", "org-001"))
                .thenReturn(testFlow);
        when(approvalNodeRepository.selectByFlowId("flow-001"))
                .thenReturn(Arrays.asList(testNode));

        // 执行测试
        ApprovalFlowDTO result = approvalService.getApprovalFlow("WORK_PACKAGE", "org-001");

        // 验证结果
        assertNotNull(result);
        assertEquals("flow-001", result.getId());
        assertEquals("测试审批流程", result.getFlowName());
    }
}