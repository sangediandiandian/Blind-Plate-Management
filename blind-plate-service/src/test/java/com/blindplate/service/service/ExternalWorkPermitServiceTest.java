package com.blindplate.service.service;

import com.blindplate.common.exception.BusinessException;
import com.blindplate.common.exception.IntegrationException;
import com.blindplate.service.dto.WorkPermitApplicationRequest;
import com.blindplate.service.dto.WorkPermitDTO;
import com.blindplate.service.dto.WorkPermitSyncRequest;
import com.blindplate.service.entity.WorkPermit;
import com.blindplate.service.repository.WorkPermitRepository;
import com.blindplate.service.service.impl.ExternalWorkPermitServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 外部作业票系统集成服务测试
 */
@ExtendWith(MockitoExtension.class)
class ExternalWorkPermitServiceTest {
    
    @Mock
    private WorkPermitRepository workPermitRepository;
    
    @Mock
    private RestTemplate restTemplate;
    
    @InjectMocks
    private ExternalWorkPermitServiceImpl externalWorkPermitService;
    
    private WorkPermitApplicationRequest applicationRequest;
    private WorkPermitDTO workPermitDTO;
    private WorkPermit workPermit;
    
    @BeforeEach
    void setUp() {
        // 设置配置属性
        ReflectionTestUtils.setField(externalWorkPermitService, "externalApiBaseUrl", "http://localhost:8080/api/workpermit");
        ReflectionTestUtils.setField(externalWorkPermitService, "apiTimeout", 30000);
        ReflectionTestUtils.setField(externalWorkPermitService, "apiKey", "test-api-key");
        
        // 准备测试数据
        applicationRequest = new WorkPermitApplicationRequest();
        applicationRequest.setWorkPackageId("wp-001");
        applicationRequest.setPermitType("BLIND_PLATE");
        applicationRequest.setTitle("盲板抽堵作业许可证");
        applicationRequest.setDescription("装置检修盲板抽堵作业");
        applicationRequest.setWorkLocation("装置A-反应器");
        applicationRequest.setPlannedStartTime(LocalDateTime.now().plusDays(1));
        applicationRequest.setPlannedEndTime(LocalDateTime.now().plusDays(2));
        applicationRequest.setRiskLevel("HIGH");
        applicationRequest.setSafetyMeasures(Arrays.asList("安全隔离", "气体检测", "监护作业"));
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
        
        workPermit = new WorkPermit();
        workPermit.setId("permit-001");
        workPermit.setPermitNumber("WP-2024-001");
        workPermit.setPermitType("BLIND_PLATE");
        workPermit.setWorkPackageId("wp-001");
        workPermit.setStatus("PENDING");
        workPermit.setExternalSystemId("ext-001");
        workPermit.setCreatedAt(LocalDateTime.now());
    }
    
    @Test
    void testApplyWorkPermit_Success() {
        // Given
        ResponseEntity<WorkPermitDTO> responseEntity = new ResponseEntity<>(workPermitDTO, HttpStatus.OK);
        when(restTemplate.postForEntity(anyString(), any(), eq(WorkPermitDTO.class)))
                .thenReturn(responseEntity);
        when(workPermitRepository.insert(any(WorkPermit.class))).thenReturn(1);
        
        // When
        WorkPermitDTO result = externalWorkPermitService.applyWorkPermit(applicationRequest);
        
        // Then
        assertNotNull(result);
        assertEquals("WP-2024-001", result.getPermitNumber());
        assertEquals("BLIND_PLATE", result.getPermitType());
        assertEquals("wp-001", result.getWorkPackageId());
        
        verify(restTemplate).postForEntity(anyString(), any(), eq(WorkPermitDTO.class));
        verify(workPermitRepository).insert(any(WorkPermit.class));
    }
    
    @Test
    void testApplyWorkPermit_ExternalSystemError() {
        // Given
        when(restTemplate.postForEntity(anyString(), any(), eq(WorkPermitDTO.class)))
                .thenThrow(new RestClientException("外部系统连接失败"));
        
        // When & Then
        assertThrows(IntegrationException.class, () -> {
            externalWorkPermitService.applyWorkPermit(applicationRequest);
        });
        
        verify(restTemplate).postForEntity(anyString(), any(), eq(WorkPermitDTO.class));
        verify(workPermitRepository, never()).insert(any(WorkPermit.class));
    }
    
