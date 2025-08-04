package com.blindplate.service.service;

import com.blindplate.service.service.impl.OperationControlServiceImpl;
import com.blindplate.service.dto.*;
import com.blindplate.service.entity.*;
import com.blindplate.service.repository.*;
import com.blindplate.common.response.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 人员指派服务测试
 */
@ExtendWith(MockitoExtension.class)
class PersonnelAssignmentServiceTest {

    @Mock
    private WorkGroupRepository workGroupRepository;

    @Mock
    private WorkGroupMemberRepository workGroupMemberRepository;

    @Mock
    private PersonnelAssignmentRepository personnelAssignmentRepository;

    @Mock
    private PersonnelQualificationRepository personnelQualificationRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private BlindPlatePlanRepository blindPlatePlanRepository;

    @Mock
    private WorkPackageRepository workPackageRepository;

    @InjectMocks
    private OperationControlServiceImpl operationControlService;

    private User testUser;
    private WorkGroup testWorkGroup;
    private BlindPlatePlan testPlan;
    private WorkPackage testWorkPackage;

    @BeforeEach
    void setUp() {
        // 初始化测试数据
        testUser = new User();
        testUser.setId("user-001");
        testUser.setRealName("张三");
        testUser.setEmployeeNo("EMP001");
        testUser.setDepartment("机械部");
        testUser.setPosition("高级工程师");

        testWorkGroup = new WorkGroup();
        testWorkGroup.setId("group-001");
        testWorkGroup.setName("机械维修组");
        testWorkGroup.setCode("MECH001");
        testWorkGroup.setType("CONSTRUCTION");
        testWorkGroup.setOrganizationId("org-001");
        testWorkGroup.setLeaderId("user-001");
        testWorkGroup.setSpecialty("MECHANICAL");
        testWorkGroup.setStatus(1);

        testPlan = new BlindPlatePlan();
        testPlan.setId("plan-001");
        testPlan.setPlanNo("BP001");
        testPlan.setBlindPointName("法兰副001");
        testPlan.setWorkPackageId("package-001");

        testWorkPackage = new WorkPackage();
        testWorkPackage.setId("package-001");
        testWorkPackage.setName("检修工作包001");
    }

    @Test
    void testCreateWorkGroup_Success() {
        // 准备测试数据
        CreateWorkGroupRequest request = new CreateWorkGroupRequest();
        request.setName("测试工作组");
        request.setCode("TEST001");
        request.setType("CONSTRUCTION");
        request.setOrganizationId("org-001");
        request.setLeaderId("user-001");
        request.setSpecialty("MECHANICAL");
        request.setMemberUserIds(Arrays.asList("user-002", "user-003"));

        // Mock 依赖
        when(workGroupRepository.existsByCode("TEST001", null)).thenReturn(false);
        when(userRepository.selectById("user-001")).thenReturn(testUser);
        when(workGroupRepository.insert(any(WorkGroup.class))).thenReturn(1);
        when(workGroupMemberRepository.insert(any(WorkGroupMember.class))).thenReturn(1);
        when(workGroupMemberRepository.batchInsert(anyList())).thenReturn(2);
        when(workGroupRepository.selectById(anyString())).thenReturn(testWorkGroup);
        when(workGroupMemberRepository.findByWorkGroupId(anyString())).thenReturn(Collections.emptyList());

        // 执行测试
        Result<WorkGroupDTO> result = operationControlService.createWorkGroup(request);

        // 验证结果
        assertTrue(result.isSuccess());
        assertNotNull(result.getData());

        // 验证方法调用
        verify(workGroupRepository).existsByCode("TEST001", null);
        verify(userRepository).selectById("user-001");
        verify(workGroupRepository).insert(any(WorkGroup.class));
        verify(workGroupMemberRepository).insert(any(WorkGroupMember.class));
    }

