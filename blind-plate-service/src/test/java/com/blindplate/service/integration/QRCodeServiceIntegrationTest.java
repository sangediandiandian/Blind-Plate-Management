package com.blindplate.service.integration;

import com.blindplate.service.dto.*;
import com.blindplate.service.entity.*;
import com.blindplate.service.repository.*;
import com.blindplate.service.service.QRCodeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 二维码服务集成测试
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class QRCodeServiceIntegrationTest {
    
    @Autowired
    private QRCodeService qrCodeService;
    
    @Autowired
    private BlindPlatePlanRepository blindPlatePlanRepository;
    
    @Autowired
    private WorkPackageRepository workPackageRepository;
    
    @Autowired
    private OrganizationRepository organizationRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    private String testPlanId;
    private String testWorkPackageId;
    private String testUserId;
    
    @BeforeEach
    void setUp() {
        // 创建测试数据
        setupTestData();
    }
    
    @Test
    void testGenerateQRCodeForBlindPlatePlan() {
        // 执行测试
        QRCodeDTO qrCodeDTO = qrCodeService.generateQRCodeForBlindPlatePlan(testPlanId);
        
        // 验证结果
        assertNotNull(qrCodeDTO);
        assertNotNull(qrCodeDTO.getContent());
        assertTrue(qrCodeDTO.getContent().startsWith("BLIND_PLATE_PLAN:"));
        assertEquals(testPlanId, qrCodeDTO.getBlindPlatePlanId());
        assertEquals(testWorkPackageId, qrCodeDTO.getWorkPackageId());
        assertEquals("BLIND_PLATE_PLAN", qrCodeDTO.getType());
        assertEquals("ACTIVE", qrCodeDTO.getStatus());
        assertNotNull(qrCodeDTO.getLabel());
        assertNotNull(qrCodeDTO.getImageBase64());
        assertEquals(200, qrCodeDTO.getWidth());
        assertEquals(200, qrCodeDTO.getHeight());
        assertNotNull(qrCodeDTO.getGeneratedAt());
        
        // 验证数据库中的二维码字段已更新
        BlindPlatePlan updatedPlan = blindPlatePlanRepository.selectById(testPlanId);
        assertEquals(qrCodeDTO.getContent(), updatedPlan.getQrCode());
    }
    
    @Test
    void testBatchGenerateQRCodesForBlindPlatePlans() {
        // 创建多个测试计划
        String planId2 = createTestBlindPlatePlan("测试点位2", "REMOVE");
        String planId3 = createTestBlindPlatePlan("测试点位3", "INSTALL");
        
        List<String> planIds = Arrays.asList(testPlanId, planId2, planId3);
        
        // 执行测试
        List<QRCodeDTO> qrCodeDTOs = qrCodeService.batchGenerateQRCodesForBlindPlatePlans(planIds);
        
        // 验证结果
        assertNotNull(qrCodeDTOs);
        assertEquals(3, qrCodeDTOs.size());
        
        for (QRCodeDTO qrCodeDTO : qrCodeDTOs) {
            assertNotNull(qrCodeDTO.getContent());
            assertTrue(qrCodeDTO.getContent().startsWith("BLIND_PLATE_PLAN:"));
            assertEquals("BLIND_PLATE_PLAN", qrCodeDTO.getType());
            assertEquals("ACTIVE", qrCodeDTO.getStatus());
            assertNotNull(qrCodeDTO.getImageBase64());
        }
        
        // 验证所有计划的二维码字段都已更新
        for (String planId : planIds) {
            BlindPlatePlan plan = blindPlatePlanRepository.selectById(planId);
            assertNotNull(plan.getQrCode());
        }
    }
    
    @Test
    void testGetQRCodeByContent() {
        // 先生成二维码
        QRCodeDTO generatedQRCode = qrCodeService.generateQRCodeForBlindPlatePlan(testPlanId);
        
        // 执行测试
        QRCodeDTO retrievedQRCode = qrCodeService.getQRCodeByContent(generatedQRCode.getContent());
        
        // 验证结果
        assertNotNull(retrievedQRCode);
        assertEquals(generatedQRCode.getContent(), retrievedQRCode.getContent());
        assertEquals(testPlanId, retrievedQRCode.getBlindPlatePlanId());
        assertEquals(testWorkPackageId, retrievedQRCode.getWorkPackageId());
        assertEquals("BLIND_PLATE_PLAN", retrievedQRCode.getType());
        assertEquals("ACTIVE", retrievedQRCode.getStatus());
    }
    
    @Test
    void testValidateQRCode() {
        // 先生成二维码
        QRCodeDTO qrCodeDTO = qrCodeService.generateQRCodeForBlindPlatePlan(testPlanId);
        
        // 测试有效的二维码
        Boolean isValid = qrCodeService.validateQRCode(qrCodeDTO.getContent());
        assertTrue(isValid);
        
        // 测试无效的二维码
        Boolean isInvalid = qrCodeService.validateQRCode("INVALID_QR_CODE");
        assertFalse(isInvalid);
    }
    
    @Test
    void testScanAndValidateQRCode() {
        // 先生成二维码
        QRCodeDTO qrCodeDTO = qrCodeService.generateQRCodeForBlindPlatePlan(testPlanId);
        
        // 执行测试
        Map<String, Object> result = qrCodeService.scanAndValidateQRCode(qrCodeDTO.getContent(), testUserId);
        
        // 验证结果
        assertNotNull(result);
        assertTrue((Boolean) result.get("success"));
        assertEquals("二维码验证成功", result.get("message"));
        assertNotNull(result.get("qrCode"));
        assertNotNull(result.get("blindPlatePlan"));
        assertNotNull(result.get("workPackage"));
        assertNotNull(result.get("scanTime"));
        
        // 验证返回的数据结构
        QRCodeDTO returnedQRCode = (QRCodeDTO) result.get("qrCode");
        assertEquals(qrCodeDTO.getContent(), returnedQRCode.getContent());
        
        BlindPlatePlanDTO returnedPlan = (BlindPlatePlanDTO) result.get("blindPlatePlan");
        assertEquals(testPlanId, returnedPlan.getId());
        
        WorkPackageDTO returnedWorkPackage = (WorkPackageDTO) result.get("workPackage");
        assertEquals(testWorkPackageId, returnedWorkPackage.getId());
    }
    
    @Test
    void testScanAndValidateInvalidQRCode() {
        // 执行测试
        Map<String, Object> result = qrCodeService.scanAndValidateQRCode("INVALID_QR_CODE", testUserId);
        
        // 验证结果
        assertNotNull(result);
        assertFalse((Boolean) result.get("success"));
        assertEquals("无效的二维码", result.get("message"));
    }
    
    @Test
    void testGetQRCodesByWorkPackageId() {
        // 创建多个测试计划并生成二维码
        String planId2 = createTestBlindPlatePlan("测试点位2", "REMOVE");
        qrCodeService.generateQRCodeForBlindPlatePlan(testPlanId);
        qrCodeService.generateQRCodeForBlindPlatePlan(planId2);
        
        // 执行测试
        List<QRCodeDTO> qrCodes = qrCodeService.getQRCodesByWorkPackageId(testWorkPackageId);
        
        // 验证结果
        assertNotNull(qrCodes);
        assertEquals(2, qrCodes.size());
        
        for (QRCodeDTO qrCode : qrCodes) {
            assertEquals(testWorkPackageId, qrCode.getWorkPackageId());
            assertEquals("BLIND_PLATE_PLAN", qrCode.getType());
            assertEquals("ACTIVE", qrCode.getStatus());
            assertNotNull(qrCode.getContent());
        }
    }
    
    @Test
    void testGenerateQRCodeImage() {
        String testContent = "TEST_QR_CODE_CONTENT";
        
        // 执行测试
        byte[] imageBytes = qrCodeService.generateQRCodeImage(testContent, 200, 200);
        
        // 验证结果
        assertNotNull(imageBytes);
        assertTrue(imageBytes.length > 0);
        
        // 验证是否为PNG格式（PNG文件头：89 50 4E 47）
        assertEquals((byte) 0x89, imageBytes[0]);
        assertEquals((byte) 0x50, imageBytes[1]);
        assertEquals((byte) 0x4E, imageBytes[2]);
        assertEquals((byte) 0x47, imageBytes[3]);
    }
    
    @Test
    void testGenerateQRCodeImageWithLabel() {
        String testContent = "TEST_QR_CODE_CONTENT";
        String testLabel = "测试标签";
        
        // 执行测试
        byte[] imageBytes = qrCodeService.generateQRCodeImageWithLabel(testContent, testLabel, 200, 230);
        
        // 验证结果
        assertNotNull(imageBytes);
        assertTrue(imageBytes.length > 0);
        
        // 验证是否为PNG格式
        assertEquals((byte) 0x89, imageBytes[0]);
        assertEquals((byte) 0x50, imageBytes[1]);
        assertEquals((byte) 0x4E, imageBytes[2]);
        assertEquals((byte) 0x47, imageBytes[3]);
    }
    
    @Test
    void testBatchExportQRCodesToExcel() {
        // 创建测试数据
        qrCodeService.generateQRCodeForBlindPlatePlan(testPlanId);
        String planId2 = createTestBlindPlatePlan("测试点位2", "REMOVE");
        qrCodeService.generateQRCodeForBlindPlatePlan(planId2);
        
        // 创建导出请求
        QRCodeBatchExportRequest request = QRCodeBatchExportRequest.builder()
            .blindPlatePlanIds(Arrays.asList(testPlanId, planId2))
            .exportFormat("EXCEL")
            .includeLabel(true)
            .includeDetails(true)
            .fileNamePrefix("测试二维码")
            .exportUserId(testUserId)
            .build();
        
        // 执行测试
        byte[] excelBytes = qrCodeService.batchExportQRCodes(request);
        
        // 验证结果
        assertNotNull(excelBytes);
        assertTrue(excelBytes.length > 0);
        
        // 验证是否为Excel格式（ZIP文件头，因为xlsx是ZIP格式）
        assertEquals((byte) 0x50, excelBytes[0]); // 'P'
        assertEquals((byte) 0x4B, excelBytes[1]); // 'K'
    }
    
    @Test
    void testBatchExportQRCodesToImageZip() {
        // 创建测试数据
        qrCodeService.generateQRCodeForBlindPlatePlan(testPlanId);
        String planId2 = createTestBlindPlatePlan("测试点位2", "REMOVE");
        qrCodeService.generateQRCodeForBlindPlatePlan(planId2);
        
        // 创建导出请求
        QRCodeBatchExportRequest request = QRCodeBatchExportRequest.builder()
            .blindPlatePlanIds(Arrays.asList(testPlanId, planId2))
            .exportFormat("IMAGE_ZIP")
            .imageWidth(150)
            .imageHeight(150)
            .includeLabel(true)
            .fileNamePrefix("测试二维码图片")
            .exportUserId(testUserId)
            .build();
        
        // 执行测试
        byte[] zipBytes = qrCodeService.batchExportQRCodes(request);
        
        // 验证结果
        assertNotNull(zipBytes);
        assertTrue(zipBytes.length > 0);
        
        // 验证是否为ZIP格式
        assertEquals((byte) 0x50, zipBytes[0]); // 'P'
        assertEquals((byte) 0x4B, zipBytes[1]); // 'K'
    }
    
    @Test
    void testRegenerateQRCodeForBlindPlatePlan() {
        // 先生成二维码
        QRCodeDTO originalQRCode = qrCodeService.generateQRCodeForBlindPlatePlan(testPlanId);
        
        // 等待一毫秒确保时间戳不同
        try {
            Thread.sleep(1);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // 重新生成二维码
        QRCodeDTO newQRCode = qrCodeService.regenerateQRCodeForBlindPlatePlan(testPlanId);
        
        // 验证结果
        assertNotNull(newQRCode);
        assertNotEquals(originalQRCode.getContent(), newQRCode.getContent());
        assertEquals(testPlanId, newQRCode.getBlindPlatePlanId());
        assertEquals(testWorkPackageId, newQRCode.getWorkPackageId());
        
        // 验证数据库中的二维码已更新
        BlindPlatePlan updatedPlan = blindPlatePlanRepository.selectById(testPlanId);
        assertEquals(newQRCode.getContent(), updatedPlan.getQrCode());
    }
    
    @Test
    void testDeleteQRCode() {
        // 先生成二维码
        QRCodeDTO qrCodeDTO = qrCodeService.generateQRCodeForBlindPlatePlan(testPlanId);
        
        // 验证二维码已生成
        BlindPlatePlan planWithQRCode = blindPlatePlanRepository.selectById(testPlanId);
        assertNotNull(planWithQRCode.getQrCode());
        
        // 删除二维码
        Boolean result = qrCodeService.deleteQRCode(qrCodeDTO.getContent());
        
        // 验证结果
        assertTrue(result);
        
        // 验证数据库中的二维码已清空
        BlindPlatePlan planWithoutQRCode = blindPlatePlanRepository.selectById(testPlanId);
        assertNull(planWithoutQRCode.getQrCode());
    }
    
    // ==================== 私有方法 ====================
    
    private void setupTestData() {
        // 创建测试组织
        Organization organization = new Organization();
        organization.setId("test-org-id");
        organization.setName("测试组织");
        organization.setType("FACTORY");
        organization.setCreatedAt(LocalDateTime.now());
        organizationRepository.insert(organization);
        
        // 创建测试用户
        User user = new User();
        user.setId("test-user-id");
        user.setUsername("testuser");
        user.setRealName("测试用户");
        user.setEmail("test@example.com");
        user.setOrganizationId("test-org-id");
        user.setCreatedAt(LocalDateTime.now());
        userRepository.insert(user);
        testUserId = user.getId();
        
        // 创建测试工作包
        WorkPackage workPackage = new WorkPackage();
        workPackage.setId("test-work-package-id");
        workPackage.setPackageNo("WP-TEST-001");
        workPackage.setPackageName("测试工作包");
        workPackage.setPackageType("MAINTENANCE");
        workPackage.setOrganizationId("test-org-id");
        workPackage.setResponsiblePersonId(testUserId);
        workPackage.setStatus("DRAFT");
        workPackage.setCreatedAt(LocalDateTime.now());
        workPackage.setCreatedBy(testUserId);
        workPackageRepository.insert(workPackage);
        testWorkPackageId = workPackage.getId();
        
        // 创建测试盲板计划
        testPlanId = createTestBlindPlatePlan("测试点位1", "INSTALL");
    }
    
    private String createTestBlindPlatePlan(String pointName, String operationType) {
        BlindPlatePlan blindPlatePlan = new BlindPlatePlan();
        blindPlatePlan.setId("test-plan-" + System.currentTimeMillis());
        blindPlatePlan.setPlanNo("BP-TEST-" + System.currentTimeMillis());
        blindPlatePlan.setWorkPackageId(testWorkPackageId);
        blindPlatePlan.setBlindPointName(pointName);
        blindPlatePlan.setBlindPointDescription(pointName + "描述");
        blindPlatePlan.setOperationType(operationType);
        blindPlatePlan.setBlindPlateType("8字盲板");
        blindPlatePlan.setBlindPlateSpec("DN100");
        blindPlatePlan.setPipelineNo("P-001");
        blindPlatePlan.setPipelineSpec("DN100 PN16");
        blindPlatePlan.setMediumName("蒸汽");
        blindPlatePlan.setWorkingPressure("1.6MPa");
        blindPlatePlan.setWorkingTemperature("200℃");
        blindPlatePlan.setPlannedStartTime(LocalDateTime.now().plusDays(1));
        blindPlatePlan.setPlannedEndTime(LocalDateTime.now().plusDays(2));
        blindPlatePlan.setPriority("MEDIUM");
        blindPlatePlan.setRiskLevel("MEDIUM");
        blindPlatePlan.setStatus("DRAFT");
        blindPlatePlan.setCreatedAt(LocalDateTime.now());
        blindPlatePlan.setCreatedBy(testUserId);
        blindPlatePlanRepository.insert(blindPlatePlan);
        
        return blindPlatePlan.getId();
    }
}