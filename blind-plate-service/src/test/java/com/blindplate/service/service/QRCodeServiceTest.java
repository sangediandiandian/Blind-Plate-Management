package com.blindplate.service.service;

import com.blindplate.common.exception.BusinessException;
import com.blindplate.service.dto.QRCodeBatchExportRequest;
import com.blindplate.service.dto.QRCodeDTO;
import com.blindplate.service.entity.BlindPlatePlan;
import com.blindplate.service.entity.WorkPackage;
import com.blindplate.service.repository.BlindPlatePlanRepository;
import com.blindplate.service.repository.UserRepository;
import com.blindplate.service.repository.WorkPackageRepository;
import com.blindplate.service.service.impl.QRCodeServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 二维码服务单元测试
 */
@ExtendWith(MockitoExtension.class)
public class QRCodeServiceTest {
    
    @Mock
    private BlindPlatePlanRepository blindPlatePlanRepository;
    
    @Mock
    private WorkPackageRepository workPackageRepository;
    
    @Mock
    private UserRepository userRepository;
    
    @InjectMocks
    private QRCodeServiceImpl qrCodeService;
    
    private BlindPlatePlan testBlindPlatePlan;
    private WorkPackage testWorkPackage;
    
    @BeforeEach
    void setUp() {
        setupTestData();
    }
    
    @Test
    void testGenerateQRCodeForBlindPlatePlan_Success() {
        // 准备测试数据
        when(blindPlatePlanRepository.selectById("test-plan-id")).thenReturn(testBlindPlatePlan);
        when(blindPlatePlanRepository.updateById(any(BlindPlatePlan.class))).thenReturn(1);
        
        // 执行测试
        QRCodeDTO result = qrCodeService.generateQRCodeForBlindPlatePlan("test-plan-id");
        
        // 验证结果
        assertNotNull(result);
        assertNotNull(result.getContent());
        assertTrue(result.getContent().startsWith("BLIND_PLATE_PLAN:"));
        assertEquals("test-plan-id", result.getBlindPlatePlanId());
        assertEquals("test-work-package-id", result.getWorkPackageId());
        assertEquals("BLIND_PLATE_PLAN", result.getType());
        assertEquals("ACTIVE", result.getStatus());
        assertNotNull(result.getLabel());
        assertNotNull(result.getImageBase64());
        assertEquals(200, result.getWidth());
        assertEquals(200, result.getHeight());
        assertNotNull(result.getGeneratedAt());
        assertEquals(0, result.getScanCount());
        
        // 验证方法调用
        verify(blindPlatePlanRepository).selectById("test-plan-id");
        verify(blindPlatePlanRepository).updateById(any(BlindPlatePlan.class));
    }
    
    @Test
    void testGenerateQRCodeForBlindPlatePlan_PlanNotFound() {
        // 准备测试数据
        when(blindPlatePlanRepository.selectById("non-existent-id")).thenReturn(null);
        
        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, 
            () -> qrCodeService.generateQRCodeForBlindPlatePlan("non-existent-id"));
        
        assertEquals("盲板计划不存在", exception.getMessage());
        