    @Test
    void testSyncWorkPermitStatus_Success() {
        // Given
        WorkPermitSyncRequest syncRequest = new WorkPermitSyncRequest();
        syncRequest.setPermitId("permit-001");
        syncRequest.setExternalSystemId("ext-001");
        syncRequest.setStatus("APPROVED");
        
        workPermitDTO.setStatus("APPROVED");
        workPermitDTO.setApprover("approver-001");
        
        ResponseEntity<WorkPermitDTO> responseEntity = new ResponseEntity<>(workPermitDTO, HttpStatus.OK);
        when(restTemplate.postForEntity(anyString(), any(), eq(WorkPermitDTO.class)))
                .thenReturn(responseEntity);
        when(workPermitRepository.selectById("permit-001")).thenReturn(workPermit);
        when(workPermitRepository.update(any(WorkPermit.class))).thenReturn(1);
        
        // When
        WorkPermitDTO result = externalWorkPermitService.syncWorkPermitStatus(syncRequest);
        
        // Then
        assertNotNull(result);
        assertEquals("APPROVED", result.getStatus());
        assertEquals("approver-001", result.getApprover());
        
        verify(restTemplate).postForEntity(anyString(), any(), eq(WorkPermitDTO.class));
        verify(workPermitRepository).selectById("permit-001");
        verify(workPermitRepository).update(any(WorkPermit.class));
    }
    
    @Test
    void testSyncWorkPermitStatus_PermitNotFound() {
        // Given
        WorkPermitSyncRequest syncRequest = new WorkPermitSyncRequest();
        syncRequest.setPermitId("permit-001");
        syncRequest.setExternalSystemId("ext-001");
        
        ResponseEntity<WorkPermitDTO> responseEntity = new ResponseEntity<>(workPermitDTO, HttpStatus.OK);
        when(restTemplate.postForEntity(anyString(), any(), eq(WorkPermitDTO.class)))
                .thenReturn(responseEntity);
        when(workPermitRepository.selectById("permit-001")).thenReturn(null);
        
        // When
        WorkPermitDTO result = externalWorkPermitService.syncWorkPermitStatus(syncRequest);
        
        // Then
        assertNotNull(result);
        verify(restTemplate).postForEntity(anyString(), any(), eq(WorkPermitDTO.class));
        verify(workPermitRepository).selectById("permit-001");
        verify(workPermitRepository, never()).update(any(WorkPermit.class));
    }
    
    @Test
    void testQueryWorkPermitFromExternal_Success() {
        // Given
        String externalSystemId = "ext-001";
        ResponseEntity<WorkPermitDTO> responseEntity = new ResponseEntity<>(workPermitDTO, HttpStatus.OK);
        when(restTemplate.exchange(anyString(), any(), any(), eq(WorkPermitDTO.class)))
                .thenReturn(responseEntity);
        
        // When
        WorkPermitDTO result = externalWorkPermitService.queryWorkPermitFromExternal(externalSystemId);
        
        // Then
        assertNotNull(result);
        assertEquals("WP-2024-001", result.getPermitNumber());
        
        verify(restTemplate).exchange(anyString(), any(), any(), eq(WorkPermitDTO.class));
    }
    
    @Test
    void testQueryWorkPermitFromExternal_NotFound() {
        // Given
        String externalSystemId = "ext-001";
        ResponseEntity<WorkPermitDTO> responseEntity = new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
        when(restTemplate.exchange(anyString(), any(), any(), eq(WorkPermitDTO.class)))
                .thenReturn(responseEntity);
        
        // When & Then
        assertThrows(IntegrationException.class, () -> {
            externalWorkPermitService.queryWorkPermitFromExternal(externalSystemId);
        });
        
        verify(restTemplate).exchange(anyString(), any(), any(), eq(WorkPermitDTO.class));
    }
    
    @Test
    void testBatchSyncWorkPermits_Success() {
        // Given
        String workPackageId = "wp-001";
        WorkPermit permit1 = new WorkPermit();
        permit1.setId("permit-001");
        permit1.setExternalSystemId("ext-001");
        
        WorkPermit permit2 = new WorkPermit();
        permit2.setId("permit-002");
        permit2.setExternalSystemId("ext-002");
        
        List<WorkPermit> workPermits = Arrays.asList(permit1, permit2);
        when(workPermitRepository.selectByWorkPackageId(workPackageId)).thenReturn(workPermits);
        
        // Mock sync responses
        WorkPermitDTO syncedDTO1 = new WorkPermitDTO();
        syncedDTO1.setId("permit-001");
        syncedDTO1.setStatus("APPROVED");
        
        WorkPermitDTO syncedDTO2 = new WorkPermitDTO();
        syncedDTO2.setId("permit-002");
        syncedDTO2.setStatus("PENDING");
        
        ResponseEntity<WorkPermitDTO> response1 = new ResponseEntity<>(syncedDTO1, HttpStatus.OK);
        ResponseEntity<WorkPermitDTO> response2 = new ResponseEntity<>(syncedDTO2, HttpStatus.OK);
        
        when(restTemplate.postForEntity(anyString(), any(), eq(WorkPermitDTO.class)))
                .thenReturn(response1, response2);
        when(workPermitRepository.selectById("permit-001")).thenReturn(permit1);
        when(workPermitRepository.selectById("permit-002")).thenReturn(permit2);
        when(workPermitRepository.update(any(WorkPermit.class))).thenReturn(1);
        
        // When
        List<WorkPermitDTO> result = externalWorkPermitService.batchSyncWorkPermits(workPackageId);
        
        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("APPROVED", result.get(0).getStatus());
        assertEquals("PENDING", result.get(1).getStatus());
        
        verify(workPermitRepository).selectByWorkPackageId(workPackageId);
        verify(restTemplate, times(2)).postForEntity(anyString(), any(), eq(WorkPermitDTO.class));
    }
    
