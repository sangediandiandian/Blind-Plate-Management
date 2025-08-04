package com.blindplate.service.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blindplate.common.exception.BusinessException;
import com.blindplate.service.dto.*;
import com.blindplate.service.entity.*;
import com.blindplate.service.repository.*;
import com.blindplate.service.service.impl.SchemeServiceImpl;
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
 * 方案编制服务单元测试
 */
@ExtendWith(MockitoExtension.class)
class SchemeServiceTest {

    @Mock
    private WorkPackageRepository workPackageRepository;

    @Mock
    private WorkPackageTemplateRepository workPackageTemplateRepository;

    @Mock
    private OrganizationRepository organizationRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private DiagramRepository diagramRepository;

    @Mock
    private BlindPlateLedgerRepository blindPlateLedgerRepository;

    @InjectMocks
    private SchemeServiceImpl schemeService;

    private WorkPackage testWorkPackage;
    private WorkPackageTemplate testTemplate;
    private Organization testOrganization;
    private User testUser;
    private CreateWorkPackageRequest createRequest;

    @BeforeEach
    void setUp() {
        // 初始化测试数据
        testOrganization = new Organization();
        testOrganization.setId("org-001");
        testOrganization.setName("测试组织");

        testUser = new User();
        testUser.setId("user-001");
        testUser.setRealName("张三");

        testWorkPackage = new WorkPackage();
        testWorkPackage.setId("wp-001");
        testWorkPackage.setName("测试工作包");
        testWorkPackage.setPackageNo("DAILY-20241203-0001");
        testWorkPackage.setPackageType("DAILY");
        testWorkPackage.setOrganizationId("org-001");
        testWorkPackage.setResponsiblePersonId("user-001");
        testWorkPackage.setResponsiblePersonName("张三");
        testWorkPackage.setStatus("DRAFT");
        testWorkPackage.setApprovalStatus("PENDING");
        testWorkPackage.setPlannedStartTime(LocalDateTime.now());
        testWorkPackage.setPlannedEndTime(LocalDateTime.now().plusDays(1));

        testTemplate = new WorkPackageTemplate();
        testTemplate.setId("tpl-001");
        testTemplate.setName("日常维护模板");
        testTemplate.setTemplateType("DAILY");
        testTemplate.setOrganizationId("org-001");
        testTemplate.setEnabled(1);
        testTemplate.setDefaultPriority("MEDIUM");
        testTemplate.setDefaultRiskLevel("LOW");
        testTemplate.setStandardDuration(8);

        createRequest = new CreateWorkPackageRequest();
        createRequest.setName("新工作包");
        createRequest.setPackageType("DAILY");
        createRequest.setOrganizationId("org-001");
        createRequest.setResponsiblePersonId("user-001");
        createRequest.setPlannedStartTime(LocalDateTime.now());
        createRequest.setPlannedEndTime(LocalDateTime.now().plusDays(1));
    }

    @Test
    void testGetWorkPackages() {
        // 准备测试数据
        WorkPackageQueryRequest request = new WorkPackageQueryRequest();
        request.setPageNum(1);
        request.setPageSize(10);

        Page<WorkPackage> page = new Page<>(1, 10);
        page.setRecords(Arrays.asList(testWorkPackage));
        page.setTotal(1);

        when(workPackageRepository.selectWorkPackagesWithDetails(any(Page.class), eq(request)))
                .thenReturn(page);

        // 执行测试
        IPage<WorkPackageDTO> result = schemeService.getWorkPackages(request);

        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.getTotal());
        assertEquals(1, result.getRecords().size());
        assertEquals("测试工作包", result.getRecords().get(0).getName());

