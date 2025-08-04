package com.blindplate.service.service;

import com.blindplate.service.dto.WorkPermitApplicationRequest;
import com.blindplate.service.dto.WorkPermitDTO;
import com.blindplate.service.dto.WorkPermitSyncRequest;

import java.util.List;

/**
 * 外部作业票系统集成服务接口
 */
public interface ExternalWorkPermitService {
    
    /**
     * 向外部系统申请作业许可证
     * 
     * @param request 申请请求
     * @return 作业许可证信息
     */
    WorkPermitDTO applyWorkPermit(WorkPermitApplicationRequest request);
    
    /**
     * 从外部系统同步作业许可证状态
     * 
     * @param syncRequest 同步请求
     * @return 同步后的作业许可证信息
     */
    WorkPermitDTO syncWorkPermitStatus(WorkPermitSyncRequest syncRequest);
    
    /**
     * 查询外部系统中的作业许可证信息
     * 
     * @param externalSystemId 外部系统ID
     * @return 作业许可证信息
     */
    WorkPermitDTO queryWorkPermitFromExternal(String externalSystemId);
    
    /**
     * 批量同步作业许可证状态
     * 
     * @param workPackageId 工作包ID
     * @return 同步结果列表
     */
    List<WorkPermitDTO> batchSyncWorkPermits(String workPackageId);
    
    /**
     * 取消外部系统中的作业许可证
     * 
     * @param permitId 许可证ID
     * @param reason 取消原因
     * @return 是否成功
     */
    boolean cancelWorkPermit(String permitId, String reason);
    
    /**
     * 检查外部系统连接状态
     * 
     * @return 连接状态
     */
    boolean checkExternalSystemConnection();
    
    /**
     * 获取工作包关联的所有作业许可证
     * 
     * @param workPackageId 工作包ID
     * @return 作业许可证列表
     */
    List<WorkPermitDTO> getWorkPermitsByWorkPackage(String workPackageId);
    
    /**
     * 更新本地作业许可证信息
     * 
     * @param workPermitDTO 作业许可证信息
     * @return 更新后的作业许可证信息
     */
    WorkPermitDTO updateLocalWorkPermit(WorkPermitDTO workPermitDTO);
}