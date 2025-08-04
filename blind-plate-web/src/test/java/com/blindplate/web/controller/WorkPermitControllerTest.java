package com.blindplate.web.controller;

import com.blindplate.service.dto.WorkPermitApplicationRequest;
import com.blindplate.service.dto.WorkPermitDTO;
import com.blindplate.service.dto.WorkPermitSyncRequest;
import com.blindplate.service.service.ExternalWorkPermitService;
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
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 作业许可证控制器测试
 */
@WebMvcTest(WorkPermitController.class)
class WorkPermitControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private ExternalWorkPermitService externalWorkPermitService;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    private WorkPermitApplicationRequest applicationRequest;
    private WorkPermitDTO workPermitDTO;
    private WorkPermitSyncRequest syncRequest;
    
    @BeforeEach
    void setUp() {
        applicationRequest = new WorkPermitApplicationRequest();
        applicationRequest.setWorkPackageId("wp-001");
        applicationRequest.setPermitType("BLIND_PLATE");
        applicationRequest.setTitle("盲板抽堵作业许可证");
        applicationRequest.setDescription("装置检修盲板抽堵作业");
        applicationRequest.setWorkLocation("装置A-反应器");
        applicationRequest.setPlannedStartTime(LocalDateTime.now().plusDays(1));
        applicationRequest.setPlannedEndTime(LocalDateTime.now().plusDays(2));
        applicationRequest.setRiskLevel("HIGH");
        applicationRequest.setSafetyMeasures(Arrays.asList("安全隔离", "气体检测"));
        applicationRequest.setApplicantId("user-001");
        applicationRequest.setOrganizationId("org-001");
        
        workPermitDTO = new WorkPermitDTO();
        workPermitDTO.setId("permit-001");
        workPermitDTO.setPermitNumber("WP-2024-001");
        workPermitDTO.setPermitType("BLIND_PLATE");
        workPermitDTO.setWorkPackageId("wp-001");
        workPermitDTO.setTitle("盲板抽堵作业许可证");
        workPermitDTO.setStatus("PENDING");
        workPermitDTO.setExternalSystemId("ext-001");
        workPermitDTO.setCreatedAt(LocalDateTime.now());
        
        syncRequest = new WorkPermitSyncRequest();
        syncRequest.setPermitId("permit-001");
        syncRequest.setExternalSystemId("ext-001");
        syncRequest.setStatus("APPROVED");
        syncRequest.setSyncTime(LocalDateTime.now());
    }
    
    @Test
    void testApplyWorkPermit_Success() throws Exception {
        // Given
        when(externalWorkPermitService.applyWorkPermit(any(WorkPermitApplicationRequest.class)))
                .thenReturn(workPermitDTO);
        
        // When & Then
        mockMvc.perform(post("/api/workpermit/apply")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(applicationRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.permitNumber").value("WP-2024-001"))
                .andExpect(jsonPath("$.data.permitType").value("BLIND_PLATE"))
                .andExpect(jsonPath("$.data.workPackageId").value("wp-001"));
        
        verify(externalWorkPermitService).applyWorkPermit(any(WorkPermitApplicationRequest.class));
    }
    
    @Test
    void testApplyWorkPermit_ServiceException() throws Exception {
        // Given
        when(externalWorkPermitService.applyWorkPermit(any(WorkPermitApplicationRequest.class)))
                .thenThrow(new RuntimeException("外部系统连接失败"));
        
        // When & Then
        mockMvc.perform(post("/api/workpermit/apply")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(applicationRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("申请作业许可证失败: 外部系统连接失败"));
        
        verify(externalWorkPermitService).applyWorkPermit(any(WorkPermitApplicationRequest.class));
    }
    
    @Test
    void testSyncWorkPermitStatus_Success() throws Exception {
        // Given
        workPermitDTO.setStatus("APPROVED");
        when(externalWorkPermitService.syncWorkPermitStatus(any(WorkPermitSyncRequest.class)))
                .thenReturn(workPermitDTO);
        
        // When & Then
        mockMvc.perform(post("/api/workpermit/sync")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(syncRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("APPROVED"))
                .andExpect(jsonPath("$.data.permitNumber").value("WP-2024-001"));
        
        verify(externalWorkPermitService).syncWorkPermitStatus(any(WorkPermitSyncRequest.class));
    }
    
    @Test
    void testQueryWorkPermitFromExternal_Success() throws Exception {
        // Given
        String externalSystemId = "ext-001";
        when(externalWorkPermitService.queryWorkPermitFromExternal(externalSystemId))
                .thenReturn(workPermitDTO);
        
        // When & Then
        mockMvc.perform(get("/api/workpermit/external/{externalSystemId}", externalSystemId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.permitNumber").value("WP-2024-001"))
                .andExpect(jsonPath("$.data.externalSystemId").value("ext-001"));
        
        verify(externalWorkPermitService).queryWorkPermitFromExternal(externalSystemId);
    }
    
    @Test
    void testBatchSyncWorkPermits_Success() throws Exception {
        // Given
        String workPackageId = "wp-001";
        WorkPermitDTO permit1 = new WorkPermitDTO();
        permit1.setId("permit-001");
        permit1.setStatus("APPROVED");
        
        WorkPermitDTO permit2 = new WorkPermitDTO();
        permit2.setId("permit-002");
        permit2.setStatus("PENDING");
        
        List<WorkPermitDTO> permits = Arrays.asList(permit1, permit2);
        when(externalWorkPermitService.batchSyncWorkPermits(workPackageId))
                .thenReturn(permits);
        
        // When & Then
        mockMvc.perform(post("/api/workpermit/batch-sync/{workPackageId}", workPackageId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].status").value("APPROVED"))
                .andExpect(jsonPath("$.data[1].status").value("PENDING"));
        
        verify(externalWorkPermitService).batchSyncWorkPermits(workPackageId);
    }
    
    @Test
    void testCancelWorkPermit_Success() throws Exception {
        // Given
        String permitId = "permit-001";
        String reason = "作业取消";
        when(externalWorkPermitService.cancelWorkPermit(permitId, reason))
                .thenReturn(true);
        
        // When & Then
        mockMvc.perform(post("/api/workpermit/cancel/{permitId}", permitId)
                        .param("reason", reason))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").value(true));
        
        verify(externalWorkPermitService).cancelWorkPermit(permitId, reason);
    }
    
    @Test
    void testCancelWorkPermit_Failed() throws Exception {
        // Given
        String permitId = "permit-001";
        String reason = "作业取消";
        when(externalWorkPermitService.cancelWorkPermit(permitId, reason))
                .thenReturn(false);
        
        // When & Then
        mockMvc.perform(post("/api/workpermit/cancel/{permitId}", permitId)
                        .param("reason", reason))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").value(false));
        
        verify(externalWorkPermitService).cancelWorkPermit(permitId, reason);
    }
    
    @Test
    void testCheckExternalSystemConnection_Success() throws Exception {
        // Given
        when(externalWorkPermitService.checkExternalSystemConnection())
                .thenReturn(true);
        
        // When & Then
        mockMvc.perform(get("/api/workpermit/connection/check"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").value(true));
        
        verify(externalWorkPermitService).checkExternalSystemConnection();
    }
    
    @Test
    void testCheckExternalSystemConnection_Failed() throws Exception {
        // Given
        when(externalWorkPermitService.checkExternalSystemConnection())
                .thenReturn(false);
        
        // When & Then
        mockMvc.perform(get("/api/workpermit/connection/check"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").value(false));
        
        verify(externalWorkPermitService).checkExternalSystemConnection();
    }
    
    @Test
    void testGetWorkPermitsByWorkPackage_Success() throws Exception {
        // Given
        String workPackageId = "wp-001";
        List<WorkPermitDTO> permits = Arrays.asList(workPermitDTO);
        when(externalWorkPermitService.getWorkPermitsByWorkPackage(workPackageId))
                .thenReturn(permits);
        
        // When & Then
        mockMvc.perform(get("/api/workpermit/workpackage/{workPackageId}", workPackageId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].permitNumber").value("WP-2024-001"));
        
        verify(externalWorkPermitService).getWorkPermitsByWorkPackage(workPackageId);
    }
    
    @Test
    void testUpdateLocalWorkPermit_Success() throws Exception {
        // Given
        workPermitDTO.setStatus("APPROVED");
        when(externalWorkPermitService.updateLocalWorkPermit(any(WorkPermitDTO.class)))
                .thenReturn(workPermitDTO);
        
        // When & Then
        mockMvc.perform(put("/api/workpermit/local")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(workPermitDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("APPROVED"))
                .andExpect(jsonPath("$.data.permitNumber").value("WP-2024-001"));
        
        verify(externalWorkPermitService).updateLocalWorkPermit(any(WorkPermitDTO.class));
    }
    
    @Test
    void testInvalidRequestBody_BadRequest() throws Exception {
        // When & Then
        mockMvc.perform(post("/api/workpermit/apply")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("invalid json"))
                .andExpect(status().isBadRequest());
        
        verify(externalWorkPermitService, never()).applyWorkPermit(any());
    }
    
    @Test
    void testMissingPathVariable_NotFound() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/workpermit/external/"))
                .andExpect(status().isNotFound());
        
        verify(externalWorkPermitService, never()).queryWorkPermitFromExternal(any());
    }
}