        verify(workPackageRepository).selectWorkPackagesWithDetails(any(Page.class), eq(request));
    }

    @Test
    void testGetWorkPackageById() {
        // 准备测试数据
        when(workPackageRepository.selectById("wp-001")).thenReturn(testWorkPackage);
        when(blindPlateLedgerRepository.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Arrays.asList());

        // 执行测试
        WorkPackageDTO result = schemeService.getWorkPackageById("wp-001");

        // 验证结果
        assertNotNull(result);
        assertEquals("wp-001", result.getId());
        assertEquals("测试工作包", result.getName());
        assertEquals("DAILY-20241203-0001", result.getPackageNo());

        verify(workPackageRepository).selectById("wp-001");
        verify(blindPlateLedgerRepository).selectList(any(LambdaQueryWrapper.class));
    }

    @Test
    void testGetWorkPackageById_NotFound() {
        // 准备测试数据
        when(workPackageRepository.selectById("wp-999")).thenReturn(null);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, 
                () -> schemeService.getWorkPackageById("wp-999"));
        
        assertEquals("工作包不存在", exception.getMessage());
        verify(workPackageRepository).selectById("wp-999");
    }

    @Test
    void testCreateWorkPackage() {
        // 准备测试数据
        when(organizationRepository.selectById("org-001")).thenReturn(testOrganization);
        when(userRepository.selectById("user-001")).thenReturn(testUser);
        when(workPackageRepository.generatePackageNo("DAILY", "org-001"))
                .thenReturn("DAILY-20241203-0001");
        when(workPackageRepository.insert(any(WorkPackage.class))).thenReturn(1);

        // 执行测试
        WorkPackageDTO result = schemeService.createWorkPackage(createRequest);

        // 验证结果
        assertNotNull(result);
        assertEquals("新工作包", result.getName());
        assertEquals("DAILY", result.getPackageType());
        assertEquals("DRAFT", result.getStatus());
        assertEquals("PENDING", result.getApprovalStatus());

        verify(organizationRepository).selectById("org-001");
        verify(userRepository).selectById("user-001");
        verify(workPackageRepository).generatePackageNo("DAILY", "org-001");
        verify(workPackageRepository).insert(any(WorkPackage.class));
    }

    @Test
    void testCreateWorkPackage_OrganizationNotFound() {
        // 准备测试数据
        when(organizationRepository.selectById("org-001")).thenReturn(null);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, 
                () -> schemeService.createWorkPackage(createRequest));
        
        assertEquals("所属组织不存在", exception.getMessage());
        verify(organizationRepository).selectById("org-001");
    }

    @Test
    void testCreateWorkPackage_ResponsiblePersonNotFound() {
        // 准备测试数据
        when(organizationRepository.selectById("org-001")).thenReturn(testOrganization);
        when(userRepository.selectById("user-001")).thenReturn(null);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, 
                () -> schemeService.createWorkPackage(createRequest));
        
        assertEquals("负责人不存在", exception.getMessage());
        verify(organizationRepository).selectById("org-001");
        verify(userRepository).selectById("user-001");
    }

    @Test
    void testCreateWorkPackageFromTemplate() {
        // 准备测试数据
        createRequest.setTemplateId("tpl-001");
        
        when(workPackageTemplateRepository.selectById("tpl-001")).thenReturn(testTemplate);
        when(organizationRepository.selectById("org-001")).thenReturn(testOrganization);
        when(userRepository.selectById("user-001")).thenReturn(testUser);
        when(workPackageRepository.generatePackageNo("DAILY", "org-001"))
                .thenReturn("DAILY-20241203-0001");
        when(workPackageRepository.insert(any(WorkPackage.class))).thenReturn(1);
        when(workPackageTemplateRepository.incrementUsageCount("tpl-001")).thenReturn(1);

        // 执行测试
        WorkPackageDTO result = schemeService.createWorkPackageFromTemplate("tpl-001", createRequest);

        // 验证结果
        assertNotNull(result);
        assertEquals("新工作包", result.getName());
        assertEquals("DAILY", result.getPackageType());

        verify(workPackageTemplateRepository).selectById("tpl-001");
        verify(workPackageTemplateRepository).incrementUsageCount("tpl-001");
        verify(workPackageRepository).insert(any(WorkPackage.class));
    }

    @Test
    void testCreateWorkPackageFromTemplate_TemplateNotFound() {
        // 准备测试数据
        when(workPackageTemplateRepository.selectById("tpl-999")).thenReturn(null);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, 
                () -> schemeService.createWorkPackageFromTemplate("tpl-999", createRequest));
        
        assertEquals("工作包模板不存在", exception.getMessage());
        verify(workPackageTemplateRepository).selectById("tpl-999");
    }

    @Test
    void testCreateWorkPackageFromTemplate_TemplateDisabled() {
        // 准备测试数据
        testTemplate.setEnabled(0);
        when(workPackageTemplateRepository.selectById("tpl-001")).thenReturn(testTemplate);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, 
                () -> schemeService.createWorkPackageFromTemplate("tpl-001", createRequest));
        
        assertEquals("工作包模板已禁用", exception.getMessage());
        verify(workPackageTemplateRepository).selectById("tpl-001");
    }

    @Test
    void testSubmitWorkPackageForApproval() {
        // 准备测试数据
        when(workPackageRepository.selectById("wp-001")).thenReturn(testWorkPackage);
        when(workPackageRepository.updateById(any(WorkPackage.class))).thenReturn(1);

        // 执行测试
        Boolean result = schemeService.submitWorkPackageForApproval("wp-001");

        // 验证结果
        assertTrue(result);
        verify(workPackageRepository).selectById("wp-001");
        verify(workPackageRepository).updateById(any(WorkPackage.class));
    }

    @Test
    void testSubmitWorkPackageForApproval_InvalidStatus() {
        // 准备测试数据
        testWorkPackage.setStatus("APPROVED");
        when(workPackageRepository.selectById("wp-001")).thenReturn(testWorkPackage);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, 
                () -> schemeService.submitWorkPackageForApproval("wp-001"));
        
        assertEquals("只有草稿状态的工作包可以提交审批", exception.getMessage());
        verify(workPackageRepository).selectById("wp-001");
    }

    @Test
    void testApproveWorkPackage_Approved() {
        // 准备测试数据
        testWorkPackage.setStatus("SUBMITTED");
        when(workPackageRepository.selectById("wp-001")).thenReturn(testWorkPackage);
        when(workPackageRepository.updateById(any(WorkPackage.class))).thenReturn(1);

        // 执行测试
        Boolean result = schemeService.approveWorkPackage("wp-001", true, "审批通过");

        // 验证结果
        assertTrue(result);
        verify(workPackageRepository).selectById("wp-001");
        verify(workPackageRepository).updateById(any(WorkPackage.class));
    }

    @Test
    void testApproveWorkPackage_Rejected() {
        // 准备测试数据
        testWorkPackage.setStatus("SUBMITTED");
        when(workPackageRepository.selectById("wp-001")).thenReturn(testWorkPackage);
        when(workPackageRepository.updateById(any(WorkPackage.class))).thenReturn(1);

        // 执行测试
        Boolean result = schemeService.approveWorkPackage("wp-001", false, "需要修改");

        // 验证结果
        assertTrue(result);
        verify(workPackageRepository).selectById("wp-001");
        verify(workPackageRepository).updateById(any(WorkPackage.class));
    }

    @Test
    void testStartWorkPackage() {
        // 准备测试数据
        testWorkPackage.setStatus("APPROVED");
        when(workPackageRepository.selectById("wp-001")).thenReturn(testWorkPackage);
        when(workPackageRepository.updateById(any(WorkPackage.class))).thenReturn(1);

        // 执行测试
        Boolean result = schemeService.startWorkPackage("wp-001");

        // 验证结果
        assertTrue(result);
        verify(workPackageRepository).selectById("wp-001");
        verify(workPackageRepository).updateById(any(WorkPackage.class));
    }

    @Test
    void testCompleteWorkPackage() {
        // 准备测试数据
        testWorkPackage.setStatus("IN_PROGRESS");
        when(workPackageRepository.selectById("wp-001")).thenReturn(testWorkPackage);
        when(blindPlateLedgerRepository.selectCount(any(LambdaQueryWrapper.class)))
                .thenReturn(0L); // 没有盲板计划
        when(workPackageRepository.updateById(any(WorkPackage.class))).thenReturn(1);

        // 执行测试
        Boolean result = schemeService.completeWorkPackage("wp-001");

        // 验证结果
        assertTrue(result);
        verify(workPackageRepository).selectById("wp-001");
        verify(workPackageRepository).updateById(any(WorkPackage.class));
    }

    @Test
    void testCompleteWorkPackage_HasUncompletedPlans() {
        // 准备测试数据
        testWorkPackage.setStatus("IN_PROGRESS");
        when(workPackageRepository.selectById("wp-001")).thenReturn(testWorkPackage);
        when(blindPlateLedgerRepository.selectCount(any(LambdaQueryWrapper.class)))
                .thenReturn(5L) // 总计划数
                .thenReturn(3L); // 已完成计划数

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, 
                () -> schemeService.completeWorkPackage("wp-001"));
        
        assertEquals("工作包下还有未完成的盲板计划，不能完成工作包", exception.getMessage());
        verify(workPackageRepository).selectById("wp-001");
    }

    @Test
    void testDeleteWorkPackage() {
        // 准备测试数据
        when(workPackageRepository.selectById("wp-001")).thenReturn(testWorkPackage);
        when(blindPlateLedgerRepository.selectCount(any(LambdaQueryWrapper.class)))
                .thenReturn(0L); // 没有关联的盲板计划
        when(workPackageRepository.deleteById("wp-001")).thenReturn(1);

        // 执行测试
        assertDoesNotThrow(() -> schemeService.deleteWorkPackage("wp-001"));

        verify(workPackageRepository).selectById("wp-001");
        verify(blindPlateLedgerRepository).selectCount(any(LambdaQueryWrapper.class));
        verify(workPackageRepository).deleteById("wp-001");
    }

    @Test
    void testDeleteWorkPackage_InvalidStatus() {
        // 准备测试数据
        testWorkPackage.setStatus("APPROVED");
        when(workPackageRepository.selectById("wp-001")).thenReturn(testWorkPackage);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, 
                () -> schemeService.deleteWorkPackage("wp-001"));
        
        assertEquals("只有草稿状态的工作包可以删除", exception.getMessage());
        verify(workPackageRepository).selectById("wp-001");
    }

    @Test
    void testDeleteWorkPackage_HasRelatedPlans() {
        // 准备测试数据
        when(workPackageRepository.selectById("wp-001")).thenReturn(testWorkPackage);
        when(blindPlateLedgerRepository.selectCount(any(LambdaQueryWrapper.class)))
                .thenReturn(3L); // 有关联的盲板计划

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, 
                () -> schemeService.deleteWorkPackage("wp-001"));
        
        assertEquals("工作包下存在盲板计划，不能删除", exception.getMessage());
        verify(workPackageRepository).selectById("wp-001");
        verify(blindPlateLedgerRepository).selectCount(any(LambdaQueryWrapper.class));
    }

    @Test
    void testCopyWorkPackage() {
        // 准备测试数据
        when(workPackageRepository.selectById("wp-001")).thenReturn(testWorkPackage);
        when(workPackageRepository.generatePackageNo("DAILY", "org-001"))
                .thenReturn("DAILY-20241203-0002");
        when(workPackageRepository.insert(any(WorkPackage.class))).thenReturn(1);

        // 执行测试
        WorkPackageDTO result = schemeService.copyWorkPackage("wp-001", "复制的工作包");

        // 验证结果
        assertNotNull(result);
        assertEquals("复制的工作包", result.getName());
        assertEquals("DRAFT", result.getStatus());
        assertEquals("PENDING", result.getApprovalStatus());

        verify(workPackageRepository).selectById("wp-001");
        verify(workPackageRepository).generatePackageNo("DAILY", "org-001");
        verify(workPackageRepository).insert(any(WorkPackage.class));
    }

    @Test
    void testCreateWorkPackageTemplate() {
        // 准备测试数据
        WorkPackageTemplateDTO templateDTO = new WorkPackageTemplateDTO();
        templateDTO.setName("新模板");
        templateDTO.setTemplateType("DAILY");
        templateDTO.setOrganizationId("org-001");
        templateDTO.setDescription("测试模板");

        when(organizationRepository.selectById("org-001")).thenReturn(testOrganization);
        when(workPackageTemplateRepository.generateTemplateNo("DAILY", "org-001"))
                .thenReturn("TPL-DAILY-20241203-0001");
        when(workPackageTemplateRepository.insert(any(WorkPackageTemplate.class))).thenReturn(1);

        // 执行测试
        WorkPackageTemplateDTO result = schemeService.createWorkPackageTemplate(templateDTO);

        // 验证结果
        assertNotNull(result);
        assertEquals("新模板", result.getName());
        assertEquals("DAILY", result.getTemplateType());

        verify(organizationRepository).selectById("org-001");
        verify(workPackageTemplateRepository).generateTemplateNo("DAILY", "org-001");
        verify(workPackageTemplateRepository).insert(any(WorkPackageTemplate.class));
    }

    @Test
    void testGetAvailableTemplates() {
        // 准备测试数据
        List<WorkPackageTemplate> templates = Arrays.asList(testTemplate);
        when(workPackageTemplateRepository.selectAvailableTemplates("org-001", "DAILY"))
                .thenReturn(templates);

        // 执行测试
        List<WorkPackageTemplateDTO> result = schemeService.getAvailableTemplates("org-001", "DAILY");

        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("日常维护模板", result.get(0).getName());

        verify(workPackageTemplateRepository).selectAvailableTemplates("org-001", "DAILY");
    }

    @Test
    void testToggleWorkPackageTemplate() {
        // 准备测试数据
        when(workPackageTemplateRepository.selectById("tpl-001")).thenReturn(testTemplate);
        when(workPackageTemplateRepository.updateById(any(WorkPackageTemplate.class))).thenReturn(1);

        // 执行测试
        Boolean result = schemeService.toggleWorkPackageTemplate("tpl-001", false);

        // 验证结果
        assertTrue(result);
        verify(workPackageTemplateRepository).selectById("tpl-001");
        verify(workPackageTemplateRepository).updateById(any(WorkPackageTemplate.class));
    }
}