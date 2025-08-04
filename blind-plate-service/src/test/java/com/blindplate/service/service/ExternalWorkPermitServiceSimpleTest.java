package com.blindplate.service.service;

import com.blindplate.service.dto.WorkPermitApplicationRequest;
import com.blindplate.service.dto.WorkPermitDTO;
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
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 外部作业票系统集成服务简单测试
 */
@ExtendWith(MockitoExtension.class)
class ExternalWorkPermitServiceSimpleTest {
    
    @Mock
    private WorkPermitRepository workPermitRepository;
    
    @Mock
    private RestTemplate restTemplate;
    
    @InjectMocks
    private ExternalWorkPermitServiceImpl externalWorkPermitService;
    
    @BeforeEach
    void setUp() {
        // 设置配置属性
        ReflectionTestUtils.setField(externalWorkPermitService, "externalApiBaseUrl", "http://localhost:8080/api/workpermit");
        ReflectionTestUtils.setField(externalWorkPermitService, "apiTimeout", 30000);
        ReflectionTestUtils.setField(externalWorkPermitService, "apiKey", "test-api-key");
    }
    
    @Test
    void testApplyWorkPermit_Success() {
        // Given
        WorkPermitApplicationRequest request = new WorkPermitApplicationRequest();
        request.setWorkPackageId("wp-001");
        request.setPermitType("BLIND_PLATE");
        request.setTitle("盲板抽堵作业许可证");
        request.setDescription("装置检修盲板抽堵作业");
        request.setWorkLocation("装置A-反应器");
        request.setPlannedStartTime(LocalDateTime.now().plusDays(1));
        request.setPlannedEndTime(LocalDateTime.now().plusDays(2));
        request.setRiskLevel("HIGH");
        request.setSafetyMeasures(Arrays.asList("安全隔离", "气体检测", "监护作业"));
        request.setApplicantId("user-001");
        request.setOrganizationId("org-001");
        
        WorkPermitDTO workPermitDTO = new WorkPermitDTO();
        workPermitDTO.setId("permit-001");
        workPermitDTO.setPermitNumber("WP-2024-001");
        workPermitDTO.setPermitType("BLIND_PLATE");
        workPermitDTO.setWorkPackageId("wp-001");
        workPermitDTO.setTitle("盲板抽堵作业许可证");
        workPermitDTO.setStatus("PENDING");
        workPermitDTO.setExternalSystemId("ext-001");
        workPermitDTO.setCreatedAt(LocalDateTime.now());
        
        ResponseEntity<WorkPermitDTO> responseEntity = new ResponseEntity<>(workPermitDTO, HttpStatus.OK);
        when(restTemplate.postForEntity(anyString(), any(), eq(WorkPermitDTO.class)))
                .thenReturn(responseEntity);
        when(workPermitRepository.insert(any(WorkPermit.class))).thenReturn(1);
        
        // When
        WorkPermitDTO result = externalWorkPermitService.applyWorkPermit(request);
        
        // Then
        assertNotNull(result);
        assertEquals("WP-2024-001", result.getPermitNumber());
        assertEquals("BLIND_PLATE", result.getPermitType());
        assertEquals("wp-001", result.getWorkPackageId());
        assertEquals("PENDING", result.getStatus());
        
        verify(restTemplate).postForEntity(anyString(), any(), eq(WorkPermitDTO.class));
        verify(workPermitRepository).insert(any(WorkPermit.class));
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
                .thenThrow(new RuntimeException("连接失败"));
        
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
        WorkPermit workPermit = new WorkPermit();
        workPermit.setId("permit-001");
        workPermit.setPermitNumber("WP-2024-001");
        workPermit.setPermitType("BLIND_PLATE");
        workPermit.setWorkPackageId("wp-001");
        workPermit.setStatus("PENDING");
        workPermit.setExternalSystemId("ext-001");
        workPermit.setCreatedAt(LocalDateTime.now());
        
        when(workPermitRepository.selectByWorkPackageId(workPackageId))
                .thenReturn(Arrays.asList(workPermit));
        
        // When
        var result = externalWorkPermitService.getWorkPermitsByWorkPackage(workPackageId);
        
        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("WP-2024-001", result.get(0).getPermitNumber());
        assertEquals("BLIND_PLATE", result.get(0).getPermitType());
        
        verify(workPermitRepository).selectByWorkPackageId(workPackageId);
    }
}