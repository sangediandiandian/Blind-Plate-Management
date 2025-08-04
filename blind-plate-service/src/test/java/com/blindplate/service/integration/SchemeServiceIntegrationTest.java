package com.blindplate.service.integration;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.blindplate.service.dto.*;
import com.blindplate.service.entity.*;
import com.blindplate.service.repository.*;
import com.blindplate.service.service.SchemeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 方案编制服务集成测试
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class SchemeServiceIntegrationTest {

    @Autowired
    private SchemeService schemeService;

    @Autowired
    private WorkPackageRepository workPackageRepository;

    @Autowired
    private WorkPackageTemplateRepository workPackageTemplateRepository;

    @Autowired
    private OrganizationRepository organizationRepository;

    @Autowired
    private UserRepository userRepository;

    private String organizationId;
    private String userId;
    private String templateId;

    @BeforeEach
    void setUp() {
        // 创建测试组织
        Organization organization = new Organization();
        organization.setName("测试组织");
        organization.setType("生产厂");
        organization.setCode("TEST_ORG");
        organization.setStatus(1);
        organizationRepository.insert(organization);
        organizationId = organization.getId();

        // 创建测试用户
        User user = new User();
        user.setUsername("testuser");
        user.setRealName("测试用户");
        user.setEmployeeNo("EMP001");
        user.setOrganizationId(organizationId);
        user.setStatus(1);
        userRepository.insert(user);
        userId = user.getId();

        // 创建测试模板
        WorkPackageTemplate template = new WorkPackageTemplate();
        template.setName("日常维护模板");
        template.setTemplateType("DAILY");
        template.setOrganizationId(organizationId);
        template.setDescription("用于日常维护的标准模板");
        template.setStandardDuration(8);
        template.setDefaultPriority("MEDIUM");
        template.setDefaultRiskLevel("LOW");
        template.setEnabled(1);
        template.setUsageCount(0);
        template.setVersion("1.0");
        workPackageTemplateRepository.insert(template);
        templateId = template.getId();
    }

    @Test
    void testWorkPackageLifecycle() {
        // 1. 创建工作包
        CreateWorkPackageRequest createRequest = new CreateWorkPackageRequest();
        createRequest.setName("集成测试工作包");
        createRequest.setPackageType("DAILY");
        createRequest.setOrganizationId(organizationId);
        createRequest.setResponsiblePersonId(userId);
        createRequest.setDescription("这是一个集成测试工作包");
        createRequest.setPlannedStartTime(LocalDateTime.now());
        createRequest.setPlannedEndTime(LocalDateTime.now().plusDays(1));
        createRequest.setPriority("HIGH");
        createRequest.setRiskLevel("MEDIUM");

        WorkPackageDTO createdWorkPackage = schemeService.createWorkPackage(createRequest);
        assertNotNull(createdWorkPackage);
        assertNotNull(createdWorkPackage.getId());
        assertEquals("集成测试工作包", createdWorkPackage.getName());
        assertEquals("DRAFT", createdWorkPackage.getStatus());
        assertEquals("PENDING", createdWorkPackage.getApprovalStatus());
        assertNotNull(createdWorkPackage.getPackageNo());

        String workPackageId = createdWorkPackage.getId();

        // 2. 查询工作包详情
        WorkPackageDTO workPackageDetail = schemeService.getWorkPackageById(workPackageId);
        assertNotNull(workPackageDetail);
        assertEquals(workPackageId, workPackageDetail.getId());
        assertEquals("集成测试工作包", workPackageDetail.getName());

        // 3. 分页查询工作包
        WorkPackageQueryRequest queryRequest = new WorkPackageQueryRequest();
        queryRequest.setPageNum(1);
        queryRequest.setPageSize(10);
        queryRequest.setName("集成测试");

        IPage<WorkPackageDTO> workPackagePage = schemeService.getWorkPackages(queryRequest);
        assertNotNull(workPackagePage);
        assertTrue(workPackagePage.getTotal() >= 1);
        assertTrue(workPackagePage.getRecords().stream()
                .anyMatch(wp -> wp.getId().equals(workPackageId)));

        // 4. 提交审批
        Boolean submitResult = schemeService.submitWorkPackageForApproval(workPackageId);
        assertTrue(submitResult);

        WorkPackageDTO submittedWorkPackage = schemeService.getWorkPackageById(workPackageId);
        assertEquals("SUBMITTED", submittedWorkPackage.getStatus());

        // 5. 审批通过
        Boolean approveResult = schemeService.approveWorkPackage(workPackageId, true, "审批通过");
        assertTrue(approveResult);

        WorkPackageDTO approvedWorkPackage = schemeService.getWorkPackageById(workPackageId);
        assertEquals("APPROVED", approvedWorkPackage.getStatus());
        assertEquals("APPROVED", approvedWorkPackage.getApprovalStatus());

        // 6. 启动工作包
        Boolean startResult = schemeService.startWorkPackage(workPackageId);
        assertTrue(startResult);

        WorkPackageDTO startedWorkPackage = schemeService.getWorkPackageById(workPackageId);
        assertEquals("IN_PROGRESS", startedWorkPackage.getStatus());
        assertNotNull(startedWorkPackage.getActualStartTime());

        // 7. 完成工作包（没有盲板计划的情况下）
        Boolean completeResult = schemeService.completeWorkPackage(workPackageId);
        assertTrue(completeResult);

        WorkPackageDTO completedWorkPackage = schemeService.getWorkPackageById(workPackageId);
        assertEquals("COMPLETED", completedWorkPackage.getStatus());
        assertNotNull(completedWorkPackage.getActualEndTime());
    }

    @Test
    void testCreateWorkPackageFromTemplate() {
        // 创建基于模板的工作包
        CreateWorkPackageRequest createRequest = new CreateWorkPackageRequest();
        createRequest.setName("基于模板的工作包");
        createRequest.setPackageType("DAILY");
        createRequest.setOrganizationId(organizationId);
        createRequest.setResponsiblePersonId(userId);
        createRequest.setPlannedStartTime(LocalDateTime.now());
        createRequest.setPlannedEndTime(LocalDateTime.now().plusDays(1));

        WorkPackageDTO workPackage = schemeService.createWorkPackageFromTemplate(templateId, createRequest);
        
        assertNotNull(workPackage);
        assertEquals("基于模板的工作包", workPackage.getName());
        assertEquals("MEDIUM", workPackage.getPriority()); // 应用模板默认优先级
        assertEquals("LOW", workPackage.getRiskLevel()); // 应用模板默认风险等级
        assertEquals(templateId, workPackage.getTemplateId());

        // 验证模板使用次数增加
        WorkPackageTemplateDTO template = schemeService.getWorkPackageTemplateById(templateId);
        assertEquals(1, template.getUsageCount());
    }

    @Test
    void testCopyWorkPackage() {
        // 先创建一个工作包
        CreateWorkPackageRequest createRequest = new CreateWorkPackageRequest();
        createRequest.setName("原始工作包");
        createRequest.setPackageType("MAINTENANCE");
        createRequest.setOrganizationId(organizationId);
        createRequest.setResponsiblePersonId(userId);
        createRequest.setPlannedStartTime(LocalDateTime.now());
        createRequest.setPlannedEndTime(LocalDateTime.now().plusDays(2));
        createRequest.setPriority("HIGH");

        WorkPackageDTO originalWorkPackage = schemeService.createWorkPackage(createRequest);

        // 复制工作包
        WorkPackageDTO copiedWorkPackage = schemeService.copyWorkPackage(
                originalWorkPackage.getId(), "复制的工作包");

        assertNotNull(copiedWorkPackage);
        assertEquals("复制的工作包", copiedWorkPackage.getName());
        assertEquals("MAINTENANCE", copiedWorkPackage.getPackageType());
        assertEquals("HIGH", copiedWorkPackage.getPriority());
        assertEquals("DRAFT", copiedWorkPackage.getStatus());
        assertEquals("PENDING", copiedWorkPackage.getApprovalStatus());
        assertNotEquals(originalWorkPackage.getId(), copiedWorkPackage.getId());
        assertNotEquals(originalWorkPackage.getPackageNo(), copiedWorkPackage.getPackageNo());
    }

    @Test
    void testWorkPackageTemplateManagement() {
        // 1. 创建工作包模板
        WorkPackageTemplateDTO templateDTO = new WorkPackageTemplateDTO();
        templateDTO.setName("紧急抢修模板");
        templateDTO.setTemplateType("EMERGENCY");
        templateDTO.setOrganizationId(organizationId);
        templateDTO.setDescription("用于紧急抢修的标准模板");
        templateDTO.setStandardDuration(4);
        templateDTO.setDefaultPriority("HIGH");
        templateDTO.setDefaultRiskLevel("HIGH");

        WorkPackageTemplateDTO createdTemplate = schemeService.createWorkPackageTemplate(templateDTO);
        assertNotNull(createdTemplate);
        assertNotNull(createdTemplate.getId());
        assertEquals("紧急抢修模板", createdTemplate.getName());
        assertEquals("EMERGENCY", createdTemplate.getTemplateType());
        assertNotNull(createdTemplate.getTemplateNo());

        String newTemplateId = createdTemplate.getId();

        // 2. 查询模板详情
        WorkPackageTemplateDTO templateDetail = schemeService.getWorkPackageTemplateById(newTemplateId);
        assertNotNull(templateDetail);
        assertEquals(newTemplateId, templateDetail.getId());
        assertEquals("紧急抢修模板", templateDetail.getName());

        // 3. 获取可用模板列表
        List<WorkPackageTemplateDTO> availableTemplates = 
                schemeService.getAvailableTemplates(organizationId, "EMERGENCY");
        assertNotNull(availableTemplates);
        assertTrue(availableTemplates.stream()
                .anyMatch(t -> t.getId().equals(newTemplateId)));

        // 4. 禁用模板
        Boolean disableResult = schemeService.toggleWorkPackageTemplate(newTemplateId, false);
        assertTrue(disableResult);

        WorkPackageTemplateDTO disabledTemplate = schemeService.getWorkPackageTemplateById(newTemplateId);
        assertEquals(0, disabledTemplate.getEnabled());

        // 5. 重新启用模板
        Boolean enableResult = schemeService.toggleWorkPackageTemplate(newTemplateId, true);
        assertTrue(enableResult);

        WorkPackageTemplateDTO enabledTemplate = schemeService.getWorkPackageTemplateById(newTemplateId);
        assertEquals(1, enabledTemplate.getEnabled());
    }

    @Test
    void testWorkPackageQueryWithFilters() {
        // 创建多个不同类型的工作包
        CreateWorkPackageRequest dailyRequest = new CreateWorkPackageRequest();
        dailyRequest.setName("日常维护工作包");
        dailyRequest.setPackageType("DAILY");
        dailyRequest.setOrganizationId(organizationId);
        dailyRequest.setResponsiblePersonId(userId);
        dailyRequest.setPlannedStartTime(LocalDateTime.now());
        dailyRequest.setPlannedEndTime(LocalDateTime.now().plusDays(1));
        dailyRequest.setPriority("LOW");

        CreateWorkPackageRequest maintenanceRequest = new CreateWorkPackageRequest();
        maintenanceRequest.setName("大修工作包");
        maintenanceRequest.setPackageType("MAINTENANCE");
        maintenanceRequest.setOrganizationId(organizationId);
        maintenanceRequest.setResponsiblePersonId(userId);
        maintenanceRequest.setPlannedStartTime(LocalDateTime.now());
        maintenanceRequest.setPlannedEndTime(LocalDateTime.now().plusDays(3));
        maintenanceRequest.setPriority("HIGH");

        WorkPackageDTO dailyWorkPackage = schemeService.createWorkPackage(dailyRequest);
        WorkPackageDTO maintenanceWorkPackage = schemeService.createWorkPackage(maintenanceRequest);

        // 按类型查询
        WorkPackageQueryRequest typeQuery = new WorkPackageQueryRequest();
        typeQuery.setPageNum(1);
        typeQuery.setPageSize(10);
        typeQuery.getPackageTypes().add("DAILY");

        IPage<WorkPackageDTO> dailyPackages = schemeService.getWorkPackages(typeQuery);
        assertTrue(dailyPackages.getRecords().stream()
                .allMatch(wp -> "DAILY".equals(wp.getPackageType())));

        // 按优先级查询
        WorkPackageQueryRequest priorityQuery = new WorkPackageQueryRequest();
        priorityQuery.setPageNum(1);
        priorityQuery.setPageSize(10);
        priorityQuery.getPriorities().add("HIGH");

        IPage<WorkPackageDTO> highPriorityPackages = schemeService.getWorkPackages(priorityQuery);
        assertTrue(highPriorityPackages.getRecords().stream()
                .allMatch(wp -> "HIGH".equals(wp.getPriority())));

        // 按负责人查询
        WorkPackageQueryRequest responsibleQuery = new WorkPackageQueryRequest();
        responsibleQuery.setPageNum(1);
        responsibleQuery.setPageSize(10);
        responsibleQuery.getResponsiblePersonIds().add(userId);

        IPage<WorkPackageDTO> myPackages = schemeService.getWorkPackages(responsibleQuery);
        assertTrue(myPackages.getRecords().stream()
                .allMatch(wp -> userId.equals(wp.getResponsiblePersonId())));
    }

    @Test
    void testWorkPackageStatistics() {
        // 创建不同状态的工作包
        CreateWorkPackageRequest request1 = new CreateWorkPackageRequest();
        request1.setName("统计测试工作包1");
        request1.setPackageType("DAILY");
        request1.setOrganizationId(organizationId);
        request1.setResponsiblePersonId(userId);
        request1.setPlannedStartTime(LocalDateTime.now());
        request1.setPlannedEndTime(LocalDateTime.now().plusDays(1));

        CreateWorkPackageRequest request2 = new CreateWorkPackageRequest();
        request2.setName("统计测试工作包2");
        request2.setPackageType("MAINTENANCE");
        request2.setOrganizationId(organizationId);
        request2.setResponsiblePersonId(userId);
        request2.setPlannedStartTime(LocalDateTime.now());
        request2.setPlannedEndTime(LocalDateTime.now().plusDays(2));

        WorkPackageDTO wp1 = schemeService.createWorkPackage(request1);
        WorkPackageDTO wp2 = schemeService.createWorkPackage(request2);

        // 提交一个工作包
        schemeService.submitWorkPackageForApproval(wp1.getId());

        // 获取统计信息
        List<java.util.Map<String, Object>> statusStats = 
                schemeService.countWorkPackagesByStatus(organizationId);
        assertNotNull(statusStats);
        assertTrue(statusStats.size() > 0);

        List<java.util.Map<String, Object>> typeStats = 
                schemeService.countWorkPackagesByType(organizationId);
        assertNotNull(typeStats);
        assertTrue(typeStats.size() > 0);

        // 获取待审批工作包
        List<WorkPackageDTO> pendingApproval = 
                schemeService.getPendingApprovalWorkPackages(organizationId);
        assertNotNull(pendingApproval);
        assertTrue(pendingApproval.stream()
                .anyMatch(wp -> wp.getId().equals(wp1.getId())));
    }
}