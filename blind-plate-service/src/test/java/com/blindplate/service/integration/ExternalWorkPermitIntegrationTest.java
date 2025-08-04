package com.blindplate.service.integration;

import com.blindplate.service.dto.WorkPermitApplicationRequest;
import com.blindplate.service.dto.WorkPermitDTO;
import com.blindplate.service.dto.WorkPermitSyncRequest;
import com.blindplate.service.entity.WorkPermit;
import com.blindplate.service.repository.WorkPermitRepository;
import com.blindplate.service.service.ExternalWorkPermitService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

/**
 * 外部作业票系统集成测试
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ExternalWorkPermitIntegrationTest {
    
    @Autowired
    private ExternalWorkPermitService externalWorkPermitService;
    
    @Autowired
    private WorkPermitRepository workPermitRepository;
    
    @Autowired
    private RestTemplate restTemplate;
    
    private MockRestServiceServer mockServer;
    private ObjectMapper objectMapper;
    
    private WorkPermitApplicationRequest applicationRequest;
    private WorkPermitDTO mockWorkPermitDTO;
    
    @BeforeEach
    void setUp() {
        mockServer = MockRestServiceServer.createServer(restTemplate);
        objectMapper = new ObjectMapper();
        
        // 准备测试数据
        applicationRequest = new WorkPermitApplicationRequest();
        applicationRequest.setWorkPackageId("wp-integration-001");
        applicationRequest.setPermitType("BLIND_PLATE");
        applicationRequest.setTitle("集成测试-盲板抽堵作业许可证");
        applicationRequest.setDescription("集成测试用作业许可证");
        applicationRequest.setWorkLocation("测试装置-反应器");
        applicationRequest.setPlannedStartTime(LocalDateTime.now().plusDays(1));
        applicationRequest.setPlannedEndTime(LocalDateTime.now().plusDays(2));
        applicationRequest.setRiskLevel("HIGH");
        applicationRequest.setSafetyMeasures(Arrays.asList("安全隔离", "气体检测"));
        applicationRequest.setApplicantId("test-user-001");
        applicationRequest.setOrganizationId("test-org-001");
        
        mockWorkPermitDTO = new WorkPermitDTO();
        mockWorkPermitDTO.setId("integration-permit-001");
        mockWorkPermitDTO.setPermitNumber("WP-INT-2024-001");
        mockWorkPermitDTO.setPermitType("BLIND_PLATE");
        mockWorkPermitDTO.setWorkPackageId("wp-integration-001");
        mockWorkPermitDTO.setTitle("集成测试-盲板抽堵作业许可证");
        mockWorkPermitDTO.setStatus("PENDING");
        mockWorkPermitDTO.setExternalSystemId("ext-int-001");
        mockWorkPermitDTO.setCreatedAt(LocalDateTime.now());
    }
    
    @Test
    void testApplyWorkPermit_FullIntegration() throws Exception {
        // Given
        String expectedUrl = "http://localhost:8080/api/workpermit/apply";
        String responseJson = objectMapper.writeValueAsString(mockWorkPermitDTO);
        
        mockServer.expect(requestTo(expectedUrl))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Content-Type", "application/json"))
                .andExpect(header("Authorization", "Bearer test-api-key"))
                .andRespond(withStatus(HttpStatus.OK)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(responseJson));
        
        // When
        WorkPermitDTO result = externalWorkPermitService.applyWorkPermit(applicationRequest);
        
        // Then
        assertNotNull(result);
        assertEquals("WP-INT-2024-001", result.getPermitNumber());
        assertEquals("BLIND_PLATE", result.getPermitType());
        assertEquals("wp-integration-001", result.getWorkPackageId());
        
        // 验证数据库中是否保存了记录
        WorkPermit savedPermit = workPermitRepository.selectByPermitNumber("WP-INT-2024-001");
        assertNotNull(savedPermit);
        assertEquals("BLIND_PLATE", savedPermit.getPermitType());
        assertEquals("wp-integration-001", savedPermit.getWorkPackageId());
        
        mockServer.verify();
    }
    
    @Test
    void testSyncWorkPermitStatus_FullIntegration() throws Exception {
        // Given - 先插入一个作业许可证记录
        WorkPermit existingPermit = new WorkPermit();
        existingPermit.setId("sync-test-permit-001");
        existingPermit.setPermitNumber("WP-SYNC-2024-001");
        existingPermit.setPermitType("BLIND_PLATE");
        existingPermit.setWorkPackageId("wp-sync-001");
        existingPermit.setStatus("PENDING");
        existingPermit.setExternalSystemId("ext-sync-001");
        existingPermit.setCreatedAt(LocalDateTime.now());
        existingPermit.setUpdatedAt(LocalDateTime.now());
        
        workPermitRepository.insert(existingPermit);
        
        // 准备同步请求
        WorkPermitSyncRequest syncRequest = new WorkPermitSyncRequest();
        syncRequest.setPermitId("sync-test-permit-001");
        syncRequest.setExternalSystemId("ext-sync-001");
        syncRequest.setStatus("APPROVED");
        syncRequest.setSyncTime(LocalDateTime.now());
        
        // 准备外部系统响应
        WorkPermitDTO syncedDTO = new WorkPermitDTO();
        syncedDTO.setId("sync-test-permit-001");
        syncedDTO.setPermitNumber("WP-SYNC-2024-001");
        syncedDTO.setStatus("APPROVED");
        syncedDTO.setApprover("test-approver");
        syncedDTO.setActualStartTime(LocalDateTime.now());
        
        String expectedUrl = "http://localhost:8080/api/workpermit/sync";
        String responseJson = objectMapper.writeValueAsString(syncedDTO);
        
        mockServer.expect(requestTo(expectedUrl))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Content-Type", "application/json"))
                .andRespond(withStatus(HttpStatus.OK)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(responseJson));
        
        // When
        WorkPermitDTO result = externalWorkPermitService.syncWorkPermitStatus(syncRequest);
        
        // Then
        assertNotNull(result);
        assertEquals("APPROVED", result.getStatus());
        assertEquals("test-approver", result.getApprover());
        
        // 验证数据库中的记录是否已更新
        WorkPermit updatedPermit = workPermitRepository.selectById("sync-test-permit-001");
        assertNotNull(updatedPermit);
        assertEquals("APPROVED", updatedPermit.getStatus());
        assertEquals("test-approver", updatedPermit.getApprover());
        
        mockServer.verify();
    }
    
    @Test
    void testQueryWorkPermitFromExternal_FullIntegration() throws Exception {
        // Given
        String externalSystemId = "ext-query-001";
        String expectedUrl = "http://localhost:8080/api/workpermit/query/" + externalSystemId;
        String responseJson = objectMapper.writeValueAsString(mockWorkPermitDTO);
        
        mockServer.expect(requestTo(expectedUrl))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("Authorization", "Bearer test-api-key"))
                .andRespond(withStatus(HttpStatus.OK)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(responseJson));
        
        // When
        WorkPermitDTO result = externalWorkPermitService.queryWorkPermitFromExternal(externalSystemId);
        
        // Then
        assertNotNull(result);
        assertEquals("WP-INT-2024-001", result.getPermitNumber());
        assertEquals("ext-int-001", result.getExternalSystemId());
        
        mockServer.verify();
    }
    
    @Test
    void testBatchSyncWorkPermits_FullIntegration() throws Exception {
        // Given - 插入多个作业许可证记录
        String workPackageId = "wp-batch-sync-001";
        
        WorkPermit permit1 = new WorkPermit();
        permit1.setId("batch-permit-001");
        permit1.setPermitNumber("WP-BATCH-001");
        permit1.setPermitType("BLIND_PLATE");
        permit1.setWorkPackageId(workPackageId);
        permit1.setStatus("PENDING");
        permit1.setExternalSystemId("ext-batch-001");
        permit1.setCreatedAt(LocalDateTime.now());
        permit1.setUpdatedAt(LocalDateTime.now());
        
        WorkPermit permit2 = new WorkPermit();
        permit2.setId("batch-permit-002");
        permit2.setPermitNumber("WP-BATCH-002");
        permit2.setPermitType("BLIND_PLATE");
        permit2.setWorkPackageId(workPackageId);
        permit2.setStatus("PENDING");
        permit2.setExternalSystemId("ext-batch-002");
        permit2.setCreatedAt(LocalDateTime.now());
        permit2.setUpdatedAt(LocalDateTime.now());
        
        workPermitRepository.insert(permit1);
        workPermitRepository.insert(permit2);
        
        // 准备外部系统响应
        WorkPermitDTO syncedDTO1 = new WorkPermitDTO();
        syncedDTO1.setId("batch-permit-001");
        syncedDTO1.setStatus("APPROVED");
        
        WorkPermitDTO syncedDTO2 = new WorkPermitDTO();
        syncedDTO2.setId("batch-permit-002");
        syncedDTO2.setStatus("REJECTED");
        
        String expectedUrl = "http://localhost:8080/api/workpermit/sync";
        String responseJson1 = objectMapper.writeValueAsString(syncedDTO1);
        String responseJson2 = objectMapper.writeValueAsString(syncedDTO2);
        
        mockServer.expect(requestTo(expectedUrl))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.OK)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(responseJson1));
        
        mockServer.expect(requestTo(expectedUrl))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.OK)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(responseJson2));
        
        // When
        List<WorkPermitDTO> result = externalWorkPermitService.batchSyncWorkPermits(workPackageId);
        
        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        
        // 验证数据库中的记录是否已更新
        WorkPermit updatedPermit1 = workPermitRepository.selectById("batch-permit-001");
        WorkPermit updatedPermit2 = workPermitRepository.selectById("batch-permit-002");
        
        assertNotNull(updatedPermit1);
        assertNotNull(updatedPermit2);
        assertEquals("APPROVED", updatedPermit1.getStatus());
        assertEquals("REJECTED", updatedPermit2.getStatus());
        
        mockServer.verify();
    }
    
    @Test
    void testCancelWorkPermit_FullIntegration() throws Exception {
        // Given - 先插入一个作业许可证记录
        WorkPermit existingPermit = new WorkPermit();
        existingPermit.setId("cancel-test-permit-001");
        existingPermit.setPermitNumber("WP-CANCEL-2024-001");
        existingPermit.setPermitType("BLIND_PLATE");
        existingPermit.setWorkPackageId("wp-cancel-001");
        existingPermit.setStatus("APPROVED");
        existingPermit.setExternalSystemId("ext-cancel-001");
        existingPermit.setCreatedAt(LocalDateTime.now());
        existingPermit.setUpdatedAt(LocalDateTime.now());
        
        workPermitRepository.insert(existingPermit);
        
        String expectedUrl = "http://localhost:8080/api/workpermit/cancel";
        
        mockServer.expect(requestTo(expectedUrl))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Content-Type", "application/json"))
                .andRespond(withStatus(HttpStatus.OK)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("true"));
        
        // When
        boolean result = externalWorkPermitService.cancelWorkPermit("cancel-test-permit-001", "测试取消");
        
        // Then
        assertTrue(result);
        
        // 验证数据库中的记录状态是否已更新
        WorkPermit cancelledPermit = workPermitRepository.selectById("cancel-test-permit-001");
        assertNotNull(cancelledPermit);
        assertEquals("CANCELLED", cancelledPermit.getStatus());
        
        mockServer.verify();
    }
    
    @Test
    void testCheckExternalSystemConnection_FullIntegration() throws Exception {
        // Given
        String expectedUrl = "http://localhost:8080/api/workpermit/health";
        
        mockServer.expect(requestTo(expectedUrl))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.OK)
                        .contentType(MediaType.TEXT_PLAIN)
                        .body("OK"));
        
        // When
        boolean result = externalWorkPermitService.checkExternalSystemConnection();
        
        // Then
        assertTrue(result);
        
        mockServer.verify();
    }
    
    @Test
    void testRetryMechanism_ExternalSystemFailure() throws Exception {
        // Given
        String expectedUrl = "http://localhost:8080/api/workpermit/apply";
        
        // 模拟前两次调用失败，第三次成功
        mockServer.expect(requestTo(expectedUrl))
                .andRespond(withServerError());
        
        mockServer.expect(requestTo(expectedUrl))
                .andRespond(withServerError());
        
        String responseJson = objectMapper.writeValueAsString(mockWorkPermitDTO);
        mockServer.expect(requestTo(expectedUrl))
                .andRespond(withStatus(HttpStatus.OK)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(responseJson));
        
        // When
        WorkPermitDTO result = externalWorkPermitService.applyWorkPermit(applicationRequest);
        
        // Then
        assertNotNull(result);
        assertEquals("WP-INT-2024-001", result.getPermitNumber());
        
        mockServer.verify();
    }
}