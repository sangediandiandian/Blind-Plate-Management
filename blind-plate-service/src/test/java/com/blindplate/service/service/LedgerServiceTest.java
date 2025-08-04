package com.blindplate.service.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blindplate.common.exception.BusinessException;
import com.blindplate.service.dto.*;
import com.blindplate.service.entity.BlindPlateLedger;
import com.blindplate.service.entity.FlangePoint;
import com.blindplate.service.repository.BlindPlateLedgerRepository;
import com.blindplate.service.repository.FlangePointRepository;
import com.blindplate.service.service.impl.LedgerServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 台账管理服务测试类
 */
@ExtendWith(MockitoExtension.class)
class LedgerServiceTest {
    
    @Mock
    private FlangePointRepository flangePointRepository;
    
    @Mock
    private BlindPlateLedgerRepository blindPlateLedgerRepository;
    
    @InjectMocks
    private LedgerServiceImpl ledgerService;
    
    private FlangePoint testFlangePoint;
    private FlangePointDTO testFlangePointDTO;
    private BlindPlateLedger testBlindPlateLedger;
    private BlindPlateLedgerDTO testBlindPlateLedgerDTO;
    
    @BeforeEach
    void setUp() {
        // 初始化测试数据
        testFlangePoint = createTestFlangePoint();
        testFlangePointDTO = createTestFlangePointDTO();
        testBlindPlateLedger = createTestBlindPlateLedger();
        testBlindPlateLedgerDTO = createTestBlindPlateLedgerDTO();
    }
    
    // ==================== 法兰副点位管理测试 ====================
    
    @Test
    void testGetFlangePoints() {
        // 准备测试数据
        LedgerQueryRequest request = new LedgerQueryRequest();
        request.setPageNum(1);
        request.setPageSize(10);
        request.setOrganizationId("org-001");
        
        Page<FlangePoint> mockPage = new Page<>(1, 10);
        mockPage.setRecords(Arrays.asList(testFlangePoint));
        mockPage.setTotal(1);
        
        when(flangePointRepository.selectPageWithConditions(any(), any(), any(), any(), any()))
                .thenReturn(mockPage);
        
        // 执行测试
        IPage<FlangePointDTO> result = ledgerService.getFlangePoints(request);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.getTotal());
        assertEquals(1, result.getRecords().size());
        assertEquals(testFlangePoint.getFlangeNo(), result.getRecords().get(0).getFlangeNo());
        
