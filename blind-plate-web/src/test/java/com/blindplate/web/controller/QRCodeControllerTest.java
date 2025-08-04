package com.blindplate.web.controller;

import com.blindplate.service.dto.QRCodeBatchExportRequest;
import com.blindplate.service.dto.QRCodeDTO;
import com.blindplate.service.service.QRCodeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 二维码控制器测试
 */
@WebMvcTest(QRCodeController.class)
public class QRCodeControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private QRCodeService qrCodeService;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    private QRCodeDTO testQRCodeDTO;
    
    @BeforeEach
    void setUp() {
        setupTestData();
    }
    
    @Test
    void testGenerateQRCodeForBlindPlatePlan() throws Exception {
        // 准备测试数据
        when(qrCodeService.generateQRCodeForBlindPlatePlan("test-plan-id")).thenReturn(testQRCodeDTO);
        
        // 执行测试
        mockMvc.perform(post("/api/qrcode/generate/test-plan-id"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.content").value("BLIND_PLATE_PLAN:test-plan-id:1234567890"))
            .andExpect(jsonPath("$.data.blindPlatePlanId").value("test-plan-id"))
            .andExpect(jsonPath("$.data.workPackageId").value("test-work-package-id"))
            .andExpect(jsonPath("$.data.type").value("BLIND_PLATE_PLAN"))
            .andExpect(jsonPath("$.data.status").value("ACTIVE"))
            .andExpected(jsonPath("$.data.label").value("测试点位1 - INSTALL"))
            .andExpect(jsonPath("$.data.width").value(200))
            .andExpect(jsonPath("$.data.height").value(200));
    }
    
    @Test
    void testBatchGenerateQRCodesForBlindPlatePlans() throws Exception {
        // 准备测试数据
        QRCodeDTO qrCode2 = QRCodeDTO.builder()
            .content("BLIND_PLATE_PLAN:test-plan-id-2:1234567891")
            .blindPlatePlanId("test-plan-id-2")
            .workPackageId("test-work-package-id")
            .type("BLIND_PLATE_PLAN")
            .status("ACTIVE")
            .label("测试点位2 - REMOVE")
            .width(200)
            .height(200)
            .generatedAt(LocalDateTime.now())
            .build();
        
        List<QRCodeDTO> qrCodes = Arrays.asList(testQRCodeDTO, qrCode2);
        List<String> planIds = Arrays.asList("test-plan-id", "test-plan-id-2");
        
        when(qrCodeService.batchGenerateQRCodesForBlindPlatePlans(planIds)).thenReturn(qrCodes);
        
        // 执行测试
        mockMvc.perform(post("/api/qrcode/batch-generate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(planIds)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data").isArray())
            .andExpect(jsonPath("$.data.length()").value(2))
            .andExpect(jsonPath("$.data[0].blindPlatePlanId").value("test-plan-id"))
            .andExpect(jsonPath("$.data[1].blindPlatePlanId").value("test-plan-id-2"));
    }
    
    @Test
    void testGetQRCodeByContent() throws Exception {
        // 准备测试数据
        String qrCodeContent = "BLIND_PLATE_PLAN:test-plan-id:1234567890";
        when(qrCodeService.getQRCodeByContent(qrCodeContent)).thenReturn(testQRCodeDTO);
        
        // 执行测试
        mockMvc.perform(get("/api/qrcode/info")
                .param("content", qrCodeContent))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.content").value(qrCodeContent))
            .andExpect(jsonPath("$.data.blindPlatePlanId").value("test-plan-id"));
    }
    
    @Test
    void testValidateQRCode() throws Exception {
        // 准备测试数据
        String qrCodeContent = "BLIND_PLATE_PLAN:test-plan-id:1234567890";
        when(qrCodeService.validateQRCode(qrCodeContent)).thenReturn(true);
        
        // 执行测试
        mockMvc.perform(post("/api/qrcode/validate")
                .param("content", qrCodeContent))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data").value(true));
    }
    
    @Test
    void testScanAndValidateQRCode() throws Exception {
        // 准备测试数据
        String qrCodeContent = "BLIND_PLATE_PLAN:test-plan-id:1234567890";
        String scanUserId = "test-user-id";
        
        Map<String, Object> scanResult = new HashMap<>();
        scanResult.put("success", true);
        scanResult.put("message", "二维码验证成功");
        scanResult.put("qrCode", testQRCodeDTO);
        scanResult.put("scanTime", LocalDateTime.now());
        
        when(qrCodeService.scanAndValidateQRCode(qrCodeContent, scanUserId)).thenReturn(scanResult);
        
        // 执行测试
        mockMvc.perform(post("/api/qrcode/scan")
                .param("content", qrCodeContent)
                .param("scanUserId", scanUserId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.success").value(true))
            .andExpect(jsonPath("$.data.message").value("二维码验证成功"));
    }
    
    @Test
    void testGetQRCodesByWorkPackageId() throws Exception {
        // 准备测试数据
        List<QRCodeDTO> qrCodes = Arrays.asList(testQRCodeDTO);
        when(qrCodeService.getQRCodesByWorkPackageId("test-work-package-id")).thenReturn(qrCodes);
        
        // 执行测试
        mockMvc.perform(get("/api/qrcode/work-package/test-work-package-id"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data").isArray())
            .andExpect(jsonPath("$.data.length()").value(1))
            .andExpect(jsonPath("$.data[0].workPackageId").value("test-work-package-id"));
    }
    
    @Test
    void testGenerateQRCodeImage() throws Exception {
        // 准备测试数据
        byte[] imageBytes = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47}; // PNG header
        String content = "TEST_CONTENT";
        
        when(qrCodeService.generateQRCodeImage(content, 200, 200)).thenReturn(imageBytes);
        
        // 执行测试
        mockMvc.perform(get("/api/qrcode/image")
                .param("content", content)
                .param("width", "200")
                .param("height", "200"))
            .andExpect(status().isOk())
            .andExpect(header().string("Content-Type", "image/png"))
            .andExpect(header().string("Content-Length", "4"))
            .andExpect(content().bytes(imageBytes));
    }
    
    @Test
    void testGenerateQRCodeImageWithLabel() throws Exception {
        // 准备测试数据
        byte[] imageBytes = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47}; // PNG header
        String content = "TEST_CONTENT";
        String label = "测试标签";
        
        when(qrCodeService.generateQRCodeImageWithLabel(content, label, 200, 230)).thenReturn(imageBytes);
        
        // 执行测试
        mockMvc.perform(get("/api/qrcode/image-with-label")
                .param("content", content)
                .param("label", label)
                .param("width", "200")
                .param("height", "230"))
            .andExpect(status().isOk())
            .andExpect(header().string("Content-Type", "image/png"))
            .andExpect(header().string("Content-Length", "4"))
            .andExpect(content().bytes(imageBytes));
    }
    
    @Test
    void testBatchExportQRCodes() throws Exception {
        // 准备测试数据
        QRCodeBatchExportRequest request = QRCodeBatchExportRequest.builder()
            .blindPlatePlanIds(Arrays.asList("test-plan-id"))
            .exportFormat("EXCEL")
            .includeLabel(true)
            .fileNamePrefix("测试导出")
            .exportUserId("test-user-id")
            .build();
        
        byte[] excelBytes = new byte[]{0x50, 0x4B}; // ZIP header (Excel is ZIP format)
        
        when(qrCodeService.batchExportQRCodes(any(QRCodeBatchExportRequest.class))).thenReturn(excelBytes);
        
        // 执行测试
        mockMvc.perform(post("/api/qrcode/batch-export")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(header().string("Content-Type", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .andExpect(header().exists("Content-Disposition"))
            .andExpect(content().bytes(excelBytes));
    }
    
    @Test
    void testRegenerateQRCodeForBlindPlatePlan() throws Exception {
        // 准备测试数据
        QRCodeDTO newQRCode = QRCodeDTO.builder()
            .content("BLIND_PLATE_PLAN:test-plan-id:9876543210")
            .blindPlatePlanId("test-plan-id")
            .workPackageId("test-work-package-id")
            .type("BLIND_PLATE_PLAN")
            .status("ACTIVE")
            .label("测试点位1 - INSTALL")
            .width(200)
            .height(200)
            .generatedAt(LocalDateTime.now())
            .build();
        
        when(qrCodeService.regenerateQRCodeForBlindPlatePlan("test-plan-id")).thenReturn(newQRCode);
        
        // 执行测试
        mockMvc.perform(post("/api/qrcode/regenerate/test-plan-id"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.content").value("BLIND_PLATE_PLAN:test-plan-id:9876543210"))
            .andExpect(jsonPath("$.data.blindPlatePlanId").value("test-plan-id"));
    }
    
    @Test
    void testUpdateQRCodeStatus() throws Exception {
        // 准备测试数据
        String content = "BLIND_PLATE_PLAN:test-plan-id:1234567890";
        String status = "INACTIVE";
        
        when(qrCodeService.updateQRCodeStatus(content, status)).thenReturn(true);
        
        // 执行测试
        mockMvc.perform(put("/api/qrcode/status")
                .param("content", content)
                .param("status", status))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data").value(true));
    }
    
    @Test
    void testDeleteQRCode() throws Exception {
        // 准备测试数据
        String content = "BLIND_PLATE_PLAN:test-plan-id:1234567890";
        
        when(qrCodeService.deleteQRCode(content)).thenReturn(true);
        
        // 执行测试
        mockMvc.perform(delete("/api/qrcode")
                .param("content", content))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data").value(true));
    }
    
    // ==================== 私有方法 ====================
    
    private void setupTestData() {
        testQRCodeDTO = QRCodeDTO.builder()
            .content("BLIND_PLATE_PLAN:test-plan-id:1234567890")
            .blindPlatePlanId("test-plan-id")
            .workPackageId("test-work-package-id")
            .type("BLIND_PLATE_PLAN")
            .status("ACTIVE")
            .label("测试点位1 - INSTALL")
            .description("盲板计划二维码")
            .imageBase64("iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8/5+hHgAHggJ/PchI7wAAAABJRU5ErkJggg==")
            .width(200)
            .height(200)
            .generatedAt(LocalDateTime.now())
            .scanCount(0)
            .build();
    }
}