        // 验证方法调用
        verify(blindPlatePlanRepository).selectById("non-existent-id");
        verify(blindPlatePlanRepository, never()).updateById(any(BlindPlatePlan.class));
    }
    
    @Test
    void testBatchGenerateQRCodesForBlindPlatePlans_Success() {
        // 准备测试数据
        BlindPlatePlan plan2 = createTestBlindPlatePlan("test-plan-id-2", "测试点位2", "REMOVE");
        
        when(blindPlatePlanRepository.selectById("test-plan-id")).thenReturn(testBlindPlatePlan);
        when(blindPlatePlanRepository.selectById("test-plan-id-2")).thenReturn(plan2);
        when(blindPlatePlanRepository.updateById(any(BlindPlatePlan.class))).thenReturn(1);
        
        List<String> planIds = Arrays.asList("test-plan-id", "test-plan-id-2");
        
        // 执行测试
        List<QRCodeDTO> results = qrCodeService.batchGenerateQRCodesForBlindPlatePlans(planIds);
        
        // 验证结果
        assertNotNull(results);
        assertEquals(2, results.size());
        
        for (QRCodeDTO result : results) {
            assertNotNull(result.getContent());
            assertTrue(result.getContent().startsWith("BLIND_PLATE_PLAN:"));
            assertEquals("BLIND_PLATE_PLAN", result.getType());
            assertEquals("ACTIVE", result.getStatus());
            assertNotNull(result.getImageBase64());
        }
        
        // 验证方法调用
        verify(blindPlatePlanRepository, times(2)).selectById(anyString());
        verify(blindPlatePlanRepository, times(2)).updateById(any(BlindPlatePlan.class));
    }
    
    @Test
    void testBatchGenerateQRCodesForBlindPlatePlans_EmptyList() {
        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, 
            () -> qrCodeService.batchGenerateQRCodesForBlindPlatePlans(Arrays.asList()));
        
        assertEquals("盲板计划ID列表不能为空", exception.getMessage());
    }
    
    @Test
    void testGetQRCodeByContent_Success() {
        // 准备测试数据
        String qrCodeContent = "BLIND_PLATE_PLAN:test-plan-id:1234567890";
        when(blindPlatePlanRepository.selectById("test-plan-id")).thenReturn(testBlindPlatePlan);
        
        // 执行测试
        QRCodeDTO result = qrCodeService.getQRCodeByContent(qrCodeContent);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(qrCodeContent, result.getContent());
        assertEquals("test-plan-id", result.getBlindPlatePlanId());
        assertEquals("test-work-package-id", result.getWorkPackageId());
        assertEquals("BLIND_PLATE_PLAN", result.getType());
        assertEquals("ACTIVE", result.getStatus());
        
        // 验证方法调用
        verify(blindPlatePlanRepository).selectById("test-plan-id");
    }
    
    @Test
    void testGetQRCodeByContent_InvalidContent() {
        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, 
            () -> qrCodeService.getQRCodeByContent("INVALID_CONTENT"));
        
        assertEquals("无效的二维码内容", exception.getMessage());
    }
    
    @Test
    void testGetQRCodeByContent_EmptyContent() {
        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, 
            () -> qrCodeService.getQRCodeByContent(""));
        
        assertEquals("二维码内容不能为空", exception.getMessage());
    }
    
    @Test
    void testValidateQRCode_Valid() {
        // 准备测试数据
        String qrCodeContent = "BLIND_PLATE_PLAN:test-plan-id:1234567890";
        when(blindPlatePlanRepository.selectById("test-plan-id")).thenReturn(testBlindPlatePlan);
        
        // 执行测试
        Boolean result = qrCodeService.validateQRCode(qrCodeContent);
        
        // 验证结果
        assertTrue(result);
        
        // 验证方法调用
        verify(blindPlatePlanRepository).selectById("test-plan-id");
    }
    
    @Test
    void testValidateQRCode_Invalid() {
        // 执行测试
        Boolean result = qrCodeService.validateQRCode("INVALID_CONTENT");
        
        // 验证结果
        assertFalse(result);
    }
    
    @Test
    void testScanAndValidateQRCode_Success() {
        // 准备测试数据
        String qrCodeContent = "BLIND_PLATE_PLAN:test-plan-id:1234567890";
        when(blindPlatePlanRepository.selectById("test-plan-id")).thenReturn(testBlindPlatePlan);
        when(workPackageRepository.selectById("test-work-package-id")).thenReturn(testWorkPackage);
        
        // 执行测试
        Map<String, Object> result = qrCodeService.scanAndValidateQRCode(qrCodeContent, "test-user-id");
        
        // 验证结果
        assertNotNull(result);
        assertTrue((Boolean) result.get("success"));
        assertEquals("二维码验证成功", result.get("message"));
        assertNotNull(result.get("qrCode"));
        assertNotNull(result.get("blindPlatePlan"));
        assertNotNull(result.get("workPackage"));
        assertNotNull(result.get("scanTime"));
        
        // 验证方法调用
        verify(blindPlatePlanRepository, times(2)).selectById("test-plan-id");
        verify(workPackageRepository).selectById("test-work-package-id");
    }
    
    @Test
    void testScanAndValidateQRCode_InvalidQRCode() {
        // 执行测试
        Map<String, Object> result = qrCodeService.scanAndValidateQRCode("INVALID_CONTENT", "test-user-id");
        
        // 验证结果
        assertNotNull(result);
        assertFalse((Boolean) result.get("success"));
        assertEquals("无效的二维码", result.get("message"));
    }
    
    @Test
    void testGenerateQRCodeImage_Success() {
        // 执行测试
        byte[] result = qrCodeService.generateQRCodeImage("TEST_CONTENT", 200, 200);
        
        // 验证结果
        assertNotNull(result);
        assertTrue(result.length > 0);
        
        // 验证PNG文件头
        assertEquals((byte) 0x89, result[0]);
        assertEquals((byte) 0x50, result[1]);
        assertEquals((byte) 0x4E, result[2]);
        assertEquals((byte) 0x47, result[3]);
    }
    
    @Test
    void testGenerateQRCodeImageWithLabel_Success() {
        // 执行测试
        byte[] result = qrCodeService.generateQRCodeImageWithLabel("TEST_CONTENT", "测试标签", 200, 230);
        
        // 验证结果
        assertNotNull(result);
        assertTrue(result.length > 0);
        
        // 验证PNG文件头
        assertEquals((byte) 0x89, result[0]);
        assertEquals((byte) 0x50, result[1]);
        assertEquals((byte) 0x4E, result[2]);
        assertEquals((byte) 0x47, result[3]);
    }
    
    @Test
    void testBatchExportQRCodes_Excel() {
        // 准备测试数据
        when(blindPlatePlanRepository.selectById("test-plan-id")).thenReturn(testBlindPlatePlan);
        when(blindPlatePlanRepository.updateById(any(BlindPlatePlan.class))).thenReturn(1);
        
        QRCodeBatchExportRequest request = QRCodeBatchExportRequest.builder()
            .blindPlatePlanIds(Arrays.asList("test-plan-id"))
            .exportFormat("EXCEL")
            .includeLabel(true)
            .fileNamePrefix("测试导出")
            .exportUserId("test-user-id")
            .build();
        
        // 执行测试
        byte[] result = qrCodeService.batchExportQRCodes(request);
        
        // 验证结果
        assertNotNull(result);
        assertTrue(result.length > 0);
        
        // 验证方法调用
        verify(blindPlatePlanRepository).selectById("test-plan-id");
        verify(blindPlatePlanRepository).updateById(any(BlindPlatePlan.class));
    }
    
    @Test
    void testBatchExportQRCodes_ImageZip() {
        // 准备测试数据
        when(blindPlatePlanRepository.selectById("test-plan-id")).thenReturn(testBlindPlatePlan);
        when(blindPlatePlanRepository.updateById(any(BlindPlatePlan.class))).thenReturn(1);
        
        QRCodeBatchExportRequest request = QRCodeBatchExportRequest.builder()
            .blindPlatePlanIds(Arrays.asList("test-plan-id"))
            .exportFormat("IMAGE_ZIP")
            .imageWidth(150)
            .imageHeight(150)
            .includeLabel(true)
            .fileNamePrefix("测试图片导出")
            .exportUserId("test-user-id")
            .build();
        
        // 执行测试
        byte[] result = qrCodeService.batchExportQRCodes(request);
        
        // 验证结果
        assertNotNull(result);
        assertTrue(result.length > 0);
        
        // 验证ZIP文件头
        assertEquals((byte) 0x50, result[0]); // 'P'
        assertEquals((byte) 0x4B, result[1]); // 'K'
        
        // 验证方法调用
        verify(blindPlatePlanRepository).selectById("test-plan-id");
        verify(blindPlatePlanRepository).updateById(any(BlindPlatePlan.class));
    }
    
    @Test
    void testBatchExportQRCodes_UnsupportedFormat() {
        // 准备测试数据
        QRCodeBatchExportRequest request = QRCodeBatchExportRequest.builder()
            .blindPlatePlanIds(Arrays.asList("test-plan-id"))
            .exportFormat("UNSUPPORTED")
            .exportUserId("test-user-id")
            .build();
        
        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, 
            () -> qrCodeService.batchExportQRCodes(request));
        
        assertTrue(exception.getMessage().contains("不支持的导出格式"));
    }
    
    @Test
    void testRegenerateQRCodeForBlindPlatePlan_Success() {
        // 准备测试数据
        testBlindPlatePlan.setQrCode("OLD_QR_CODE_CONTENT");
        when(blindPlatePlanRepository.selectById("test-plan-id")).thenReturn(testBlindPlatePlan);
        when(blindPlatePlanRepository.updateById(any(BlindPlatePlan.class))).thenReturn(1);
        
        // 执行测试
        QRCodeDTO result = qrCodeService.regenerateQRCodeForBlindPlatePlan("test-plan-id");
        
        // 验证结果
        assertNotNull(result);
        assertNotNull(result.getContent());
        assertTrue(result.getContent().startsWith("BLIND_PLATE_PLAN:"));
        assertNotEquals("OLD_QR_CODE_CONTENT", result.getContent());
        assertEquals("test-plan-id", result.getBlindPlatePlanId());
        
        // 验证方法调用
        verify(blindPlatePlanRepository, times(2)).selectById("test-plan-id");
        verify(blindPlatePlanRepository, times(2)).updateById(any(BlindPlatePlan.class));
    }
    
    @Test
    void testDeleteQRCode_Success() {
        // 准备测试数据
        String qrCodeContent = "BLIND_PLATE_PLAN:test-plan-id:1234567890";
        testBlindPlatePlan.setQrCode(qrCodeContent);
        when(blindPlatePlanRepository.selectById("test-plan-id")).thenReturn(testBlindPlatePlan);
        when(blindPlatePlanRepository.updateById(any(BlindPlatePlan.class))).thenReturn(1);
        
        // 执行测试
        Boolean result = qrCodeService.deleteQRCode(qrCodeContent);
        
        // 验证结果
        assertTrue(result);
        
        // 验证方法调用
        verify(blindPlatePlanRepository).selectById("test-plan-id");
        verify(blindPlatePlanRepository).updateById(any(BlindPlatePlan.class));
    }
    
    @Test
    void testDeleteQRCode_InvalidContent() {
        // 执行测试
        Boolean result = qrCodeService.deleteQRCode("INVALID_CONTENT");
        
        // 验证结果
        assertFalse(result);
        
        // 验证方法调用
        verify(blindPlatePlanRepository, never()).selectById(anyString());
        verify(blindPlatePlanRepository, never()).updateById(any(BlindPlatePlan.class));
    }
    
    // ==================== 私有方法 ====================
    
    private void setupTestData() {
        testWorkPackage = new WorkPackage();
        testWorkPackage.setId("test-work-package-id");
        testWorkPackage.setPackageName("测试工作包");
        testWorkPackage.setPackageType("MAINTENANCE");
        testWorkPackage.setStatus("DRAFT");
        testWorkPackage.setCreatedAt(LocalDateTime.now());
        
        testBlindPlatePlan = createTestBlindPlatePlan("test-plan-id", "测试点位1", "INSTALL");
    }
    
    private BlindPlatePlan createTestBlindPlatePlan(String id, String pointName, String operationType) {
        BlindPlatePlan blindPlatePlan = new BlindPlatePlan();
        blindPlatePlan.setId(id);
        blindPlatePlan.setPlanNo("BP-TEST-001");
        blindPlatePlan.setWorkPackageId("test-work-package-id");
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
        blindPlatePlan.setCreatedBy("test-user-id");
        
        return blindPlatePlan;
    }
}