    @Test
    void testCreateWorkGroup_DuplicateCode() {
        // 准备测试数据
        CreateWorkGroupRequest request = new CreateWorkGroupRequest();
        request.setName("测试工作组");
        request.setCode("TEST001");
        request.setType("CONSTRUCTION");
        request.setOrganizationId("org-001");
        request.setLeaderId("user-001");

        // Mock 依赖
        when(workGroupRepository.existsByCode("TEST001", null)).thenReturn(true);

        // 执行测试
        Result<WorkGroupDTO> result = operationControlService.createWorkGroup(request);

        // 验证结果
        assertFalse(result.isSuccess());
        assertEquals("工作组编码已存在", result.getMessage());
    }

    @Test
    void testCreateWorkGroup_InvalidLeader() {
        // 准备测试数据
        CreateWorkGroupRequest request = new CreateWorkGroupRequest();
        request.setName("测试工作组");
        request.setCode("TEST001");
        request.setType("CONSTRUCTION");
        request.setOrganizationId("org-001");
        request.setLeaderId("invalid-user");

        // Mock 依赖
        when(workGroupRepository.existsByCode("TEST001", null)).thenReturn(false);
        when(userRepository.selectById("invalid-user")).thenReturn(null);

        // 执行测试
        Result<WorkGroupDTO> result = operationControlService.createWorkGroup(request);

        // 验证结果
        assertFalse(result.isSuccess());
        assertEquals("指定的组长用户不存在", result.getMessage());
    }