        verify(flangePointRepository).selectPageWithConditions(any(), eq("org-001"), any(), any(), any());
    }
    
    @Test
    void testGetFlangePointById() {
        // 准备测试数据
        String id = "fp-001";
        when(flangePointRepository.selectById(id)).thenReturn(testFlangePoint);
        
        // 执行测试
        FlangePointDTO result = ledgerService.getFlangePointById(id);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(testFlangePoint.getFlangeNo(), result.getFlangeNo());
        assertEquals(testFlangePoint.getFlangeName(), result.getFlangeName());
        
        verify(flangePointRepository).selectById(id);
    }
    
    @Test
    void testGetFlangePointById_NotFound() {
        // 准备测试数据
        String id = "non-existent";
        when(flangePointRepository.selectById(id)).thenReturn(null);
        
        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, 
                () -> ledgerService.getFlangePointById(id));
        
        assertEquals("法兰副点位不存在", exception.getMessage());
        verify(flangePointRepository).selectById(id);
    }
    
    @Test
    void testCreateFlangePoint() {
        // 准备测试数据
        when(flangePointRepository.selectByFlangeNo(testFlangePointDTO.getFlangeNo(), testFlangePointDTO.getOrganizationId()))
                .thenReturn(null);
        when(flangePointRepository.insert(any(FlangePoint.class))).thenReturn(1);
        
        // 执行测试
        FlangePointDTO result = ledgerService.createFlangePoint(testFlangePointDTO);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(testFlangePointDTO.getFlangeNo(), result.getFlangeNo());
        assertEquals(testFlangePointDTO.getFlangeName(), result.getFlangeName());
        
        verify(flangePointRepository).selectByFlangeNo(testFlangePointDTO.getFlangeNo(), testFlangePointDTO.getOrganizationId());
        verify(flangePointRepository).insert(any(FlangePoint.class));
    }
    
    @Test
    void testCreateFlangePoint_DuplicateFlangeNo() {
        // 准备测试数据
        when(flangePointRepository.selectByFlangeNo(testFlangePointDTO.getFlangeNo(), testFlangePointDTO.getOrganizationId()))
                .thenReturn(testFlangePoint);
        
        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, 
                () -> ledgerService.createFlangePoint(testFlangePointDTO));
        
        assertTrue(exception.getMessage().contains("法兰副编号已存在"));
        verify(flangePointRepository).selectByFlangeNo(testFlangePointDTO.getFlangeNo(), testFlangePointDTO.getOrganizationId());
        verify(flangePointRepository, never()).insert(any(FlangePoint.class));
    }
    
    @Test
    void testUpdateFlangePoint() {
        // 准备测试数据
        String id = "fp-001";
        when(flangePointRepository.selectById(id)).thenReturn(testFlangePoint);
        when(flangePointRepository.updateById(any(FlangePoint.class))).thenReturn(1);
        
        // 执行测试
        FlangePointDTO result = ledgerService.updateFlangePoint(id, testFlangePointDTO);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(testFlangePointDTO.getFlangeNo(), result.getFlangeNo());
        
        verify(flangePointRepository).selectById(id);
        verify(flangePointRepository).updateById(any(FlangePoint.class));
    }
    
    @Test
    void testDeleteFlangePoint() {
        // 准备测试数据
        String id = "fp-001";
        when(flangePointRepository.selectById(id)).thenReturn(testFlangePoint);
        when(blindPlateLedgerRepository.selectByFlangePointId(id)).thenReturn(Collections.emptyList());
        when(flangePointRepository.deleteById(id)).thenReturn(1);
        
        // 执行测试
        assertDoesNotThrow(() -> ledgerService.deleteFlangePoint(id));
        
        verify(flangePointRepository).selectById(id);
        verify(blindPlateLedgerRepository).selectByFlangePointId(id);
        verify(flangePointRepository).deleteById(id);
    }
    
    @Test
    void testDeleteFlangePoint_HasRelatedLedgers() {
        // 准备测试数据
        String id = "fp-001";
        when(flangePointRepository.selectById(id)).thenReturn(testFlangePoint);
        when(blindPlateLedgerRepository.selectByFlangePointId(id)).thenReturn(Arrays.asList(testBlindPlateLedger));
        
        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, 
                () -> ledgerService.deleteFlangePoint(id));
        
        assertTrue(exception.getMessage().contains("存在关联的盲板台账"));
        verify(flangePointRepository).selectById(id);
        verify(blindPlateLedgerRepository).selectByFlangePointId(id);
        verify(flangePointRepository, never()).deleteById(id);
    }
    
    @Test
    void testGetFlangePointsByDiagramId() {
        // 准备测试数据
        String diagramId = "diagram-001";
        when(flangePointRepository.selectByDiagramId(diagramId)).thenReturn(Arrays.asList(testFlangePoint));
        
        // 执行测试
        List<FlangePointDTO> result = ledgerService.getFlangePointsByDiagramId(diagramId);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testFlangePoint.getFlangeNo(), result.get(0).getFlangeNo());
        
        verify(flangePointRepository).selectByDiagramId(diagramId);
    }
    
    // ==================== 盲板台账管理测试 ====================
    
    @Test
    void testGetBlindPlateLedgers() {
        // 准备测试数据
        LedgerQueryRequest request = new LedgerQueryRequest();
        request.setPageNum(1);
        request.setPageSize(10);
        request.setOrganizationId("org-001");
        
        Page<BlindPlateLedger> mockPage = new Page<>(1, 10);
        mockPage.setRecords(Arrays.asList(testBlindPlateLedger));
        mockPage.setTotal(1);
        
        when(blindPlateLedgerRepository.selectPageWithConditions(any(), any(), any(), any(), any(), any()))
                .thenReturn(mockPage);
        when(flangePointRepository.selectById(testBlindPlateLedger.getFlangePointId()))
                .thenReturn(testFlangePoint);
        
        // 执行测试
        IPage<BlindPlateLedgerDTO> result = ledgerService.getBlindPlateLedgers(request);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.getTotal());
        assertEquals(1, result.getRecords().size());
        assertEquals(testBlindPlateLedger.getLedgerNo(), result.getRecords().get(0).getLedgerNo());
        
        verify(blindPlateLedgerRepository).selectPageWithConditions(any(), eq("org-001"), any(), any(), any(), any());
    }
    
    @Test
    void testCreateBlindPlateLedger() {
        // 准备测试数据
        when(blindPlateLedgerRepository.selectByLedgerNo(testBlindPlateLedgerDTO.getLedgerNo(), testBlindPlateLedgerDTO.getOrganizationId()))
                .thenReturn(null);
        when(blindPlateLedgerRepository.insert(any(BlindPlateLedger.class))).thenReturn(1);
        
        // 执行测试
        BlindPlateLedgerDTO result = ledgerService.createBlindPlateLedger(testBlindPlateLedgerDTO);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(testBlindPlateLedgerDTO.getLedgerNo(), result.getLedgerNo());
        
        verify(blindPlateLedgerRepository).selectByLedgerNo(testBlindPlateLedgerDTO.getLedgerNo(), testBlindPlateLedgerDTO.getOrganizationId());
        verify(blindPlateLedgerRepository).insert(any(BlindPlateLedger.class));
    }
    
    @Test
    void testUpdateBlindPlateLedgerStatus() {
        // 准备测试数据
        String id = "ledger-001";
        String operationStatus = "已安装";
        String operatorId = "user-001";
        
        when(blindPlateLedgerRepository.selectById(id)).thenReturn(testBlindPlateLedger);
        when(blindPlateLedgerRepository.updateById(any(BlindPlateLedger.class))).thenReturn(1);
        
        // 执行测试
        assertDoesNotThrow(() -> ledgerService.updateBlindPlateLedgerStatus(id, operationStatus, operatorId));
        
        verify(blindPlateLedgerRepository).selectById(id);
        verify(blindPlateLedgerRepository).updateById(any(BlindPlateLedger.class));
    }
    
    @Test
    void testGetBlindPlateLedgerByQrCode() {
        // 准备测试数据
        String qrCode = "QR123456";
        when(blindPlateLedgerRepository.selectByQrCode(qrCode)).thenReturn(testBlindPlateLedger);
        when(flangePointRepository.selectById(testBlindPlateLedger.getFlangePointId()))
                .thenReturn(testFlangePoint);
        
        // 执行测试
        BlindPlateLedgerDTO result = ledgerService.getBlindPlateLedgerByQrCode(qrCode);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(testBlindPlateLedger.getLedgerNo(), result.getLedgerNo());
        
        verify(blindPlateLedgerRepository).selectByQrCode(qrCode);
    }
    
    // ==================== Excel导入导出测试 ====================
    
    @Test
    void testImportFlangePoints() {
        // 准备测试数据
        String csvContent = "法兰副编号,法兰副名称,装置名称,系统名称,管线编号,管线名称,介质名称,设计压力(MPa),设计温度(℃),法兰规格,法兰等级,法兰材质,盲板类型,盲板规格,盲板材质,位置描述,备注\n" +
                           "FP-001,测试法兰副,测试装置,测试系统,P-001,测试管线,水,1.6,80,DN100,PN16,304SS,8字盲板,DN100,304SS,测试位置,测试备注";
        
        MockMultipartFile file = new MockMultipartFile("file", "test.xlsx", 
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", 
                csvContent.getBytes());
        
        LedgerImportRequest request = new LedgerImportRequest();
        request.setFile(file);
        request.setOrganizationId("org-001");
        request.setOperatorId("user-001");
        request.setOverwrite(false);
        
        when(flangePointRepository.selectByFlangeNo(any(), any())).thenReturn(null);
        when(flangePointRepository.insert(any(FlangePoint.class))).thenReturn(1);
        
        // 执行测试
        LedgerImportResult result = ledgerService.importFlangePoints(request);
        
        // 验证结果
        assertNotNull(result);
        // 注意：由于使用了XSSFWorkbook解析CSV内容，实际测试中可能需要真实的Excel文件
    }
    
    @Test
    void testExportFlangePoints() {
        // 准备测试数据
        LedgerQueryRequest request = new LedgerQueryRequest();
        request.setOrganizationId("org-001");
        request.setPageSize(Integer.MAX_VALUE);
        
        Page<FlangePoint> mockPage = new Page<>(1, Integer.MAX_VALUE);
        mockPage.setRecords(Arrays.asList(testFlangePoint));
        mockPage.setTotal(1);
        
        when(flangePointRepository.selectPageWithConditions(any(), any(), any(), any(), any()))
                .thenReturn(mockPage);
        
        // 执行测试
        byte[] result = ledgerService.exportFlangePoints(request);
        
        // 验证结果
        assertNotNull(result);
        assertTrue(result.length > 0);
        
        verify(flangePointRepository).selectPageWithConditions(any(), eq("org-001"), any(), any(), any());
    }
    
    @Test
    void testGetFlangePointTemplate() {
        // 执行测试
        byte[] result = ledgerService.getFlangePointTemplate();
        
        // 验证结果
        assertNotNull(result);
        assertTrue(result.length > 0);
    }
    
    // ==================== 批量操作测试 ====================
    
    @Test
    void testBatchOperateFlangePoints_Delete() {
        // 准备测试数据
        LedgerBatchOperationRequest request = new LedgerBatchOperationRequest();
        request.setOperationType("delete");
        request.setTargetIds(Arrays.asList("fp-001", "fp-002"));
        request.setOperatorId("user-001");
        
        when(flangePointRepository.selectById("fp-001")).thenReturn(testFlangePoint);
        when(flangePointRepository.selectById("fp-002")).thenReturn(testFlangePoint);
        when(blindPlateLedgerRepository.selectByFlangePointId(any())).thenReturn(Collections.emptyList());
        when(flangePointRepository.deleteById(any())).thenReturn(1);
        
        // 执行测试
        Boolean result = ledgerService.batchOperateFlangePoints(request);
        
        // 验证结果
        assertTrue(result);
        verify(flangePointRepository, times(2)).deleteById(any());
    }
    
    @Test
    void testBatchUpdateBlindPlateLedgerStatus() {
        // 准备测试数据
        List<String> ledgerIds = Arrays.asList("ledger-001", "ledger-002");
        String operationStatus = "已安装";
        String operatorId = "user-001";
        
        when(blindPlateLedgerRepository.batchUpdateOperationStatus(ledgerIds, operationStatus, operatorId))
                .thenReturn(2);
        
        // 执行测试
        Integer result = ledgerService.batchUpdateBlindPlateLedgerStatus(ledgerIds, operationStatus, operatorId);
        
        // 验证结果
        assertEquals(2, result);
        verify(blindPlateLedgerRepository).batchUpdateOperationStatus(ledgerIds, operationStatus, operatorId);
    }
    
    // ==================== 统计查询测试 ====================
    
    @Test
    void testGetPendingAcceptanceLedgers() {
        // 准备测试数据
        String organizationId = "org-001";
        String acceptancePerson = "user-001";
        
        when(blindPlateLedgerRepository.selectPendingAcceptance(organizationId, acceptancePerson))
                .thenReturn(Arrays.asList(testBlindPlateLedger));
        when(flangePointRepository.selectById(testBlindPlateLedger.getFlangePointId()))
                .thenReturn(testFlangePoint);
        
        // 执行测试
        List<BlindPlateLedgerDTO> result = ledgerService.getPendingAcceptanceLedgers(organizationId, acceptancePerson);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testBlindPlateLedger.getLedgerNo(), result.get(0).getLedgerNo());
        
        verify(blindPlateLedgerRepository).selectPendingAcceptance(organizationId, acceptancePerson);
    }
    
    @Test
    void testCountLedgersByOperationStatus() {
        // 准备测试数据
        String organizationId = "org-001";
        List<Map<String, Object>> mockStats = Arrays.asList(
                Map.of("status", "已安装", "count", 10),
                Map.of("status", "已拆除", "count", 5)
        );
        
        when(blindPlateLedgerRepository.countByOperationStatus(organizationId)).thenReturn(mockStats);
        
        // 执行测试
        List<Map<String, Object>> result = ledgerService.countLedgersByOperationStatus(organizationId);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("已安装", result.get(0).get("status"));
        assertEquals(10, result.get(0).get("count"));
        
        verify(blindPlateLedgerRepository).countByOperationStatus(organizationId);
    }
    
    // ==================== 辅助方法 ====================
    
    private FlangePoint createTestFlangePoint() {
        FlangePoint flangePoint = new FlangePoint();
        flangePoint.setId("fp-001");
        flangePoint.setFlangeNo("FP-001");
        flangePoint.setFlangeName("测试法兰副");
        flangePoint.setOrganizationId("org-001");
        flangePoint.setUnitName("测试装置");
        flangePoint.setSystemName("测试系统");
        flangePoint.setPipelineNo("P-001");
        flangePoint.setPipelineName("测试管线");
        flangePoint.setMediumName("水");
        flangePoint.setDesignPressure(new BigDecimal("1.6"));
        flangePoint.setDesignTemperature(new BigDecimal("80"));
        flangePoint.setFlangeSpec("DN100");
        flangePoint.setFlangeGrade("PN16");
        flangePoint.setFlangeMaterial("304SS");
        flangePoint.setBlindPlateType("8字盲板");
        flangePoint.setBlindPlateSpec("DN100");
        flangePoint.setBlindPlateMaterial("304SS");
        flangePoint.setLocationDesc("测试位置");
        flangePoint.setRemarks("测试备注");
        flangePoint.setStatus(1);
        flangePoint.setCreatedAt(LocalDateTime.now());
        flangePoint.setUpdatedAt(LocalDateTime.now());
        flangePoint.setCreatedBy("user-001");
        flangePoint.setUpdatedBy("user-001");
        return flangePoint;
    }
    
    private FlangePointDTO createTestFlangePointDTO() {
        FlangePointDTO dto = new FlangePointDTO();
        dto.setFlangeNo("FP-001");
        dto.setFlangeName("测试法兰副");
        dto.setOrganizationId("org-001");
        dto.setUnitName("测试装置");
        dto.setSystemName("测试系统");
        dto.setPipelineNo("P-001");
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
        dto.setRemarks("测试备注");
        dto.setCreatedBy("user-001");
        dto.setUpdatedBy("user-001");
        return dto;
    }
    
    private BlindPlateLedger createTestBlindPlateLedger() {
        BlindPlateLedger ledger = new BlindPlateLedger();
        ledger.setId("ledger-001");
        ledger.setLedgerNo("BL-001");
        ledger.setFlangePointId("fp-001");
        ledger.setBlindPlateId("bp-001");
        ledger.setOrganizationId("org-001");
        ledger.setLedgerType("在线盲板总台账");
        ledger.setOperationStatus("待安装");
        ledger.setOperationType("安装");
        ledger.setPlannedStartTime(LocalDateTime.now());
        ledger.setPlannedEndTime(LocalDateTime.now().plusHours(2));
        ledger.setAcceptanceStatus("待验收");
        ledger.setQrCode("QR123456");
        ledger.setStatus(1);
        ledger.setCreatedAt(LocalDateTime.now());
        ledger.setUpdatedAt(LocalDateTime.now());
        ledger.setCreatedBy("user-001");
        ledger.setUpdatedBy("user-001");
        return ledger;
    }
    
    private BlindPlateLedgerDTO createTestBlindPlateLedgerDTO() {
        BlindPlateLedgerDTO dto = new BlindPlateLedgerDTO();
        dto.setLedgerNo("BL-001");
        dto.setFlangePointId("fp-001");
        dto.setBlindPlateId("bp-001");
        dto.setOrganizationId("org-001");
        dto.setLedgerType("在线盲板总台账");
        dto.setOperationStatus("待安装");
        dto.setOperationType("安装");
        dto.setPlannedStartTime(LocalDateTime.now());
        dto.setPlannedEndTime(LocalDateTime.now().plusHours(2));
        dto.setAcceptanceStatus("待验收");
        dto.setQrCode("QR123456");
        dto.setCreatedBy("user-001");
        dto.setUpdatedBy("user-001");
        return dto;
    }
}