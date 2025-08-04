package com.blindplate.web.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blindplate.service.dto.*;
import com.blindplate.service.service.LedgerService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 台账管理控制器测试类
 */
@WebMvcTest(LedgerController.class)
class LedgerControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private LedgerService ledgerService;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    private FlangePointDTO testFlangePointDTO;
    private BlindPlateLedgerDTO testBlindPlateLedgerDTO;
    
    @BeforeEach
    void setUp() {
        testFlangePointDTO = createTestFlangePointDTO();
        testBlindPlateLedgerDTO = createTestBlindPlateLedgerDTO();
    }
    
    // ==================== 法兰副点位管理测试 ====================
    
    @Test
    void testGetFlangePoints() throws Exception {
        // 准备测试数据
        Page<FlangePointDTO> mockPage = new Page<>(1, 10);
        mockPage.setRecords(Arrays.asList(testFlangePointDTO));
        mockPage.setTotal(1);
        
        when(ledgerService.getFlangePoints(any(LedgerQueryRequest.class))).thenReturn(mockPage);
        
        // 执行测试
        mockMvc.perform(get("/api/ledger/flange-points")
                .param("organizationId", "org-001")
                .param("pageNum", "1")
                .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].flangeNo").value(testFlangePointDTO.getFlangeNo()));
        
        verify(ledgerService).getFlangePoints(any(LedgerQueryRequest.class));
    }
    
    @Test
    void testGetFlangePointById() throws Exception {
        // 准备测试数据
        String id = "fp-001";
        when(ledgerService.getFlangePointById(id)).thenReturn(testFlangePointDTO);
        
        // 执行测试
        mockMvc.perform(get("/api/ledger/flange-points/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.flangeNo").value(testFlangePointDTO.getFlangeNo()))
                .andExpect(jsonPath("$.data.flangeName").value(testFlangePointDTO.getFlangeName()));
        
        verify(ledgerService).getFlangePointById(id);
    }
    
    @Test
    void testCreateFlangePoint() throws Exception {
        // 准备测试数据
        testFlangePointDTO.setId("fp-001");
        when(ledgerService.createFlangePoint(any(FlangePointDTO.class))).thenReturn(testFlangePointDTO);
        
        // 执行测试
        mockMvc.perform(post("/api/ledger/flange-points")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testFlangePointDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value("fp-001"))
                .andExpect(jsonPath("$.data.flangeNo").value(testFlangePointDTO.getFlangeNo()));
        
        verify(ledgerService).createFlangePoint(any(FlangePointDTO.class));
    }
    
    @Test
    void testUpdateFlangePoint() throws Exception {
        // 准备测试数据
        String id = "fp-001";
        testFlangePointDTO.setId(id);
        testFlangePointDTO.setFlangeName("更新后的法兰副名称");
        
        when(ledgerService.updateFlangePoint(eq(id), any(FlangePointDTO.class))).thenReturn(testFlangePointDTO);
        
        // 执行测试
        mockMvc.perform(put("/api/ledger/flange-points/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testFlangePointDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.flangeName").value("更新后的法兰副名称"));
        
        verify(ledgerService).updateFlangePoint(eq(id), any(FlangePointDTO.class));
    }
    
    @Test
    void testDeleteFlangePoint() throws Exception {
        // 准备测试数据
        String id = "fp-001";
        doNothing().when(ledgerService).deleteFlangePoint(id);
        
        // 执行测试
        mockMvc.perform(delete("/api/ledger/flange-points/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
        
        verify(ledgerService).deleteFlangePoint(id);
    }
    
    @Test
    void testBatchDeleteFlangePoints() throws Exception {
        // 准备测试数据
        List<String> ids = Arrays.asList("fp-001", "fp-002");
        doNothing().when(ledgerService).batchDeleteFlangePoints(ids);
        
        // 执行测试
        mockMvc.perform(delete("/api/ledger/flange-points/batch")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(ids)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
        
        verify(ledgerService).batchDeleteFlangePoints(ids);
    }
    
    @Test
    void testGetFlangePointsByDiagramId() throws Exception {
        // 准备测试数据
        String diagramId = "diagram-001";
        when(ledgerService.getFlangePointsByDiagramId(diagramId))
                .thenReturn(Arrays.asList(testFlangePointDTO));
        
        // 执行测试
        mockMvc.perform(get("/api/ledger/flange-points/by-diagram/{diagramId}", diagramId))
                .andExpect(status().isOk())
                .andExpected(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].flangeNo").value(testFlangePointDTO.getFlangeNo()));
        
        verify(ledgerService).getFlangePointsByDiagramId(diagramId);
    }
    
    // ==================== 盲板台账管理测试 ====================
    
    @Test
    void testGetBlindPlateLedgers() throws Exception {
        // 准备测试数据
        Page<BlindPlateLedgerDTO> mockPage = new Page<>(1, 10);
        mockPage.setRecords(Arrays.asList(testBlindPlateLedgerDTO));
        mockPage.setTotal(1);
        
        when(ledgerService.getBlindPlateLedgers(any(LedgerQueryRequest.class))).thenReturn(mockPage);
        
        // 执行测试
        mockMvc.perform(get("/api/ledger/blind-plate-ledgers")
                .param("organizationId", "org-001")
                .param("pageNum", "1")
                .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].ledgerNo").value(testBlindPlateLedgerDTO.getLedgerNo()));
        
        verify(ledgerService).getBlindPlateLedgers(any(LedgerQueryRequest.class));
    }
    
    @Test
    void testCreateBlindPlateLedger() throws Exception {
        // 准备测试数据
        testBlindPlateLedgerDTO.setId("ledger-001");
        when(ledgerService.createBlindPlateLedger(any(BlindPlateLedgerDTO.class)))
                .thenReturn(testBlindPlateLedgerDTO);
        
        // 执行测试
        mockMvc.perform(post("/api/ledger/blind-plate-ledgers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testBlindPlateLedgerDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value("ledger-001"))
                .andExpect(jsonPath("$.data.ledgerNo").value(testBlindPlateLedgerDTO.getLedgerNo()));
        
        verify(ledgerService).createBlindPlateLedger(any(BlindPlateLedgerDTO.class));
    }
    
    @Test
    void testUpdateBlindPlateLedgerStatus() throws Exception {
        // 准备测试数据
        String id = "ledger-001";
        String operationStatus = "已安装";
        String operatorId = "user-001";
        
        doNothing().when(ledgerService).updateBlindPlateLedgerStatus(id, operationStatus, operatorId);
        
        // 执行测试
        mockMvc.perform(put("/api/ledger/blind-plate-ledgers/{id}/status", id)
                .param("operationStatus", operationStatus)
                .param("operatorId", operatorId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
        
        verify(ledgerService).updateBlindPlateLedgerStatus(id, operationStatus, operatorId);
    }
    
    @Test
    void testGetBlindPlateLedgerByQrCode() throws Exception {
        // 准备测试数据
        String qrCode = "QR123456";
        when(ledgerService.getBlindPlateLedgerByQrCode(qrCode)).thenReturn(testBlindPlateLedgerDTO);
        
        // 执行测试
        mockMvc.perform(get("/api/ledger/blind-plate-ledgers/by-qr-code/{qrCode}", qrCode))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.ledgerNo").value(testBlindPlateLedgerDTO.getLedgerNo()));
        
        verify(ledgerService).getBlindPlateLedgerByQrCode(qrCode);
    }
    
    // ==================== Excel导入导出测试 ====================
    
    @Test
    void testImportFlangePoints() throws Exception {
        // 准备测试数据
        MockMultipartFile file = new MockMultipartFile(
                "file", "test.xlsx", 
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                "test content".getBytes());
        
        LedgerImportResult importResult = new LedgerImportResult();
        importResult.setSuccess(true);
        importResult.setTotalCount(1);
        importResult.setSuccessCount(1);
        importResult.setFailureCount(0);
        
        when(ledgerService.importFlangePoints(any(LedgerImportRequest.class))).thenReturn(importResult);
        
        // 执行测试
        mockMvc.perform(multipart("/api/ledger/flange-points/import")
                .file(file)
                .param("organizationId", "org-001")
                .param("operatorId", "user-001")
                .param("overwrite", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.success").value(true))
                .andExpect(jsonPath("$.data.totalCount").value(1))
                .andExpect(jsonPath("$.data.successCount").value(1));
        
        verify(ledgerService).importFlangePoints(any(LedgerImportRequest.class));
    }
    
    @Test
    void testExportFlangePoints() throws Exception {
        // 准备测试数据
        byte[] excelData = "Excel content".getBytes();
        when(ledgerService.exportFlangePoints(any(LedgerQueryRequest.class))).thenReturn(excelData);
        
        // 执行测试
        mockMvc.perform(get("/api/ledger/flange-points/export")
                .param("organizationId", "org-001"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", 
                        org.hamcrest.Matchers.containsString("attachment")))
                .andExpect(content().contentType(MediaType.APPLICATION_OCTET_STREAM))
                .andExpect(content().bytes(excelData));
        
        verify(ledgerService).exportFlangePoints(any(LedgerQueryRequest.class));
    }
    
    @Test
    void testGetFlangePointTemplate() throws Exception {
        // 准备测试数据
        byte[] templateData = "Template content".getBytes();
        when(ledgerService.getFlangePointTemplate()).thenReturn(templateData);
        
        // 执行测试
        mockMvc.perform(get("/api/ledger/flange-points/template"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", 
                        org.hamcrest.Matchers.containsString("attachment")))
                .andExpect(content().contentType(MediaType.APPLICATION_OCTET_STREAM))
                .andExpect(content().bytes(templateData));
        
        verify(ledgerService).getFlangePointTemplate();
    }
    
    // ==================== 批量操作测试 ====================
    
    @Test
    void testBatchOperateFlangePoints() throws Exception {
        // 准备测试数据
        LedgerBatchOperationRequest request = new LedgerBatchOperationRequest();
        request.setOperationType("update_status");
        request.setTargetIds(Arrays.asList("fp-001", "fp-002"));
        request.setNewStatus("0");
        request.setOperatorId("user-001");
        
        when(ledgerService.batchOperateFlangePoints(any(LedgerBatchOperationRequest.class)))
                .thenReturn(true);
        
        // 执行测试
        mockMvc.perform(post("/api/ledger/flange-points/batch-operation")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").value(true));
        
        verify(ledgerService).batchOperateFlangePoints(any(LedgerBatchOperationRequest.class));
    }
    
    @Test
    void testBatchUpdateBlindPlateLedgerStatus() throws Exception {
        // 准备测试数据
        List<String> ledgerIds = Arrays.asList("ledger-001", "ledger-002");
        String operationStatus = "已安装";
        String operatorId = "user-001";
        
        when(ledgerService.batchUpdateBlindPlateLedgerStatus(ledgerIds, operationStatus, operatorId))
                .thenReturn(2);
        
        // 执行测试
        mockMvc.perform(put("/api/ledger/blind-plate-ledgers/batch-status")
                .param("ledgerIds", "ledger-001", "ledger-002")
                .param("operationStatus", operationStatus)
                .param("operatorId", operatorId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").value(2));
        
        verify(ledgerService).batchUpdateBlindPlateLedgerStatus(ledgerIds, operationStatus, operatorId);
    }
    
    // ==================== 统计查询测试 ====================
    
    @Test
    void testGetPendingAcceptanceLedgers() throws Exception {
        // 准备测试数据
        String organizationId = "org-001";
        String acceptancePerson = "user-001";
        
        when(ledgerService.getPendingAcceptanceLedgers(organizationId, acceptancePerson))
                .thenReturn(Arrays.asList(testBlindPlateLedgerDTO));
        
        // 执行测试
        mockMvc.perform(get("/api/ledger/blind-plate-ledgers/pending-acceptance")
                .param("organizationId", organizationId)
                .param("acceptancePerson", acceptancePerson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].ledgerNo").value(testBlindPlateLedgerDTO.getLedgerNo()));
        
        verify(ledgerService).getPendingAcceptanceLedgers(organizationId, acceptancePerson);
    }
    
    @Test
    void testCountLedgersByOperationStatus() throws Exception {
        // 准备测试数据
        String organizationId = "org-001";
        List<Map<String, Object>> stats = Arrays.asList(
                Map.of("status", "已安装", "count", 10),
                Map.of("status", "已拆除", "count", 5)
        );
        
        when(ledgerService.countLedgersByOperationStatus(organizationId)).thenReturn(stats);
        
        // 执行测试
        mockMvc.perform(get("/api/ledger/blind-plate-ledgers/count-by-operation-status")
                .param("organizationId", organizationId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].status").value("已安装"))
                .andExpect(jsonPath("$.data[0].count").value(10));
        
        verify(ledgerService).countLedgersByOperationStatus(organizationId);
    }
    
    @Test
    void testGetOverdueLedgers() throws Exception {
        // 准备测试数据
        String organizationId = "org-001";
        when(ledgerService.getOverdueLedgers(organizationId))
                .thenReturn(Arrays.asList(testBlindPlateLedgerDTO));
        
        // 执行测试
        mockMvc.perform(get("/api/ledger/blind-plate-ledgers/overdue")
                .param("organizationId", organizationId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].ledgerNo").value(testBlindPlateLedgerDTO.getLedgerNo()));
        
        verify(ledgerService).getOverdueLedgers(organizationId);
    }
    
    // ==================== 辅助方法 ====================
    
    private FlangePointDTO createTestFlangePointDTO() {
        FlangePointDTO dto = new FlangePointDTO();
        dto.setFlangeNo("FP-TEST-001");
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
        dto.setStatus(1);
        dto.setCreatedAt(LocalDateTime.now());
        dto.setUpdatedAt(LocalDateTime.now());
        dto.setCreatedBy("user-001");
        dto.setUpdatedBy("user-001");
        return dto;
    }
    
    private BlindPlateLedgerDTO createTestBlindPlateLedgerDTO() {
        BlindPlateLedgerDTO dto = new BlindPlateLedgerDTO();
        dto.setLedgerNo("BL-TEST-001");
        dto.setFlangePointId("fp-001");
        dto.setBlindPlateId("bp-001");
        dto.setOrganizationId("org-001");
        dto.setLedgerType("在线盲板总台账");
        dto.setOperationStatus("待安装");
        dto.setOperationType("安装");
        dto.setPlannedStartTime(LocalDateTime.now());
        dto.setPlannedEndTime(LocalDateTime.now().plusHours(2));
        dto.setAcceptanceStatus("待验收");
        dto.setAcceptancePerson("user-001");
        dto.setQrCode("QR123456");
        dto.setWorkPackageId("work-package-001");
        dto.setOperationPlanId("operation-plan-001");
        dto.setRemarks("测试台账备注");
        dto.setStatus(1);
        dto.setCreatedAt(LocalDateTime.now());
        dto.setUpdatedAt(LocalDateTime.now());
        dto.setCreatedBy("user-001");
        dto.setUpdatedBy("user-001");
        return dto;
    }
}