    @Test
    void testCancelWorkPermit_Success() {
        // Given
        String permitId = "permit-001";
        String reason = "作业取消";
        
        when(workPermitRepository.selectById(permitId)).thenReturn(workPermit);
        
        ResponseEntity<Boolean> responseEntity = new ResponseEntity<>(true, HttpStatus.OK);
        when(restTemplate.postForEntity(anyString(), any(), eq(Boolean.class)))
                .thenReturn(responseEntity);
        when(workPermitRepository.updateStatus(permitId, "CANCELLED", "system")).thenReturn(1);
        
        // When
        boolean result = externalWorkPermitService.cancelWorkPermit(permitId, reason);
        
        // Then
        assertTrue(result);
        
        verify(workPermitRepository).selectById(permitId);
        verify(restTemplate).postForEntity(anyString(), any(), eq(Boolean.class));
        verify(workPermitRepository).updateStatus(permitId, "CANCELLED", "system");
    }
    
    @Test
    void testCancelWorkPermit_PermitNotFound() {
        // Given
        String permitId = "permit-001";
        String reason = "作业取消";
        
        when(workPermitRepository.selectById(permitId)).thenReturn(null);
        
        // When & Then
        assertThrows(BusinessException.class, () -> {
            externalWorkPermitService.cancelWorkPermit(permitId, reason);
        });
        
        verify(workPermitRepository).selectById(permitId);
        verify(restTemplate, never()).postForEntity(anyString(), any(), eq(Boolean.class));
    }
    
    @Test
    void testCheckExternalSystemConnection_Success() {
        // Given
        ResponseEntity<String> responseEntity = new ResponseEntity<>("OK", HttpStatus.OK);
        when(restTemplate.exchange(anyString(), any(), any(), eq(String.class)))
                .thenReturn(responseEntity);
        
        // When
        boolean result = externalWorkPermitService.checkExternalSystemConnection();
        
        // Then
        assertTrue(result);
        
        verify(restTemplate).exchange(anyString(), any(), any(), eq(String.class));
    }
    
    @Test
    void testCheckExternalSystemConnection_Failed() {
        // Given
        when(restTemplate.exchange(anyString(), any(), any(), eq(String.class)))
                .thenThrow(new RestClientException("连接失败"));
        
        // When
        boolean result = externalWorkPermitService.checkExternalSystemConnection();
        
        // Then
        assertFalse(result);
        
        verify(restTemplate).exchange(anyString(), any(), any(), eq(String.class));
    }
    
    @Test
    void testGetWorkPermitsByWorkPackage_Success() {
        // Given
        String workPackageId = "wp-001";
        List<WorkPermit> workPermits = Arrays.asList(workPermit);
        when(workPermitRepository.selectByWorkPackageId(workPackageId)).thenReturn(workPermits);
        
        // When
        List<WorkPermitDTO> result = externalWorkPermitService.getWorkPermitsByWorkPackage(workPackageId);
        
        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("WP-2024-001", result.get(0).getPermitNumber());
        
        verify(workPermitRepository).selectByWorkPackageId(workPackageId);
    }
    
    @Test
    void testUpdateLocalWorkPermit_Success() {
        // Given
        when(workPermitRepository.update(any(WorkPermit.class))).thenReturn(1);
        
        // When
        WorkPermitDTO result = externalWorkPermitService.updateLocalWorkPermit(workPermitDTO);
        
        // Then
        assertNotNull(result);
        assertEquals("WP-2024-001", result.getPermitNumber());
        
        verify(workPermitRepository).update(any(WorkPermit.class));
    }
    
    @Test
    void testUpdateLocalWorkPermit_Failed() {
        // Given
        when(workPermitRepository.update(any(WorkPermit.class))).thenReturn(0);
        
        // When & Then
        assertThrows(BusinessException.class, () -> {
            externalWorkPermitService.updateLocalWorkPermit(workPermitDTO);
        });
        
        verify(workPermitRepository).update(any(WorkPermit.class));
    }
}