package com.blindplate.service.service;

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
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 盲板计划自动生成功能测试
 */
@ExtendWith(MockitoExtension.class)
class BlindPlatePlanGenerationServiceTest {

    @Mock
    private WorkPackageRepository workPackageRepository;
    
    @Mock
    private DiagramRepository diagramRepository;
    
    @Mock
    private DiagramElementRepository diagramElementRepository;
    
    @Mock
    private BlindPlatePlanRepository blindPlatePlanRepository;
    
    @Mock
    private ElementPlanMappingRepository elementPlanMappingRepository;
    
    @Mock
    private FlangePointRepository flangePointRepository;
    
    @Mock
    private WorkPackageTemplateRepository workPackageTemplateRepository;
    
    @Mock
    private OrganizationRepository organizationRepository;
    
    @Mock
    private UserRepository userRepository;
    
    @Mock
    private BlindPlateLedgerRepository blindPlateLedgerRepository;

    @InjectMocks
    private SchemeServiceImpl schemeService;

    private WorkPackage testWorkPackage;
    private Diagram testDiagram;
    private List<DiagramElement> testElements;
    private BlindPlatePlanGenerationRequest testRequest;

    @BeforeEach
    void setUp() {
        // 准备测试数据
        testWorkPackage = new WorkPackage();
        testWorkPackage.setId("wp-001");
        testWorkPackage.setName("测试工作包");
        testWorkPackage.setOrganizationId("org-001");

        testDiagram = new Diagram();
        testDiagram.setId("diagram-001");
        testDiagram.setName("测试流程图");

        testElements = Arrays.asList(
            createTestElement("element-001", "BLIND_PLATE", "盲板点1"),
            createTestElement("element-002", "VALVE", "阀门1"),
            createTestElement("element-003", "FLANGE", "法兰1")
        );

        testRequest = BlindPlatePlanGenerationRequest.builder()
            .workPackageId("wp-001")
            .diagramId("diagram-001")
            .generationMode("AUTO")
            .defaultOperationType("INSTALL")
            .defaultPriority("MEDIUM")
            .defaultRiskLevel("MEDIUM")
            .plannedStartTime(LocalDateTime.now())
            .plannedEndTime(LocalDateTime.now().plusHours(8))
            .overrideExisting(false)
            .build();
    }

    @Test
    void testGenerateBlindPlatePlansFromDiagram_Success() {
        // 准备mock数据
        when(workPackageRepository.selectById("wp-001")).thenReturn(testWorkPackage);
        when(diagramRepository.selectById("diagram-001")).thenReturn(testDiagram);
        when(diagramElementRepository.selectList(any())).thenReturn(testElements);
        when(blindPlatePlanRepository.existsByElementIdAndWorkPackageId(anyString(), anyString())).thenReturn(false);
        when(blindPlatePlanRepository.generatePlanNo(anyString(), anyString())).thenReturn("INSTALL-20241204-001");
        
        // 执行测试
        List<BlindPlatePlanDTO> result = schemeService.generateBlindPlatePlansFromDiagram(testRequest);

        // 验证结果
        assertNotNull(result);
        assertEquals(3, result.size());
        
        // 验证方法调用
        verify(workPackageRepository).selectById("wp-001");
        verify(diagramRepository).selectById("diagram-001");
        verify(blindPlatePlanRepository, times(3)).insert(any(BlindPlatePlan.class));
        verify(elementPlanMappingRepository).batchInsert(anyList());
    }

    @Test
    void testGenerateBlindPlatePlansFromDiagram_WorkPackageNotFound() {
        // 准备mock数据
        when(workPackageRepository.selectById("wp-001")).thenReturn(null);

        // 执行测试并验证异常
        assertThrows(Exception.class, () -> {
            schemeService.generateBlindPlatePlansFromDiagram(testRequest);
        });
    }

    @Test
    void testGenerateBlindPlatePlansFromDiagram_DiagramNotFound() {
        // 准备mock数据
        when(workPackageRepository.selectById("wp-001")).thenReturn(testWorkPackage);
        when(diagramRepository.selectById("diagram-001")).thenReturn(null);

        // 执行测试并验证异常
        assertThrows(Exception.class, () -> {
            schemeService.generateBlindPlatePlansFromDiagram(testRequest);
        });
    }

