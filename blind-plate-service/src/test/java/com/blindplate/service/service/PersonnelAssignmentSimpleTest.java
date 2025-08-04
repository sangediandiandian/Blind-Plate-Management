package com.blindplate.service.service;

import com.blindplate.service.dto.*;
import com.blindplate.service.entity.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 人员指派简单测试 - 验证实体和DTO的基本功能
 */
class PersonnelAssignmentSimpleTest {

    private WorkGroup testWorkGroup;
    private WorkGroupMember testMember;
    private PersonnelAssignment testAssignment;
    private PersonnelQualification testQualification;

    @BeforeEach
    void setUp() {
        // 初始化测试数据
        testWorkGroup = new WorkGroup();
        testWorkGroup.setId("group-001");
        testWorkGroup.setName("测试工作组");
        testWorkGroup.setCode("TEST001");
        testWorkGroup.setType("CONSTRUCTION");
        testWorkGroup.setOrganizationId("org-001");
        testWorkGroup.setLeaderId("user-001");
        testWorkGroup.setSpecialty("MECHANICAL");
        testWorkGroup.setQualificationLevel("A");
        testWorkGroup.setStatus(1);
        testWorkGroup.setCreatedAt(LocalDateTime.now());
        testWorkGroup.setUpdatedAt(LocalDateTime.now());

        testMember = new WorkGroupMember();
        testMember.setId("member-001");
        testMember.setWorkGroupId("group-001");
        testMember.setUserId("user-001");
        testMember.setRole("LEADER");
        testMember.setSkills("机械维修,焊接");
        testMember.setCertifications("安全证书,技能证书");
        testMember.setJoinedAt(LocalDateTime.now());
        testMember.setStatus(1);
        testMember.setCreatedAt(LocalDateTime.now());
        testMember.setUpdatedAt(LocalDateTime.now());

        testAssignment = new PersonnelAssignment();
        testAssignment.setId("assignment-001");
        testAssignment.setBlindPlatePlanId("plan-001");
        testAssignment.setWorkPackageId("package-001");
        testAssignment.setAssignedUserId("user-001");
        testAssignment.setWorkGroupId("group-001");
        testAssignment.setAssignmentType("CONSTRUCTOR");
        testAssignment.setAssignmentRole("PRIMARY");
        testAssignment.setSpecialtyRequirement("MECHANICAL");
        testAssignment.setQualificationRequirement("SAFETY_CERTIFICATE");
        testAssignment.setStartTime(LocalDateTime.now());
        testAssignment.setEndTime(LocalDateTime.now().plusHours(8));
        testAssignment.setStatus("ASSIGNED");
        testAssignment.setRemarks("测试指派");
        testAssignment.setAssignedAt(LocalDateTime.now());
        testAssignment.setCreatedAt(LocalDateTime.now());
        testAssignment.setUpdatedAt(LocalDateTime.now());

        testQualification = new PersonnelQualification();
        testQualification.setId("qual-001");
        testQualification.setUserId("user-001");
        testQualification.setQualificationType("SAFETY_CERTIFICATE");
        testQualification.setQualificationName("安全作业证");
        testQualification.setQualificationNo("SAFE001");
        testQualification.setIssuingAuthority("安全监督局");
        testQualification.setIssueDate(LocalDate.now().minusYears(1));
        testQualification.setValidFrom(LocalDate.now().minusYears(1));
        testQualification.setValidTo(LocalDate.now().plusYears(2));
        testQualification.setQualificationLevel("A");
        testQualification.setApplicableSpecialty("MECHANICAL");
        testQualification.setApplicableWorkType("BLIND_PLATE");
        testQualification.setStatus("VALID");
        testQualification.setCreatedAt(LocalDateTime.now());
        testQualification.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    void testWorkGroupEntityCreation() {
        assertNotNull(testWorkGroup);
        assertEquals("group-001", testWorkGroup.getId());
        assertEquals("测试工作组", testWorkGroup.getName());
        assertEquals("TEST001", testWorkGroup.getCode());
        assertEquals("CONSTRUCTION", testWorkGroup.getType());
        assertEquals("org-001", testWorkGroup.getOrganizationId());
        assertEquals("user-001", testWorkGroup.getLeaderId());
        assertEquals("MECHANICAL", testWorkGroup.getSpecialty());
        assertEquals("A", testWorkGroup.getQualificationLevel());
        assertEquals(Integer.valueOf(1), testWorkGroup.getStatus());
        assertNotNull(testWorkGroup.getCreatedAt());
        assertNotNull(testWorkGroup.getUpdatedAt());
    }

    @Test
    void testWorkGroupMemberEntityCreation() {
        assertNotNull(testMember);
        assertEquals("member-001", testMember.getId());
        assertEquals("group-001", testMember.getWorkGroupId());
        assertEquals("user-001", testMember.getUserId());
        assertEquals("LEADER", testMember.getRole());
        assertEquals("机械维修,焊接", testMember.getSkills());
        assertEquals("安全证书,技能证书", testMember.getCertifications());
        assertEquals(Integer.valueOf(1), testMember.getStatus());
        assertNotNull(testMember.getJoinedAt());
        assertNotNull(testMember.getCreatedAt());
        assertNotNull(testMember.getUpdatedAt());
    }

    @Test
    void testPersonnelAssignmentEntityCreation() {
        assertNotNull(testAssignment);
        assertEquals("assignment-001", testAssignment.getId());
        assertEquals("plan-001", testAssignment.getBlindPlatePlanId());
        assertEquals("package-001", testAssignment.getWorkPackageId());
        assertEquals("user-001", testAssignment.getAssignedUserId());
        assertEquals("group-001", testAssignment.getWorkGroupId());
        assertEquals("CONSTRUCTOR", testAssignment.getAssignmentType());
        assertEquals("PRIMARY", testAssignment.getAssignmentRole());
        assertEquals("MECHANICAL", testAssignment.getSpecialtyRequirement());
        assertEquals("SAFETY_CERTIFICATE", testAssignment.getQualificationRequirement());
        assertEquals("ASSIGNED", testAssignment.getStatus());
        assertEquals("测试指派", testAssignment.getRemarks());
        assertNotNull(testAssignment.getStartTime());
        assertNotNull(testAssignment.getEndTime());
        assertNotNull(testAssignment.getAssignedAt());
        assertNotNull(testAssignment.getCreatedAt());
        assertNotNull(testAssignment.getUpdatedAt());
    }

    @Test
    void testPersonnelQualificationEntityCreation() {
        assertNotNull(testQualification);
        assertEquals("qual-001", testQualification.getId());
        assertEquals("user-001", testQualification.getUserId());
        assertEquals("SAFETY_CERTIFICATE", testQualification.getQualificationType());
        assertEquals("安全作业证", testQualification.getQualificationName());
        assertEquals("SAFE001", testQualification.getQualificationNo());
        assertEquals("安全监督局", testQualification.getIssuingAuthority());
        assertEquals("A", testQualification.getQualificationLevel());
        assertEquals("MECHANICAL", testQualification.getApplicableSpecialty());
        assertEquals("BLIND_PLATE", testQualification.getApplicableWorkType());
        assertEquals("VALID", testQualification.getStatus());
        assertNotNull(testQualification.getIssueDate());
        assertNotNull(testQualification.getValidFrom());
        assertNotNull(testQualification.getValidTo());
        assertNotNull(testQualification.getCreatedAt());
        assertNotNull(testQualification.getUpdatedAt());
    }

    @Test
    void testWorkGroupDTOCreation() {
        WorkGroupDTO dto = new WorkGroupDTO();
        dto.setId("group-001");
        dto.setName("测试工作组");
        dto.setCode("TEST001");
        dto.setType("CONSTRUCTION");
        dto.setOrganizationId("org-001");
        dto.setOrganizationName("测试组织");
        dto.setLeaderId("user-001");
        dto.setLeaderName("张三");
        dto.setSpecialty("MECHANICAL");
        dto.setQualificationLevel("A");
        dto.setStatus(1);
        dto.setMemberCount(5);

        assertNotNull(dto);
        assertEquals("group-001", dto.getId());
        assertEquals("测试工作组", dto.getName());
        assertEquals("TEST001", dto.getCode());
        assertEquals("CONSTRUCTION", dto.getType());
        assertEquals("org-001", dto.getOrganizationId());
        assertEquals("测试组织", dto.getOrganizationName());
        assertEquals("user-001", dto.getLeaderId());
        assertEquals("张三", dto.getLeaderName());
        assertEquals("MECHANICAL", dto.getSpecialty());
        assertEquals("A", dto.getQualificationLevel());
        assertEquals(Integer.valueOf(1), dto.getStatus());
        assertEquals(Integer.valueOf(5), dto.getMemberCount());
    }

    @Test
    void testPersonnelAssignmentDTOCreation() {
        PersonnelAssignmentDTO dto = new PersonnelAssignmentDTO();
        dto.setId("assignment-001");
        dto.setBlindPlatePlanId("plan-001");
        dto.setBlindPlatePlanNo("BP001");
        dto.setBlindPointName("法兰副001");
        dto.setWorkPackageId("package-001");
        dto.setWorkPackageName("检修工作包001");
        dto.setAssignedUserId("user-001");
        dto.setAssignedUserName("张三");
        dto.setAssignedUserEmployeeNo("EMP001");
        dto.setAssignedUserDepartment("机械部");
        dto.setWorkGroupId("group-001");
        dto.setWorkGroupName("机械维修组");
        dto.setAssignmentType("CONSTRUCTOR");
        dto.setAssignmentRole("PRIMARY");
        dto.setSpecialtyRequirement("MECHANICAL");
        dto.setQualificationRequirement("SAFETY_CERTIFICATE");
        dto.setStatus("ASSIGNED");
        dto.setRemarks("测试指派");

        assertNotNull(dto);
        assertEquals("assignment-001", dto.getId());
        assertEquals("plan-001", dto.getBlindPlatePlanId());
        assertEquals("BP001", dto.getBlindPlatePlanNo());
        assertEquals("法兰副001", dto.getBlindPointName());
        assertEquals("package-001", dto.getWorkPackageId());
        assertEquals("检修工作包001", dto.getWorkPackageName());
        assertEquals("user-001", dto.getAssignedUserId());
        assertEquals("张三", dto.getAssignedUserName());
        assertEquals("EMP001", dto.getAssignedUserEmployeeNo());
        assertEquals("机械部", dto.getAssignedUserDepartment());
        assertEquals("group-001", dto.getWorkGroupId());
        assertEquals("机械维修组", dto.getWorkGroupName());
        assertEquals("CONSTRUCTOR", dto.getAssignmentType());
        assertEquals("PRIMARY", dto.getAssignmentRole());
        assertEquals("MECHANICAL", dto.getSpecialtyRequirement());
        assertEquals("SAFETY_CERTIFICATE", dto.getQualificationRequirement());
        assertEquals("ASSIGNED", dto.getStatus());
        assertEquals("测试指派", dto.getRemarks());
    }

    @Test
    void testPersonnelQualificationDTOCreation() {
        PersonnelQualificationDTO dto = new PersonnelQualificationDTO();
        dto.setId("qual-001");
        dto.setUserId("user-001");
        dto.setUserName("张三");
        dto.setEmployeeNo("EMP001");
        dto.setQualificationType("SAFETY_CERTIFICATE");
        dto.setQualificationName("安全作业证");
        dto.setQualificationNo("SAFE001");
        dto.setIssuingAuthority("安全监督局");
        dto.setIssueDate(LocalDate.now().minusYears(1));
        dto.setValidFrom(LocalDate.now().minusYears(1));
        dto.setValidTo(LocalDate.now().plusYears(2));
        dto.setQualificationLevel("A");
        dto.setApplicableSpecialty("MECHANICAL");
        dto.setApplicableWorkType("BLIND_PLATE");
        dto.setStatus("VALID");
        dto.setRemainingDays(730L);
        dto.setIsExpiringSoon(false);

        assertNotNull(dto);
        assertEquals("qual-001", dto.getId());
        assertEquals("user-001", dto.getUserId());
        assertEquals("张三", dto.getUserName());
        assertEquals("EMP001", dto.getEmployeeNo());
        assertEquals("SAFETY_CERTIFICATE", dto.getQualificationType());
        assertEquals("安全作业证", dto.getQualificationName());
        assertEquals("SAFE001", dto.getQualificationNo());
        assertEquals("安全监督局", dto.getIssuingAuthority());
        assertEquals("A", dto.getQualificationLevel());
        assertEquals("MECHANICAL", dto.getApplicableSpecialty());
        assertEquals("BLIND_PLATE", dto.getApplicableWorkType());
        assertEquals("VALID", dto.getStatus());
        assertEquals(Long.valueOf(730L), dto.getRemainingDays());
        assertFalse(dto.getIsExpiringSoon());
    }

    @Test
    void testCreateWorkGroupRequestValidation() {
        CreateWorkGroupRequest request = new CreateWorkGroupRequest();
        request.setName("测试工作组");
        request.setCode("TEST001");
        request.setType("CONSTRUCTION");
        request.setOrganizationId("org-001");
        request.setLeaderId("user-001");
        request.setSpecialty("MECHANICAL");
        request.setQualificationLevel("A");
        request.setMemberUserIds(Arrays.asList("user-002", "user-003"));

        assertNotNull(request);
        assertEquals("测试工作组", request.getName());
        assertEquals("TEST001", request.getCode());
        assertEquals("CONSTRUCTION", request.getType());
        assertEquals("org-001", request.getOrganizationId());
        assertEquals("user-001", request.getLeaderId());
        assertEquals("MECHANICAL", request.getSpecialty());
        assertEquals("A", request.getQualificationLevel());
        assertEquals(2, request.getMemberUserIds().size());
        assertTrue(request.getMemberUserIds().contains("user-002"));
        assertTrue(request.getMemberUserIds().contains("user-003"));
    }

    @Test
    void testPersonnelAssignmentRequestValidation() {
        PersonnelAssignmentRequest request = new PersonnelAssignmentRequest();
        request.setBlindPlatePlanIds(Arrays.asList("plan-001", "plan-002"));
        request.setWorkPackageId("package-001");

        PersonnelAssignmentRequest.AssignmentInfo assignmentInfo = new PersonnelAssignmentRequest.AssignmentInfo();
        assignmentInfo.setAssignedUserId("user-001");
        assignmentInfo.setWorkGroupId("group-001");
        assignmentInfo.setAssignmentType("CONSTRUCTOR");
        assignmentInfo.setAssignmentRole("PRIMARY");
        assignmentInfo.setSpecialtyRequirement("MECHANICAL");
        assignmentInfo.setQualificationRequirement("SAFETY_CERTIFICATE");
        assignmentInfo.setStartTime(LocalDateTime.now());
        assignmentInfo.setEndTime(LocalDateTime.now().plusHours(8));
        assignmentInfo.setRemarks("测试指派");

        request.setAssignments(Arrays.asList(assignmentInfo));

        assertNotNull(request);
        assertEquals(2, request.getBlindPlatePlanIds().size());
        assertEquals("package-001", request.getWorkPackageId());
        assertEquals(1, request.getAssignments().size());

        PersonnelAssignmentRequest.AssignmentInfo info = request.getAssignments().get(0);
        assertEquals("user-001", info.getAssignedUserId());
        assertEquals("group-001", info.getWorkGroupId());
        assertEquals("CONSTRUCTOR", info.getAssignmentType());
        assertEquals("PRIMARY", info.getAssignmentRole());
        assertEquals("MECHANICAL", info.getSpecialtyRequirement());
        assertEquals("SAFETY_CERTIFICATE", info.getQualificationRequirement());
        assertEquals("测试指派", info.getRemarks());
        assertNotNull(info.getStartTime());
        assertNotNull(info.getEndTime());
    }

    @Test
    void testAssignmentStatusTransitions() {
        // 测试指派状态转换
        assertEquals("ASSIGNED", testAssignment.getStatus());

        // 接受指派
        testAssignment.setStatus("ACCEPTED");
        testAssignment.setAcceptedAt(LocalDateTime.now());
        assertEquals("ACCEPTED", testAssignment.getStatus());
        assertNotNull(testAssignment.getAcceptedAt());

        // 完成指派
        testAssignment.setStatus("COMPLETED");
        testAssignment.setCompletedAt(LocalDateTime.now());
        assertEquals("COMPLETED", testAssignment.getStatus());
        assertNotNull(testAssignment.getCompletedAt());
    }

    @Test
    void testQualificationExpiryCalculation() {
        // 测试资质过期计算
        LocalDate now = LocalDate.now();
        
        // 即将过期的资质（30天内）
        testQualification.setValidTo(now.plusDays(15));
        long remainingDays = java.time.temporal.ChronoUnit.DAYS.between(now, testQualification.getValidTo());
        boolean isExpiringSoon = remainingDays <= 30 && remainingDays >= 0;
        
        assertEquals(15, remainingDays);
        assertTrue(isExpiringSoon);

        // 已过期的资质
        testQualification.setValidTo(now.minusDays(5));
        remainingDays = java.time.temporal.ChronoUnit.DAYS.between(now, testQualification.getValidTo());
        isExpiringSoon = remainingDays <= 30 && remainingDays >= 0;
        
        assertEquals(-5, remainingDays);
        assertFalse(isExpiringSoon);

        // 有效期很长的资质
        testQualification.setValidTo(now.plusDays(365));
        remainingDays = java.time.temporal.ChronoUnit.DAYS.between(now, testQualification.getValidTo());
        isExpiringSoon = remainingDays <= 30 && remainingDays >= 0;
        
        assertEquals(365, remainingDays);
        assertFalse(isExpiringSoon);
    }
}