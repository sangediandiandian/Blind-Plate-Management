package com.blindplate.service.integration;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.blindplate.service.dto.*;
import com.blindplate.service.entity.BlindPlateLedger;
import com.blindplate.service.entity.FlangePoint;
import com.blindplate.service.repository.BlindPlateLedgerRepository;
import com.blindplate.service.repository.FlangePointRepository;
import com.blindplate.service.service.LedgerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 台账管理集成测试
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class LedgerManagementIntegrationTest {
    
    @Autowired
    private LedgerService ledgerService;
    
    @Autowired
    private FlangePointRepository flangePointRepository;
    
    @Autowired
    private BlindPlateLedgerRepository blindPlateLedgerRepository;
    
    private String testOrganizationId = "test-org-001";
    private String testUserId = "test-user-001";
    
    @BeforeEach
    void setUp() {
        // 清理测试数据
        cleanupTestData();
    }
    
    @Test
    void testFlangePointCompleteWorkflow() {
        // 1. 创建法兰副点位
        FlangePointDTO flangePointDTO = createTestFlangePointDTO();
        FlangePointDTO created = ledgerService.createFlangePoint(flangePointDTO);
        
        assertNotNull(created);
        assertNotNull(created.getId());
        assertEquals(flangePointDTO.getFlangeNo(), created.getFlangeNo());
        assertEquals(flangePointDTO.getFlangeName(), created.getFlangeName());
        
        // 2. 查询法兰副点位
        FlangePointDTO retrieved = ledgerService.getFlangePointById(created.getId());
        assertNotNull(retrieved);
        assertEquals(created.getFlangeNo(), retrieved.getFlangeNo());
        
        // 3. 更新法兰副点位
        retrieved.setFlangeName("更新后的法兰副名称");
        retrieved.setRemarks("更新后的备注");
        FlangePointDTO updated = ledgerService.updateFlangePoint(created.getId(), retrieved);
        
        assertEquals("更新后的法兰副名称", updated.getFlangeName());
        assertEquals("更新后的备注", updated.getRemarks());
        
        // 4. 分页查询法兰副点位
        LedgerQueryRequest queryRequest = new LedgerQueryRequest();
        queryRequest.setOrganizationId(testOrganizationId);
        queryRequest.setPageNum(1);
        queryRequest.setPageSize(10);
        
        IPage<FlangePointDTO> pageResult = ledgerService.getFlangePoints(queryRequest);
        assertNotNull(pageResult);
        assertTrue(pageResult.getTotal() >= 1);
        assertTrue(pageResult.getRecords().stream()
                .anyMatch(fp -> fp.getFlangeNo().equals(flangePointDTO.getFlangeNo())));
        
        // 5. 根据流程图ID查询
        List<FlangePointDTO> diagramFlangePoints = ledgerService.getFlangePointsByDiagramId("test-diagram-001");
        assertNotNull(diagramFlangePoints);
        assertEquals(1, diagramFlangePoints.size());
        
        // 6. 删除法兰副点位
        ledgerService.deleteFlangePoint(created.getId());
        
        // 验证删除成功
        assertThrows(Exception.class, () -> ledgerService.getFlangePointById(created.getId()));
    }
    
    @Test
    void testBlindPlateLedgerCompleteWorkflow() {
        // 先创建法兰副点位
        FlangePointDTO flangePointDTO = createTestFlangePointDTO();
        FlangePointDTO flangePoint = ledgerService.createFlangePoint(flangePointDTO);
        
        // 1. 创建盲板台账
        BlindPlateLedgerDTO ledgerDTO = createTestBlindPlateLedgerDTO();
        ledgerDTO.setFlangePointId(flangePoint.getId());
        BlindPlateLedgerDTO created = ledgerService.createBlindPlateLedger(ledgerDTO);
        
        assertNotNull(created);
        assertNotNull(created.getId());
        assertEquals(ledgerDTO.getLedgerNo(), created.getLedgerNo());
        assertEquals(ledgerDTO.getLedgerType(), created.getLedgerType());
        
        // 2. 查询盲板台账
        BlindPlateLedgerDTO retrieved = ledgerService.getBlindPlateLedgerById(created.getId());
        assertNotNull(retrieved);
        assertEquals(created.getLedgerNo(), retrieved.getLedgerNo());
        assertNotNull(retrieved.getFlangePoint()); // 验证关联的法兰副点位信息
        
        // 3. 更新盲板台账状态
        ledgerService.updateBlindPlateLedgerStatus(created.getId(), "已安装", testUserId);
        
        BlindPlateLedgerDTO statusUpdated = ledgerService.getBlindPlateLedgerById(created.getId());
        assertEquals("已安装", statusUpdated.getOperationStatus());
        assertNotNull(statusUpdated.getInstallTime());
        assertEquals(testUserId, statusUpdated.getInstallPerson());
        
        // 4. 分页查询盲板台账
        LedgerQueryRequest queryRequest = new LedgerQueryRequest();
        queryRequest.setOrganizationId(testOrganizationId);
        queryRequest.setOperationStatus("已安装");
        
        IPage<BlindPlateLedgerDTO> pageResult = ledgerService.getBlindPlateLedgers(queryRequest);
        assertNotNull(pageResult);
        assertTrue(pageResult.getTotal() >= 1);
        
        // 5. 根据法兰副点位ID查询台账
        List<BlindPlateLedgerDTO> flangePointLedgers = 
                ledgerService.getBlindPlateLedgersByFlangePointId(flangePoint.getId());
        assertNotNull(flangePointLedgers);
        assertEquals(1, flangePointLedgers.size());
        assertEquals(created.getLedgerNo(), flangePointLedgers.get(0).getLedgerNo());
        
        // 6. 根据二维码查询台账
        BlindPlateLedgerDTO qrCodeLedger = ledgerService.getBlindPlateLedgerByQrCode("QR123456");
        assertNotNull(qrCodeLedger);
        assertEquals(created.getLedgerNo(), qrCodeLedger.getLedgerNo());
    }
    
    @Test
    void testBatchOperations() {
        // 创建多个法兰副点位
        FlangePointDTO fp1 = createTestFlangePointDTO();
        fp1.setFlangeNo("FP-BATCH-001");
        FlangePointDTO created1 = ledgerService.createFlangePoint(fp1);
        
        FlangePointDTO fp2 = createTestFlangePointDTO();
        fp2.setFlangeNo("FP-BATCH-002");
        FlangePointDTO created2 = ledgerService.createFlangePoint(fp2);
        
        // 批量更新状态
        LedgerBatchOperationRequest batchRequest = new LedgerBatchOperationRequest();
        batchRequest.setOperationType("update_status");
        batchRequest.setTargetIds(Arrays.asList(created1.getId(), created2.getId()));
        batchRequest.setNewStatus("0"); // 禁用状态
        batchRequest.setOperatorId(testUserId);
        
        Boolean result = ledgerService.batchOperateFlangePoints(batchRequest);
        assertTrue(result);
        
        // 验证状态更新
        FlangePointDTO updated1 = ledgerService.getFlangePointById(created1.getId());
        FlangePointDTO updated2 = ledgerService.getFlangePointById(created2.getId());
        assertEquals(0, updated1.getStatus());
        assertEquals(0, updated2.getStatus());
        
        // 批量删除
        batchRequest.setOperationType("delete");
        result = ledgerService.batchOperateFlangePoints(batchRequest);
        assertTrue(result);
        
        // 验证删除成功
        assertThrows(Exception.class, () -> ledgerService.getFlangePointById(created1.getId()));
        assertThrows(Exception.class, () -> ledgerService.getFlangePointById(created2.getId()));
    }
    
    @Test
    void testBlindPlateLedgerBatchStatusUpdate() {
        // 创建法兰副点位
        FlangePointDTO flangePoint = ledgerService.createFlangePoint(createTestFlangePointDTO());
        
        // 创建多个盲板台账
        BlindPlateLedgerDTO ledger1 = createTestBlindPlateLedgerDTO();
        ledger1.setLedgerNo("BL-BATCH-001");
        ledger1.setFlangePointId(flangePoint.getId());
        BlindPlateLedgerDTO created1 = ledgerService.createBlindPlateLedger(ledger1);
        
        BlindPlateLedgerDTO ledger2 = createTestBlindPlateLedgerDTO();
        ledger2.setLedgerNo("BL-BATCH-002");
        ledger2.setFlangePointId(flangePoint.getId());
        BlindPlateLedgerDTO created2 = ledgerService.createBlindPlateLedger(ledger2);
        
        // 批量更新状态
        List<String> ledgerIds = Arrays.asList(created1.getId(), created2.getId());
        Integer updateCount = ledgerService.batchUpdateBlindPlateLedgerStatus(
                ledgerIds, "已安装", testUserId);
        
        assertEquals(2, updateCount);
        
        // 验证状态更新
        BlindPlateLedgerDTO updated1 = ledgerService.getBlindPlateLedgerById(created1.getId());
        BlindPlateLedgerDTO updated2 = ledgerService.getBlindPlateLedgerById(created2.getId());
        assertEquals("已安装", updated1.getOperationStatus());
        assertEquals("已安装", updated2.getOperationStatus());
    }
    
    @Test
    void testStatisticsAndQueries() {
        // 创建法兰副点位
        FlangePointDTO flangePoint = ledgerService.createFlangePoint(createTestFlangePointDTO());
        
        // 创建不同状态的盲板台账
        BlindPlateLedgerDTO ledger1 = createTestBlindPlateLedgerDTO();
        ledger1.setLedgerNo("BL-STAT-001");
        ledger1.setFlangePointId(flangePoint.getId());
        ledger1.setOperationStatus("已安装");
        ledger1.setAcceptanceStatus("待验收");
        ledgerService.createBlindPlateLedger(ledger1);
        
        BlindPlateLedgerDTO ledger2 = createTestBlindPlateLedgerDTO();
        ledger2.setLedgerNo("BL-STAT-002");
        ledger2.setFlangePointId(flangePoint.getId());
        ledger2.setOperationStatus("已拆除");
        ledger2.setAcceptanceStatus("已验收");
        ledgerService.createBlindPlateLedger(ledger2);
        
        // 测试操作状态统计
        List<Map<String, Object>> operationStats = 
                ledgerService.countLedgersByOperationStatus(testOrganizationId);
        assertNotNull(operationStats);
        assertTrue(operationStats.size() > 0);
        
        // 测试验收状态统计
        List<Map<String, Object>> acceptanceStats = 
                ledgerService.countLedgersByAcceptanceStatus(testOrganizationId);
        assertNotNull(acceptanceStats);
        assertTrue(acceptanceStats.size() > 0);
        
        // 测试待验收台账查询
        List<BlindPlateLedgerDTO> pendingLedgers = 
                ledgerService.getPendingAcceptanceLedgers(testOrganizationId, null);
        assertNotNull(pendingLedgers);
        assertTrue(pendingLedgers.stream()
                .anyMatch(l -> "待验收".equals(l.getAcceptanceStatus())));
    }
    
    @Test
    void testExcelExportFunctionality() {
        // 创建测试数据
        FlangePointDTO flangePoint = ledgerService.createFlangePoint(createTestFlangePointDTO());
        
        // 测试法兰副点位导出
        LedgerQueryRequest exportRequest = new LedgerQueryRequest();
        exportRequest.setOrganizationId(testOrganizationId);
        
        byte[] excelData = ledgerService.exportFlangePoints(exportRequest);
        assertNotNull(excelData);
        assertTrue(excelData.length > 0);
        
        // 测试盲板台账导出
        BlindPlateLedgerDTO ledger = createTestBlindPlateLedgerDTO();
        ledger.setFlangePointId(flangePoint.getId());
        ledgerService.createBlindPlateLedger(ledger);
        
        byte[] ledgerExcelData = ledgerService.exportBlindPlateLedgers(exportRequest);
        assertNotNull(ledgerExcelData);
        assertTrue(ledgerExcelData.length > 0);
    }
    
    @Test
    void testTemplateGeneration() {
        // 测试法兰副点位模板生成
        byte[] flangePointTemplate = ledgerService.getFlangePointTemplate();
        assertNotNull(flangePointTemplate);
        assertTrue(flangePointTemplate.length > 0);
        
        // 测试盲板台账模板生成
        byte[] ledgerTemplate = ledgerService.getBlindPlateLedgerTemplate();
        assertNotNull(ledgerTemplate);
        assertTrue(ledgerTemplate.length > 0);
    }
    
    @Test
    void testDataValidationAndConstraints() {
        // 测试法兰副编号唯一性约束
        FlangePointDTO fp1 = createTestFlangePointDTO();
        fp1.setFlangeNo("DUPLICATE-FP-001");
        ledgerService.createFlangePoint(fp1);
        
        FlangePointDTO fp2 = createTestFlangePointDTO();
        fp2.setFlangeNo("DUPLICATE-FP-001"); // 相同编号
        
        assertThrows(Exception.class, () -> ledgerService.createFlangePoint(fp2));
        
        // 测试台账编号唯一性约束
        FlangePointDTO flangePoint = ledgerService.createFlangePoint(createTestFlangePointDTO());
        
        BlindPlateLedgerDTO ledger1 = createTestBlindPlateLedgerDTO();
        ledger1.setLedgerNo("DUPLICATE-BL-001");
        ledger1.setFlangePointId(flangePoint.getId());
        ledgerService.createBlindPlateLedger(ledger1);
        
        BlindPlateLedgerDTO ledger2 = createTestBlindPlateLedgerDTO();
        ledger2.setLedgerNo("DUPLICATE-BL-001"); // 相同编号
        ledger2.setFlangePointId(flangePoint.getId());
        
        assertThrows(Exception.class, () -> ledgerService.createBlindPlateLedger(ledger2));
    }
    
    @Test
    void testCascadeDeleteConstraints() {
        // 创建法兰副点位和关联的盲板台账
        FlangePointDTO flangePoint = ledgerService.createFlangePoint(createTestFlangePointDTO());
        
        BlindPlateLedgerDTO ledger = createTestBlindPlateLedgerDTO();
        ledger.setFlangePointId(flangePoint.getId());
        ledgerService.createBlindPlateLedger(ledger);
        
        // 尝试删除有关联台账的法兰副点位，应该失败
        assertThrows(Exception.class, () -> ledgerService.deleteFlangePoint(flangePoint.getId()));
        
        // 先删除台账，再删除法兰副点位应该成功
        ledgerService.deleteBlindPlateLedger(ledger.getId());
        assertDoesNotThrow(() -> ledgerService.deleteFlangePoint(flangePoint.getId()));
    }
    
    // ==================== 辅助方法 ====================
    
    private FlangePointDTO createTestFlangePointDTO() {
        FlangePointDTO dto = new FlangePointDTO();
        dto.setFlangeNo("FP-TEST-" + System.currentTimeMillis());
        dto.setFlangeName("测试法兰副");
        dto.setOrganizationId(testOrganizationId);
        dto.setUnitName("测试装置");
        dto.setSystemName("测试系统");
        dto.setPipelineNo("P-TEST-001");
        dto.setPipelineName("测试管线");
        dto.setMediumName("水");
        dto.setDesignPressure(new BigDecimal("1.6"));
        dto.setDesignTemperature(new BigDecimal("80"));
        dto.setFlangeSpec("DN100");
        dto.setFlangeGrade("PN16");
        dto.setFlangeMaterial("304SS");
        dto.setBlindPlateType("8字盲板");
        dto.setBlindPlateSpec("DN100");
        dto.setBlindPlateMaterial("304SS");
        dto.setLocationDesc("测试位置");
        dto.setCoordinateX(new BigDecimal("100.5"));
        dto.setCoordinateY(new BigDecimal("200.5"));
        dto.setDiagramId("test-diagram-001");
        dto.setElementId("test-element-001");
        dto.setRemarks("测试备注");
        dto.setCreatedBy(testUserId);
        dto.setUpdatedBy(testUserId);
        return dto;
    }
    
    private BlindPlateLedgerDTO createTestBlindPlateLedgerDTO() {
        BlindPlateLedgerDTO dto = new BlindPlateLedgerDTO();
        dto.setLedgerNo("BL-TEST-" + System.currentTimeMillis());
        dto.setOrganizationId(testOrganizationId);
        dto.setLedgerType("在线盲板总台账");
        dto.setOperationStatus("待安装");
        dto.setOperationType("安装");
        dto.setPlannedStartTime(LocalDateTime.now());
        dto.setPlannedEndTime(LocalDateTime.now().plusHours(2));
        dto.setAcceptanceStatus("待验收");
        dto.setAcceptancePerson(testUserId);
        dto.setQrCode("QR123456");
        dto.setWorkPackageId("test-work-package-001");
        dto.setOperationPlanId("test-operation-plan-001");
        dto.setRemarks("测试台账备注");
        dto.setCreatedBy(testUserId);
        dto.setUpdatedBy(testUserId);
        return dto;
    }
    
    private void cleanupTestData() {
        // 清理测试数据，避免测试间相互影响
        try {
            // 这里可以添加清理逻辑，但由于使用了@Transactional，测试结束后会自动回滚
        } catch (Exception e) {
            // 忽略清理异常
        }
    }
}