    @Test
    void testGenerateBlindPlatePlansFromDiagram_SelectiveMode() {
        // 准备选择性生成请求
        testRequest.setGenerationMode("SELECTIVE");
        testRequest.setSelectedElementIds(Arrays.asList("element-001", "element-002"));

        // 准备mock数据
        when(workPackageRepository.selectById("wp-001")).thenReturn(testWorkPackage);
        when(diagramRepository.selectById("diagram-001")).thenReturn(testDiagram);
        when(diagramElementRepository.selectBatchIds(anyList())).thenReturn(testElements.subList(0, 2));
        when(blindPlatePlanRepository.existsByElementIdAndWorkPackageId(anyString(), anyString())).thenReturn(false);
        when(blindPlatePlanRepository.generatePlanNo(anyString(), anyString())).thenReturn("INSTALL-20241204-001");

        // 执行测试
        List<BlindPlatePlanDTO> result = schemeService.generateBlindPlatePlansFromDiagram(testRequest);

        // 验证结果
        assertNotNull(result);
        assertEquals(2, result.size());
        
        // 验证方法调用
        verify(diagramElementRepository).selectBatchIds(Arrays.asList("element-001", "element-002"));
    }

    @Test
    void testGenerateBlindPlatePlansFromDiagram_WithGenerationRule() {
        // 准备生成规则
        BlindPlatePlanGenerationRuleDTO rule = BlindPlatePlanGenerationRuleDTO.builder()
            .includedElementTypes(Arrays.asList("BLIND_PLATE", "VALVE"))
            .excludedElementTypes(Arrays.asList("FLANGE"))
            .elementTypeToBlindPlateTypeMapping(Map.of("BLIND_PLATE", "8字盲板", "VALVE", "平面插板"))
            .elementTypeToOperationTypeMapping(Map.of("BLIND_PLATE", "INSTALL", "VALVE", "REMOVE"))
            .elementTypeToPriorityMapping(Map.of("BLIND_PLATE", "HIGH", "VALVE", "MEDIUM"))
            .elementTypeToRiskLevelMapping(Map.of("BLIND_PLATE", "HIGH", "VALVE", "LOW"))
            .autoLinkFlangePoints(true)
            .generateQRCode(true)
            .defaultSafetyNotesTemplate("自定义安全注意事项")
            .defaultWorkRequirementsTemplate("自定义作业要求")
            .defaultAcceptanceCriteriaTemplate("自定义验收标准")
            .build();

        testRequest.setGenerationRule(rule);

        // 准备mock数据
        when(workPackageRepository.selectById("wp-001")).thenReturn(testWorkPackage);
        when(diagramRepository.selectById("diagram-001")).thenReturn(testDiagram);
        when(diagramElementRepository.selectList(any())).thenReturn(testElements);
        when(blindPlatePlanRepository.existsByElementIdAndWorkPackageId(anyString(), anyString())).thenReturn(false);
        when(blindPlatePlanRepository.generatePlanNo(anyString(), anyString())).thenReturn("INSTALL-20241204-001");

        // 执行测试
        List<BlindPlatePlanDTO> result = schemeService.generateBlindPlatePlansFromDiagram(testRequest);

        // 验证结果 - 应该只生成2个计划（排除了FLANGE类型）
        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    void testGenerateBlindPlatePlansFromDiagram_OverrideExisting() {
        // 设置覆盖已存在的计划
        testRequest.setOverrideExisting(true);

        // 准备mock数据
        when(workPackageRepository.selectById("wp-001")).thenReturn(testWorkPackage);
        when(diagramRepository.selectById("diagram-001")).thenReturn(testDiagram);
        when(diagramElementRepository.selectList(any())).thenReturn(testElements);
        when(blindPlatePlanRepository.existsByElementIdAndWorkPackageId(anyString(), anyString())).thenReturn(true);
        when(blindPlatePlanRepository.generatePlanNo(anyString(), anyString())).thenReturn("INSTALL-20241204-001");

        // 执行测试
        List<BlindPlatePlanDTO> result = schemeService.generateBlindPlatePlansFromDiagram(testRequest);

        // 验证结果 - 即使已存在也应该生成
        assertNotNull(result);
        assertEquals(3, result.size());
    }

    @Test
    void testGetBlindPlatePlansByWorkPackageId() {
        // 准备mock数据
        List<BlindPlatePlan> mockPlans = Arrays.asList(
            createTestPlan("plan-001", "wp-001", "INSTALL"),
            createTestPlan("plan-002", "wp-001", "REMOVE")
        );
        when(blindPlatePlanRepository.selectByWorkPackageId("wp-001")).thenReturn(mockPlans);

        // 执行测试
        List<BlindPlatePlanDTO> result = schemeService.getBlindPlatePlansByWorkPackageId("wp-001");

        // 验证结果
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("plan-001", result.get(0).getId());
        assertEquals("plan-002", result.get(1).getId());
    }

    @Test
    void testGetBlindPlatePlanById() {
        // 准备mock数据
        BlindPlatePlan mockPlan = createTestPlan("plan-001", "wp-001", "INSTALL");
        mockPlan.setDiagramElementId("element-001");
        mockPlan.setFlangePointId("flange-001");

        DiagramElement mockElement = createTestElement("element-001", "BLIND_PLATE", "盲板点1");
        FlangePoint mockFlangePoint = new FlangePoint();
        mockFlangePoint.setId("flange-001");
        mockFlangePoint.setPointName("法兰副点位1");

        when(blindPlatePlanRepository.selectById("plan-001")).thenReturn(mockPlan);
        when(diagramElementRepository.selectById("element-001")).thenReturn(mockElement);
        when(flangePointRepository.selectById("flange-001")).thenReturn(mockFlangePoint);

        // 执行测试
        BlindPlatePlanDTO result = schemeService.getBlindPlatePlanById("plan-001");

        // 验证结果
        assertNotNull(result);
        assertEquals("plan-001", result.getId());
        assertNotNull(result.getDiagramElement());
        assertNotNull(result.getFlangePoint());
        assertEquals("element-001", result.getDiagramElement().getId());
        assertEquals("flange-001", result.getFlangePoint().getId());
    }

    @Test
    void testCreateBlindPlatePlan() {
        // 准备测试数据
        BlindPlatePlanDTO planDTO = BlindPlatePlanDTO.builder()
            .workPackageId("wp-001")
            .blindPointName("测试盲板点")
            .operationType("INSTALL")
            .blindPlateType("8字盲板")
            .priority("HIGH")
            .riskLevel("MEDIUM")
            .build();

        // 准备mock数据
        when(workPackageRepository.selectById("wp-001")).thenReturn(testWorkPackage);
        when(blindPlatePlanRepository.generatePlanNo("wp-001", "INSTALL")).thenReturn("INSTALL-20241204-001");

        // 执行测试
        BlindPlatePlanDTO result = schemeService.createBlindPlatePlan(planDTO);

        // 验证结果
        assertNotNull(result);
        assertEquals("wp-001", result.getWorkPackageId());
        assertEquals("测试盲板点", result.getBlindPointName());
        assertEquals("INSTALL", result.getOperationType());
        assertEquals("DRAFT", result.getStatus());

        // 验证方法调用
        verify(blindPlatePlanRepository).insert(any(BlindPlatePlan.class));
    }

    @Test
    void testUpdateBlindPlatePlan() {
        // 准备测试数据
        BlindPlatePlan existingPlan = createTestPlan("plan-001", "wp-001", "INSTALL");
        existingPlan.setStatus("DRAFT");

        BlindPlatePlanDTO updateDTO = BlindPlatePlanDTO.builder()
            .blindPointName("更新后的盲板点")
            .priority("HIGH")
            .riskLevel("HIGH")
            .build();

        // 准备mock数据
        when(blindPlatePlanRepository.selectById("plan-001")).thenReturn(existingPlan);

        // 执行测试
        BlindPlatePlanDTO result = schemeService.updateBlindPlatePlan("plan-001", updateDTO);

        // 验证结果
        assertNotNull(result);

        // 验证方法调用
        verify(blindPlatePlanRepository).updateById(any(BlindPlatePlan.class));
    }

    @Test
    void testDeleteBlindPlatePlan() {
        // 准备测试数据
        BlindPlatePlan existingPlan = createTestPlan("plan-001", "wp-001", "INSTALL");
        existingPlan.setStatus("DRAFT");

        // 准备mock数据
        when(blindPlatePlanRepository.selectById("plan-001")).thenReturn(existingPlan);

        // 执行测试
        assertDoesNotThrow(() -> {
            schemeService.deleteBlindPlatePlan("plan-001");
        });

        // 验证方法调用
        verify(elementPlanMappingRepository).deleteByBlindPlatePlanId("plan-001", "SYSTEM");
        verify(blindPlatePlanRepository).deleteById("plan-001");
    }

    @Test
    void testDeleteBlindPlatePlan_CompletedPlan() {
        // 准备测试数据
        BlindPlatePlan existingPlan = createTestPlan("plan-001", "wp-001", "INSTALL");
        existingPlan.setStatus("COMPLETED");

        // 准备mock数据
        when(blindPlatePlanRepository.selectById("plan-001")).thenReturn(existingPlan);

        // 执行测试并验证异常
        assertThrows(Exception.class, () -> {
            schemeService.deleteBlindPlatePlan("plan-001");
        });
    }

    @Test
    void testBatchEditBlindPlatePlans_Update() {
        // 准备测试数据
        BlindPlatePlanBatchEditRequest request = BlindPlatePlanBatchEditRequest.builder()
            .planIds(Arrays.asList("plan-001", "plan-002"))
            .editOperation("UPDATE")
            .updateFields(Map.of(
                "priority", "HIGH",
                "riskLevel", "HIGH",
                "remarks", "批量更新"
            ))
            .operationReason("批量调整优先级")
            .build();

        List<BlindPlatePlan> mockPlans = Arrays.asList(
            createTestPlan("plan-001", "wp-001", "INSTALL"),
            createTestPlan("plan-002", "wp-001", "REMOVE")
        );

        // 准备mock数据
        when(blindPlatePlanRepository.selectBatchIds(anyList())).thenReturn(mockPlans);

        // 执行测试
        Boolean result = schemeService.batchEditBlindPlatePlans(request);

        // 验证结果
        assertTrue(result);

        // 验证方法调用
        verify(blindPlatePlanRepository, times(2)).updateById(any(BlindPlatePlan.class));
    }

    @Test
    void testBatchEditBlindPlatePlans_Delete() {
        // 准备测试数据
        BlindPlatePlanBatchEditRequest request = BlindPlatePlanBatchEditRequest.builder()
            .planIds(Arrays.asList("plan-001", "plan-002"))
            .editOperation("DELETE")
            .operationReason("批量删除")
            .build();

        List<BlindPlatePlan> mockPlans = Arrays.asList(
            createTestPlan("plan-001", "wp-001", "INSTALL"),
            createTestPlan("plan-002", "wp-001", "REMOVE")
        );

        // 准备mock数据
        when(blindPlatePlanRepository.selectBatchIds(anyList())).thenReturn(mockPlans);

        // 执行测试
        Boolean result = schemeService.batchEditBlindPlatePlans(request);

        // 验证结果
        assertTrue(result);

        // 验证方法调用
        verify(blindPlatePlanRepository).batchDelete(anyList(), eq("SYSTEM"));
    }

    @Test
    void testCreateElementPlanMapping() {
        // 准备mock数据
        DiagramElement mockElement = createTestElement("element-001", "BLIND_PLATE", "盲板点1");
        BlindPlatePlan mockPlan = createTestPlan("plan-001", "wp-001", "INSTALL");

        when(diagramElementRepository.selectById("element-001")).thenReturn(mockElement);
        when(blindPlatePlanRepository.selectById("plan-001")).thenReturn(mockPlan);
        when(elementPlanMappingRepository.existsByElementIdAndPlanId("element-001", "plan-001")).thenReturn(false);

        // 执行测试
        ElementPlanMappingDTO result = schemeService.createElementPlanMapping("element-001", "plan-001", "MANUAL");

        // 验证结果
        assertNotNull(result);

        // 验证方法调用
        verify(elementPlanMappingRepository).insert(any(ElementPlanMapping.class));
    }

    @Test
    void testGenerateQRCodeForBlindPlatePlan() {
        // 准备mock数据
        BlindPlatePlan mockPlan = createTestPlan("plan-001", "wp-001", "INSTALL");
        when(blindPlatePlanRepository.selectById("plan-001")).thenReturn(mockPlan);

        // 执行测试
        String result = schemeService.generateQRCodeForBlindPlatePlan("plan-001");

        // 验证结果
        assertNotNull(result);
        assertTrue(result.startsWith("BP_wp-001_"));

        // 验证方法调用
        verify(blindPlatePlanRepository).updateById(any(BlindPlatePlan.class));
    }

    @Test
    void testBatchGenerateQRCodesForBlindPlatePlans() {
        // 准备测试数据
        List<String> planIds = Arrays.asList("plan-001", "plan-002");

        BlindPlatePlan mockPlan1 = createTestPlan("plan-001", "wp-001", "INSTALL");
        BlindPlatePlan mockPlan2 = createTestPlan("plan-002", "wp-001", "REMOVE");

        when(blindPlatePlanRepository.selectById("plan-001")).thenReturn(mockPlan1);
        when(blindPlatePlanRepository.selectById("plan-002")).thenReturn(mockPlan2);

        // 执行测试
        Map<String, String> result = schemeService.batchGenerateQRCodesForBlindPlatePlans(planIds);

        // 验证结果
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.containsKey("plan-001"));
        assertTrue(result.containsKey("plan-002"));

        // 验证方法调用
        verify(blindPlatePlanRepository, times(2)).updateById(any(BlindPlatePlan.class));
    }

    // 辅助方法
    private DiagramElement createTestElement(String id, String type, String name) {
        DiagramElement element = new DiagramElement();
        element.setId(id);
        element.setType(type);
        element.setName(name);
        element.setStatus(1);
        return element;
    }

    private BlindPlatePlan createTestPlan(String id, String workPackageId, String operationType) {
        BlindPlatePlan plan = new BlindPlatePlan();
        plan.setId(id);
        plan.setWorkPackageId(workPackageId);
        plan.setOperationType(operationType);
        plan.setPlanNo(operationType + "-20241204-001");
        plan.setStatus("DRAFT");
        return plan;
    }
}