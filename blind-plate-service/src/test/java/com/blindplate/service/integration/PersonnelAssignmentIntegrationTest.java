package com.blindplate.service.integration;

import com.blindplate.service.service.OperationControlService;
import com.blindplate.service.dto.*;
import com.blindplate.service.entity.*;
import com.blindplate.service.repository.*;
import com.blindplate.common.response.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 人员指派集成测试
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class PersonnelAssignmentIntegrationTest {

    @Autowired
    private OperationControlService operationControlService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WorkGroupRepository workGroupRepository;

    @Autowired
    private WorkGroupMemberRepository workGroupMemberRepository;

    @Autowired
    private PersonnelAssignmentRepository personnelAssignmentRepository;

    @Autowired
    private PersonnelQualificationRepository personnelQualificationRepository;

    @Autowired
    private BlindPlatePlanRepository blindPlatePlanRepository;

    @Autowired
    private WorkPackageRepository workPackageRepository;

    @Autowired
    private OrganizationRepository organizationRepository;

    private String testUserId;
    private String testWorkGroupId;
    private String testPlanId;
    private String testWorkPackageId;
    private String testOrganizationId;

    @BeforeEach
    void setUp() {
        // 创建测试组织
        Organization organization = new Organization();
        organization.setId("test-org-001");
        organization.setName("测试组织");
        organization.setCode("TEST_ORG");
        organization.setType("DEPARTMENT");
        organization.setStatus(1);
        organization.setCreatedAt(LocalDateTime.now());
        organization.setUpdatedAt(LocalDateTime.now());
        organizationRepository.insert(organization);
        testOrganizationId = organization.getId();

        // 创建测试用户
        User user = new User();
        user.setId("test-user-001");
        user.setUsername("testuser");
        user.setRealName("测试用户");
        user.setEmployeeNo("TEST001");
        user.setDepartment("机械部");
        user.setPosition("工程师");
        user.setOrganizationId(testOrganizationId);
        user.setUserType("FIELD_WORKER");
        user.setStatus(1);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.insert(user);
        testUserId = user.getId();

        // 创建测试工作包
        WorkPackage workPackage = new WorkPackage();
        workPackage.setId("test-package-001");
        workPackage.setName("测试工作包");
        workPackage.setType("MAINTENANCE");
        workPackage.setOrganizationId(testOrganizationId);
        workPackage.setStatus("DRAFT");
        workPackage.setCreatedAt(LocalDateTime.now());
        workPackage.setUpdatedAt(LocalDateTime.now());
        workPackageRepository.insert(workPackage);
        testWorkPackageId = workPackage.getId();

        // 创建测试盲板计划
        BlindPlatePlan plan = new BlindPlatePlan();
        plan.setId("test-plan-001");
        plan.setPlanNo("BP-TEST-001");
        plan.setWorkPackageId(testWorkPackageId);
        plan.setBlindPointName("测试法兰副001");
        plan.setOperationType("INSTALL");
        plan.setBlindPlateType("8字盲板");
        plan.setStatus("DRAFT");
        plan.setCreatedAt(LocalDateTime.now());
        plan.setUpdatedAt(LocalDateTime.now());
        blindPlatePlanRepository.insert(plan);
        testPlanId = plan.getId();

        // 创建测试人员资质
        PersonnelQualification qualification = new PersonnelQualification();
        qualification.setId("test-qual-001");
        qualification.setUserId(testUserId);
        qualification.setQualificationType("SAFETY_CERTIFICATE");
        qualification.setQualificationName("安全作业证");
        qualification.setQualificationNo("SAFE001");
        qualification.setIssuingAuthority("安全监督局");
        qualification.setIssueDate(LocalDate.now().minusYears(1));
        qualification.setValidFrom(LocalDate.now().minusYears(1));
        qualification.setValidTo(LocalDate.now().plusYears(2));
        qualification.setQualificationLevel("A");
        qualification.setApplicableSpecialty("MECHANICAL");
        qualification.setApplicableWorkType("BLIND_PLATE");
        qualification.setStatus("VALID");
        qualification.setCreatedAt(LocalDateTime.now());
        qualification.setUpdatedAt(LocalDateTime.now());
        personnelQualificationRepository.insert(qualification);
    }

    @Test
    void testCompleteWorkGroupManagementWorkflow() {
        // 1. 创建工作组
        CreateWorkGroupRequest createRequest = new CreateWorkGroupRequest();
        createRequest.setName("测试机械组");
        createRequest.setCode("MECH_TEST_001");
        createRequest.setType("CONSTRUCTION");
        createRequest.setOrganizationId(testOrganizationId);
        createRequest.setLeaderId(testUserId);
        createRequest.setSpecialty("MECHANICAL");
        createRequest.setQualificationLevel("A");

        Result<WorkGroupDTO> createResult = operationControlService.createWorkGroup(createRequest);
        assertTrue(createResult.isSuccess());
        assertNotNull(createResult.getData());
        testWorkGroupId = createResult.getData().getId();

        // 2. 查询工作组
        Result<WorkGroupDTO> getResult = operationControlService.getWorkGroup(testWorkGroupId);
        assertTrue(getResult.isSuccess());
        assertEquals("测试机械组", getResult.getData().getName());
        assertEquals("MECH_TEST_001", getResult.getData().getCode());

        // 3. 更新工作组
        WorkGroupDTO updateDTO = getResult.getData();
        updateDTO.setDescription("更新后的描述");
        Result<WorkGroupDTO> updateResult = operationControlService.updateWorkGroup(testWorkGroupId, updateDTO);
        assertTrue(updateResult.isSuccess());
        assertEquals("更新后的描述", updateResult.getData().getDescription());

        // 4. 查询工作组列表
        WorkGroupQueryRequest queryRequest = new WorkGroupQueryRequest();
        queryRequest.setOrganizationId(testOrganizationId);
        Result<List<WorkGroupDTO>> listResult = operationControlService.getWorkGroups(queryRequest);
        assertTrue(listResult.isSuccess());
        assertFalse(listResult.getData().isEmpty());
    }

    @Test
    void testCompletePersonnelAssignmentWorkflow() {
        // 先创建工作组
        CreateWorkGroupRequest createGroupRequest = new CreateWorkGroupRequest();
        createGroupRequest.setName("施工组");
        createGroupRequest.setCode("CONST_001");
        createGroupRequest.setType("CONSTRUCTION");
        createGroupRequest.setOrganizationId(testOrganizationId);
        createGroupRequest.setLeaderId(testUserId);

        Result<WorkGroupDTO> groupResult = operationControlService.createWorkGroup(createGroupRequest);
        assertTrue(groupResult.isSuccess());
        testWorkGroupId = groupResult.getData().getId();

        // 1. 指派人员
        PersonnelAssignmentRequest assignRequest = new PersonnelAssignmentRequest();
        assignRequest.setBlindPlatePlanIds(Arrays.asList(testPlanId));

        PersonnelAssignmentRequest.AssignmentInfo assignmentInfo = new PersonnelAssignmentRequest.AssignmentInfo();
        assignmentInfo.setAssignedUserId(testUserId);
        assignmentInfo.setWorkGroupId(testWorkGroupId);
        assignmentInfo.setAssignmentType("CONSTRUCTOR");
        assignmentInfo.setAssignmentRole("PRIMARY");
        assignmentInfo.setSpecialtyRequirement("MECHANICAL");
        assignmentInfo.setQualificationRequirement("SAFETY_CERTIFICATE");
        assignmentInfo.setStartTime(LocalDateTime.now());
        assignmentInfo.setEndTime(LocalDateTime.now().plusHours(8));
        assignmentInfo.setRemarks("测试指派");

        assignRequest.setAssignments(Arrays.asList(assignmentInfo));

        Result<List<PersonnelAssignmentDTO>> assignResult = operationControlService.assignPersonnel(assignRequest);
        assertTrue(assignResult.isSuccess());
        assertFalse(assignResult.getData().isEmpty());

        String assignmentId = assignResult.getData().get(0).getId();

        // 2. 查询人员指派
        Result<List<PersonnelAssignmentDTO>> getAssignmentsResult = 
                operationControlService.getPersonnelAssignmentsByPlan(testPlanId);
        assertTrue(getAssignmentsResult.isSuccess());
        assertEquals(1, getAssignmentsResult.getData().size());

        PersonnelAssignmentDTO assignment = getAssignmentsResult.getData().get(0);
        assertEquals(testUserId, assignment.getAssignedUserId());
        assertEquals("CONSTRUCTOR", assignment.getAssignmentType());
        assertEquals("ASSIGNED", assignment.getStatus());

        // 3. 接受指派
        Result<Void> acceptResult = operationControlService.acceptPersonnelAssignment(assignmentId);
        assertTrue(acceptResult.isSuccess());

        // 4. 验证状态更新
        Result<List<PersonnelAssignmentDTO>> updatedAssignmentsResult = 
                operationControlService.getPersonnelAssignmentsByPlan(testPlanId);
        assertTrue(updatedAssignmentsResult.isSuccess());
        assertEquals("ACCEPTED", updatedAssignmentsResult.getData().get(0).getStatus());

        // 5. 完成指派
        Result<Void> completeResult = operationControlService.completePersonnelAssignment(assignmentId);
        assertTrue(completeResult.isSuccess());

        // 6. 验证最终状态
        Result<List<PersonnelAssignmentDTO>> finalAssignmentsResult = 
                operationControlService.getPersonnelAssignmentsByPlan(testPlanId);
        assertTrue(finalAssignmentsResult.isSuccess());
        assertEquals("COMPLETED", finalAssignmentsResult.getData().get(0).getStatus());
    }

    @Test
    void testPersonnelQualificationValidation() {
        // 1. 查询用户资质
        Result<List<PersonnelQualificationDTO>> qualificationsResult = 
                operationControlService.getUserQualifications(testUserId);
        assertTrue(qualificationsResult.isSuccess());
        assertFalse(qualificationsResult.getData().isEmpty());

        PersonnelQualificationDTO qualification = qualificationsResult.getData().get(0);
        assertEquals("SAFETY_CERTIFICATE", qualification.getQualificationType());
        assertEquals("VALID", qualification.getStatus());
        assertTrue(qualification.getRemainingDays() > 0);

        // 2. 验证人员资质
        Result<Boolean> validationResult = operationControlService.validatePersonnelQualification(
                testUserId, "SAFETY_CERTIFICATE", "MECHANICAL", "BLIND_PLATE");
        assertTrue(validationResult.isSuccess());
        assertTrue(validationResult.getData());

        // 3. 验证不匹配的资质
        Result<Boolean> invalidValidationResult = operationControlService.validatePersonnelQualification(
                testUserId, "SKILL_CERTIFICATE", "ELECTRICAL", "WELDING");
        assertTrue(invalidValidationResult.isSuccess());
        assertFalse(invalidValidationResult.getData());
    }

    @Test
    void testBatchPersonnelAssignment() {
        // 创建多个盲板计划
        BlindPlatePlan plan2 = new BlindPlatePlan();
        plan2.setId("test-plan-002");
        plan2.setPlanNo("BP-TEST-002");
        plan2.setWorkPackageId(testWorkPackageId);
        plan2.setBlindPointName("测试法兰副002");
        plan2.setOperationType("REMOVE");
        plan2.setStatus("DRAFT");
        plan2.setCreatedAt(LocalDateTime.now());
        plan2.setUpdatedAt(LocalDateTime.now());
        blindPlatePlanRepository.insert(plan2);

        // 批量指派
        PersonnelAssignmentRequest batchRequest = new PersonnelAssignmentRequest();
        batchRequest.setWorkPackageId(testWorkPackageId); // 使用工作包ID进行批量指派

        PersonnelAssignmentRequest.AssignmentInfo constructorInfo = new PersonnelAssignmentRequest.AssignmentInfo();
        constructorInfo.setAssignedUserId(testUserId);
        constructorInfo.setAssignmentType("CONSTRUCTOR");
        constructorInfo.setAssignmentRole("PRIMARY");

        PersonnelAssignmentRequest.AssignmentInfo inspectorInfo = new PersonnelAssignmentRequest.AssignmentInfo();
        inspectorInfo.setAssignedUserId(testUserId);
        inspectorInfo.setAssignmentType("INSPECTOR");
        inspectorInfo.setAssignmentRole("PRIMARY");

        batchRequest.setAssignments(Arrays.asList(constructorInfo, inspectorInfo));

        Result<List<PersonnelAssignmentDTO>> batchResult = operationControlService.assignPersonnel(batchRequest);
        assertTrue(batchResult.isSuccess());
        assertEquals(4, batchResult.getData().size()); // 2个计划 × 2种指派类型 = 4个指派

        // 验证工作包级别的查询
        Result<List<PersonnelAssignmentDTO>> packageAssignmentsResult = 
                operationControlService.getPersonnelAssignmentsByWorkPackage(testWorkPackageId);
        assertTrue(packageAssignmentsResult.isSuccess());
        assertEquals(4, packageAssignmentsResult.getData().size());
    }

    @Test
    void testWorkGroupMemberManagement() {
        // 创建额外的测试用户
        User member1 = new User();
        member1.setId("test-member-001");
        member1.setUsername("member1");
        member1.setRealName("成员1");
        member1.setEmployeeNo("MEM001");
        member1.setOrganizationId(testOrganizationId);
        member1.setStatus(1);
        member1.setCreatedAt(LocalDateTime.now());
        member1.setUpdatedAt(LocalDateTime.now());
        userRepository.insert(member1);

        User member2 = new User();
        member2.setId("test-member-002");
        member2.setUsername("member2");
        member2.setRealName("成员2");
        member2.setEmployeeNo("MEM002");
        member2.setOrganizationId(testOrganizationId);
        member2.setStatus(1);
        member2.setCreatedAt(LocalDateTime.now());
        member2.setUpdatedAt(LocalDateTime.now());
        userRepository.insert(member2);

        // 创建工作组
        CreateWorkGroupRequest createRequest = new CreateWorkGroupRequest();
        createRequest.setName("成员管理测试组");
        createRequest.setCode("MEMBER_TEST_001");
        createRequest.setType("INSPECTION");
        createRequest.setOrganizationId(testOrganizationId);
        createRequest.setLeaderId(testUserId);

        Result<WorkGroupDTO> createResult = operationControlService.createWorkGroup(createRequest);
        assertTrue(createResult.isSuccess());
        testWorkGroupId = createResult.getData().getId();

        // 添加成员
        Result<Void> addMembersResult = operationControlService.addWorkGroupMembers(
                testWorkGroupId, Arrays.asList(member1.getId(), member2.getId()));
        assertTrue(addMembersResult.isSuccess());

        // 验证成员已添加
        Result<WorkGroupDTO> getGroupResult = operationControlService.getWorkGroup(testWorkGroupId);
        assertTrue(getGroupResult.isSuccess());
        assertEquals(3, getGroupResult.getData().getMemberCount()); // 组长 + 2个成员

        // 移除一个成员
        Result<Void> removeMemberResult = operationControlService.removeWorkGroupMembers(
                testWorkGroupId, Arrays.asList(member1.getId()));
        assertTrue(removeMemberResult.isSuccess());

        // 验证成员已移除
        Result<WorkGroupDTO> updatedGroupResult = operationControlService.getWorkGroup(testWorkGroupId);
        assertTrue(updatedGroupResult.isSuccess());
        assertEquals(2, updatedGroupResult.getData().getMemberCount()); // 组长 + 1个成员

        // 尝试移除组长（应该失败）
        Result<Void> removeLeaderResult = operationControlService.removeWorkGroupMembers(
                testWorkGroupId, Arrays.asList(testUserId));
        assertFalse(removeLeaderResult.isSuccess());
        assertEquals("不能移除工作组组长", removeLeaderResult.getMessage());
    }

    @Test
    void testAssignmentStatusTransitions() {
        // 创建指派
        PersonnelAssignmentRequest assignRequest = new PersonnelAssignmentRequest();
        assignRequest.setBlindPlatePlanIds(Arrays.asList(testPlanId));

        PersonnelAssignmentRequest.AssignmentInfo assignmentInfo = new PersonnelAssignmentRequest.AssignmentInfo();
        assignmentInfo.setAssignedUserId(testUserId);
        assignmentInfo.setAssignmentType("SUPERVISOR");
        assignmentInfo.setAssignmentRole("PRIMARY");

        assignRequest.setAssignments(Arrays.asList(assignmentInfo));

        Result<List<PersonnelAssignmentDTO>> assignResult = operationControlService.assignPersonnel(assignRequest);
        assertTrue(assignResult.isSuccess());
        String assignmentId = assignResult.getData().get(0).getId();

        // 测试拒绝指派
        Result<Void> rejectResult = operationControlService.rejectPersonnelAssignment(assignmentId, "时间冲突");
        assertTrue(rejectResult.isSuccess());

        // 验证状态
        Result<List<PersonnelAssignmentDTO>> rejectedAssignmentResult = 
                operationControlService.getPersonnelAssignmentsByPlan(testPlanId);
        assertTrue(rejectedAssignmentResult.isSuccess());
        assertEquals("REJECTED", rejectedAssignmentResult.getData().get(0).getStatus());

        // 创建新的指派用于测试取消
        Result<List<PersonnelAssignmentDTO>> newAssignResult = operationControlService.assignPersonnel(assignRequest);
        assertTrue(newAssignResult.isSuccess());
        String newAssignmentId = newAssignResult.getData().get(0).getId();

        // 测试取消指派
        Result<Void> cancelResult = operationControlService.cancelPersonnelAssignment(newAssignmentId);
        assertTrue(cancelResult.isSuccess());

        // 验证指派已被删除
        Result<List<PersonnelAssignmentDTO>> cancelledAssignmentResult = 
                operationControlService.getPersonnelAssignmentsByPlan(testPlanId);
        assertTrue(cancelledAssignmentResult.isSuccess());
        // 应该只剩下被拒绝的指派
        assertEquals(1, cancelledAssignmentResult.getData().size());
        assertEquals("REJECTED", cancelledAssignmentResult.getData().get(0).getStatus());
    }
}