    @Test
    void testAssignPersonnel_Success() {
        // 准备测试数据
        PersonnelAssignmentRequest request = new PersonnelAssignmentRequest();
        request.setBlindPlatePlanIds(Arrays.asList("plan-001"));
        
        PersonnelAssignmentRequest.AssignmentInfo assignmentInfo = new PersonnelAssignmentRequest.AssignmentInfo();
        assignmentInfo.setAssignedUserId("user-001");
        assignmentInfo.setAssignmentType("CONSTRUCTOR");
        assignmentInfo.setAssignmentRole("PRIMARY");
        assignmentInfo.setStartTime(LocalDateTime.now());
        assignmentInfo.setEndTime(LocalDateTime.now().plusHours(8));
        
        request.setAssignments(Arrays.asList(assignmentInfo));

        // Mock 依赖
        when(userRepository.selectById("user-001")).thenReturn(testUser);
        when(personnelAssignmentRepository.existsByBlindPlatePlanIdAndAssignedUserIdAndAssignmentType(
                "plan-001", "user-001", "CONSTRUCTOR")).thenReturn(false);
        when(personnelQualificationRepository.hasValidQualification(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(true);
        when(personnelAssignmentRepository.batchInsert(anyList())).thenReturn(1);
        when(blindPlatePlanRepository.selectById("plan-001")).thenReturn(testPlan);
        when(workPackageRepository.selectById(anyString())).thenReturn(testWorkPackage);

        // 执行测试
        Result<List<PersonnelAssignmentDTO>> result = operationControlService.assignPersonnel(request);

        // 验证结果
        assertTrue(result.isSuccess());
        assertNotNull(result.getData());
        assertFalse(result.getData().isEmpty());

        // 验证方法调用
        verify(userRepository).selectById("user-001");
        verify(personnelAssignmentRepository).batchInsert(anyList());
    }

    @Test
    void testAssignPersonnel_UserNotFound() {
        // 准备测试数据
        PersonnelAssignmentRequest request = new PersonnelAssignmentRequest();
        request.setBlindPlatePlanIds(Arrays.asList("plan-001"));
        
        PersonnelAssignmentRequest.AssignmentInfo assignmentInfo = new PersonnelAssignmentRequest.AssignmentInfo();
        assignmentInfo.setAssignedUserId("invalid-user");
        assignmentInfo.setAssignmentType("CONSTRUCTOR");
        
        request.setAssignments(Arrays.asList(assignmentInfo));

        // Mock 依赖
        when(userRepository.selectById("invalid-user")).thenReturn(null);

        // 执行测试
        Result<List<PersonnelAssignmentDTO>> result = operationControlService.assignPersonnel(request);

        // 验证结果
        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().contains("指派用户不存在"));
    }

    @Test
    void testAssignPersonnel_WithWorkPackage() {
        // 准备测试数据
        PersonnelAssignmentRequest request = new PersonnelAssignmentRequest();
        request.setWorkPackageId("package-001");
        
        PersonnelAssignmentRequest.AssignmentInfo assignmentInfo = new PersonnelAssignmentRequest.AssignmentInfo();
        assignmentInfo.setAssignedUserId("user-001");
        assignmentInfo.setAssignmentType("INSPECTOR");
        
        request.setAssignments(Arrays.asList(assignmentInfo));

        // Mock 依赖
        when(blindPlatePlanRepository.findByWorkPackageId("package-001")).thenReturn(Arrays.asList(testPlan));
        when(userRepository.selectById("user-001")).thenReturn(testUser);
        when(personnelAssignmentRepository.existsByBlindPlatePlanIdAndAssignedUserIdAndAssignmentType(
                anyString(), anyString(), anyString())).thenReturn(false);
        when(personnelAssignmentRepository.batchInsert(anyList())).thenReturn(1);
        when(blindPlatePlanRepository.selectById(anyString())).thenReturn(testPlan);
        when(workPackageRepository.selectById("package-001")).thenReturn(testWorkPackage);

        // 执行测试
        Result<List<PersonnelAssignmentDTO>> result = operationControlService.assignPersonnel(request);

        // 验证结果
        assertTrue(result.isSuccess());
        assertNotNull(result.getData());

        // 验证方法调用
        verify(blindPlatePlanRepository).findByWorkPackageId("package-001");
    }

    @Test
    void testGetPersonnelAssignmentsByPlan_Success() {
        // 准备测试数据
        PersonnelAssignment assignment = new PersonnelAssignment();
        assignment.setId("assignment-001");
        assignment.setBlindPlatePlanId("plan-001");
        assignment.setAssignedUserId("user-001");
        assignment.setAssignmentType("CONSTRUCTOR");
        assignment.setStatus("ASSIGNED");

        // Mock 依赖
        when(personnelAssignmentRepository.findByBlindPlatePlanId("plan-001"))
                .thenReturn(Arrays.asList(assignment));
        when(blindPlatePlanRepository.selectById("plan-001")).thenReturn(testPlan);
        when(userRepository.selectById("user-001")).thenReturn(testUser);

        // 执行测试
        Result<List<PersonnelAssignmentDTO>> result = operationControlService.getPersonnelAssignmentsByPlan("plan-001");

        // 验证结果
        assertTrue(result.isSuccess());
        assertNotNull(result.getData());
        assertEquals(1, result.getData().size());

        PersonnelAssignmentDTO dto = result.getData().get(0);
        assertEquals("assignment-001", dto.getId());
        assertEquals("plan-001", dto.getBlindPlatePlanId());
        assertEquals("user-001", dto.getAssignedUserId());
    }

    @Test
    void testCancelPersonnelAssignment_Success() {
        // 准备测试数据
        PersonnelAssignment assignment = new PersonnelAssignment();
        assignment.setId("assignment-001");
        assignment.setStatus("ASSIGNED");

        // Mock 依赖
        when(personnelAssignmentRepository.selectById("assignment-001")).thenReturn(assignment);
        when(personnelAssignmentRepository.deleteById("assignment-001")).thenReturn(1);

        // 执行测试
        Result<Void> result = operationControlService.cancelPersonnelAssignment("assignment-001");

        // 验证结果
        assertTrue(result.isSuccess());

        // 验证方法调用
        verify(personnelAssignmentRepository).deleteById("assignment-001");
    }

    @Test
    void testCancelPersonnelAssignment_CompletedAssignment() {
        // 准备测试数据
        PersonnelAssignment assignment = new PersonnelAssignment();
        assignment.setId("assignment-001");
        assignment.setStatus("COMPLETED");

        // Mock 依赖
        when(personnelAssignmentRepository.selectById("assignment-001")).thenReturn(assignment);

        // 执行测试
        Result<Void> result = operationControlService.cancelPersonnelAssignment("assignment-001");

        // 验证结果
        assertFalse(result.isSuccess());
        assertEquals("已完成的指派无法取消", result.getMessage());
    }

    @Test
    void testAcceptPersonnelAssignment_Success() {
        // 准备测试数据
        PersonnelAssignment assignment = new PersonnelAssignment();
        assignment.setId("assignment-001");
        assignment.setStatus("ASSIGNED");

        // Mock 依赖
        when(personnelAssignmentRepository.selectById("assignment-001")).thenReturn(assignment);
        when(personnelAssignmentRepository.updateById(any(PersonnelAssignment.class))).thenReturn(1);

        // 执行测试
        Result<Void> result = operationControlService.acceptPersonnelAssignment("assignment-001");

        // 验证结果
        assertTrue(result.isSuccess());

        // 验证方法调用
        verify(personnelAssignmentRepository).updateById(any(PersonnelAssignment.class));
    }

    @Test
    void testValidatePersonnelQualification_Success() {
        // Mock 依赖
        when(personnelQualificationRepository.hasValidQualification(
                "user-001", "SAFETY_CERTIFICATE", "MECHANICAL", "BLIND_PLATE"))
                .thenReturn(true);

        // 执行测试
        Result<Boolean> result = operationControlService.validatePersonnelQualification(
                "user-001", "SAFETY_CERTIFICATE", "MECHANICAL", "BLIND_PLATE");

        // 验证结果
        assertTrue(result.isSuccess());
        assertTrue(result.getData());
    }

    @Test
    void testAddWorkGroupMembers_Success() {
        // Mock 依赖
        when(workGroupRepository.selectById("group-001")).thenReturn(testWorkGroup);
        when(workGroupMemberRepository.findByWorkGroupIdAndUserId("group-001", "user-002")).thenReturn(null);
        when(workGroupMemberRepository.findByWorkGroupIdAndUserId("group-001", "user-003")).thenReturn(null);
        when(workGroupMemberRepository.batchInsert(anyList())).thenReturn(2);

        // 执行测试
        Result<Void> result = operationControlService.addWorkGroupMembers("group-001", 
                Arrays.asList("user-002", "user-003"));

        // 验证结果
        assertTrue(result.isSuccess());

        // 验证方法调用
        verify(workGroupMemberRepository).batchInsert(anyList());
    }

    @Test
    void testRemoveWorkGroupMembers_CannotRemoveLeader() {
        // Mock 依赖
        when(workGroupRepository.selectById("group-001")).thenReturn(testWorkGroup);

        // 执行测试 - 尝试移除组长
        Result<Void> result = operationControlService.removeWorkGroupMembers("group-001", 
                Arrays.asList("user-001"));

        // 验证结果
        assertFalse(result.isSuccess());
        assertEquals("不能移除工作组组长", result.getMessage());
    }

    @Test
    void testDeleteWorkGroup_WithActiveAssignments() {
        // 准备测试数据
        PersonnelAssignment activeAssignment = new PersonnelAssignment();
        activeAssignment.setStatus("ASSIGNED");

        // Mock 依赖
        when(workGroupRepository.selectById("group-001")).thenReturn(testWorkGroup);
        when(personnelAssignmentRepository.findByWorkGroupId("group-001"))
                .thenReturn(Arrays.asList(activeAssignment));

        // 执行测试
        Result<Void> result = operationControlService.deleteWorkGroup("group-001");

        // 验证结果
        assertFalse(result.isSuccess());
        assertEquals("工作组存在正在进行的人员指派，无法删除", result.getMessage());
    }
}