package com.blindplate.service.service.impl;

import com.blindplate.common.exception.BusinessException;
import com.blindplate.common.exception.IntegrationException;
import com.blindplate.service.dto.WorkPermitApplicationRequest;
import com.blindplate.service.dto.WorkPermitDTO;
import com.blindplate.service.dto.WorkPermitSyncRequest;
import com.blindplate.service.entity.WorkPermit;
import com.blindplate.service.repository.WorkPermitRepository;
import com.blindplate.service.service.ExternalWorkPermitService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 外部作业票系统集成服务实现
 */
@Service
public class ExternalWorkPermitServiceImpl implements ExternalWorkPermitService {
    
    private static final Logger logger = LoggerFactory.getLogger(ExternalWorkPermitServiceImpl.class);
    
    @Autowired
    private WorkPermitRepository workPermitRepository;
    
    @Autowired
    private RestTemplate restTemplate;
    
    @Value("${external.workpermit.api.baseUrl:http://localhost:8080/api/workpermit}")
    private String externalApiBaseUrl;
    
    @Value("${external.workpermit.api.timeout:30000}")
    private int apiTimeout;
    
    @Value("${external.workpermit.api.apiKey:}")
    private String apiKey;
    
    @Override
    @Retryable(value = {RestClientException.class, IntegrationException.class}, 
               maxAttempts = 3, 
               backoff = @Backoff(delay = 2000, multiplier = 2))
    public WorkPermitDTO applyWorkPermit(WorkPermitApplicationRequest request) {
        logger.info("开始向外部系统申请作业许可证，工作包ID: {}", request.getWorkPackageId());
        
        try {
            // 构建请求头
            HttpHeaders headers = createHttpHeaders();
            
            // 构建请求体
            HttpEntity<WorkPermitApplicationRequest> entity = new HttpEntity<>(request, headers);
            
            // 调用外部API
            String url = externalApiBaseUrl + "/apply";
            ResponseEntity<WorkPermitDTO> response = restTemplate.postForEntity(url, entity, WorkPermitDTO.class);
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                WorkPermitDTO workPermitDTO = response.getBody();
                
                // 保存到本地数据库
                WorkPermit workPermit = convertToEntity(workPermitDTO);
                workPermit.setId(UUID.randomUUID().toString());
                workPermit.setCreatedAt(LocalDateTime.now());
                workPermit.setUpdatedAt(LocalDateTime.now());
                
                workPermitRepository.insert(workPermit);
                
                logger.info("作业许可证申请成功，许可证编号: {}", workPermitDTO.getPermitNumber());
                return workPermitDTO;
            } else {
                throw new IntegrationException("外部系统返回异常状态: " + response.getStatusCode());
            }
            
        } catch (RestClientException e) {
            logger.error("调用外部作业票系统失败", e);
            throw new IntegrationException("外部系统调用失败: " + e.getMessage(), e);
        } catch (Exception e) {
            logger.error("申请作业许可证时发生异常", e);
            throw new BusinessException("申请作业许可证失败: " + e.getMessage());
        }
    }
    
    @Override
    @Retryable(value = {RestClientException.class, IntegrationException.class}, 
               maxAttempts = 3, 
               backoff = @Backoff(delay = 1000, multiplier = 1.5))
    public WorkPermitDTO syncWorkPermitStatus(WorkPermitSyncRequest syncRequest) {
        logger.info("开始同步作业许可证状态，许可证ID: {}", syncRequest.getPermitId());
        
        try {
            // 构建请求头
            HttpHeaders headers = createHttpHeaders();
            
            // 构建请求体
            HttpEntity<WorkPermitSyncRequest> entity = new HttpEntity<>(syncRequest, headers);
            
            // 调用外部API
            String url = externalApiBaseUrl + "/sync";
            ResponseEntity<WorkPermitDTO> response = restTemplate.postForEntity(url, entity, WorkPermitDTO.class);
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                WorkPermitDTO workPermitDTO = response.getBody();
                
                // 更新本地数据库
                WorkPermit existingPermit = workPermitRepository.selectById(syncRequest.getPermitId());
                if (existingPermit != null) {
                    existingPermit.setStatus(workPermitDTO.getStatus());
                    existingPermit.setActualStartTime(workPermitDTO.getActualStartTime());
                    existingPermit.setActualEndTime(workPermitDTO.getActualEndTime());
                    existingPermit.setApprover(workPermitDTO.getApprover());
                    existingPermit.setUpdatedAt(LocalDateTime.now());
                    
                    workPermitRepository.update(existingPermit);
                }
                
                logger.info("作业许可证状态同步成功，许可证编号: {}", workPermitDTO.getPermitNumber());
                return workPermitDTO;
            } else {
                throw new IntegrationException("外部系统返回异常状态: " + response.getStatusCode());
            }
            
        } catch (RestClientException e) {
            logger.error("同步作业许可证状态失败", e);
            throw new IntegrationException("外部系统同步失败: " + e.getMessage(), e);
        } catch (Exception e) {
            logger.error("同步作业许可证状态时发生异常", e);
            throw new BusinessException("同步作业许可证状态失败: " + e.getMessage());
        }
    }
    
    @Override
    @Retryable(value = {RestClientException.class, IntegrationException.class}, 
               maxAttempts = 2, 
               backoff = @Backoff(delay = 1000))
    public WorkPermitDTO queryWorkPermitFromExternal(String externalSystemId) {
        logger.info("开始查询外部系统作业许可证，外部系统ID: {}", externalSystemId);
        
        try {
            // 构建请求头
            HttpHeaders headers = createHttpHeaders();
            HttpEntity<String> entity = new HttpEntity<>(headers);
            
            // 调用外部API
            String url = externalApiBaseUrl + "/query/" + externalSystemId;
            ResponseEntity<WorkPermitDTO> response = restTemplate.exchange(url, HttpMethod.GET, entity, WorkPermitDTO.class);
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                logger.info("查询外部系统作业许可证成功");
                return response.getBody();
            } else {
                throw new IntegrationException("外部系统返回异常状态: " + response.getStatusCode());
            }
            
        } catch (RestClientException e) {
            logger.error("查询外部系统作业许可证失败", e);
            throw new IntegrationException("外部系统查询失败: " + e.getMessage(), e);
        } catch (Exception e) {
            logger.error("查询外部系统作业许可证时发生异常", e);
            throw new BusinessException("查询外部系统作业许可证失败: " + e.getMessage());
        }
    }
    
    @Override
    public List<WorkPermitDTO> batchSyncWorkPermits(String workPackageId) {
        logger.info("开始批量同步工作包作业许可证，工作包ID: {}", workPackageId);
        
        try {
            // 获取工作包关联的所有作业许可证
            List<WorkPermit> workPermits = workPermitRepository.selectByWorkPackageId(workPackageId);
            
            return workPermits.stream()
                    .map(permit -> {
                        try {
                            WorkPermitSyncRequest syncRequest = new WorkPermitSyncRequest();
                            syncRequest.setPermitId(permit.getId());
                            syncRequest.setExternalSystemId(permit.getExternalSystemId());
                            syncRequest.setSyncTime(LocalDateTime.now());
                            
                            return syncWorkPermitStatus(syncRequest);
                        } catch (Exception e) {
                            logger.warn("同步作业许可证失败，许可证ID: {}, 错误: {}", permit.getId(), e.getMessage());
                            return convertToDTO(permit);
                        }
                    })
                    .collect(Collectors.toList());
                    
        } catch (Exception e) {
            logger.error("批量同步作业许可证时发生异常", e);
            throw new BusinessException("批量同步作业许可证失败: " + e.getMessage());
        }
    }
    
    @Override
    @Retryable(value = {RestClientException.class, IntegrationException.class}, 
               maxAttempts = 2, 
               backoff = @Backoff(delay = 1000))
    public boolean cancelWorkPermit(String permitId, String reason) {
        logger.info("开始取消作业许可证，许可证ID: {}, 原因: {}", permitId, reason);
        
        try {
            WorkPermit workPermit = workPermitRepository.selectById(permitId);
            if (workPermit == null) {
                throw new BusinessException("作业许可证不存在: " + permitId);
            }
            
            // 构建请求头
            HttpHeaders headers = createHttpHeaders();
            
            // 构建请求体
            CancelRequest cancelRequest = new CancelRequest(workPermit.getExternalSystemId(), reason);
            HttpEntity<CancelRequest> entity = new HttpEntity<>(cancelRequest, headers);
            
            // 调用外部API
            String url = externalApiBaseUrl + "/cancel";
            ResponseEntity<Boolean> response = restTemplate.postForEntity(url, entity, Boolean.class);
            
            if (response.getStatusCode() == HttpStatus.OK && Boolean.TRUE.equals(response.getBody())) {
                // 更新本地状态
                workPermitRepository.updateStatus(permitId, "CANCELLED", "system");
                logger.info("作业许可证取消成功，许可证ID: {}", permitId);
                return true;
            } else {
                throw new IntegrationException("外部系统取消作业许可证失败");
            }
            
        } catch (RestClientException e) {
            logger.error("取消作业许可证失败", e);
            throw new IntegrationException("外部系统取消失败: " + e.getMessage(), e);
        } catch (Exception e) {
            logger.error("取消作业许可证时发生异常", e);
            throw new BusinessException("取消作业许可证失败: " + e.getMessage());
        }
    }
    
    @Override
    public boolean checkExternalSystemConnection() {
        logger.info("检查外部系统连接状态");
        
        try {
            // 构建请求头
            HttpHeaders headers = createHttpHeaders();
            HttpEntity<String> entity = new HttpEntity<>(headers);
            
            // 调用外部API健康检查接口
            String url = externalApiBaseUrl + "/health";
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
            
            boolean isConnected = response.getStatusCode() == HttpStatus.OK;
            logger.info("外部系统连接状态: {}", isConnected ? "正常" : "异常");
            return isConnected;
            
        } catch (Exception e) {
            logger.warn("外部系统连接检查失败: {}", e.getMessage());
            return false;
        }
    }
    
    @Override
    public List<WorkPermitDTO> getWorkPermitsByWorkPackage(String workPackageId) {
        logger.info("获取工作包关联的作业许可证，工作包ID: {}", workPackageId);
        
        try {
            List<WorkPermit> workPermits = workPermitRepository.selectByWorkPackageId(workPackageId);
            return workPermits.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
                    
        } catch (Exception e) {
            logger.error("获取工作包作业许可证时发生异常", e);
            throw new BusinessException("获取工作包作业许可证失败: " + e.getMessage());
        }
    }
    
    @Override
    public WorkPermitDTO updateLocalWorkPermit(WorkPermitDTO workPermitDTO) {
        logger.info("更新本地作业许可证信息，许可证ID: {}", workPermitDTO.getId());
        
        try {
            WorkPermit workPermit = convertToEntity(workPermitDTO);
            workPermit.setUpdatedAt(LocalDateTime.now());
            
            int updated = workPermitRepository.update(workPermit);
            if (updated > 0) {
                logger.info("本地作业许可证更新成功");
                return workPermitDTO;
            } else {
                throw new BusinessException("更新本地作业许可证失败");
            }
            
        } catch (Exception e) {
            logger.error("更新本地作业许可证时发生异常", e);
            throw new BusinessException("更新本地作业许可证失败: " + e.getMessage());
        }
    }
    
    /**
     * 创建HTTP请求头
     */
    private HttpHeaders createHttpHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
        
        if (apiKey != null && !apiKey.isEmpty()) {
            headers.set("Authorization", "Bearer " + apiKey);
        }
        
        return headers;
    }
    
    /**
     * 转换DTO到实体
     */
    private WorkPermit convertToEntity(WorkPermitDTO dto) {
        WorkPermit entity = new WorkPermit();
        BeanUtils.copyProperties(dto, entity);
        
        // 处理列表字段
        if (dto.getSafetyMeasures() != null) {
            entity.setSafetyMeasures(String.join(",", dto.getSafetyMeasures()));
        }
        if (dto.getAttachments() != null) {
            entity.setAttachments(String.join(",", dto.getAttachments()));
        }
        
        return entity;
    }
    
    /**
     * 转换实体到DTO
     */
    private WorkPermitDTO convertToDTO(WorkPermit entity) {
        WorkPermitDTO dto = new WorkPermitDTO();
        BeanUtils.copyProperties(entity, dto);
        
        // 处理列表字段
        if (entity.getSafetyMeasures() != null && !entity.getSafetyMeasures().isEmpty()) {
            dto.setSafetyMeasures(Arrays.asList(entity.getSafetyMeasures().split(",")));
        }
        if (entity.getAttachments() != null && !entity.getAttachments().isEmpty()) {
            dto.setAttachments(Arrays.asList(entity.getAttachments().split(",")));
        }
        
        return dto;
    }
    
    /**
     * 取消请求内部类
     */
    private static class CancelRequest {
        private String externalSystemId;
        private String reason;
        
        public CancelRequest(String externalSystemId, String reason) {
            this.externalSystemId = externalSystemId;
            this.reason = reason;
        }
        
        public String getExternalSystemId() {
            return externalSystemId;
        }
        
        public String getReason() {
            return reason;
        }
    }
}