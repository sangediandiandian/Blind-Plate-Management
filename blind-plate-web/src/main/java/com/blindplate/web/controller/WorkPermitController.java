package com.blindplate.web.controller;

import com.blindplate.common.response.Result;
import com.blindplate.service.dto.WorkPermitApplicationRequest;
import com.blindplate.service.dto.WorkPermitDTO;
import com.blindplate.service.dto.WorkPermitSyncRequest;
import com.blindplate.service.service.ExternalWorkPermitService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 作业许可证管理控制器
 */
@RestController
@RequestMapping("/api/workpermit")
public class WorkPermitController {
    
    private static final Logger logger = LoggerFactory.getLogger(WorkPermitController.class);
    
    @Autowired
    private ExternalWorkPermitService externalWorkPermitService;
    
    /**
     * 申请作业许可证
     */
    @PostMapping("/apply")
    public Result<WorkPermitDTO> applyWorkPermit(@RequestBody WorkPermitApplicationRequest request) {
        logger.info("收到作业许可证申请请求，工作包ID: {}", request.getWorkPackageId());
        
        try {
            WorkPermitDTO result = externalWorkPermitService.applyWorkPermit(request);
            return Result.success(result);
        } catch (Exception e) {
            logger.error("申请作业许可证失败", e);
            return Result.error("申请作业许可证失败: " + e.getMessage());
        }
    }
    
    /**
     * 同步作业许可证状态
     */
    @PostMapping("/sync")
    public Result<WorkPermitDTO> syncWorkPermitStatus(@RequestBody WorkPermitSyncRequest request) {
        logger.info("收到作业许可证状态同步请求，许可证ID: {}", request.getPermitId());
        
        try {
            WorkPermitDTO result = externalWorkPermitService.syncWorkPermitStatus(request);
            return Result.success(result);
        } catch (Exception e) {
            logger.error("同步作业许可证状态失败", e);
            return Result.error("同步作业许可证状态失败: " + e.getMessage());
        }
    }
    
    /**
     * 查询外部系统作业许可证
     */
    @GetMapping("/external/{externalSystemId}")
    public Result<WorkPermitDTO> queryWorkPermitFromExternal(@PathVariable String externalSystemId) {
        logger.info("查询外部系统作业许可证，外部系统ID: {}", externalSystemId);
        
        try {
            WorkPermitDTO result = externalWorkPermitService.queryWorkPermitFromExternal(externalSystemId);
            return Result.success(result);
        } catch (Exception e) {
            logger.error("查询外部系统作业许可证失败", e);
            return Result.error("查询外部系统作业许可证失败: " + e.getMessage());
        }
    }
    
    /**
     * 批量同步工作包作业许可证
     */
    @PostMapping("/batch-sync/{workPackageId}")
    public Result<List<WorkPermitDTO>> batchSyncWorkPermits(@PathVariable String workPackageId) {
        logger.info("批量同步工作包作业许可证，工作包ID: {}", workPackageId);
        
        try {
            List<WorkPermitDTO> result = externalWorkPermitService.batchSyncWorkPermits(workPackageId);
            return Result.success(result);
        } catch (Exception e) {
            logger.error("批量同步作业许可证失败", e);
            return Result.error("批量同步作业许可证失败: " + e.getMessage());
        }
    }
    
    /**
     * 取消作业许可证
     */
    @PostMapping("/cancel/{permitId}")
    public Result<Boolean> cancelWorkPermit(@PathVariable String permitId, @RequestParam String reason) {
        logger.info("取消作业许可证，许可证ID: {}, 原因: {}", permitId, reason);
        
        try {
            boolean result = externalWorkPermitService.cancelWorkPermit(permitId, reason);
            return Result.success(result);
        } catch (Exception e) {
            logger.error("取消作业许可证失败", e);
            return Result.error("取消作业许可证失败: " + e.getMessage());
        }
    }
    
    /**
     * 检查外部系统连接状态
     */
    @GetMapping("/connection/check")
    public Result<Boolean> checkExternalSystemConnection() {
        logger.info("检查外部系统连接状态");
        
        try {
            boolean result = externalWorkPermitService.checkExternalSystemConnection();
            return Result.success(result);
        } catch (Exception e) {
            logger.error("检查外部系统连接状态失败", e);
            return Result.error("检查外部系统连接状态失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取工作包关联的作业许可证
     */
    @GetMapping("/workpackage/{workPackageId}")
    public Result<List<WorkPermitDTO>> getWorkPermitsByWorkPackage(@PathVariable String workPackageId) {
        logger.info("获取工作包关联的作业许可证，工作包ID: {}", workPackageId);
        
        try {
            List<WorkPermitDTO> result = externalWorkPermitService.getWorkPermitsByWorkPackage(workPackageId);
            return Result.success(result);
        } catch (Exception e) {
            logger.error("获取工作包作业许可证失败", e);
            return Result.error("获取工作包作业许可证失败: " + e.getMessage());
        }
    }
    
    /**
     * 更新本地作业许可证信息
     */
    @PutMapping("/local")
    public Result<WorkPermitDTO> updateLocalWorkPermit(@RequestBody WorkPermitDTO workPermitDTO) {
        logger.info("更新本地作业许可证信息，许可证ID: {}", workPermitDTO.getId());
        
        try {
            WorkPermitDTO result = externalWorkPermitService.updateLocalWorkPermit(workPermitDTO);
            return Result.success(result);
        } catch (Exception e) {
            logger.error("更新本地作业许可证失败", e);
            return Result.error("更新本地作业许可证失败: " + e.getMessage());
        }
    }
}