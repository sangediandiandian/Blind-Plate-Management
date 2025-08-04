package com.blindplate.service.repository;

import com.blindplate.service.entity.WorkPermit;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 作业许可证数据访问接口
 */
@Mapper
public interface WorkPermitRepository {
    
    /**
     * 插入作业许可证
     */
    int insert(WorkPermit workPermit);
    
    /**
     * 根据ID查询作业许可证
     */
    WorkPermit selectById(@Param("id") String id);
    
    /**
     * 根据许可证编号查询
     */
    WorkPermit selectByPermitNumber(@Param("permitNumber") String permitNumber);
    
    /**
     * 根据工作包ID查询作业许可证列表
     */
    List<WorkPermit> selectByWorkPackageId(@Param("workPackageId") String workPackageId);
    
    /**
     * 根据外部系统ID查询
     */
    WorkPermit selectByExternalSystemId(@Param("externalSystemId") String externalSystemId);
    
    /**
     * 更新作业许可证
     */
    int update(WorkPermit workPermit);
    
    /**
     * 更新状态
     */
    int updateStatus(@Param("id") String id, @Param("status") String status, @Param("updatedBy") String updatedBy);
    
    /**
     * 根据组织ID查询作业许可证列表
     */
    List<WorkPermit> selectByOrganizationId(@Param("organizationId") String organizationId);
    
    /**
     * 根据状态查询作业许可证列表
     */
    List<WorkPermit> selectByStatus(@Param("status") String status);
    
    /**
     * 删除作业许可证
     */
    int deleteById(@Param("id") String id);
}