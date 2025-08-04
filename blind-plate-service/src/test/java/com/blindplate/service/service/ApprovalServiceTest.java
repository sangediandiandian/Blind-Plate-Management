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
 * 审批服务测试
 */
@ExtendWith(MockitoExtension.class)
class ApprovalServiceTest {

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
    private ApprovalRecord testRecord;
    private User testUser;
    private Organization testOrganization;

    @BeforeEach
    void setUp() {
        // 初始化测试数据
        testFlow = new ApprovalFlow();
        testFlow.setId("flow-001");
        testFlow.setFlowName("工作包审批流程");
        testFlow.setFlowCode("WORK_PACKAGE_APPROVAL");
        testFlow.setFlowType("WORK_PACKAGE");
        testFlow.setOrganizationId("org-001");
        testFlow.setStatus("ACTIVE");
        testFlow.setCreatedAt(LocalDateTime.now());

        testNode = new ApprovalNode();
        testNode.setId("node-001");
        testNode.setFlowId("flow-001");
        testNode.setNodeName("部门审批");
        testNode.setNodeCode("DEPT_APPROVAL");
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
        testInstance.setApplicantName("张三");
        testInstance.setTitle("工作包审批申请");
        testInstance.setContent("请审批工作包");
        testInstance.setCurrentNodeId("node-001");
        testInstance.setStatus("PENDING");
        testInstance.setPriority("NORMAL");
        testInstance.setCreatedAt(LocalDateTime.now());

        testRecord = new ApprovalRecord();
        testRecord.setId("record-001");
        testRecord.setInstanceId("instance-001");
        testRecord.setNodeId("node-001");
        testRecord.setApproverId("user-001");
        testRecord.setApproverName("李四");
        testRecord.setAction("APPROVE");
        testRecord.setComments("同意");
        testRecord.setApprovalTime(LocalDateTime.now());
        testRecord.setIsTimeout(false);

        testUser = new User();
        testUser.setId("user-001");
        testUser.setUsername("lisi");
        testUser.setRealName("李四");

        testOrganization = new Organization();
        testOrganization.setId("org-001");
        testOrganization.setName("测试组织");
    }

    @Test
    void testSubmitApproval_Success() {
        // 准备测试数据
        SubmitApprovalRequest request = new SubmitApprovalRequest();
        request.setBusinessId("wp-001");
        request.setBusinessType("WORK_PACKAGE");
        request.setApplicantId("user-002");
        request.setApplicantName("张三");
        request.setTitle("工作包审批申请");
        request.setContent("请审批工作包");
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
    void testSubmitApproval_NoFlow() {
        // 准备测试数据
        SubmitApprovalRequest request = new SubmitApprovalRequest();
        request.setBusinessId("wp-001");
        request.setBusinessType("WORK_PACKAGE");

        when(approvalInstanceRepository.selectByBusinessId("wp-001", "WORK_PACKAGE"))
                .thenReturn(null);
        when(approvalFlowRepository.selectByFlowTypeAndOrganization("WORK_PACKAGE", "default-org"))
                .thenReturn(null);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class,
                () -> approvalService.submitApproval(request));

        assertEquals("未找到对应的审批流程配置", exception.getMessage());
    }

    @Test
    void testProcessApproval_Approve_Success() {
        // 准备测试数据
        ProcessApprovalRequest request = new ProcessApprovalRequest();
        request.setInstanceId("instance-001");
        request.setAction("APPROVE");
        request.setApproverId("user-001");
        request.setApproverName("李四");
        request.setComments("同意");

        ApprovalNode nextNode = new ApprovalNode();
        nextNode.setId("node-002");
        nextNode.setNodeType("APPROVAL");

        when(approvalInstanceRepository.selectById("instance-001"))
                .thenReturn(testInstance);
        when(approvalNodeRepository.selectById("node-001"))
                .thenReturn(testNode);
        when(approvalNodeRepository.selectNextNode("flow-001", 1))
                .thenReturn(nextNode);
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
    void testProcessApproval_Approve_EndFlow() {
        // 准备测试数据
        ProcessApprovalRequest request = new ProcessApprovalRequest();
        request.setInstanceId("instance-001");
        request.setAction("APPROVE");
        request.setApproverId("user-001");
        request.setApproverName("李四");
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
        verify(approvalInstanceRepository).updateById(argThat(instance -> 
                "APPROVED".equals(instance.getStatus()) && instance.getCompletedAt() != null));
    }

    @Test
    void testProcessApproval_Reject() {
        // 准备测试数据
        ProcessApprovalRequest request = new ProcessApprovalRequest();
        request.setInstanceId("instance-001");
        request.setAction("REJECT");
        request.setApproverId("user-001");
        request.setApproverName("李四");
        request.setComments("不同意");

        when(approvalInstanceRepository.selectById("instance-001"))
                .thenReturn(testInstance);
        when(approvalNodeRepository.selectById("node-001"))
                .thenReturn(testNode);
        when(approvalRecordRepository.insert(any(ApprovalRecord.class)))
                .thenReturn(1);
        when(approvalInstanceRepository.updateById(any(ApprovalInstance.class)))
                .thenReturn(1);

        // 执行测试
        Boolean result = approvalService.processApproval(request);

        // 验证结果
        assertTrue(result);
        verify(approvalInstanceRepository).updateById(argThat(instance -> 
                "REJECTED".equals(instance.getStatus()) && instance.getCompletedAt() != null));
    }

    @Test
    void testProcessApproval_InstanceNotFound() {
        // 准备测试数据
        ProcessApprovalRequest request = new ProcessApprovalRequest();
        request.setInstanceId("instance-999");
        request.setAction("APPROVE");

        when(approvalInstanceRepository.selectById("instance-999"))
                .thenReturn(null);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class,
                () -> approvalService.processApproval(request));

        assertEquals("审批实例不存在", exception.getMessage());
    }

