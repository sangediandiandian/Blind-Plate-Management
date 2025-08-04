package com.blindplate.service.integration;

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
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 盲板计划自动生成功能集成测试
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class BlindPlatePlanGenerationIntegrationTest {

    @Autowired
    private SchemeService schemeService;

    @Autowired
    private WorkPackageRepository workPackageRepository;

    @Autowired
    private DiagramRepository diagramRepository;

    @Autowired
    private DiagramElementRepository diagramElementRepository;

    @Autowired
    private BlindPlatePlanRepository blindPlatePlanRepository;

    @Autowired
    private ElementPlanMappingRepository elementPlanMappingRepository;

    @Autowired
    private OrganizationRepository organizationRepository;

    @Autowired
    private UserRepository userRepository;

    private String testOrganizationId;
    private String testUserId;
    private String testWorkPackageId;
    private String testDiagramId;
    private List<String> testElementIds;

    @BeforeEach
    void setUp() {
        // 创建测试组织
        Organization organization = new Organization();
        organization.setName("测试组织");
        organization.setType("FACTORY");
        organizationRepository.insert(organization);
        testOrganizationId = organization.getId();

        // 创建测试用户
        User user = new User();
        user.setUsername("testuser");
        user.setRealName("测试用户");
        user.setOrganizationId(testOrganizationId);
        userRepository.insert(user);
        testUserId = user.getId();

        // 创建测试工作包
        WorkPackage workPackage = new WorkPackage();
        workPackage.setName("测试工作包");
        workPackage.setPackageNo("WP-20241204-001");
        workPackage.setOrganizationId(testOrganizationId);
        workPackage.setResponsiblePersonId(testUserId);
        workPackage.setResponsiblePersonName("测试用户");
        workPackage.setPackageType("MAINTENANCE");
        workPackage.setStatus("DRAFT");
        workPackage.setApprovalStatus("PENDING");
        workPackageRepository.insert(workPackage);
        testWorkPackageId = workPackage.getId();

        // 创建测试流程图
        Diagram diagram = new Diagram();
        diagram.setName("测试流程图");
        diagram.setOrganizationId(testOrganizationId);
        diagram.setType("PROCESS");
        diagram.setVersion("1.0");
        diagram.setSvgData("<svg>test</svg>");
        diagram.setStatus(1);
        diagramRepository.insert(diagram);
        testDiagramId = diagram.getId();

        // 创建测试图元
        testElementIds = new ArrayList<>();
        String[] elementTypes = {"BLIND_PLATE", "VALVE", "FLANGE", "PIPE_CONNECTION"};
        String[] elementNames = {"盲板点1", "阀门1", "法兰1", "管道连接点1"};

        for (int i = 0; i < elementTypes.length; i++) {
            DiagramElement element = new DiagramElement();
            element.setDiagramId(testDiagramId);
            element.setName(elementNames[i]);
            element.setType(elementTypes[i]);
            element.setSubType(elementTypes[i] + "_SUB");
            element.setSvgElementId("svg_" + (i + 1));
            element.setXCoordinate(100.0 + i * 50);
            element.setYCoordinate(100.0 + i * 50);
            element.setWidth(50.0);
            element.setHeight(50.0);
            element.setIsInteractive(1);
            element.setStatus(1);
            element.setProperties("{\"pressure\":\"1.6MPa\",\"temperature\":\"常温\"}");
            element.setDescription("测试图元" + (i + 1));
            diagramElementRepository.insert(element);
            testElementIds.add(element.getId());
        }
    }

    @Test
    void testGenerateBlindPlatePlansFromDiagram_AutoMode() {
        // 准备生成请求
        BlindPlatePlanGenerationRequest request = BlindPlatePlanGenerationRequest.builder()
            .workPackageId(testWorkPackageId)
            .diagramId(testDiagramId)
            .generationMode("AUTO")
            .defaultOperationType("INSTALL")
            .defaultPriority("MEDIUM")
            .defaultRiskLevel("MEDIUM")
            .plannedStartTime(LocalDateTime.now())
            .plannedEndTime(LocalDateTime.now().plusHours(8))
            .overrideExisting(false)
            .build();

        // 执行生成
        List<BlindPlatePlanDTO> result = schemeService.generateBlindPlatePlansFromDiagram(request);

        // 验证结果
        assertNotNull(result);
        assertTrue(result.size() > 0);

        // 验证生成的计划
        for (BlindPlatePlanDTO plan : result) {
            assertNotNull(plan.getId());
            assertNotNull(plan.getPlanNo());
            assertEquals(testWorkPackageId, plan.getWorkPackageId());
            assertEquals("INSTALL", plan.getOperationType());
            assertEquals("MEDIUM", plan.getPriority());
            assertEquals("MEDIUM", plan.getRiskLevel());
            assertEquals("DRAFT", plan.getStatus());
            assertNotNull(plan.getQrCode());
            assertNotNull(plan.getDiagramElement());
        }

        // 验证数据库中的数据
        List<BlindPlatePlan> dbPlans = blindPlatePlanRepository.selectByWorkPackageId(testWorkPackageId);
        assertEquals(result.size(), dbPlans.size());

        // 验证映射关系
        List<ElementPlanMapping> mappings = elementPlanMappingRepository.selectByWorkPackageId(testWorkPackageId);
        assertEquals(result.size(), mappings.size());

        for (ElementPlanMapping mapping : mappings) {
            assertEquals(testWorkPackageId, mapping.getWorkPackageId());
            assertEquals("AUTO", mapping.getMappingType());
            assertEquals("ACTIVE", mapping.getMappingStatus());
        }
    }

    @Test
    void testGenerateBlindPlatePlansFromDiagram_SelectiveMode() {
        // 选择前两个图元
        List<String> selectedElementIds = testElementIds.subList(0, 2);

        // 准备生成请求
        BlindPlatePlanGenerationRequest request = BlindPlatePlanGenerationRequest.builder()
            .workPackageId(testWorkPackageId)
            .diagramId(testDiagramId)
            .generationMode("SELECTIVE")
            .selectedElementIds(selectedElementIds)
            .defaultOperationType("REMOVE")
            .defaultPriority("HIGH")
            .defaultRiskLevel("HIGH")
            .plannedStartTime(LocalDateTime.now())
            .plannedEndTime(LocalDateTime.now().plusHours(4))
            .overrideExisting(false)
            .build();

        // 执行生成
        List<BlindPlatePlanDTO> result = schemeService.generateBlindPlatePlansFromDiagram(request);

        // 验证结果
        assertNotNull(result);
        assertEquals(2, result.size());

        // 验证生成的计划
        for (BlindPlatePlanDTO plan : result) {
            assertEquals("REMOVE", plan.getOperationType());
            assertEquals("HIGH", plan.getPriority());
            assertEquals("HIGH", plan.getRiskLevel());
            assertTrue(selectedElementIds.contains(plan.getDiagramElement().getId()));
        }
    }

    @Test
    void testGenerateBlindPlatePlansFromDiagram_WithGenerationRule() {
        // 准备生成规则
        BlindPlatePlanGenerationRuleDTO rule = BlindPlatePlanGenerationRuleDTO.builder()
            .includedElementTypes(Arrays.asList("BLIND_PLATE", "VALVE"))
            .excludedElementTypes(Arrays.asList("FLANGE"))
            .elementTypeToBlindPlateTypeMapping(Map.of(
                "BLIND_PLATE", "8字盲板",
                "VALVE", "平面插板"
            ))
            .elementTypeToOperationTypeMapping(Map.of(
                "BLIND_PLATE", "INSTALL",
                "VALVE", "REMOVE"
            ))
            .elementTypeToPriorityMapping(Map.of(
                "BLIND_PLATE", "HIGH",
                "VALVE", "MEDIUM"
            ))
            .elementTypeToRiskLevelMapping(Map.of(
                "BLIND_PLATE", "HIGH",
                "VALVE", "LOW"
            ))
            .autoLinkFlangePoints(true)
            .generateQRCode(true)
            .defaultSafetyNotesTemplate("自定义安全注意事项模板")
            .defaultWorkRequirementsTemplate("自定义作业要求模板")
            .defaultAcceptanceCriteriaTemplate("自定义验收标准模板")
            .build();

        // 准备生成请求
        BlindPlatePlanGenerationRequest request = BlindPlatePlanGenerationRequest.builder()
            .workPackageId(testWorkPackageId)
            .diagramId(testDiagramId)
            .generationMode("AUTO")
            .defaultOperationType("INSTALL")
            .defaultPriority("MEDIUM")
            .defaultRiskLevel("MEDIUM")
            .plannedStartTime(LocalDateTime.now())
            .plannedEndTime(LocalDateTime.now().plusHours(8))
            .overrideExisting(false)
            .generationRule(rule)
            .build();

        // 执行生成
        List<BlindPlatePlanDTO> result = schemeService.generateBlindPlatePlansFromDiagram(request);

        // 验证结果 - 应该只生成BLIND_PLATE和VALVE类型的计划
        assertNotNull(result);
        assertTrue(result.size() >= 2);

        // 验证规则应用
        for (BlindPlatePlanDTO plan : result) {
            String elementType = plan.getDiagramElement().getType();
            
            if ("BLIND_PLATE".equals(elementType)) {
                assertEquals("8字盲板", plan.getBlindPlateType());
                assertEquals("INSTALL", plan.getOperationType());
                assertEquals("HIGH", plan.getPriority());
                assertEquals("HIGH", plan.getRiskLevel());
            } else if ("VALVE".equals(elementType)) {
                assertEquals("平面插板", plan.getBlindPlateType());
                assertEquals("REMOVE", plan.getOperationType());
                assertEquals("MEDIUM", plan.getPriority());
                assertEquals("LOW", plan.getRiskLevel());
            }
            
            // 验证模板应用
            assertEquals("自定义安全注意事项模板", plan.getSafetyNotes());
            assertEquals("自定义作业要求模板", plan.getWorkRequirements());
            assertEquals("自定义验收标准模板", plan.getAcceptanceCriteria());
        }
    }

    @Test
    void testBlindPlatePlanCRUDOperations() {
        // 1. 创建盲板计划
        BlindPlatePlanDTO createDTO = BlindPlatePlanDTO.builder()
            .workPackageId(testWorkPackageId)
            .diagramElementId(testElementIds.get(0))
            .blindPointName("手动创建的盲板点")
            .blindPointDescription("手动创建的盲板点描述")
            .operationType("INSTALL")
            .blindPlateType("8字盲板")
            .blindPlateSpec("DN100")
            .pipelineNo("P-001")
            .pipelineSpec("DN100 PN16")
            .mediumName("蒸汽")
            .workingPressure("1.6MPa")
            .workingTemperature("200℃")
            .priority("HIGH")
            .riskLevel("HIGH")
            .safetyNotes("注意高温高压")
            .workRequirements("按照标准程序执行")
            .acceptanceCriteria("无泄漏，标识清晰")
            .plannedStartTime(LocalDateTime.now())
            .plannedEndTime(LocalDateTime.now().plusHours(2))
            .build();

        BlindPlatePlanDTO created = schemeService.createBlindPlatePlan(createDTO);
        assertNotNull(created.getId());
        assertNotNull(created.getPlanNo());
        assertEquals("DRAFT", created.getStatus());
        assertNotNull(created.getQrCode());

        // 2. 查询盲板计划
        BlindPlatePlanDTO retrieved = schemeService.getBlindPlatePlanById(created.getId());
        assertNotNull(retrieved);
        assertEquals(created.getId(), retrieved.getId());
        assertEquals("手动创建的盲板点", retrieved.getBlindPointName());
        assertEquals("HIGH", retrieved.getPriority());

        // 3. 更新盲板计划
        BlindPlatePlanDTO updateDTO = BlindPlatePlanDTO.builder()
            .blindPointName("更新后的盲板点")
            .priority("MEDIUM")
            .riskLevel("MEDIUM")
            .remarks("已更新")
            .build();

        BlindPlatePlanDTO updated = schemeService.updateBlindPlatePlan(created.getId(), updateDTO);
        assertNotNull(updated);

        // 验证更新
        BlindPlatePlanDTO afterUpdate = schemeService.getBlindPlatePlanById(created.getId());
        assertEquals("更新后的盲板点", afterUpdate.getBlindPointName());
        assertEquals("MEDIUM", afterUpdate.getPriority());
        assertEquals("MEDIUM", afterUpdate.getRiskLevel());
        assertEquals("已更新", afterUpdate.getRemarks());

        // 4. 删除盲板计划
        assertDoesNotThrow(() -> {
            schemeService.deleteBlindPlatePlan(created.getId());
        });

        // 验证删除
        assertThrows(Exception.class, () -> {
            schemeService.getBlindPlatePlanById(created.getId());
        });
    }

    @Test
    void testElementPlanMappingOperations() {
        // 先创建一个盲板计划
        BlindPlatePlanDTO planDTO = BlindPlatePlanDTO.builder()
            .workPackageId(testWorkPackageId)
            .blindPointName("测试映射关系")
            .operationType("INSTALL")
            .build();

        BlindPlatePlanDTO createdPlan = schemeService.createBlindPlatePlan(planDTO);

        // 1. 创建映射关系
        ElementPlanMappingDTO mapping = schemeService.createElementPlanMapping(
            testElementIds.get(0), createdPlan.getId(), "MANUAL");

        assertNotNull(mapping.getId());
        assertEquals(testElementIds.get(0), mapping.getDiagramElementId());
        assertEquals(createdPlan.getId(), mapping.getBlindPlatePlanId());
        assertEquals(testWorkPackageId, mapping.getWorkPackageId());
        assertEquals("MANUAL", mapping.getMappingType());
        assertEquals("ACTIVE", mapping.getMappingStatus());

        // 2. 查询映射关系
        List<ElementPlanMappingDTO> mappings = schemeService.getElementPlanMappingsByWorkPackageId(testWorkPackageId);
        assertNotNull(mappings);
        assertTrue(mappings.size() > 0);

        // 3. 根据图元ID查询关联的计划
        List<BlindPlatePlanDTO> plansByElement = schemeService.getBlindPlatePlansByElementId(testElementIds.get(0));
        assertNotNull(plansByElement);
        assertEquals(1, plansByElement.size());
        assertEquals(createdPlan.getId(), plansByElement.get(0).getId());

        // 4. 根据计划ID查询关联的图元
        DiagramElementDTO elementByPlan = schemeService.getDiagramElementByPlanId(createdPlan.getId());
        assertNotNull(elementByPlan);
        assertEquals(testElementIds.get(0), elementByPlan.getId());

        // 5. 删除映射关系
        assertDoesNotThrow(() -> {
            schemeService.deleteElementPlanMapping(mapping.getId());
        });

        // 验证删除
        List<ElementPlanMappingDTO> afterDelete = schemeService.getElementPlanMappingsByWorkPackageId(testWorkPackageId);
        assertTrue(afterDelete.isEmpty() || 
            afterDelete.stream().noneMatch(m -> m.getId().equals(mapping.getId())));
    }

    @Test
    void testBatchOperations() {
        // 先生成一些盲板计划
        BlindPlatePlanGenerationRequest request = BlindPlatePlanGenerationRequest.builder()
            .workPackageId(testWorkPackageId)
            .diagramId(testDiagramId)
            .generationMode("AUTO")
            .defaultOperationType("INSTALL")
            .defaultPriority("LOW")
            .defaultRiskLevel("LOW")
            .plannedStartTime(LocalDateTime.now())
            .plannedEndTime(LocalDateTime.now().plusHours(8))
            .overrideExisting(false)
            .build();

        List<BlindPlatePlanDTO> generatedPlans = schemeService.generateBlindPlatePlansFromDiagram(request);
        assertTrue(generatedPlans.size() >= 2);

        List<String> planIds = generatedPlans.stream()
            .map(BlindPlatePlanDTO::getId)
            .collect(ArrayList::new, ArrayList::add, ArrayList::addAll);

        // 1. 测试批量更新
        BlindPlatePlanBatchEditRequest updateRequest = BlindPlatePlanBatchEditRequest.builder()
            .planIds(planIds)
            .editOperation("UPDATE")
            .updateFields(Map.of(
                "priority", "HIGH",
                "riskLevel", "HIGH",
                "remarks", "批量更新测试"
            ))
            .operationReason("集成测试批量更新")
            .build();

        Boolean updateResult = schemeService.batchEditBlindPlatePlans(updateRequest);
        assertTrue(updateResult);

        // 验证批量更新结果
        for (String planId : planIds) {
            BlindPlatePlanDTO updated = schemeService.getBlindPlatePlanById(planId);
            assertEquals("HIGH", updated.getPriority());
            assertEquals("HIGH", updated.getRiskLevel());
            assertEquals("批量更新测试", updated.getRemarks());
        }

        // 2. 测试批量生成二维码
        Map<String, String> qrCodes = schemeService.batchGenerateQRCodesForBlindPlatePlans(planIds);
        assertNotNull(qrCodes);
        assertEquals(planIds.size(), qrCodes.size());

        for (String planId : planIds) {
            assertTrue(qrCodes.containsKey(planId));
            assertNotNull(qrCodes.get(planId));
            assertTrue(qrCodes.get(planId).startsWith("BP_"));
        }

        // 3. 测试批量删除
        BlindPlatePlanBatchEditRequest deleteRequest = BlindPlatePlanBatchEditRequest.builder()
            .planIds(planIds)
            .editOperation("DELETE")
            .operationReason("集成测试批量删除")
            .build();

        Boolean deleteResult = schemeService.batchEditBlindPlatePlans(deleteRequest);
        assertTrue(deleteResult);

        // 验证批量删除结果
        List<BlindPlatePlan> remainingPlans = blindPlatePlanRepository.selectByWorkPackageId(testWorkPackageId);
        assertTrue(remainingPlans.isEmpty());
    }

    @Test
    void testQRCodeGeneration() {
        // 创建盲板计划
        BlindPlatePlanDTO planDTO = BlindPlatePlanDTO.builder()
            .workPackageId(testWorkPackageId)
            .blindPointName("二维码测试")
            .operationType("INSTALL")
            .build();

        BlindPlatePlanDTO createdPlan = schemeService.createBlindPlatePlan(planDTO);
        assertNotNull(createdPlan.getQrCode());

        // 重新生成二维码
        String newQrCode = schemeService.generateQRCodeForBlindPlatePlan(createdPlan.getId());
        assertNotNull(newQrCode);
        assertTrue(newQrCode.startsWith("BP_"));
        assertTrue(newQrCode.contains(testWorkPackageId));

        // 验证二维码已更新
        BlindPlatePlanDTO updated = schemeService.getBlindPlatePlanById(createdPlan.getId());
        assertEquals(newQrCode, updated.getQrCode());
    }
}