    @Test
    void testProcessApproval_InvalidStatus() {
        // 准备测试数据
        ProcessApprovalRequest request = new ProcessApprovalRequest();
        request.setInstanceId("instance-001");
        request.setAction("APPROVE");

        testInstance.setStatus("APPROVED");

        when(approvalInstanceRepository.selectById("instance-001"))
                .thenReturn(testInstance);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class,
                () -> approvalService.processApproval(request));

        assertEquals("审批实例状态错误，无法处理", exception.getMessage());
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
        assertEquals("WORK_PACKAGE", task.getBusinessType());
        assertEquals("工作包审批申请", task.getTitle());
        assertEquals("张三", task.getApplicantName());
        assertEquals("部门审批", task.getCurrentNodeName());
    }

    @Test
    void testGetApprovalInstance() {
        // 准备测试数据
        List<ApprovalRecord> records = Arrays.asList(testRecord);

        when(approvalInstanceRepository.selectById("instance-001"))
                .thenReturn(testInstance);
        when(approvalFlowRepository.selectById("flow-001"))
                .thenReturn(testFlow);
        when(approvalNodeRepository.selectById("node-001"))
                .thenReturn(testNode);
        when(approvalRecordRepository.selectByInstanceId("instance-001"))
                .thenReturn(records);

        // 执行测试
        ApprovalInstanceDTO result = approvalService.getApprovalInstance("instance-001");

        // 验证结果
        assertNotNull(result);
        assertEquals("instance-001", result.getId());
        assertEquals("工作包审批流程", result.getFlowName());
        assertEquals("wp-001", result.getBusinessId());
        assertEquals("WORK_PACKAGE", result.getBusinessType());
        assertEquals("张三", result.getApplicantName());
        assertEquals("工作包审批申请", result.getTitle());
        assertEquals("部门审批", result.getCurrentNodeName());
        assertEquals("PENDING", result.getStatus());
        assertEquals(1, result.getRecords().size());
    }

    @Test
    void testGetApprovalsByApplicant() {
        // 准备测试数据
        List<ApprovalInstance> instances = Arrays.asList(testInstance);

        when(approvalInstanceRepository.selectByApplicant("user-002"))
                .thenReturn(instances);
        when(approvalFlowRepository.selectById("flow-001"))
                .thenReturn(testFlow);
        when(approvalNodeRepository.selectById("node-001"))
                .thenReturn(testNode);
        when(approvalRecordRepository.selectByInstanceId("instance-001"))
                .thenReturn(Arrays.asList());

        // 执行测试
        List<ApprovalInstanceDTO> result = approvalService.getApprovalsByApplicant("user-002");

        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("instance-001", result.get(0).getId());
    }

    @Test
    void testWithdrawApproval_Success() {
        // 准备测试数据
        when(approvalInstanceRepository.selectById("instance-001"))
                .thenReturn(testInstance);
        when(approvalInstanceRepository.updateById(any(ApprovalInstance.class)))
                .thenReturn(1);

        // 执行测试
        Boolean result = approvalService.withdrawApproval("instance-001", "user-002");

        // 验证结果
        assertTrue(result);
        verify(approvalInstanceRepository).updateById(argThat(instance -> 
                "CANCELLED".equals(instance.getStatus()) && instance.getCompletedAt() != null));
    }

    @Test
    void testWithdrawApproval_NotApplicant() {
        // 准备测试数据
        when(approvalInstanceRepository.selectById("instance-001"))
                .thenReturn(testInstance);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class,
                () -> approvalService.withdrawApproval("instance-001", "user-999"));

        assertEquals("只有申请人可以撤回审批", exception.getMessage());
    }

    @Test
    void testWithdrawApproval_InvalidStatus() {
        // 准备测试数据
        testInstance.setStatus("APPROVED");
        when(approvalInstanceRepository.selectById("instance-001"))
                .thenReturn(testInstance);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class,
                () -> approvalService.withdrawApproval("instance-001", "user-002"));

        assertEquals("只有待审批状态的实例可以撤回", exception.getMessage());
    }

    @Test
    void testCreateApprovalFlow() {
        // 准备测试数据
        ApprovalFlowDTO flowDTO = new ApprovalFlowDTO();
        flowDTO.setFlowName("测试审批流程");
        flowDTO.setFlowCode("TEST_FLOW");
        flowDTO.setFlowType("TEST");
        flowDTO.setOrganizationId("org-001");
        flowDTO.setDescription("测试流程");
        flowDTO.setStatus("ACTIVE");
        flowDTO.setCreatedBy("user-001");

        ApprovalNodeDTO nodeDTO = new ApprovalNodeDTO();
        nodeDTO.setNodeName("测试节点");
        nodeDTO.setNodeCode("TEST_NODE");
        nodeDTO.setNodeOrder(1);
        nodeDTO.setNodeType("APPROVAL");
        nodeDTO.setApproverType("USER");
        nodeDTO.setApproverConfig("[\"user-001\"]");
        nodeDTO.setIsRequired(true);
        nodeDTO.setTimeoutHours(24);

        flowDTO.setNodes(Arrays.asList(nodeDTO));

        when(approvalFlowRepository.insert(any(ApprovalFlow.class)))
                .thenReturn(1);
        when(approvalNodeRepository.insert(any(ApprovalNode.class)))
                .thenReturn(1);

        // 执行测试
        String flowId = approvalService.createApprovalFlow(flowDTO);

        // 验证结果
        assertNotNull(flowId);
        verify(approvalFlowRepository).insert(any(ApprovalFlow.class));
        verify(approvalNodeRepository).insert(any(ApprovalNode.class));
    }

    @Test
    void testUpdateApprovalFlow() {
        // 准备测试数据
        ApprovalFlowDTO flowDTO = new ApprovalFlowDTO();
        flowDTO.setId("flow-001");
        flowDTO.setFlowName("更新的审批流程");
        flowDTO.setFlowCode("UPDATED_FLOW");
        flowDTO.setFlowType("UPDATED");
        flowDTO.setDescription("更新的流程");
        flowDTO.setStatus("ACTIVE");
        flowDTO.setUpdatedBy("user-001");

        when(approvalFlowRepository.selectById("flow-001"))
                .thenReturn(testFlow);
        when(approvalFlowRepository.updateById(any(ApprovalFlow.class)))
                .thenReturn(1);

        // 执行测试
        Boolean result = approvalService.updateApprovalFlow(flowDTO);

        // 验证结果
        assertTrue(result);
        verify(approvalFlowRepository).updateById(any(ApprovalFlow.class));
    }

    @Test
    void testDeleteApprovalFlow_Success() {
        // 准备测试数据
        when(approvalInstanceRepository.selectCount(any()))
                .thenReturn(0L);
        when(approvalFlowRepository.deleteById("flow-001"))
                .thenReturn(1);
        when(approvalNodeRepository.delete(any()))
                .thenReturn(1);

        // 执行测试
        Boolean result = approvalService.deleteApprovalFlow("flow-001");

        // 验证结果
        assertTrue(result);
        verify(approvalFlowRepository).deleteById("flow-001");
        verify(approvalNodeRepository).delete(any());
    }

    @Test
    void testDeleteApprovalFlow_InUse() {
        // 准备测试数据
        when(approvalInstanceRepository.selectCount(any()))
                .thenReturn(1L);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class,
                () -> approvalService.deleteApprovalFlow("flow-001"));

        assertEquals("该审批流程正在使用中，无法删除", exception.getMessage());
    }

    @Test
    void testGetApprovalFlows() {
        // 准备测试数据
        List<ApprovalFlow> flows = Arrays.asList(testFlow);

        when(approvalFlowRepository.selectByOrganizationId("org-001"))
                .thenReturn(flows);
        when(organizationRepository.selectById("org-001"))
                .thenReturn(testOrganization);
        when(userRepository.selectById(any()))
                .thenReturn(testUser);
        when(approvalNodeRepository.selectByFlowId("flow-001"))
                .thenReturn(Arrays.asList(testNode));

        // 执行测试
        List<ApprovalFlowDTO> result = approvalService.getApprovalFlows("org-001");

        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        
        ApprovalFlowDTO flowDTO = result.get(0);
        assertEquals("flow-001", flowDTO.getId());
        assertEquals("工作包审批流程", flowDTO.getFlowName());
        assertEquals("测试组织", flowDTO.getOrganizationName());
        assertEquals(1, flowDTO.getNodes().size());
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
    void testGetApprovalFlow() {
        // 准备测试数据
        when(approvalFlowRepository.selectByFlowTypeAndOrganization("WORK_PACKAGE", "org-001"))
                .thenReturn(testFlow);
        when(organizationRepository.selectById("org-001"))
                .thenReturn(testOrganization);
        when(userRepository.selectById(any()))
                .thenReturn(testUser);
        when(approvalNodeRepository.selectByFlowId("flow-001"))
                .thenReturn(Arrays.asList(testNode));

        // 执行测试
        ApprovalFlowDTO result = approvalService.getApprovalFlow("WORK_PACKAGE", "org-001");

        // 验证结果
        assertNotNull(result);
        assertEquals("flow-001", result.getId());
        assertEquals("工作包审批流程", result.getFlowName());
        assertEquals("WORK_PACKAGE", result.getFlowType());
    }
}